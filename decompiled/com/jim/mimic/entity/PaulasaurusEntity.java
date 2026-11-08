/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.core.BlockPos
 *  net.minecraft.core.particles.ParticleOptions
 *  net.minecraft.core.particles.ParticleTypes
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.network.syncher.EntityDataAccessor
 *  net.minecraft.network.syncher.EntityDataSerializer
 *  net.minecraft.network.syncher.EntityDataSerializers
 *  net.minecraft.network.syncher.SynchedEntityData
 *  net.minecraft.network.syncher.SynchedEntityData$Builder
 *  net.minecraft.server.MinecraftServer
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.sounds.SoundEvent
 *  net.minecraft.sounds.SoundSource
 *  net.minecraft.util.Mth
 *  net.minecraft.world.InteractionHand
 *  net.minecraft.world.entity.AnimationState
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.EntityDimensions
 *  net.minecraft.world.entity.EntityType
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.entity.Mob
 *  net.minecraft.world.entity.MobSpawnType
 *  net.minecraft.world.entity.PathfinderMob
 *  net.minecraft.world.entity.Pose
 *  net.minecraft.world.entity.ai.attributes.AttributeInstance
 *  net.minecraft.world.entity.ai.attributes.AttributeSupplier$Builder
 *  net.minecraft.world.entity.ai.attributes.Attributes
 *  net.minecraft.world.entity.ai.goal.DoorInteractGoal
 *  net.minecraft.world.entity.ai.goal.FloatGoal
 *  net.minecraft.world.entity.ai.goal.Goal
 *  net.minecraft.world.entity.ai.goal.RandomStrollGoal
 *  net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal
 *  net.minecraft.world.entity.ai.navigation.GroundPathNavigation
 *  net.minecraft.world.entity.ai.navigation.PathNavigation
 *  net.minecraft.world.entity.monster.Monster
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.level.BlockGetter
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.level.LevelAccessor
 *  net.minecraft.world.phys.AABB
 *  net.minecraft.world.phys.Vec3
 */
package com.jim.mimic.entity;

import com.jim.mimic.entity.PaulasaurusNightSpawner;
import com.jim.mimic.init.mimicModSounds;
import com.jim.mimic.mimicMod;
import com.jim.mimic.setup.JimsMinePaulasaurusProgressStore;
import com.jim.mimic.setup.MimicSetupStore;
import java.io.IOException;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.DoorInteractGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class PaulasaurusEntity
extends Monster {
    public static final int PHASE_SUMMON = 0;
    public static final int PHASE_FROZEN = 1;
    public static final int PHASE_SCREAM = 2;
    public static final int PHASE_CHASE = 3;
    public static final int PHASE_SILENT_SCREAM_VANISH = 4;
    private static final int SUMMON_TICKS = 122;
    private static final int SCREAM_TICKS = 110;
    private static final int SCREAM_COOLDOWN_TICKS = 4800;
    private static final int MIN_DESPAWN_TICKS = 400;
    private static final int MAX_DESPAWN_TICKS = 700;
    private static final double PAUL_SEPARATION_DISTANCE = 100.0;
    private static final Map<MinecraftServer, Integer> NEXT_SERVER_SCREAM_TICK = new WeakHashMap<MinecraftServer, Integer>();
    private static final int NATURAL_VANISH_PARTICLES = 192;
    private static final int ATTACK_INTERVAL_TICKS = 15;
    private static final double NORMAL_MOVEMENT_SPEED = 0.3046875;
    private static final double JIMS_MINE_MOVEMENT_SPEED = 0.3549;
    private static final double GAZE_DOT_THRESHOLD = Math.cos(Math.toRadians(10.0));
    private static final EntityDataAccessor<Integer> PHASE = SynchedEntityData.defineId(PaulasaurusEntity.class, (EntityDataSerializer)EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> NATURALLY_SPAWNED = SynchedEntityData.defineId(PaulasaurusEntity.class, (EntityDataSerializer)EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> DUCKING = SynchedEntityData.defineId(PaulasaurusEntity.class, (EntityDataSerializer)EntityDataSerializers.BOOLEAN);
    public final AnimationState summonAnimationState = new AnimationState();
    public final AnimationState screamAnimationState = new AnimationState();
    public final AnimationState duckInAnimationState = new AnimationState();
    public final AnimationState duckAnimationState = new AnimationState();
    public final AnimationState duckOutAnimationState = new AnimationState();
    private int phaseTicks;
    private int attackCooldown;
    private int screamCooldown;
    private int clientPhase = -1;
    private boolean clientDucking;
    private int clientDuckTransitionTicks;
    private double summonAnchorX;
    private double summonAnchorY;
    private double summonAnchorZ;
    private float summonAnchorYaw;
    private float summonAnchorPitch;
    private boolean summonAnchorSet;
    private boolean transformedFromMimic;
    private int despawnTicksRemaining = -1;

    public PaulasaurusEntity(EntityType<? extends PaulasaurusEntity> type, Level level) {
        super(type, level);
        this.xpReward = 12;
        PathNavigation pathNavigation = this.getNavigation();
        if (pathNavigation instanceof GroundPathNavigation) {
            GroundPathNavigation groundNavigation = (GroundPathNavigation)pathNavigation;
            groundNavigation.setCanOpenDoors(true);
            groundNavigation.setCanPassDoors(true);
        }
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 40.0).add(Attributes.ATTACK_DAMAGE, 7.0).add(Attributes.ARMOR, 4.0).add(Attributes.FOLLOW_RANGE, 96.0).add(Attributes.MOVEMENT_SPEED, 0.3046875);
    }

    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return false;
    }

    public boolean requiresCustomPersistence() {
        return true;
    }

    public boolean checkSpawnRules(LevelAccessor level, MobSpawnType spawnType) {
        return spawnType == MobSpawnType.SPAWN_EGG || spawnType == MobSpawnType.COMMAND;
    }

    protected void registerGoals() {
        this.goalSelector.addGoal(0, (Goal)new FloatGoal((Mob)this));
        this.goalSelector.addGoal(1, (Goal)new OpenDoorAndLeaveOpenGoal((Mob)this));
        this.goalSelector.addGoal(7, (Goal)new RandomStrollGoal((PathfinderMob)this, 0.8));
        this.targetSelector.addGoal(1, (Goal)new HurtByTargetGoal((PathfinderMob)this, new Class[0]));
    }

    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(PHASE, (Object)0);
        builder.define(NATURALLY_SPAWNED, (Object)false);
        builder.define(DUCKING, (Object)false);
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
        Player closest;
        int phase;
        block25: {
            block26: {
                block27: {
                    this.updateModeMovementSpeed();
                    if (this.despawnTicksRemaining < 0) {
                        this.despawnTicksRemaining = this.getRandom().nextIntBetweenInclusive(400, 700);
                    }
                    if (--this.despawnTicksRemaining <= 0) {
                        this.vanishNaturally();
                        return;
                    }
                    if (this.killNearbyDuplicate()) {
                        return;
                    }
                    this.setSprinting(false);
                    if (this.attackCooldown > 0) {
                        --this.attackCooldown;
                    }
                    if (this.screamCooldown > 0) {
                        --this.screamCooldown;
                    }
                    phase = this.getPhase();
                    closest = this.level().getNearestPlayer((Entity)this, 96.0);
                    this.updateServerDuckState(closest);
                    if (phase == 0) {
                        if (!this.summonAnchorSet) {
                            this.configureSummonAnchor(this.getX(), this.getY(), this.getZ(), this.getYRot(), this.getXRot());
                        }
                        this.lockToSummonAnchor();
                        if (++this.phaseTicks >= 122) {
                            Player player2;
                            Player screamTarget;
                            this.setInvulnerable(false);
                            this.setNoGravity(false);
                            LivingEntity livingEntity = this.getTarget();
                            Player player3 = screamTarget = livingEntity instanceof Player && (player2 = (Player)livingEntity).isAlive() ? player2 : closest;
                            if (screamTarget != null) {
                                this.setTarget((LivingEntity)screamTarget);
                                this.facePlayer(screamTarget);
                            }
                            if (!this.beginScream(screamTarget)) {
                                this.setPhase(3);
                            }
                        }
                        return;
                    }
                    if (closest != null) {
                        this.facePlayer(closest);
                    }
                    if (phase != 1) break block25;
                    this.freezeInPlace();
                    if (closest == null) break block26;
                    this.facePlayer(closest);
                    if (!this.isLookingAtMe(closest) || !this.hasLineOfSight((Entity)closest) || !closest.hasLineOfSight((Entity)this)) break block26;
                    if (!this.isNaturallySpawned()) break block27;
                    switch (this.getRandom().nextInt(3)) {
                        case 0: {
                            this.vanishNaturally();
                            break;
                        }
                        case 1: {
                            if (!this.beginScream(closest)) {
                                this.vanishNaturally();
                                break;
                            }
                            break block26;
                        }
                        default: {
                            this.beginSilentScreamVanish(closest);
                            break;
                        }
                    }
                    break block26;
                }
                if (!this.beginScream(closest)) {
                    this.setPhase(3);
                }
            }
            return;
        }
        if (phase == 4) {
            Player player4;
            Player silentScreamTarget;
            this.freezeInPlace();
            LivingEntity livingEntity = this.getTarget();
            Player player5 = silentScreamTarget = livingEntity instanceof Player && (player4 = (Player)livingEntity).isAlive() ? player4 : closest;
            if (silentScreamTarget != null) {
                this.facePlayer(silentScreamTarget);
            }
            if (++this.phaseTicks >= 110) {
                this.vanishNaturally();
            }
            return;
        }
        if (phase == 2) {
            Player player6;
            Player screamTarget;
            this.freezeInPlace();
            LivingEntity livingEntity = this.getTarget();
            Player player7 = screamTarget = livingEntity instanceof Player && (player6 = (Player)livingEntity).isAlive() ? player6 : closest;
            if (screamTarget != null) {
                this.facePlayer(screamTarget);
            }
            if (++this.phaseTicks >= 110) {
                this.setPhase(3);
                PaulasaurusNightSpawner.beginScreamChaseLockout();
            }
            return;
        }
        LivingEntity livingEntity = this.getTarget();
        Player player8 = target = livingEntity instanceof Player && (player = (Player)livingEntity).isAlive() ? player : closest;
        if (target == null) {
            this.getNavigation().stop();
            return;
        }
        this.setTarget((LivingEntity)target);
        this.getNavigation().moveTo((Entity)target, 1.0);
        double meleeReach = this.getBbWidth() * 2.0f + target.getBbWidth();
        if (this.distanceToSqr((Entity)target) <= meleeReach * meleeReach && this.hasLineOfSight((Entity)target) && this.attackCooldown <= 0) {
            this.doHurtTarget((Entity)target);
            this.swing(InteractionHand.MAIN_HAND);
            this.attackCooldown = 15;
        }
    }

    private void updateModeMovementSpeed() {
        double wanted;
        AttributeInstance speed = this.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed == null) {
            return;
        }
        double d = wanted = MimicSetupStore.getSpawnMode().usesJimsMine() ? 0.3549 : 0.3046875;
        if (Math.abs(speed.getBaseValue() - wanted) > 1.0E-4) {
            speed.setBaseValue(wanted);
        }
    }

    private void freezeInPlace() {
        this.getNavigation().stop();
        Vec3 motion = this.getDeltaMovement();
        this.setDeltaMovement(0.0, motion.y, 0.0);
    }

    public void configureSummonAnchor(double x, double y, double z, float yaw, float pitch) {
        this.entityData.set(NATURALLY_SPAWNED, (Object)false);
        this.transformedFromMimic = true;
        this.summonAnchorX = x;
        this.summonAnchorY = y;
        this.summonAnchorZ = z;
        this.summonAnchorYaw = yaw;
        this.summonAnchorPitch = pitch;
        this.summonAnchorSet = true;
        this.setInvulnerable(true);
        this.setNoGravity(true);
        this.lockToSummonAnchor();
    }

    public void beginNaturalStalk(Player target) {
        this.entityData.set(NATURALLY_SPAWNED, (Object)true);
        this.summonAnchorSet = false;
        this.setNoGravity(false);
        this.setTarget((LivingEntity)target);
        this.setPhase(1);
        this.facePlayer(target);
        this.freezeInPlace();
    }

    private boolean beginScream(Player target) {
        if (this.screamCooldown > 0 || !this.claimServerScream()) {
            return false;
        }
        if (target != null) {
            this.setTarget((LivingEntity)target);
            this.facePlayer(target);
        }
        this.setPhase(2);
        this.screamCooldown = 4800;
        ((ServerLevel)this.level()).playSound(null, this.getX(), this.getY(), this.getZ(), (SoundEvent)mimicModSounds.HORROR_TRANSITION.get(), SoundSource.HOSTILE, 0.2f, 1.0f);
        return true;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private boolean claimServerScream() {
        MinecraftServer server = ((ServerLevel)this.level()).getServer();
        int now = server.getTickCount();
        Map<MinecraftServer, Integer> map = NEXT_SERVER_SCREAM_TICK;
        synchronized (map) {
            int next = NEXT_SERVER_SCREAM_TICK.getOrDefault(server, Integer.MIN_VALUE);
            if (now < next) {
                return false;
            }
            NEXT_SERVER_SCREAM_TICK.put(server, now + 4800);
            return true;
        }
    }

    private boolean killNearbyDuplicate() {
        for (PaulasaurusEntity other : this.level().getEntitiesOfClass(PaulasaurusEntity.class, this.getBoundingBox().inflate(100.0), paul -> paul != this && paul.isAlive() && !paul.isRemoved())) {
            if (this.distanceToSqr((Entity)other) > 10000.0) continue;
            PaulasaurusEntity youShouldLeave = this.transformedFromMimic != other.transformedFromMimic ? (this.transformedFromMimic ? other : this) : (this.transformedFromMimic ? (this.tickCount <= other.tickCount ? other : this) : (this.tickCount >= other.tickCount ? other : this));
            youShouldLeave.vanishNaturally();
            if (youShouldLeave != this) continue;
            return true;
        }
        return this.isRemoved();
    }

    public static void removeNearbyForMimicTransformation(ServerLevel level, double x, double y, double z) {
        Vec3 spawn = new Vec3(x, y, z);
        for (PaulasaurusEntity paul : level.getEntitiesOfClass(PaulasaurusEntity.class, new AABB(spawn, spawn).inflate(100.0), entity -> entity.isAlive() && !entity.isRemoved())) {
            if (!(paul.position().distanceToSqr(spawn) <= 10000.0)) continue;
            paul.vanishNaturally();
        }
    }

    private void beginSilentScreamVanish(Player target) {
        if (target != null) {
            this.setTarget((LivingEntity)target);
            this.facePlayer(target);
        }
        this.setPhase(4);
    }

    private void vanishNaturally() {
        ServerLevel serverLevel = (ServerLevel)this.level();
        if (this.isNaturallySpawned() && MimicSetupStore.getSpawnMode().usesJimsMine() && !this.getPersistentData().getBoolean("JimsMineNaturalVanishCounted")) {
            this.getPersistentData().putBoolean("JimsMineNaturalVanishCounted", true);
            try {
                JimsMinePaulasaurusProgressStore.CooldownResult cooldown = JimsMinePaulasaurusProgressStore.recordNaturalDisappearance(this.getRandom());
                if (cooldown.cooldownSeconds() > 0) {
                    mimicMod.LOGGER.info("[MIMIC MOD]: Jims Mine Paul disappearance {} started a {} second spawn cooldown", (Object)cooldown.disappearanceNumber(), (Object)cooldown.cooldownSeconds());
                } else {
                    mimicMod.LOGGER.info("[MIMIC MOD]: Jims Mine Paul disappearance {} completed staged cooldowns; normal spawning resumed", (Object)cooldown.disappearanceNumber());
                }
            }
            catch (IOException exception) {
                mimicMod.LOGGER.error("[MIMIC MOD]: Could not save the Jims Mine Paul spawn cooldown", (Throwable)exception);
            }
        }
        serverLevel.sendParticles((ParticleOptions)ParticleTypes.PORTAL, this.getX(), this.getY() + (double)this.getBbHeight() * 0.5, this.getZ(), 192, (double)this.getBbWidth() * 0.5, (double)this.getBbHeight() * 0.5, (double)this.getBbWidth() * 0.5, 0.15);
        this.discard();
    }

    public boolean isNaturallySpawned() {
        return (Boolean)this.entityData.get(NATURALLY_SPAWNED);
    }

    public boolean isDucking() {
        return (Boolean)this.entityData.get(DUCKING);
    }

    public EntityDimensions getDefaultDimensions(Pose pose) {
        EntityDimensions normal = super.getDefaultDimensions(pose);
        return this.isDucking() ? EntityDimensions.scalable((float)normal.width(), (float)1.7f) : normal;
    }

    private void updateServerDuckState(Player movementTarget) {
        boolean shouldDuck = this.hasTwoBlockHighSpace(this.blockPosition());
        if (!shouldDuck && movementTarget != null && this.getPhase() == 3) {
            double dx = movementTarget.getX() - this.getX();
            double dz = movementTarget.getZ() - this.getZ();
            int stepX = Math.abs(dx) >= Math.abs(dz) ? (int)Math.signum(dx) : 0;
            int stepZ = stepX == 0 ? (int)Math.signum(dz) : 0;
            shouldDuck = this.hasTwoBlockHighSpace(this.blockPosition().offset(stepX, 0, stepZ));
        }
        if (shouldDuck != this.isDucking()) {
            this.entityData.set(DUCKING, (Object)shouldDuck);
            this.refreshDimensions();
            this.getNavigation().recomputePath();
        }
    }

    private boolean hasTwoBlockHighSpace(BlockPos feet) {
        return this.level().getBlockState(feet).getCollisionShape((BlockGetter)this.level(), feet).isEmpty() && this.level().getBlockState(feet.above()).getCollisionShape((BlockGetter)this.level(), feet.above()).isEmpty() && !this.level().getBlockState(feet.above(2)).getCollisionShape((BlockGetter)this.level(), feet.above(2)).isEmpty();
    }

    private void lockToSummonAnchor() {
        this.getNavigation().stop();
        this.setPos(this.summonAnchorX, this.summonAnchorY, this.summonAnchorZ);
        this.setDeltaMovement(0.0, 0.0, 0.0);
        this.setYRot(this.summonAnchorYaw);
        this.setYHeadRot(this.summonAnchorYaw);
        this.yBodyRot = this.summonAnchorYaw;
        this.setXRot(this.summonAnchorPitch);
    }

    private void facePlayer(Player player) {
        double dx = player.getX() - this.getX();
        double dy = player.getEyeY() - this.getEyeY();
        double dz = player.getZ() - this.getZ();
        double horizontalDistance = Math.sqrt(dx * dx + dz * dz);
        float yaw = (float)(Mth.atan2((double)dz, (double)dx) * 57.2957763671875) - 90.0f;
        float pitch = (float)(-(Mth.atan2((double)dy, (double)horizontalDistance) * 57.2957763671875));
        if (this.getPhase() != 3) {
            this.setYRot(yaw);
        }
        this.setYHeadRot(yaw);
        this.yBodyRot = yaw;
        this.setXRot(pitch);
    }

    private boolean isLookingAtMe(Player player) {
        Vec3 towardMe = this.getEyePosition().subtract(player.getEyePosition());
        if (towardMe.lengthSqr() < 1.0E-6) {
            return true;
        }
        return player.getLookAngle().normalize().dot(towardMe.normalize()) >= GAZE_DOT_THRESHOLD;
    }

    private void setPhase(int phase) {
        this.entityData.set(PHASE, (Object)phase);
        this.phaseTicks = 0;
    }

    public int getPhase() {
        return (Integer)this.entityData.get(PHASE);
    }

    public boolean isChasing() {
        return this.getPhase() == 3;
    }

    private void updateClientAnimations() {
        boolean ducking;
        int phase = this.getPhase();
        if (phase != this.clientPhase) {
            this.summonAnimationState.stop();
            this.screamAnimationState.stop();
            if (phase == 0) {
                this.summonAnimationState.start(this.tickCount);
            }
            if (phase == 2 || phase == 4) {
                this.screamAnimationState.start(this.tickCount);
            }
            this.clientPhase = phase;
        }
        if ((ducking = this.isDucking()) != this.clientDucking) {
            this.duckInAnimationState.stop();
            this.duckAnimationState.stop();
            this.duckOutAnimationState.stop();
            if (ducking) {
                this.duckInAnimationState.start(this.tickCount);
            } else {
                this.duckOutAnimationState.start(this.tickCount);
            }
            this.clientDucking = ducking;
            this.clientDuckTransitionTicks = 10;
            this.refreshDimensions();
        } else if (this.clientDuckTransitionTicks > 0 && --this.clientDuckTransitionTicks == 0) {
            if (this.clientDucking) {
                this.duckInAnimationState.stop();
                this.duckAnimationState.start(this.tickCount);
            } else {
                this.duckOutAnimationState.stop();
            }
        }
    }

    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("PaulasaurusPhase", this.getPhase());
        tag.putInt("PaulasaurusPhaseTicks", this.phaseTicks);
        tag.putBoolean("PaulasaurusNaturallySpawned", this.isNaturallySpawned());
        tag.putInt("PaulasaurusScreamCooldown", this.screamCooldown);
        tag.putBoolean("SummonAnchorSet", this.summonAnchorSet);
        tag.putBoolean("TransformedFromMimic", this.transformedFromMimic);
        tag.putInt("PaulasaurusDespawnTicks", this.despawnTicksRemaining);
        tag.putDouble("SummonAnchorX", this.summonAnchorX);
        tag.putDouble("SummonAnchorY", this.summonAnchorY);
        tag.putDouble("SummonAnchorZ", this.summonAnchorZ);
        tag.putFloat("SummonAnchorYaw", this.summonAnchorYaw);
        tag.putFloat("SummonAnchorPitch", this.summonAnchorPitch);
    }

    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.setPhase(tag.getInt("PaulasaurusPhase"));
        this.phaseTicks = tag.getInt("PaulasaurusPhaseTicks");
        this.entityData.set(NATURALLY_SPAWNED, (Object)tag.getBoolean("PaulasaurusNaturallySpawned"));
        this.screamCooldown = tag.getInt("PaulasaurusScreamCooldown");
        this.summonAnchorSet = tag.getBoolean("SummonAnchorSet");
        this.transformedFromMimic = tag.getBoolean("TransformedFromMimic");
        this.despawnTicksRemaining = tag.contains("PaulasaurusDespawnTicks") ? tag.getInt("PaulasaurusDespawnTicks") : -1;
        this.summonAnchorX = tag.getDouble("SummonAnchorX");
        this.summonAnchorY = tag.getDouble("SummonAnchorY");
        this.summonAnchorZ = tag.getDouble("SummonAnchorZ");
        this.summonAnchorYaw = tag.getFloat("SummonAnchorYaw");
        this.summonAnchorPitch = tag.getFloat("SummonAnchorPitch");
        if (this.getPhase() == 0) {
            this.setNoGravity(true);
        }
        this.setInvulnerable(this.transformedFromMimic && this.getPhase() == 0);
    }

    private static final class OpenDoorAndLeaveOpenGoal
    extends DoorInteractGoal {
        private OpenDoorAndLeaveOpenGoal(Mob mob) {
            super(mob);
        }

        public boolean canContinueToUse() {
            return false;
        }

        public void start() {
            this.setOpen(true);
            this.mob.getNavigation().recomputePath();
        }

        public void stop() {
        }
    }
}
