/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.core.BlockPos
 *  net.minecraft.core.Direction
 *  net.minecraft.core.Position
 *  net.minecraft.server.MinecraftServer
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.util.Mth
 *  net.minecraft.world.level.BlockGetter
 *  net.minecraft.world.level.block.state.BlockState
 *  net.minecraft.world.phys.Vec3
 *  org.apache.logging.log4j.LogManager
 *  org.apache.logging.log4j.Logger
 */
package com.jim.mimic.movement;

import com.jim.mimic.movement.MovementClip;
import com.jim.mimic.movement.MovementClipStore;
import java.io.IOException;
import java.time.Instant;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Position;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public final class MoveClipRecorder {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final int FULL_STOP_TICKS = 40;
    private static final int MIN_CLIP_TICKS = 60;
    private static final int MAX_CLIP_TICKS = 240;
    private static final double MOVEMENT_EPSILON_SQR = 2.5E-5;
    private static final float ROTATION_EPSILON = 0.1f;
    private static final Map<UUID, RecordingState> STATES = new HashMap<UUID, RecordingState>();

    private MoveClipRecorder() {
    }

    public static void resetAll() {
        STATES.clear();
    }

    public static ManualToggleResult toggleManualRecording(ServerPlayer player) {
        RecordingState state = STATES.computeIfAbsent(player.getUUID(), ignored -> new RecordingState(player));
        if (state.manualRecording) {
            if (state.clip == null) {
                state.manualRecording = false;
                state.stationaryTicks = 0;
                state.remember(player);
                return ManualToggleResult.FAILED;
            }
            boolean saved = MoveClipRecorder.finish(player, state);
            state.manualRecording = false;
            state.stationaryTicks = 0;
            state.remember(player);
            return saved ? ManualToggleResult.SAVED : ManualToggleResult.FAILED;
        }
        if (state.clip != null) {
            MoveClipRecorder.discard(player, state, "manual recording was started");
        }
        state.remember(player);
        state.stationaryTicks = 0;
        if (!MoveClipRecorder.begin(player, state)) {
            return ManualToggleResult.FAILED;
        }
        state.manualRecording = true;
        LOGGER.info("[Spatial Audio Movement Clip] Manual recording enabled for {}", (Object)player.getGameProfile().getName());
        return ManualToggleResult.STARTED;
    }

    public static void tick(MinecraftServer server) {
        HashSet<UUID> online = new HashSet<UUID>();
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            online.add(player.getUUID());
            MoveClipRecorder.tickPlayer(player);
        }
        STATES.keySet().removeIf(uuid -> !online.contains(uuid));
    }

    private static void tickPlayer(ServerPlayer player) {
        RecordingState state = STATES.computeIfAbsent(player.getUUID(), ignored -> new RecordingState(player));
        Vec3 current = player.position();
        double dx = current.x - state.lastPosition.x;
        double dy = current.y - state.lastPosition.y;
        double dz = current.z - state.lastPosition.z;
        if (!player.isAlive() || player.isSpectator() || player.isPassenger() || player.getAbilities().flying || dx * dx + dy * dy + dz * dz > 16.0) {
            if (state.clip != null) {
                MoveClipRecorder.discard(player, state, "player entered an invalid recording state");
            }
            state.manualRecording = false;
            state.remember(player);
            state.stationaryTicks = 0;
            return;
        }
        boolean moving = dx * dx + dz * dz > 2.5E-5;
        boolean positionChanged = dx * dx + dy * dy + dz * dz > 2.5E-5;
        boolean rotationChanged = Math.abs(Mth.wrapDegrees((float)(player.yBodyRot - state.lastBodyYaw))) > 0.1f || Math.abs(Mth.wrapDegrees((float)(player.yHeadRot - state.lastHeadYaw))) > 0.1f || Math.abs(player.getXRot() - state.lastPitch) > 0.1f;
        boolean movementStateChanged = player.isSprinting() != state.lastSprinting || player.isCrouching() != state.lastCrouching || player.isSwimming() != state.lastSwimming || player.isFallFlying() != state.lastFallFlying || player.onGround() != state.wasOnGround;
        boolean completelyStill = !positionChanged && !rotationChanged && !movementStateChanged;
        boolean wasFullyStopped = state.stationaryTicks >= 40;
        int n = state.stationaryTicks = completelyStill ? state.stationaryTicks + 1 : 0;
        if (state.clip == null) {
            if (wasFullyStopped && moving && player.onGround()) {
                MoveClipRecorder.begin(player, state);
            }
        } else {
            MoveClipRecorder.recordFrame(player, state, dx, dy, dz);
            int elapsed = state.clip.frames.size();
            int currentSupportY = MoveClipRecorder.supportBlockY(player);
            if (player.onGround() && dy <= 0.0 && currentSupportY != Integer.MIN_VALUE && currentSupportY != state.clip.supportBlockY) {
                MoveClipRecorder.discard(player, state, "grounded support block changed Y level");
                state.manualRecording = false;
            } else if (!state.manualRecording) {
                if (elapsed > 240) {
                    MoveClipRecorder.discard(player, state, "recording exceeded 12 seconds");
                } else if (state.stationaryTicks >= 40) {
                    if (elapsed >= 60) {
                        MoveClipRecorder.finish(player, state);
                    } else {
                        MoveClipRecorder.discard(player, state, "player stopped before 3 seconds");
                    }
                }
            }
        }
        state.remember(player);
    }

    private static boolean begin(ServerPlayer player, RecordingState state) {
        int startingSupportY = MoveClipRecorder.supportBlockY(player);
        if (startingSupportY == Integer.MIN_VALUE) {
            return false;
        }
        state.clip = new MovementClip();
        state.clip.recordedAt = Instant.now().toString();
        state.clip.supportBlockY = startingSupportY;
        state.start = player.position();
        state.startBlock = BlockPos.containing((Position)state.start);
        state.travelBlocks.clear();
        state.wasOnGround = true;
        MoveClipRecorder.recordFrame(player, state, 0.0, 0.0, 0.0);
        LOGGER.info("[Spatial Audio Movement Clip] Started recording player {}", (Object)player.getGameProfile().getName());
        return true;
    }

    private static void recordFrame(ServerPlayer player, RecordingState state, double dx, double dy, double dz) {
        MovementClip.Frame frame = new MovementClip.Frame();
        frame.tick = state.clip.frames.size();
        frame.x = player.getX() - state.start.x;
        frame.y = player.getY() - state.start.y;
        frame.z = player.getZ() - state.start.z;
        frame.velocityX = dx;
        frame.velocityY = dy;
        frame.velocityZ = dz;
        frame.bodyYaw = player.yBodyRot;
        frame.headYaw = player.yHeadRot;
        frame.pitch = player.getXRot();
        frame.sprinting = player.isSprinting();
        frame.crouching = player.isCrouching();
        frame.swimming = player.isSwimming();
        frame.fallFlying = player.isFallFlying();
        frame.onGround = player.onGround();
        frame.jumped = state.wasOnGround && !frame.onGround && dy > 0.0;
        state.clip.frames.add(frame);
        BlockPos feet = BlockPos.containing((Position)player.position());
        state.travelBlocks.add(new BlockPos(feet.getX() - state.startBlock.getX(), feet.getY() - state.startBlock.getY(), feet.getZ() - state.startBlock.getZ()));
    }

    private static boolean finish(ServerPlayer player, RecordingState state) {
        MovementClip clip = state.clip;
        clip.durationTicks = clip.frames.size();
        MoveClipRecorder.calculateBounds(clip);
        for (BlockPos offset : state.travelBlocks) {
            clip.traversedBlocks.add(new MovementClip.TravelBlock(offset.getX(), offset.getY(), offset.getZ()));
        }
        try {
            MovementClipStore.append(player.getUUID(), player.getGameProfile().getName(), clip);
            LOGGER.info("[Spatial Audio Movement Clip] Saved clip {} for {} with {} ticks and {} relative travel blocks", (Object)clip.clipNumber, (Object)player.getGameProfile().getName(), (Object)clip.durationTicks, (Object)clip.traversedBlocks.size());
        }
        catch (IOException exception) {
            LOGGER.error("[Spatial Audio Movement Clip] Failed to save clip for {}", (Object)player.getGameProfile().getName(), (Object)exception);
            state.clip = null;
            state.travelBlocks.clear();
            return false;
        }
        state.clip = null;
        state.travelBlocks.clear();
        return true;
    }

    private static void discard(ServerPlayer player, RecordingState state, String reason) {
        LOGGER.info("[Spatial Audio Movement Clip] Discarded potential clip for {}: {}", (Object)player.getGameProfile().getName(), (Object)reason);
        state.clip = null;
        state.travelBlocks.clear();
    }

    private static void calculateBounds(MovementClip clip) {
        if (clip.frames.isEmpty()) {
            return;
        }
        MovementClip.Frame first = clip.frames.get(0);
        clip.relativeBounds.minX = clip.relativeBounds.maxX = first.x;
        clip.relativeBounds.minY = clip.relativeBounds.maxY = first.y;
        clip.relativeBounds.minZ = clip.relativeBounds.maxZ = first.z;
        for (MovementClip.Frame frame : clip.frames) {
            clip.relativeBounds.minX = Math.min(clip.relativeBounds.minX, frame.x);
            clip.relativeBounds.minY = Math.min(clip.relativeBounds.minY, frame.y);
            clip.relativeBounds.minZ = Math.min(clip.relativeBounds.minZ, frame.z);
            clip.relativeBounds.maxX = Math.max(clip.relativeBounds.maxX, frame.x);
            clip.relativeBounds.maxY = Math.max(clip.relativeBounds.maxY, frame.y);
            clip.relativeBounds.maxZ = Math.max(clip.relativeBounds.maxZ, frame.z);
        }
    }

    private static int supportBlockY(ServerPlayer player) {
        BlockPos firstCandidate = BlockPos.containing((double)player.getX(), (double)(player.getY() - 0.01), (double)player.getZ());
        for (int offset = 0; offset <= 3; ++offset) {
            BlockPos candidate = firstCandidate.below(offset);
            BlockState state = player.level().getBlockState(candidate);
            if (state.getCollisionShape((BlockGetter)player.level(), candidate).isEmpty() || !state.isFaceSturdy((BlockGetter)player.level(), candidate, Direction.UP)) continue;
            return candidate.getY();
        }
        return Integer.MIN_VALUE;
    }

    private static final class RecordingState {
        Vec3 lastPosition;
        Vec3 start;
        BlockPos startBlock;
        int stationaryTicks = 40;
        boolean wasOnGround;
        float lastBodyYaw;
        float lastHeadYaw;
        float lastPitch;
        boolean lastSprinting;
        boolean lastCrouching;
        boolean lastSwimming;
        boolean lastFallFlying;
        boolean manualRecording;
        MovementClip clip;
        final Set<BlockPos> travelBlocks = new LinkedHashSet<BlockPos>();

        RecordingState(ServerPlayer player) {
            this.remember(player);
        }

        void remember(ServerPlayer player) {
            this.lastPosition = player.position();
            this.wasOnGround = player.onGround();
            this.lastBodyYaw = player.yBodyRot;
            this.lastHeadYaw = player.yHeadRot;
            this.lastPitch = player.getXRot();
            this.lastSprinting = player.isSprinting();
            this.lastCrouching = player.isCrouching();
            this.lastSwimming = player.isSwimming();
            this.lastFallFlying = player.isFallFlying();
        }
    }

    public static enum ManualToggleResult {
        STARTED,
        SAVED,
        FAILED;

    }
}
