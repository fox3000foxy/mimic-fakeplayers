/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.util.Mth
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.Pose
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.phys.Vec3
 *  org.apache.logging.log4j.LogManager
 *  org.apache.logging.log4j.Logger
 */
package com.jim.mimic.sequence;

import com.jim.mimic.entity.mimicv3Entity;
import com.jim.mimic.pathing.command.MimicPathCommand;
import com.jim.mimic.setup.MimicSetupStore;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public static final class MimicSequenceController.CROUCH {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final int MIN_PHASE_TIME = 2;
    private static final int MAX_PHASE_TIME = 5;
    private static final int MIN_COUNT = 7;
    private static final int MAX_COUNT = 12;
    private static final int MAX_TIME = 100;
    private static final float LOOK_TOLERANCE = 6.0f;
    private static final int MAX_LOOK_TIME = 20;
    private final mimicv3Entity entity;
    private Stage stage = Stage.NONE;
    private UUID playerUuid;
    private int targetCount;
    private int completed;
    private int phaseTicks;
    private int sequenceTicks;
    private int lookTicks;
    private float controlledYaw;
    private float controlledPitch;

    public MimicSequenceController.CROUCH(mimicv3Entity entity) {
        this.entity = entity;
    }

    public ServerPlayer findClosestPlayer() {
        Level level = this.entity.level();
        if (!(level instanceof ServerLevel)) {
            return null;
        }
        ServerLevel level2 = (ServerLevel)level;
        double maxDistance = 10000.0;
        ServerPlayer closest = null;
        double closestDistance = Double.MAX_VALUE;
        for (ServerPlayer player : level2.players()) {
            double distance;
            if (!this.valid(player) || !this.entity.hasLineOfSight((Entity)player) || !((distance = this.entity.distanceToSqr((Entity)player)) <= maxDistance) || !(distance < closestDistance)) continue;
            closest = player;
            closestDistance = distance;
        }
        return closest;
    }

    public boolean start(ServerPlayer player) {
        if (!this.valid(player) || player.level() != this.entity.level()) {
            return false;
        }
        this.clear();
        this.playerUuid = player.getUUID();
        this.targetCount = this.randomBetween(7, 12);
        this.controlledYaw = this.entity.yHeadRot;
        this.controlledPitch = this.entity.getXRot();
        this.stage = Stage.TURNING;
        this.stopMovement();
        this.entity.getMimicLookController().stopLooking();
        LOGGER.info("[Spatial Audio Sequence] Entity {} preparing to friendly crouch {} times toward {}", (Object)this.entity.getUUID(), (Object)this.targetCount, (Object)player.getName().getString());
        return true;
    }

    public boolean tick() {
        Level level = this.entity.level();
        if (!(level instanceof ServerLevel)) {
            return false;
        }
        ServerLevel level2 = (ServerLevel)level;
        if (++this.sequenceTicks >= 100) {
            LOGGER.info("[Spatial Audio Sequence] Entity {} stopped friendly crouch after {} crouches", (Object)this.entity.getUUID(), (Object)this.completed);
            return false;
        }
        ServerPlayer player = this.resolve(level2);
        if (player == null) {
            return false;
        }
        this.stopMovement();
        return switch (this.stage.ordinal()) {
            default -> throw new MatchException(null, null);
            case 1 -> this.tickTurning(player);
            case 2 -> this.tickCrouching();
            case 3 -> this.tickStanding();
            case 0 -> false;
        };
    }

    public void clear() {
        this.entity.setShiftKeyDown(false);
        this.entity.setPose(Pose.STANDING);
        this.stage = Stage.NONE;
        this.playerUuid = null;
        this.lookTicks = 0;
        this.sequenceTicks = 0;
        this.phaseTicks = 0;
        this.completed = 0;
        this.targetCount = 0;
    }

    private boolean tickTurning(ServerPlayer player) {
        ++this.lookTicks;
        Vec3 target = player.getEyePosition();
        Vec3 eye = this.entity.getEyePosition();
        double dx = target.x - eye.x;
        double dy = target.y - eye.y;
        double dz = target.z - eye.z;
        double horizontal = Math.sqrt(dx * dx + dz * dz);
        float targetYaw = (float)(Mth.atan2((double)dz, (double)dx) * 57.29577951308232) - 90.0f;
        targetYaw = this.entity.yBodyRot + Mth.clamp((float)Mth.wrapDegrees((float)(targetYaw - this.entity.yBodyRot)), (float)-75.0f, (float)75.0f);
        float targetPitch = (float)(-Mth.atan2((double)dy, (double)horizontal) * 57.29577951308232);
        if (MimicSetupStore.getSpawnMode().usesJimsMine()) {
            targetPitch = Math.max(targetPitch, -5.0f);
        }
        this.controlledYaw = Mth.approachDegrees((float)this.controlledYaw, (float)targetYaw, (float)3.0f);
        this.controlledPitch = Mth.approachDegrees((float)this.controlledPitch, (float)targetPitch, (float)2.5f);
        this.entity.setYHeadRot(this.controlledYaw);
        this.entity.setXRot(Mth.clamp((float)this.controlledPitch, (float)-80.0f, (float)80.0f));
        if (Math.abs(Mth.wrapDegrees((float)(targetYaw - this.entity.yHeadRot))) <= 6.0f || this.lookTicks >= 20) {
            this.beginCrouching();
        }
        return true;
    }

    private boolean tickCrouching() {
        this.entity.setShiftKeyDown(true);
        this.entity.setPose(Pose.CROUCHING);
        if (--this.phaseTicks > 0) {
            return true;
        }
        this.entity.setShiftKeyDown(false);
        this.entity.setPose(Pose.STANDING);
        this.phaseTicks = this.randomBetween(2, 5);
        this.stage = Stage.STANDING;
        return true;
    }

    private boolean tickStanding() {
        this.entity.setShiftKeyDown(false);
        this.entity.setPose(Pose.STANDING);
        if (--this.phaseTicks > 0) {
            return true;
        }
        ++this.completed;
        if (this.completed >= this.targetCount) {
            LOGGER.info("[Spatial Audio Sequence] Entity {} completed {} friendly crouches", (Object)this.entity.getUUID(), (Object)this.completed);
            return false;
        }
        this.beginCrouching();
        return true;
    }

    private void beginCrouching() {
        this.phaseTicks = this.randomBetween(2, 5);
        this.stage = Stage.CROUCHING;
        this.entity.setShiftKeyDown(true);
        this.entity.setPose(Pose.CROUCHING);
    }

    private ServerPlayer resolve(ServerLevel level) {
        if (this.playerUuid == null) {
            return null;
        }
        ServerPlayer player = level.getServer().getPlayerList().getPlayer(this.playerUuid);
        return this.valid(player) && player.level() == this.entity.level() ? player : null;
    }

    private boolean valid(ServerPlayer player) {
        return player != null && player.isAlive() && !player.isRemoved() && !player.isSpectator();
    }

    private void stopMovement() {
        this.entity.setSprinting(false);
        this.entity.getMimicPathController().setCommand(MimicPathCommand.stop());
        this.entity.getNavigation().stop();
    }

    private int randomBetween(int min, int max) {
        return min + this.entity.getRandom().nextInt(max - min + 1);
    }

    private static enum Stage {
        NONE,
        TURNING,
        CROUCHING,
        STANDING;

    }
}
