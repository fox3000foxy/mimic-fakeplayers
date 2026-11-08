/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.core.BlockPos
 *  net.minecraft.core.Vec3i
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.util.Mth
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.phys.Vec3
 *  org.apache.logging.log4j.LogManager
 *  org.apache.logging.log4j.Logger
 */
package com.jim.mimic.look;

import com.jim.mimic.entity.mimicv3Entity;
import com.jim.mimic.look.MimicLookMode;
import com.jim.mimic.sequence.MimicSequence;
import com.jim.mimic.setup.MimicSetupStore;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class MimicLookController {
    private static final Logger LOGGER = LogManager.getLogger();
    private final mimicv3Entity entity;
    private MimicLookMode mode = MimicLookMode.IDLE;
    private Entity looseTarget;
    private Vec3 looseTargetPoint;
    private int looseRetargetTicks = 0;
    private int loosePauseTicks = 0;
    private static final int LOOSE_MIN_RETARGET_TICKS = 10;
    private static final int LOOSE_MAX_RETARGET_TICKS = 20;
    private static final int LOOSE_MIN_PAUSE_TICKS = 30;
    private static final int LOOSE_MAX_PAUSE_TICKS = 60;
    private Vec3 targetPosition;
    private Entity targetEntity;
    private int remainingTicks = 0;
    private float yawSpeed = 8.0f;
    private float pitchSpeed = 8.0f;
    private float looseYawSpeed = 100.0f;
    private float loosePitchSpeed = 100.0f;
    private int looseSpeedType = 2;
    private boolean active = false;
    private float lastTargetYaw = 0.0f;
    private float lastTargetPitch = 0.0f;
    private float bodyTurnThreshold = 35.0f;
    private float bodyTurnSpeed = 4.0f;
    private Vec3 looseCurrentPoint;
    private Vec3 looseNextPoint;
    private int looseTransitionTicks = 20;
    private int looseTransitionTotalTicks = 20;
    private float headYawVelocity = 0.0f;
    private float pitchVelocity = 0.0f;
    private static final float LOOSE_SMOOTHNESS = 0.05f;
    private static final float DIRECT_SMOOTHNESS = 0.1f;
    private int loosePauseCooldownTicks = 0;
    private float heldPitch = 0.0f;
    private boolean holdingPitch = false;
    private Vec3 playerLookMediumPoint;
    private static final double FORWARD_LOOK_BIAS_CHANCE = 0.9;
    private static final double MAX_BIASED_UPWARD_ANGLE_DEGREES = 15.0;
    private static final double RANDOM_FORWARD_PITCH_CHANCE = 0.9;
    private static final float MAX_RANDOM_UPWARD_PITCH = -15.0f;
    private static final float MAX_RANDOM_YAW_CHANGE = 90.0f;
    private static final int WALK_LOOK_MIN_TICKS = 40;
    private static final int WALK_LOOK_MAX_TICKS = 200;
    private static final float WALK_LOOK_BODY_LIMIT = 50.0f;
    private static final float WALK_LOOK_YAW_SPEED = 2.5f;
    private static final float WALK_LOOK_PITCH_SPEED = 1.5f;
    private static final float WALK_LOOK_MAX_PITCH = 60.0f;
    private static final float JIMS_MINE_MAX_UPWARD_PITCH = -5.0f;
    private double lastWalkingX;
    private double lastWalkingZ;
    private double walkingDistance;
    private boolean walkingPositionReady;
    private boolean walkingLookReady;
    private int walkingLookTicks;
    private float walkingLookYaw;
    private float walkingLookPitch;
    private float lastWalkingMovementYaw;
    private boolean hasWalkingMovementYaw;
    private float controlledHeadYaw = 0.0f;
    private float controlledPitch = 0.0f;
    private boolean initializedRotation = false;
    private int debugCooldownTicks = 0;
    private Entity lookAtPlayerTarget;
    private int lookAtPlayerLockTicks = 0;
    private int lookAtPlayerPauseTicks = 0;
    private static final int LOOK_AT_PLAYER_MIN_LOCK_TICKS = 40;
    private static final int LOOK_AT_PLAYER_MAX_LOCK_TICKS = 80;
    private static final int LOOK_AT_PLAYER_MIN_PAUSE_TICKS = 20;
    private static final int LOOK_AT_PLAYER_MAX_PAUSE_TICKS = 60;
    private Entity playerLookMediumTarget;
    private int playerLookMediumLockTicks = 0;
    private int playerLookMediumPauseTicks = 0;
    private static final int PLAYER_LOOK_MEDIUM_MIN_LOCK_TICKS = 30;
    private static final int PLAYER_LOOK_MEDIUM_MAX_LOCK_TICKS = 60;
    private static final int PLAYER_LOOK_MEDIUM_MIN_PAUSE_TICKS = 40;
    private static final int PLAYER_LOOK_MEDIUM_MAX_PAUSE_TICKS = 180;

    public MimicLookController(mimicv3Entity entity) {
        this.entity = entity;
    }

    public void lookAtEntity(Entity target, int ticks) {
        this.targetEntity = target;
        this.targetPosition = null;
        this.remainingTicks = ticks;
        this.active = true;
        this.controlledHeadYaw = this.entity.yHeadRot;
        this.controlledPitch = this.entity.getXRot();
        this.initializedRotation = true;
    }

    public void lookAtBlock(BlockPos pos, int ticks) {
        this.targetEntity = null;
        this.targetPosition = Vec3.atCenterOf((Vec3i)pos);
        this.remainingTicks = ticks;
        this.active = true;
        this.controlledHeadYaw = this.entity.yHeadRot;
        this.controlledPitch = this.entity.getXRot();
        this.initializedRotation = true;
    }

    public void lookAtPosition(Vec3 pos, int ticks) {
        this.targetEntity = null;
        this.targetPosition = pos;
        this.remainingTicks = ticks;
        this.active = true;
        this.controlledHeadYaw = this.entity.yHeadRot;
        this.controlledPitch = this.entity.getXRot();
        this.initializedRotation = true;
    }

    public void stopLooking() {
        this.targetEntity = null;
        this.targetPosition = null;
        this.looseTarget = null;
        this.looseTargetPoint = null;
        this.remainingTicks = 0;
        this.looseRetargetTicks = 0;
        this.loosePauseTicks = 0;
        this.active = false;
        this.initializedRotation = false;
        this.mode = MimicLookMode.IDLE;
        this.looseCurrentPoint = null;
        this.looseNextPoint = null;
        this.looseTransitionTicks = 0;
        this.looseTransitionTotalTicks = 1;
        this.headYawVelocity = 0.0f;
        this.pitchVelocity = 0.0f;
        this.loosePauseCooldownTicks = 0;
        this.lookAtPlayerTarget = null;
        this.lookAtPlayerLockTicks = 0;
        this.lookAtPlayerPauseTicks = 0;
        this.entity.setLookModeName(MimicLookMode.IDLE.name());
        this.playerLookMediumTarget = null;
        this.playerLookMediumLockTicks = 0;
        this.playerLookMediumPauseTicks = 0;
        this.playerLookMediumPoint = null;
    }

    public boolean isActive() {
        return this.active;
    }

    public boolean isLookingNear(BlockPos pos, float yawTolerance, float pitchTolerance) {
        if (pos == null) {
            return false;
        }
        Vec3 eye = this.entity.getEyePosition();
        Vec3 target = Vec3.atCenterOf((Vec3i)pos);
        double dx = target.x - eye.x;
        double dy = target.y - eye.y;
        double dz = target.z - eye.z;
        double horizontal = Math.sqrt(dx * dx + dz * dz);
        float targetYaw = (float)(Mth.atan2((double)dz, (double)dx) * 57.2957763671875) - 90.0f;
        float targetPitch = (float)(-Mth.atan2((double)dy, (double)horizontal) * 57.2957763671875);
        return Math.abs(Mth.wrapDegrees((float)(targetYaw - this.entity.yHeadRot))) <= yawTolerance && Math.abs(Mth.wrapDegrees((float)(targetPitch - this.entity.getXRot()))) <= pitchTolerance;
    }

    public void tickWalkingLook() {
        boolean bodyMovedOutsideHeadRange;
        double currentX = this.entity.getX();
        double currentZ = this.entity.getZ();
        if (!this.walkingPositionReady) {
            this.lastWalkingX = currentX;
            this.lastWalkingZ = currentZ;
            this.walkingPositionReady = true;
            return;
        }
        double movedX = currentX - this.lastWalkingX;
        double movedZ = currentZ - this.lastWalkingZ;
        double moved = Math.sqrt(movedX * movedX + movedZ * movedZ);
        this.lastWalkingX = currentX;
        this.lastWalkingZ = currentZ;
        if (this.active || moved < 0.002) {
            this.entity.clearWalkingGaze();
            if (moved < 0.002) {
                this.walkingDistance = 0.0;
                this.walkingLookReady = false;
                this.walkingLookTicks = 0;
            }
            return;
        }
        this.walkingDistance += moved;
        if (this.walkingDistance < 1.0) {
            return;
        }
        float bodyDifference = Math.abs(Mth.wrapDegrees((float)(this.walkingLookYaw - this.entity.yBodyRot)));
        boolean bl = bodyMovedOutsideHeadRange = this.walkingLookReady && bodyDifference > 50.0f;
        if (!this.walkingLookReady || this.walkingLookTicks <= 0 || bodyMovedOutsideHeadRange) {
            String changeReason = !this.walkingLookReady ? "walking gaze started" : (bodyMovedOutsideHeadRange ? "body moved outside head range" : "gaze timer expired");
            this.chooseWalkingLook(movedX, movedZ, changeReason, bodyMovedOutsideHeadRange);
        }
        --this.walkingLookTicks;
        float newHeadYaw = Mth.approachDegrees((float)this.entity.yHeadRot, (float)this.walkingLookYaw, (float)2.5f);
        float newPitch = Mth.approachDegrees((float)this.entity.getXRot(), (float)this.walkingLookPitch, (float)1.5f);
        newPitch = this.clampJimsMineWalkingPitch(newPitch);
        this.entity.setYHeadRot(newHeadYaw);
        this.entity.setXRot(newPitch);
        this.entity.setWalkingGaze(this.walkingLookYaw, this.walkingLookPitch);
    }

    private void chooseWalkingLook(double movedX, double movedZ, String changeReason, boolean bodyMovedOutsideHeadRange) {
        boolean directlyAligned;
        float movementYaw = (float)(Mth.atan2((double)movedZ, (double)movedX) * 57.2957763671875) - 90.0f;
        float yawOffset = 0.0f;
        float movementTurn = this.hasWalkingMovementYaw ? Mth.wrapDegrees((float)(movementYaw - this.lastWalkingMovementYaw)) : 0.0f;
        boolean counterTurnBias = false;
        boolean fullyExtended = false;
        boolean bl = directlyAligned = !bodyMovedOutsideHeadRange && this.entity.getRandom().nextFloat() < 0.4f;
        if (bodyMovedOutsideHeadRange) {
            float counterTurnSide = Math.abs(movementTurn) > 0.01f ? -Math.signum(movementTurn) : (this.entity.getRandom().nextBoolean() ? 1.0f : -1.0f);
            counterTurnBias = this.entity.getRandom().nextFloat() < 0.8f;
            float chosenSide = counterTurnBias ? counterTurnSide : -counterTurnSide;
            fullyExtended = this.entity.getRandom().nextFloat() < 0.4f;
            float offsetAmount = fullyExtended ? 15.0f : this.entity.getRandom().nextFloat() * 15.0f;
            yawOffset = chosenSide * offsetAmount;
        } else if (!directlyAligned) {
            float chosenSide = this.entity.getRandom().nextBoolean() ? 1.0f : -1.0f;
            yawOffset = chosenSide * this.entity.getRandom().nextFloat() * 15.0f;
        }
        this.walkingLookYaw = Mth.wrapDegrees((float)(movementYaw + yawOffset));
        this.walkingLookPitch = -60.0f + this.entity.getRandom().nextFloat() * 60.0f * 2.0f;
        this.walkingLookPitch = this.clampJimsMineWalkingPitch(this.walkingLookPitch);
        this.walkingLookTicks = this.randomBetween(40, 200);
        this.walkingLookReady = true;
        this.lastWalkingMovementYaw = movementYaw;
        this.hasWalkingMovementYaw = true;
        LOGGER.info("[Spatial Audio Walking Gaze] Entity {} changed gaze because {}; directlyAligned={}, movementTurn={} degrees, counterTurnBias={}, fullyExtended={}, movementYaw={} degrees, yawOffset={} degrees, targetYaw={} degrees, targetPitch={} degrees, duration={} ticks", new Object[]{this.entity.getUUID(), changeReason, directlyAligned, String.format("%.2f", Float.valueOf(movementTurn)), counterTurnBias, fullyExtended, String.format("%.2f", Float.valueOf(movementYaw)), String.format("%.2f", Float.valueOf(yawOffset)), String.format("%.2f", Float.valueOf(this.walkingLookYaw)), String.format("%.2f", Float.valueOf(this.walkingLookPitch)), this.walkingLookTicks});
    }

    public void tick() {
        if (!this.active) {
            return;
        }
        if (this.mode == MimicLookMode.LOOSELY_LOOK_TOWARDS_ENTITY) {
            this.tickLooseLook();
            return;
        }
        if (this.mode == MimicLookMode.PLAYER_LOOK_HIGH) {
            this.tickPlayerLookHigh();
            return;
        }
        if (this.mode == MimicLookMode.PLAYER_LOOK_MEDIUM) {
            this.tickPlayerLookMedium();
            return;
        }
        Vec3 target = this.getCurrentTargetPosition();
        if (target == null) {
            this.stopLooking();
            return;
        }
        this.lookToward(target);
        this.sendLookDebugMessage(target);
        --this.remainingTicks;
        if (this.remainingTicks <= 0) {
            this.stopLooking();
        }
    }

    private Vec3 getCurrentTargetPosition() {
        if (this.targetEntity != null) {
            if (!this.targetEntity.isAlive()) {
                return null;
            }
            return this.targetEntity.getEyePosition();
        }
        return this.targetPosition;
    }

    private void lookToward(Vec3 target) {
        this.lookToward(target, this.yawSpeed, this.pitchSpeed);
    }

    private void lookToward(Vec3 target, float yawStep, float pitchStep) {
        Vec3 eye = this.entity.getEyePosition();
        double dx = target.x - eye.x;
        double dy = target.y - eye.y;
        double dz = target.z - eye.z;
        double horizontalDistance = Math.sqrt(dx * dx + dz * dz);
        float targetYaw = (float)(Mth.atan2((double)dz, (double)dx) * 57.29577951308232) - 90.0f;
        float targetPitch = (float)(-(Mth.atan2((double)dy, (double)horizontalDistance) * 57.29577951308232));
        this.lastTargetYaw = targetYaw;
        this.lastTargetPitch = targetPitch;
        if (!this.initializedRotation) {
            this.controlledHeadYaw = this.entity.yHeadRot;
            this.controlledPitch = this.entity.getXRot();
            this.initializedRotation = true;
        }
        this.controlledHeadYaw = Mth.approachDegrees((float)this.controlledHeadYaw, (float)targetYaw, (float)yawStep);
        this.controlledPitch = Mth.approachDegrees((float)this.controlledPitch, (float)targetPitch, (float)pitchStep);
        this.controlledPitch = Mth.clamp((float)this.controlledPitch, (float)-90.0f, (float)90.0f);
        this.controlledPitch = this.clampJimsMinePassivePitch(this.controlledPitch);
        this.entity.setYHeadRot(this.controlledHeadYaw);
        this.entity.setXRot(this.controlledPitch);
    }

    private Vec3 pickLoosePointAroundTarget(Entity target) {
        Vec3 base = target.position();
        double width = target.getBbWidth();
        double height = target.getBbHeight();
        double xOffset = this.randomRange(-width * 1.8, width * 1.8);
        double zOffset = this.randomRange(-width * 1.8, width * 1.8);
        double yOffset = this.randomRange(height * 0.25, height * 1.15);
        Vec3 randomPoint = new Vec3(base.x + xOffset, base.y + yOffset, base.z + zOffset);
        return this.constrainRandomLookPoint(randomPoint);
    }

    private int randomBetween(int min, int max) {
        return min + this.entity.getRandom().nextInt(max - min + 1);
    }

    private double randomRange(double min, double max) {
        return min + this.entity.getRandom().nextDouble() * (max - min);
    }

    public void looselyLookTowardsEntity(Entity target, int ticks) {
        this.looselyLookTowardsEntity(target, ticks, 2);
    }

    public void looselyLookTowardsEntity(Entity target, int ticks, int speedType) {
        this.mode = MimicLookMode.LOOSELY_LOOK_TOWARDS_ENTITY;
        this.looseTarget = target;
        this.targetEntity = null;
        this.targetPosition = null;
        this.remainingTicks = ticks;
        this.active = true;
        this.looseSpeedType = Mth.clamp((int)speedType, (int)1, (int)4);
        float speedMultiplier = this.looseSpeedMultiplier();
        this.looseYawSpeed = 100.0f * speedMultiplier;
        this.loosePitchSpeed = 100.0f * speedMultiplier;
        this.looseRetargetTicks = 0;
        this.loosePauseTicks = 0;
        this.loosePauseCooldownTicks = 0;
        this.looseCurrentPoint = null;
        this.looseNextPoint = null;
        this.looseTransitionTicks = 0;
        this.looseTransitionTotalTicks = 1;
        this.holdingPitch = false;
        this.controlledHeadYaw = this.entity.yHeadRot;
        this.controlledPitch = this.entity.getXRot();
        this.initializedRotation = true;
    }

    private void tickLooseLook() {
        if (this.looseTarget == null || !this.looseTarget.isAlive()) {
            this.stopLooking();
            return;
        }
        --this.remainingTicks;
        if (this.remainingTicks <= 0) {
            this.stopLooking();
            return;
        }
        if (this.loosePauseTicks <= 0 && this.loosePauseCooldownTicks <= 0 && this.entity.getRandom().nextInt(20) == 0) {
            this.heldPitch = this.entity.getXRot();
            this.holdingPitch = true;
            this.loosePauseTicks = this.randomLooseDuration(30, 60);
            this.loosePauseCooldownTicks = this.randomLooseDuration(30, 80);
            return;
        }
        if (this.loosePauseTicks > 0) {
            --this.loosePauseTicks;
            if (this.holdingPitch) {
                this.entity.setXRot(this.clampJimsMinePassivePitch(this.heldPitch));
            }
            return;
        }
        if (this.looseCurrentPoint == null) {
            this.looseNextPoint = this.looseCurrentPoint = this.pickLoosePointAroundTarget(this.looseTarget);
        }
        if (this.looseRetargetTicks <= 0) {
            this.looseCurrentPoint = this.getBlendedLoosePoint();
            this.looseNextPoint = this.pickLoosePointAroundTarget(this.looseTarget);
            this.looseTransitionTicks = this.looseTransitionTotalTicks = this.randomLooseDuration(20, 60);
            this.looseRetargetTicks = this.randomLooseDuration(10, 20);
        }
        --this.looseRetargetTicks;
        this.holdingPitch = false;
        Vec3 blendedPoint = this.getBlendedLoosePoint();
        this.lookTowardSmooth(blendedPoint, 0.05f);
        if (this.loosePauseCooldownTicks > 0) {
            --this.loosePauseCooldownTicks;
        }
    }

    private Vec3 getBlendedLoosePoint() {
        if (this.looseCurrentPoint == null) {
            return this.looseNextPoint;
        }
        if (this.looseNextPoint == null) {
            return this.looseCurrentPoint;
        }
        if (this.looseTransitionTicks <= 0) {
            return this.looseNextPoint;
        }
        float progress = 1.0f - (float)this.looseTransitionTicks / (float)this.looseTransitionTotalTicks;
        progress = this.smoothStep(progress);
        --this.looseTransitionTicks;
        return this.looseCurrentPoint.lerp(this.looseNextPoint, (double)progress);
    }

    private void lookTowardSmooth(Vec3 target, float smoothness) {
        this.lastTargetYaw = this.entity.yHeadRot;
        this.lastTargetPitch = this.entity.getXRot();
        this.entity.getLookControl().setLookAt(target.x, target.y, target.z, this.looseYawSpeed, this.loosePitchSpeed);
    }

    private int randomLooseDuration(int normalMinimum, int normalMaximum) {
        float multiplier = this.looseSpeedMultiplier();
        int minimum = Math.max(1, Math.round((float)normalMinimum / multiplier));
        int maximum = Math.max(minimum, Math.round((float)normalMaximum / multiplier));
        return this.randomBetween(minimum, maximum);
    }

    private float looseSpeedMultiplier() {
        return switch (this.looseSpeedType) {
            case 1 -> 0.5f;
            case 3 -> 1.5f;
            case 4 -> 2.0f;
            default -> 1.0f;
        };
    }

    private float smoothDampAngle(float current, float target, boolean yaw, float smoothness) {
        float delta = Mth.wrapDegrees((float)(target - current));
        float velocity = yaw ? this.headYawVelocity : this.pitchVelocity;
        float acceleration = delta * smoothness;
        velocity += acceleration;
        velocity *= 0.72f;
        velocity = Mth.clamp((float)velocity, (float)-6.0f, (float)6.0f);
        float result = current + velocity;
        if (yaw) {
            this.headYawVelocity = velocity;
        } else {
            this.pitchVelocity = velocity;
        }
        return result;
    }

    private float smoothStep(float t) {
        t = Mth.clamp((float)t, (float)0.0f, (float)1.0f);
        return t * t * (3.0f - 2.0f * t);
    }

    private void updateBodyRotation() {
        float relativeHeadYaw = Mth.wrapDegrees((float)(this.controlledHeadYaw - this.entity.yBodyRot));
        if (Math.abs(relativeHeadYaw) > this.bodyTurnThreshold) {
            float newBodyYaw = Mth.approachDegrees((float)this.entity.yBodyRot, (float)this.controlledHeadYaw, (float)this.bodyTurnSpeed);
            this.entity.setYRot(newBodyYaw);
            this.entity.setYBodyRot(newBodyYaw);
        }
    }

    private void sendLookDebugMessage(Vec3 target) {
        if (this.debugCooldownTicks > 0) {
            --this.debugCooldownTicks;
            return;
        }
        this.debugCooldownTicks = 20;
        Level level = this.entity.level();
        if (!(level instanceof ServerLevel)) {
            return;
        }
        ServerLevel level2 = (ServerLevel)level;
        float relativeHeadYaw = Mth.wrapDegrees((float)(this.entity.yHeadRot - this.entity.yBodyRot));
    }

    public void playerLookHigh(Entity target, int ticks) {
        this.mode = MimicLookMode.PLAYER_LOOK_HIGH;
        this.entity.setLookModeName(this.mode.name());
        this.lookAtPlayerTarget = target;
        this.targetEntity = null;
        this.targetPosition = null;
        this.looseTarget = null;
        this.remainingTicks = ticks;
        this.active = true;
        this.lookAtPlayerLockTicks = this.randomBetween(40, 80);
        this.lookAtPlayerPauseTicks = 0;
    }

    private void tickPlayerLookHigh() {
        if (this.lookAtPlayerTarget == null || !this.lookAtPlayerTarget.isAlive()) {
            this.stopLooking();
            return;
        }
        --this.remainingTicks;
        if (this.remainingTicks <= 0) {
            this.stopLooking();
            return;
        }
        if (this.lookAtPlayerPauseTicks > 0) {
            --this.lookAtPlayerPauseTicks;
            if (this.holdingPitch) {
                this.entity.setXRot(this.clampJimsMinePassivePitch(this.heldPitch));
            }
            return;
        }
        if (this.lookAtPlayerLockTicks <= 0) {
            this.heldPitch = this.entity.getXRot();
            this.holdingPitch = true;
            this.lookAtPlayerPauseTicks = this.randomBetween(20, 60);
            this.lookAtPlayerLockTicks = this.randomBetween(40, 80);
            return;
        }
        --this.lookAtPlayerLockTicks;
        Vec3 target = this.lookAtPlayerTarget.getEyePosition();
        this.entity.getLookControl().setLookAt(target.x, target.y, target.z, 50.0f, 50.0f);
    }

    public void playerLookMedium(Entity target, int ticks) {
        this.mode = MimicLookMode.PLAYER_LOOK_MEDIUM;
        this.entity.setLookModeName(this.mode.name());
        this.playerLookMediumTarget = target;
        this.targetEntity = null;
        this.targetPosition = null;
        this.looseTarget = null;
        this.remainingTicks = ticks;
        this.active = true;
        this.playerLookMediumPoint = this.pickMediumLookPoint(target);
        this.playerLookMediumLockTicks = this.randomBetween(30, 60);
        this.playerLookMediumPauseTicks = 0;
    }

    private Vec3 pickMediumLookPoint(Entity assignedTarget) {
        if (this.entity.getRandom().nextInt(100) >= 20) {
            return assignedTarget.getEyePosition();
        }
        double xOffset = this.randomRange(-5.0, 5.0);
        double yOffset = this.randomRange(-2.0, 3.0);
        double zOffset = this.randomRange(-5.0, 5.0);
        Vec3 randomPoint = assignedTarget.position().add(xOffset, yOffset, zOffset);
        return this.constrainRandomLookPoint(randomPoint);
    }

    private void tickPlayerLookMedium() {
        if (this.playerLookMediumTarget == null || !this.playerLookMediumTarget.isAlive()) {
            this.stopLooking();
            return;
        }
        --this.remainingTicks;
        if (this.remainingTicks <= 0) {
            this.stopLooking();
            return;
        }
        if (this.playerLookMediumPauseTicks > 0) {
            --this.playerLookMediumPauseTicks;
            if (this.holdingPitch) {
                this.entity.setXRot(this.clampJimsMinePassivePitch(this.heldPitch));
            }
            return;
        }
        if (this.playerLookMediumLockTicks <= 0) {
            this.playerLookMediumPoint = this.pickMediumLookPoint(this.playerLookMediumTarget);
            this.heldPitch = this.entity.getXRot();
            this.holdingPitch = true;
            this.playerLookMediumPauseTicks = this.randomBetween(40, 180);
            this.playerLookMediumLockTicks = this.randomBetween(30, 60);
            return;
        }
        this.holdingPitch = false;
        --this.playerLookMediumLockTicks;
        if (this.playerLookMediumPoint == null) {
            this.playerLookMediumPoint = this.pickMediumLookPoint(this.playerLookMediumTarget);
        }
        Vec3 target = this.playerLookMediumPoint;
        this.entity.getLookControl().setLookAt(target.x, target.y, target.z, 50.0f, 50.0f);
    }

    private Vec3 applyForwardPitchBias(Vec3 proposedPoint) {
        if (this.entity.getRandom().nextDouble() >= 0.9) {
            return proposedPoint;
        }
        Vec3 eyePosition = this.entity.getEyePosition();
        double dx = proposedPoint.x - eyePosition.x;
        double dz = proposedPoint.z - eyePosition.z;
        double horizontalDistance = Math.sqrt(dx * dx + dz * dz);
        if (horizontalDistance < 0.001) {
            horizontalDistance = 0.001;
        }
        double maximumAllowedY = eyePosition.y + Math.tan(Math.toRadians(15.0)) * horizontalDistance;
        double adjustedY = Math.min(proposedPoint.y, maximumAllowedY);
        return new Vec3(proposedPoint.x, adjustedY, proposedPoint.z);
    }

    private Vec3 constrainRandomLookPoint(Vec3 proposedPoint) {
        Vec3 eye = this.entity.getEyePosition();
        double dx = proposedPoint.x - eye.x;
        double dy = proposedPoint.y - eye.y;
        double dz = proposedPoint.z - eye.z;
        double horizontalDistance = Math.sqrt(dx * dx + dz * dz);
        if (horizontalDistance < 0.001) {
            horizontalDistance = 0.001;
        }
        float proposedYaw = (float)(Mth.atan2((double)dz, (double)dx) * 57.29577951308232) - 90.0f;
        float proposedPitch = (float)(-(Mth.atan2((double)dy, (double)horizontalDistance) * 57.29577951308232));
        float yawDifference = Mth.wrapDegrees((float)(proposedYaw - this.entity.yHeadRot));
        yawDifference = Mth.clamp((float)yawDifference, (float)-90.0f, (float)90.0f);
        float constrainedYaw = this.entity.yHeadRot + yawDifference;
        float constrainedPitch = proposedPitch;
        if (this.entity.getRandom().nextDouble() < 0.9) {
            constrainedPitch = Math.max(constrainedPitch, -15.0f);
        }
        double horizontalAngleRadians = Math.toRadians(constrainedYaw + 90.0f);
        double constrainedDx = Math.cos(horizontalAngleRadians) * horizontalDistance;
        double constrainedDz = Math.sin(horizontalAngleRadians) * horizontalDistance;
        double constrainedDy = -Math.tan(Math.toRadians(constrainedPitch)) * horizontalDistance;
        return new Vec3(eye.x + constrainedDx, eye.y + constrainedDy, eye.z + constrainedDz);
    }

    private float clampJimsMineWalkingPitch(float pitch) {
        if (!MimicSetupStore.getSpawnMode().usesJimsMine()) {
            return pitch;
        }
        return Math.max(pitch, -5.0f);
    }

    private float clampJimsMinePassivePitch(float pitch) {
        if (!MimicSetupStore.getSpawnMode().usesJimsMine()) {
            return pitch;
        }
        MimicSequence sequence = this.entity.getMimicSequenceController().getCurrentSequence();
        if (sequence != MimicSequence.LOITER1 && sequence != MimicSequence.LOITER2 && sequence != MimicSequence.SCHIZO_LOOK && sequence != MimicSequence.STANDING_STILL) {
            return pitch;
        }
        return Math.max(pitch, -5.0f);
    }
}
