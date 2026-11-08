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
 *  net.minecraft.world.entity.ai.navigation.PathNavigation
 *  net.minecraft.world.entity.item.ItemEntity
 *  net.minecraft.world.item.BlockItem
 *  net.minecraft.world.item.Item
 *  net.minecraft.world.item.ItemStack
 *  net.minecraft.world.item.Items
 *  net.minecraft.world.level.BlockGetter
 *  net.minecraft.world.level.ClipContext
 *  net.minecraft.world.level.ClipContext$Block
 *  net.minecraft.world.level.ClipContext$Fluid
 *  net.minecraft.world.level.ItemLike
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.level.block.Blocks
 *  net.minecraft.world.level.block.ChestBlock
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
import com.jim.mimic.pathing.command.MimicPathCommand;
import com.jim.mimic.pathing.navigation.MimicAmphibiousPathNavigation;
import com.jim.mimic.sequence.SequenceWorldChecks;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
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
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public final class MimicInteractionController {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final int GRASS_RADIUS = 8;
    private static final int GRASS_MIN = 4;
    private static final int GRASS_MAX = 8;
    private static final int GRASS_TIMEOUT = 400;
    private static final int GRASS_PATH_CHECK_LIMIT = 10;
    private static final float LOCAL_PATH_MARGIN = 8.0f;
    private static final float GRASS_LOOK_TOLERANCE = 12.0f;
    private static final int TABLE_RADIUS = 40;
    private static final int TABLE_TRAVEL_TIME = 900;
    private static final int SWING_INTERVAL = 2;
    private final mimicv3Entity entity;
    private final MineTree tree;
    private final OPEN_CHEST chests;
    private final CRAFT_WOODEN_TOOL tools;
    private InteractionType currentInteraction = InteractionType.NONE;
    private final EnumMap<InteractionType, Integer> interactionCooldowns = new EnumMap(InteractionType.class);
    private final Set<BlockPos> ignoredGrass = new HashSet<BlockPos>();
    private BlockPos grassTarget;
    private int grassGoal;
    private int grassBroken;
    private int grassTimeout;
    private BlockPos craftingTable;
    private int craftingTableTravelTicks;
    private int craftingTableUseTicks;
    private int craftingTableWaitGoal;

    public MimicInteractionController(mimicv3Entity entity) {
        this.entity = entity;
        this.tree = new MineTree(entity);
        this.chests = new OPEN_CHEST(entity);
        this.tools = new CRAFT_WOODEN_TOOL(entity);
    }

    public boolean start(InteractionType type) {
        boolean started;
        if (type == null || type == InteractionType.NONE) {
            return false;
        }
        this.stop();
        switch (type.ordinal()) {
            default: {
                throw new MatchException(null, null);
            }
            case 1: {
                boolean bl = this.tree.start();
                break;
            }
            case 2: {
                boolean bl = this.startBreakGrass();
                break;
            }
            case 3: {
                boolean bl = this.chests.start();
                break;
            }
            case 4: {
                boolean bl = this.startCraftingTable();
                break;
            }
            case 5: {
                boolean bl = this.tools.start();
                break;
            }
            case 0: {
                boolean bl = started = false;
            }
        }
        if (started) {
            this.currentInteraction = type;
        }
        return started;
    }

    public boolean tick() {
        return switch (this.currentInteraction.ordinal()) {
            default -> throw new MatchException(null, null);
            case 1 -> this.tree.tick();
            case 2 -> this.tickBreakGrass();
            case 3 -> this.chests.tick();
            case 4 -> this.tickCraftingTable();
            case 5 -> this.tools.tick();
            case 0 -> false;
        };
    }

    public void stop() {
        switch (this.currentInteraction.ordinal()) {
            case 1: {
                this.tree.cancel();
                break;
            }
            case 2: {
                this.stopBreakGrass();
                break;
            }
            case 3: {
                this.chests.clear();
                break;
            }
            case 4: {
                this.clearCraftingTable();
                break;
            }
            case 5: {
                this.tools.clear();
                break;
            }
        }
        this.currentInteraction = InteractionType.NONE;
    }

    public void tickCooldowns() {
        this.tree.tickCooldown();
        this.interactionCooldowns.replaceAll((type, ticks) -> ticks - 1);
        this.interactionCooldowns.values().removeIf(ticks -> ticks <= 0);
    }

    public boolean canCraftWoodenTool() {
        return this.tools.canStart();
    }

    public BlockPos getCraftingTablePos() {
        return this.craftingTable;
    }

    public InteractionType current() {
        return this.currentInteraction;
    }

    private boolean startBreakGrass() {
        if (!(this.entity.level() instanceof ServerLevel)) {
            return false;
        }
        int cooldown = this.interactionCooldowns.getOrDefault((Object)InteractionType.BREAK_GRASS, 0);
        if (cooldown > 0) {
            LOGGER.info("[Spatial Audio Sequence] Entity {} cannot break grass for another {} ticks", (Object)this.entity.getUUID(), (Object)cooldown);
            return false;
        }
        this.grassTarget = null;
        this.grassBroken = 0;
        this.grassGoal = 4 + this.entity.getRandom().nextInt(5);
        this.grassTimeout = 400;
        this.ignoredGrass.clear();
        this.entity.setSprinting(false);
        this.entity.getMimicLookController().stopLooking();
        this.entity.getMimicPathController().setCommand(MimicPathCommand.stop());
        LOGGER.info("[Spatial Audio Sequence] Entity {} started breaking grass; target is {} plants", (Object)this.entity.getUUID(), (Object)this.grassGoal);
        return true;
    }

    private boolean tickBreakGrass() {
        Level level = this.entity.level();
        if (!(level instanceof ServerLevel)) {
            return false;
        }
        ServerLevel level2 = (ServerLevel)level;
        if (this.grassBroken >= this.grassGoal || this.grassTimeout-- <= 0) {
            return false;
        }
        if (this.grassTarget == null || !this.isGrass(level2.getBlockState(this.grassTarget))) {
            this.grassTarget = this.findNearbyGrass(level2);
            if (this.grassTarget == null) {
                return false;
            }
        }
        if (!this.entity.getMimicPathController().moveNear(this.grassTarget, 1, 1.0)) {
            if (this.entity.getMimicPathController().movementFailed(this.grassTarget)) {
                this.ignoredGrass.add(this.grassTarget);
                this.entity.getMimicPathController().stop();
                this.grassTarget = null;
            }
            return true;
        }
        this.entity.getMimicLookController().lookAtBlock(this.grassTarget, 8);
        if (!this.entity.getMimicLookController().isLookingNear(this.grassTarget, 12.0f, 12.0f)) {
            return true;
        }
        if (this.entity.getRandom().nextFloat() < 0.15f) {
            return true;
        }
        this.breakGrass(level2, this.grassTarget);
        return this.grassBroken < this.grassGoal;
    }

    private BlockPos findNearbyGrass(ServerLevel level) {
        BlockPos origin = this.entity.blockPosition();
        ArrayList<BlockPos> candidates = new ArrayList<BlockPos>();
        for (BlockPos pos : BlockPos.betweenClosed((BlockPos)origin.offset(-8, -4, -8), (BlockPos)origin.offset(8, 4, 8))) {
            int dx = pos.getX() - origin.getX();
            int dz = pos.getZ() - origin.getZ();
            BlockPos fixed = pos.immutable();
            if (dx * dx + dz * dz > 64 || !this.isGrass(level.getBlockState(pos)) || this.ignoredGrass.contains(fixed)) continue;
            candidates.add(fixed);
        }
        candidates.sort(Comparator.comparingDouble(arg_0 -> ((BlockPos)origin).distSqr(arg_0)));
        int closeChoices = Math.min(4, candidates.size());
        if (closeChoices > 1) {
            Collections.shuffle(candidates.subList(0, closeChoices), new Random(this.entity.getRandom().nextLong()));
        }
        int pathChecks = 0;
        for (BlockPos candidate : candidates) {
            boolean reachable = false;
            for (BlockPos test : new BlockPos[]{candidate, candidate.north(), candidate.south(), candidate.east(), candidate.west()}) {
                BlockPos standing = SequenceWorldChecks.findStandingPosition(level, test);
                if (standing == null) continue;
                Path path = MimicInteractionController.createBoundedPath(this.entity, standing, 16.0f);
                ++pathChecks;
                if (path != null && path.canReach()) {
                    reachable = true;
                    break;
                }
                if (pathChecks >= 10) break;
            }
            if (reachable) {
                return candidate;
            }
            this.ignoredGrass.add(candidate);
            if (pathChecks < 10) continue;
            break;
        }
        return null;
    }

    private boolean isGrass(BlockState state) {
        return state.is(Blocks.SHORT_GRASS) || state.is(Blocks.TALL_GRASS);
    }

    private void breakGrass(ServerLevel level, BlockPos pos) {
        if (!this.isGrass(level.getBlockState(pos))) {
            this.grassTarget = null;
            return;
        }
        BlockState state = level.getBlockState(pos);
        this.entity.swing(InteractionHand.MAIN_HAND);
        boolean destroyed = level.destroyBlock(pos, true, (Entity)this.entity);
        ItemStack tool = this.entity.getMainHandItem();
        if (destroyed && !tool.isEmpty()) {
            tool.getItem().mineBlock(tool, (Level)level, state, pos, (LivingEntity)this.entity);
        }
        if (destroyed && !this.isGrass(level.getBlockState(pos))) {
            ++this.grassBroken;
        } else {
            this.ignoredGrass.add(pos);
        }
        this.grassTarget = null;
    }

    private void stopBreakGrass() {
        if (this.grassBroken > 0) {
            this.interactionCooldowns.put(InteractionType.BREAK_GRASS, 1800);
        }
        this.grassTarget = null;
        this.grassGoal = 0;
        this.grassBroken = 0;
        this.grassTimeout = 0;
        this.ignoredGrass.clear();
        this.entity.setSprinting(false);
        this.entity.getMimicPathController().stop();
        this.entity.getMimicLookController().stopLooking();
    }

    private boolean startCraftingTable() {
        Level level = this.entity.level();
        if (!(level instanceof ServerLevel)) {
            return false;
        }
        ServerLevel level2 = (ServerLevel)level;
        BlockPos target = this.findCraftingTable(level2);
        if (target == null) {
            LOGGER.info("[Spatial Audio Sequence] Entity {} found no reachable crafting table within {} blocks", (Object)this.entity.getUUID(), (Object)40);
            return false;
        }
        this.clearCraftingTable();
        this.craftingTable = target;
        this.craftingTableWaitGoal = 100 + this.entity.getRandom().nextInt(401);
        this.entity.getMimicLookController().stopLooking();
        LOGGER.info("[Spatial Audio Sequence] Entity {} walking to crafting table at {}", (Object)this.entity.getUUID(), (Object)this.craftingTable);
        return true;
    }

    private boolean tickCraftingTable() {
        ServerLevel level;
        block9: {
            block8: {
                Level level2 = this.entity.level();
                if (!(level2 instanceof ServerLevel)) break block8;
                level = (ServerLevel)level2;
                if (this.craftingTable != null) break block9;
            }
            return false;
        }
        if (!level.getBlockState(this.craftingTable).is(Blocks.CRAFTING_TABLE)) {
            LOGGER.info("[Spatial Audio Sequence] Crafting table at {} no longer exists", (Object)this.craftingTable);
            return false;
        }
        if (!this.entity.getMimicPathController().moveNear(this.craftingTable, 2, 1.0)) {
            if (++this.craftingTableTravelTicks >= 900) {
                LOGGER.info("[Spatial Audio Sequence] Entity {} timed out while walking to crafting table at {}", (Object)this.entity.getUUID(), (Object)this.craftingTable);
                return false;
            }
            return true;
        }
        if (this.craftingTableUseTicks == 0) {
            this.entity.getMimicLookController().lookAtBlock(this.craftingTable, this.craftingTableWaitGoal);
            LOGGER.info("[Spatial Audio Sequence] Entity {} reached crafting table at {} and will stare for {} ticks", (Object)this.entity.getUUID(), (Object)this.craftingTable, (Object)this.craftingTableWaitGoal);
        }
        if (++this.craftingTableUseTicks >= this.craftingTableWaitGoal) {
            LOGGER.info("[Spatial Audio Sequence] Entity {} completed crafting-table sequence", (Object)this.entity.getUUID());
            return false;
        }
        return true;
    }

    private BlockPos findCraftingTable(ServerLevel level) {
        BlockPos origin = this.entity.blockPosition();
        ArrayList<BlockPos> candidates = new ArrayList<BlockPos>();
        int verticalRadius = Math.min(12, 40);
        for (BlockPos current : BlockPos.betweenClosed((BlockPos)origin.offset(-40, -verticalRadius, -40), (BlockPos)origin.offset(40, verticalRadius, 40))) {
            if (!(current.distSqr((Vec3i)origin) <= 1600.0) || !level.getBlockState(current).is(Blocks.CRAFTING_TABLE)) continue;
            candidates.add(current.immutable());
        }
        candidates.sort(Comparator.comparingDouble(arg_0 -> ((BlockPos)origin).distSqr(arg_0)));
        for (BlockPos candidate : candidates) {
            if (!this.canReachCraftingTable(candidate, level)) continue;
            return candidate;
        }
        return null;
    }

    private boolean canReachCraftingTable(BlockPos table, ServerLevel level) {
        for (BlockPos approach : new BlockPos[]{table.north(), table.south(), table.east(), table.west()}) {
            Path path;
            BlockPos standing = SequenceWorldChecks.findStandingPosition(level, approach);
            if (standing == null || (path = MimicInteractionController.createBoundedPath(this.entity, standing, 48.0f)) == null || !path.canReach()) continue;
            return true;
        }
        return false;
    }

    private void clearCraftingTable() {
        this.craftingTable = null;
        this.craftingTableTravelTicks = 0;
        this.craftingTableUseTicks = 0;
        this.craftingTableWaitGoal = 0;
    }

    private static Path createBoundedPath(mimicv3Entity entity, BlockPos target, float followRange) {
        PathNavigation pathNavigation = entity.getNavigation();
        if (pathNavigation instanceof MimicAmphibiousPathNavigation) {
            MimicAmphibiousPathNavigation navigation = (MimicAmphibiousPathNavigation)pathNavigation;
            return navigation.createPathToBlockWithRange(target, 0, followRange);
        }
        return entity.getNavigation().createPath(target, 0);
    }

    public static enum InteractionType {
        NONE,
        MINE_TREE,
        BREAK_GRASS,
        OPEN_CHEST,
        CRAFTING_TABLE,
        CRAFT_WOODEN_TOOL;

    }

    private static final class MineTree {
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

        private MineTree(mimicv3Entity entity) {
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

    public static final class OPEN_CHEST {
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

        public OPEN_CHEST(mimicv3Entity entity) {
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

    public static final class CRAFT_WOODEN_TOOL {
        private static final Logger LOGGER = LogManager.getLogger();
        private final mimicv3Entity entity;
        private Stage stage = Stage.NONE;
        private BlockPos tablePos;
        private Item tool;
        private int stageTicks;
        private boolean interactionShown;
        private int breakTicks;
        private int collectionTicks;
        private int repathTicks;

        public CRAFT_WOODEN_TOOL(mimicv3Entity entity) {
            this.entity = entity;
        }

        public boolean canStart() {
            return this.countLogs() >= 5 && !this.hasTool() && this.countEmptySlots() >= 2 && this.findPlacement() != null;
        }

        public boolean start() {
            if (!(this.entity.level() instanceof ServerLevel) || !this.canStart()) {
                return false;
            }
            BlockPos placement = this.findPlacement();
            if (placement == null) {
                return false;
            }
            this.clearState();
            Item[] choices = new Item[]{Items.WOODEN_PICKAXE, Items.WOODEN_AXE, Items.WOODEN_SWORD, Items.WOODEN_SHOVEL};
            this.tool = choices[this.entity.getRandom().nextInt(choices.length)];
            this.tablePos = placement.immutable();
            this.stage = Stage.PLACING;
            this.stageTicks = 9 + this.entity.getRandom().nextInt(6);
            this.entity.getNavigation().stop();
            this.entity.getMimicPathController().stop();
            this.entity.getMimicLookController().lookAtBlock(this.tablePos.below(), this.stageTicks + 5);
            LOGGER.info("[Spatial Audio Sequence] Entity {} is crafting a {} at {}", (Object)this.entity.getUUID(), (Object)this.tool, (Object)this.tablePos);
            return true;
        }

        public boolean tick() {
            ServerLevel level;
            block10: {
                block9: {
                    Level level2 = this.entity.level();
                    if (!(level2 instanceof ServerLevel)) break block9;
                    level = (ServerLevel)level2;
                    if (this.tablePos != null) break block10;
                }
                return false;
            }
            return switch (this.stage.ordinal()) {
                default -> throw new MatchException(null, null);
                case 1 -> this.tickPlacing(level);
                case 2 -> this.tickCrafting(level);
                case 3 -> this.tickBreaking(level);
                case 4 -> this.tickCollecting(level);
                case 0 -> false;
            };
        }

        public void clear() {
            Level level;
            if (this.tablePos != null && (level = this.entity.level()) instanceof ServerLevel) {
                ServerLevel level2 = (ServerLevel)level;
                level2.destroyBlockProgress(this.entity.getId(), this.tablePos, -1);
                if (level2.getBlockState(this.tablePos).is(Blocks.CRAFTING_TABLE)) {
                    level2.destroyBlock(this.tablePos, true, (Entity)this.entity);
                }
            }
            this.clearState();
        }

        private boolean tickPlacing(ServerLevel level) {
            if (!level.getBlockState(this.tablePos).canBeReplaced()) {
                return false;
            }
            if (--this.stageTicks > 0) {
                return true;
            }
            if (!this.consumeLogs(1)) {
                return false;
            }
            this.entity.swing(InteractionHand.MAIN_HAND);
            level.setBlockAndUpdate(this.tablePos, Blocks.CRAFTING_TABLE.defaultBlockState());
            this.stage = Stage.CRAFTING;
            this.stageTicks = 40 + this.entity.getRandom().nextInt(41);
            this.entity.getMimicLookController().lookAtBlock(this.tablePos, this.stageTicks + 5);
            return true;
        }

        private boolean tickCrafting(ServerLevel level) {
            ItemStack uninserted;
            if (!level.getBlockState(this.tablePos).is(Blocks.CRAFTING_TABLE)) {
                return false;
            }
            if (!this.interactionShown) {
                this.entity.swing(InteractionHand.MAIN_HAND);
                this.interactionShown = true;
            }
            if (--this.stageTicks > 0) {
                return true;
            }
            if (this.consumeLogs(2) && !(uninserted = this.entity.getSequenceInventory().addItem(new ItemStack((ItemLike)this.tool))).isEmpty()) {
                LOGGER.warn("[Spatial Audio Sequence] Entity {} unexpectedly had no room for crafted {}", (Object)this.entity.getUUID(), (Object)this.tool);
            }
            this.beginBreaking();
            return true;
        }

        private void beginBreaking() {
            this.stage = Stage.BREAKING;
            this.stageTicks = this.breakTicks = this.tool == Items.WOODEN_AXE ? 30 : 75;
            this.entity.getMimicLookController().lookAtBlock(this.tablePos, this.stageTicks + 5);
        }

        private boolean tickBreaking(ServerLevel level) {
            if (!level.getBlockState(this.tablePos).is(Blocks.CRAFTING_TABLE)) {
                return false;
            }
            if (this.stageTicks % 2 == 0) {
                this.entity.swing(InteractionHand.MAIN_HAND);
            }
            --this.stageTicks;
            int progress = Mth.clamp((int)((this.breakTicks - this.stageTicks) * 10 / Math.max(1, this.breakTicks)), (int)0, (int)9);
            level.destroyBlockProgress(this.entity.getId(), this.tablePos, progress);
            if (this.stageTicks > 0) {
                return true;
            }
            level.destroyBlockProgress(this.entity.getId(), this.tablePos, -1);
            BlockState state = level.getBlockState(this.tablePos);
            ItemStack usedTool = this.entity.getMainHandItem();
            boolean destroyed = level.destroyBlock(this.tablePos, true, (Entity)this.entity);
            if (destroyed && !usedTool.isEmpty()) {
                usedTool.getItem().mineBlock(usedTool, (Level)level, state, this.tablePos, (LivingEntity)this.entity);
            }
            this.stage = Stage.COLLECTING;
            this.repathTicks = 0;
            this.collectionTicks = 0;
            return true;
        }

        private boolean tickCollecting(ServerLevel level) {
            if (++this.collectionTicks > 400) {
                return false;
            }
            ItemEntity drop = level.getEntitiesOfClass(ItemEntity.class, new AABB(this.tablePos).inflate(5.0), item -> item.isAlive() && item.getItem().is(Items.CRAFTING_TABLE)).stream().min(Comparator.comparingDouble(arg_0 -> ((mimicv3Entity)this.entity).distanceToSqr(arg_0))).orElse(null);
            if (drop == null) {
                return !this.contains(Items.CRAFTING_TABLE) && this.collectionTicks <= 20;
            }
            if ((double)this.entity.distanceTo((Entity)drop) <= 1.5 && !drop.hasPickUpDelay()) {
                ItemStack original = drop.getItem();
                ItemStack remaining = this.entity.getSequenceInventory().addItem(original.copy());
                int pickedUp = original.getCount() - remaining.getCount();
                if (pickedUp > 0) {
                    this.entity.take((Entity)drop, pickedUp);
                    if (remaining.isEmpty()) {
                        drop.discard();
                    } else {
                        drop.setItem(remaining);
                    }
                    return false;
                }
                return true;
            }
            if (this.repathTicks-- <= 0) {
                this.entity.getMimicPathController().setCommand(MimicPathCommand.goNear(drop.blockPosition(), 0, 1.0));
                this.repathTicks = 10;
            }
            return true;
        }

        private int countLogs() {
            int logs = 0;
            for (int slot = 0; slot < this.entity.getSequenceInventory().getContainerSize(); ++slot) {
                BlockItem block;
                ItemStack stack = this.entity.getSequenceInventory().getItem(slot);
                Item item = stack.getItem();
                if (!(item instanceof BlockItem) || !(block = (BlockItem)item).getBlock().defaultBlockState().is(BlockTags.LOGS)) continue;
                logs += stack.getCount();
            }
            return logs;
        }

        private int countEmptySlots() {
            int empty = 0;
            for (int slot = 0; slot < this.entity.getSequenceInventory().getContainerSize(); ++slot) {
                if (!this.entity.getSequenceInventory().getItem(slot).isEmpty()) continue;
                ++empty;
            }
            return empty;
        }

        private boolean hasTool() {
            if (this.isTool(this.entity.getMainHandItem()) || this.isTool(this.entity.getOffhandItem())) {
                return true;
            }
            for (int slot = 0; slot < this.entity.getSequenceInventory().getContainerSize(); ++slot) {
                if (!this.isTool(this.entity.getSequenceInventory().getItem(slot))) continue;
                return true;
            }
            return false;
        }

        private boolean isTool(ItemStack stack) {
            return stack.is(ItemTags.SWORDS) || stack.is(ItemTags.PICKAXES) || stack.is(ItemTags.AXES) || stack.is(ItemTags.SHOVELS);
        }

        private BlockPos findPlacement() {
            BlockPos feet = this.entity.blockPosition();
            for (Direction direction : Direction.Plane.HORIZONTAL) {
                BlockPos pos = feet.relative(direction);
                if (!this.entity.level().getBlockState(pos).canBeReplaced() || !this.entity.level().getBlockState(pos.above()).getCollisionShape((BlockGetter)this.entity.level(), pos.above()).isEmpty() || !this.entity.level().getBlockState(pos.below()).isFaceSturdy((BlockGetter)this.entity.level(), pos.below(), Direction.UP)) continue;
                return pos;
            }
            return null;
        }

        private boolean consumeLogs(int amount) {
            if (this.countLogs() < amount) {
                return false;
            }
            int remaining = amount;
            for (int slot = 0; slot < this.entity.getSequenceInventory().getContainerSize() && remaining > 0; ++slot) {
                BlockItem block;
                ItemStack stack = this.entity.getSequenceInventory().getItem(slot);
                Item item = stack.getItem();
                if (!(item instanceof BlockItem) || !(block = (BlockItem)item).getBlock().defaultBlockState().is(BlockTags.LOGS)) continue;
                int removed = Math.min(remaining, stack.getCount());
                stack.shrink(removed);
                remaining -= removed;
                if (!stack.isEmpty()) continue;
                this.entity.getSequenceInventory().setItem(slot, ItemStack.EMPTY);
            }
            this.entity.getSequenceInventory().setChanged();
            return remaining == 0;
        }

        private boolean contains(Item item) {
            for (int slot = 0; slot < this.entity.getSequenceInventory().getContainerSize(); ++slot) {
                if (!this.entity.getSequenceInventory().getItem(slot).is(item)) continue;
                return true;
            }
            return false;
        }

        private void clearState() {
            this.stage = Stage.NONE;
            this.tablePos = null;
            this.tool = null;
            this.repathTicks = 0;
            this.collectionTicks = 0;
            this.breakTicks = 0;
            this.stageTicks = 0;
            this.interactionShown = false;
        }

        private static enum Stage {
            NONE,
            PLACING,
            CRAFTING,
            BREAKING,
            COLLECTING;

        }
    }
}
