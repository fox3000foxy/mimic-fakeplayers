/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.world.entity.AnimationState
 *  net.minecraft.world.entity.EntityType
 *  net.minecraft.world.entity.Mob
 *  net.minecraft.world.entity.PathfinderMob
 *  net.minecraft.world.entity.ai.attributes.AttributeSupplier$Builder
 *  net.minecraft.world.entity.ai.attributes.Attributes
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.phys.Vec3
 */
package com.jim.mimic.entity;

import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class MrBugTentaclesEntity
extends PathfinderMob {
    private static final int LIFE_TICKS = 30;
    public final AnimationState kidnapSpawnAnimationState = new AnimationState();
    private double anchorX;
    private double anchorY;
    private double anchorZ;
    private float anchorYaw;
    private boolean anchored;

    public MrBugTentaclesEntity(EntityType<? extends MrBugTentaclesEntity> type, Level level) {
        super(type, level);
        this.setNoAi(true);
        this.setNoGravity(true);
        this.setInvulnerable(true);
        this.noPhysics = true;
        if (level.isClientSide) {
            this.kidnapSpawnAnimationState.start(0);
        }
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 1.0).add(Attributes.MOVEMENT_SPEED, 0.0).add(Attributes.ATTACK_DAMAGE, 0.0);
    }

    public void placeEffect(double x, double y, double z, float yaw) {
        this.anchorX = x;
        this.anchorY = y;
        this.anchorZ = z;
        this.anchorYaw = yaw;
        this.anchored = true;
        this.moveTo(x, y, z, yaw, 0.0f);
    }

    public void tick() {
        super.tick();
        if (this.level().isClientSide) {
            if (!this.kidnapSpawnAnimationState.isStarted()) {
                this.kidnapSpawnAnimationState.start(this.tickCount);
            }
            return;
        }
        if (!this.anchored) {
            this.placeEffect(this.getX(), this.getY(), this.getZ(), this.getYRot());
        }
        this.setPos(this.anchorX, this.anchorY, this.anchorZ);
        this.setYRot(this.anchorYaw);
        this.setYHeadRot(this.anchorYaw);
        this.yBodyRot = this.anchorYaw;
        this.setDeltaMovement(Vec3.ZERO);
        this.getNavigation().stop();
        if (this.tickCount >= 30) {
            this.discard();
        }
    }

    public boolean isAttackable() {
        return false;
    }

    public boolean isPickable() {
        return false;
    }

    public boolean canBeCollidedWith() {
        return false;
    }
}
