/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.core.BlockPos
 *  net.minecraft.core.Direction
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.world.level.BlockGetter
 *  net.minecraft.world.level.block.state.BlockState
 */
package com.jim.mimic.pathing;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.PriorityQueue;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;

public final class NavigableLandScanner {
    public static final int SEARCH_RADIUS = 100;
    public static final int LARGE_SET_SIZE = 41;
    private static final int[][] HORIZONTAL_DIRECTIONS = new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
    private static final Direction[] SEARCH_DIRECTIONS = Direction.values();

    private NavigableLandScanner() {
    }

    public static Result find(ServerLevel level, BlockPos origin) {
        Result result;
        Search search = NavigableLandScanner.begin(level, origin);
        while ((result = search.advance(8192)) == null) {
        }
        return result;
    }

    public static Search begin(ServerLevel level, BlockPos origin) {
        return new Search(level, origin);
    }

    private static List<BlockPos> collectConnected(ServerLevel level, BlockPos origin, BlockPos seed, Set<BlockPos> examinedLand, int stopAt) {
        ArrayDeque<BlockPos> open = new ArrayDeque<BlockPos>();
        ArrayList<BlockPos> result = new ArrayList<BlockPos>(stopAt);
        examinedLand.add(seed.immutable());
        open.add(seed.immutable());
        while (!open.isEmpty() && result.size() < stopAt) {
            BlockPos current = (BlockPos)open.removeFirst();
            result.add(current);
            for (int[] direction : HORIZONTAL_DIRECTIONS) {
                for (int yOffset = -1; yOffset <= 1; ++yOffset) {
                    BlockPos neighbor = current.offset(direction[0], yOffset, direction[1]);
                    if (!NavigableLandScanner.insideRadius(origin, neighbor) || examinedLand.contains(neighbor) || !NavigableLandScanner.isNavigableLand(level, neighbor)) continue;
                    BlockPos saved = neighbor.immutable();
                    examinedLand.add(saved);
                    open.addLast(saved);
                }
            }
        }
        return result;
    }

    private static boolean isNavigableLand(ServerLevel level, BlockPos floor) {
        if (!level.isInWorldBounds(floor) || !level.hasChunkAt(floor)) {
            return false;
        }
        BlockState support = level.getBlockState(floor);
        if (!support.getFluidState().isEmpty() || !support.isFaceSturdy((BlockGetter)level, floor, Direction.UP)) {
            return false;
        }
        BlockPos feet = floor.above();
        BlockPos head = floor.above(2);
        return level.isInWorldBounds(head) && level.getBlockState(feet).isAir() && level.getBlockState(head).isAir();
    }

    private static boolean insideRadius(BlockPos origin, BlockPos pos) {
        return NavigableLandScanner.distanceSquared(origin, pos) <= 10000L;
    }

    private static long distanceSquared(BlockPos origin, BlockPos pos) {
        long x = pos.getX() - origin.getX();
        long y = pos.getY() - origin.getY();
        long z = pos.getZ() - origin.getZ();
        return x * x + y * y + z * z;
    }

    public static final class Search {
        private final ServerLevel level;
        private final BlockPos origin;
        private final Set<BlockPos> examinedLand = new HashSet<BlockPos>();
        private final Set<BlockPos> visitedSearchPositions = new HashSet<BlockPos>();
        private final PriorityQueue<BlockPos> frontier;
        private List<BlockPos> largest = List.of();
        private int largestDistance;
        private Result result;

        private Search(ServerLevel level, BlockPos origin) {
            this.level = level;
            this.origin = origin.immutable();
            this.frontier = new PriorityQueue((first, second) -> {
                int byDistance = Long.compare(NavigableLandScanner.distanceSquared(this.origin, first), NavigableLandScanner.distanceSquared(this.origin, second));
                if (byDistance != 0) {
                    return byDistance;
                }
                int byY = Integer.compare(first.getY(), second.getY());
                if (byY != 0) {
                    return byY;
                }
                int byX = Integer.compare(first.getX(), second.getX());
                return byX != 0 ? byX : Integer.compare(first.getZ(), second.getZ());
            });
            this.frontier.add(this.origin);
            this.visitedSearchPositions.add(this.origin);
        }

        public Result advance(int maximumPositions) {
            if (this.result != null) {
                return this.result;
            }
            int checked = 0;
            int budget = Math.max(1, maximumPositions);
            while (!this.frontier.isEmpty() && checked++ < budget) {
                BlockPos candidate = (BlockPos)this.frontier.remove();
                long candidateDistanceSquared = NavigableLandScanner.distanceSquared(this.origin, candidate);
                for (Direction direction : SEARCH_DIRECTIONS) {
                    BlockPos neighbor = candidate.relative(direction).immutable();
                    if (!NavigableLandScanner.insideRadius(this.origin, neighbor) || !this.visitedSearchPositions.add(neighbor)) continue;
                    this.frontier.add(neighbor);
                }
                if (this.examinedLand.contains(candidate) || !NavigableLandScanner.isNavigableLand(this.level, candidate)) continue;
                List<BlockPos> connected = NavigableLandScanner.collectConnected(this.level, this.origin, candidate, this.examinedLand, 41);
                int distance = (int)Math.ceil(Math.sqrt(candidateDistanceSquared));
                if (connected.size() >= 41) {
                    this.result = new Result(List.copyOf(connected), true, distance);
                    return this.result;
                }
                if (connected.size() <= this.largest.size()) continue;
                this.largest = List.copyOf(connected);
                this.largestDistance = distance;
            }
            if (this.frontier.isEmpty()) {
                this.result = new Result(this.largest, false, this.largestDistance);
            }
            return this.result;
        }
    }

    public record Result(List<BlockPos> blocks, boolean largeSetFound, int seedDistance) {
    }
}
