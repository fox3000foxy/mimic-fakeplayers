/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.core.BlockPos
 *  net.minecraft.core.Direction
 *  net.minecraft.core.Direction$Plane
 *  net.minecraft.core.Vec3i
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.tags.BlockTags
 *  net.minecraft.tags.FluidTags
 *  net.minecraft.tags.ItemTags
 *  net.minecraft.util.Mth
 *  net.minecraft.world.InteractionHand
 *  net.minecraft.world.effect.MobEffectUtil
 *  net.minecraft.world.effect.MobEffects
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.EquipmentSlot
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.entity.ai.attributes.Attributes
 *  net.minecraft.world.entity.item.ItemEntity
 *  net.minecraft.world.item.BlockItem
 *  net.minecraft.world.item.Item
 *  net.minecraft.world.item.ItemStack
 *  net.minecraft.world.level.BlockGetter
 *  net.minecraft.world.level.ClipContext
 *  net.minecraft.world.level.ClipContext$Block
 *  net.minecraft.world.level.ClipContext$Fluid
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.level.block.state.BlockState
 *  net.minecraft.world.level.pathfinder.Path
 *  net.minecraft.world.phys.AABB
 *  net.minecraft.world.phys.BlockHitResult
 *  net.minecraft.world.phys.HitResult$Type
 *  net.minecraft.world.phys.Vec3
 *  org.apache.logging.log4j.LogManager
 *  org.apache.logging.log4j.Logger
 */
package com.jim.mimic.sequence;

import com.jim.mimic.entity.mimicv3Entity;
import com.jim.mimic.sequence.MimicInteractionController;
import com.jim.mimic.sequence.SequenceWorldChecks;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectUtil;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

private static final class MimicInteractionController.MineTree {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final int SEARCH_RADIUS = 40;
    private static final int VERTICAL_RADIUS = 24;
    private static final int MAX_LOGS = 6;
    private static final int MAX_TIME = 1800;
    private static final double LOG_REACH = 4.5;
    private static final int MIN_LEAF_TIME = 8;
    private static final int MAX_LEAF_TIME = 14;
    private static final int POSITION_RADIUS = 3;
    private static final int POSITION_VERTICAL_RADIUS = 2;
    private static final int STUCK_TIME = 12;
    private static final double MIN_PROGRESS_SQR = 0.04;
    private static final int DROP_DELAY = 20;
    private static final int MAX_COLLECTION_TIME = 600;
    private static final double PICKUP_DISTANCE = 1.5;
    private static final double DROP_PADDING = 6.0;
    private final mimicv3Entity entity;
    private TreeWork work;
    private boolean running;
    private int cooldownTicks;

    private MimicInteractionController.MineTree(mimicv3Entity entity) {
        this.entity = entity;
    }

    private void tickCooldown() {
        if (this.cooldownTicks > 0) {
            --this.cooldownTicks;
        }
    }

    private boolean tick() {
        if (this.running) {
            this.tickMineTree();
        }
        return this.running;
    }

    private void cancel() {
        this.stopMineTree(true);
    }

    private boolean start() {
        Level level = this.entity.level();
        if (!(level instanceof ServerLevel)) {
            return false;
        }
        ServerLevel level2 = (ServerLevel)level;
        if (this.cooldownTicks > 0) {
            LOGGER.info("[Spatial Audio Sequence] Entity {} cannot mine another tree for another {} ticks", (Object)this.entity.getUUID(), (Object)this.cooldownTicks);
            return false;
        }
        this.stopMineTree(false);
        this.work = new TreeWork();
        this.work.tree = this.findTree(level2);
        if (this.work.tree == null) {
            this.work = null;
            LOGGER.info("[Spatial Audio Sequence] Entity {} found no reachable tree within {} blocks", (Object)this.entity.getUUID(), (Object)40);
            return false;
        }
        this.work.phase = TreePhase.APPROACH;
        this.work.lastPos = this.entity.position();
        this.running = true;
        this.entity.getMimicLookController().stopLooking();
        LOGGER.info("[Spatial Audio Sequence] Entity {} walking toward tree at {} with {} connected logs", (Object)this.entity.getUUID(), (Object)this.work.tree, (Object)this.work.logs.size());
        return true;
    }

    private void tickMineTree() {
        ServerLevel level;
        block13: {
            block12: {
                Level level2 = this.entity.level();
                if (!(level2 instanceof ServerLevel)) break block12;
                level = (ServerLevel)level2;
                if (this.work != null) break block13;
            }
            this.stopMineTree(false);
            return;
        }
        ++this.work.ticks;
        if (this.work.phase != TreePhase.COLLECT && this.work.ticks >= 1800) {
            LOGGER.info("[Spatial Audio Sequence] Entity {} timed out while mining tree", (Object)this.entity.getUUID());
            this.finishTree();
            return;
        }
        if (this.work.broken >= 6 && this.work.phase != TreePhase.COLLECT) {
            this.beginCollecting();
            return;
        }
        switch (this.work.phase.ordinal()) {
            case 0: {
                this.work.logs.clear();
                this.work.tree = this.findTree(level);
                if (this.work.tree == null) {
                    this.finishTree();
                    break;
                }
                this.work.phase = TreePhase.APPROACH;
                break;
            }
            case 1: {
                this.tickApproach(level);
                break;
            }
            case 2: {
                this.tickChopping(level);
                break;
            }
            case 3: {
                this.tickCollecting(level);
            }
        }
    }

    private void tickApproach(ServerLevel level) {
        if (this.work.actionBlock != null) {
            this.tickBreakingBlock(level, this.work.actionBlock, false);
            return;
        }
        if (this.work.tree == null || !level.getBlockState(this.work.tree).is(BlockTags.LOGS)) {
            this.work.phase = TreePhase.FIND;
            return;
        }
        if (this.entity.getMimicPathController().moveNear(this.work.tree, 1, 1.0)) {
            this.scanTree(level);
            this.work.phase = TreePhase.CHOP;
            this.work.stuckTicks = 0;
            this.work.lastPos = this.entity.position();
            return;
        }
        if (this.entity.getMimicPathController().movementFailed(this.work.tree) || this.checkStuck()) {
            BlockPos leaf = this.leafInWay(level, this.work.tree);
            if (leaf != null && this.withinBreakReach(leaf)) {
                this.tickBreakingBlock(level, leaf, false);
            } else {
                this.entity.getMimicPathController().stop();
                this.work.phase = TreePhase.FIND;
            }
        }
    }

    private void tickChopping(ServerLevel level) {
        if (this.work.actionBlock != null) {
            boolean log = level.getBlockState(this.work.actionBlock).is(BlockTags.LOGS);
            this.tickBreakingBlock(level, this.work.actionBlock, log);
            return;
        }
        this.scanTree(level);
        if (this.work.logs.isEmpty() || this.work.broken >= 6) {
            this.beginCollecting();
            return;
        }
        if (this.work.target == null || !level.getBlockState(this.work.target).is(BlockTags.LOGS)) {
            this.work.target = this.chooseNextLog();
        }
        if (this.work.target == null) {
            this.beginCollecting();
            return;
        }
        if (this.canBreak(this.work.target)) {
            this.tickBreakingBlock(level, this.work.target, true);
            return;
        }
        BlockPos leaf = this.findBlockingLeaf(this.work.target);
        if (leaf != null && this.withinBreakReach(leaf)) {
            this.tickBreakingBlock(level, leaf, false);
            return;
        }
        this.moveForLog(level, this.work.target);
    }

    private BlockPos findTree(ServerLevel level) {
        BlockPos origin = this.entity.blockPosition();
        ArrayList<BlockPos> candidates = new ArrayList<BlockPos>();
        for (BlockPos current : BlockPos.betweenClosed((BlockPos)origin.offset(-40, -24, -40), (BlockPos)origin.offset(40, 24, 40))) {
            double dz;
            double dy;
            double dx = current.getX() - origin.getX();
            if (!(dx * dx + (dy = (double)(current.getY() - origin.getY())) * dy + (dz = (double)(current.getZ() - origin.getZ())) * dz <= 1600.0) || !level.getBlockState(current).is(BlockTags.LOGS)) continue;
            candidates.add(current.immutable());
        }
        candidates.sort(Comparator.comparingDouble(arg_0 -> ((BlockPos)origin).distSqr(arg_0)));
        HashSet<BlockPos> checked = new HashSet<BlockPos>();
        for (BlockPos candidate : candidates) {
            BlockPos base;
            if (!checked.add(candidate)) continue;
            List<BlockPos> logs = this.connectedLogs(level, candidate, 64);
            checked.addAll(logs);
            if (logs.isEmpty() || !this.hasLeaves(level, logs) || !this.canReachTree(base = logs.stream().min(Comparator.comparingInt(Vec3i::getY).thenComparingDouble(arg_0 -> ((BlockPos)origin).distSqr(arg_0))).orElse(candidate))) continue;
            this.work.logs.clear();
            this.work.logs.addAll(logs);
            return base;
        }
        return null;
    }

    private List<BlockPos> connectedLogs(ServerLevel level, BlockPos start, int limit) {
        ArrayList<BlockPos> found = new ArrayList<BlockPos>();
        HashSet<BlockPos> visited = new HashSet<BlockPos>();
        ArrayDeque<BlockPos> open = new ArrayDeque<BlockPos>();
        open.add(start);
        visited.add(start);
        while (!open.isEmpty() && found.size() < limit) {
            BlockPos current = (BlockPos)open.remove();
            if (!level.getBlockState(current).is(BlockTags.LOGS)) continue;
            found.add(current.immutable());
            for (int x = -1; x <= 1; ++x) {
                for (int y = -1; y <= 1; ++y) {
                    for (int z = -1; z <= 1; ++z) {
                        BlockPos next;
                        if (x == 0 && y == 0 && z == 0 || !visited.add(next = current.offset(x, y, z))) continue;
                        open.add(next);
                    }
                }
            }
        }
        return found;
    }

    private boolean hasLeaves(ServerLevel level, Collection<BlockPos> logs) {
        int top = logs.stream().mapToInt(Vec3i::getY).max().orElse(Integer.MIN_VALUE);
        for (BlockPos log : logs) {
            if (top - log.getY() > 3) continue;
            for (int x = -2; x <= 2; ++x) {
                for (int y = -2; y <= 2; ++y) {
                    for (int z = -2; z <= 2; ++z) {
                        if (!level.getBlockState(log.offset(x, y, z)).is(BlockTags.LEAVES)) continue;
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private boolean canReachTree(BlockPos base) {
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            Path path;
            BlockPos standing = SequenceWorldChecks.findStandingPosition((ServerLevel)this.entity.level(), base.relative(direction));
            if (standing == null || (path = MimicInteractionController.createBoundedPath(this.entity, standing, 48.0f)) == null || !path.canReach()) continue;
            return true;
        }
        return false;
    }

    private void scanTree(ServerLevel level) {
        this.work.logs.removeIf(pos -> !level.getBlockState(pos).is(BlockTags.LOGS));
    }

    private BlockPos chooseNextLog() {
        return this.work.logs.stream().min(Comparator.comparingInt(Vec3i::getY).thenComparingDouble(pos -> this.entity.distanceToSqr(Vec3.atCenterOf((Vec3i)pos)))).orElse(null);
    }

    private void moveForLog(ServerLevel level, BlockPos log) {
        BlockPos standing = this.findGoodStandingPosition(level, log);
        if (standing == null) {
            if (log.getY() > this.entity.getBlockY() + 1 && this.tryBuildUp(level)) {
                return;
            }
            this.beginCollecting();
            return;
        }
        this.work.moveTarget = standing;
        if (this.entity.getMimicPathController().moveNear(standing, 0, 1.0)) {
            this.work.moveTarget = null;
            this.work.stuckTicks = 0;
            this.work.lastPos = this.entity.position();
            if (this.canBreak(log)) {
                return;
            }
            BlockPos leaf = this.findBlockingLeaf(log);
            if (leaf != null && this.withinBreakReach(leaf)) {
                this.tickBreakingBlock(level, leaf, false);
                return;
            }
            if (log.getY() > this.entity.getBlockY() + 1 && this.tryBuildUp(level)) {
                return;
            }
            this.beginCollecting();
            return;
        }
        if (this.entity.getMimicPathController().movementFailed(standing) || this.checkStuck()) {
            BlockPos leaf = this.leafInWay(level, standing);
            if (leaf != null && this.withinBreakReach(leaf)) {
                this.tickBreakingBlock(level, leaf, false);
            } else if (log.getY() > this.entity.getBlockY() + 1 && this.tryBuildUp(level)) {
                this.work.moveTarget = null;
            } else {
                this.entity.getMimicPathController().stop();
                this.beginCollecting();
            }
        }
    }

    private BlockPos findGoodStandingPosition(ServerLevel level, BlockPos log) {
        BlockPos best = null;
        double bestScore = Double.MAX_VALUE;
        for (int x = -3; x <= 3; ++x) {
            for (int z = -3; z <= 3; ++z) {
                if (x == 0 && z == 0 || x * x + z * z > 9) continue;
                for (int y = -2; y <= 2; ++y) {
                    double score;
                    BlockHitResult hit;
                    Vec3 eye;
                    Path path;
                    BlockPos candidate = new BlockPos(log.getX() + x, this.entity.getBlockY() + y, log.getZ() + z);
                    BlockPos standing = SequenceWorldChecks.findStandingPosition(level, candidate);
                    if (standing == null || (path = MimicInteractionController.createBoundedPath(this.entity, standing, 11.0f)) == null || !path.canReach() || (eye = new Vec3((double)standing.getX() + 0.5, (double)((float)standing.getY() + this.entity.getEyeHeight()), (double)standing.getZ() + 0.5)).distanceToSqr(Vec3.atCenterOf((Vec3i)log)) > 20.25 || (hit = level.clip(new ClipContext(eye, Vec3.atCenterOf((Vec3i)log), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, (Entity)this.entity))).getType() != HitResult.Type.MISS && !hit.getBlockPos().equals((Object)log) || !((score = standing.distSqr((Vec3i)this.entity.blockPosition()) + eye.distanceToSqr(Vec3.atCenterOf((Vec3i)log)) * 0.25) < bestScore)) continue;
                    bestScore = score;
                    best = standing.immutable();
                }
            }
        }
        return best;
    }

    private BlockPos findBlockingLeaf(BlockPos target) {
        BlockHitResult hit = this.entity.level().clip(new ClipContext(this.entity.getEyePosition(), Vec3.atCenterOf((Vec3i)target), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, (Entity)this.entity));
        if (hit.getType() == HitResult.Type.MISS || hit.getBlockPos().equals((Object)target)) {
            return null;
        }
        return this.entity.level().getBlockState(hit.getBlockPos()).is(BlockTags.LEAVES) ? hit.getBlockPos().immutable() : null;
    }

    private BlockPos leafInWay(ServerLevel level, BlockPos destination) {
        Vec3 from = this.entity.position();
        Vec3 to = Vec3.atCenterOf((Vec3i)destination);
        Vec3 direction = new Vec3(to.x - from.x, 0.0, to.z - from.z);
        direction = direction.lengthSqr() < 1.0E-4 ? Vec3.directionFromRotation((float)0.0f, (float)this.entity.getYRot()) : direction.normalize();
        for (double forward : new double[]{0.35, 0.7, 1.05, 1.4}) {
            for (double y : new double[]{0.1, 0.8, 1.4, 1.9}) {
                BlockPos pos = BlockPos.containing((double)(from.x + direction.x * forward), (double)(this.entity.getY() + y), (double)(from.z + direction.z * forward));
                if (!level.getBlockState(pos).is(BlockTags.LEAVES)) continue;
                return pos.immutable();
            }
        }
        return null;
    }

    private boolean canBreak(BlockPos pos) {
        return this.withinBreakReach(pos) && this.hasLineOfSight(pos);
    }

    private boolean withinBreakReach(BlockPos pos) {
        return pos != null && this.entity.getEyePosition().distanceToSqr(Vec3.atCenterOf((Vec3i)pos)) <= 20.25;
    }

    private boolean hasLineOfSight(BlockPos pos) {
        BlockHitResult hit = this.entity.level().clip(new ClipContext(this.entity.getEyePosition(), Vec3.atCenterOf((Vec3i)pos), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, (Entity)this.entity));
        return hit.getType() == HitResult.Type.MISS || hit.getBlockPos().equals((Object)pos);
    }

    private void tickBreakingBlock(ServerLevel level, BlockPos pos, boolean log) {
        boolean valid;
        BlockState state = level.getBlockState(pos);
        boolean bl = valid = log ? state.is(BlockTags.LOGS) : state.is(BlockTags.LEAVES);
        if (!valid || !this.withinBreakReach(pos) || log && !this.hasLineOfSight(pos)) {
            this.clearAction(level);
            if (log) {
                this.work.target = null;
            }
            return;
        }
        if (!pos.equals((Object)this.work.actionBlock)) {
            this.clearAction(level);
            this.work.actionBlock = pos.immutable();
            this.work.actionTicks = 0;
            if (log) {
                this.useBestAxe(state);
            }
            this.work.requiredTicks = log ? this.breakTicks(pos, state) : 8 + this.entity.getRandom().nextInt(7);
            this.entity.getMimicPathController().stop();
            this.entity.getNavigation().stop();
            this.entity.getMimicLookController().lookAtBlock(pos, this.work.requiredTicks + 10);
        }
        if (this.work.requiredTicks == Integer.MAX_VALUE) {
            this.clearAction(level);
            if (log) {
                this.work.target = null;
            }
            return;
        }
        if (this.work.actionTicks % 2 == 0) {
            this.entity.swing(InteractionHand.MAIN_HAND);
        }
        ++this.work.actionTicks;
        int progress = Mth.clamp((int)(this.work.actionTicks * 10 / Math.max(1, this.work.requiredTicks)), (int)0, (int)9);
        level.destroyBlockProgress(this.breakerId(log), pos, progress);
        if (this.work.actionTicks < this.work.requiredTicks) {
            return;
        }
        ItemStack tool = this.entity.getMainHandItem();
        boolean destroyed = level.destroyBlock(pos, true, (Entity)this.entity);
        if (destroyed && !tool.isEmpty()) {
            tool.getItem().mineBlock(tool, (Level)level, state, pos, (LivingEntity)this.entity);
        }
        level.destroyBlockProgress(this.breakerId(log), pos, -1);
        if (destroyed && log) {
            ++this.work.broken;
            this.work.logs.remove(pos);
            LOGGER.info("[Spatial Audio Sequence] Entity {} broke tree log {} of {} at {}", (Object)this.entity.getUUID(), (Object)this.work.broken, (Object)6, (Object)pos);
        }
        if (log) {
            this.work.target = null;
        }
        this.work.actionBlock = null;
        this.work.actionTicks = 0;
        this.work.requiredTicks = 0;
    }

    private int breakerId(boolean log) {
        return log ? this.entity.getId() : this.entity.getId() + 1000000;
    }

    private void clearAction(ServerLevel level) {
        if (this.work == null || this.work.actionBlock == null) {
            return;
        }
        level.destroyBlockProgress(this.entity.getId(), this.work.actionBlock, -1);
        level.destroyBlockProgress(this.entity.getId() + 1000000, this.work.actionBlock, -1);
        this.work.actionBlock = null;
        this.work.actionTicks = 0;
        this.work.requiredTicks = 0;
    }

    private void useBestAxe(BlockState state) {
        ItemStack held = this.entity.getMainHandItem();
        int bestSlot = -1;
        float bestSpeed = held.is(ItemTags.AXES) ? held.getDestroySpeed(state) : -1.0f;
        for (int slot = 0; slot < this.entity.getSequenceInventory().getContainerSize(); ++slot) {
            float speed;
            ItemStack candidate = this.entity.getSequenceInventory().getItem(slot);
            if (!candidate.is(ItemTags.AXES) || !((speed = candidate.getDestroySpeed(state)) > bestSpeed)) continue;
            bestSpeed = speed;
            bestSlot = slot;
        }
        if (bestSlot >= 0) {
            ItemStack selected = this.entity.getSequenceInventory().getItem(bestSlot);
            this.entity.getSequenceInventory().setItem(bestSlot, held);
            this.entity.setItemSlot(EquipmentSlot.MAINHAND, selected);
            this.entity.getSequenceInventory().setChanged();
        } else if (bestSpeed < 0.0f && !held.isEmpty()) {
            ItemStack remaining = this.entity.getSequenceInventory().addItem(held.copy());
            this.entity.setItemSlot(EquipmentSlot.MAINHAND, remaining);
        }
    }

    private int breakTicks(BlockPos pos, BlockState state) {
        float speed;
        float hardness = state.getDestroySpeed((BlockGetter)this.entity.level(), pos);
        if (hardness < 0.0f) {
            return Integer.MAX_VALUE;
        }
        if (hardness == 0.0f) {
            return 1;
        }
        ItemStack tool = this.entity.getMainHandItem();
        float f = speed = tool.isEmpty() ? 1.0f : tool.getDestroySpeed(state);
        if (speed > 1.0f) {
            speed += (float)this.entity.getAttributeValue(Attributes.MINING_EFFICIENCY);
        }
        if (MobEffectUtil.hasDigSpeed((LivingEntity)this.entity)) {
            speed *= 1.0f + (float)(MobEffectUtil.getDigSpeedAmplification((LivingEntity)this.entity) + 1) * 0.2f;
        }
        if (this.entity.hasEffect(MobEffects.DIG_SLOWDOWN)) {
            speed *= (switch (this.entity.getEffect(MobEffects.DIG_SLOWDOWN).getAmplifier()) {
                case 0 -> 0.3f;
                case 1 -> 0.09f;
                case 2 -> 0.0027f;
                default -> 8.1E-4f;
            });
        }
        speed *= (float)this.entity.getAttributeValue(Attributes.BLOCK_BREAK_SPEED);
        if (this.entity.isEyeInFluid(FluidTags.WATER)) {
            speed *= (float)this.entity.getAttributeValue(Attributes.SUBMERGED_MINING_SPEED);
        }
        if (!this.entity.onGround()) {
            speed /= 5.0f;
        }
        boolean correctTool = !state.requiresCorrectToolForDrops() || !tool.isEmpty() && tool.isCorrectToolForDrops(state);
        float progress = speed / hardness / (correctTool ? 30.0f : 100.0f);
        return progress <= 0.0f ? Integer.MAX_VALUE : Math.max(1, Mth.ceil((float)(1.0f / progress)));
    }

    private boolean tryBuildUp(ServerLevel level) {
        int slot = this.findBuildableLogSlot();
        BlockPos feet = this.entity.blockPosition();
        if (slot < 0 || !level.getBlockState(feet).canBeReplaced() || !level.getBlockState(feet.above()).getCollisionShape((BlockGetter)level, feet.above()).isEmpty()) {
            return false;
        }
        ItemStack stack = this.entity.getSequenceInventory().getItem(slot);
        Item item = stack.getItem();
        if (!(item instanceof BlockItem)) {
            return false;
        }
        BlockItem blockItem = (BlockItem)item;
        BlockState placed = blockItem.getBlock().defaultBlockState();
        this.entity.getMimicPathController().stop();
        this.entity.teleportTo((double)feet.getX() + 0.5, (double)feet.getY() + 1.0, (double)feet.getZ() + 0.5);
        level.setBlockAndUpdate(feet, placed);
        this.entity.swing(InteractionHand.MAIN_HAND);
        stack.shrink(1);
        if (stack.isEmpty()) {
            this.entity.getSequenceInventory().setItem(slot, ItemStack.EMPTY);
        } else {
            this.entity.getSequenceInventory().setChanged();
        }
        this.work.moveTarget = null;
        this.work.stuckTicks = 0;
        this.work.lastPos = this.entity.position();
        LOGGER.info("[Spatial Audio Sequence] Entity {} built upward using {} at {}", (Object)this.entity.getUUID(), (Object)placed.getBlock(), (Object)feet);
        return true;
    }

    private int findBuildableLogSlot() {
        for (int slot = 0; slot < this.entity.getSequenceInventory().getContainerSize(); ++slot) {
            BlockItem blockItem;
            ItemStack stack = this.entity.getSequenceInventory().getItem(slot);
            Item item = stack.getItem();
            if (!(item instanceof BlockItem) || !(blockItem = (BlockItem)item).getBlock().defaultBlockState().is(BlockTags.LOGS)) continue;
            return slot;
        }
        return -1;
    }

    private void beginCollecting() {
        if (this.work == null || this.work.phase == TreePhase.COLLECT) {
            return;
        }
        Level level = this.entity.level();
        if (level instanceof ServerLevel) {
            ServerLevel level2 = (ServerLevel)level;
            this.clearAction(level2);
        }
        this.entity.getMimicPathController().stop();
        this.entity.getMimicLookController().stopLooking();
        this.work.phase = TreePhase.COLLECT;
        this.work.target = null;
        this.work.moveTarget = null;
        this.work.ticks = -20;
    }

    private void tickCollecting(ServerLevel level) {
        if (this.work.ticks <= 0) {
            return;
        }
        if (this.work.ticks >= 600) {
            this.finishTree();
            return;
        }
        ItemEntity item = this.nearestDrop(level);
        if (item == null) {
            this.finishTree();
            return;
        }
        if ((double)this.entity.distanceTo((Entity)item) <= 1.5) {
            ItemStack original = item.getItem();
            ItemStack remaining = this.entity.getSequenceInventory().addItem(original.copy());
            if (remaining.isEmpty()) {
                item.discard();
            } else {
                item.setItem(remaining);
                if (remaining.getCount() == original.getCount()) {
                    this.work.ignoredDrops.add(item.getUUID());
                }
            }
            this.entity.getMimicPathController().stop();
            return;
        }
        BlockPos itemPos = item.blockPosition();
        this.entity.getMimicPathController().moveNear(itemPos, 0, 1.0);
        if (this.entity.getMimicPathController().movementFailed(itemPos)) {
            this.work.ignoredDrops.add(item.getUUID());
            this.entity.getMimicPathController().stop();
        }
    }

    private ItemEntity nearestDrop(ServerLevel level) {
        if (this.work.tree == null) {
            return null;
        }
        double radius = 12.0;
        AABB area = new AABB(this.work.tree).inflate(radius, radius, radius);
        return level.getEntitiesOfClass(ItemEntity.class, area, item -> item.isAlive() && !item.getItem().isEmpty() && !this.work.ignoredDrops.contains(item.getUUID())).stream().min(Comparator.comparingDouble(arg_0 -> ((mimicv3Entity)this.entity).distanceToSqr(arg_0))).orElse(null);
    }

    private boolean checkStuck() {
        Vec3 now = this.entity.position();
        if (this.work.lastPos == null || now.distanceToSqr(this.work.lastPos) >= 0.04) {
            this.work.lastPos = now;
            this.work.stuckTicks = 0;
            return false;
        }
        if (++this.work.stuckTicks < 12) {
            return false;
        }
        this.work.stuckTicks = 0;
        this.work.lastPos = now;
        this.entity.getMimicPathController().stop();
        this.work.moveTarget = null;
        return true;
    }

    private void finishTree() {
        if (this.work == null) {
            this.stopMineTree(false);
            return;
        }
        LOGGER.info("[Spatial Audio Sequence] Entity {} completed tree sequence after breaking {} logs", (Object)this.entity.getUUID(), (Object)this.work.broken);
        this.stopMineTree(true);
    }

    private void stopMineTree(boolean applyCooldown) {
        Level level;
        if (this.work != null && (level = this.entity.level()) instanceof ServerLevel) {
            ServerLevel level2 = (ServerLevel)level;
            this.clearAction(level2);
            if (applyCooldown && this.work.broken > 0) {
                this.cooldownTicks = 1800;
            }
        }
        this.entity.getMimicPathController().stop();
        this.entity.getNavigation().stop();
        this.entity.getMimicLookController().stopLooking();
        this.running = false;
        this.work = null;
    }

    private static final class TreeWork {
        private TreePhase phase = TreePhase.FIND;
        private BlockPos tree;
        private BlockPos target;
        private BlockPos moveTarget;
        private BlockPos actionBlock;
        private final Set<BlockPos> logs = new HashSet<BlockPos>();
        private final Set<UUID> ignoredDrops = new HashSet<UUID>();
        private int ticks;
        private int actionTicks;
        private int requiredTicks;
        private int stuckTicks;
        private int broken;
        private Vec3 lastPos;

        private TreeWork() {
        }
    }

    private static enum TreePhase {
        FIND,
        APPROACH,
        CHOP,
        COLLECT;

    }
}
