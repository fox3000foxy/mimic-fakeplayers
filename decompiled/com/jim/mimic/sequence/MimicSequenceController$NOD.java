/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.util.Mth
 *  net.minecraft.world.entity.Entity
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
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public static final class MimicSequenceController.NOD {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final int MIN_TIME = 60;
    private static final int MAX_TIME = 100;
    private static final float YES_UP = -30.0f;
    private static final float YES_DOWN = 40.0f;
    private static final float NO_LEFT = -35.0f;
    private static final float NO_RIGHT = 35.0f;
    private static final float MIN_SPEED = 10.0f;
    private static final float MAX_SPEED = 20.0f;
    private static final float ARRIVAL_TOLERANCE = 0.5f;
    private static final float LOOK_TOLERANCE = 6.0f;
    private static final int MAX_LOOK_TIME = 40;
    private final mimicv3Entity entity;
    private YesStage yesStage = YesStage.NONE;
    private NoStage noStage = NoStage.NONE;
    private UUID playerUuid;
    private int lookTicks;
    private int ticksRemaining;
    private float startPitch;
    private float controlledPitch;
    private float targetPitch;
    private float pitchSpeed;
    private float startYaw;
    private float controlledYaw;
    private float targetYaw;
    private float yawSpeed;
    private float turningYaw;
    private float turningPitch;

    public MimicSequenceController.NOD(mimicv3Entity entity) {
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
            if (!this.isValid(player) || !this.entity.hasLineOfSight((Entity)player) || !((distance = this.entity.distanceToSqr((Entity)player)) <= maxDistance) || !(distance < closestDistance)) continue;
            closest = player;
            closestDistance = distance;
        }
        return closest;
    }

    public boolean startYes(ServerPlayer player) {
        if (!this.isValid(player)) {
            return false;
        }
        this.clear();
        this.playerUuid = player.getUUID();
        this.yesStage = YesStage.TURNING;
        this.prepareTurn();
        LOGGER.info("[Spatial Audio Sequence] Entity {} turning toward {} before nodding", (Object)this.entity.getUUID(), (Object)player.getName().getString());
        return true;
    }

    public boolean startNo(ServerPlayer player) {
        if (!this.isValid(player)) {
            return false;
        }
        this.clear();
        this.playerUuid = player.getUUID();
        this.noStage = NoStage.TURNING;
        this.prepareTurn();
        LOGGER.info("[Spatial Audio Sequence] Entity {} turning toward {} before nodding", (Object)this.entity.getUUID(), (Object)player.getName().getString());
        return true;
    }

    public boolean tickYes() {
        ServerPlayer player = this.resolvePlayer();
        if (player == null) {
            return false;
        }
        this.stopMovement();
        if (this.yesStage == YesStage.TURNING) {
            if (this.turnToward(player)) {
                this.beginYes();
            }
            return true;
        }
        return (this.yesStage == YesStage.DOWN || this.yesStage == YesStage.UP) && this.tickYesMovement();
    }

    public boolean tickNo() {
        ServerPlayer player = this.resolvePlayer();
        if (player == null) {
            return false;
        }
        this.stopMovement();
        if (this.noStage == NoStage.TURNING) {
            if (this.turnToward(player)) {
                this.beginNo();
            }
            return true;
        }
        return (this.noStage == NoStage.LEFT || this.noStage == NoStage.RIGHT) && this.tickNoMovement();
    }

    public void clear() {
        this.yesStage = YesStage.NONE;
        this.noStage = NoStage.NONE;
        this.playerUuid = null;
        this.ticksRemaining = 0;
        this.lookTicks = 0;
        this.pitchSpeed = 0.0f;
        this.targetPitch = 0.0f;
        this.controlledPitch = 0.0f;
        this.startPitch = 0.0f;
        this.yawSpeed = 0.0f;
        this.targetYaw = 0.0f;
        this.controlledYaw = 0.0f;
        this.startYaw = 0.0f;
    }

    private void prepareTurn() {
        this.turningYaw = this.entity.yHeadRot;
        this.turningPitch = this.entity.getXRot();
        this.entity.getMimicLookController().stopLooking();
        this.stopMovement();
    }

    private boolean turnToward(ServerPlayer player) {
        ++this.lookTicks;
        Vec3 target = player.getEyePosition();
        Vec3 eye = this.entity.getEyePosition();
        double dx = target.x - eye.x;
        double dy = target.y - eye.y;
        double dz = target.z - eye.z;
        double horizontal = Math.sqrt(dx * dx + dz * dz);
        float wantedYaw = (float)(Mth.atan2((double)dz, (double)dx) * 57.29577951308232) - 90.0f;
        wantedYaw = this.entity.yBodyRot + Mth.clamp((float)Mth.wrapDegrees((float)(wantedYaw - this.entity.yBodyRot)), (float)-75.0f, (float)75.0f);
        float wantedPitch = (float)(-Mth.atan2((double)dy, (double)horizontal) * 57.29577951308232);
        if (MimicSetupStore.getSpawnMode().usesJimsMine()) {
            wantedPitch = Math.max(wantedPitch, -5.0f);
        }
        this.turningYaw = Mth.approachDegrees((float)this.turningYaw, (float)wantedYaw, (float)this.randomSpeed(3.0f));
        this.turningPitch = Mth.approachDegrees((float)this.turningPitch, (float)wantedPitch, (float)this.randomSpeed(2.5f));
        this.turningPitch = Mth.clamp((float)this.turningPitch, (float)-80.0f, (float)80.0f);
        this.entity.setYHeadRot(this.turningYaw);
        this.entity.setXRot(this.turningPitch);
        return Math.abs(Mth.wrapDegrees((float)(wantedYaw - this.entity.yHeadRot))) <= 6.0f || this.lookTicks >= 40;
    }

    private void beginYes() {
        this.ticksRemaining = this.randomTicks(60, 100);
        this.startPitch = this.controlledPitch = this.entity.getXRot();
        this.setNextYes(YesStage.DOWN);
        LOGGER.info("[Spatial Audio Sequence] Entity {} began nodding for {} ticks", (Object)this.entity.getUUID(), (Object)this.ticksRemaining);
    }

    private void setNextYes(YesStage stage) {
        this.yesStage = stage;
        this.pitchSpeed = this.random(10.0f, 20.0f);
        this.targetPitch = Mth.clamp((float)(this.startPitch + (stage == YesStage.DOWN ? 40.0f : -30.0f)), (float)-80.0f, (float)80.0f);
    }

    private boolean tickYesMovement() {
        if (--this.ticksRemaining <= 0) {
            LOGGER.info("[Spatial Audio Sequence] Entity {} completed nod_yes", (Object)this.entity.getUUID());
            return false;
        }
        this.controlledPitch = Mth.clamp((float)Mth.approach((float)this.controlledPitch, (float)this.targetPitch, (float)this.pitchSpeed), (float)-80.0f, (float)80.0f);
        this.entity.setXRot(this.controlledPitch);
        if (Math.abs(this.targetPitch - this.controlledPitch) <= 0.5f) {
            this.controlledPitch = this.targetPitch;
            this.entity.setXRot(this.controlledPitch);
            this.setNextYes(this.yesStage == YesStage.DOWN ? YesStage.UP : YesStage.DOWN);
        }
        return true;
    }

    private void beginNo() {
        this.ticksRemaining = this.randomTicks(60, 100);
        this.startYaw = this.controlledYaw = this.entity.yHeadRot;
        this.setNextNo(NoStage.LEFT);
    }

    private void setNextNo(NoStage stage) {
        this.noStage = stage;
        this.yawSpeed = this.random(10.0f, 20.0f);
        this.targetYaw = this.startYaw + (stage == NoStage.LEFT ? -35.0f : 35.0f);
    }

    private boolean tickNoMovement() {
        if (--this.ticksRemaining <= 0) {
            LOGGER.info("[Spatial Audio Sequence] Entity {} completed nod_no", (Object)this.entity.getUUID());
            return false;
        }
        this.controlledYaw = Mth.approachDegrees((float)this.controlledYaw, (float)this.targetYaw, (float)this.yawSpeed);
        this.entity.setYHeadRot(this.controlledYaw);
        if (Math.abs(Mth.wrapDegrees((float)(this.targetYaw - this.controlledYaw))) <= 0.5f) {
            this.controlledYaw = this.targetYaw;
            this.entity.setYHeadRot(this.controlledYaw);
            this.setNextNo(this.noStage == NoStage.LEFT ? NoStage.RIGHT : NoStage.LEFT);
        }
        return true;
    }

    private ServerPlayer resolvePlayer() {
        Level level;
        if (this.playerUuid == null || !((level = this.entity.level()) instanceof ServerLevel)) {
            return null;
        }
        ServerLevel level2 = (ServerLevel)level;
        ServerPlayer player = level2.getServer().getPlayerList().getPlayer(this.playerUuid);
        return this.isValid(player) && player.level() == this.entity.level() ? player : null;
    }

    private boolean isValid(ServerPlayer player) {
        return player != null && player.isAlive() && !player.isRemoved() && !player.isSpectator();
    }

    private void stopMovement() {
        this.entity.setSprinting(false);
        this.entity.getMimicPathController().setCommand(MimicPathCommand.stop());
        this.entity.getNavigation().stop();
    }

    private float randomSpeed(float minimum) {
        return Math.max(minimum, this.random(1.0f, 5.5f));
    }

    private float random(float min, float max) {
        return min + this.entity.getRandom().nextFloat() * (max - min);
    }

    private int randomTicks(int min, int max) {
        return min + this.entity.getRandom().nextInt(max - min + 1);
    }

    private static enum YesStage {
        NONE,
        TURNING,
        DOWN,
        UP;

    }

    private static enum NoStage {
        NONE,
        TURNING,
        LEFT,
        RIGHT;

    }
}
