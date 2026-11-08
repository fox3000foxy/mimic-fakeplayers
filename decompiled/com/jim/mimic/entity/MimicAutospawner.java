/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.authlib.properties.Property
 *  net.minecraft.core.BlockPos
 *  net.minecraft.core.Vec3i
 *  net.minecraft.server.MinecraftServer
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.util.Mth
 *  net.minecraft.util.RandomSource
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.EntityType
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.level.BlockGetter
 *  net.minecraft.world.level.ClipContext
 *  net.minecraft.world.level.ClipContext$Block
 *  net.minecraft.world.level.ClipContext$Fluid
 *  net.minecraft.world.level.GameType
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.level.entity.EntityTypeTest
 *  net.minecraft.world.level.pathfinder.Path
 *  net.minecraft.world.phys.BlockHitResult
 *  net.minecraft.world.phys.HitResult$Type
 *  net.minecraft.world.phys.Vec3
 *  org.apache.logging.log4j.LogManager
 *  org.apache.logging.log4j.Logger
 */
package com.jim.mimic.entity;

import com.jim.mimic.compat.JimsMineCompatibility;
import com.jim.mimic.compat.JimsMineSpawnRules;
import com.jim.mimic.entity.mimicv3Entity;
import com.jim.mimic.init.mimicModEntities;
import com.jim.mimic.setup.MimicSetupStore;
import com.mojang.authlib.properties.Property;
import java.util.ArrayList;
import java.util.List;
import java.util.OptionalDouble;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.entity.EntityTypeTest;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public final class MimicAutospawner {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final int SPAWN_ROLL = 500;
    private static final int CANDIDATE_ATTEMPTS = 48;
    private static final double ISOLATION_DISTANCE = 150.0;
    private static final double MIN_SPAWN_DISTANCE = 8.0;
    private static final double MAX_SPAWN_DISTANCE = 50.0;
    private static final double VIEW_DOT = Math.cos(Math.toRadians(10.0));
    private static final double JIMS_MINE_VIEW_DOT = Math.cos(Math.toRadians(135.0));

    private MimicAutospawner() {
    }

    public static void tick(MinecraftServer server) {
        MimicSetupStore.SpawnMode mode = MimicSetupStore.getSpawnMode();
        if (mode.usesJimsMine()) {
            MimicAutospawner.tickJimsMineMode(server);
            return;
        }
        if (!mode.usesAutospawn()) {
            return;
        }
        List<ServerPlayer> players = server.getPlayerList().getPlayers().stream().filter(player -> player.isAlive() && !player.isSpectator()).toList();
        if (players.size() < 2) {
            return;
        }
        RandomSource random = server.overworld().getRandom();
        if (random.nextInt(500) != 0) {
            return;
        }
        List<IsolatedPair> eligable = MimicAutospawner.findIsolatedPlayers(players);
        if (eligable.isEmpty()) {
            return;
        }
        IsolatedPair pair = eligable.get(random.nextInt(eligable.size()));
        if (MimicAutospawner.hasLivingMimicFor(server, pair.source().getUUID().toString())) {
            return;
        }
        MimicAutospawner.trySpawn(pair.source(), pair.target());
    }

    private static void tickJimsMineMode(MinecraftServer server) {
        for (ServerLevel level : server.getAllLevels()) {
            IsolatedPair pair;
            List<ServerPlayer> players;
            int levelNumber = JimsMineSpawnRules.levelNumber(level);
            if (levelNumber == 0 || MimicAutospawner.hasLivingMimicIn(level) || (players = level.players().stream().filter(LivingEntity::isAlive).toList()).size() < 2 || (pair = MimicAutospawner.pickJimsMineTargetAndMimickedPlayer(players, level.getRandom())) == null) continue;
            OptionalDouble duration = JimsMineCompatibility.getLevelDurationTick(level);
            if (duration.isEmpty()) {
                return;
            }
            int spawnRoll = JimsMineSpawnRules.spawnRoll(levelNumber, duration.getAsDouble());
            if (level.getRandom().nextInt(spawnRoll) != 0 || !MimicAutospawner.trySpawn(pair.source(), pair.target())) continue;
            LOGGER.info("[Jims Mine Mode] Mimic spawn roll succeeded in {} at levelDurationTick {} (1/{})", (Object)level.dimension().location(), (Object)((long)duration.getAsDouble()), (Object)spawnRoll);
        }
    }

    private static IsolatedPair pickJimsMineTargetAndMimickedPlayer(List<ServerPlayer> players, RandomSource random) {
        ArrayList<ServerPlayer> possibleTargets = new ArrayList<ServerPlayer>();
        for (ServerPlayer player : players) {
            if (player.isSpectator() || player.gameMode.getGameModeForPlayer() != GameType.SURVIVAL) continue;
            possibleTargets.add(player);
        }
        double requiredDistanceSqr = 2500.0;
        while (!possibleTargets.isEmpty()) {
            ServerPlayer target = (ServerPlayer)possibleTargets.remove(random.nextInt(possibleTargets.size()));
            ArrayList<ServerPlayer> possibleMimickedPlayers = new ArrayList<ServerPlayer>();
            for (ServerPlayer mimickedPlayer : players) {
                if (mimickedPlayer == target || target.distanceToSqr((Entity)mimickedPlayer) <= requiredDistanceSqr || target.hasLineOfSight((Entity)mimickedPlayer) || mimickedPlayer.hasLineOfSight((Entity)target)) continue;
                possibleMimickedPlayers.add(mimickedPlayer);
            }
            if (possibleMimickedPlayers.isEmpty()) continue;
            ServerPlayer mimickedPlayer = (ServerPlayer)possibleMimickedPlayers.get(random.nextInt(possibleMimickedPlayers.size()));
            return new IsolatedPair(mimickedPlayer, target);
        }
        return null;
    }

    private static boolean hasLivingMimicIn(ServerLevel level) {
        return !level.getEntities(EntityTypeTest.forClass(mimicv3Entity.class), mimic -> mimic.isAlive() && !mimic.isRemoved()).isEmpty();
    }

    private static List<IsolatedPair> findIsolatedPlayers(List<ServerPlayer> players) {
        ArrayList<IsolatedPair> isolated = new ArrayList<IsolatedPair>();
        double requiredSqr = 22500.0;
        for (ServerPlayer source : players) {
            ServerPlayer nearest = null;
            double nearestSqr = Double.MAX_VALUE;
            for (ServerPlayer other : players) {
                double distanceSqr;
                if (other == source || other.serverLevel() != source.serverLevel() || !((distanceSqr = source.distanceToSqr((Entity)other)) < nearestSqr)) continue;
                nearestSqr = distanceSqr;
                nearest = other;
            }
            if (nearest == null || !(nearestSqr > requiredSqr)) continue;
            isolated.add(new IsolatedPair(source, nearest));
        }
        return isolated;
    }

    private static boolean hasLivingMimicFor(MinecraftServer server, String playerUuid) {
        for (ServerLevel level : server.getAllLevels()) {
            if (level.getEntities(EntityTypeTest.forClass(mimicv3Entity.class), mimic -> mimic.isAlive() && !mimic.isRemoved() && playerUuid.equals(mimic.getMimickedPlayerUuidString())).isEmpty()) continue;
            return true;
        }
        return false;
    }

    private static boolean trySpawn(ServerPlayer source, ServerPlayer target) {
        ServerLevel level = target.serverLevel();
        RandomSource random = level.getRandom();
        boolean jimsMineMode = MimicSetupStore.getSpawnMode().usesJimsMine();
        for (int attempt = 0; attempt < 48; ++attempt) {
            Path pathToTarget;
            double angle = random.nextDouble() * 6.2831854820251465;
            double distance = Math.sqrt(random.nextDouble() * 2436.0 + 64.0);
            int x = Mth.floor((double)(target.getX() + Math.cos(angle) * distance));
            int z = Mth.floor((double)(target.getZ() + Math.sin(angle) * distance));
            BlockPos feet = MimicAutospawner.findSafePosition(level, target.blockPosition().getY(), x, z);
            if (feet == null || MimicAutospawner.isSeenByAnyPlayer(level, feet, jimsMineMode ? JIMS_MINE_VIEW_DOT : VIEW_DOT, jimsMineMode)) continue;
            mimicv3Entity mimic = (mimicv3Entity)((EntityType)mimicModEntities.mimicV_3.get()).create((Level)level);
            if (mimic == null) {
                return false;
            }
            mimic.moveTo((double)feet.getX() + 0.5, feet.getY(), (double)feet.getZ() + 0.5, random.nextFloat() * 360.0f, 0.0f);
            if (!level.noCollision((Entity)mimic, mimic.getBoundingBox())) continue;
            if (jimsMineMode && ((pathToTarget = mimic.getNavigation().createPath((Entity)target, 0)) == null || !pathToTarget.canReach())) {
                LOGGER.debug("[Spatial Audio Autospawn] Rejected {} because it has no complete navigable path to {}", (Object)feet.toShortString(), (Object)target.getGameProfile().getName());
                continue;
            }
            mimic.setMimickedPlayerIdentity(source.getUUID(), source.getGameProfile().getName());
            mimic.copyInventoryAndEquipmentFrom((Player)source);
            mimic.setTargetPlayerUuid(target.getUUID());
            mimic.getPersistentData().putBoolean("MimicAutospawned", true);
            MimicAutospawner.copyTexture(source, mimic);
            if (level.addFreshEntity((Entity)mimic)) {
                LOGGER.info("[Spatial Audio Autospawn] Spawned {} impersonating {} near target {} at {}", (Object)mimic.getUUID(), (Object)source.getGameProfile().getName(), (Object)target.getGameProfile().getName(), (Object)feet.toShortString());
                return true;
            }
            return false;
        }
        return false;
    }

    private static void copyTexture(ServerPlayer player, mimicv3Entity mimic) {
        Property texture = player.getGameProfile().getProperties().get((Object)"textures").stream().findFirst().orElse(null);
        if (texture != null) {
            mimic.setMimickedPlayerTexture(texture.value(), texture.hasSignature() ? texture.signature() : "");
        }
    }

    private static BlockPos findSafePosition(ServerLevel level, int centerY, int x, int z) {
        int top = Math.min(level.getMaxBuildHeight() - 3, centerY + 24);
        int bottom = Math.max(level.getMinBuildHeight() + 1, centerY - 24);
        for (int y = top; y >= bottom; --y) {
            BlockPos feet = new BlockPos(x, y, z);
            if (!level.hasChunkAt(feet) || level.getBlockState(feet.below()).getCollisionShape((BlockGetter)level, feet.below()).isEmpty() || !level.getFluidState(feet).isEmpty() || !level.getFluidState(feet.above()).isEmpty() || !level.getBlockState(feet).getCollisionShape((BlockGetter)level, feet).isEmpty() || !level.getBlockState(feet.above()).getCollisionShape((BlockGetter)level, feet.above()).isEmpty()) continue;
            return feet;
        }
        return null;
    }

    private static boolean isSeenByAnyPlayer(ServerLevel level, BlockPos position, double viewDotThreshold, boolean requireObstructedSight) {
        Vec3 center = Vec3.atBottomCenterOf((Vec3i)position).add(0.0, 0.9, 0.0);
        for (ServerPlayer observer : level.players()) {
            BlockHitResult hit;
            if (!observer.isAlive() || observer.isSpectator()) continue;
            Vec3 eyes = observer.getEyePosition();
            Vec3 direction = center.subtract(eyes);
            if (direction.lengthSqr() < 1.0E-6) {
                return true;
            }
            if (!requireObstructedSight && observer.getLookAngle().normalize().dot(direction.normalize()) < viewDotThreshold || (hit = level.clip(new ClipContext(eyes, center, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, (Entity)observer))).getType() != HitResult.Type.MISS && !(hit.getLocation().distanceToSqr(center) < 0.25)) continue;
            return true;
        }
        return false;
    }

    private record IsolatedPair(ServerPlayer source, ServerPlayer target) {
    }
}
