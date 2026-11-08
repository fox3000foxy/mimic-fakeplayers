/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.authlib.properties.Property
 *  net.minecraft.core.BlockPos
 *  net.minecraft.core.registries.BuiltInRegistries
 *  net.minecraft.resources.ResourceKey
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.server.MinecraftServer
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.util.RandomSource
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.EntityType
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.level.BlockGetter
 *  net.minecraft.world.level.GameType
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.phys.AABB
 *  net.minecraft.world.phys.Vec3
 */
package com.jim.mimic.compat;

import com.jim.mimic.compat.JimsMineSpawnRules;
import com.jim.mimic.entity.MrBugTentaclesEntity;
import com.jim.mimic.entity.mimicv3Entity;
import com.jim.mimic.init.mimicModEntities;
import com.jim.mimic.mimicMod;
import com.jim.mimic.setup.MimicSetupStore;
import com.mojang.authlib.properties.Property;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class PlayerKidnapping {
    private static final int TALKING_TIME = 600;
    private static final double TALKING_RANGE_SQR = 324.0;
    private static final double ELEVATOR_RANGE_SQR = 2500.0;
    private static final int FIRST_MIN = 3600;
    private static final int FIRST_MAX = 9600;
    private static final int SECOND_MIN = 4800;
    private static final int SECOND_MAX = 14400;
    private static final int VISIBILITY_WINDOW = 380;
    private static final double VIEW_DOT = Math.cos(Math.toRadians(95.0));
    private static final ResourceLocation ELEVATOR_ID = ResourceLocation.fromNamespaceAndPath((String)"jimsmineshaft", (String)"elevator");
    private static final int[][] START_AREAS = new int[][]{{-7, 8, 5, 46}, {-3, 7, 3, 57}, {-7, 7, 7, 16}, {-7, 5, 50, 19}, {-7, 7, 4, 39}};
    private static final Map<ResourceKey<Level>, LevelRun> LEVELS = new HashMap<ResourceKey<Level>, LevelRun>();
    private static final Map<UUID, NearbyTime> NEARBY = new HashMap<UUID, NearbyTime>();
    private static final Map<UUID, ArrayDeque<Long>> AUDIO = new HashMap<UUID, ArrayDeque<Long>>();
    private static MinecraftServer activeServer;

    private PlayerKidnapping() {
    }

    public static void resetForNewRound(MinecraftServer server) {
        activeServer = server;
        LEVELS.clear();
        NEARBY.clear();
        AUDIO.clear();
        mimicMod.LOGGER.info("[MIMIC MOD]: Player kidnapping state reset for the new round.");
    }

    public static void noteAudioClip(UUID playerId, MinecraftServer server) {
        if (playerId == null || server == null) {
            return;
        }
        PlayerKidnapping.useServer(server);
        long now = server.getTickCount();
        ArrayDeque clips = AUDIO.computeIfAbsent(playerId, unused -> new ArrayDeque());
        clips.addLast(now);
        PlayerKidnapping.pruneClips(clips, now - 600L);
    }

    public static void tick(MinecraftServer server) {
        if (server == null) {
            return;
        }
        PlayerKidnapping.useServer(server);
        long now = server.getTickCount();
        if (!MimicSetupStore.getSpawnMode().usesJimsMine()) {
            return;
        }
        int survivalOnServer = (int)server.getPlayerList().getPlayers().stream().filter(PlayerKidnapping::isSurvivalPlayer).count();
        HashSet<UUID> checkedNearby = new HashSet<UUID>();
        for (ServerLevel level : server.getAllLevels()) {
            LevelRun run;
            int levelNumber = JimsMineSpawnRules.levelNumber(level);
            if (levelNumber < 1 || levelNumber > 5) continue;
            List<ServerPlayer> survival = level.players().stream().filter(PlayerKidnapping::isSurvivalPlayer).toList();
            if (!survival.isEmpty()) {
                LEVELS.computeIfAbsent((ResourceKey<Level>)level.dimension(), unused -> new LevelRun(now, level.getRandom()));
            }
            PlayerKidnapping.updateNearby((ResourceKey<Level>)level.dimension(), survival, checkedNearby, now);
            if (survivalOnServer < 2 || survival.size() < 2 || (run = LEVELS.get(level.dimension())) == null || !run.enabled || !run.hasPendingKidnapping() && now % 20L != 0L) continue;
            PlayerKidnapping.tryNaturalKidnapping(server, level, survival, run, now, survivalOnServer);
        }
        NEARBY.entrySet().removeIf(entry -> !checkedNearby.contains(entry.getKey()));
        AUDIO.values().forEach(clips -> PlayerKidnapping.pruneClips(clips, now - 600L));
        AUDIO.entrySet().removeIf(entry -> ((ArrayDeque)entry.getValue()).isEmpty());
    }

    public static Result forceKidnap(ServerPlayer player) {
        if (player == null || player.getServer() == null) {
            return Result.failure("Player is not available.");
        }
        if (!MimicSetupStore.getSpawnMode().usesJimsMine()) {
            return Result.failure("Player kidnapping is only available in Jims Mine mode.");
        }
        int levelNumber = JimsMineSpawnRules.levelNumber(player.serverLevel());
        if (levelNumber < 1 || levelNumber > 5) {
            return Result.failure("The player must be in Jims Mine level 1 through 5.");
        }
        if (!PlayerKidnapping.isSurvivalPlayer(player)) {
            return Result.failure("The player must be alive and in survival mode.");
        }
        if (PlayerKidnapping.hasLivingMimicFor(player.getServer(), player.getUUID())) {
            return Result.failure("A living mimic of " + player.getGameProfile().getName() + " already exists.");
        }
        ServerPlayer friend = player.serverLevel().players().stream().filter(other -> other != player && PlayerKidnapping.isSurvivalPlayer(other)).min((a, b) -> Double.compare(player.distanceToSqr((Entity)a), player.distanceToSqr((Entity)b))).orElse(player);
        BlockPos destination = PlayerKidnapping.findStartPosition(player.serverLevel(), player, levelNumber);
        if (destination == null) {
            return Result.failure("No safe mine-start position was found for that player.");
        }
        return PlayerKidnapping.replacePlayer(player, friend, destination, true) ? Result.success("Kidnapped " + player.getGameProfile().getName() + " and spawned their mimic.") : Result.failure("The mimic could not be spawned at the player's position.");
    }

    private static void tryNaturalKidnapping(MinecraftServer server, ServerLevel level, List<ServerPlayer> survival, LevelRun run, long now, int survivalOnServer) {
        int maxEvents;
        int n = maxEvents = survivalOnServer > 3 ? 2 : 1;
        if (run.completed >= maxEvents) {
            return;
        }
        long elapsed = now - run.startedAt;
        if (elapsed < 3600L) {
            return;
        }
        if (run.hasPendingKidnapping()) {
            PlayerKidnapping.tickVisibilityWindow(server, level, survival, run, now, maxEvents, elapsed);
            return;
        }
        int eventIndex = run.completed;
        if (eventIndex == 0) {
            if (elapsed < (long)run.firstDue) {
                return;
            }
            if (elapsed > 9600L) {
                if (!run.firstExpired) {
                    run.firstExpired = true;
                    mimicMod.LOGGER.info("[MIMIC MOD]: Player kidnapping window expired in {} without an eligible player.", (Object)level.dimension().location());
                }
                return;
            }
        } else {
            if (elapsed < (long)run.secondDue) {
                return;
            }
            if (elapsed > 14400L) {
                if (!run.secondExpired) {
                    run.secondExpired = true;
                    mimicMod.LOGGER.info("[MIMIC MOD]: Second player kidnapping window expired in {}.", (Object)level.dimension().location());
                }
                return;
            }
        }
        ArrayList<Candidate> candidates = new ArrayList<Candidate>();
        for (ServerPlayer player : survival) {
            ServerPlayer friend;
            if (run.kidnappedPlayers.contains(player.getUUID()) || !PlayerKidnapping.hasTalkedLongEnough(player, now) || PlayerKidnapping.hasLivingMimicFor(server, player.getUUID()) || (friend = PlayerKidnapping.nearestFriendWithinRange(player, survival)) == null || !PlayerKidnapping.isFarEnoughFromElevator(level, player)) continue;
            candidates.add(new Candidate(player, friend));
        }
        if (candidates.isEmpty()) {
            return;
        }
        Candidate choice = (Candidate)candidates.get(level.getRandom().nextInt(candidates.size()));
        run.beginVisibilityWindow(choice.player.getUUID(), choice.friend.getUUID(), now);
        mimicMod.LOGGER.info("[MIMIC MOD]: Player kidnapping selected {} in {}; waiting up to 19 seconds for every player to look away.", (Object)choice.player.getGameProfile().getName(), (Object)level.dimension().location());
    }

    private static void tickVisibilityWindow(MinecraftServer server, ServerLevel level, List<ServerPlayer> survival, LevelRun run, long now, int maxEvents, long elapsed) {
        ServerPlayer player = server.getPlayerList().getPlayer(run.pendingPlayer);
        if (player == null || player.serverLevel() != level || !PlayerKidnapping.isSurvivalPlayer(player) || PlayerKidnapping.hasLivingMimicFor(server, player.getUUID())) {
            mimicMod.LOGGER.info("[MIMIC MOD]: Player kidnapping visibility window cancelled because its selected player is no longer eligible.");
            run.clearVisibilityWindow();
            return;
        }
        if (now > run.pendingUntil) {
            mimicMod.LOGGER.info("[MIMIC MOD]: Player kidnapping visibility window expired for {}; somebody kept watching them.", (Object)player.getGameProfile().getName());
            run.clearVisibilityWindow();
            return;
        }
        ServerPlayer friend = server.getPlayerList().getPlayer(run.pendingFriend);
        if (friend == null || friend.serverLevel() != level || !PlayerKidnapping.isSurvivalPlayer(friend)) {
            friend = PlayerKidnapping.nearestFriendWithinRange(player, survival);
        }
        if (friend == null) {
            return;
        }
        int levelNumber = JimsMineSpawnRules.levelNumber(level);
        BlockPos destination = PlayerKidnapping.findStartPosition(level, player, levelNumber);
        if (destination == null || !PlayerKidnapping.replacePlayer(player, friend, destination, false)) {
            return;
        }
        ++run.completed;
        run.kidnappedPlayers.add(player.getUUID());
        run.clearVisibilityWindow();
        NEARBY.remove(player.getUUID());
        mimicMod.LOGGER.info("[MIMIC MOD]: Player kidnapping {} of {} completed in {} for {} after {} seconds when nobody was looking.", (Object)run.completed, (Object)maxEvents, (Object)level.dimension().location(), (Object)player.getGameProfile().getName(), (Object)(elapsed / 20L));
    }

    private static boolean isBeingWatched(ServerLevel level, ServerPlayer player) {
        Vec3 target = player.getBoundingBox().getCenter();
        for (ServerPlayer observer : level.players()) {
            double dot;
            if (observer == player || !observer.isAlive() || observer.isRemoved() || !observer.hasLineOfSight((Entity)player)) continue;
            Vec3 towardPlayer = target.subtract(observer.getEyePosition());
            Vec3 look = observer.getLookAngle();
            double towardLength = Math.sqrt(towardPlayer.x * towardPlayer.x + towardPlayer.z * towardPlayer.z);
            double lookLength = Math.sqrt(look.x * look.x + look.z * look.z);
            if (towardLength < 0.001) {
                return true;
            }
            if (lookLength < 0.001 || !((dot = (towardPlayer.x * look.x + towardPlayer.z * look.z) / (towardLength * lookLength)) >= VIEW_DOT)) continue;
            return true;
        }
        return false;
    }

    private static boolean replacePlayer(ServerPlayer player, ServerPlayer target, BlockPos destination, boolean forced) {
        MinecraftServer server = player.getServer();
        if (server == null || PlayerKidnapping.hasLivingMimicFor(server, player.getUUID())) {
            return false;
        }
        ServerLevel level = player.serverLevel();
        double oldX = player.getX();
        double oldY = player.getY();
        double oldZ = player.getZ();
        float oldYaw = player.getYRot();
        float oldPitch = player.getXRot();
        mimicv3Entity mimic = (mimicv3Entity)((EntityType)mimicModEntities.mimicV_3.get()).create((Level)level);
        if (mimic == null) {
            return false;
        }
        mimic.moveTo(oldX, oldY, oldZ, oldYaw, oldPitch);
        mimic.setMimickedPlayerIdentity(player.getUUID(), player.getGameProfile().getName());
        mimic.copyInventoryAndEquipmentFrom((Player)player);
        mimic.setTargetPlayerUuid(target.getUUID());
        mimic.getPersistentData().putBoolean("MimicPlayerKidnapping", true);
        PlayerKidnapping.copyTexture(player, mimic);
        double destinationX = (double)destination.getX() + 0.5;
        double destinationZ = (double)destination.getZ() + 0.5;
        player.teleportTo(level, destinationX, (double)destination.getY(), destinationZ, Set.of(), player.getYRot(), player.getXRot());
        player.setDeltaMovement(Vec3.ZERO);
        player.fallDistance = 0.0f;
        if (!level.noCollision((Entity)mimic, mimic.getBoundingBox()) || !level.addFreshEntity((Entity)mimic)) {
            player.teleportTo(level, oldX, oldY, oldZ, Set.of(), oldYaw, oldPitch);
            player.setDeltaMovement(Vec3.ZERO);
            return false;
        }
        mimic.getMasterSequenceController().startKidnappingHuntTimer(target);
        PlayerKidnapping.beginArrivalEffect(player);
        mimicMod.LOGGER.info("[MIMIC MOD]: {}player kidnapping replaced {} with mimic {} at ({}, {}, {}); player moved to {}.", (Object)(forced ? "Forced " : ""), (Object)player.getGameProfile().getName(), (Object)mimic.getUUID(), (Object)String.format(Locale.ROOT, "%.1f", oldX), (Object)String.format(Locale.ROOT, "%.1f", oldY), (Object)String.format(Locale.ROOT, "%.1f", oldZ), (Object)destination.toShortString());
        return true;
    }

    private static boolean hasLivingMimicFor(MinecraftServer server, UUID playerId) {
        String playerUuid = playerId.toString();
        for (ServerLevel level : server.getAllLevels()) {
            for (Entity entity : level.getAllEntities()) {
                mimicv3Entity mimic;
                if (!(entity instanceof mimicv3Entity) || !(mimic = (mimicv3Entity)entity).isAlive() || mimic.isRemoved() || !playerUuid.equals(mimic.getMimickedPlayerUuidString())) continue;
                return true;
            }
        }
        return false;
    }

    private static void beginArrivalEffect(ServerPlayer player) {
        MinecraftServer server = player.getServer();
        if (server == null) {
            return;
        }
        MrBugTentaclesEntity effect = (MrBugTentaclesEntity)((EntityType)mimicModEntities.MRBUG_TENTACLES.get()).create((Level)player.serverLevel());
        if (effect == null) {
            return;
        }
        effect.placeEffect(player.getX(), player.getY(), player.getZ(), player.getYRot());
        if (!player.serverLevel().addFreshEntity((Entity)effect)) {
            mimicMod.LOGGER.warn("[MIMIC MOD]: Could not spawn the kidnapping tentacle effect for {}.", (Object)player.getGameProfile().getName());
        }
    }

    private static void updateNearby(ResourceKey<Level> dimension, List<ServerPlayer> players, Set<UUID> checked, long now) {
        for (ServerPlayer player : players) {
            checked.add(player.getUUID());
            boolean nearFriend = players.stream().anyMatch(other -> other != player && player.distanceToSqr((Entity)other) <= 324.0);
            NearbyTime existing = NEARBY.get(player.getUUID());
            if (!nearFriend) {
                NEARBY.remove(player.getUUID());
                continue;
            }
            if (existing != null && existing.dimension.equals(dimension)) continue;
            NEARBY.put(player.getUUID(), new NearbyTime(dimension, now));
        }
    }

    private static boolean hasTalkedLongEnough(ServerPlayer player, long now) {
        NearbyTime nearby = NEARBY.get(player.getUUID());
        if (nearby == null || !nearby.dimension.equals((Object)player.level().dimension()) || now - nearby.since < 600L) {
            return false;
        }
        ArrayDeque<Long> clips = AUDIO.get(player.getUUID());
        if (clips == null) {
            return false;
        }
        long oldestAllowed = Math.max(nearby.since, now - 600L);
        int count = 0;
        for (long recordedAt : clips) {
            if (recordedAt < oldestAllowed || ++count < 2) continue;
            return true;
        }
        return false;
    }

    private static ServerPlayer nearestFriendWithinRange(ServerPlayer player, List<ServerPlayer> players) {
        return players.stream().filter(other -> other != player && player.distanceToSqr((Entity)other) <= 324.0).min((a, b) -> Double.compare(player.distanceToSqr((Entity)a), player.distanceToSqr((Entity)b))).orElse(null);
    }

    private static boolean isFarEnoughFromElevator(ServerLevel level, ServerPlayer player) {
        boolean foundElevator = false;
        for (Entity entity : level.getAllEntities()) {
            ResourceLocation id = BuiltInRegistries.ENTITY_TYPE.getKey((Object)entity.getType());
            if (!ELEVATOR_ID.equals((Object)id) || entity.isRemoved()) continue;
            foundElevator = true;
            if (!(entity.distanceToSqr((Entity)player) <= 2500.0)) continue;
            return false;
        }
        return foundElevator;
    }

    private static BlockPos findStartPosition(ServerLevel level, ServerPlayer player, int levelNumber) {
        int[] area = START_AREAS[levelNumber - 1];
        int width = area[2] - area[0] + 1;
        int depth = area[3] - area[1] + 1;
        RandomSource random = level.getRandom();
        int total = width * depth;
        int offset = random.nextInt(total);
        for (int index = 0; index < total; ++index) {
            int spot = (offset + index) % total;
            BlockPos feet = new BlockPos(area[0] + spot % width, 217, area[1] + spot / width);
            if (!PlayerKidnapping.canStandAt(level, player, feet)) continue;
            return feet;
        }
        return null;
    }

    private static boolean canStandAt(ServerLevel level, ServerPlayer player, BlockPos feet) {
        if (!level.hasChunkAt(feet) || !level.getWorldBorder().isWithinBounds(feet)) {
            return false;
        }
        if (level.getBlockState(feet.below()).getCollisionShape((BlockGetter)level, feet.below()).isEmpty()) {
            return false;
        }
        if (!level.getBlockState(feet).getCollisionShape((BlockGetter)level, feet).isEmpty() || !level.getBlockState(feet.above()).getCollisionShape((BlockGetter)level, feet.above()).isEmpty()) {
            return false;
        }
        if (!level.getFluidState(feet).isEmpty() || !level.getFluidState(feet.above()).isEmpty()) {
            return false;
        }
        AABB moved = player.getBoundingBox().move((double)feet.getX() + 0.5 - player.getX(), (double)feet.getY() - player.getY(), (double)feet.getZ() + 0.5 - player.getZ());
        return level.noCollision((Entity)player, moved);
    }

    private static void copyTexture(ServerPlayer player, mimicv3Entity mimic) {
        Property texture = player.getGameProfile().getProperties().get((Object)"textures").stream().findFirst().orElse(null);
        if (texture != null) {
            mimic.setMimickedPlayerTexture(texture.value(), texture.hasSignature() ? texture.signature() : "");
        }
    }

    private static boolean isSurvivalPlayer(ServerPlayer player) {
        return player != null && player.isAlive() && !player.isSpectator() && player.gameMode.getGameModeForPlayer() == GameType.SURVIVAL;
    }

    private static void pruneClips(ArrayDeque<Long> clips, long cutoff) {
        while (!clips.isEmpty() && clips.peekFirst() < cutoff) {
            clips.removeFirst();
        }
    }

    private static void useServer(MinecraftServer server) {
        if (activeServer == server) {
            return;
        }
        activeServer = server;
        LEVELS.clear();
        NEARBY.clear();
        AUDIO.clear();
    }

    private static final class LevelRun {
        private final long startedAt;
        private final boolean enabled;
        private final int firstDue;
        private final int secondDue;
        private final Set<UUID> kidnappedPlayers = new HashSet<UUID>();
        private int completed;
        private boolean firstExpired;
        private boolean secondExpired;
        private UUID pendingPlayer;
        private UUID pendingFriend;
        private long pendingUntil;

        private LevelRun(long startedAt, RandomSource random) {
            this.startedAt = startedAt;
            this.enabled = random.nextFloat() < 0.75f;
            this.firstDue = LevelRun.randomBetween(random, 3600, 9600);
            this.secondDue = LevelRun.randomBetween(random, 4800, 14400);
            mimicMod.LOGGER.info("[MIMIC MOD]: Player kidnapping level roll: enabled={}, first={}s, second={}s.", (Object)this.enabled, (Object)(this.firstDue / 20), (Object)(this.secondDue / 20));
        }

        private static int randomBetween(RandomSource random, int minimum, int maximum) {
            return minimum + random.nextInt(maximum - minimum + 1);
        }

        private boolean hasPendingKidnapping() {
            return this.pendingPlayer != null;
        }

        private void beginVisibilityWindow(UUID player, UUID friend, long now) {
            this.pendingPlayer = player;
            this.pendingFriend = friend;
            this.pendingUntil = now + 380L;
        }

        private void clearVisibilityWindow() {
            this.pendingPlayer = null;
            this.pendingFriend = null;
            this.pendingUntil = 0L;
        }
    }

    public record Result(boolean success, String message) {
        public static Result success(String message) {
            return new Result(true, message);
        }

        public static Result failure(String message) {
            return new Result(false, message);
        }
    }

    private record Candidate(ServerPlayer player, ServerPlayer friend) {
    }

    private record NearbyTime(ResourceKey<Level> dimension, long since) {
    }
}
