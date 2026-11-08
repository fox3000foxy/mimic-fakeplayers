/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.core.BlockPos
 *  net.minecraft.util.Mth
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.Mob
 *  net.minecraft.world.entity.ai.navigation.AmphibiousPathNavigation
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.level.pathfinder.AmphibiousNodeEvaluator
 *  net.minecraft.world.level.pathfinder.NodeEvaluator
 *  net.minecraft.world.level.pathfinder.Path
 *  net.minecraft.world.level.pathfinder.PathFinder
 *  net.minecraft.world.level.pathfinder.PathType
 *  org.apache.logging.log4j.LogManager
 *  org.apache.logging.log4j.Logger
 */
package com.jim.mimic.pathing.navigation;

import com.jim.mimic.setup.MimicSetupStore;
import java.util.Set;
import java.util.stream.Collectors;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.navigation.AmphibiousPathNavigation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.pathfinder.AmphibiousNodeEvaluator;
import net.minecraft.world.level.pathfinder.NodeEvaluator;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.level.pathfinder.PathFinder;
import net.minecraft.world.level.pathfinder.PathType;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public final class MimicAmphibiousPathNavigation
extends AmphibiousPathNavigation {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final float WATER_FALLBACK_MALUS = 32.0f;
    private static final int JIMS_MINE_MIN_TARGET_Y = 200;
    private static final int JIMS_MINE_MAX_TARGET_Y = 235;

    public MimicAmphibiousPathNavigation(Mob mob, Level level) {
        super(mob, level);
    }

    public Path createPathToEntityWithRange(Entity target, int accuracy, float followRange) {
        return this.createPath(Set.of(target.blockPosition()), 16, true, accuracy, followRange);
    }

    public Path createPathToBlockWithRange(BlockPos target, int accuracy, float followRange) {
        return this.createPath(Set.of(target), 8, false, accuracy, followRange);
    }

    protected PathFinder createPathFinder(int maxVisitedNodes) {
        AmphibiousNodeEvaluator evaluator = new AmphibiousNodeEvaluator(false);
        evaluator.setCanPassDoors(true);
        evaluator.setCanOpenDoors(true);
        this.nodeEvaluator = evaluator;
        return new PathFinder((NodeEvaluator)evaluator, maxVisitedNodes);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    protected Path createPath(Set<BlockPos> targets, int regionOffset, boolean offsetUpward, int accuracy, float followRange) {
        if (MimicSetupStore.getSpawnMode().usesJimsMine()) {
            targets = targets.stream().map(target -> new BlockPos(target.getX(), Mth.clamp((int)target.getY(), (int)200, (int)235), target.getZ())).collect(Collectors.toSet());
        }
        float configuredWaterMalus = this.mob.getPathfindingMalus(PathType.WATER);
        this.mob.setPathfindingMalus(PathType.WATER, -1.0f);
        Path dryPath = super.createPath(targets, regionOffset, offsetUpward, accuracy, followRange);
        if (dryPath == null || !dryPath.canReach()) {
            long unloadedTargets = targets.stream().filter(target -> !this.level.hasChunkAt(target)).count();
            LOGGER.debug("[Spatial Audio Path Debug] Entity {} dry-route search incomplete: targets={}, followRange={}, path={}, canReach={}, nodes={}, unloadedTargets={}; tryingWaterFallback={}", (Object)this.mob.getUUID(), targets, (Object)Float.valueOf(followRange), (Object)(dryPath == null ? "null" : dryPath.getTarget()), (Object)(dryPath != null && dryPath.canReach() ? 1 : 0), (Object)(dryPath == null ? 0 : dryPath.getNodeCount()), (Object)unloadedTargets, (Object)(configuredWaterMalus >= 0.0f ? 1 : 0));
        }
        if (configuredWaterMalus < 0.0f || dryPath != null && dryPath.canReach()) {
            this.mob.setPathfindingMalus(PathType.WATER, configuredWaterMalus);
            return dryPath;
        }
        this.mob.setPathfindingMalus(PathType.WATER, 32.0f);
        try {
            Path fallbackPath = super.createPath(targets, regionOffset, offsetUpward, accuracy, followRange);
            if (fallbackPath == null || !fallbackPath.canReach()) {
                LOGGER.debug("[Spatial Audio Path Debug] Entity {} water-fallback route incomplete: targets={}, followRange={}, path={}, canReach={}, nodes={}", (Object)this.mob.getUUID(), targets, (Object)Float.valueOf(followRange), (Object)(fallbackPath == null ? "null" : fallbackPath.getTarget()), (Object)(fallbackPath != null && fallbackPath.canReach() ? 1 : 0), (Object)(fallbackPath == null ? 0 : fallbackPath.getNodeCount()));
            }
            Path path = fallbackPath;
            return path;
        }
        finally {
            this.mob.setPathfindingMalus(PathType.WATER, configuredWaterMalus);
        }
    }
}
