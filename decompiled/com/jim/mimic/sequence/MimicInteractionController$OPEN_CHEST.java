/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.core.BlockPos
 *  net.minecraft.core.Direction
 *  net.minecraft.core.Direction$Plane
 *  net.minecraft.core.Vec3i
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.sounds.SoundEvents
 *  net.minecraft.sounds.SoundSource
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.level.ClipContext
 *  net.minecraft.world.level.ClipContext$Block
 *  net.minecraft.world.level.ClipContext$Fluid
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.level.block.ChestBlock
 *  net.minecraft.world.level.block.state.BlockState
 *  net.minecraft.world.level.pathfinder.Path
 *  net.minecraft.world.phys.BlockHitResult
 *  net.minecraft.world.phys.HitResult$Type
 *  net.minecraft.world.phys.Vec3
 *  org.apache.logging.log4j.LogManager
 *  org.apache.logging.log4j.Logger
 */
package com.jim.mimic.sequence;

import com.jim.mimic.entity.mimicv3Entity;
import com.jim.mimic.pathing.command.MimicPathCommand;
import com.jim.mimic.sequence.MimicInteractionController;
import com.jim.mimic.sequence.SequenceWorldChecks;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public static final class MimicInteractionController.OPEN_CHEST {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final int FIRST_SEARCH_RADIUS = 60;
    private static final int NEXT_SEARCH_RADIUS = 15;
    private static final int ARRIVAL_RANGE = 2;
    private static final int MIN_OPEN_TIME = 40;
    private static final int MAX_OPEN_TIME = 120;
    private static final int MAX_TRAVEL_TIME = 900;
    private final mimicv3Entity entity;
    private final Set<BlockPos> visited = new HashSet<BlockPos>();
    private Stage stage = Stage.NONE;
    private BlockPos currentChest;
    private BlockPos searchAnchor;
    private int travelTicks;
    private int openTicks;

    public MimicInteractionController.OPEN_CHEST(mimicv3Entity entity) {
        this.entity = entity;
    }

    public boolean start() {
        Level level = this.entity.level();
        if (!(level instanceof ServerLevel)) {
            return false;
        }
        ServerLevel level2 = (ServerLevel)level;
        this.clear();
        BlockPos first = this.findReachableChest(level2, this.entity.blockPosition(), 60);
        if (first == null) {
            LOGGER.info("[Spatial Audio Sequence] Entity {} found no reachable chest within {} blocks", (Object)this.entity.getUUID(), (Object)60);
            return false;
        }
        this.beginMoving(first);
        return true;
    }

    public boolean tick() {
        ServerLevel level;
        block10: {
            block9: {
                Level level2 = this.entity.level();
                if (!(level2 instanceof ServerLevel)) break block9;
                level = (ServerLevel)level2;
                if (this.currentChest != null) break block10;
            }
            return false;
        }
        if (!this.isChest(level, this.currentChest)) {
            this.visited.add(this.currentChest.immutable());
            return this.moveToNext(level);
        }
        return switch (this.stage.ordinal()) {
            default -> throw new MatchException(null, null);
            case 1 -> this.tickMoving(level);
            case 2 -> this.tickOpen(level);
            case 0 -> false;
        };
    }

    public void clear() {
        Level level = this.entity.level();
        if (level instanceof ServerLevel) {
            ServerLevel level2 = (ServerLevel)level;
            if (this.currentChest != null && this.isChest(level2, this.currentChest)) {
                this.setOpen(level2, this.currentChest, false);
            }
        }
        this.stage = Stage.NONE;
        this.searchAnchor = null;
        this.currentChest = null;
        this.visited.clear();
        this.openTicks = 0;
        this.travelTicks = 0;
    }

    private void beginMoving(BlockPos chest) {
        this.currentChest = chest.immutable();
        this.stage = Stage.MOVING;
        this.openTicks = 0;
        this.travelTicks = 0;
        this.entity.getMimicLookController().stopLooking();
        this.entity.getMimicPathController().setCommand(MimicPathCommand.goNear(this.currentChest, 2, 1.0));
        LOGGER.info("[Spatial Audio Sequence] Entity {} walking toward chest at {}", (Object)this.entity.getUUID(), (Object)this.currentChest);
    }

    private boolean tickMoving(ServerLevel level) {
        ++this.travelTicks;
        if (this.inRange() && this.canSee(this.currentChest)) {
            this.beginOpening(level);
            return true;
        }
        if (this.inRange() && !this.canSee(this.currentChest)) {
            LOGGER.info("[Spatial Audio Sequence] Entity {} cannot see obstructed chest at {}; skipping it", (Object)this.entity.getUUID(), (Object)this.currentChest);
            this.visited.add(this.currentChest.immutable());
            return this.moveToNext(level);
        }
        if (this.travelTicks >= 900) {
            LOGGER.info("[Spatial Audio Sequence] Entity {} timed out while walking to chest at {}", (Object)this.entity.getUUID(), (Object)this.currentChest);
            this.visited.add(this.currentChest.immutable());
            return this.moveToNext(level);
        }
        return true;
    }

    private void beginOpening(ServerLevel level) {
        this.stage = Stage.OPENING;
        this.openTicks = 40 + this.entity.getRandom().nextInt(81);
        this.entity.getMimicPathController().stop();
        this.entity.getNavigation().stop();
        this.entity.setDeltaMovement(0.0, this.entity.getDeltaMovement().y, 0.0);
        this.entity.getMimicLookController().lookAtBlock(this.currentChest, this.openTicks + 10);
        this.setOpen(level, this.currentChest, true);
        this.visited.add(this.currentChest.immutable());
        if (this.searchAnchor == null) {
            this.searchAnchor = this.currentChest.immutable();
        }
        LOGGER.info("[Spatial Audio Sequence] Entity {} opened chest at {} for {} ticks", (Object)this.entity.getUUID(), (Object)this.currentChest, (Object)this.openTicks);
    }

    private boolean tickOpen(ServerLevel level) {
        if (this.openTicks-- > 0) {
            return true;
        }
        BlockPos closed = this.currentChest.immutable();
        this.setOpen(level, closed, false);
        LOGGER.info("[Spatial Audio Sequence] Entity {} closed chest at {}", (Object)this.entity.getUUID(), (Object)closed);
        return this.moveToNext(level);
    }

    private boolean moveToNext(ServerLevel level) {
        if (this.currentChest != null && this.isChest(level, this.currentChest)) {
            this.setOpen(level, this.currentChest, false);
        }
        if (this.searchAnchor == null) {
            return this.finish();
        }
        BlockPos next = this.findReachableChest(level, this.searchAnchor, 15);
        if (next == null) {
            return this.finish();
        }
        this.beginMoving(next);
        return true;
    }

    private boolean finish() {
        LOGGER.info("[Spatial Audio Sequence] Entity {} completed chest-search sequence after visiting {} chests", (Object)this.entity.getUUID(), (Object)this.visited.size());
        this.entity.getMimicPathController().stop();
        this.entity.getNavigation().stop();
        this.entity.getMimicLookController().stopLooking();
        this.clear();
        return false;
    }

    private BlockPos findReachableChest(ServerLevel level, BlockPos center, int radius) {
        ArrayList<BlockPos> candidates = new ArrayList<BlockPos>();
        int vertical = Math.min(12, radius);
        for (BlockPos pos2 : BlockPos.betweenClosed((BlockPos)center.offset(-radius, -vertical, -radius), (BlockPos)center.offset(radius, vertical, radius))) {
            BlockPos immutable;
            if (pos2.distSqr((Vec3i)center) > (double)(radius * radius) || !this.isChest(level, pos2) || this.visited.contains(immutable = pos2.immutable())) continue;
            candidates.add(immutable);
        }
        candidates.sort(Comparator.comparingDouble(pos -> this.entity.distanceToSqr(Vec3.atCenterOf((Vec3i)pos))));
        for (BlockPos chest : candidates) {
            if (!this.canReach(level, chest, radius)) continue;
            return chest;
        }
        return null;
    }

    private boolean canReach(ServerLevel level, BlockPos chest, int searchRadius) {
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            Path path;
            BlockPos standing = SequenceWorldChecks.findStandingPosition(level, chest.relative(direction));
            if (standing == null || (path = MimicInteractionController.createBoundedPath(this.entity, standing, (float)searchRadius + 8.0f)) == null || !path.canReach()) continue;
            return true;
        }
        return false;
    }

    private boolean inRange() {
        if (this.currentChest == null) {
            return false;
        }
        double allowed = 2.75;
        double horizontal = this.entity.distanceToSqr((double)this.currentChest.getX() + 0.5, this.entity.getY(), (double)this.currentChest.getZ() + 0.5);
        return horizontal <= allowed * allowed && Math.abs(this.entity.getY() - (double)this.currentChest.getY()) <= 2.0;
    }

    private boolean canSee(BlockPos pos) {
        BlockHitResult result = this.entity.level().clip(new ClipContext(this.entity.getEyePosition(), Vec3.atCenterOf((Vec3i)pos), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, (Entity)this.entity));
        return result.getType() == HitResult.Type.MISS || result.getBlockPos().equals((Object)pos);
    }

    private boolean isChest(ServerLevel level, BlockPos pos) {
        return level.getBlockState(pos).getBlock() instanceof ChestBlock;
    }

    private void setOpen(ServerLevel level, BlockPos pos, boolean open) {
        BlockState state = level.getBlockState(pos);
        if (!(state.getBlock() instanceof ChestBlock)) {
            return;
        }
        level.blockEvent(pos, state.getBlock(), 1, open ? 1 : 0);
        level.playSound(null, pos, open ? SoundEvents.CHEST_OPEN : SoundEvents.CHEST_CLOSE, SoundSource.BLOCKS, 0.5f, 0.9f + this.entity.getRandom().nextFloat() * 0.1f);
    }

    private static enum Stage {
        NONE,
        MOVING,
        OPENING;

    }
}
