/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.core.BlockPos
 *  net.minecraft.core.BlockPos$MutableBlockPos
 *  net.minecraft.core.HolderLookup$Provider
 *  net.minecraft.core.Vec3i
 *  net.minecraft.core.registries.BuiltInRegistries
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.Mob
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.level.block.entity.BlockEntity
 *  net.minecraft.world.level.block.state.BlockState
 *  net.minecraft.world.level.pathfinder.Path
 *  net.minecraft.world.phys.AABB
 *  net.minecraft.world.phys.Vec3
 *  net.neoforged.fml.ModList
 *  org.apache.logging.log4j.LogManager
 *  org.apache.logging.log4j.Logger
 */
package com.jim.mimic.entity;

import com.jim.mimic.entity.mimicv3Entity;
import com.jim.mimic.pathing.navigation.MimicAmphibiousPathNavigation;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Vec3i;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.fml.ModList;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public final class MineHazards {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final ResourceLocation DYNAMITE_STICK = MineHazards.id("dynamite_stick");
    private static final ResourceLocation DRILLED_NORTH = MineHazards.id("raw_copper_drilled_north_dynamite");
    private static final ResourceLocation DRILLED_EAST = MineHazards.id("raw_copper_drilled_east_dynamite");
    private static final ResourceLocation LANDMINE = MineHazards.id("landmine");
    private static final ResourceLocation HAND_GRENADE = MineHazards.id("hand_grenade");
    private static final ResourceLocation STALKER = MineHazards.id("stalker");
    private static final ResourceLocation AMALGAMATION = MineHazards.id("amalgamation");
    private static final ResourceLocation LEECH = MineHazards.id("leech");
    private static final ResourceLocation VISION = MineHazards.id("vision");
    private static final int HORIZONTAL_SCAN_RADIUS = 16;
    private static final int VERTICAL_SCAN_RADIUS = 8;
    private static final int RESCAN_TICKS = 10;
    private static final double EXPLOSIVE_SAFE_DISTANCE = 12.0;
    private static final double LANDMINE_SAFE_DISTANCE = 2.0;
    private static final double MONSTER_SEARCH_DISTANCE = 64.0;
    private static final double MONSTER_SAFE_DISTANCE = 12.0;
    private static final double MONSTER_ESCAPE_STEP = 10.0;
    private static final double MONSTER_VERTICAL_SEARCH_DISTANCE = 32.0;
    private static final double LEECH_SAFE_DISTANCE = 2.0;
    private static final int PATH_REACHABILITY_CACHE_TICKS = 40;
    private static final double PATH_CACHE_MOVEMENT_TOLERANCE_SQR = 9.0;
    private static final float MONSTER_PATH_PROBE_RANGE = 80.0f;
    private static final int REACHABILITY_FAILURES_BEFORE_CLEAR = 3;
    private final mimicv3Entity mimic;
    private final List<Hazard> cachedHazards = new ArrayList<Hazard>();
    private final Map<UUID, ReachabilityCache> reachabilityCache = new HashMap<UUID, ReachabilityCache>();
    private int ticksUntilScan;

    public MineHazards(mimicv3Entity mimic) {
        this.mimic = mimic;
    }

    public Optional<Hazard> nearestActiveHazard(ServerLevel level) {
        if (!ModList.get().isLoaded("jimsmineshaft")) {
            return Optional.empty();
        }
        if (this.ticksUntilScan-- <= 0) {
            this.scan(level);
            this.ticksUntilScan = 10;
        }
        this.cachedHazards.removeIf(hazard -> !hazard.isStillValid(level));
        this.cachedHazards.removeIf(hazard -> MineHazards.requiresNavigablePath(hazard.registryId()) && (hazard.movingEntity() == null || !this.hasNavigablePath(level, hazard.movingEntity(), hazard.registryId())));
        return this.cachedHazards.stream().filter(hazard -> this.mimic.position().distanceToSqr(hazard.position()) < hazard.detectionDistance() * hazard.detectionDistance()).min(Comparator.comparingDouble(hazard -> this.mimic.position().distanceToSqr(hazard.position())));
    }

    private void scan(ServerLevel level) {
        this.cachedHazards.clear();
        BlockPos center = this.mimic.blockPosition();
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int x = center.getX() - 16; x <= center.getX() + 16; ++x) {
            for (int z = center.getZ() - 16; z <= center.getZ() + 16; ++z) {
                cursor.set(x, center.getY(), z);
                if (!level.hasChunkAt((BlockPos)cursor)) continue;
                for (int y = center.getY() - 8; y <= center.getY() + 8; ++y) {
                    cursor.set(x, y, z);
                    BlockState state = level.getBlockState((BlockPos)cursor);
                    ResourceLocation blockId = BuiltInRegistries.BLOCK.getKey((Object)state.getBlock());
                    if (LANDMINE.equals((Object)blockId)) {
                        this.cachedHazards.add(Hazard.block(Vec3.atBottomCenterOf((Vec3i)cursor), 2.0, 2.0, blockId));
                        continue;
                    }
                    if (!MineHazards.isDynamite(blockId) || !this.fuseIsActive(level, (BlockPos)cursor)) continue;
                    this.cachedHazards.add(Hazard.block(Vec3.atCenterOf((Vec3i)cursor), 12.0, 12.0, blockId));
                }
            }
        }
        AABB entityScan = this.mimic.getBoundingBox().inflate(16.0, 8.0, 16.0);
        for (Entity entity : level.getEntities((Entity)this.mimic, entityScan, this::isLiveGrenade)) {
            this.cachedHazards.add(Hazard.entity(entity, 12.0, 12.0, HAND_GRENADE));
        }
        AABB monterScan = this.mimic.getBoundingBox().inflate(64.0, 32.0, 64.0);
        for (Entity entity : level.getEntities((Entity)this.mimic, monterScan, this::isLiveJimsMineMonster)) {
            double detectionDistance;
            ResourceLocation entityId = BuiltInRegistries.ENTITY_TYPE.getKey((Object)entity.getType());
            double d = detectionDistance = LEECH.equals((Object)entityId) ? 2.0 : 12.0;
            if (this.mimic.position().distanceToSqr(entity.position()) >= detectionDistance * detectionDistance || MineHazards.requiresNavigablePath(entityId) && !this.hasNavigablePath(level, entity, entityId)) continue;
            double avoidanceStep = LEECH.equals((Object)entityId) ? 2.0 : 10.0;
            this.cachedHazards.add(Hazard.entity(entity, detectionDistance, avoidanceStep, entityId));
        }
        this.reachabilityCache.entrySet().removeIf(entry -> level.getGameTime() - ((ReachabilityCache)entry.getValue()).checkedAtTick() > 160L);
    }

    private boolean hasNavigablePath(ServerLevel level, Entity threat, ResourceLocation entityId) {
        boolean pathReachedThreat;
        ReachabilityCache cached = this.reachabilityCache.get(threat.getUUID());
        if (cached != null && level.getGameTime() - cached.checkedAtTick() <= 40L && cached.mimicPosition().distanceToSqr(this.mimic.position()) <= 9.0 && cached.threatPosition().distanceToSqr(threat.position()) <= 9.0) {
            return cached.reachable();
        }
        MimicAmphibiousPathNavigation probe = new MimicAmphibiousPathNavigation((Mob)this.mimic, (Level)level);
        probe.setMaxVisitedNodesMultiplier(1.0f);
        Path path = probe.createPathToEntityWithRange(threat, 1, 80.0f);
        boolean bl = pathReachedThreat = path != null && path.canReach();
        int failedChecks = pathReachedThreat ? 0 : (cached == null ? 1 : cached.failedChecks() + 1);
        boolean reachable = pathReachedThreat || cached != null && cached.reachable() && failedChecks < 3;
        this.reachabilityCache.put(threat.getUUID(), new ReachabilityCache(this.mimic.position(), threat.position(), level.getGameTime(), reachable, failedChecks));
        if (cached == null || cached.reachable() != reachable) {
            LOGGER.info("[Spatial Audio Path Debug] Entity {} connectivity changed for {} {}: reachable={}, nodes={}, endNode={}, distance={}", (Object)this.mimic.getUUID(), (Object)entityId, (Object)threat.getUUID(), (Object)reachable, (Object)(path == null ? 0 : path.getNodeCount()), (Object)(path == null || path.getEndNode() == null ? null : path.getEndNode().asBlockPos()), (Object)String.format("%.2f", Float.valueOf(this.mimic.distanceTo(threat))));
        }
        return reachable;
    }

    private boolean fuseIsActive(ServerLevel level, BlockPos position) {
        BlockEntity blockEntity = level.getBlockEntity(position);
        if (blockEntity == null) {
            return false;
        }
        try {
            CompoundTag saved = blockEntity.saveWithoutMetadata((HolderLookup.Provider)level.registryAccess());
            return saved.getInt("FuseTicks") > 0;
        }
        catch (RuntimeException ignored) {
            return false;
        }
    }

    private boolean isLiveGrenade(Entity entity) {
        return entity.isAlive() && !entity.isRemoved() && HAND_GRENADE.equals((Object)BuiltInRegistries.ENTITY_TYPE.getKey((Object)entity.getType()));
    }

    private boolean isLiveJimsMineMonster(Entity entity) {
        if (!entity.isAlive() || entity.isRemoved()) {
            return false;
        }
        ResourceLocation entityId = BuiltInRegistries.ENTITY_TYPE.getKey((Object)entity.getType());
        return STALKER.equals((Object)entityId) || AMALGAMATION.equals((Object)entityId) || LEECH.equals((Object)entityId) || VISION.equals((Object)entityId);
    }

    private static boolean isDynamite(ResourceLocation id) {
        return DYNAMITE_STICK.equals((Object)id) || DRILLED_NORTH.equals((Object)id) || DRILLED_EAST.equals((Object)id);
    }

    private static boolean requiresNavigablePath(ResourceLocation entityId) {
        return STALKER.equals((Object)entityId) || AMALGAMATION.equals((Object)entityId) || VISION.equals((Object)entityId);
    }

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath((String)"jimsmineshaft", (String)path);
    }

    public record Hazard(Entity movingEntity, Vec3 fixedPosition, double detectionDistance, double avoidanceStep, ResourceLocation registryId) {
        private static Hazard block(Vec3 position, double detectionDistance, double avoidanceStep, ResourceLocation registryId) {
            return new Hazard(null, position, detectionDistance, avoidanceStep, registryId);
        }

        private static Hazard entity(Entity entity, double detectionDistance, double avoidanceStep, ResourceLocation registryId) {
            return new Hazard(entity, null, detectionDistance, avoidanceStep, registryId);
        }

        public Vec3 position() {
            return this.movingEntity == null ? this.fixedPosition : this.movingEntity.position();
        }

        private boolean isStillValid(ServerLevel level) {
            if (this.movingEntity == null) {
                return true;
            }
            return this.movingEntity.level() == level && this.movingEntity.isAlive() && !this.movingEntity.isRemoved();
        }
    }

    private record ReachabilityCache(Vec3 mimicPosition, Vec3 threatPosition, long checkedAtTick, boolean reachable, int failedChecks) {
    }
}
