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
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.EntityType
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.entity.Mob
 *  net.minecraft.world.entity.PathfinderMob
 *  net.minecraft.world.entity.ai.attributes.AttributeSupplier$Builder
 *  net.minecraft.world.entity.ai.attributes.Attributes
 *  net.minecraft.world.entity.ai.goal.FloatGoal
 *  net.minecraft.world.entity.ai.goal.Goal
 *  net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal
 *  net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal
 *  net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal
 *  net.minecraft.world.entity.monster.Monster
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.phys.Vec3
 */
package com.jim.mimic.entity;

import java.util.Comparator;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class MrBugEntity
extends Monster {
    public static final int PHASE_SPAWN = 0;
    public static final int PHASE_CHASE = 1;
    private static final int SPAWN_TICKS = 80;
    private static final int ATTACK_TICKS = 10;
    private static final int ATTACK_HIT_TICK = 5;
    private static final int ATTACK_COOLDOWN_TICKS = 20;
    private static final double MELEE_DAMAGE = 12.0;
    private static final double PLAYER_RUN_SPEED = 0.41;
    private static final double TRACKING_DISTANCE = 192.0;
    private static final EntityDataAccessor<Integer> PHASE = SynchedEntityData.defineId(MrBugEntity.class, (EntityDataSerializer)EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> ATTACK_SERIAL = SynchedEntityData.defineId(MrBugEntity.class, (EntityDataSerializer)EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> ATTACK_VARIANT = SynchedEntityData.defineId(MrBugEntity.class, (EntityDataSerializer)EntityDataSerializers.INT);
    public final AnimationState spawnAnimationState = new AnimationState();
    public final AnimationState attackAnimationState = new AnimationState();
    public final AnimationState attack2AnimationState = new AnimationState();
    private int phaseTicks;
    private int attackTicks;
    private int attackCooldown;
    private boolean attackHit;
    private Player attackingPlayer;
    private int clientPhase = -1;
    private int clientAttackSerial;
    private int clientAttackEndTick = -1;
    private double spawnX;
    private double spawnY;
    private double spawnZ;
    private float spawnYaw;
    private float spawnPitch;
    private boolean spawnAnchorSet;

    public MrBugEntity(EntityType<? extends MrBugEntity> type, Level level) {
        super(type, level);
        this.xpReward = 12;
        this.setInvulnerable(true);
        this.setNoGravity(true);
        if (level.isClientSide) {
            this.spawnAnimationState.start(0);
            this.clientPhase = 0;
        }
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 70.0).add(Attributes.ATTACK_DAMAGE, 12.0).add(Attributes.FOLLOW_RANGE, 192.0).add(Attributes.MOVEMENT_SPEED, 0.41);
    }

    protected void registerGoals() {
        this.goalSelector.addGoal(0, (Goal)new FloatGoal((Mob)this));
        this.goalSelector.addGoal(7, (Goal)new WaterAvoidingRandomStrollGoal((PathfinderMob)this, 0.75));
        this.targetSelector.addGoal(1, (Goal)new HurtByTargetGoal((PathfinderMob)this, new Class[0]));
        this.targetSelector.addGoal(2, (Goal)new NearestAttackableTargetGoal((Mob)this, Player.class, true));
    }

    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(PHASE, (Object)0);
        builder.define(ATTACK_SERIAL, (Object)0);
        builder.define(ATTACK_VARIANT, (Object)1);
    }

    public void tick() {
        if (this.isPassenger()) {
            this.stopRiding();
        }
        super.tick();
        if (this.level().isClientSide) {
            this.updateClientAnimations();
        } else {
            this.serverTick();
        }
    }

    public boolean startRiding(Entity vehicle, boolean force) {
        return false;
    }

    private void serverTick() {
        Player player;
        Player target;
        this.setSprinting(false);
        if (this.getPhase() == 0) {
            if (!this.spawnAnchorSet) {
                this.rememberSpawnPosition();
            }
            this.lockToSpawnPosition();
            if (++this.phaseTicks >= 80) {
                this.entityData.set(PHASE, (Object)1);
                this.phaseTicks = 0;
                this.setInvulnerable(false);
                this.setNoGravity(false);
            }
            return;
        }
        if (this.attackCooldown > 0) {
            --this.attackCooldown;
        }
        if (this.attackTicks > 0) {
            this.tickAttack();
            return;
        }
        LivingEntity livingEntity = this.getTarget();
        Player player2 = target = livingEntity instanceof Player && this.validTarget(player = (Player)livingEntity) ? player : (Player)this.level().getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(192.0), this::validTarget).stream().min(Comparator.comparingDouble(arg_0 -> ((MrBugEntity)this).distanceToSqr(arg_0))).orElse(null);
        if (!this.validTarget(target)) {
            this.setTarget(null);
            return;
        }
        this.setTarget((LivingEntity)target);
        this.getNavigation().moveTo((Entity)target, 1.0);
        this.getLookControl().setLookAt((Entity)target, 45.0f, 45.0f);
        double reach = (double)this.getBbWidth() * 2.0 + (double)target.getBbWidth();
        if (this.attackCooldown <= 0 && this.distanceToSqr((Entity)target) <= reach * reach && this.hasLineOfSight((Entity)target)) {
            this.startAttack(target);
        }
    }

    private void startAttack(Player target) {
        this.attackingPlayer = target;
        this.attackTicks = 10;
        this.attackCooldown = 20;
        this.attackHit = false;
        this.entityData.set(ATTACK_VARIANT, (Object)(this.random.nextBoolean() ? 1 : 2));
        this.entityData.set(ATTACK_SERIAL, (Object)((Integer)this.entityData.get(ATTACK_SERIAL) + 1));
        this.getNavigation().stop();
    }

    private void tickAttack() {
        this.getNavigation().stop();
        Vec3 motion = this.getDeltaMovement();
        this.setDeltaMovement(0.0, motion.y, 0.0);
        if (this.validTarget(this.attackingPlayer)) {
            this.getLookControl().setLookAt((Entity)this.attackingPlayer, 90.0f, 90.0f);
            double reach = (double)this.getBbWidth() * 2.0 + (double)this.attackingPlayer.getBbWidth();
            if (!this.attackHit && this.attackTicks <= 5 && this.distanceToSqr((Entity)this.attackingPlayer) <= reach * reach && this.hasLineOfSight((Entity)this.attackingPlayer)) {
                this.doHurtTarget((Entity)this.attackingPlayer);
                this.attackHit = true;
            }
        }
        if (--this.attackTicks <= 0) {
            this.attackingPlayer = null;
        }
    }

    private boolean validTarget(Player player) {
        return player != null && player.isAlive() && !player.isSpectator() && !player.isCreative();
    }

    private void rememberSpawnPosition() {
        this.spawnX = this.getX();
        this.spawnY = this.getY();
        this.spawnZ = this.getZ();
        this.spawnYaw = this.getYRot();
        this.spawnPitch = this.getXRot();
        this.spawnAnchorSet = true;
    }

    public void configureSpawnAnchor(double x, double y, double z, float yaw, float pitch) {
        this.moveTo(x, y, z, yaw, pitch);
        this.spawnX = x;
        this.spawnY = y;
        this.spawnZ = z;
        this.spawnYaw = yaw;
        this.spawnPitch = pitch;
        this.spawnAnchorSet = true;
        this.setInvulnerable(true);
        this.lockToSpawnPosition();
    }

    private void lockToSpawnPosition() {
        this.setPos(this.spawnX, this.spawnY, this.spawnZ);
        this.setDeltaMovement(Vec3.ZERO);
        this.getNavigation().stop();
        this.setYRot(this.spawnYaw);
        this.setYHeadRot(this.spawnYaw);
        this.yBodyRot = this.spawnYaw;
        this.setXRot(this.spawnPitch);
    }

    private void updateClientAnimations() {
        int attackSerial;
        int phase;
        if (this.clientAttackEndTick >= 0 && this.tickCount >= this.clientAttackEndTick) {
            this.attackAnimationState.stop();
            this.attack2AnimationState.stop();
            this.clientAttackEndTick = -1;
        }
        if ((phase = this.getPhase()) != this.clientPhase) {
            this.spawnAnimationState.stop();
            if (phase == 0) {
                this.spawnAnimationState.start(this.tickCount);
            }
            this.clientPhase = phase;
        }
        if ((attackSerial = ((Integer)this.entityData.get(ATTACK_SERIAL)).intValue()) != this.clientAttackSerial) {
            this.attackAnimationState.stop();
            this.attack2AnimationState.stop();
            if ((Integer)this.entityData.get(ATTACK_VARIANT) == 2) {
                this.attack2AnimationState.start(this.tickCount);
            } else {
                this.attackAnimationState.start(this.tickCount);
            }
            this.clientAttackSerial = attackSerial;
            this.clientAttackEndTick = this.tickCount + 10;
        }
    }

    public int getPhase() {
        return (Integer)this.entityData.get(PHASE);
    }

    public boolean canUseWalkAnimation() {
        return this.getPhase() == 1 && !this.attackAnimationState.isStarted() && !this.attack2AnimationState.isStarted();
    }

    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("MrBugPhase", this.getPhase());
        tag.putInt("MrBugPhaseTicks", this.phaseTicks);
        tag.putInt("MrBugAttackTicks", this.attackTicks);
        tag.putInt("MrBugAttackCooldown", this.attackCooldown);
        tag.putDouble("MrBugSpawnX", this.spawnX);
        tag.putDouble("MrBugSpawnY", this.spawnY);
        tag.putDouble("MrBugSpawnZ", this.spawnZ);
        tag.putFloat("MrBugSpawnYaw", this.spawnYaw);
        tag.putFloat("MrBugSpawnPitch", this.spawnPitch);
        tag.putBoolean("MrBugSpawnAnchorSet", this.spawnAnchorSet);
    }

    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.entityData.set(PHASE, (Object)tag.getInt("MrBugPhase"));
        this.phaseTicks = tag.getInt("MrBugPhaseTicks");
        this.attackTicks = tag.getInt("MrBugAttackTicks");
        this.attackCooldown = tag.getInt("MrBugAttackCooldown");
        this.spawnX = tag.getDouble("MrBugSpawnX");
        this.spawnY = tag.getDouble("MrBugSpawnY");
        this.spawnZ = tag.getDouble("MrBugSpawnZ");
        this.spawnYaw = tag.getFloat("MrBugSpawnYaw");
        this.spawnPitch = tag.getFloat("MrBugSpawnPitch");
        this.spawnAnchorSet = tag.getBoolean("MrBugSpawnAnchorSet");
        this.setNoGravity(this.getPhase() == 0);
        this.setInvulnerable(this.getPhase() == 0);
    }
}
