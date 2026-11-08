/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.util.Mth
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.phys.Vec3
 *  org.apache.logging.log4j.LogManager
 *  org.apache.logging.log4j.Logger
 */
package com.jim.mimic.sequence;

import com.jim.mimic.entity.mimicv3Entity;
import com.jim.mimic.pathing.command.MimicPathCommand;
import com.jim.mimic.setup.MimicSetupStore;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public static final class MimicSequenceController.LOOK_AT_PLAYER {
    private static final Logger LOGGER = LogManager.getLogger();
    private final mimicv3Entity entity;
    private int remainingTicks;
    private int lookTicks;
    private Vec3 target;
    private float controlledYaw;
    private float controlledPitch;

    public MimicSequenceController.LOOK_AT_PLAYER(mimicv3Entity entity) {
        this.entity = entity;
    }

    public boolean start(int durationTicks) {
        Level level = this.entity.level();
        if (!(level instanceof ServerLevel)) {
            return false;
        }
        ServerLevel level2 = (ServerLevel)level;
        this.clear();
        this.remainingTicks = Math.max(1, durationTicks);
        this.controlledYaw = this.entity.yHeadRot;
        this.controlledPitch = this.entity.getXRot();
        this.entity.setSprinting(false);
        this.entity.getMimicPathController().setCommand(MimicPathCommand.stop());
        this.entity.getNavigation().stop();
        this.entity.getMimicLookController().stopLooking();
        this.selectLook(level2);
        LOGGER.info("[Spatial Audio Sequence] Entity {} started idle-looking for {} ticks", (Object)this.entity.getUUID(), (Object)this.remainingTicks);
        return true;
    }

    public boolean tick() {
        Level level = this.entity.level();
        if (!(level instanceof ServerLevel)) {
            return false;
        }
        ServerLevel level2 = (ServerLevel)level;
        if (--this.remainingTicks <= 0) {
            LOGGER.info("[Spatial Audio Sequence] Entity {} finished idle-looking", (Object)this.entity.getUUID());
            return false;
        }
        this.entity.setSprinting(false);
        this.entity.getMimicPathController().setCommand(MimicPathCommand.stop());
        this.entity.getNavigation().stop();
        if (this.target == null || --this.lookTicks <= 0) {
            this.selectLook(level2);
        }
        this.turnToward(this.target);
        return true;
    }

    public void clear() {
        this.lookTicks = 0;
        this.remainingTicks = 0;
        this.target = null;
    }

    private void selectLook(ServerLevel level) {
        Vec3 eye = this.entity.getEyePosition();
        boolean atOrBelow = this.entity.getRandom().nextDouble() < 0.7;
        for (int attempt = 0; attempt < 32; ++attempt) {
            int z;
            int x = this.random(-10, 10);
            if (x * x + (z = this.random(-10, 10)) * z > 100) continue;
            int y = atOrBelow ? this.random(-6, 0) : this.random(1, 8);
            Vec3 candidate = eye.add((double)x, (double)y, (double)z);
            this.target = this.constrainPitch(eye, candidate);
            this.lookTicks = this.random(60, 300);
            return;
        }
        this.target = eye.add(Vec3.directionFromRotation((float)this.entity.getXRot(), (float)this.entity.yHeadRot).scale(6.0));
        this.lookTicks = 60;
    }

    private Vec3 constrainPitch(Vec3 eye, Vec3 point) {
        double dx = point.x - eye.x;
        double dy = point.y - eye.y;
        double dz = point.z - eye.z;
        double horizontal = Math.sqrt(dx * dx + dz * dz);
        double maxAngle = MimicSetupStore.getSpawnMode().usesJimsMine() ? 5.0 : 80.0;
        double minDy = -Math.tan(Math.toRadians(maxAngle)) * horizontal;
        return dy < minDy ? new Vec3(point.x, eye.y + minDy, point.z) : point;
    }

    private void turnToward(Vec3 point) {
        if (point == null) {
            return;
        }
        Vec3 eye = this.entity.getEyePosition();
        double dx = point.x - eye.x;
        double dy = point.y - eye.y;
        double dz = point.z - eye.z;
        double h = Math.sqrt(dx * dx + dz * dz);
        float yaw = (float)(Mth.atan2((double)dz, (double)dx) * 57.29577951308232) - 90.0f;
        yaw = this.entity.yBodyRot + Mth.clamp((float)Mth.wrapDegrees((float)(yaw - this.entity.yBodyRot)), (float)-75.0f, (float)75.0f);
        float wantedPitch = (float)(-Mth.atan2((double)dy, (double)h) * 57.29577951308232);
        this.controlledYaw = Mth.approachDegrees((float)this.controlledYaw, (float)yaw, (float)Math.max(3.0f, 1.4f + this.entity.getRandom().nextFloat() * 4.1f));
        this.controlledPitch = Mth.approachDegrees((float)this.controlledPitch, (float)wantedPitch, (float)Math.max(2.5f, 1.0f + this.entity.getRandom().nextFloat() * 4.5f));
        this.entity.setYHeadRot(this.controlledYaw);
        this.entity.setXRot(Mth.clamp((float)this.controlledPitch, (float)-80.0f, (float)80.0f));
    }

    private int random(int min, int max) {
        return min + this.entity.getRandom().nextInt(max - min + 1);
    }
}
