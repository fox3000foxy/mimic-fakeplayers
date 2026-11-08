/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.core.BlockPos
 *  net.minecraft.core.Vec3i
 *  net.minecraft.server.MinecraftServer
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.util.Mth
 *  net.minecraft.util.RandomSource
 *  net.minecraft.world.Difficulty
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.EntityType
 *  net.minecraft.world.entity.MobSpawnType
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.level.BlockGetter
 *  net.minecraft.world.level.GameRules
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.level.ServerLevelAccessor
 *  net.minecraft.world.level.entity.EntityTypeTest
 *  net.minecraft.world.phys.Vec3
 *  org.apache.logging.log4j.LogManager
 *  org.apache.logging.log4j.Logger
 */
package com.jim.mimic.entity;

import com.jim.mimic.compat.JimsMineCompatibility;
import com.jim.mimic.compat.JimsMineSpawnRules;
import com.jim.mimic.entity.PaulasaurusEntity;
import com.jim.mimic.init.mimicModEntities;
import com.jim.mimic.setup.JimsMinePaulasaurusProgressStore;
import com.jim.mimic.setup.MimicSetupStore;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.OptionalDouble;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.entity.EntityTypeTest;
import net.minecraft.world.phys.Vec3;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public final class PaulasaurusNightSpawner {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final int CHECK_INTERVAL_TICKS = 100;
    private static final int CANDIDATE_ATTEMPTS = 32;
    private static final double MIN_SPAWN_DISTANCE = 8.0;
    private static final double MAX_SPAWN_DISTANCE = 50.0;
    private static final double MAX_OBSERVER_DISTANCE = 96.0;
    private static final double VIEW_CONE_DOT = Math.cos(Math.toRadians(70.0));
    private static final int MAX_SPAWNS_PER_NIGHT = 3;
    private static final int SCREAM_CHASE_LOCKOUT_TICKS = 12000;
    private static int ticksUntilCheck;
    private static int screamChaseLockoutTicks;
    private static long trackedNight;
    private static int spawnsThisNight;

    private PaulasaurusNightSpawner() {
    }

    public static void tick(MinecraftServer server) {
        if (screamChaseLockoutTicks > 0) {
            --screamChaseLockoutTicks;
        }
        if (MimicSetupStore.getSpawnMode().usesJimsMine()) {
            PaulasaurusNightSpawner.tickJimsMineMode(server);
            return;
        }
        if (--ticksUntilCheck > 0) {
            return;
        }
        ticksUntilCheck = 100;
        long currnetNight = server.overworld().getDayTime() / 24000L;
        if (trackedNight != currnetNight) {
            trackedNight = currnetNight;
            spawnsThisNight = 0;
        }
        if (server.getWorldData().getDifficulty() == Difficulty.PEACEFUL || PaulasaurusNightSpawner.hasLivingPaulasaurus(server) || screamChaseLockoutTicks > 0 || spawnsThisNight >= 3) {
            return;
        }
        ArrayList candidates = new ArrayList(server.getPlayerList().getPlayers());
        Collections.shuffle(candidates);
        for (ServerPlayer player : candidates) {
            if (!PaulasaurusNightSpawner.isEligiblePlayer(player) || !PaulasaurusNightSpawner.trySpawnNear(player)) continue;
            ++spawnsThisNight;
            return;
        }
    }

    private static void tickJimsMineMode(MinecraftServer server) {
        if (server.getWorldData().getDifficulty() == Difficulty.PEACEFUL || screamChaseLockoutTicks > 0 || JimsMinePaulasaurusProgressStore.isRespawnCooldownActive()) {
            return;
        }
        for (ServerLevel level : server.getAllLevels()) {
            ServerPlayer target;
            List<ServerPlayer> players;
            int levelNumber = JimsMineSpawnRules.levelNumber(level);
            if (levelNumber < 3 || !level.getGameRules().getBoolean(GameRules.RULE_DOMOBSPAWNING) || PaulasaurusNightSpawner.hasLivingPaulasaurus(level) || (players = level.players().stream().filter(player -> player.isAlive() && !player.isSpectator()).toList()).size() != 1) continue;
            OptionalDouble duration = JimsMineCompatibility.getLevelDurationTick(level);
            if (duration.isEmpty()) {
                return;
            }
            int spawnRoll = JimsMineSpawnRules.spawnRoll(levelNumber, duration.getAsDouble());
            if (spawnRoll <= 0 || level.getRandom().nextInt(spawnRoll) != 0 || !PaulasaurusNightSpawner.trySpawnNear(target = players.getFirst())) continue;
            LOGGER.info("[Jims Mine Mode] Paulasaurus spawn roll succeeded in {} at levelDurationTick {} (1/{})", (Object)level.dimension().location(), (Object)((long)duration.getAsDouble()), (Object)spawnRoll);
        }
    }

    public static void beginScreamChaseLockout() {
        screamChaseLockoutTicks = Math.max(screamChaseLockoutTicks, 12000);
        LOGGER.info("[Paulasaurus] Natural spawning paused for 10 minutes after scream/chase");
    }

    private static boolean hasLivingPaulasaurus(MinecraftServer server) {
        for (ServerLevel level : server.getAllLevels()) {
            if (level.getEntities(EntityTypeTest.forClass(PaulasaurusEntity.class), entity -> entity.isAlive() && !entity.isRemoved()).isEmpty()) continue;
            return true;
        }
        return false;
    }

    private static boolean hasLivingPaulasaurus(ServerLevel level) {
        return !level.getEntities(EntityTypeTest.forClass(PaulasaurusEntity.class), entity -> entity.isAlive() && !entity.isRemoved()).isEmpty();
    }

    private static boolean isEligiblePlayer(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        return player.isAlive() && !player.isSpectator() && level.isNight() && level.getGameRules().getBoolean(GameRules.RULE_DOMOBSPAWNING);
    }

    private static boolean trySpawnNear(ServerPlayer target) {
        ServerLevel level = target.serverLevel();
        RandomSource random = level.getRandom();
        for (int attempt = 0; attempt < 32; ++attempt) {
            int z;
            double angle = random.nextDouble() * 6.2831854820251465;
            double distance = Mth.lerp((double)random.nextDouble(), (double)8.0, (double)50.0);
            int x = Mth.floor((double)(target.getX() + Math.cos(angle) * distance));
            BlockPos spawnPos = PaulasaurusNightSpawner.findSafeY(level, target, x, z = Mth.floor((double)(target.getZ() + Math.sin(angle) * distance)));
            if (spawnPos == null || !PaulasaurusNightSpawner.withinSpawnRadius(target, spawnPos) || PaulasaurusNightSpawner.isBeingLookedAt(level, spawnPos)) continue;
            PaulasaurusEntity entity = (PaulasaurusEntity)((EntityType)mimicModEntities.PAULASAURUS.get()).create((Level)level);
            if (entity == null) {
                return false;
            }
            entity.moveTo((double)spawnPos.getX() + 0.5, spawnPos.getY(), (double)spawnPos.getZ() + 0.5, random.nextFloat() * 360.0f, 0.0f);
            if (!level.noCollision((Entity)entity, entity.getBoundingBox())) continue;
            entity.finalizeSpawn((ServerLevelAccessor)level, level.getCurrentDifficultyAt(spawnPos), MobSpawnType.NATURAL, null);
            if (!entity.hasLineOfSight((Entity)target)) continue;
            entity.beginNaturalStalk((Player)target);
            if (!level.addFreshEntity((Entity)entity)) continue;
            LOGGER.info("[Paulasaurus] Night-spawned entity {} near player {} at {} (distance {} blocks)", (Object)entity.getUUID(), (Object)target.getGameProfile().getName(), (Object)spawnPos.toShortString(), (Object)String.format("%.1f", Float.valueOf(entity.distanceTo((Entity)target))));
            return true;
        }
        return false;
    }

    private static BlockPos findSafeY(ServerLevel level, ServerPlayer player, int x, int z) {
        int centerY = Mth.floor((double)player.getY());
        int top = Math.min(level.getMaxBuildHeight() - 4, centerY + 16);
        int bottom = Math.max(level.getMinBuildHeight() + 1, centerY - 16);
        for (int y = top; y >= bottom; --y) {
            BlockPos feet = new BlockPos(x, y, z);
            if (level.getBlockState(feet.below()).getCollisionShape((BlockGetter)level, feet.below()).isEmpty() || !level.getFluidState(feet).isEmpty() || !level.getBlockState(feet).getCollisionShape((BlockGetter)level, feet).isEmpty() || !level.getBlockState(feet.above()).getCollisionShape((BlockGetter)level, feet.above()).isEmpty() || !level.getBlockState(feet.above(2)).getCollisionShape((BlockGetter)level, feet.above(2)).isEmpty()) continue;
            return feet;
        }
        return null;
    }

    private static boolean withinSpawnRadius(ServerPlayer target, BlockPos position) {
        Vec3 center = Vec3.atBottomCenterOf((Vec3i)position);
        double distanceSqr = target.position().distanceToSqr(center);
        return distanceSqr >= 64.0 && distanceSqr <= 2500.0;
    }

    private static boolean isBeingLookedAt(ServerLevel level, BlockPos position) {
        Vec3 spawnCenter = Vec3.atCenterOf((Vec3i)position);
        for (ServerPlayer observer : level.players()) {
            Vec3 towardSpawn;
            if (!observer.isAlive() || observer.isSpectator() || (towardSpawn = spawnCenter.subtract(observer.getEyePosition())).lengthSqr() > 9216.0 || !(towardSpawn.lengthSqr() < 1.0E-6) && !(observer.getLookAngle().normalize().dot(towardSpawn.normalize()) > VIEW_CONE_DOT)) continue;
            return true;
        }
        return false;
    }

    static {
        trackedNight = Long.MIN_VALUE;
    }
}
