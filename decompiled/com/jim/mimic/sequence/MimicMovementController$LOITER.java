/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.core.BlockPos
 *  net.minecraft.core.Vec3i
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.tags.FluidTags
 *  net.minecraft.util.Mth
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.ai.navigation.PathNavigation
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
import com.jim.mimic.pathing.NavigableLandScanner;
import com.jim.mimic.pathing.command.MimicPathCommand;
import com.jim.mimic.pathing.navigation.MimicAmphibiousPathNavigation;
import com.jim.mimic.sequence.MimicMovementController;
import com.jim.mimic.sequence.MimicSequence;
import com.jim.mimic.sequence.SequenceWorldChecks;
import com.jim.mimic.setup.MimicSetupStore;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.Vec3;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public static final class MimicMovementController.LOITER {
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
    private MimicMovementController.Phase phase = MimicMovementController.Phase.NONE;

    public MimicMovementController.LOITER(mimicv3Entity entity) {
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
        this.phase = MimicMovementController.Phase.STARTING_LOOKS;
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
            this.phase = MimicMovementController.Phase.STARTING_LOOKS;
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
        this.phase = MimicMovementController.Phase.STARTING_LOOKS;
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
            this.phase = MimicMovementController.Phase.STARTING_LOOKS;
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
        this.phase = MimicMovementController.Phase.STARTING_LOOKS;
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
        if (this.recovery.failedTicks > 0 && this.phase != MimicMovementController.Phase.RECOVERING) {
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
                this.phase = MimicMovementController.Phase.STARTING_LOOKS;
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
            this.phase = MimicMovementController.Phase.PICKING_SPOT;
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
                this.phase = MimicMovementController.Phase.PICKING_SPOT;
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
        this.phase = MimicMovementController.Phase.LOOKING;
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
            this.phase = MimicMovementController.Phase.PICKING_SPOT;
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
        List<MimicMovementController.HallwayLook> hallwaySnapshot = this.scanHallways(serverLevel);
        Vec3 selected = null;
        if (!hallwaySnapshot.isEmpty() && this.entity.getRandom().nextDouble() < 0.7) {
            double farthestDistance = hallwaySnapshot.stream().mapToDouble(MimicMovementController.HallwayLook::distance).max().orElse(0.0);
            List<MimicMovementController.HallwayLook> favoredHallways = hallwaySnapshot.stream().filter(look -> look.distance() >= farthestDistance * 0.75).filter(look -> this.farEnoughFromLastLook(look.yaw())).toList();
            if (!favoredHallways.isEmpty()) {
                MimicMovementController.HallwayLook hallway = favoredHallways.get(this.entity.getRandom().nextInt(favoredHallways.size()));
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
            this.phase = MimicMovementController.Phase.PICKING_SPOT;
            return;
        }
        this.tickSprintJump();
        ++this.route.travelTicks;
        if (this.reachedDestination()) {
            this.entity.getMimicPathController().setCommand(MimicPathCommand.stop());
            this.entity.getNavigation().stop();
            this.route.target = null;
            this.route.travelTicks = 0;
            this.phase = MimicMovementController.Phase.STARTING_LOOKS;
            return;
        }
        if (this.route.travelTicks >= 400) {
            this.entity.getMimicPathController().setCommand(MimicPathCommand.stop());
            this.entity.getNavigation().stop();
            this.route.target = null;
            this.route.travelTicks = 0;
            this.phase = MimicMovementController.Phase.STARTING_LOOKS;
        }
    }

    private void tickWaiting() {
        if (this.route.waitTicks > 0) {
            --this.route.waitTicks;
            return;
        }
        this.phase = MimicMovementController.Phase.PICKING_SPOT;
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
            this.phase = MimicMovementController.Phase.PREPARING;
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
        this.phase = MimicMovementController.Phase.RECOVERING;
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
                this.phase = MimicMovementController.Phase.STARTING_LOOKS;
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
            this.phase = MimicMovementController.Phase.STARTING_LOOKS;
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
            this.phase = MimicMovementController.Phase.PICKING_SPOT;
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
            this.phase = MimicMovementController.Phase.PICKING_SPOT;
            return;
        }
        this.route.travelTicks = 0;
        this.route.jumpCooldown = 0;
        this.phase = MimicMovementController.Phase.MOVING;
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
        this.phase = MimicMovementController.Phase.LOOKING;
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

    private List<MimicMovementController.HallwayLook> scanHallways(ServerLevel level) {
        return MimicMovementController.HallwayScanner.scan(this.entity, level);
    }

    private void clearState() {
        this.phase = MimicMovementController.Phase.NONE;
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
