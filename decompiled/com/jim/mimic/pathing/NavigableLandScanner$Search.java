/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.core.BlockPos
 *  net.minecraft.core.Direction
 *  net.minecraft.server.level.ServerLevel
 */
package com.jim.mimic.pathing;

import com.jim.mimic.pathing.NavigableLandScanner;
import java.util.HashSet;
import java.util.List;
import java.util.PriorityQueue;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;

public static final class NavigableLandScanner.Search {
    private final ServerLevel level;
    private final BlockPos origin;
    private final Set<BlockPos> examinedLand = new HashSet<BlockPos>();
    private final Set<BlockPos> visitedSearchPositions = new HashSet<BlockPos>();
    private final PriorityQueue<BlockPos> frontier;
    private List<BlockPos> largest = List.of();
    private int largestDistance;
    private NavigableLandScanner.Result result;

    private NavigableLandScanner.Search(ServerLevel level, BlockPos origin) {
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

    public NavigableLandScanner.Result advance(int maximumPositions) {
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
                this.result = new NavigableLandScanner.Result(List.copyOf(connected), true, distance);
                return this.result;
            }
            if (connected.size() <= this.largest.size()) continue;
            this.largest = List.copyOf(connected);
            this.largestDistance = distance;
        }
        if (this.frontier.isEmpty()) {
            this.result = new NavigableLandScanner.Result(this.largest, false, this.largestDistance);
        }
        return this.result;
    }
}
