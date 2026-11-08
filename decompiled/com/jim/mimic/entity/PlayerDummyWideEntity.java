/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.core.particles.ParticleOptions
 *  net.minecraft.core.particles.ParticleTypes
 *  net.minecraft.core.registries.BuiltInRegistries
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.network.chat.Component
 *  net.minecraft.network.syncher.EntityDataAccessor
 *  net.minecraft.network.syncher.EntityDataSerializer
 *  net.minecraft.network.syncher.EntityDataSerializers
 *  net.minecraft.network.syncher.SynchedEntityData
 *  net.minecraft.network.syncher.SynchedEntityData$Builder
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.world.entity.AnimationState
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.EntityType
 *  net.minecraft.world.entity.EquipmentSlot
 *  net.minecraft.world.entity.EquipmentSlot$Type
 *  net.minecraft.world.entity.Mob
 *  net.minecraft.world.entity.MobSpawnType
 *  net.minecraft.world.entity.PathfinderMob
 *  net.minecraft.world.entity.ai.attributes.AttributeSupplier$Builder
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.level.ServerLevelAccessor
 */
package com.jim.mimic.entity;

import com.jim.mimic.entity.mimicv3Entity;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.UUID;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;

public class PlayerDummyWideEntity
extends PathfinderMob {
    private static final int POSSESSED_ANIMATION_TICKS = 182;
    private static final int POSSESSED_FINAL_POSE_HOLD_TICKS = 300;
    private static final int LIFETIME_TICKS = 482;
    private static final int GENERIC_ANIMATION_TICKS = 70;
    private static final int MRBUG_APPEARANCE_TICKS = 80;
    private static final int CUSTOM_ASH_BUILDUP_TICKS = 20;
    private static final int CUSTOM_TRANSFORMATION_TICKS = 370;
    private static final EntityDataAccessor<String> PLAYER_UUID = SynchedEntityData.defineId(PlayerDummyWideEntity.class, (EntityDataSerializer)EntityDataSerializers.STRING);
    private static final EntityDataAccessor<String> PLAYER_NAME = SynchedEntityData.defineId(PlayerDummyWideEntity.class, (EntityDataSerializer)EntityDataSerializers.STRING);
    private static final EntityDataAccessor<String> TEXTURE_VALUE = SynchedEntityData.defineId(PlayerDummyWideEntity.class, (EntityDataSerializer)EntityDataSerializers.STRING);
    private static final EntityDataAccessor<String> TEXTURE_SIGNATURE = SynchedEntityData.defineId(PlayerDummyWideEntity.class, (EntityDataSerializer)EntityDataSerializers.STRING);
    private static final EntityDataAccessor<Boolean> SLIM_MODEL = SynchedEntityData.defineId(PlayerDummyWideEntity.class, (EntityDataSerializer)EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<String> CUSTOM_TRANSFORMATION = SynchedEntityData.defineId(PlayerDummyWideEntity.class, (EntityDataSerializer)EntityDataSerializers.STRING);
    private static final EntityDataAccessor<Integer> GENERIC_VARIANT = SynchedEntityData.defineId(PlayerDummyWideEntity.class, (EntityDataSerializer)EntityDataSerializers.INT);
    public final AnimationState possessedAnimationState = new AnimationState();
    public final AnimationState genericAnimationState = new AnimationState();
    private double anchorX;
    private double anchorY;
    private double anchorZ;
    private float anchorYaw;
    private float anchorPitch;
    private int lifetime;
    private boolean customEntitySpawned;
    private boolean animationStarted;
    private boolean anchorInitialized;

    public PlayerDummyWideEntity(EntityType<? extends PlayerDummyWideEntity> type, Level level) {
        super(type, level);
        this.setNoAi(true);
        this.setInvulnerable(true);
        this.setNoGravity(true);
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
        builder.define(SLIM_MODEL, (Object)false);
        builder.define(CUSTOM_TRANSFORMATION, (Object)"");
        builder.define(GENERIC_VARIANT, (Object)1);
    }

    public void configureCustomTransformation(String entityId) {
        this.entityData.set(CUSTOM_TRANSFORMATION, (Object)(entityId == null ? "" : entityId.trim()));
        this.entityData.set(GENERIC_VARIANT, (Object)(this.random.nextBoolean() ? 1 : 2));
    }

    public void configureFromMimic(mimicv3Entity mimic, double x, double y, double z, float yaw, float pitch, boolean showNameTag) {
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            if (slot.getType() != EquipmentSlot.Type.HUMANOID_ARMOR) continue;
            this.setItemSlot(slot, mimic.getItemBySlot(slot).copy());
            this.setDropChance(slot, 0.0f);
        }
        this.anchorX = x;
        this.anchorY = y;
        this.anchorZ = z;
        this.anchorYaw = yaw;
        this.anchorPitch = pitch;
        this.anchorInitialized = true;
        this.entityData.set(PLAYER_UUID, (Object)mimic.getMimickedPlayerUuidString());
        this.entityData.set(PLAYER_NAME, (Object)mimic.getMimickedPlayerName());
        this.entityData.set(TEXTURE_VALUE, (Object)mimic.getMimickedTextureValue());
        this.entityData.set(TEXTURE_SIGNATURE, (Object)mimic.getMimickedTextureSignature());
        this.entityData.set(SLIM_MODEL, (Object)PlayerDummyWideEntity.textureUsesSlimModel(mimic.getMimickedTextureValue()));
        if (showNameTag && !mimic.getMimickedPlayerName().isBlank()) {
            this.setCustomName((Component)Component.literal((String)mimic.getMimickedPlayerName()));
            this.setCustomNameVisible(true);
        } else {
            this.setCustomName(null);
            this.setCustomNameVisible(false);
        }
        this.lockToAnchor();
    }

    private static boolean textureUsesSlimModel(String textureValue) {
        if (textureValue == null || textureValue.isBlank()) {
            return false;
        }
        try {
            String textureJson = new String(Base64.getDecoder().decode(textureValue), StandardCharsets.UTF_8);
            return textureJson.matches("(?s).*\\\"model\\\"\\s*:\\s*\\\"slim\\\".*");
        }
        catch (IllegalArgumentException ignored) {
            return false;
        }
    }

    public void tick() {
        super.tick();
        if (!this.anchorInitialized) {
            this.anchorX = this.getX();
            this.anchorY = this.getY();
            this.anchorZ = this.getZ();
            this.anchorYaw = this.getYRot();
            this.anchorPitch = this.getXRot();
            this.anchorInitialized = true;
        }
        this.lockToAnchor();
        if (this.level().isClientSide && !this.animationStarted) {
            if (this.usesGenericTransformation()) {
                this.genericAnimationState.start(this.tickCount);
            } else {
                this.possessedAnimationState.start(this.tickCount);
            }
            this.animationStarted = true;
        }
        if (!this.level().isClientSide) {
            ++this.lifetime;
            int appearanceTick = this.transformationAppearanceTick();
            if (this.usesGenericTransformation() && !this.isMrBugTransformation() && this.lifetime >= appearanceTick - 20 && this.lifetime < appearanceTick) {
                this.spawnRisingAshParticles(appearanceTick);
            }
            if (this.usesGenericTransformation() && !this.customEntitySpawned && this.lifetime >= appearanceTick) {
                this.customEntitySpawned = this.spawnCustomTransformationEntity();
                if (this.customEntitySpawned && !this.isMrBugTransformation()) {
                    this.spawnCustomEntityAppearanceParticles();
                }
            }
            if (this.usesGenericTransformation() && this.lifetime >= 370) {
                if (!this.isMrBugTransformation()) {
                    this.spawnTransformationParticles();
                }
                this.discard();
            } else if (!this.usesGenericTransformation() && this.lifetime >= 482) {
                this.spawnTransformationParticles();
                this.discard();
            }
        }
    }

    private boolean spawnCustomTransformationEntity() {
        Level level = this.level();
        if (!(level instanceof ServerLevel)) {
            return false;
        }
        ServerLevel serverLevel = (ServerLevel)level;
        ResourceLocation entityId = ResourceLocation.tryParse((String)((String)this.entityData.get(CUSTOM_TRANSFORMATION)));
        if (entityId == null || !BuiltInRegistries.ENTITY_TYPE.containsKey(entityId)) {
            return false;
        }
        Entity transformed = ((EntityType)BuiltInRegistries.ENTITY_TYPE.get(entityId)).create((Level)serverLevel);
        if (transformed == null) {
            return false;
        }
        transformed.moveTo(this.anchorX, this.anchorY, this.anchorZ, this.anchorYaw, this.anchorPitch);
        if (transformed instanceof Mob) {
            Mob mob = (Mob)transformed;
            mob.finalizeSpawn((ServerLevelAccessor)serverLevel, serverLevel.getCurrentDifficultyAt(this.blockPosition()), MobSpawnType.TRIGGERED, null);
        }
        return serverLevel.addFreshEntity(transformed);
    }

    private void spawnCustomEntityAppearanceParticles() {
        Level level = this.level();
        if (!(level instanceof ServerLevel)) {
            return;
        }
        ServerLevel serverLevel = (ServerLevel)level;
        double bodyY = this.anchorY + 1.0;
        serverLevel.sendParticles((ParticleOptions)ParticleTypes.CLOUD, this.anchorX, bodyY, this.anchorZ, 64, 0.2, 0.35, 0.2, 0.055);
        serverLevel.sendParticles((ParticleOptions)ParticleTypes.DRIPPING_WATER, this.anchorX, bodyY, this.anchorZ, 12, 0.35, 0.65, 0.35, 0.02);
    }

    private int transformationAppearanceTick() {
        return this.isMrBugTransformation() ? 80 : 70;
    }

    private boolean isMrBugTransformation() {
        return "mimic:mrbug".equals(this.entityData.get(CUSTOM_TRANSFORMATION));
    }

    private void spawnRisingAshParticles(int appearanceTick) {
        Level level = this.level();
        if (!(level instanceof ServerLevel)) {
            return;
        }
        ServerLevel serverLevel = (ServerLevel)level;
        int firstBuildupTick = appearanceTick - 20;
        double progress = (double)(this.lifetime - firstBuildupTick) / 19.0;
        double layerY = this.anchorY + Math.min(1.0, Math.max(0.0, progress)) * 2.0;
        serverLevel.sendParticles((ParticleOptions)ParticleTypes.ASH, this.anchorX, layerY, this.anchorZ, 40, 0.28, 0.06, 0.28, 0.015);
    }

    private void spawnTransformationParticles() {
        Level level = this.level();
        if (!(level instanceof ServerLevel)) {
            return;
        }
        ServerLevel serverLevel = (ServerLevel)level;
        double burstY = this.anchorY + 1.0;
        serverLevel.sendParticles((ParticleOptions)ParticleTypes.CLOUD, this.anchorX, burstY, this.anchorZ, 35, 0.35, 0.75, 0.35, 0.08);
        serverLevel.sendParticles((ParticleOptions)ParticleTypes.CAMPFIRE_COSY_SMOKE, this.anchorX, burstY, this.anchorZ, 7, 0.2, 0.45, 0.2, 0.025);
    }

    private void lockToAnchor() {
        this.setPos(this.anchorX, this.anchorY, this.anchorZ);
        this.setDeltaMovement(0.0, 0.0, 0.0);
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

    public boolean usesSlimModel() {
        return (Boolean)this.entityData.get(SLIM_MODEL);
    }

    public boolean usesGenericTransformation() {
        return !((String)this.entityData.get(CUSTOM_TRANSFORMATION)).isBlank();
    }

    public boolean usesGenericAnimationTwo() {
        return (Integer)this.entityData.get(GENERIC_VARIANT) == 2;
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
        tag.putBoolean("SlimModel", this.usesSlimModel());
        tag.putString("CustomTransformation", (String)this.entityData.get(CUSTOM_TRANSFORMATION));
        tag.putInt("GenericVariant", ((Integer)this.entityData.get(GENERIC_VARIANT)).intValue());
        tag.putBoolean("CustomEntitySpawned", this.customEntitySpawned);
    }

    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.anchorX = tag.getDouble("AnchorX");
        this.anchorY = tag.getDouble("AnchorY");
        this.anchorZ = tag.getDouble("AnchorZ");
        this.anchorYaw = tag.getFloat("AnchorYaw");
        this.anchorPitch = tag.getFloat("AnchorPitch");
        this.lifetime = tag.getInt("Lifetime");
        this.anchorInitialized = true;
        this.entityData.set(PLAYER_UUID, (Object)tag.getString("PlayerUUID"));
        this.entityData.set(PLAYER_NAME, (Object)tag.getString("PlayerName"));
        this.entityData.set(TEXTURE_VALUE, (Object)tag.getString("TextureValue"));
        this.entityData.set(TEXTURE_SIGNATURE, (Object)tag.getString("TextureSignature"));
        this.entityData.set(SLIM_MODEL, (Object)tag.getBoolean("SlimModel"));
        this.entityData.set(CUSTOM_TRANSFORMATION, (Object)tag.getString("CustomTransformation"));
        this.entityData.set(GENERIC_VARIANT, (Object)(tag.contains("GenericVariant") ? tag.getInt("GenericVariant") : 1));
        this.customEntitySpawned = tag.getBoolean("CustomEntitySpawned");
    }
}
