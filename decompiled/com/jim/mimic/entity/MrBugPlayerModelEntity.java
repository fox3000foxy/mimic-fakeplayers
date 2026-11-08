/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.network.syncher.EntityDataAccessor
 *  net.minecraft.network.syncher.EntityDataSerializer
 *  net.minecraft.network.syncher.EntityDataSerializers
 *  net.minecraft.network.syncher.SynchedEntityData
 *  net.minecraft.network.syncher.SynchedEntityData$Builder
 *  net.minecraft.world.entity.AnimationState
 *  net.minecraft.world.entity.EntityType
 *  net.minecraft.world.entity.EquipmentSlot
 *  net.minecraft.world.entity.Mob
 *  net.minecraft.world.entity.PathfinderMob
 *  net.minecraft.world.entity.ai.attributes.AttributeSupplier$Builder
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.phys.Vec3
 */
package com.jim.mimic.entity;

import com.jim.mimic.entity.mimicv3Entity;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class MrBugPlayerModelEntity
extends PathfinderMob {
    private static final int TRANSITION_TICKS = 80;
    private static final EntityDataAccessor<String> PLAYER_UUID = SynchedEntityData.defineId(MrBugPlayerModelEntity.class, (EntityDataSerializer)EntityDataSerializers.STRING);
    private static final EntityDataAccessor<String> PLAYER_NAME = SynchedEntityData.defineId(MrBugPlayerModelEntity.class, (EntityDataSerializer)EntityDataSerializers.STRING);
    private static final EntityDataAccessor<String> TEXTURE_VALUE = SynchedEntityData.defineId(MrBugPlayerModelEntity.class, (EntityDataSerializer)EntityDataSerializers.STRING);
    private static final EntityDataAccessor<String> TEXTURE_SIGNATURE = SynchedEntityData.defineId(MrBugPlayerModelEntity.class, (EntityDataSerializer)EntityDataSerializers.STRING);
    public final AnimationState playerSpawnAnimationState = new AnimationState();
    private double anchorX;
    private double anchorY;
    private double anchorZ;
    private float anchorYaw;
    private float anchorPitch;
    private int lifetime;
    private boolean anchorSet;

    public MrBugPlayerModelEntity(EntityType<? extends MrBugPlayerModelEntity> type, Level level) {
        super(type, level);
        this.setNoAi(true);
        this.setNoGravity(true);
        this.setInvulnerable(true);
        if (level.isClientSide) {
            this.playerSpawnAnimationState.start(0);
        }
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes();
    }

    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(PLAYER_UUID, (Object)"");
        builder.define(PLAYER_NAME, (Object)"");
        builder.define(TEXTURE_VALUE, (Object)"");
        builder.define(TEXTURE_SIGNATURE, (Object)"");
    }

    public void configureFromMimic(mimicv3Entity mimic, double x, double y, double z, float yaw, float pitch) {
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            this.setItemSlot(slot, mimic.getItemBySlot(slot).copy());
            this.setDropChance(slot, 0.0f);
        }
        this.anchorX = x;
        this.anchorY = y;
        this.anchorZ = z;
        this.anchorYaw = yaw;
        this.anchorPitch = pitch;
        this.anchorSet = true;
        this.entityData.set(PLAYER_UUID, (Object)mimic.getMimickedPlayerUuidString());
        this.entityData.set(PLAYER_NAME, (Object)mimic.getMimickedPlayerName());
        this.entityData.set(TEXTURE_VALUE, (Object)mimic.getMimickedTextureValue());
        this.entityData.set(TEXTURE_SIGNATURE, (Object)mimic.getMimickedTextureSignature());
        this.lockToAnchor();
    }

    public void tick() {
        super.tick();
        if (!this.anchorSet) {
            this.anchorX = this.getX();
            this.anchorY = this.getY();
            this.anchorZ = this.getZ();
            this.anchorYaw = this.getYRot();
            this.anchorPitch = this.getXRot();
            this.anchorSet = true;
        }
        this.lockToAnchor();
        if (this.level().isClientSide) {
            this.playerSpawnAnimationState.startIfStopped(0);
        } else if (++this.lifetime >= 80) {
            this.discard();
        }
    }

    private void lockToAnchor() {
        this.setPos(this.anchorX, this.anchorY, this.anchorZ);
        this.setDeltaMovement(Vec3.ZERO);
        this.getNavigation().stop();
        this.setYRot(this.anchorYaw);
        this.setYHeadRot(this.anchorYaw);
        this.yBodyRot = this.anchorYaw;
        this.setXRot(this.anchorPitch);
    }

    public UUID getMimickedPlayerUuid() {
        try {
            return UUID.fromString((String)this.entityData.get(PLAYER_UUID));
        }
        catch (IllegalArgumentException ignored) {
            return null;
        }
    }

    public String getMimickedPlayerName() {
        return (String)this.entityData.get(PLAYER_NAME);
    }

    public String getMimickedTextureValue() {
        return (String)this.entityData.get(TEXTURE_VALUE);
    }

    public String getMimickedTextureSignature() {
        return (String)this.entityData.get(TEXTURE_SIGNATURE);
    }

    public boolean isPushable() {
        return false;
    }

    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putDouble("AnchorX", this.anchorX);
        tag.putDouble("AnchorY", this.anchorY);
        tag.putDouble("AnchorZ", this.anchorZ);
        tag.putFloat("AnchorYaw", this.anchorYaw);
        tag.putFloat("AnchorPitch", this.anchorPitch);
        tag.putInt("Lifetime", this.lifetime);
        tag.putString("PlayerUUID", (String)this.entityData.get(PLAYER_UUID));
        tag.putString("PlayerName", this.getMimickedPlayerName());
        tag.putString("TextureValue", this.getMimickedTextureValue());
        tag.putString("TextureSignature", this.getMimickedTextureSignature());
    }

    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.anchorX = tag.getDouble("AnchorX");
        this.anchorY = tag.getDouble("AnchorY");
        this.anchorZ = tag.getDouble("AnchorZ");
        this.anchorYaw = tag.getFloat("AnchorYaw");
        this.anchorPitch = tag.getFloat("AnchorPitch");
        this.lifetime = tag.getInt("Lifetime");
        this.anchorSet = true;
        this.entityData.set(PLAYER_UUID, (Object)tag.getString("PlayerUUID"));
        this.entityData.set(PLAYER_NAME, (Object)tag.getString("PlayerName"));
        this.entityData.set(TEXTURE_VALUE, (Object)tag.getString("TextureValue"));
        this.entityData.set(TEXTURE_SIGNATURE, (Object)tag.getString("TextureSignature"));
    }
}
