/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.core.BlockPos
 *  net.minecraft.core.HolderLookup$Provider
 *  net.minecraft.core.Position
 *  net.minecraft.core.Vec3i
 *  net.minecraft.core.particles.ParticleOptions
 *  net.minecraft.core.particles.ParticleTypes
 *  net.minecraft.core.registries.BuiltInRegistries
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.nbt.Tag
 *  net.minecraft.network.chat.Component
 *  net.minecraft.network.syncher.EntityDataAccessor
 *  net.minecraft.network.syncher.EntityDataSerializer
 *  net.minecraft.network.syncher.EntityDataSerializers
 *  net.minecraft.network.syncher.SynchedEntityData
 *  net.minecraft.network.syncher.SynchedEntityData$Builder
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.sounds.SoundEvent
 *  net.minecraft.tags.FluidTags
 *  net.minecraft.tags.ItemTags
 *  net.minecraft.util.Mth
 *  net.minecraft.world.InteractionHand
 *  net.minecraft.world.SimpleContainer
 *  net.minecraft.world.damagesource.DamageSource
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.EntityDimensions
 *  net.minecraft.world.entity.EntityType
 *  net.minecraft.world.entity.EquipmentSlot
 *  net.minecraft.world.entity.Mob
 *  net.minecraft.world.entity.NeutralMob
 *  net.minecraft.world.entity.Pose
 *  net.minecraft.world.entity.ai.attributes.AttributeInstance
 *  net.minecraft.world.entity.ai.attributes.AttributeSupplier$Builder
 *  net.minecraft.world.entity.ai.attributes.Attributes
 *  net.minecraft.world.entity.ai.control.BodyRotationControl
 *  net.minecraft.world.entity.ai.navigation.PathNavigation
 *  net.minecraft.world.entity.item.ItemEntity
 *  net.minecraft.world.entity.monster.Enemy
 *  net.minecraft.world.entity.monster.Monster
 *  net.minecraft.world.entity.player.Inventory
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.item.ItemStack
 *  net.minecraft.world.level.BlockGetter
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.level.block.DoorBlock
 *  net.minecraft.world.level.block.state.BlockState
 *  net.minecraft.world.level.block.state.properties.Property
 *  net.minecraft.world.level.pathfinder.Path
 *  net.minecraft.world.level.pathfinder.PathType
 *  net.minecraft.world.phys.Vec3
 *  net.neoforged.fml.loading.FMLPaths
 *  net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent
 *  org.apache.logging.log4j.LogManager
 *  org.apache.logging.log4j.Logger
 */
package com.jim.mimic.entity;

import com.jim.mimic.entity.MineHazards;
import com.jim.mimic.entity.PaulasaurusEntity;
import com.jim.mimic.look.MimicLookController;
import com.jim.mimic.movement.MovementClip;
import com.jim.mimic.movement.MovementClipPlaybackController;
import com.jim.mimic.network.server.AudioSender;
import com.jim.mimic.network.server.ServerAudioLibrary;
import com.jim.mimic.pathing.command.MimicPathCommand;
import com.jim.mimic.pathing.command.MimicPathCommandType;
import com.jim.mimic.pathing.controller.MimicPathController;
import com.jim.mimic.pathing.navigation.MimicAmphibiousPathNavigation;
import com.jim.mimic.perception.mimicPerception;
import com.jim.mimic.sequence.MimicRoutine;
import com.jim.mimic.sequence.MimicSequence;
import com.jim.mimic.sequence.MimicSequenceController;
import com.jim.mimic.sequence.SequenceRequest;
import com.jim.mimic.setup.MimicSetupStore;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Position;
import net.minecraft.core.Vec3i;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class mimicv3Entity
extends Monster {
    private final MovementClipPlaybackController movementClipPlaybackController = new MovementClipPlaybackController(this);
    private static final double NORMAL_ITEM_PICKUP_HORIZONTAL_RANGE = 0.75;
    private static final double NORMAL_ITEM_PICKUP_VERTICAL_RANGE = 0.5;
    private static final double MONSTER_DEFENSE_SEARCH_RANGE = 64.0;
    private static final double MINIMUM_MONSTER_ESCAPE_DISTANCE = 24.0;
    private static final double MONSTER_FOLLOW_RANGE_BUFFER = 10.0;
    private static final double SINGLE_MONSTER_FIGHT_CHECK_RANGE = 20.0;
    private static final double ORDINARY_MONSTER_MAX_HEALTH = 40.0;
    private static final int MONSTER_ESCAPE_STUCK_TICKS = 40;
    private static final int MONSTER_ATTACK_INTERVAL_TICKS = 12;
    private static final float HOSTILE_MOB_DAMAGE = 0.01f;
    private static final double NORMAL_PATH_SEARCH_RANGE = 50.0;
    private static final double JIMS_MINE_PATH_SEARCH_RANGE = 512.0;
    private static final float JIMS_MINE_VISITED_NODE_MULTIPLIER = 16.0f;
    private static final int AVOIDANCE_CATCHUP_MAX_TICKS = 200;
    private static final int AVOIDANCE_CATCHUP_NO_PROGRESS_TICKS = 60;
    private static final int AVOIDANCE_FALLBACK_TICKS = 600;
    private static final double AVOIDANCE_EMERGENCY_DISTANCE = 3.0;
    private static final double AVOIDANCE_CATCHUP_ARRIVAL_DISTANCE = 9.0;
    private static final float DAMAGE_BEFORE_TRANSFORMATION = 35.0f;
    private Mob defensiveThreat;
    private boolean defensiveFightMode;
    private boolean defensiveFightBecauseSingleMonster;
    private int defensiveNoProgressTicks;
    private int defensiveProgressCheckTicks;
    private int defensiveAttackCooldown;
    private Vec3 defensiveProgressPosition;
    private Boolean usingJimsMinePathSearch;
    private final MineHazards jimsMineHazardScanner = new MineHazards(this);
    private boolean avoidingJimsMineHazard;
    private String activeJimsMineHazardKey;
    private int avoidanceCatchupTicks;
    private int avoidanceCatchupNoProgressTicks;
    private Vec3 avoidanceCatchupProgressPosition;
    private int avoidanceFallbackTicks;
    private boolean surfaceSwimmingActive;
    private int surfaceBobCycle = -1;
    private double surfaceBobMaximumDepth = 0.55;
    private boolean waterTraversalAllowed;
    private BlockPos waterExitTarget;
    private int waterExitRepathTicks;
    private int waterExitSearchCooldown;
    public static final UUID GORT_PROFILE_UUID = UUID.nameUUIDFromBytes("mimic:gort:itsjim2".getBytes(StandardCharsets.UTF_8));
    public static final UUID ITSJIM2_PROFILE_UUID = UUID.nameUUIDFromBytes("mimic:special:itsjim2".getBytes(StandardCharsets.UTF_8));
    public static final UUID ITSJIM2_VOICE_UUID = UUID.fromString("a7a6b3e5-d0f9-4c0a-a9b7-8d5a2829bab2");
    private static final EntityDataAccessor<String> LOOK_MODE = SynchedEntityData.defineId(mimicv3Entity.class, (EntityDataSerializer)EntityDataSerializers.STRING);
    private static final EntityDataAccessor<String> MIMIC_ID = SynchedEntityData.defineId(mimicv3Entity.class, (EntityDataSerializer)EntityDataSerializers.STRING);
    private static final EntityDataAccessor<String> MIMICKED_TEXTURE_VALUE = SynchedEntityData.defineId(mimicv3Entity.class, (EntityDataSerializer)EntityDataSerializers.STRING);
    private static final EntityDataAccessor<String> MIMICKED_TEXTURE_SIGNATURE = SynchedEntityData.defineId(mimicv3Entity.class, (EntityDataSerializer)EntityDataSerializers.STRING);
    private static final EntityDataAccessor<Boolean> HORROR_FACE = SynchedEntityData.defineId(mimicv3Entity.class, (EntityDataSerializer)EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> WALKING_GAZE_ACTIVE = SynchedEntityData.defineId(mimicv3Entity.class, (EntityDataSerializer)EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Float> WALKING_GAZE_YAW = SynchedEntityData.defineId(mimicv3Entity.class, (EntityDataSerializer)EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> WALKING_GAZE_PITCH = SynchedEntityData.defineId(mimicv3Entity.class, (EntityDataSerializer)EntityDataSerializers.FLOAT);
    private final SimpleContainer sequenceInventory = new SimpleContainer(36);
    private static final int MIN_HAND_CYCLE_TICKS = 40;
    private static final int MAX_HAND_CYCLE_TICKS = 1800;
    private static final String HAND_CYCLE_TIMER_NBT = "MimicHandCycleTicks";
    private int handCycleTicksRemaining = -1;
    private static final EntityDataAccessor<String> MIMICKED_PLAYER_UUID = SynchedEntityData.defineId(mimicv3Entity.class, (EntityDataSerializer)EntityDataSerializers.STRING);
    private static final EntityDataAccessor<String> MIMICKED_PLAYER_NAME = SynchedEntityData.defineId(mimicv3Entity.class, (EntityDataSerializer)EntityDataSerializers.STRING);
    private static final String TARGET_PLAYER_NBT = "target_player";
    private final MimicPathController mimicPathController = new MimicPathController(this);
    private final mimicPerception perception = new mimicPerception(this);
    private final MimicLookController mimicLookController = new MimicLookController(this);
    private final MimicSequenceController mimicSequenceController = new MimicSequenceController(this);
    private final MimicRoutine masterSequenceController = new MimicRoutine(this);
    private static final float MAX_HEAD_BODY_ANGLE = 50.0f;
    private static final float MINIMUM_HEAD_MOVEMENT = 0.01f;
    private float previousHeadYaw;
    private float latestHeadTurnSpeed;
    private boolean bodyFollowingHead;
    private static final Logger LOGGER = LogManager.getLogger();
    private int mimicAudioCooldownTicks;

    public mimicv3Entity(EntityType<mimicv3Entity> type, Level world) {
        super(type, world);
        this.setPathfindingMalus(PathType.WATER, -1.0f);
        this.xpReward = 0;
        this.setNoAi(false);
        this.setPersistenceRequired();
        this.setCustomName((Component)Component.literal((String)"OJ"));
        this.setCustomNameVisible(!MimicSetupStore.getSpawnMode().usesJimsMine());
        if (this.getMimicId().isEmpty()) {
            this.setMimicId("mimic_" + UUID.randomUUID().toString().substring(0, 8));
        }
    }

    public SimpleContainer getSequenceInventory() {
        return this.sequenceInventory;
    }

    public void copyInventoryAndEquipmentFrom(Player player) {
        if (player == null) {
            return;
        }
        this.sequenceInventory.clearContent();
        Inventory playerInventory = player.getInventory();
        int selectedSlot = playerInventory.selected;
        int mainSlots = Math.min(36, playerInventory.getContainerSize());
        for (int slot = 0; slot < mainSlots; ++slot) {
            if (slot == selectedSlot) continue;
            this.sequenceInventory.setItem(slot, playerInventory.getItem(slot).copy());
        }
        this.sequenceInventory.setChanged();
        this.setItemSlot(EquipmentSlot.MAINHAND, player.getMainHandItem().copy());
        this.setItemSlot(EquipmentSlot.OFFHAND, player.getOffhandItem().copy());
        this.setItemSlot(EquipmentSlot.HEAD, player.getItemBySlot(EquipmentSlot.HEAD).copy());
        this.setItemSlot(EquipmentSlot.CHEST, player.getItemBySlot(EquipmentSlot.CHEST).copy());
        this.setItemSlot(EquipmentSlot.LEGS, player.getItemBySlot(EquipmentSlot.LEGS).copy());
        this.setItemSlot(EquipmentSlot.FEET, player.getItemBySlot(EquipmentSlot.FEET).copy());
    }

    protected void dropEquipment() {
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            ItemStack equipped = this.getItemBySlot(slot);
            if (equipped.isEmpty()) continue;
            this.spawnAtLocation(equipped.copy());
            this.setItemSlot(slot, ItemStack.EMPTY);
        }
        for (int slot = 0; slot < this.sequenceInventory.getContainerSize(); ++slot) {
            ItemStack stored = this.sequenceInventory.getItem(slot);
            if (stored.isEmpty()) continue;
            this.spawnAtLocation(stored.copy());
            this.sequenceInventory.setItem(slot, ItemStack.EMPTY);
        }
        this.sequenceInventory.setChanged();
    }

    protected float getEquipmentDropChance(EquipmentSlot slot) {
        return 0.0f;
    }

    public int getMaxHeadYRot() {
        return 180;
    }

    public int getMaxHeadXRot() {
        return 90;
    }

    protected void registerGoals() {
        super.registerGoals();
    }

    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return false;
    }

    protected PathNavigation createNavigation(Level level) {
        return new MimicAmphibiousPathNavigation((Mob)this, level);
    }

    public EntityDimensions getDefaultDimensions(Pose pose) {
        EntityDimensions normal = super.getDefaultDimensions(pose);
        if (pose == Pose.SWIMMING) {
            return EntityDimensions.scalable((float)normal.width(), (float)0.6f).withEyeHeight(0.4f);
        }
        return normal;
    }

    public int getMaxFallDistance() {
        if (this.mimicPathController != null && this.mimicPathController.isFollowingEntity()) {
            return 22;
        }
        return super.getMaxFallDistance();
    }

    protected int calculateFallDamage(float fallDistance, float damageMultiplier) {
        return Math.min(super.calculateFallDamage(fallDistance, damageMultiplier), 1);
    }

    public SoundEvent getHurtSound(DamageSource ds) {
        return (SoundEvent)BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.parse((String)"entity.generic.hurt"));
    }

    public SoundEvent getDeathSound() {
        return (SoundEvent)BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.parse((String)"entity.generic.death"));
    }

    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(LOOK_MODE, (Object)"IDLE");
        builder.define(MIMIC_ID, (Object)"");
        builder.define(MIMICKED_PLAYER_UUID, (Object)"");
        builder.define(MIMICKED_PLAYER_NAME, (Object)"");
        builder.define(MIMICKED_TEXTURE_VALUE, (Object)"");
        builder.define(MIMICKED_TEXTURE_SIGNATURE, (Object)"");
        builder.define(HORROR_FACE, (Object)false);
        builder.define(WALKING_GAZE_ACTIVE, (Object)false);
        builder.define(WALKING_GAZE_YAW, (Object)Float.valueOf(0.0f));
        builder.define(WALKING_GAZE_PITCH, (Object)Float.valueOf(0.0f));
    }

    public void setWalkingGaze(float yaw, float pitch) {
        this.entityData.set(WALKING_GAZE_YAW, (Object)Float.valueOf(yaw));
        this.entityData.set(WALKING_GAZE_PITCH, (Object)Float.valueOf(pitch));
        this.entityData.set(WALKING_GAZE_ACTIVE, (Object)true);
    }

    public void clearWalkingGaze() {
        this.entityData.set(WALKING_GAZE_ACTIVE, (Object)false);
    }

    private void applySyncedWalkingGaze() {
        if (!((Boolean)this.entityData.get(WALKING_GAZE_ACTIVE)).booleanValue()) {
            return;
        }
        this.setYHeadRot(Mth.approachDegrees((float)this.yHeadRot, (float)((Float)this.entityData.get(WALKING_GAZE_YAW)).floatValue(), (float)2.5f));
        this.setXRot(Mth.approachDegrees((float)this.getXRot(), (float)((Float)this.entityData.get(WALKING_GAZE_PITCH)).floatValue(), (float)1.5f));
    }

    public boolean hurt(DamageSource source, float amount) {
        Mob attacker;
        Entity entity = source.getEntity();
        if (entity instanceof Mob && (attacker = (Mob)entity) instanceof Enemy && !(attacker instanceof mimicv3Entity) && !(attacker instanceof PaulasaurusEntity)) {
            amount = Math.min(amount, 0.01f);
        }
        float healthBeforeHit = this.getHealth();
        boolean wasHurt = super.hurt(source, amount);
        if (wasHurt && !this.level().isClientSide && this.getHealth() < healthBeforeHit && this.getHealth() <= this.getMaxHealth() - 35.0f && !this.isInvulnerable()) {
            ServerPlayer player;
            Entity entity2 = source.getEntity();
            ServerPlayer target = entity2 instanceof ServerPlayer && (player = (ServerPlayer)entity2).isAlive() && !player.isSpectator() ? player : this.findDamageTransformationTarget();
            this.getMasterSequenceController().beginHorrorTransition(target);
        }
        return wasHurt;
    }

    private ServerPlayer findDamageTransformationTarget() {
        ServerPlayer target;
        Level level = this.level();
        if (!(level instanceof ServerLevel)) {
            return null;
        }
        ServerLevel serverLevel = (ServerLevel)level;
        UUID targetUuid = this.getTargetPlayerUuid();
        if (targetUuid != null && (target = serverLevel.getServer().getPlayerList().getPlayer(targetUuid)) != null && target.level() == this.level() && target.isAlive() && !target.isSpectator()) {
            return target;
        }
        return serverLevel.players().stream().filter(player -> player.isAlive() && !player.isSpectator()).min(Comparator.comparingDouble(arg_0 -> ((mimicv3Entity)this).distanceToSqr(arg_0))).orElse(null);
    }

    public boolean isHorrorFaceActive() {
        return (Boolean)this.entityData.get(HORROR_FACE);
    }

    public void setHorrorFaceActive(boolean active) {
        this.entityData.set(HORROR_FACE, (Object)active);
    }

    public void setMimicId(String id) {
        this.entityData.set(MIMIC_ID, (Object)id);
    }

    public String getMimicId() {
        return (String)this.entityData.get(MIMIC_ID);
    }

    public boolean hasMimicId(String id) {
        return this.getMimicId().equalsIgnoreCase(id);
    }

    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putString("LookMode", this.getLookModeName());
        this.masterSequenceController.save(tag);
        tag.putString("MimickedPlayerUUID", this.getMimickedPlayerUuidString());
        tag.putString("MimickedPlayerName", this.getMimickedPlayerName());
        tag.putString("MimickedTextureValue", this.getMimickedTextureValue());
        tag.putString("MimickedTextureSignature", this.getMimickedTextureSignature());
        tag.putInt(HAND_CYCLE_TIMER_NBT, this.handCycleTicksRemaining);
        tag.put("MimicSequenceInventory", (Tag)this.sequenceInventory.createTag((HolderLookup.Provider)this.registryAccess()));
    }

    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("LookMode")) {
            this.setLookModeName(tag.getString("LookMode"));
        }
        this.masterSequenceController.load(tag);
        if (tag.contains(HAND_CYCLE_TIMER_NBT)) {
            this.handCycleTicksRemaining = tag.getInt(HAND_CYCLE_TIMER_NBT);
        }
        if (tag.contains("MimicSequenceInventory", 9)) {
            this.sequenceInventory.fromTag(tag.getList("MimicSequenceInventory", 10), (HolderLookup.Provider)this.registryAccess());
        }
        String mimickedUuidText = tag.getString("MimickedPlayerUUID");
        String mimickedName = tag.getString("MimickedPlayerName");
        this.setMimickedPlayerTexture(tag.getString("MimickedTextureValue"), tag.getString("MimickedTextureSignature"));
        if (!mimickedUuidText.isBlank()) {
            try {
                this.setMimickedPlayerIdentity(UUID.fromString(mimickedUuidText), mimickedName);
            }
            catch (IllegalArgumentException exception) {
                LOGGER.warn("Mimic {} has invalid MimickedPlayerUUID: {}", (Object)this.getUUID(), (Object)mimickedUuidText);
            }
        }
    }

    public void setTargetPlayerUuid(UUID playerUuid) {
        if (playerUuid == null) {
            this.getPersistentData().remove(TARGET_PLAYER_NBT);
            return;
        }
        this.getPersistentData().putUUID(TARGET_PLAYER_NBT, playerUuid);
    }

    public UUID getTargetPlayerUuid() {
        if (!this.getPersistentData().hasUUID(TARGET_PLAYER_NBT)) {
            return null;
        }
        return this.getPersistentData().getUUID(TARGET_PLAYER_NBT);
    }

    public boolean hasTargetPlayer() {
        return this.getPersistentData().hasUUID(TARGET_PLAYER_NBT);
    }

    public void setLookModeName(String mode) {
        this.entityData.set(LOOK_MODE, (Object)mode);
    }

    public String getLookModeName() {
        return (String)this.entityData.get(LOOK_MODE);
    }

    public static void init(RegisterSpawnPlacementsEvent event) {
    }

    public static AttributeSupplier.Builder createAttributes() {
        AttributeSupplier.Builder builder = Mob.createMobAttributes();
        builder = builder.add(Attributes.MOVEMENT_SPEED, 0.3);
        builder = builder.add(Attributes.MAX_HEALTH, 200.0);
        builder = builder.add(Attributes.ARMOR, 0.0);
        builder = builder.add(Attributes.ATTACK_DAMAGE, 3.0);
        builder = builder.add(Attributes.FOLLOW_RANGE, 50.0);
        builder = builder.add(Attributes.MINING_EFFICIENCY, 0.0);
        builder = builder.add(Attributes.BLOCK_BREAK_SPEED, 1.0);
        builder = builder.add(Attributes.SUBMERGED_MINING_SPEED, 0.2);
        builder = builder.add(Attributes.STEP_HEIGHT, 0.6);
        return builder;
    }

    public mimicPerception getPerception() {
        return this.perception;
    }

    public MimicPathController getMimicPathController() {
        return this.mimicPathController;
    }

    public MimicLookController getMimicLookController() {
        return this.mimicLookController;
    }

    public boolean playMovementClip(MovementClip clip) {
        return this.movementClipPlaybackController.start(clip);
    }

    public boolean canPlayMovementClip(MovementClip clip) {
        return this.movementClipPlaybackController.hasRoom(clip);
    }

    public boolean canPlayMovementClipAtBodyYaw(MovementClip clip, float bodyYaw) {
        return this.movementClipPlaybackController.hasRoomAtBodyYaw(clip, bodyYaw);
    }

    public boolean playMovementClipAsSequence(MovementClip clip) {
        return this.movementClipPlaybackController.startAsSequence(clip);
    }

    public void cancelMovementClip() {
        this.movementClipPlaybackController.cancel();
    }

    public boolean isPlayingMovementClip() {
        return this.movementClipPlaybackController.isPlaying();
    }

    public MimicSequenceController getMimicSequenceController() {
        return this.mimicSequenceController;
    }

    public MimicRoutine getMasterSequenceController() {
        return this.masterSequenceController;
    }

    private void updateBodyRotationFromHead() {
        float headMovementThisTick = Mth.wrapDegrees((float)(this.yHeadRot - this.previousHeadYaw));
        float absoluteHeadMovement = Math.abs(headMovementThisTick);
        if (absoluteHeadMovement > 0.01f) {
            this.latestHeadTurnSpeed = absoluteHeadMovement;
        }
        float headBodyDifference = Mth.wrapDegrees((float)(this.yHeadRot - this.yBodyRot));
        if (!this.bodyFollowingHead && Math.abs(headBodyDifference) > 50.0f) {
            this.bodyFollowingHead = true;
        }
        if (this.bodyFollowingHead) {
            headBodyDifference = Mth.wrapDegrees((float)(this.yHeadRot - this.yBodyRot));
            if (Math.abs(headBodyDifference) <= 50.0f) {
                this.bodyFollowingHead = false;
                this.latestHeadTurnSpeed = 0.0f;
            } else if (absoluteHeadMovement > 0.01f) {
                float remainingDifference;
                float bodyTargetYaw = this.yHeadRot - Math.signum(headBodyDifference) * 50.0f;
                float newBodyYaw = Mth.approachDegrees((float)this.yBodyRot, (float)bodyTargetYaw, (float)absoluteHeadMovement);
                this.yBodyRotO = this.yBodyRot;
                this.setYBodyRot(newBodyYaw);
                if (!this.level().isClientSide) {
                    this.yRotO = this.getYRot();
                    this.setYRot(newBodyYaw);
                }
                if ((remainingDifference = Math.abs(Mth.wrapDegrees((float)(this.yHeadRot - this.yBodyRot)))) <= 50.0f) {
                    this.bodyFollowingHead = false;
                    this.latestHeadTurnSpeed = 0.0f;
                }
            } else {
                this.bodyFollowingHead = false;
                this.latestHeadTurnSpeed = 0.0f;
            }
        }
        this.previousHeadYaw = this.yHeadRot;
    }

    public void setMimickedPlayerIdentity(UUID playerUuid, String playerName) {
        String uuidText = playerUuid != null ? playerUuid.toString() : "";
        String safeName = playerName != null ? playerName : "";
        this.entityData.set(MIMICKED_PLAYER_UUID, (Object)uuidText);
        this.entityData.set(MIMICKED_PLAYER_NAME, (Object)safeName);
        this.getPersistentData().putString("MimickedPlayerUUID", uuidText);
        this.getPersistentData().putString("MimickedPlayerName", safeName);
        if (!safeName.isBlank()) {
            this.setCustomName((Component)Component.literal((String)safeName));
            this.setCustomNameVisible(!MimicSetupStore.getSpawnMode().usesJimsMine());
        }
    }

    public String getMimickedPlayerUuidString() {
        return (String)this.entityData.get(MIMICKED_PLAYER_UUID);
    }

    public static String resolveVoiceClipOwnerUuid(String mimickedPlayerUuid) {
        if (mimickedPlayerUuid == null || mimickedPlayerUuid.isBlank()) {
            return "";
        }
        try {
            if (ITSJIM2_PROFILE_UUID.equals(UUID.fromString(mimickedPlayerUuid))) {
                return ITSJIM2_VOICE_UUID.toString();
            }
        }
        catch (IllegalArgumentException illegalArgumentException) {
            // empty catch block
        }
        return mimickedPlayerUuid;
    }

    public String getVoiceClipOwnerUuidString() {
        return mimicv3Entity.resolveVoiceClipOwnerUuid(this.getMimickedPlayerUuidString());
    }

    public UUID getMimickedPlayerUuid() {
        String uuidText = this.getMimickedPlayerUuidString();
        if (uuidText == null || uuidText.isBlank()) {
            return null;
        }
        try {
            return UUID.fromString(uuidText);
        }
        catch (IllegalArgumentException exception) {
            return null;
        }
    }

    public String getMimickedPlayerName() {
        return (String)this.entityData.get(MIMICKED_PLAYER_NAME);
    }

    protected BodyRotationControl createBodyControl() {
        return new BodyRotationControl((Mob)this){

            public void clientTick() {
                double movementZ;
                boolean isMoving;
                double movementX = mimicv3Entity.this.getX() - mimicv3Entity.this.xo;
                boolean bl = isMoving = movementX * movementX + (movementZ = mimicv3Entity.this.getZ() - mimicv3Entity.this.zo) * movementZ > 2.5E-6;
                if (isMoving) {
                    super.clientTick();
                }
            }
        };
    }

    private boolean playStoredVoiceClip(ServerLevel serverLevel, String mimickedUuid, String audioFile, long currentTick) {
        LOGGER.info("[Spatial Audio] Entity {} is attempting to play local audio clip '{}'", (Object)this.getUUID(), (Object)audioFile);
        if (audioFile == null || audioFile.isBlank()) {
            return false;
        }
        Path suppliedPath = Path.of(audioFile, new String[0]);
        if (suppliedPath.getFileName() == null || !suppliedPath.getFileName().toString().equals(audioFile)) {
            LOGGER.warn("Rejected unsafe local audio filename: {}", (Object)audioFile);
            return false;
        }
        String lowerAudioFile = audioFile.toLowerCase(Locale.ROOT);
        if (!lowerAudioFile.endsWith(".ogg") && !lowerAudioFile.endsWith(".wav")) {
            LOGGER.warn("Rejected unsupported local audio file: {}", (Object)audioFile);
            return false;
        }
        Path playerDirectory = FMLPaths.CONFIGDIR.get().resolve("jimsmineshaft").resolve(mimickedUuid);
        Path audioPath = playerDirectory.resolve(audioFile);
        if (!Files.isRegularFile(audioPath, new LinkOption[0])) {
            LOGGER.warn("Local audio file does not exist: {}", (Object)audioPath);
            return false;
        }
        AudioSender.sendClipToNearbyPlayers(serverLevel, this.getX(), this.getY(), this.getZ(), this.getId(), mimickedUuid, audioFile, audioPath);
        ServerAudioLibrary.markPlayed(mimickedUuid, audioFile, currentTick);
        LOGGER.info("Played local mimic audio clip: {}", (Object)audioFile);
        this.resetMimicAudioCooldown();
        return true;
    }

    private void resetMimicAudioCooldown() {
        this.mimicAudioCooldownTicks = MimicSetupStore.getSpawnMode().usesJimsMine() ? 340 + this.getRandom().nextInt(201) : 400 + this.getRandom().nextInt(301);
    }

    private void tickPeriodicRandomSpeech() {
        Level level = this.level();
        if (!(level instanceof ServerLevel)) {
            return;
        }
        ServerLevel serverLevel = (ServerLevel)level;
        String mimickedUuid = this.getVoiceClipOwnerUuidString();
        if (mimickedUuid == null || mimickedUuid.isBlank()) {
            this.resetMimicAudioCooldown();
            return;
        }
        if (this.mimicAudioCooldownTicks > 0) {
            --this.mimicAudioCooldownTicks;
            return;
        }
        String selected = ServerAudioLibrary.pickRandomClipForUuid(mimickedUuid, serverLevel.getGameTime());
        if (selected == null || selected.isBlank()) {
            this.resetMimicAudioCooldown();
            return;
        }
        this.playStoredVoiceClip(serverLevel, mimickedUuid, selected, serverLevel.getGameTime());
    }

    public void onAddedToLevel() {
        super.onAddedToLevel();
        this.previousHeadYaw = this.yHeadRot;
        this.latestHeadTurnSpeed = 0.0f;
        this.bodyFollowingHead = false;
        if (!this.level().isClientSide && this.mimicAudioCooldownTicks <= 0) {
            this.resetMimicAudioCooldown();
        }
    }

    public void tick() {
        if (this.isPassenger()) {
            this.stopRiding();
        }
        super.tick();
        if (this.level().isClientSide) {
            this.applySyncedWalkingGaze();
        }
        if (!this.level().isClientSide) {
            boolean recoveringFromEnclosure;
            if (MimicSetupStore.getSpawnMode().usesJimsMine() && this.isCustomNameVisible()) {
                this.setCustomNameVisible(false);
            }
            if (this.masterSequenceController.tickJimsMineEncounter()) {
                this.updateBodyRotationFromHead();
                return;
            }
            this.updatePathSearchRange();
            if (this.movementClipPlaybackController.tick()) {
                this.updateBodyRotationFromHead();
                return;
            }
            this.tickPeriodicRandomSpeech();
            this.pickUpNearbyItems();
            this.updateWaterPathPreference();
            this.openDoorAlongCurrentPath();
            if (this.mimicPathController.consumeAvoidanceSprintRequest()) {
                this.startEscapeRun((ServerLevel)this.level());
            }
            if (this.mimicPathController.consumeCatchupFailureRequest()) {
                this.fallBackFromAvoidance();
            }
            boolean catchingUpAfterAvoidanceLoop = this.keepEscapeRunGoing((ServerLevel)this.level());
            boolean fallbackActive = this.runAvoidanceFallback();
            boolean avoidingHazard = !catchingUpAfterAvoidanceLoop && this.tickJimsMineHazardAvoidance();
            boolean defendingAgainstMonster = !avoidingHazard && this.handleMonsterFight();
            boolean exitingWater = !catchingUpAfterAvoidanceLoop && !fallbackActive && !avoidingHazard && !defendingAgainstMonster && this.handleWaterExit();
            this.mimicPathController.tick();
            this.perception.tick();
            if (!(avoidingHazard || defendingAgainstMonster || exitingWater)) {
                this.mimicLookController.tick();
            }
            if (!(catchingUpAfterAvoidanceLoop || avoidingHazard || defendingAgainstMonster || exitingWater || (recoveringFromEnclosure = this.masterSequenceController.tickEnclosureRecovery()))) {
                this.mimicSequenceController.tick();
                if (!fallbackActive) {
                    this.masterSequenceController.tick();
                }
            }
            this.tickHeldItemCycling();
            this.mimicPathController.applyForcedPillarLook();
            this.tickSurfaceSwimming();
            this.mimicLookController.tickWalkingLook();
        }
        this.updateBodyRotationFromHead();
    }

    public boolean startRiding(Entity vehicle, boolean force) {
        return false;
    }

    private void startEscapeRun(ServerLevel serverLevel) {
        if (this.avoidanceFallbackTicks > 0 || this.avoidanceCatchupTicks > 0) {
            return;
        }
        ServerPlayer target = this.pickEscapeTarget(serverLevel);
        if (target == null) {
            this.fallBackFromAvoidance();
            return;
        }
        this.avoidanceCatchupTicks = 200;
        this.avoidanceCatchupNoProgressTicks = 0;
        this.avoidanceCatchupProgressPosition = this.position();
        this.mimicSequenceController.stopCurrentSequence();
        this.mimicLookController.stopLooking();
        this.mimicPathController.beginCatchupRecoveryMonitoring();
        this.setSprinting(true);
        this.mimicPathController.setCommand(MimicPathCommand.followBreaking((Entity)target, 4, 1.15));
        LOGGER.warn("[Spatial Audio Path Debug] Entity {} detected five avoidance swaps; sprinting toward target {}", (Object)this.getUUID(), (Object)target.getGameProfile().getName());
    }

    private boolean keepEscapeRunGoing(ServerLevel serverLevel) {
        if (this.avoidanceCatchupTicks <= 0) {
            return false;
        }
        ServerPlayer target = this.pickEscapeTarget(serverLevel);
        if (target == null) {
            this.fallBackFromAvoidance();
            return false;
        }
        if ((double)this.distanceTo((Entity)target) <= 9.0 && this.hasLineOfSight((Entity)target)) {
            LOGGER.info("[Spatial Audio Path Debug] Entity {} completed avoidance-loop sprint recovery", (Object)this.getUUID());
            this.stopEscapeRun(true);
            return false;
        }
        --this.avoidanceCatchupTicks;
        if (this.avoidanceCatchupProgressPosition == null || this.position().distanceToSqr(this.avoidanceCatchupProgressPosition) >= 0.25) {
            this.avoidanceCatchupNoProgressTicks = 0;
            this.avoidanceCatchupProgressPosition = this.position();
        } else {
            ++this.avoidanceCatchupNoProgressTicks;
        }
        if (this.avoidanceCatchupTicks <= 0 || this.avoidanceCatchupNoProgressTicks >= 60) {
            this.fallBackFromAvoidance();
            return false;
        }
        this.setSprinting(true);
        this.mimicPathController.setCommand(MimicPathCommand.followBreaking((Entity)target, 4, 1.15));
        return true;
    }

    private void fallBackFromAvoidance() {
        this.stopEscapeRun(true);
        this.avoidanceFallbackTicks = 600;
        this.stopMonsterFight();
        this.avoidingJimsMineHazard = false;
        this.activeJimsMineHazardKey = null;
        if (MimicSetupStore.getSpawnMode().usesJimsMine()) {
            this.mimicSequenceController.start(SequenceRequest.focused(MimicSequence.SCHIZO_LOOK, 0));
        } else {
            this.mimicSequenceController.start(SequenceRequest.focused(MimicSequence.LOITER1, 0));
        }
        LOGGER.warn("[Spatial Audio Path Debug] Entity {} abandoned looping avoidance for 30 seconds; only hostiles within 3 blocks can interrupt", (Object)this.getUUID());
    }

    private boolean runAvoidanceFallback() {
        if (this.avoidanceFallbackTicks <= 0) {
            return false;
        }
        --this.avoidanceFallbackTicks;
        if (this.avoidanceFallbackTicks == 0) {
            LOGGER.info("[Spatial Audio Path Debug] Entity {} finished avoidance-loop fallback", (Object)this.getUUID());
            return false;
        }
        if (!this.mimicSequenceController.isRunning()) {
            if (MimicSetupStore.getSpawnMode().usesJimsMine()) {
                this.mimicSequenceController.start(SequenceRequest.focused(MimicSequence.SCHIZO_LOOK, 0));
            } else {
                this.mimicSequenceController.start(SequenceRequest.focused(MimicSequence.LOITER1, 0));
            }
        }
        return true;
    }

    private ServerPlayer pickEscapeTarget(ServerLevel serverLevel) {
        UUID targetUuid = this.getTargetPlayerUuid();
        if (targetUuid == null) {
            return null;
        }
        ServerPlayer target = serverLevel.getServer().getPlayerList().getPlayer(targetUuid);
        return target != null && target.isAlive() && !target.isSpectator() && target.level() == this.level() ? target : null;
    }

    private void stopEscapeRun(boolean stopPath) {
        this.avoidanceCatchupTicks = 0;
        this.avoidanceCatchupNoProgressTicks = 0;
        this.avoidanceCatchupProgressPosition = null;
        this.mimicPathController.endCatchupRecoveryMonitoring();
        if (stopPath) {
            this.mimicPathController.stop();
        }
        this.setSprinting(false);
    }

    private void updatePathSearchRange() {
        boolean jimsMineMode = MimicSetupStore.getSpawnMode().usesJimsMine();
        if (this.usingJimsMinePathSearch != null && this.usingJimsMinePathSearch == jimsMineMode) {
            return;
        }
        this.usingJimsMinePathSearch = jimsMineMode;
        AttributeInstance followRange = this.getAttribute(Attributes.FOLLOW_RANGE);
        if (followRange != null) {
            followRange.setBaseValue(jimsMineMode ? 512.0 : 50.0);
        }
        if (jimsMineMode) {
            this.getNavigation().setMaxVisitedNodesMultiplier(16.0f);
        } else {
            this.getNavigation().resetMaxVisitedNodesMultiplier();
        }
    }

    private void openDoorAlongCurrentPath() {
        if (this.mimicPathController.getCurrentCommand() == null || this.getNavigation().isDone() && !this.horizontalCollision) {
            return;
        }
        BlockPos minimum = BlockPos.containing((double)(this.getBoundingBox().minX - 0.6), (double)this.getBoundingBox().minY, (double)(this.getBoundingBox().minZ - 0.6));
        BlockPos maximum = BlockPos.containing((double)(this.getBoundingBox().maxX + 0.6), (double)(this.getBoundingBox().maxY + 0.25), (double)(this.getBoundingBox().maxZ + 0.6));
        for (BlockPos candidate : BlockPos.betweenClosed((BlockPos)minimum, (BlockPos)maximum)) {
            BlockState state = this.level().getBlockState(candidate);
            if (!DoorBlock.isWoodenDoor((Level)this.level(), (BlockPos)candidate) || ((Boolean)state.getValue((Property)DoorBlock.OPEN)).booleanValue()) continue;
            ((DoorBlock)state.getBlock()).setOpen((Entity)this, this.level(), state, candidate, true);
            this.getNavigation().recomputePath();
            return;
        }
    }

    private boolean handleWaterExit() {
        if (this.mimicPathController.isFollowingEntity()) {
            this.resetWaterExit(false);
            return false;
        }
        if (!this.isInWater()) {
            this.resetWaterExit(this.waterExitTarget != null);
            return false;
        }
        if (this.waterExitTarget == null) {
            if (this.waterExitSearchCooldown-- > 0) {
                return true;
            }
            this.waterExitTarget = this.lookForWaterExit();
            this.waterExitSearchCooldown = 20;
            if (this.waterExitTarget == null) {
                return true;
            }
            this.mimicSequenceController.stopCurrentSequence();
            this.mimicLookController.stopLooking();
            this.waterExitRepathTicks = 0;
        }
        if (!this.canStandDry(this.waterExitTarget)) {
            this.waterExitTarget = null;
            this.waterExitSearchCooldown = 0;
            return true;
        }
        if (this.waterExitRepathTicks-- <= 0) {
            this.mimicPathController.setCommand(MimicPathCommand.goNear(this.waterExitTarget, 0, 1.0));
            this.waterExitRepathTicks = 20;
        }
        return true;
    }

    private BlockPos lookForWaterExit() {
        BlockPos origin = this.blockPosition();
        BlockPos best = null;
        double bestDistance = Double.MAX_VALUE;
        for (int radius = 1; radius <= 24; ++radius) {
            for (int offsetX = -radius; offsetX <= radius; ++offsetX) {
                for (int offsetZ = -radius; offsetZ <= radius; ++offsetZ) {
                    if (Math.max(Math.abs(offsetX), Math.abs(offsetZ)) != radius) continue;
                    for (int offsetY = -3; offsetY <= 3; ++offsetY) {
                        double distance;
                        net.minecraft.world.level.pathfinder.Path path;
                        BlockPos candidate = origin.offset(offsetX, offsetY, offsetZ);
                        if (!this.canStandDry(candidate) || (path = this.getNavigation().createPath(candidate, 0)) == null || !path.canReach() || !((distance = candidate.distSqr((Vec3i)origin)) < bestDistance)) continue;
                        bestDistance = distance;
                        best = candidate.immutable();
                    }
                }
            }
            if (best == null) continue;
            return best;
        }
        return null;
    }

    private boolean canStandDry(BlockPos feet) {
        return this.level().getFluidState(feet).isEmpty() && this.level().getFluidState(feet.above()).isEmpty() && this.level().getBlockState(feet).getCollisionShape((BlockGetter)this.level(), feet).isEmpty() && this.level().getBlockState(feet.above()).getCollisionShape((BlockGetter)this.level(), feet.above()).isEmpty() && !this.level().getBlockState(feet.below()).getCollisionShape((BlockGetter)this.level(), feet.below()).isEmpty();
    }

    private void resetWaterExit(boolean stopMovement) {
        if (stopMovement) {
            this.mimicPathController.stop();
            this.getNavigation().stop();
        }
        this.waterExitTarget = null;
        this.waterExitRepathTicks = 0;
        this.waterExitSearchCooldown = 0;
    }

    private void updateWaterPathPreference() {
        boolean shouldAllowWater;
        boolean bl = shouldAllowWater = this.isInWater() || this.mimicPathController.isFollowingEntity();
        if (shouldAllowWater == this.waterTraversalAllowed) {
            return;
        }
        this.waterTraversalAllowed = shouldAllowWater;
        this.setPathfindingMalus(PathType.WATER, shouldAllowWater ? 32.0f : -1.0f);
        this.getNavigation().recomputePath();
    }

    private void tickSurfaceSwimming() {
        Level level;
        double surfaceY = this.findDeepWaterSurfaceY();
        if (Double.isNaN(surfaceY)) {
            if (this.surfaceSwimmingActive) {
                this.surfaceSwimmingActive = false;
                this.surfaceBobCycle = -1;
                this.setSwimming(false);
                this.refreshDimensions();
            }
            return;
        }
        if (!this.surfaceSwimmingActive) {
            this.surfaceSwimmingActive = true;
            this.setSwimming(true);
            this.refreshDimensions();
        }
        this.setSprinting(true);
        this.setSwimming(true);
        Vec3 movement = this.getDeltaMovement();
        int cycle = this.tickCount / 24;
        int cycleTick = this.tickCount % 24;
        if (cycle != this.surfaceBobCycle) {
            this.surfaceBobCycle = cycle;
            this.surfaceBobMaximumDepth = 0.3 + this.random.nextDouble() * 0.5;
        }
        double bobPhase = (double)cycleTick * 0.2617993877991494;
        double strokeProgress = 0.5 - 0.5 * Math.cos(bobPhase);
        double desiredDepth = 0.3 + (this.surfaceBobMaximumDepth - 0.3) * strokeProgress;
        double desiredFeetY = surfaceY - desiredDepth;
        double verticalError = desiredFeetY - this.getY();
        double verticalVelocity = Mth.clamp((double)(verticalError * 0.22), (double)-0.09, (double)0.14);
        if (cycleTick > 0 && cycleTick <= 12 && cycleTick % 3 == 0 && (level = this.level()) instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel)level;
            serverLevel.sendParticles((ParticleOptions)ParticleTypes.BUBBLE, this.getX(), this.getY() + 0.05, this.getZ(), 2, 0.18, 0.04, 0.18, 0.015);
        }
        if (this.horizontalCollision) {
            verticalVelocity = Math.max(verticalVelocity, 0.22);
        }
        this.setDeltaMovement(movement.x, verticalVelocity, movement.z);
        this.hasImpulse = true;
    }

    private double findDeepWaterSurfaceY() {
        if (!this.isInWater()) {
            return Double.NaN;
        }
        BlockPos columnPos = BlockPos.containing((double)this.getX(), (double)this.getY(), (double)this.getZ());
        if (!this.level().getFluidState(columnPos).is(FluidTags.WATER)) {
            columnPos = BlockPos.containing((double)this.getX(), (double)this.getEyeY(), (double)this.getZ());
        }
        if (!this.level().getFluidState(columnPos).is(FluidTags.WATER)) {
            return Double.NaN;
        }
        BlockPos topWater = columnPos;
        for (int offset = 0; offset < 32; ++offset) {
            BlockPos above = topWater.above();
            if (!this.level().getFluidState(above).is(FluidTags.WATER)) break;
            topWater = above;
        }
        int waterDepth = 1;
        BlockPos depthCursor = topWater;
        while (waterDepth < 32 && this.level().getFluidState(depthCursor.below()).is(FluidTags.WATER)) {
            ++waterDepth;
            depthCursor = depthCursor.below();
        }
        if (waterDepth <= 1 && !this.surfaceSwimmingActive && this.waterExitTarget == null) {
            return Double.NaN;
        }
        return (float)topWater.getY() + this.level().getFluidState(topWater).getHeight((BlockGetter)this.level(), topWater);
    }

    private boolean handleMonsterFight() {
        Level level = this.level();
        if (!(level instanceof ServerLevel)) {
            return false;
        }
        ServerLevel serverLevel = (ServerLevel)level;
        if (this.defensiveAttackCooldown > 0) {
            --this.defensiveAttackCooldown;
        }
        if (!this.canFightThreat(this.defensiveThreat)) {
            this.defensiveThreat = this.nearestThreat(serverLevel);
            if (this.defensiveThreat == null) {
                this.stopMonsterFight();
                return false;
            }
            LOGGER.info("[Spatial Audio Path Debug] Entity {} began monster defense against {} ({}) at {} blocks; target={}", (Object)this.getUUID(), (Object)this.defensiveThreat.getName().getString(), (Object)BuiltInRegistries.ENTITY_TYPE.getKey((Object)this.defensiveThreat.getType()), (Object)String.format("%.2f", Float.valueOf(this.distanceTo((Entity)this.defensiveThreat))), this.defensiveThreat.getTarget() == null ? "none" : this.defensiveThreat.getTarget().getUUID());
            this.defensiveFightMode = this.defensiveFightBecauseSingleMonster = this.shouldFightSingleOrdinaryMonster(serverLevel, this.defensiveThreat);
            this.defensiveNoProgressTicks = 0;
            this.defensiveProgressCheckTicks = 20;
            this.defensiveProgressPosition = this.position();
            this.mimicSequenceController.stopCurrentSequence();
            this.mimicLookController.stopLooking();
        }
        if (this.defensiveFightBecauseSingleMonster && !this.shouldFightSingleOrdinaryMonster(serverLevel, this.defensiveThreat)) {
            this.defensiveFightBecauseSingleMonster = false;
            this.defensiveFightMode = false;
            this.defensiveNoProgressTicks = 0;
            this.defensiveProgressCheckTicks = 20;
            this.defensiveProgressPosition = this.position();
        }
        if (!this.defensiveFightMode) {
            this.tickEscapeProgress();
            if (this.defensiveNoProgressTicks >= 40 || this.horizontalCollision && this.defensiveNoProgressTicks >= 20) {
                this.defensiveFightMode = true;
            }
        }
        if (this.defensiveFightMode) {
            this.mimicPathController.setCommand(MimicPathCommand.follow((Entity)this.defensiveThreat, 2, 1.1));
            this.getLookControl().setLookAt((Entity)this.defensiveThreat, 30.0f, 30.0f);
            double meleeReach = (double)this.getBbWidth() * 2.0 + (double)this.defensiveThreat.getBbWidth();
            if (this.distanceToSqr((Entity)this.defensiveThreat) <= meleeReach * meleeReach && this.hasLineOfSight((Entity)this.defensiveThreat) && this.defensiveAttackCooldown <= 0) {
                this.swing(InteractionHand.MAIN_HAND);
                this.doHurtTarget((Entity)this.defensiveThreat);
                this.defensiveAttackCooldown = 12;
            }
        } else {
            double escapeDistance = this.getMonsterEscapeDistance(this.defensiveThreat);
            this.mimicPathController.setCommand(MimicPathCommand.avoid((Entity)this.defensiveThreat, (int)Math.ceil(escapeDistance), 1.15));
        }
        return true;
    }

    private boolean tickJimsMineHazardAvoidance() {
        Level level = this.level();
        if (!(level instanceof ServerLevel)) {
            return false;
        }
        ServerLevel serverLevel = (ServerLevel)level;
        Optional<MineHazards.Hazard> hazard = this.jimsMineHazardScanner.nearestActiveHazard(serverLevel);
        if (hazard.isEmpty()) {
            if (this.avoidingJimsMineHazard) {
                LOGGER.info("[Spatial Audio Path Debug] Entity {} cleared Jims Mine hazard avoidance for {} at {}", (Object)this.getUUID(), (Object)this.activeJimsMineHazardKey, (Object)this.blockPosition());
            }
            if (this.avoidingJimsMineHazard && this.mimicPathController.getCurrentCommand() != null && this.mimicPathController.getCurrentCommand().type == MimicPathCommandType.AVOID_POSITION) {
                this.mimicPathController.stop();
            }
            this.avoidingJimsMineHazard = false;
            this.activeJimsMineHazardKey = null;
            return false;
        }
        MineHazards.Hazard danger = hazard.get();
        if (this.avoidanceFallbackTicks > 0 && this.isJimsMineMonsterHazard(danger) && this.position().distanceTo(danger.position()) > 3.0) {
            if (this.avoidingJimsMineHazard) {
                this.mimicPathController.stop();
            }
            this.avoidingJimsMineHazard = false;
            this.activeJimsMineHazardKey = null;
            return false;
        }
        String hazardKey = String.valueOf(danger.registryId()) + ":" + String.valueOf(danger.movingEntity() == null ? BlockPos.containing((Position)danger.position()).toShortString() : danger.movingEntity().getUUID());
        if (!hazardKey.equals(this.activeJimsMineHazardKey)) {
            LOGGER.info("[Spatial Audio Path Debug] Entity {} began/switched Jims Mine avoidance to {} at {} (distance={}, detectionRange={}, escapeStep={})", (Object)this.getUUID(), (Object)danger.registryId(), (Object)danger.position(), (Object)String.format("%.2f", this.position().distanceTo(danger.position())), (Object)danger.detectionDistance(), (Object)danger.avoidanceStep());
            this.activeJimsMineHazardKey = hazardKey;
        }
        if (!this.avoidingJimsMineHazard) {
            this.mimicSequenceController.stopCurrentSequence();
            this.mimicLookController.stopLooking();
        }
        this.avoidingJimsMineHazard = true;
        this.mimicPathController.setCommand(MimicPathCommand.avoid(BlockPos.containing((Position)danger.position()), (int)Math.ceil(danger.avoidanceStep() + 2.0), 1.15));
        return true;
    }

    private boolean isJimsMineMonsterHazard(MineHazards.Hazard danger) {
        String path = danger.registryId().getPath();
        return path.equals("stalker") || path.equals("amalgamation") || path.equals("leech") || path.equals("vision");
    }

    private double getMonsterEscapeDistance(Mob threat) {
        return Math.max(24.0, threat.getAttributeValue(Attributes.FOLLOW_RANGE) + 10.0);
    }

    private boolean shouldFightSingleOrdinaryMonster(ServerLevel serverLevel, Mob threat) {
        if (threat == null || (double)threat.getMaxHealth() > 40.0) {
            return false;
        }
        long nearbyHostiles = serverLevel.getEntitiesOfClass(Mob.class, this.getBoundingBox().inflate(20.0), mob -> mob.isAlive() && !mob.isRemoved() && mob instanceof Enemy && !(mob instanceof NeutralMob) && !(mob instanceof mimicv3Entity) && !(mob instanceof PaulasaurusEntity)).stream().limit(2L).count();
        return nearbyHostiles == 1L;
    }

    private void tickEscapeProgress() {
        if (--this.defensiveProgressCheckTicks > 0) {
            return;
        }
        this.defensiveNoProgressTicks = this.defensiveProgressPosition == null || this.position().distanceToSqr(this.defensiveProgressPosition) >= 0.25 ? 0 : (this.defensiveNoProgressTicks += 20);
        this.defensiveProgressPosition = this.position();
        this.defensiveProgressCheckTicks = 20;
    }

    private Mob nearestThreat(ServerLevel serverLevel) {
        return serverLevel.getEntitiesOfClass(Mob.class, this.getBoundingBox().inflate(64.0), this::canFightThreat).stream().min(Comparator.comparingDouble(arg_0 -> ((mimicv3Entity)this).distanceToSqr(arg_0))).orElse(null);
    }

    private boolean canFightThreat(Mob mob) {
        double retentionRange = this.avoidanceFallbackTicks > 0 ? 3.0 : (mob == null ? 64.0 : Math.max(64.0, this.getMonsterEscapeDistance(mob)));
        return mob != null && mob.isAlive() && !mob.isRemoved() && mob instanceof Enemy && !(mob instanceof NeutralMob) && !(mob instanceof mimicv3Entity) && !(mob instanceof PaulasaurusEntity) && mob.getTarget() == this && this.distanceToSqr((Entity)mob) <= retentionRange * retentionRange;
    }

    private void stopMonsterFight() {
        if (this.defensiveThreat != null) {
            this.mimicPathController.stop();
            this.getNavigation().stop();
        }
        this.defensiveThreat = null;
        this.defensiveFightMode = false;
        this.defensiveFightBecauseSingleMonster = false;
        this.defensiveNoProgressTicks = 0;
        this.defensiveProgressCheckTicks = 0;
        this.defensiveProgressPosition = null;
    }

    private void tickHeldItemCycling() {
        MimicSequence sequence = this.mimicSequenceController.getCurrentSequence();
        if (sequence == MimicSequence.MINE_TREE || sequence == MimicSequence.CRAFTING_TABLE || sequence == MimicSequence.SEARCH_CHESTS) {
            return;
        }
        if (this.handCycleTicksRemaining < 0) {
            this.handCycleTicksRemaining = this.randomHandCycleDelay();
            return;
        }
        if (this.handCycleTicksRemaining-- > 0) {
            return;
        }
        this.cycleHeldItem();
        this.handCycleTicksRemaining = this.randomHandCycleDelay();
    }

    private int randomHandCycleDelay() {
        return 40 + this.getRandom().nextInt(1761);
    }

    private void cycleHeldItem() {
        Integer toolSlot;
        double choice = this.getRandom().nextDouble();
        if (choice < 0.4) {
            this.tryPutHeldItemAway();
            return;
        }
        if (choice < 0.8 && (toolSlot = this.chooseToolSlot()) != null) {
            this.swapMainHandWithInventorySlot(toolSlot);
            return;
        }
        Integer anySlot = this.chooseAnyItemSlot();
        if (anySlot == null) {
            this.tryPutHeldItemAway();
        } else {
            this.swapMainHandWithInventorySlot(anySlot);
        }
    }

    private Integer chooseToolSlot() {
        ArrayList<Integer> swords = new ArrayList<Integer>();
        ArrayList<Integer> otherTools = new ArrayList<Integer>();
        this.addToolCandidate(-1, this.getMainHandItem(), swords, otherTools);
        for (int slot = 0; slot < this.sequenceInventory.getContainerSize(); ++slot) {
            this.addToolCandidate(slot, this.sequenceInventory.getItem(slot), swords, otherTools);
        }
        if (!swords.isEmpty() && (otherTools.isEmpty() || this.getRandom().nextBoolean())) {
            return (Integer)swords.get(this.getRandom().nextInt(swords.size()));
        }
        if (!otherTools.isEmpty()) {
            return (Integer)otherTools.get(this.getRandom().nextInt(otherTools.size()));
        }
        return swords.isEmpty() ? null : (Integer)swords.get(this.getRandom().nextInt(swords.size()));
    }

    private void addToolCandidate(int slot, ItemStack stack, List<Integer> swords, List<Integer> otherTools) {
        if (stack.isEmpty()) {
            return;
        }
        if (stack.is(ItemTags.SWORDS)) {
            swords.add(slot);
        } else if (stack.is(ItemTags.PICKAXES) || stack.is(ItemTags.AXES) || stack.is(ItemTags.SHOVELS)) {
            otherTools.add(slot);
        }
    }

    private Integer chooseAnyItemSlot() {
        ArrayList<Integer> candidates = new ArrayList<Integer>();
        if (!this.getMainHandItem().isEmpty()) {
            candidates.add(-1);
        }
        for (int slot = 0; slot < this.sequenceInventory.getContainerSize(); ++slot) {
            if (this.sequenceInventory.getItem(slot).isEmpty()) continue;
            candidates.add(slot);
        }
        return candidates.isEmpty() ? null : (Integer)candidates.get(this.getRandom().nextInt(candidates.size()));
    }

    private void swapMainHandWithInventorySlot(int slot) {
        if (slot < 0) {
            return;
        }
        ItemStack selected = this.sequenceInventory.getItem(slot).copy();
        if (selected.isEmpty()) {
            return;
        }
        ItemStack previouslyHeld = this.getMainHandItem().copy();
        this.sequenceInventory.setItem(slot, previouslyHeld);
        this.setItemSlot(EquipmentSlot.MAINHAND, selected);
    }

    public boolean debugHoldRandomInventoryItem() {
        ArrayList<Integer> occupiedSlots = new ArrayList<Integer>();
        for (int slot = 0; slot < this.sequenceInventory.getContainerSize(); ++slot) {
            if (this.sequenceInventory.getItem(slot).isEmpty()) continue;
            occupiedSlots.add(slot);
        }
        if (occupiedSlots.isEmpty()) {
            return false;
        }
        int selectedSlot = (Integer)occupiedSlots.get(this.getRandom().nextInt(occupiedSlots.size()));
        this.swapMainHandWithInventorySlot(selectedSlot);
        return true;
    }

    private void tryPutHeldItemAway() {
        ItemStack held = this.getMainHandItem();
        if (held.isEmpty()) {
            return;
        }
        ItemStack remaining = this.sequenceInventory.addItem(held.copy());
        if (remaining.isEmpty()) {
            this.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
        } else {
            this.setItemSlot(EquipmentSlot.MAINHAND, remaining);
        }
    }

    private void pickUpNearbyItems() {
        MimicSequence sequence = this.mimicSequenceController.getCurrentSequence();
        if (sequence == MimicSequence.MINE_TREE || sequence == MimicSequence.CRAFT_WOODEN_TOOL) {
            return;
        }
        for (ItemEntity itemEntity : this.level().getEntitiesOfClass(ItemEntity.class, this.getBoundingBox().inflate(0.75, 0.5, 0.75), item -> item.isAlive() && !item.getItem().isEmpty() && !item.hasPickUpDelay())) {
            ItemStack remaining;
            ItemStack original = itemEntity.getItem();
            int originalCount = original.getCount();
            int pickedUpCount = originalCount - (remaining = this.sequenceInventory.addItem(original.copy())).getCount();
            if (pickedUpCount <= 0) continue;
            this.take((Entity)itemEntity, pickedUpCount);
            if (remaining.isEmpty()) {
                itemEntity.discard();
                continue;
            }
            itemEntity.setItem(remaining);
        }
    }

    public void setMimickedPlayerTexture(String textureValue, String textureSignature) {
        String safeValue = textureValue != null ? textureValue : "";
        String safeSignature = textureSignature != null ? textureSignature : "";
        this.entityData.set(MIMICKED_TEXTURE_VALUE, (Object)safeValue);
        this.entityData.set(MIMICKED_TEXTURE_SIGNATURE, (Object)safeSignature);
        this.getPersistentData().putString("MimickedTextureValue", safeValue);
        this.getPersistentData().putString("MimickedTextureSignature", safeSignature);
    }

    public String getMimickedTextureValue() {
        return (String)this.entityData.get(MIMICKED_TEXTURE_VALUE);
    }

    public String getMimickedTextureSignature() {
        return (String)this.entityData.get(MIMICKED_TEXTURE_SIGNATURE);
    }
}
