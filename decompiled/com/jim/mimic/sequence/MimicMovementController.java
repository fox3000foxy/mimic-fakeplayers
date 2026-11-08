/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.core.BlockPos
 *  net.minecraft.core.Position
 *  net.minecraft.core.Vec3i
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.tags.FluidTags
 *  net.minecraft.util.Mth
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.ai.navigation.PathNavigation
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.level.BlockGetter
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.level.block.state.BlockState
 *  net.minecraft.world.level.pathfinder.Path
 *  net.minecraft.world.phys.Vec3
 *  org.apache.logging.log4j.LogManager
 *  org.apache.logging.log4j.Logger
 */
package com.jim.mimic.sequence;

import com.jim.mimic.entity.mimicv3Entity;
import com.jim.mimic.movement.MovementClip;
import com.jim.mimic.movement.MovementClipStore;
import com.jim.mimic.pathing.NavigableLandScanner;
import com.jim.mimic.pathing.command.MimicPathCommand;
import com.jim.mimic.pathing.navigation.MimicAmphibiousPathNavigation;
import com.jim.mimic.sequence.MimicSequence;
import com.jim.mimic.sequence.SequenceRequest;
import com.jim.mimic.sequence.SequenceWorldChecks;
import com.jim.mimic.setup.MimicSetupStore;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Position;
import net.minecraft.core.Vec3i;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.Vec3;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public final class MimicMovementController {
    private static final int DEFAULT_FOLLOW_RANGE = 4;
    private static final int MIN_FOCUS = 0;
    private static final int MAX_FOCUS = 3;
    private final LOITER loiter;
    private final FOLLOW follow;
    private final STAND stand;
    private final MOVEMENT_CLIP clips;
    private final LOADED_MOVEMENT loadedMovement;
    private final LOADED_LOOK loadedLook;
    private MimicSequence current = MimicSequence.IDLE;

    public MimicMovementController(mimicv3Entity mimic) {
        this.loiter = new LOITER(mimic);
        this.follow = new FOLLOW(mimic);
        this.stand = new STAND(mimic);
        this.clips = new MOVEMENT_CLIP(mimic);
        this.loadedMovement = new LOADED_MOVEMENT(mimic);
        this.loadedLook = new LOADED_LOOK(mimic);
    }

    public boolean start(SequenceRequest request) {
        boolean started;
        this.stop();
        switch (request.type()) {
            case STANDING_STILL: {
                boolean bl = this.stand.start(request.value());
                break;
            }
            case MOVEMENT_CLIP: {
                boolean bl = this.clips.start();
                break;
            }
            case LOADED_MOVEMENT: {
                boolean bl = this.loadedMovement.start();
                break;
            }
            case LOADED_LOOK: {
                boolean bl = this.loadedLook.start();
                break;
            }
            case FOLLOW_PLAYER: {
                boolean bl;
                if (request.target() != null && this.follow.start(request.target(), request.value() <= 0 ? 4 : request.value(), request.stopWhenReached())) {
                    bl = true;
                    break;
                }
                bl = false;
                break;
            }
            case LOITER1: {
                boolean bl;
                if (MimicSetupStore.getSpawnMode().usesJimsMine()) {
                    bl = this.loadedMovement.start();
                    break;
                }
                bl = this.loiter.startNormal(request.value());
                break;
            }
            case SCHIZO_LOOK: {
                boolean bl = this.loiter.startHallwayWatch(request.value());
                break;
            }
            case LOITER2: {
                boolean bl = this.loiter.startSprintJump();
                break;
            }
            default: {
                boolean bl = started = false;
            }
        }
        if (!started) {
            return false;
        }
        this.current = request.type() == MimicSequence.LOITER1 && MimicSetupStore.getSpawnMode().usesJimsMine() ? MimicSequence.LOADED_MOVEMENT : (MimicMovementController.isLoiter(request.type()) ? this.loiter.getMode() : request.type());
        return true;
    }

    public boolean tick() {
        return switch (this.current) {
            case MimicSequence.STANDING_STILL -> this.stand.tick();
            case MimicSequence.MOVEMENT_CLIP -> this.clips.isStillPlaying();
            case MimicSequence.LOADED_MOVEMENT -> this.loadedMovement.tick();
            case MimicSequence.LOADED_LOOK -> this.loadedLook.tick();
            case MimicSequence.FOLLOW_PLAYER -> this.follow.tick();
            case MimicSequence.LOITER1, MimicSequence.SCHIZO_LOOK, MimicSequence.LOITER2 -> this.loiter.tick();
            default -> false;
        };
    }

    public void stop() {
        switch (this.current) {
            case STANDING_STILL: {
                this.stand.clear();
                break;
            }
            case MOVEMENT_CLIP: {
                this.clips.cancel();
                break;
            }
            case LOADED_MOVEMENT: {
                this.loadedMovement.cancel();
                break;
            }
            case LOADED_LOOK: {
                this.loadedLook.cancel();
                break;
            }
            case FOLLOW_PLAYER: {
                this.follow.clear();
                break;
            }
            case LOITER1: 
            case SCHIZO_LOOK: 
            case LOITER2: {
                this.loiter.clear();
                break;
            }
        }
        this.current = MimicSequence.IDLE;
    }

    public void tickCooldowns() {
        this.loiter.tickCooldown();
        this.stand.tickCooldown();
        this.clips.tickCooldowns();
        this.loadedMovement.tickCooldowns();
        this.loadedLook.tickCooldowns();
    }

    public boolean reactToLoudNoise(ServerPlayer player, double peakDecibels) {
        if (this.current == MimicSequence.STANDING_STILL) {
            return this.stand.reactToLoudNoise(player, peakDecibels);
        }
        return this.loiter.reactToLoudNoise(player, peakDecibels);
    }

    public boolean isFollowing() {
        return this.current == MimicSequence.FOLLOW_PLAYER;
    }

    public int followTicksRemaining() {
        return this.follow.getTicksRemaining();
    }

    public boolean reachedFollowTarget() {
        return this.isFollowing() && this.follow.hasReachedPlayer();
    }

    public MimicSequence current() {
        return this.current;
    }

    public static boolean handles(MimicSequence type) {
        return type == MimicSequence.STANDING_STILL || type == MimicSequence.MOVEMENT_CLIP || type == MimicSequence.LOADED_MOVEMENT || type == MimicSequence.LOADED_LOOK || type == MimicSequence.FOLLOW_PLAYER || MimicMovementController.isLoiter(type);
    }

    private static boolean isLoiter(MimicSequence type) {
        return type == MimicSequence.LOITER1 || type == MimicSequence.SCHIZO_LOOK || type == MimicSequence.LOITER2;
    }

    public static final class LOITER {
        private static final Logger LOGGER = LogManager.getLogger();
        private static final int RADIUS = 4;
        private static final int VERTICAL_RADIUS = 4;
        private static final int ARRIVAL_RANGE = 1;
        private static final double SPRINT_CHANCE = 0.5;
        private static final int MIN_PREPARE_TIME = 5;
        private static final int MAX_PREPARE_TIME = 15;
        private static final int MIN_LOOKS = 0;
        private static final int HALLWAY_MIN_LOOKS = 3;
        private static final int HALLWAY_MAX_LOOKS = 12;
        private static final int HALLWAY_MIN_LOOK_TIME = 15;
        private static final int HALLWAY_MAX_LOOK_TIME = 70;
        private static final double HALLWAY_LOOK_CHANCE = 0.7;
        private static final double MIN_HALLWAY_TURN = 25.0;
        private static final float MOVE_LOOK_YAW_SPEED = 50.0f;
        private static final float MOVE_LOOK_PITCH_SPEED = 50.0f;
        private static final int SPRINT_JUMP_MIN_RADIUS = 12;
        private static final int SPRINT_JUMP_MAX_RADIUS = 25;
        private static final int SPRINT_JUMP_VERTICAL_RADIUS = 4;
        private static final int MAX_TRAVEL_TIME = 400;
        private static final int RECOVERY_DELAY = 40;
        private static final int MAX_RECOVERY_TIME = 2400;
        private static final int DESTINATION_RETRY_DELAY = 10;
        private static final int MAX_PATH_CHECKS_PER_SEARCH = 2;
        private static final float LOITER_PATH_RANGE = 12.0f;
        private static final int RECOVERY_SCAN_BUDGET = 1024;
        private static final double GRADUAL_LOOK_CHANCE = 0.5;
        private static final float MAX_PLAYER_TURN = 90.0f;
        private static final int LOUD_NOISE_COOLDOWN = 2400;
        private final mimicv3Entity entity;
        private final RouteState route = new RouteState();
        private final GazeState gaze = new GazeState();
        private final RecoveryState recovery = new RecoveryState();
        private MimicSequence mode = MimicSequence.IDLE;
        private Style style = Style.NORMAL;
        private Phase phase = Phase.NONE;

        public LOITER(mimicv3Entity entity) {
            this.entity = entity;
        }

        public MimicSequence getMode() {
            return this.mode;
        }

        public boolean tick() {
            this.tickLoiter();
            return this.mode != MimicSequence.IDLE;
        }

        public void tickCooldown() {
            if (this.gaze.noiseCooldown > 0) {
                --this.gaze.noiseCooldown;
            }
        }

        private boolean isLoiter2Active() {
            return this.style == Style.SPRINT_JUMP;
        }

        private double playerStareChance() {
            return switch (this.gaze.focus) {
                case 1 -> 0.2;
                case 2 -> 0.4;
                case 3 -> 0.6;
                default -> 0.1;
            };
        }

        public boolean startNormal() {
            return this.startNormal(0);
        }

        public boolean startNormal(int focus) {
            if (!(this.entity.level() instanceof ServerLevel)) {
                return false;
            }
            this.stopCurrentSequence();
            this.gaze.focus = Mth.clamp((int)focus, (int)0, (int)3);
            this.mode = MimicSequence.LOITER1;
            this.style = Style.NORMAL;
            this.phase = Phase.STARTING_LOOKS;
            this.route.anchor = this.entity.blockPosition().immutable();
            this.route.target = null;
            this.route.travelTicks = 0;
            this.route.waitTicks = 0;
            this.gaze.player = null;
            this.gaze.reactingToNoise = false;
            this.gaze.point = null;
            this.gaze.ticks = 0;
            this.entity.setSprinting(false);
            this.entity.getMimicLookController().stopLooking();
            this.entity.getMimicPathController().stop();
            this.entity.getNavigation().stop();
            boolean foundTarget = this.chooseDestination();
            if (!foundTarget) {
                LOGGER.info("[Spatial Audio Sequence] Entity {} could not find a reachable loiter destination", (Object)this.entity.getUUID());
                this.noteRouteFailure();
                this.phase = Phase.STARTING_LOOKS;
            }
            LOGGER.info("[Spatial Audio Sequence] Entity {} started loitering around {} with gaze.focus {} and player-stare chance {}%", (Object)this.entity.getUUID(), (Object)this.route.anchor, (Object)this.gaze.focus, (Object)Math.round(this.playerStareChance() * 100.0));
            return true;
        }

        public boolean startHallwayWatch(int focus) {
            if (!(this.entity.level() instanceof ServerLevel) || !MimicSetupStore.getSpawnMode().usesJimsMine()) {
                return false;
            }
            this.stopCurrentSequence();
            this.gaze.focus = Mth.clamp((int)focus, (int)0, (int)3);
            this.mode = MimicSequence.SCHIZO_LOOK;
            this.style = Style.HALLWAY_WATCH;
            this.phase = Phase.STARTING_LOOKS;
            this.route.anchor = this.entity.blockPosition().immutable();
            this.route.target = null;
            this.route.travelTicks = 0;
            this.route.waitTicks = 0;
            this.gaze.player = null;
            this.gaze.reactingToNoise = false;
            this.gaze.point = null;
            this.gaze.ticks = 0;
            this.gaze.lastHallwayYaw = null;
            this.entity.setSprinting(false);
            this.entity.getMimicLookController().stopLooking();
            this.entity.getMimicPathController().stop();
            this.entity.getNavigation().stop();
            if (!this.chooseDestination()) {
                LOGGER.info("[Spatial Audio Sequence] Entity {} could not find a reachable schizo-look destination", (Object)this.entity.getUUID());
                this.noteRouteFailure();
                this.phase = Phase.STARTING_LOOKS;
            }
            LOGGER.info("[Spatial Audio Sequence] Entity {} started SCHIZO_LOOK around {}", (Object)this.entity.getUUID(), (Object)this.route.anchor);
            return true;
        }

        public boolean startSprintJump() {
            if (!(this.entity.level() instanceof ServerLevel)) {
                return false;
            }
            this.stopCurrentSequence();
            this.mode = MimicSequence.LOITER2;
            this.style = Style.SPRINT_JUMP;
            this.phase = Phase.STARTING_LOOKS;
            this.route.anchor = this.entity.blockPosition().immutable();
            this.route.target = null;
            this.route.travelTicks = 0;
            this.route.waitTicks = 0;
            this.route.jumpCooldown = 0;
            this.entity.setSprinting(false);
            this.entity.getMimicLookController().stopLooking();
            this.entity.getMimicPathController().stop();
            this.entity.getNavigation().stop();
            LOGGER.info("[Spatial Audio Sequence] Entity {} started sprint-jump loitering around {}", (Object)this.entity.getUUID(), (Object)this.route.anchor);
            return true;
        }

        private void tickLoiter() {
            Level level = this.entity.level();
            if (!(level instanceof ServerLevel)) {
                this.stopCurrentSequence();
                return;
            }
            ServerLevel serverLevel = (ServerLevel)level;
            if (this.route.anchor == null) {
                this.stopCurrentSequence();
                return;
            }
            if (this.recovery.failedTicks > 0 && this.phase != Phase.RECOVERING) {
                ++this.recovery.failedTicks;
                if (this.recovery.failedTicks >= 40) {
                    this.beginRecovery(serverLevel);
                }
            }
            switch (this.phase.ordinal()) {
                case 1: {
                    this.enterLooking(serverLevel);
                    break;
                }
                case 2: {
                    this.tickLooking(serverLevel);
                    break;
                }
                case 3: {
                    if (this.route.destinationRetryTicks > 0) {
                        --this.route.destinationRetryTicks;
                        break;
                    }
                    if (this.chooseDestination()) break;
                    this.phase = Phase.STARTING_LOOKS;
                    LOGGER.info("[Spatial Audio Sequence] Entity {} could not find a reachable loiter destination", (Object)this.entity.getUUID());
                    this.noteRouteFailure();
                    break;
                }
                case 4: {
                    this.tickPreparing();
                    break;
                }
                case 5: {
                    this.tickMoving();
                    break;
                }
                case 6: {
                    this.tickRecovery(serverLevel);
                    break;
                }
                case 0: {
                    this.stopCurrentSequence();
                }
            }
        }

        private void enterLooking(ServerLevel serverLevel) {
            this.entity.setSprinting(false);
            this.route.jumpCooldown = 0;
            this.entity.getMimicPathController().setCommand(MimicPathCommand.stop());
            this.entity.getNavigation().stop();
            this.route.target = null;
            this.route.travelTicks = 0;
            this.gaze.looksRemaining = this.randomBetween(0, 4);
            this.gaze.point = null;
            this.gaze.ticks = 0;
            int minimumIdleLooks = this.style == Style.HALLWAY_WATCH ? 3 : (this.style == Style.STANDING ? 1 : 0);
            int maximumIdleLooks = this.style == Style.HALLWAY_WATCH ? 12 : 4;
            this.gaze.looksRemaining = this.randomBetween(minimumIdleLooks, maximumIdleLooks);
            this.beginNextLook(serverLevel);
        }

        private void beginNextLook(ServerLevel serverLevel) {
            if (this.gaze.looksRemaining <= 0) {
                this.gaze.point = null;
                this.gaze.player = null;
                this.gaze.reactingToNoise = false;
                this.gaze.ticks = 0;
                this.phase = Phase.PICKING_SPOT;
                return;
            }
            this.gaze.player = null;
            this.gaze.reactingToNoise = false;
            if (this.style == Style.HALLWAY_WATCH) {
                this.gaze.point = this.pickHallwayLook(serverLevel);
            } else {
                boolean attemptPlayerStare;
                double playerStareChance = this.playerStareChance();
                boolean bl = attemptPlayerStare = this.entity.getRandom().nextDouble() < playerStareChance;
                if (attemptPlayerStare) {
                    this.gaze.player = this.pickPlayerToWatch(serverLevel);
                }
                this.gaze.point = this.gaze.player != null ? this.gaze.player.getEyePosition() : this.pickIdleLookPoint(serverLevel);
            }
            if (this.gaze.point == null) {
                --this.gaze.looksRemaining;
                if (this.gaze.looksRemaining <= 0) {
                    this.phase = Phase.PICKING_SPOT;
                } else {
                    this.beginNextLook(serverLevel);
                }
                return;
            }
            int minimumLookTicks = this.style == Style.HALLWAY_WATCH ? 15 : 60;
            int maximumLookTicks = this.style == Style.HALLWAY_WATCH ? 70 : 300;
            this.gaze.ticks = this.randomBetween(minimumLookTicks, maximumLookTicks);
            this.gaze.gradual = this.gaze.player != null ? true : this.entity.getRandom().nextDouble() < 0.5;
            this.gaze.headYaw = this.entity.yHeadRot;
            this.gaze.pitch = this.entity.getXRot();
            this.phase = Phase.LOOKING;
            if (this.gaze.player != null) {
                LOGGER.debug("[Spatial Audio Sequence] Entity {} staring at player {} for {} ticks", (Object)this.entity.getUUID(), (Object)this.gaze.player.getGameProfile().getName(), (Object)this.gaze.ticks);
            } else {
                LOGGER.debug("[Spatial Audio Sequence] Entity {} looking at {} for {} ticks; {} look cases remain", (Object)this.entity.getUUID(), (Object)this.gaze.point, (Object)this.gaze.ticks, (Object)this.gaze.looksRemaining);
            }
        }

        private ServerPlayer pickPlayerToWatch(ServerLevel serverLevel) {
            double maximumDistanceSquared = 10000.0;
            double ignoreAngleDistanceSquared = 1225.0;
            ArrayList<ServerPlayer> eligiblePlayers = new ArrayList<ServerPlayer>();
            for (ServerPlayer player : serverLevel.players()) {
                float yawTowardPlayer;
                float requiredTurn;
                boolean ignoreTurningLimit;
                double distanceSquared;
                if (!player.isAlive() || player.isRemoved() || player.isSpectator() || (distanceSquared = this.entity.distanceToSqr((Entity)player)) > maximumDistanceSquared || !this.entity.hasLineOfSight((Entity)player)) continue;
                boolean bl = ignoreTurningLimit = distanceSquared <= ignoreAngleDistanceSquared;
                if (!ignoreTurningLimit && (requiredTurn = Math.abs(Mth.wrapDegrees((float)((yawTowardPlayer = this.getYawTowardPosition(player.getEyePosition())) - this.entity.yHeadRot)))) > 90.0f) continue;
                eligiblePlayers.add(player);
            }
            if (eligiblePlayers.isEmpty()) {
                return null;
            }
            return (ServerPlayer)eligiblePlayers.get(this.entity.getRandom().nextInt(eligiblePlayers.size()));
        }

        private void tickLooking(ServerLevel serverLevel) {
            if (this.gaze.player != null) {
                if (!this.canKeepWatchingPlayer(this.gaze.player)) {
                    this.finishLook(serverLevel);
                    return;
                }
                this.gaze.point = this.gaze.player.getEyePosition();
            }
            if (this.gaze.point == null) {
                this.finishLook(serverLevel);
                return;
            }
            if (!this.gaze.reactingToNoise) {
                this.turnToward(this.gaze.point);
            }
            --this.gaze.ticks;
            if (this.gaze.ticks > 0) {
                return;
            }
            this.finishLook(serverLevel);
        }

        private boolean canKeepWatchingPlayer(ServerPlayer player) {
            if (player == null || !player.isAlive() || player.isRemoved() || player.isSpectator()) {
                return false;
            }
            double maximumDistanceSquared = 10000.0;
            if (this.entity.distanceToSqr((Entity)player) > maximumDistanceSquared) {
                return false;
            }
            return this.gaze.reactingToNoise || this.entity.hasLineOfSight((Entity)player);
        }

        private void finishLook(ServerLevel serverLevel) {
            if (this.gaze.reactingToNoise) {
                this.entity.getMimicLookController().stopLooking();
            }
            --this.gaze.looksRemaining;
            this.gaze.point = null;
            this.gaze.player = null;
            this.gaze.reactingToNoise = false;
            this.gaze.ticks = 0;
            if (this.gaze.looksRemaining <= 0) {
                this.phase = Phase.PICKING_SPOT;
                return;
            }
            this.beginNextLook(serverLevel);
        }

        private float getYawTowardPosition(Vec3 target) {
            Vec3 eyePosition = this.entity.getEyePosition();
            double deltaX = target.x - eyePosition.x;
            double deltaZ = target.z - eyePosition.z;
            return (float)(Mth.atan2((double)deltaZ, (double)deltaX) * 57.29577951308232) - 90.0f;
        }

        private void turnToward(Vec3 target) {
            Vec3 eyePosition = this.entity.getEyePosition();
            double deltaX = target.x - eyePosition.x;
            double deltaY = target.y - eyePosition.y;
            double deltaZ = target.z - eyePosition.z;
            double horizontalDistance = Math.sqrt(deltaX * deltaX + deltaZ * deltaZ);
            this.gaze.yawSpeed = Math.max(3.0f, (float)this.randomRange(1.4, 5.5));
            this.gaze.pitchSpeed = Math.max(2.5f, (float)this.randomRange(1.0, 5.5));
            if (this.style == Style.HALLWAY_WATCH) {
                this.gaze.yawSpeed *= 2.0f;
                this.gaze.pitchSpeed *= 2.0f;
            }
            float targetYaw = (float)(Mth.atan2((double)deltaZ, (double)deltaX) * 57.29577951308232) - 90.0f;
            float bodyYaw = this.entity.yBodyRot;
            float yawDifference = Mth.wrapDegrees((float)(targetYaw - bodyYaw));
            yawDifference = Mth.clamp((float)yawDifference, (float)-75.0f, (float)75.0f);
            targetYaw = bodyYaw + yawDifference;
            float targetPitch = (float)(-Mth.atan2((double)deltaY, (double)horizontalDistance) * 57.29577951308232);
            if (MimicSetupStore.getSpawnMode().usesJimsMine()) {
                targetPitch = Math.max(targetPitch, -5.0f);
            }
            this.gaze.headYaw = Mth.approachDegrees((float)this.gaze.headYaw, (float)targetYaw, (float)this.gaze.yawSpeed);
            this.gaze.pitch = Mth.approachDegrees((float)this.gaze.pitch, (float)targetPitch, (float)this.gaze.pitchSpeed);
            this.gaze.pitch = Mth.clamp((float)this.gaze.pitch, (float)-80.0f, (float)80.0f);
            this.entity.setYHeadRot(this.gaze.headYaw);
            this.entity.setXRot(this.gaze.pitch);
        }

        private Vec3 pickIdleLookPoint(ServerLevel serverLevel) {
            Vec3 eyePosition = this.entity.getEyePosition();
            int eyeBlockY = Mth.floor((double)eyePosition.y);
            boolean chooseAtOrBelow = this.entity.getRandom().nextDouble() < 0.7;
            for (int attempt = 0; attempt < 32; ++attempt) {
                int offsetZ;
                int offsetX = this.randomBetween(-10, 10);
                if (offsetX * offsetX + (offsetZ = this.randomBetween(-10, 10)) * offsetZ > 100 || offsetX * offsetX + offsetZ * offsetZ < 4) continue;
                int candidateY = chooseAtOrBelow ? this.randomBetween(eyeBlockY - 6, eyeBlockY) : this.randomBetween(eyeBlockY + 1, eyeBlockY + 8);
                BlockPos sampledPos = new BlockPos(this.entity.getBlockX() + offsetX, candidateY, this.entity.getBlockZ() + offsetZ);
                BlockPos blockPos = this.findNearbyLookBlock(serverLevel, sampledPos, chooseAtOrBelow, eyeBlockY);
                if (blockPos == null) continue;
                Vec3 lookPoint = Vec3.atCenterOf((Vec3i)blockPos);
                if (chooseAtOrBelow) {
                    if (lookPoint.y > eyePosition.y) {
                        continue;
                    }
                } else {
                    if (lookPoint.y <= eyePosition.y) continue;
                    lookPoint = this.constrainUpwardLook(eyePosition, lookPoint);
                }
                return lookPoint;
            }
            Vec3 forward = Vec3.directionFromRotation((float)0.0f, (float)this.entity.yHeadRot);
            return eyePosition.add(forward.x * 5.0, -0.25, forward.z * 5.0);
        }

        private Vec3 pickHallwayLook(ServerLevel serverLevel) {
            List<HallwayLook> hallwaySnapshot = this.scanHallways(serverLevel);
            Vec3 selected = null;
            if (!hallwaySnapshot.isEmpty() && this.entity.getRandom().nextDouble() < 0.7) {
                double farthestDistance = hallwaySnapshot.stream().mapToDouble(HallwayLook::distance).max().orElse(0.0);
                List<HallwayLook> favoredHallways = hallwaySnapshot.stream().filter(look -> look.distance() >= farthestDistance * 0.75).filter(look -> this.farEnoughFromLastLook(look.yaw())).toList();
                if (!favoredHallways.isEmpty()) {
                    HallwayLook hallway = favoredHallways.get(this.entity.getRandom().nextInt(favoredHallways.size()));
                    selected = hallway.point();
                }
            }
            if (selected == null) {
                for (int attempt = 0; attempt < 16; ++attempt) {
                    Vec3 candidate = this.pickIdleLookPoint(serverLevel);
                    if (candidate == null || !this.farEnoughFromLastLook(this.getYawTowardPosition(candidate))) continue;
                    selected = candidate;
                    break;
                }
            }
            if (selected == null) {
                float fallbackYaw = this.gaze.lastHallwayYaw == null ? this.entity.yHeadRot + 90.0f : this.gaze.lastHallwayYaw.floatValue() + 90.0f;
                Vec3 direction = Vec3.directionFromRotation((float)0.0f, (float)fallbackYaw);
                selected = this.entity.getEyePosition().add(direction.x * 8.0, 0.0, direction.z * 8.0);
            }
            this.gaze.lastHallwayYaw = Float.valueOf(this.getYawTowardPosition(selected));
            return selected;
        }

        private boolean farEnoughFromLastLook(float candidateYaw) {
            return this.gaze.lastHallwayYaw == null || (double)Math.abs(Mth.wrapDegrees((float)(candidateYaw - this.gaze.lastHallwayYaw.floatValue()))) > 25.0;
        }

        private BlockPos findNearbyLookBlock(ServerLevel serverLevel, BlockPos sampledPos, boolean atOrBelow, int eyeBlockY) {
            for (int verticalOffset = 0; verticalOffset <= 3; ++verticalOffset) {
                int[] directions;
                int[] nArray;
                if (verticalOffset == 0) {
                    int[] nArray2 = new int[1];
                    nArray = nArray2;
                    nArray2[0] = 0;
                } else {
                    int[] nArray3 = new int[2];
                    nArray3[0] = -verticalOffset;
                    nArray = nArray3;
                    nArray3[1] = verticalOffset;
                }
                for (int direction : directions = nArray) {
                    BlockState state;
                    BlockPos candidate = sampledPos.offset(0, direction, 0);
                    if (atOrBelow && candidate.getY() > eyeBlockY || !atOrBelow && candidate.getY() <= eyeBlockY || (state = serverLevel.getBlockState(candidate)).isAir() || state.getShape((BlockGetter)serverLevel, candidate).isEmpty()) continue;
                    return candidate.immutable();
                }
            }
            return null;
        }

        private Vec3 constrainUpwardLook(Vec3 eyePosition, Vec3 proposedPoint) {
            double dx = proposedPoint.x - eyePosition.x;
            double dz = proposedPoint.z - eyePosition.z;
            double horizontalDistance = Math.sqrt(dx * dx + dz * dz);
            if (horizontalDistance < 0.001) {
                horizontalDistance = 0.001;
            }
            double maximumUpwardAngle = MimicSetupStore.getSpawnMode().usesJimsMine() ? 5.0 : 80.0;
            double maximumAllowedY = eyePosition.y + Math.tan(Math.toRadians(maximumUpwardAngle)) * horizontalDistance;
            return new Vec3(proposedPoint.x, Math.min(proposedPoint.y, maximumAllowedY), proposedPoint.z);
        }

        private void tickMoving() {
            if (this.route.target == null) {
                this.phase = Phase.PICKING_SPOT;
                return;
            }
            this.tickSprintJump();
            ++this.route.travelTicks;
            if (this.reachedDestination()) {
                this.entity.getMimicPathController().setCommand(MimicPathCommand.stop());
                this.entity.getNavigation().stop();
                this.route.target = null;
                this.route.travelTicks = 0;
                this.phase = Phase.STARTING_LOOKS;
                return;
            }
            if (this.route.travelTicks >= 400) {
                this.entity.getMimicPathController().setCommand(MimicPathCommand.stop());
                this.entity.getNavigation().stop();
                this.route.target = null;
                this.route.travelTicks = 0;
                this.phase = Phase.STARTING_LOOKS;
            }
        }

        private void tickWaiting() {
            if (this.route.waitTicks > 0) {
                --this.route.waitTicks;
                return;
            }
            this.phase = Phase.PICKING_SPOT;
        }

        private boolean reachedDestination() {
            if (this.route.target == null) {
                return false;
            }
            double allowedDistance = 1.75;
            return this.entity.distanceToSqr((double)this.route.target.getX() + 0.5, this.entity.getY(), (double)this.route.target.getZ() + 0.5) <= allowedDistance * allowedDistance;
        }

        private boolean chooseDestination() {
            if (!(this.entity.level() instanceof ServerLevel)) {
                return false;
            }
            if (this.route.anchor == null) {
                return false;
            }
            int maximumAttempts = this.isLoiter2Active() ? 48 : 24;
            int pathChecks = 0;
            for (int attempt = 0; attempt < maximumAttempts; ++attempt) {
                int offsetY;
                BlockPos randomPos;
                BlockPos standingPos;
                int offsetZ;
                int maximumRadius = this.isLoiter2Active() ? 25 : 4;
                int minimumRadius = this.isLoiter2Active() ? 12 : 0;
                int verticalRadius = this.isLoiter2Active() ? 4 : 4;
                int offsetX = this.entity.getRandom().nextInt(maximumRadius * 2 + 1) - maximumRadius;
                int horizontalDistanceSquared = offsetX * offsetX + (offsetZ = this.entity.getRandom().nextInt(maximumRadius * 2 + 1) - maximumRadius) * offsetZ;
                if (horizontalDistanceSquared > maximumRadius * maximumRadius || horizontalDistanceSquared < minimumRadius * minimumRadius || (standingPos = this.findUsableStandingPosition(randomPos = this.route.anchor.offset(offsetX, offsetY = this.entity.getRandom().nextInt(verticalRadius * 2 + 1) - verticalRadius, offsetZ))) == null || this.isWaterLoiterDestination(standingPos) || standingPos.distSqr((Vec3i)this.entity.blockPosition()) < 9.0) continue;
                Path path = this.createLoiterPath(standingPos);
                ++pathChecks;
                if (path == null || !path.canReach()) {
                    if (pathChecks < 2) continue;
                    break;
                }
                this.route.target = standingPos.immutable();
                this.route.sprinting = !this.isLoiter2Active() && this.entity.getRandom().nextDouble() < 0.5;
                this.clearRouteFailure();
                this.route.travelTicks = 0;
                this.gaze.preMovePoint = this.pickPreMoveLook(this.route.target);
                this.gaze.preMoveTicks = this.randomBetween(5, 15);
                this.phase = Phase.PREPARING;
                this.entity.getMimicPathController().setCommand(MimicPathCommand.stop());
                this.entity.getNavigation().stop();
                LOGGER.info("[Spatial Audio Sequence] Entity {} selected {} destination {} at distance {}", (Object)this.entity.getUUID(), (Object)(this.isLoiter2Active() ? "loiter2" : (this.route.sprinting ? "route.sprinting loiter1" : "loiter1")), (Object)this.route.target, (Object)Math.sqrt(horizontalDistanceSquared));
                return true;
            }
            this.route.target = null;
            this.route.destinationRetryTicks = 10;
            return false;
        }

        private Path createLoiterPath(BlockPos target) {
            PathNavigation pathNavigation = this.entity.getNavigation();
            if (pathNavigation instanceof MimicAmphibiousPathNavigation) {
                MimicAmphibiousPathNavigation navigation = (MimicAmphibiousPathNavigation)pathNavigation;
                return navigation.createPathToBlockWithRange(target, 0, 12.0f);
            }
            return this.entity.getNavigation().createPath(target, 0);
        }

        private boolean isWaterLoiterDestination(BlockPos feetPos) {
            return this.entity.level().getFluidState(feetPos).is(FluidTags.WATER) || this.entity.level().getFluidState(feetPos.above()).is(FluidTags.WATER);
        }

        private void noteRouteFailure() {
            if (this.recovery.failedTicks == 0) {
                this.recovery.failedTicks = 1;
            }
        }

        private void clearRouteFailure() {
            this.recovery.failedTicks = 0;
            this.route.destinationRetryTicks = 0;
        }

        private void beginRecovery(ServerLevel level) {
            this.recovery.search = NavigableLandScanner.begin(level, this.entity.blockPosition());
            this.recovery.failedTicks = 0;
            this.recovery.land = Set.of();
            this.recovery.target = null;
            this.recovery.ticks = 0;
            this.phase = Phase.RECOVERING;
            this.entity.setSprinting(false);
            this.entity.getMimicLookController().stopLooking();
            this.entity.getMimicPathController().stop();
            this.entity.getNavigation().stop();
            LOGGER.info("[Spatial Audio Sequence] Entity {} began incremental navigable-land recovery scan", (Object)this.entity.getUUID());
        }

        private void tickRecovery(ServerLevel level) {
            ++this.recovery.ticks;
            if (this.recovery.search != null) {
                NavigableLandScanner.Result result = this.recovery.search.advance(1024);
                if (result == null) {
                    return;
                }
                this.recovery.search = null;
                if (result.blocks().isEmpty()) {
                    LOGGER.info("[Spatial Audio Sequence] Entity {} found no navigable land within {} blocks; loiter recovery will retry", (Object)this.entity.getUUID(), (Object)100);
                    this.recovery.failedTicks = 1;
                    this.recovery.ticks = 0;
                    this.phase = Phase.STARTING_LOOKS;
                    return;
                }
                this.recovery.land = Set.copyOf(result.blocks());
                BlockPos entityFeet = this.entity.blockPosition();
                BlockPos selectedFloor = result.blocks().stream().min(Comparator.comparingDouble(pos -> pos.distSqr((Vec3i)entityFeet))).orElse(result.blocks().get(0));
                this.recovery.target = selectedFloor.above().immutable();
                this.entity.getMimicPathController().setCommand(MimicPathCommand.goToBreaking(this.recovery.target, 1.0));
                LOGGER.info("[Spatial Audio Sequence] Entity {} began navigable-land recovery toward {} using a {}-block set{}", (Object)this.entity.getUUID(), (Object)this.recovery.target, (Object)result.blocks().size(), (Object)(result.largeSetFound() ? "" : " (largest available; no large set found)"));
                return;
            }
            BlockPos supportingBlock = this.entity.blockPosition().below();
            if (this.recovery.land.contains(supportingBlock)) {
                LOGGER.info("[Spatial Audio Sequence] Entity {} reached connected navigable land at {}", (Object)this.entity.getUUID(), (Object)supportingBlock);
                this.entity.getMimicPathController().stop();
                this.route.anchor = this.entity.blockPosition().immutable();
                this.recovery.target = null;
                this.recovery.land = Set.of();
                this.recovery.ticks = 0;
                this.clearRouteFailure();
                this.phase = Phase.STARTING_LOOKS;
                return;
            }
            if (this.recovery.ticks >= 2400) {
                LOGGER.info("[Spatial Audio Sequence] Entity {} timed out while digging/building toward navigable land; rescanning", (Object)this.entity.getUUID());
                this.entity.getMimicPathController().stop();
                this.recovery.target = null;
                this.recovery.land = Set.of();
                this.recovery.ticks = 0;
                this.recovery.failedTicks = 40;
                this.beginRecovery(level);
            }
        }

        private void tickPreparing() {
            if (this.route.target == null) {
                this.phase = Phase.PICKING_SPOT;
                return;
            }
            if (this.gaze.preMovePoint != null) {
                this.entity.getLookControl().setLookAt(this.gaze.preMovePoint.x, this.gaze.preMovePoint.y, this.gaze.preMovePoint.z, 50.0f, 50.0f);
            }
            --this.gaze.preMoveTicks;
            if (this.gaze.preMoveTicks > 0) {
                return;
            }
            this.beginMoving();
        }

        private void beginMoving() {
            boolean shouldSprint;
            if (this.route.target == null) {
                this.entity.setSprinting(false);
                this.phase = Phase.PICKING_SPOT;
                return;
            }
            this.route.travelTicks = 0;
            this.route.jumpCooldown = 0;
            this.phase = Phase.MOVING;
            boolean bl = shouldSprint = this.isLoiter2Active() || this.route.sprinting;
            double movementSpeed = this.isLoiter2Active() ? 1.1 : (shouldSprint ? 1.1 : 1.0);
            this.entity.setSprinting(shouldSprint);
            this.entity.getMimicPathController().setCommand(MimicPathCommand.goNear(this.route.target, 1, movementSpeed));
        }

        private void tickSprintJump() {
            if (!this.isLoiter2Active()) {
                return;
            }
        }

        private Vec3 pickPreMoveLook(BlockPos destination) {
            Vec3 eyePosition = this.entity.getEyePosition();
            Vec3 destinationCenter = new Vec3((double)destination.getX() + 0.5, (double)destination.getY() + 1.0, (double)destination.getZ() + 0.5);
            Vec3 horizontalDirection = new Vec3(destinationCenter.x - eyePosition.x, 0.0, destinationCenter.z - eyePosition.z);
            horizontalDirection = horizontalDirection.lengthSqr() < 1.0E-4 ? Vec3.directionFromRotation((float)0.0f, (float)this.entity.yHeadRot) : horizontalDirection.normalize();
            Vec3 sidewaysDirection = new Vec3(-horizontalDirection.z, 0.0, horizontalDirection.x);
            double forwardDistance = this.randomRange(4.0, 9.0);
            double sidewaysOffset = this.randomRange(-2.0, 2.0);
            double verticalOffset = this.randomRange(-1.25, 0.1);
            return eyePosition.add(horizontalDirection.scale(forwardDistance)).add(sidewaysDirection.scale(sidewaysOffset)).add(0.0, verticalOffset, 0.0);
        }

        private Vec3 pickTravelLook(BlockPos destination) {
            Vec3 eyePosition = this.entity.getEyePosition();
            Vec3 destinationCenter = new Vec3((double)destination.getX() + 0.5, (double)destination.getY() + 1.0, (double)destination.getZ() + 0.5);
            Vec3 direction = destinationCenter.subtract(eyePosition);
            Vec3 horizontalDirection = new Vec3(direction.x, 0.0, direction.z);
            horizontalDirection = horizontalDirection.lengthSqr() < 1.0E-4 ? Vec3.directionFromRotation((float)0.0f, (float)this.entity.yHeadRot) : horizontalDirection.normalize();
            Vec3 sidewaysDirection = new Vec3(-horizontalDirection.z, 0.0, horizontalDirection.x);
            double forwardDistance = this.randomRange(4.0, 9.0);
            double sidewaysOffset = this.randomRange(-2.5, 2.5);
            double verticalOffset = this.randomRange(-1.5, 0.75);
            return eyePosition.add(horizontalDirection.scale(forwardDistance)).add(sidewaysDirection.scale(sidewaysOffset)).add(0.0, verticalOffset, 0.0);
        }

        private int randomBetween(int min, int max) {
            return min + this.entity.getRandom().nextInt(max - min + 1);
        }

        private double randomRange(double min, double max) {
            return min + this.entity.getRandom().nextDouble() * (max - min);
        }

        public boolean reactToLoudNoise(ServerPlayer player, double peakDecibels) {
            if (player == null || player.level() != this.entity.level() || !player.isAlive() || player.isRemoved() || player.isSpectator() || this.style != Style.NORMAL || this.entity.distanceToSqr((Entity)player) > 400.0 || this.gaze.noiseCooldown > 0 || this.entity.getRandom().nextDouble() >= 0.3) {
                return false;
            }
            this.gaze.noiseCooldown = 2400;
            this.entity.getMimicPathController().setCommand(MimicPathCommand.stop());
            this.entity.getNavigation().stop();
            this.entity.setSprinting(false);
            this.route.target = null;
            this.route.travelTicks = 0;
            this.gaze.player = player;
            this.gaze.reactingToNoise = true;
            this.gaze.point = player.getEyePosition();
            this.gaze.ticks = this.randomBetween(60, 300);
            this.entity.getMimicLookController().lookAtEntity((Entity)player, this.gaze.ticks);
            this.gaze.looksRemaining = Math.max(1, this.gaze.looksRemaining);
            this.gaze.gradual = true;
            this.gaze.headYaw = this.entity.yHeadRot;
            this.gaze.pitch = this.entity.getXRot();
            this.phase = Phase.LOOKING;
            LOGGER.info("[Spatial Audio Noise] Entity {} heard {} at {} dBFS and will look for {} ticks", (Object)this.entity.getUUID(), (Object)player.getGameProfile().getName(), (Object)String.format(Locale.ROOT, "%.1f", peakDecibels), (Object)this.gaze.ticks);
            return true;
        }

        public void clear() {
            this.clearState();
            this.mode = MimicSequence.IDLE;
            this.style = Style.NORMAL;
        }

        private void stopCurrentSequence() {
            this.clear();
        }

        private BlockPos findUsableStandingPosition(BlockPos initialPos) {
            Level level = this.entity.level();
            if (!(level instanceof ServerLevel)) {
                return null;
            }
            ServerLevel level2 = (ServerLevel)level;
            return SequenceWorldChecks.findStandingPosition(level2, initialPos);
        }

        private List<HallwayLook> scanHallways(ServerLevel level) {
            return HallwayScanner.scan(this.entity, level);
        }

        private void clearState() {
            this.phase = Phase.NONE;
            this.route.anchor = null;
            this.route.target = null;
            this.route.travelTicks = 0;
            this.route.sprinting = false;
            this.recovery.failedTicks = 0;
            this.recovery.ticks = 0;
            this.recovery.target = null;
            this.recovery.land = Set.of();
            this.recovery.search = null;
            this.gaze.looksRemaining = 0;
            this.gaze.point = null;
            this.gaze.ticks = 0;
            this.gaze.preMovePoint = null;
            this.gaze.preMoveTicks = 0;
            this.gaze.gradual = false;
            this.gaze.headYaw = 0.0f;
            this.gaze.pitch = 0.0f;
            this.entity.setSprinting(false);
            this.route.jumpCooldown = 0;
            this.gaze.focus = 0;
            this.gaze.player = null;
            this.gaze.reactingToNoise = false;
            this.route.waitTicks = 0;
            this.route.destinationRetryTicks = 0;
        }

        private static final class RouteState {
            private BlockPos anchor;
            private BlockPos target;
            private int travelTicks;
            private int waitTicks;
            private int jumpCooldown;
            private int destinationRetryTicks;
            private boolean sprinting;

            private RouteState() {
            }
        }

        private static final class GazeState {
            private int looksRemaining;
            private Vec3 point;
            private int ticks;
            private Vec3 preMovePoint;
            private int preMoveTicks;
            private Float lastHallwayYaw;
            private boolean gradual;
            private float headYaw;
            private float pitch;
            private float yawSpeed;
            private float pitchSpeed;
            private ServerPlayer player;
            private boolean reactingToNoise;
            private int noiseCooldown;
            private int focus;

            private GazeState() {
            }
        }

        private static final class RecoveryState {
            private int failedTicks;
            private int ticks;
            private BlockPos target;
            private Set<BlockPos> land = Set.of();
            private NavigableLandScanner.Search search;

            private RecoveryState() {
            }
        }

        private static enum Style {
            NORMAL,
            HALLWAY_WATCH,
            SPRINT_JUMP,
            STANDING;

        }
    }

    public static final class FOLLOW {
        private static final Logger LOGGER = LogManager.getLogger();
        private static final double SPRINT_DISTANCE = 25.0;
        private static final double ARRIVAL_DISTANCE = 6.0;
        private static final int MIN_FOLLOW_TIME = 600;
        private static final int MAX_FOLLOW_TIME = 3600;
        private static final int MAX_ARRIVAL_TIME = 1800;
        private static final int COMMAND_REFRESH = 20;
        private static final String PLAYER_NBT = "following_player";
        private final mimicv3Entity entity;
        private Stage stage = Stage.NONE;
        private UUID playerUuid;
        private int targetRange = 4;
        private boolean stopWhenReached;
        private int arrivalTicks;
        private int ticksRemaining;
        private int refreshTicks;

        public FOLLOW(mimicv3Entity entity) {
            this.entity = entity;
        }

        public boolean start(Player player, int requestedRange, boolean stopWhenReached) {
            if (!(this.entity.level() instanceof ServerLevel) || player == null || !player.isAlive() || player.isSpectator()) {
                return false;
            }
            this.clear();
            this.stage = Stage.ARRIVING;
            this.playerUuid = player.getUUID();
            this.targetRange = requestedRange;
            this.stopWhenReached = stopWhenReached;
            this.entity.getPersistentData().putUUID(PLAYER_NBT, this.playerUuid);
            this.entity.getMimicLookController().stopLooking();
            this.issueCommand(player);
            LOGGER.info("[Spatial Audio Sequence] Entity {} traveling to followed player {} ({})", (Object)this.entity.getUUID(), (Object)player.getName().getString(), (Object)this.playerUuid);
            return true;
        }

        public boolean tick() {
            ServerPlayer player = this.resolvePlayer();
            if (player == null) {
                LOGGER.info("[Spatial Audio Sequence] Entity {} stopped following because the player is unavailable", (Object)this.entity.getUUID());
                return false;
            }
            return switch (this.stage.ordinal()) {
                default -> throw new MatchException(null, null);
                case 1 -> this.tickArriving(player);
                case 2 -> this.tickFollowing(player);
                case 0 -> false;
            };
        }

        public void clear() {
            this.stage = Stage.NONE;
            this.playerUuid = null;
            this.refreshTicks = 0;
            this.ticksRemaining = 0;
            this.arrivalTicks = 0;
            this.targetRange = 4;
            this.stopWhenReached = false;
            this.entity.getPersistentData().remove(PLAYER_NBT);
            this.entity.getMimicPathController().setCommand(MimicPathCommand.stop());
            this.entity.getNavigation().stop();
            this.entity.setSprinting(false);
        }

        public int getTicksRemaining() {
            return this.ticksRemaining;
        }

        public boolean hasReachedPlayer() {
            return this.stage == Stage.FOLLOWING;
        }

        private boolean tickArriving(ServerPlayer player) {
            boolean canFinish;
            ++this.arrivalTicks;
            this.refreshCommand((Player)player);
            double arrivalDistance = this.stopWhenReached ? (double)this.targetRange : 6.0;
            boolean bl = canFinish = !this.stopWhenReached || this.entity.hasLineOfSight((Entity)player);
            if ((double)this.entity.distanceTo((Entity)player) <= arrivalDistance && canFinish) {
                if (this.stopWhenReached) {
                    LOGGER.info("[Spatial Audio Sequence] Entity {} reached tracking target {} within {} blocks", (Object)this.entity.getUUID(), (Object)player.getName().getString(), (Object)this.targetRange);
                    return false;
                }
                this.stage = Stage.FOLLOWING;
                this.ticksRemaining = this.randomBetween(600, 3600);
                this.refreshTicks = 0;
                this.issueCommand((Player)player);
                LOGGER.info("[Spatial Audio Sequence] Entity {} reached player {} and will continue following for {} seconds", (Object)this.entity.getUUID(), (Object)player.getName().getString(), (Object)(this.ticksRemaining / 20));
                return true;
            }
            if (!this.stopWhenReached && this.arrivalTicks >= 1800) {
                LOGGER.info("[Spatial Audio Sequence] Entity {} could not reach followed player {}", (Object)this.entity.getUUID(), (Object)player.getName().getString());
                return false;
            }
            return true;
        }

        private boolean tickFollowing(ServerPlayer player) {
            --this.ticksRemaining;
            this.refreshCommand((Player)player);
            if (this.ticksRemaining > 0) {
                return true;
            }
            LOGGER.info("[Spatial Audio Sequence] Entity {} completed follow-player sequence for {}", (Object)this.entity.getUUID(), (Object)player.getName().getString());
            return false;
        }

        private void issueCommand(Player player) {
            boolean sprinting = (double)this.entity.distanceTo((Entity)player) > 25.0;
            double speed = sprinting ? 1.1 : 1.0;
            this.entity.setSprinting(sprinting);
            this.entity.getMimicPathController().setCommand(this.stopWhenReached ? MimicPathCommand.followBreaking((Entity)player, this.targetRange, speed) : MimicPathCommand.follow((Entity)player, this.targetRange, speed));
            this.refreshTicks = 20;
        }

        private void refreshCommand(Player player) {
            if (--this.refreshTicks <= 0) {
                this.issueCommand(player);
            }
        }

        private ServerPlayer resolvePlayer() {
            Level level;
            if (this.playerUuid == null || !((level = this.entity.level()) instanceof ServerLevel)) {
                return null;
            }
            ServerLevel level2 = (ServerLevel)level;
            ServerPlayer player = level2.getServer().getPlayerList().getPlayer(this.playerUuid);
            if (player == null || !player.isAlive() || player.isSpectator() || player.level() != this.entity.level()) {
                return null;
            }
            return player;
        }

        private int randomBetween(int min, int max) {
            return min + this.entity.getRandom().nextInt(max - min + 1);
        }

        private static enum Stage {
            NONE,
            ARRIVING,
            FOLLOWING;

        }
    }

    public static final class STAND {
        private static final Logger LOGGER = LogManager.getLogger();
        private static final int LOUD_NOISE_COOLDOWN = 2400;
        private static final float MAX_PLAYER_TURN = 90.0f;
        private final mimicv3Entity entity;
        private int focus;
        private int lookTicks;
        private int looksRemaining;
        private int loudNoiseCooldownTicks;
        private Vec3 lookPoint;
        private ServerPlayer playerTarget;
        private boolean loudNoiseLook;
        private float controlledYaw;
        private float controlledPitch;

        public STAND(mimicv3Entity entity) {
            this.entity = entity;
        }

        public boolean start(int requestedFocus) {
            Level level = this.entity.level();
            if (!(level instanceof ServerLevel)) {
                return false;
            }
            ServerLevel level2 = (ServerLevel)level;
            this.clear();
            this.focus = Mth.clamp((int)requestedFocus, (int)0, (int)3);
            this.controlledYaw = this.entity.yHeadRot;
            this.controlledPitch = this.entity.getXRot();
            this.stopMoving();
            this.entity.getMimicLookController().stopLooking();
            this.beginLookSet(level2);
            LOGGER.info("[Spatial Audio Sequence] Entity {} started standing still with focus {} and player-stare chance {}%", (Object)this.entity.getUUID(), (Object)this.focus, (Object)Math.round(this.playerStareChance() * 100.0));
            return true;
        }

        public boolean tick() {
            Level level = this.entity.level();
            if (!(level instanceof ServerLevel)) {
                return false;
            }
            ServerLevel level2 = (ServerLevel)level;
            this.stopMoving();
            if (this.playerTarget != null) {
                if (!this.validPlayerTarget(this.playerTarget)) {
                    this.finishLook(level2);
                    return true;
                }
                this.lookPoint = this.playerTarget.getEyePosition();
            }
            if (this.lookPoint == null) {
                this.beginNextLook(level2);
                return true;
            }
            if (!this.loudNoiseLook) {
                this.turnToward(this.lookPoint);
            }
            if (--this.lookTicks <= 0) {
                this.finishLook(level2);
            }
            return true;
        }

        public void tickCooldown() {
            if (this.loudNoiseCooldownTicks > 0) {
                --this.loudNoiseCooldownTicks;
            }
        }

        public boolean reactToLoudNoise(ServerPlayer player, double peakDecibels) {
            if (player == null || player.level() != this.entity.level() || !player.isAlive() || player.isRemoved() || player.isSpectator() || this.entity.distanceToSqr((Entity)player) > 400.0 || this.loudNoiseCooldownTicks > 0 || this.entity.getRandom().nextDouble() >= 0.3) {
                return false;
            }
            this.loudNoiseCooldownTicks = 2400;
            this.stopMoving();
            this.playerTarget = player;
            this.loudNoiseLook = true;
            this.lookPoint = player.getEyePosition();
            this.lookTicks = this.random(60, 300);
            this.looksRemaining = Math.max(1, this.looksRemaining);
            this.entity.getMimicLookController().lookAtEntity((Entity)player, this.lookTicks);
            LOGGER.info("[Spatial Audio Noise] Entity {} heard {} at {} dBFS and will look for {} ticks", (Object)this.entity.getUUID(), (Object)player.getGameProfile().getName(), (Object)String.format(Locale.ROOT, "%.1f", peakDecibels), (Object)this.lookTicks);
            return true;
        }

        public void clear() {
            this.focus = 0;
            this.lookTicks = 0;
            this.looksRemaining = 0;
            this.lookPoint = null;
            this.playerTarget = null;
            this.loudNoiseLook = false;
            this.controlledYaw = 0.0f;
            this.controlledPitch = 0.0f;
        }

        private void beginLookSet(ServerLevel level) {
            this.looksRemaining = this.random(1, Math.max(1, 4));
            this.beginNextLook(level);
        }

        private void beginNextLook(ServerLevel level) {
            if (this.looksRemaining <= 0) {
                this.looksRemaining = this.random(1, Math.max(1, 4));
            }
            this.playerTarget = this.entity.getRandom().nextDouble() < this.playerStareChance() ? this.choosePlayer(level) : null;
            this.loudNoiseLook = false;
            this.lookPoint = this.playerTarget != null ? this.playerTarget.getEyePosition() : this.chooseLookPoint();
            this.lookTicks = this.random(60, 300);
            this.controlledYaw = this.entity.yHeadRot;
            this.controlledPitch = this.entity.getXRot();
            if (this.playerTarget != null) {
                LOGGER.debug("[Spatial Audio Sequence] Entity {} staring at player {} for {} ticks", (Object)this.entity.getUUID(), (Object)this.playerTarget.getGameProfile().getName(), (Object)this.lookTicks);
            } else {
                LOGGER.debug("[Spatial Audio Sequence] Entity {} looking at {} for {} ticks; {} look cases remain", (Object)this.entity.getUUID(), (Object)this.lookPoint, (Object)this.lookTicks, (Object)this.looksRemaining);
            }
        }

        private void finishLook(ServerLevel level) {
            if (this.loudNoiseLook) {
                this.entity.getMimicLookController().stopLooking();
            }
            --this.looksRemaining;
            this.lookPoint = null;
            this.playerTarget = null;
            this.loudNoiseLook = false;
            this.lookTicks = 0;
            this.beginNextLook(level);
        }

        private ServerPlayer choosePlayer(ServerLevel level) {
            double maxDistance = 10000.0;
            double ignoreAngleDistance = 1225.0;
            ArrayList<ServerPlayer> choices = new ArrayList<ServerPlayer>();
            for (ServerPlayer player : level.players()) {
                double distance;
                if (!player.isAlive() || player.isRemoved() || player.isSpectator() || (distance = this.entity.distanceToSqr((Entity)player)) > maxDistance || !this.entity.hasLineOfSight((Entity)player) || distance > ignoreAngleDistance && Math.abs(Mth.wrapDegrees((float)(this.yawToward(player.getEyePosition()) - this.entity.yHeadRot))) > 90.0f) continue;
                choices.add(player);
            }
            return choices.isEmpty() ? null : (ServerPlayer)choices.get(this.entity.getRandom().nextInt(choices.size()));
        }

        private boolean validPlayerTarget(ServerPlayer player) {
            if (!player.isAlive() || player.isRemoved() || player.isSpectator()) {
                return false;
            }
            if (this.entity.distanceToSqr((Entity)player) > 10000.0) {
                return false;
            }
            return this.loudNoiseLook || this.entity.hasLineOfSight((Entity)player);
        }

        private Vec3 chooseLookPoint() {
            int z;
            int x;
            boolean atOrBelow;
            Vec3 eye = this.entity.getEyePosition();
            boolean bl = atOrBelow = this.entity.getRandom().nextDouble() < 0.7;
            while ((x = this.random(-10, 10)) * x + (z = this.random(-10, 10)) * z < 4 || x * x + z * z > 100) {
            }
            int y = atOrBelow ? this.random(-6, 0) : this.random(1, 8);
            Vec3 point = eye.add((double)x, (double)y, (double)z);
            if (MimicSetupStore.getSpawnMode().usesJimsMine() && point.y > eye.y) {
                double horizontal = Math.sqrt(x * x + z * z);
                double maximumRise = Math.tan(Math.toRadians(5.0)) * horizontal;
                point = new Vec3(point.x, eye.y + Math.min((double)y, maximumRise), point.z);
            }
            return point;
        }

        private void turnToward(Vec3 point) {
            Vec3 eye = this.entity.getEyePosition();
            double dx = point.x - eye.x;
            double dy = point.y - eye.y;
            double dz = point.z - eye.z;
            double horizontal = Math.sqrt(dx * dx + dz * dz);
            float wantedYaw = this.yawToward(point);
            wantedYaw = this.entity.yBodyRot + Mth.clamp((float)Mth.wrapDegrees((float)(wantedYaw - this.entity.yBodyRot)), (float)-75.0f, (float)75.0f);
            float wantedPitch = (float)(-Mth.atan2((double)dy, (double)horizontal) * 57.29577951308232);
            if (MimicSetupStore.getSpawnMode().usesJimsMine()) {
                wantedPitch = Math.max(wantedPitch, -5.0f);
            }
            this.controlledYaw = Mth.approachDegrees((float)this.controlledYaw, (float)wantedYaw, (float)Math.max(3.0f, 1.4f + this.entity.getRandom().nextFloat() * 4.1f));
            this.controlledPitch = Mth.approachDegrees((float)this.controlledPitch, (float)wantedPitch, (float)Math.max(2.5f, 1.0f + this.entity.getRandom().nextFloat() * 4.5f));
            this.entity.setYHeadRot(this.controlledYaw);
            this.entity.setXRot(Mth.clamp((float)this.controlledPitch, (float)-80.0f, (float)80.0f));
        }

        private float yawToward(Vec3 point) {
            Vec3 eye = this.entity.getEyePosition();
            return (float)(Mth.atan2((double)(point.z - eye.z), (double)(point.x - eye.x)) * 57.29577951308232) - 90.0f;
        }

        private double playerStareChance() {
            return switch (this.focus) {
                case 1 -> 0.2;
                case 2 -> 0.4;
                case 3 -> 0.6;
                default -> 0.1;
            };
        }

        private void stopMoving() {
            this.entity.setSprinting(false);
            this.entity.getMimicPathController().setCommand(MimicPathCommand.stop());
            this.entity.getNavigation().stop();
        }

        private int random(int min, int max) {
            return min + this.entity.getRandom().nextInt(max - min + 1);
        }
    }

    public static final class MOVEMENT_CLIP {
        private static final Logger LOGGER = LogManager.getLogger();
        private static final int COOLDOWN = 2400;
        private final mimicv3Entity entity;
        private final Map<Integer, Integer> cooldowns = new HashMap<Integer, Integer>();
        private int activeClipNumber;

        public MOVEMENT_CLIP(mimicv3Entity entity) {
            this.entity = entity;
        }

        public void tickCooldowns() {
            this.cooldowns.replaceAll((clipNumber, ticks) -> ticks - 1);
            this.cooldowns.entrySet().removeIf(entry -> (Integer)entry.getValue() <= 0);
        }

        public boolean start() {
            ArrayList<MovementClip> clips;
            UUID playerUuid = this.entity.getMimickedPlayerUuid();
            if (playerUuid == null) {
                return false;
            }
            try {
                clips = new ArrayList<MovementClip>(MovementClipStore.getAll(playerUuid, this.entity.getMimickedPlayerName()));
            }
            catch (IOException exception) {
                LOGGER.warn("[Spatial Audio Movement Clip] Could not load clips for entity {}", (Object)this.entity.getUUID(), (Object)exception);
                return false;
            }
            Collections.shuffle(clips, new Random(this.entity.getRandom().nextLong()));
            for (MovementClip clip : clips) {
                if (this.cooldowns.getOrDefault(clip.clipNumber, 0) > 0 || !this.entity.canPlayMovementClip(clip)) continue;
                this.activeClipNumber = clip.clipNumber;
                if (!this.entity.playMovementClipAsSequence(clip)) {
                    this.activeClipNumber = 0;
                    continue;
                }
                LOGGER.info("[Spatial Audio Movement Clip] Entity {} selected player clip {} as a sequence", (Object)this.entity.getUUID(), (Object)clip.clipNumber);
                return true;
            }
            return false;
        }

        public boolean isStillPlaying() {
            if (this.entity.isPlayingMovementClip()) {
                return true;
            }
            this.finishAndStartCooldown();
            return false;
        }

        public void cancel() {
            this.entity.cancelMovementClip();
            this.finishAndStartCooldown();
        }

        private void finishAndStartCooldown() {
            if (this.activeClipNumber > 0) {
                this.cooldowns.put(this.activeClipNumber, 2400);
                LOGGER.info("[Spatial Audio Movement Clip] Entity {} put clip {} on cooldown for {} ticks", (Object)this.entity.getUUID(), (Object)this.activeClipNumber, (Object)2400);
            }
            this.activeClipNumber = 0;
        }
    }

    public static final class LOADED_MOVEMENT {
        private static final Logger LOGGER = LogManager.getLogger();
        private static final int LIBRARY_SIZE = 25;
        private static final int COOLDOWN = 2400;
        private static final float BODY_TURN_SPEED = 6.0f;
        private static final float HEAD_TURN_SPEED = 9.0f;
        private static final float PITCH_SPEED = 4.0f;
        private static final float TURN_EPSILON = 1.5f;
        private static final int MAX_ALIGNMENT_TICKS = 60;
        private final mimicv3Entity entity;
        private final Map<String, Integer> cooldowns = new HashMap<String, Integer>();
        private MovementClip selectedClip;
        private String selectedClipId;
        private float targetBodyYaw;
        private float targetHeadYaw;
        private float targetPitch;
        private boolean playbackStarted;
        private int alignmentTicks;

        public LOADED_MOVEMENT(mimicv3Entity entity) {
            this.entity = entity;
        }

        public void tickCooldowns() {
            this.cooldowns.replaceAll((clipId, ticks) -> ticks - 1);
            this.cooldowns.entrySet().removeIf(entry -> (Integer)entry.getValue() <= 0);
        }

        public boolean start() {
            ArrayList<MovementClipStore.PrerecordedClip> candidates;
            try {
                candidates = new ArrayList<MovementClipStore.PrerecordedClip>(MovementClipStore.getPrerecordedClips(MovementClipStore.PrerecordedKind.LOADED, 25));
            }
            catch (IOException exception) {
                LOGGER.warn("[Mimic Loaded Movement] Could not load the movement library for entity {}", (Object)this.entity.getUUID(), (Object)exception);
                return false;
            }
            Collections.shuffle(candidates, new Random(this.entity.getRandom().nextLong()));
            for (MovementClipStore.PrerecordedClip candidate : candidates) {
                MovementClip clip = candidate.clip();
                if (clip == null || clip.frames == null || clip.frames.isEmpty() || this.cooldowns.getOrDefault(candidate.id(), 0) > 0) continue;
                MovementClip.Frame first = clip.frames.get(0);
                float startingBodyYaw = Mth.wrapDegrees((float)first.bodyYaw);
                if (!this.entity.canPlayMovementClipAtBodyYaw(clip, startingBodyYaw)) continue;
                this.selectedClip = clip;
                this.selectedClipId = candidate.id();
                this.targetBodyYaw = startingBodyYaw;
                this.targetHeadYaw = Mth.wrapDegrees((float)first.headYaw);
                this.targetPitch = Mth.clamp((float)first.pitch, (float)-90.0f, (float)90.0f);
                this.playbackStarted = false;
                this.alignmentTicks = 0;
                this.entity.getNavigation().stop();
                this.entity.getMimicPathController().stop();
                this.entity.getMimicLookController().stopLooking();
                this.entity.clearWalkingGaze();
                LOGGER.info("[Mimic Loaded Movement] Entity {} selected library clip {} and is swiveling from body yaw {} to {}", (Object)this.entity.getUUID(), (Object)candidate.libraryNumber(), (Object)Float.valueOf(this.entity.yBodyRot), (Object)Float.valueOf(this.targetBodyYaw));
                return true;
            }
            LOGGER.info("[Mimic Loaded Movement] Entity {} found no available library clip with enough room", (Object)this.entity.getUUID());
            this.clearSelection();
            return false;
        }

        public boolean tick() {
            boolean pitchReady;
            if (this.selectedClip == null) {
                return false;
            }
            if (this.playbackStarted) {
                if (this.entity.isPlayingMovementClip()) {
                    return true;
                }
                this.finishAndStartCooldown();
                return false;
            }
            this.entity.getNavigation().stop();
            this.entity.getMimicPathController().stop();
            ++this.alignmentTicks;
            float nextBodyYaw = Mth.approachDegrees((float)this.entity.yBodyRot, (float)this.targetBodyYaw, (float)6.0f);
            float nextHeadYaw = Mth.approachDegrees((float)this.entity.getYHeadRot(), (float)this.targetHeadYaw, (float)9.0f);
            float nextPitch = Mth.approach((float)this.entity.getXRot(), (float)this.targetPitch, (float)4.0f);
            this.entity.yBodyRotO = this.entity.yBodyRot;
            this.entity.setYBodyRot(nextBodyYaw);
            this.entity.setYRot(nextBodyYaw);
            this.entity.setYHeadRot(nextHeadYaw);
            this.entity.setXRot(nextPitch);
            boolean bodyReady = Math.abs(Mth.wrapDegrees((float)(this.targetBodyYaw - nextBodyYaw))) <= 1.5f;
            boolean headReady = Math.abs(Mth.wrapDegrees((float)(this.targetHeadYaw - nextHeadYaw))) <= 1.5f;
            boolean bl = pitchReady = Math.abs(this.targetPitch - nextPitch) <= 1.5f;
            if (!(bodyReady && headReady && pitchReady || this.alignmentTicks >= 60)) {
                return true;
            }
            if (!(this.alignmentTicks < 60 || bodyReady && headReady && pitchReady)) {
                LOGGER.warn("[Mimic Loaded Movement] Entity {} reached the swivel time limit for clip {}; forcing playback to prevent a movement lock", (Object)this.entity.getUUID(), (Object)this.selectedClip.clipNumber);
            }
            this.entity.setYBodyRot(this.targetBodyYaw);
            this.entity.setYRot(this.targetBodyYaw);
            this.entity.setYHeadRot(this.targetHeadYaw);
            this.entity.setXRot(this.targetPitch);
            if (!this.entity.playMovementClipAsSequence(this.selectedClip)) {
                LOGGER.info("[Mimic Loaded Movement] Entity {} could not start clip {} after swiveling", (Object)this.entity.getUUID(), (Object)this.selectedClip.clipNumber);
                this.clearSelection();
                return false;
            }
            this.playbackStarted = true;
            LOGGER.info("[Mimic Loaded Movement] Entity {} finished swiveling and started library clip {}", (Object)this.entity.getUUID(), (Object)this.selectedClip.clipNumber);
            return true;
        }

        public void cancel() {
            if (this.playbackStarted) {
                this.entity.cancelMovementClip();
                this.finishAndStartCooldown();
                return;
            }
            this.clearSelection();
        }

        private void finishAndStartCooldown() {
            if (this.selectedClipId != null) {
                this.cooldowns.put(this.selectedClipId, 2400);
                LOGGER.info("[Mimic Loaded Movement] Entity {} put library clip {} on cooldown for {} ticks", (Object)this.entity.getUUID(), (Object)(this.selectedClip == null ? -1 : this.selectedClip.clipNumber), (Object)2400);
            }
            this.clearSelection();
        }

        private void clearSelection() {
            this.selectedClip = null;
            this.selectedClipId = null;
            this.playbackStarted = false;
            this.alignmentTicks = 0;
        }
    }

    public static final class LOADED_LOOK {
        private static final Logger LOGGER = LogManager.getLogger();
        private static final int COOLDOWN = 2400;
        private static final int MIN_CLIPS = 1;
        private static final int MAX_CLIPS = 3;
        private static final float BODY_TURN_SPEED = 6.0f;
        private static final float HEAD_TURN_SPEED = 9.0f;
        private static final float PITCH_SPEED = 4.0f;
        private static final float TURN_EPSILON = 1.5f;
        private static final int MAX_ALIGNMENT_TICKS = 60;
        private final mimicv3Entity entity;
        private final Map<String, Integer> cooldowns = new HashMap<String, Integer>();
        private List<MovementClipStore.PrerecordedClip> chosenClips = List.of();
        private MovementClipStore.PrerecordedClip currentClip;
        private int nextClipIndex;
        private float targetBodyYaw;
        private float targetHeadYaw;
        private float targetPitch;
        private boolean playbackStarted;
        private int frameIndex;
        private int alignmentTicks;

        public LOADED_LOOK(mimicv3Entity entity) {
            this.entity = entity;
        }

        public void tickCooldowns() {
            this.cooldowns.replaceAll((clipId, ticks) -> ticks - 1);
            this.cooldowns.entrySet().removeIf(entry -> (Integer)entry.getValue() <= 0);
        }

        public boolean start() {
            ArrayList<MovementClipStore.PrerecordedClip> library;
            try {
                library = new ArrayList<MovementClipStore.PrerecordedClip>(MovementClipStore.getPrerecordedClips(MovementClipStore.PrerecordedKind.LOADED_LOOK, Integer.MAX_VALUE));
            }
            catch (IOException exception) {
                LOGGER.warn("[Mimic Loaded Look] Could not load the look library for entity {}", (Object)this.entity.getUUID(), (Object)exception);
                return false;
            }
            Collections.shuffle(library, new Random(this.entity.getRandom().nextLong()));
            int wanted = this.randomBetween(1, 3);
            ArrayList<MovementClipStore.PrerecordedClip> available = new ArrayList<MovementClipStore.PrerecordedClip>(wanted);
            for (MovementClipStore.PrerecordedClip candidate : library) {
                float startingYaw;
                MovementClip clip = candidate.clip();
                if (clip == null || clip.frames == null || clip.frames.isEmpty() || this.cooldowns.getOrDefault(candidate.id(), 0) > 0 || !this.entity.canPlayMovementClipAtBodyYaw(clip, startingYaw = Mth.wrapDegrees((float)clip.frames.get((int)0).bodyYaw))) continue;
                available.add(candidate);
                if (available.size() < wanted) continue;
                break;
            }
            if (available.isEmpty()) {
                LOGGER.info("[Mimic Loaded Look] Entity {} found no available look clip with enough room", (Object)this.entity.getUUID());
                this.clear();
                return false;
            }
            this.chosenClips = List.copyOf(available);
            this.nextClipIndex = 0;
            LOGGER.info("[Mimic Loaded Look] Entity {} selected {} look clip(s): {}", (Object)this.entity.getUUID(), (Object)this.chosenClips.size(), this.chosenClips.stream().map(MovementClipStore.PrerecordedClip::libraryNumber).toList());
            return this.prepareNextClip();
        }

        public boolean tick() {
            boolean pitchReady;
            if (this.currentClip == null) {
                return false;
            }
            if (this.playbackStarted) {
                MovementClip clip = this.currentClip.clip();
                if (clip == null || clip.frames == null || this.frameIndex >= clip.frames.size()) {
                    this.finishCurrentClip();
                    return this.prepareNextClip();
                }
                MovementClip.Frame frame = clip.frames.get(this.frameIndex++);
                float bodyYaw = Mth.wrapDegrees((float)frame.bodyYaw);
                float headYaw = Mth.wrapDegrees((float)frame.headYaw);
                this.entity.yBodyRotO = this.entity.yBodyRot;
                this.entity.setYBodyRot(bodyYaw);
                this.entity.setYRot(bodyYaw);
                this.entity.setYHeadRot(headYaw);
                this.entity.setXRot(Mth.clamp((float)frame.pitch, (float)-90.0f, (float)90.0f));
                if (this.frameIndex >= clip.frames.size()) {
                    this.finishCurrentClip();
                    return this.prepareNextClip();
                }
                return true;
            }
            this.entity.getNavigation().stop();
            this.entity.getMimicPathController().stop();
            ++this.alignmentTicks;
            float nextBodyYaw = Mth.approachDegrees((float)this.entity.yBodyRot, (float)this.targetBodyYaw, (float)6.0f);
            float nextHeadYaw = Mth.approachDegrees((float)this.entity.getYHeadRot(), (float)this.targetHeadYaw, (float)9.0f);
            float nextPitch = Mth.approach((float)this.entity.getXRot(), (float)this.targetPitch, (float)4.0f);
            this.entity.yBodyRotO = this.entity.yBodyRot;
            this.entity.setYBodyRot(nextBodyYaw);
            this.entity.setYRot(nextBodyYaw);
            this.entity.setYHeadRot(nextHeadYaw);
            this.entity.setXRot(nextPitch);
            boolean bodyReady = Math.abs(Mth.wrapDegrees((float)(this.targetBodyYaw - nextBodyYaw))) <= 1.5f;
            boolean headReady = Math.abs(Mth.wrapDegrees((float)(this.targetHeadYaw - nextHeadYaw))) <= 1.5f;
            boolean bl = pitchReady = Math.abs(this.targetPitch - nextPitch) <= 1.5f;
            if (!(bodyReady && headReady && pitchReady || this.alignmentTicks >= 60)) {
                return true;
            }
            if (!(this.alignmentTicks < 60 || bodyReady && headReady && pitchReady)) {
                LOGGER.warn("[Mimic Loaded Look] Entity {} reached the swivel time limit for look clip {}; starting it without holding physics any longer", (Object)this.entity.getUUID(), (Object)this.currentClip.libraryNumber());
            }
            this.entity.setYBodyRot(this.targetBodyYaw);
            this.entity.setYRot(this.targetBodyYaw);
            this.entity.setYHeadRot(this.targetHeadYaw);
            this.entity.setXRot(this.targetPitch);
            this.playbackStarted = true;
            this.frameIndex = 0;
            LOGGER.info("[Mimic Loaded Look] Entity {} aligned and started look clip {}", (Object)this.entity.getUUID(), (Object)this.currentClip.libraryNumber());
            return true;
        }

        public void cancel() {
            if (this.playbackStarted && this.currentClip != null) {
                this.startCooldown(this.currentClip);
            }
            this.clear();
        }

        private boolean prepareNextClip() {
            while (this.nextClipIndex < this.chosenClips.size()) {
                MovementClipStore.PrerecordedClip candidate;
                MovementClip clip;
                if ((clip = (candidate = this.chosenClips.get(this.nextClipIndex++)).clip()) == null || clip.frames == null || clip.frames.isEmpty()) continue;
                MovementClip.Frame first = clip.frames.get(0);
                this.targetBodyYaw = Mth.wrapDegrees((float)first.bodyYaw);
                if (!this.entity.canPlayMovementClipAtBodyYaw(clip, this.targetBodyYaw)) continue;
                this.currentClip = candidate;
                this.targetHeadYaw = Mth.wrapDegrees((float)first.headYaw);
                this.targetPitch = Mth.clamp((float)first.pitch, (float)-90.0f, (float)90.0f);
                this.playbackStarted = false;
                this.frameIndex = 0;
                this.alignmentTicks = 0;
                this.entity.getNavigation().stop();
                this.entity.getMimicPathController().stop();
                this.entity.getMimicLookController().stopLooking();
                this.entity.clearWalkingGaze();
                LOGGER.info("[Mimic Loaded Look] Entity {} is aligning from body yaw {} to {} for look clip {}", (Object)this.entity.getUUID(), (Object)Float.valueOf(this.entity.yBodyRot), (Object)Float.valueOf(this.targetBodyYaw), (Object)candidate.libraryNumber());
                return true;
            }
            this.clear();
            return false;
        }

        private void finishCurrentClip() {
            if (this.currentClip != null) {
                this.startCooldown(this.currentClip);
            }
            this.currentClip = null;
            this.playbackStarted = false;
            this.frameIndex = 0;
            this.alignmentTicks = 0;
        }

        private void startCooldown(MovementClipStore.PrerecordedClip clip) {
            this.cooldowns.put(clip.id(), 2400);
            LOGGER.info("[Mimic Loaded Look] Entity {} put look clip {} on cooldown for {} ticks", (Object)this.entity.getUUID(), (Object)clip.libraryNumber(), (Object)2400);
        }

        private void clear() {
            this.chosenClips = List.of();
            this.currentClip = null;
            this.nextClipIndex = 0;
            this.playbackStarted = false;
            this.frameIndex = 0;
            this.alignmentTicks = 0;
        }

        private int randomBetween(int minimum, int maximum) {
            return minimum + this.entity.getRandom().nextInt(maximum - minimum + 1);
        }
    }

    record HallwayLook(Vec3 point, float yaw, double distance, String directionName) {
    }

    static final class HallwayScanner {
        private static final int DIRECTIONS = 8;
        private static final int SCAN_DISTANCE = 64;
        private static final double MIN_DISTANCE = 6.0;

        private HallwayScanner() {
        }

        public static List<HallwayLook> scan(mimicv3Entity entity, ServerLevel level) {
            ArrayList<HallwayLook> snapshot = new ArrayList<HallwayLook>();
            Vec3 eye = entity.getEyePosition();
            for (int directionIndex = 0; directionIndex < 8; ++directionIndex) {
                Vec3 sample;
                BlockPos samplePos;
                float yaw = (float)directionIndex * 45.0f;
                Vec3 direction = Vec3.directionFromRotation((float)0.0f, (float)yaw);
                Vec3 farthestPoint = eye;
                double farthestDistance = 0.0;
                for (double distance = 0.5; distance <= 64.0 && level.hasChunkAt(samplePos = BlockPos.containing((Position)(sample = eye.add(direction.scale(distance))))); distance += 0.5) {
                    BlockState state = level.getBlockState(samplePos);
                    if (!state.getCollisionShape((BlockGetter)level, samplePos).isEmpty()) {
                        farthestPoint = Vec3.atCenterOf((Vec3i)samplePos);
                        double dx = farthestPoint.x - eye.x;
                        double dz = farthestPoint.z - eye.z;
                        farthestDistance = Math.sqrt(dx * dx + dz * dz);
                        break;
                    }
                    farthestPoint = sample;
                    farthestDistance = distance;
                }
                if (!(farthestDistance >= 6.0)) continue;
                snapshot.add(new HallwayLook(farthestPoint, yaw, farthestDistance, HallwayScanner.directionName(directionIndex)));
            }
            return snapshot;
        }

        private static String directionName(int directionIndex) {
            return switch (Math.floorMod(directionIndex, 8)) {
                case 0 -> "south";
                case 1 -> "southwest";
                case 2 -> "west";
                case 3 -> "northwest";
                case 4 -> "north";
                case 5 -> "northeast";
                case 6 -> "east";
                default -> "southeast";
            };
        }
    }

    static enum Phase {
        NONE,
        STARTING_LOOKS,
        LOOKING,
        PICKING_SPOT,
        PREPARING,
        MOVING,
        RECOVERING;

    }
}
