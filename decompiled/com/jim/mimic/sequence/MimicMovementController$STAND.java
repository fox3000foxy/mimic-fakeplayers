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
import java.util.ArrayList;
import java.util.Locale;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public static final class MimicMovementController.STAND {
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

    public MimicMovementController.STAND(mimicv3Entity entity) {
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
