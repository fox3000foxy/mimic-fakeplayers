/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.core.BlockPos
 *  net.minecraft.core.Direction
 *  net.minecraft.core.Direction$Axis
 *  net.minecraft.util.Mth
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.Pose
 *  net.minecraft.world.level.BlockGetter
 *  net.minecraft.world.level.block.state.BlockState
 *  net.minecraft.world.phys.AABB
 *  net.minecraft.world.phys.Vec3
 *  net.minecraft.world.phys.shapes.VoxelShape
 *  org.apache.logging.log4j.LogManager
 *  org.apache.logging.log4j.Logger
 */
package com.jim.mimic.movement;

import com.jim.mimic.entity.mimicv3Entity;
import com.jim.mimic.movement.MovementClip;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public final class MovementClipPlaybackController {
    private static final Logger LOGGER = LogManager.getLogger();
    private final mimicv3Entity entity;
    private MovementClip clip;
    private Vec3 origin;
    private float yawAdjustment;
    private int frameIndex;

    public MovementClipPlaybackController(mimicv3Entity entity) {
        this.entity = entity;
    }

    public boolean start(MovementClip requestedClip) {
        return this.start(requestedClip, true);
    }

    public boolean startAsSequence(MovementClip requestedClip) {
        return this.start(requestedClip, false);
    }

    private boolean start(MovementClip requestedClip, boolean interruptControllers) {
        float requestedYawAdjustment;
        if (requestedClip == null || requestedClip.frames == null || requestedClip.frames.isEmpty()) {
            return false;
        }
        Vec3 requestedOrigin = this.entity.position();
        if (!this.hasRoom(requestedClip, requestedOrigin, requestedYawAdjustment = Mth.wrapDegrees((float)(this.entity.yBodyRot - requestedClip.frames.get((int)0).bodyYaw)))) {
            return false;
        }
        if (interruptControllers) {
            this.entity.getMimicSequenceController().stopCurrentSequence();
            this.entity.getMasterSequenceController().stopCurrentSequenceForClip();
        }
        this.entity.getMimicLookController().stopLooking();
        this.entity.clearWalkingGaze();
        this.entity.getNavigation().stop();
        this.entity.getMimicPathController().stop();
        this.entity.setDeltaMovement(Vec3.ZERO);
        this.clip = requestedClip;
        this.origin = requestedOrigin;
        this.yawAdjustment = requestedYawAdjustment;
        this.frameIndex = 0;
        LOGGER.info("[Spatial Audio Movement Clip] Entity {} started clip {} with {} frames", (Object)this.entity.getUUID(), (Object)this.clip.clipNumber, (Object)this.clip.frames.size());
        return true;
    }

    public boolean hasRoom(MovementClip requestedClip) {
        if (requestedClip == null || requestedClip.frames == null || requestedClip.frames.isEmpty()) {
            return false;
        }
        float adjustment = Mth.wrapDegrees((float)(this.entity.yBodyRot - requestedClip.frames.get((int)0).bodyYaw));
        return this.hasRoom(requestedClip, this.entity.position(), adjustment);
    }

    public boolean hasRoomAtBodyYaw(MovementClip requestedClip, float bodyYaw) {
        if (requestedClip == null || requestedClip.frames == null || requestedClip.frames.isEmpty()) {
            return false;
        }
        float adjustment = Mth.wrapDegrees((float)(bodyYaw - requestedClip.frames.get((int)0).bodyYaw));
        return this.hasRoom(requestedClip, this.entity.position(), adjustment);
    }

    public void cancel() {
        if (this.clip != null) {
            this.finish();
        }
    }

    public boolean tick() {
        if (this.clip == null) {
            return false;
        }
        if (this.entity.hurtTime > 0) {
            this.abort("the entity was hit", false);
            return false;
        }
        if (this.frameIndex >= this.clip.frames.size()) {
            this.finish();
            return false;
        }
        MovementClip.Frame frame = this.clip.frames.get(this.frameIndex++);
        Vec3 offset = MovementClipPlaybackController.rotate(frame.x, frame.y, frame.z, this.yawAdjustment);
        Vec3 velocity = MovementClipPlaybackController.rotate(frame.velocityX, frame.velocityY, frame.velocityZ, this.yawAdjustment);
        double x = this.origin.x + offset.x;
        double y = this.origin.y + offset.y;
        double z = this.origin.z + offset.z;
        float bodyYaw = Mth.wrapDegrees((float)(frame.bodyYaw + this.yawAdjustment));
        float headYaw = Mth.wrapDegrees((float)(frame.headYaw + this.yawAdjustment));
        if (frame.onGround && !this.hasGroundSupport(x, y, z)) {
            this.abort("ground support disappeared", true);
            return false;
        }
        this.entity.moveTo(x, y, z, bodyYaw, frame.pitch);
        this.entity.yBodyRotO = this.entity.yBodyRot;
        this.entity.setYBodyRot(bodyYaw);
        this.entity.setYHeadRot(headYaw);
        this.entity.setXRot(frame.pitch);
        this.entity.setSprinting(frame.sprinting);
        this.entity.setShiftKeyDown(frame.crouching);
        this.entity.setPose(frame.swimming ? Pose.SWIMMING : (frame.crouching ? Pose.CROUCHING : Pose.STANDING));
        this.entity.setOnGround(frame.onGround);
        this.entity.setDeltaMovement(velocity);
        if (this.frameIndex >= this.clip.frames.size()) {
            this.finish();
        }
        return true;
    }

    public boolean isPlaying() {
        return this.clip != null;
    }

    private boolean hasRoom(MovementClip requestedClip, Vec3 requestedOrigin, float adjustment) {
        double halfWidth = (double)this.entity.getBbWidth() * 0.5;
        double height = this.entity.getBbHeight();
        for (MovementClip.Frame frame : requestedClip.frames) {
            Vec3 offset = MovementClipPlaybackController.rotate(frame.x, frame.y, frame.z, adjustment);
            double x = requestedOrigin.x + offset.x;
            double y = requestedOrigin.y + offset.y;
            double z = requestedOrigin.z + offset.z;
            AABB box = new AABB(x - halfWidth, y, z - halfWidth, x + halfWidth, y + height, z + halfWidth).deflate(0.01);
            if (!this.entity.level().noCollision((Entity)this.entity, box)) {
                LOGGER.info("[Spatial Audio Movement Clip] Clip {} has no room at relative frame {} ({}, {}, {})", (Object)requestedClip.clipNumber, (Object)frame.tick, (Object)frame.x, (Object)frame.y, (Object)frame.z);
                return false;
            }
            if (!frame.onGround || this.hasGroundSupport(x, y, z)) continue;
            LOGGER.info("[Spatial Audio Movement Clip] Clip {} has no solid support near feet at relative frame {} ({}, {}, {})", (Object)requestedClip.clipNumber, (Object)frame.tick, (Object)frame.x, (Object)frame.y, (Object)frame.z);
            return false;
        }
        return true;
    }

    private boolean hasGroundSupport(double x, double feetY, double z) {
        BlockPos firstCandidate = BlockPos.containing((double)x, (double)(feetY - 0.01), (double)z);
        for (int offset = 0; offset <= 1; ++offset) {
            double surfaceY;
            double distanceBelowFeet;
            BlockPos support = firstCandidate.below(offset);
            BlockState state = this.entity.level().getBlockState(support);
            VoxelShape collision = state.getCollisionShape((BlockGetter)this.entity.level(), support);
            if (collision.isEmpty() || !state.isFaceSturdy((BlockGetter)this.entity.level(), support, Direction.UP) || !((distanceBelowFeet = feetY - (surfaceY = (double)support.getY() + collision.max(Direction.Axis.Y))) >= -0.05) || !(distanceBelowFeet <= 0.35)) continue;
            return true;
        }
        return false;
    }

    private void finish() {
        int completedClip = this.clip == null ? -1 : this.clip.clipNumber;
        this.clip = null;
        this.entity.setSprinting(false);
        this.entity.setShiftKeyDown(false);
        this.entity.setPose(Pose.STANDING);
        this.entity.setDeltaMovement(Vec3.ZERO);
        LOGGER.info("[Spatial Audio Movement Clip] Entity {} finished clip {}", (Object)this.entity.getUUID(), (Object)completedClip);
    }

    private void abort(String reason, boolean lostGroundSupport) {
        int stoppedClip = this.clip == null ? -1 : this.clip.clipNumber;
        this.clip = null;
        this.origin = null;
        this.frameIndex = 0;
        this.entity.setSprinting(false);
        this.entity.setShiftKeyDown(false);
        this.entity.setPose(Pose.STANDING);
        if (lostGroundSupport) {
            this.entity.setOnGround(false);
        }
        LOGGER.info("[Spatial Audio Movement Clip] Entity {} stopped clip {} because {}", (Object)this.entity.getUUID(), (Object)stoppedClip, (Object)reason);
    }

    private static Vec3 rotate(double x, double y, double z, float degrees) {
        double radians = Math.toRadians(degrees);
        double cosine = Math.cos(radians);
        double sine = Math.sin(radians);
        return new Vec3(x * cosine - z * sine, y, x * sine + z * cosine);
    }
}
