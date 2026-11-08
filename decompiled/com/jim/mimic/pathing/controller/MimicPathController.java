/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.core.BlockPos
 *  net.minecraft.core.Holder
 *  net.minecraft.core.Position
 *  net.minecraft.core.Vec3i
 *  net.minecraft.core.registries.Registries
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.tags.BlockTags
 *  net.minecraft.tags.FluidTags
 *  net.minecraft.tags.ItemTags
 *  net.minecraft.world.InteractionHand
 *  net.minecraft.world.SimpleContainer
 *  net.minecraft.world.effect.MobEffectUtil
 *  net.minecraft.world.effect.MobEffects
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.EquipmentSlot
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.entity.PathfinderMob
 *  net.minecraft.world.entity.ai.attributes.Attributes
 *  net.minecraft.world.entity.ai.util.DefaultRandomPos
 *  net.minecraft.world.item.BlockItem
 *  net.minecraft.world.item.Item
 *  net.minecraft.world.item.ItemStack
 *  net.minecraft.world.item.enchantment.Enchantments
 *  net.minecraft.world.level.BlockGetter
 *  net.minecraft.world.level.GameRules
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.level.block.Block
 *  net.minecraft.world.level.block.Blocks
 *  net.minecraft.world.level.block.entity.BlockEntity
 *  net.minecraft.world.level.block.state.BlockState
 *  net.minecraft.world.level.pathfinder.Path
 *  net.minecraft.world.phys.Vec3
 *  org.apache.logging.log4j.LogManager
 *  org.apache.logging.log4j.Logger
 */
package com.jim.mimic.pathing.controller;

import com.jim.mimic.entity.mimicv3Entity;
import com.jim.mimic.pathing.command.MimicPathCommand;
import com.jim.mimic.pathing.command.MimicPathCommandType;
import com.jim.mimic.pathing.context.MimicEntityContext;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.Position;
import net.minecraft.core.Vec3i;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.effect.MobEffectUtil;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.Vec3;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class MimicPathController {
    private static final Logger LOGGER = LogManager.getLogger();
    private final mimicv3Entity entity;
    private final MimicEntityContext context;
    private MimicPathCommand currentCommand;
    private int repathCooldownTicks = 0;
    private int lookTicksRemaining = 0;
    private BlockPos breakingPos;
    private float breakingProgress;
    private int breakingStage = -1;
    private ItemStack temporarilyStowedMainHand = ItemStack.EMPTY;
    private int pillarBuildCooldownTicks;
    private boolean pillarBuildingActive;
    private int destructiveFallbackWaitTicks;
    private BlockPos debugPreviousNextNode;
    private BlockPos debugLastNextNode;
    private long nextPathFailureLogTick;
    private BlockPos avoidanceWaypoint;
    private BlockPos avoidanceDanger;
    private int avoidanceRange;
    private int avoidanceOscillationSwaps;
    private boolean avoidanceSprintRequest;
    private boolean catchupRecoveryMonitoring;
    private int catchupOscillationSwaps;
    private int catchupPathFailures;
    private boolean catchupFailureRequest;
    private static final int OSCILLATION_SWAP_LIMIT = 5;
    private static final int DESTRUCTIVE_FALLBACK_DELAY_TICKS = 40;

    public MimicPathController(mimicv3Entity entity) {
        this.entity = entity;
        this.context = new MimicEntityContext(entity);
    }

    public void setCommand(MimicPathCommand command) {
        boolean continuingSameEntityAvoidance;
        boolean sameFollowTarget;
        boolean bl = sameFollowTarget = this.currentCommand != null && command != null && this.currentCommand.type == MimicPathCommandType.FOLLOW_ENTITY && command.type == MimicPathCommandType.FOLLOW_ENTITY && this.currentCommand.target == command.target && this.currentCommand.canBreakBlocks == command.canBreakBlocks;
        if (!sameFollowTarget) {
            this.destructiveFallbackWaitTicks = 0;
        }
        boolean continuingSameAvoidance = this.currentCommand != null && command != null && this.currentCommand.type == MimicPathCommandType.AVOID_POSITION && command.type == MimicPathCommandType.AVOID_POSITION && this.currentCommand.pos != null && command.pos != null && this.currentCommand.pos.distSqr((Vec3i)command.pos) <= 9.0 && this.currentCommand.range == command.range;
        boolean bl2 = continuingSameEntityAvoidance = this.currentCommand != null && command != null && this.currentCommand.type == MimicPathCommandType.AVOID_ENTITY && command.type == MimicPathCommandType.AVOID_ENTITY && this.currentCommand.target == command.target;
        if (!continuingSameAvoidance) {
            this.clearAvoidanceWaypoint();
        }
        if (!continuingSameAvoidance && !continuingSameEntityAvoidance) {
            this.avoidanceOscillationSwaps = 0;
            this.debugPreviousNextNode = null;
            this.debugLastNextNode = null;
        }
        this.currentCommand = command;
        if (command.type == MimicPathCommandType.LOOK_AT_ENTITY) {
            this.lookTicksRemaining = command.durationTicks;
        }
        if (command.type == MimicPathCommandType.STOP) {
            this.stop();
        }
    }

    public void stop() {
        this.clearBlockBreaking();
        this.clearAvoidanceWaypoint();
        this.entity.getNavigation().stop();
        this.currentCommand = null;
        this.lookTicksRemaining = 0;
    }

    public boolean isPathing() {
        return this.currentCommand != null && !this.entity.getNavigation().isDone();
    }

    public MimicPathCommand getCurrentCommand() {
        return this.currentCommand;
    }

    public boolean moveNear(BlockPos pos, int range, double speed) {
        boolean alreadyGoingThere;
        if (pos == null) {
            return false;
        }
        double allowed = (double)range + 0.75;
        double horizontal = this.entity.distanceToSqr((double)pos.getX() + 0.5, this.entity.getY(), (double)pos.getZ() + 0.5);
        if (horizontal <= allowed * allowed && Math.abs(this.entity.getY() - (double)pos.getY()) <= 2.0) {
            this.stop();
            this.entity.setDeltaMovement(0.0, this.entity.getDeltaMovement().y, 0.0);
            return true;
        }
        boolean bl = alreadyGoingThere = this.currentCommand != null && this.currentCommand.type == MimicPathCommandType.GOTO_NEAR_BLOCK && pos.equals((Object)this.currentCommand.pos) && this.currentCommand.range == range;
        if (!alreadyGoingThere) {
            this.setCommand(MimicPathCommand.goNear(pos, range, speed));
            this.repathCooldownTicks = 0;
        }
        return false;
    }

    public boolean movementFailed(BlockPos pos) {
        Path path = this.entity.getNavigation().getPath();
        return pos != null && this.currentCommand != null && this.currentCommand.type == MimicPathCommandType.GOTO_NEAR_BLOCK && pos.equals((Object)this.currentCommand.pos) && this.repathCooldownTicks > 0 && this.entity.getNavigation().isDone() && (path == null || !path.canReach());
    }

    public boolean isFollowingEntity() {
        return this.currentCommand != null && this.currentCommand.type == MimicPathCommandType.FOLLOW_ENTITY;
    }

    public boolean consumeAvoidanceSprintRequest() {
        boolean requested = this.avoidanceSprintRequest;
        this.avoidanceSprintRequest = false;
        return requested;
    }

    public void beginCatchupRecoveryMonitoring() {
        this.catchupRecoveryMonitoring = true;
        this.catchupOscillationSwaps = 0;
        this.catchupPathFailures = 0;
        this.catchupFailureRequest = false;
    }

    public void endCatchupRecoveryMonitoring() {
        this.catchupRecoveryMonitoring = false;
        this.catchupOscillationSwaps = 0;
        this.catchupPathFailures = 0;
        this.catchupFailureRequest = false;
    }

    public boolean consumeCatchupFailureRequest() {
        boolean requested = this.catchupFailureRequest;
        this.catchupFailureRequest = false;
        return requested;
    }

    public void tick() {
        if (!this.context.isServerSide()) {
            return;
        }
        if (this.currentCommand == null) {
            return;
        }
        if (this.currentCommand.type == MimicPathCommandType.LOOK_AT_ENTITY) {
            this.tickLookAtEntity(this.currentCommand);
            return;
        }
        if (this.currentCommand.canBreakBlocks && (this.currentCommand.type == MimicPathCommandType.FOLLOW_ENTITY || this.currentCommand.type == MimicPathCommandType.GOTO_BLOCK || this.currentCommand.type == MimicPathCommandType.GOTO_NEAR_BLOCK) && this.tickBlockBreaking(this.currentCommand)) {
            return;
        }
        if (this.repathCooldownTicks > 0) {
            --this.repathCooldownTicks;
            return;
        }
        switch (this.currentCommand.type) {
            case GOTO_BLOCK: {
                this.tickGoToBlock(this.currentCommand);
                break;
            }
            case GOTO_NEAR_BLOCK: {
                this.tickGoNearBlock(this.currentCommand);
                break;
            }
            case FOLLOW_ENTITY: {
                this.tickFollowEntity(this.currentCommand);
                break;
            }
            case AVOID_ENTITY: {
                this.tickAvoidEntity(this.currentCommand);
                break;
            }
            case AVOID_POSITION: {
                this.tickAvoidPosition(this.currentCommand);
                break;
            }
            case STOP: {
                this.stop();
                break;
            }
        }
        this.repathCooldownTicks = 10;
    }

    private void tickGoToBlock(MimicPathCommand command) {
        if (command.pos == null) {
            this.stop();
            return;
        }
        BlockPos pos = command.pos;
        if (this.entity.blockPosition().closerThan((Vec3i)pos, (double)command.range)) {
            this.stop();
            return;
        }
        this.entity.getNavigation().moveTo((double)pos.getX() + 0.5, (double)pos.getY(), (double)pos.getZ() + 0.5, command.speed);
    }

    private void tickGoNearBlock(MimicPathCommand command) {
        this.tickGoToBlock(command);
    }

    private void tickFollowEntity(MimicPathCommand command) {
        boolean trackingTargetHidden;
        Entity target = command.target;
        if (target == null || !target.isAlive()) {
            this.stop();
            return;
        }
        double distance = this.entity.distanceTo(target);
        boolean bl = trackingTargetHidden = command.canBreakBlocks && !this.entity.hasLineOfSight(target);
        if (distance > (double)command.range || trackingTargetHidden) {
            boolean accepted = this.entity.getNavigation().moveTo(target, command.speed);
            this.logPathAttempt("FOLLOW_PLAYER", target.blockPosition(), accepted);
        } else {
            this.entity.getNavigation().stop();
        }
    }

    private boolean tickBlockBreaking(MimicPathCommand command) {
        float progressPerTick;
        BlockState state;
        ServerLevel level;
        Vec3 targetPosition;
        block21: {
            block20: {
                targetPosition = this.getDestructiveTargetPosition(command);
                Level level2 = this.entity.level();
                if (!(level2 instanceof ServerLevel)) break block20;
                level = (ServerLevel)level2;
                if (targetPosition != null && level.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)) break block21;
            }
            this.clearBlockBreaking();
            return false;
        }
        if (this.breakingPos == null) {
            if (!this.destructiveFallbackReady()) {
                this.pillarBuildingActive = false;
                this.pillarBuildCooldownTicks = 0;
                return false;
            }
            boolean shouldPillar = this.shouldPillarToward(targetPosition);
            if (!shouldPillar) {
                this.pillarBuildingActive = false;
                this.pillarBuildCooldownTicks = 0;
            }
            if (shouldPillar && this.tickPillarBuilding(level)) {
                return true;
            }
            if (shouldPillar) {
                this.breakingPos = this.findPillarClearanceBlock(level);
                if (this.breakingPos != null) {
                    this.pillarBuildingActive = false;
                }
            }
            if (this.breakingPos == null && !this.entity.horizontalCollision && !this.entity.getNavigation().isDone()) {
                return false;
            }
            if (this.breakingPos == null) {
                this.breakingPos = this.findBlockingTunnelBlock(level, targetPosition);
            }
            if (this.breakingPos == null && this.shouldPillarToward(targetPosition)) {
                this.breakingPos = this.findNearbyBuildingMaterial(level);
            }
            if (this.breakingPos == null) {
                return false;
            }
            BlockState state2 = level.getBlockState(this.breakingPos);
            if (state2.getDestroySpeed((BlockGetter)level, this.breakingPos) < 0.0f) {
                this.breakingPos = null;
                return false;
            }
            this.equipFastestPickaxe(state2);
            this.breakingProgress = 0.0f;
            this.breakingStage = -1;
            this.entity.getNavigation().stop();
        }
        if ((state = level.getBlockState(this.breakingPos)).isAir()) {
            this.clearBlockBreaking();
            this.repathCooldownTicks = 0;
            return false;
        }
        float f = progressPerTick = this.hasPlayerWithin(level, 60.0) ? this.getDestroyProgressPerTick(level, this.breakingPos, state) : 0.2f;
        if (progressPerTick <= 0.0f) {
            this.clearBlockBreaking();
            return false;
        }
        this.entity.getLookControl().setLookAt((double)this.breakingPos.getX() + 0.5, (double)this.breakingPos.getY() + 0.5, (double)this.breakingPos.getZ() + 0.5);
        this.entity.swing(InteractionHand.MAIN_HAND);
        this.breakingProgress += progressPerTick;
        int stage = Math.min(9, (int)(this.breakingProgress * 10.0f));
        if (stage != this.breakingStage) {
            level.destroyBlockProgress(this.entity.getId(), this.breakingPos, stage);
            this.breakingStage = stage;
        }
        if (this.breakingProgress < 1.0f) {
            return true;
        }
        BlockPos completedPos = this.breakingPos;
        ItemStack tool = this.entity.getMainHandItem();
        level.destroyBlockProgress(this.entity.getId(), completedPos, -1);
        List drops = Block.getDrops((BlockState)state, (ServerLevel)level, (BlockPos)completedPos, (BlockEntity)level.getBlockEntity(completedPos), (Entity)this.entity, (ItemStack)tool);
        boolean removed = level.destroyBlock(completedPos, false, (Entity)this.entity);
        if (removed) {
            this.storeDrops(drops);
        }
        if (removed && !tool.isEmpty()) {
            tool.getItem().mineBlock(tool, (Level)level, state, completedPos, (LivingEntity)this.entity);
        }
        this.breakingPos = null;
        this.breakingProgress = 0.0f;
        this.breakingStage = -1;
        this.restoreTemporarilyStowedHand();
        this.repathCooldownTicks = 0;
        this.destructiveFallbackWaitTicks = 0;
        return true;
    }

    private boolean destructiveFallbackReady() {
        Path path = this.entity.getNavigation().getPath();
        if (path != null && !path.isDone() && path.canReach()) {
            this.destructiveFallbackWaitTicks = 0;
            return false;
        }
        if (!this.entity.getNavigation().isDone() && !this.entity.horizontalCollision) {
            this.destructiveFallbackWaitTicks = 0;
            return false;
        }
        ++this.destructiveFallbackWaitTicks;
        return this.destructiveFallbackWaitTicks >= 40;
    }

    private Vec3 getDestructiveTargetPosition(MimicPathCommand command) {
        if (command.target != null && command.target.isAlive()) {
            return command.target.position();
        }
        return command.pos == null ? null : Vec3.atCenterOf((Vec3i)command.pos);
    }

    private BlockPos findBlockingTunnelBlock(ServerLevel level, Vec3 targetPosition) {
        int stepZ;
        Vec3 delta = targetPosition.subtract(this.entity.position());
        double horizontalDistance = Math.sqrt(delta.x * delta.x + delta.z * delta.z);
        if (Math.abs(delta.y) > horizontalDistance) {
            BlockPos vertical;
            BlockPos blockPos = vertical = delta.y > 0.0 ? this.entity.blockPosition().above(2) : this.entity.blockPosition().below();
            if (this.isBlocking(level, vertical)) {
                return vertical;
            }
        }
        int stepX = Math.abs(delta.x) >= Math.abs(delta.z) ? (int)Math.signum(delta.x) : 0;
        int n = stepZ = stepX == 0 ? (int)Math.signum(delta.z) : 0;
        if (stepX == 0 && stepZ == 0) {
            return null;
        }
        BlockPos feet = this.entity.blockPosition().offset(stepX, 0, stepZ);
        BlockPos head = feet.above();
        if (this.isBlocking(level, head)) {
            return head;
        }
        if (this.isBlocking(level, feet)) {
            return feet;
        }
        return null;
    }

    private boolean shouldPillarToward(Vec3 targetPosition) {
        double dz;
        if (targetPosition == null || targetPosition.y - this.entity.getY() < 2.0) {
            return false;
        }
        double dx = targetPosition.x - this.entity.getX();
        return dx * dx + (dz = targetPosition.z - this.entity.getZ()) * dz <= 36.0 && (this.entity.getNavigation().isDone() || this.entity.horizontalCollision);
    }

    private boolean tickPillarBuilding(ServerLevel level) {
        BlockPos placePos = this.entity.blockPosition();
        BlockPos destinationFeet = placePos.above();
        if (!(level.getBlockState(placePos).canBeReplaced() && level.getBlockState(destinationFeet).canBeReplaced() && level.getBlockState(destinationFeet.above()).canBeReplaced())) {
            this.pillarBuildingActive = false;
            return false;
        }
        this.pillarBuildingActive = true;
        this.holdPillarPlacementLook();
        if (this.pillarBuildCooldownTicks > 0) {
            --this.pillarBuildCooldownTicks;
            return true;
        }
        BlockState placement = Blocks.DIRT.defaultBlockState();
        if (placement.getCollisionShape((BlockGetter)level, placePos).isEmpty()) {
            return false;
        }
        this.entity.teleportTo((double)placePos.getX() + 0.5, (double)placePos.getY() + 1.0, (double)placePos.getZ() + 0.5);
        this.entity.swing(InteractionHand.MAIN_HAND);
        level.setBlockAndUpdate(placePos, placement);
        this.pillarBuildCooldownTicks = 9 + this.entity.getRandom().nextInt(6);
        this.repathCooldownTicks = 0;
        return true;
    }

    private BlockPos findPillarClearanceBlock(ServerLevel level) {
        BlockPos feet = this.entity.blockPosition();
        BlockPos nextHeadSpace = feet.above(2);
        if (this.isBlocking(level, nextHeadSpace)) {
            return nextHeadSpace;
        }
        BlockPos nextFeetSpace = feet.above();
        if (this.isBlocking(level, nextFeetSpace)) {
            return nextFeetSpace;
        }
        return null;
    }

    public void applyForcedPillarLook() {
        if (!this.pillarBuildingActive) {
            return;
        }
        this.holdPillarPlacementLook();
        this.entity.xRotO = 90.0f;
        this.entity.setXRot(90.0f);
    }

    private void holdPillarPlacementLook() {
        this.entity.getLookControl().setLookAt(this.entity.getX(), this.entity.getY() - 2.0, this.entity.getZ(), 360.0f, 360.0f);
    }

    private int findPreferredBuildingBlockSlot() {
        int bestSlot = -1;
        int bestScore = Integer.MAX_VALUE;
        SimpleContainer inventory = this.entity.getSequenceInventory();
        for (int slot = 0; slot < inventory.getContainerSize(); ++slot) {
            BlockItem blockItem;
            int score;
            ItemStack stack = inventory.getItem(slot);
            Item item = stack.getItem();
            if (!(item instanceof BlockItem) || (score = this.buildingBlockScore((blockItem = (BlockItem)item).getBlock().defaultBlockState())) >= bestScore) continue;
            bestScore = score;
            bestSlot = slot;
        }
        return bestSlot;
    }

    private int buildingBlockScore(BlockState state) {
        if (!state.canOcclude()) {
            return 100;
        }
        if (state.is(BlockTags.DIRT)) {
            return 0;
        }
        if (state.is(BlockTags.LOGS) || state.is(BlockTags.PLANKS)) {
            return 1;
        }
        if (state.is(Blocks.SAND) || state.is(Blocks.GRAVEL) || state.is(BlockTags.BASE_STONE_OVERWORLD)) {
            return 2;
        }
        if (state.is(Blocks.CRAFTING_TABLE) || state.is(Blocks.BOOKSHELF) || state.hasBlockEntity()) {
            return 100;
        }
        return 10;
    }

    private BlockPos findNearbyBuildingMaterial(ServerLevel level) {
        BlockPos origin = this.entity.blockPosition();
        BlockPos best = null;
        int bestScore = Integer.MAX_VALUE;
        for (BlockPos candidate : BlockPos.betweenClosed((BlockPos)origin.offset(-3, -1, -3), (BlockPos)origin.offset(3, 2, 3))) {
            int score;
            BlockState state;
            if (candidate.equals((Object)origin) || candidate.equals((Object)origin.below()) || (state = level.getBlockState(candidate)).isAir() || state.getDestroySpeed((BlockGetter)level, candidate) < 0.0f || state.requiresCorrectToolForDrops() && !this.hasCorrectPickaxeFor(state) || (score = this.buildingBlockScore(state)) >= 100 || score >= bestScore || !(state.getBlock().asItem() instanceof BlockItem)) continue;
            best = candidate.immutable();
            bestScore = score;
        }
        return best;
    }

    private boolean hasCorrectPickaxeFor(BlockState state) {
        if (this.entity.getMainHandItem().is(ItemTags.PICKAXES) && this.entity.getMainHandItem().isCorrectToolForDrops(state)) {
            return true;
        }
        SimpleContainer inventory = this.entity.getSequenceInventory();
        for (int slot = 0; slot < inventory.getContainerSize(); ++slot) {
            ItemStack stack = inventory.getItem(slot);
            if (!stack.is(ItemTags.PICKAXES) || !stack.isCorrectToolForDrops(state)) continue;
            return true;
        }
        return false;
    }

    private void storeDrops(List<ItemStack> drops) {
        for (ItemStack drop : drops) {
            ItemStack remaining = this.entity.getSequenceInventory().addItem(drop.copy());
            if (remaining.isEmpty()) continue;
            this.entity.spawnAtLocation(remaining);
        }
        this.entity.getSequenceInventory().setChanged();
    }

    private boolean isBlocking(ServerLevel level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        return !state.isAir() && !state.getCollisionShape((BlockGetter)level, pos).isEmpty() && state.getDestroySpeed((BlockGetter)level, pos) >= 0.0f;
    }

    private void equipFastestPickaxe(BlockState state) {
        ItemStack held = this.entity.getMainHandItem();
        int bestSlot = -1;
        float bestSpeed = held.is(ItemTags.PICKAXES) ? this.toolScore(held, state) : -1.0f;
        SimpleContainer inventory = this.entity.getSequenceInventory();
        for (int slot = 0; slot < inventory.getContainerSize(); ++slot) {
            float speed;
            ItemStack candidate = inventory.getItem(slot);
            if (!candidate.is(ItemTags.PICKAXES) || !((speed = this.toolScore(candidate, state)) > bestSpeed)) continue;
            bestSpeed = speed;
            bestSlot = slot;
        }
        if (bestSlot >= 0) {
            ItemStack selected = inventory.getItem(bestSlot);
            inventory.setItem(bestSlot, held);
            this.entity.setItemSlot(EquipmentSlot.MAINHAND, selected);
            inventory.setChanged();
        } else if (bestSpeed < 0.0f && !held.isEmpty()) {
            this.temporarilyStowedMainHand = held;
            this.entity.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
        }
    }

    private float toolScore(ItemStack stack, BlockState state) {
        int efficiencyLevel;
        float score = stack.getDestroySpeed(state);
        if (score > 1.0f && (efficiencyLevel = stack.getEnchantmentLevel((Holder)this.entity.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.EFFICIENCY))) > 0) {
            score += (float)(efficiencyLevel * efficiencyLevel) + 1.0f;
        }
        if (stack.isCorrectToolForDrops(state)) {
            score += 1000.0f;
        }
        return score;
    }

    private float getDestroyProgressPerTick(ServerLevel level, BlockPos pos, BlockState state) {
        float speed;
        float hardness = state.getDestroySpeed((BlockGetter)level, pos);
        if (hardness < 0.0f) {
            return 0.0f;
        }
        if (hardness == 0.0f) {
            return 1.0f;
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
        return speed / hardness / (correctTool ? 30.0f : 100.0f);
    }

    private boolean hasPlayerWithin(ServerLevel level, double radius) {
        double radiusSquared = radius * radius;
        for (ServerPlayer player : level.players()) {
            if (player.isRemoved() || !player.isAlive() || player.isSpectator() || !(player.distanceToSqr((Entity)this.entity) <= radiusSquared)) continue;
            return true;
        }
        return false;
    }

    private void clearBlockBreaking() {
        Level level;
        if (this.breakingPos != null && (level = this.entity.level()) instanceof ServerLevel) {
            ServerLevel level2 = (ServerLevel)level;
            level2.destroyBlockProgress(this.entity.getId(), this.breakingPos, -1);
        }
        this.breakingPos = null;
        this.breakingProgress = 0.0f;
        this.breakingStage = -1;
        this.pillarBuildCooldownTicks = 0;
        this.pillarBuildingActive = false;
        this.destructiveFallbackWaitTicks = 0;
        this.restoreTemporarilyStowedHand();
    }

    private void restoreTemporarilyStowedHand() {
        if (!this.temporarilyStowedMainHand.isEmpty() && this.entity.getMainHandItem().isEmpty()) {
            this.entity.setItemSlot(EquipmentSlot.MAINHAND, this.temporarilyStowedMainHand);
        }
        this.temporarilyStowedMainHand = ItemStack.EMPTY;
    }

    private void tickAvoidEntity(MimicPathCommand command) {
        Entity target = command.target;
        if (target == null || !target.isAlive()) {
            this.stop();
            return;
        }
        Vec3 awayDirection = this.entity.position().subtract(target.position()).normalize();
        if (awayDirection.lengthSqr() < 0.001) {
            awayDirection = new Vec3(this.entity.getRandom().nextDouble() - 0.5, 0.0, this.entity.getRandom().nextDouble() - 0.5).normalize();
        }
        Vec3 destination = this.entity.position().add(awayDirection.scale((double)command.range));
        BlockPos destinationPos = BlockPos.containing((Position)destination);
        this.entity.getLookControl().setLookAt(target);
        boolean accepted = this.entity.getNavigation().moveTo((double)destinationPos.getX() + 0.5, (double)destinationPos.getY(), (double)destinationPos.getZ() + 0.5, command.speed);
        this.logPathAttempt("AVOID_ENTITY", destinationPos, accepted);
    }

    private void tickAvoidPosition(MimicPathCommand command) {
        Vec3 destination;
        if (command.pos == null) {
            this.stop();
            return;
        }
        Vec3 danger = Vec3.atCenterOf((Vec3i)command.pos);
        if (this.avoidanceWaypoint != null && this.avoidanceDanger != null && this.avoidanceDanger.distSqr((Vec3i)command.pos) <= 9.0 && this.avoidanceRange == command.range && !this.entity.getNavigation().isDone()) {
            this.entity.getLookControl().setLookAt(danger.x, danger.y, danger.z);
            return;
        }
        this.avoidanceWaypoint = null;
        this.avoidanceDanger = command.pos.immutable();
        this.avoidanceRange = command.range;
        Vec3 awayDirection = this.entity.position().subtract(danger);
        awayDirection = new Vec3(awayDirection.x, 0.0, awayDirection.z).normalize();
        if (awayDirection.lengthSqr() < 0.001) {
            awayDirection = new Vec3(this.entity.getRandom().nextDouble() - 0.5, 0.0, this.entity.getRandom().nextDouble() - 0.5).normalize();
        }
        if ((destination = DefaultRandomPos.getPosAway((PathfinderMob)this.entity, (int)command.range, (int)Math.min(7, command.range), (Vec3)danger)) == null) {
            destination = this.entity.position().add(awayDirection.scale((double)command.range));
            LOGGER.warn("[Spatial Audio Path Debug] Entity {} found no navigable random escape point away from {}; using direct fallback {}", (Object)this.entity.getUUID(), (Object)danger, (Object)destination);
        }
        this.entity.getLookControl().setLookAt(danger.x, danger.y, danger.z);
        boolean accepted = this.entity.getNavigation().moveTo(destination.x, destination.y, destination.z, command.speed);
        Path escapePath = this.entity.getNavigation().getPath();
        if (escapePath != null && escapePath.getEndNode() != null) {
            this.avoidanceWaypoint = escapePath.getEndNode().asBlockPos();
        } else if (accepted) {
            this.avoidanceWaypoint = BlockPos.containing((Position)destination);
        }
        this.logPathAttempt("AVOID_POSITION", BlockPos.containing((Position)destination), accepted);
    }

    private void clearAvoidanceWaypoint() {
        this.avoidanceWaypoint = null;
        this.avoidanceDanger = null;
        this.avoidanceRange = 0;
    }

    private void logPathAttempt(String reason, BlockPos requestedTarget, boolean accepted) {
        Path path = this.entity.getNavigation().getPath();
        boolean targetChunkLoaded = this.entity.level().hasChunkAt(requestedTarget);
        if (path == null) {
            if (this.catchupRecoveryMonitoring && "FOLLOW_PLAYER".equals(reason) && ++this.catchupPathFailures >= 3) {
                this.catchupFailureRequest = true;
                this.catchupPathFailures = 0;
            }
            if (this.entity.level().getGameTime() >= this.nextPathFailureLogTick) {
                LOGGER.warn("[Spatial Audio Path Debug] Entity {} {} path failed: from={}, requestedTarget={}, accepted={}, targetChunkLoaded={}", (Object)this.entity.getUUID(), (Object)reason, (Object)this.entity.blockPosition(), (Object)requestedTarget, (Object)accepted, (Object)targetChunkLoaded);
                this.nextPathFailureLogTick = this.entity.level().getGameTime() + 40L;
            }
            return;
        }
        if ("FOLLOW_PLAYER".equals(reason)) {
            this.catchupPathFailures = 0;
        }
        BlockPos nextNode = path.isDone() ? null : path.getNextNodePos();
        BlockPos endNode = path.getEndNode() == null ? null : path.getEndNode().asBlockPos();
        LOGGER.info("[Spatial Audio Path Debug] Entity {} {} repath: from={}, requestedTarget={}, accepted={}, canReach={}, nodes={}, nextNode={}, endNode={}, targetDistance={}, targetChunkLoaded={}", new Object[]{this.entity.getUUID(), reason, this.entity.blockPosition(), requestedTarget, accepted, path.canReach(), path.getNodeCount(), nextNode, endNode, Float.valueOf(path.getDistToTarget()), targetChunkLoaded});
        if (nextNode != null && this.debugPreviousNextNode != null && nextNode.equals((Object)this.debugPreviousNextNode) && !nextNode.equals((Object)this.debugLastNextNode)) {
            LOGGER.warn("[Spatial Audio Path Debug] Entity {} possible A-B-A corridor oscillation: {} -> {} -> {} while {}", (Object)this.entity.getUUID(), (Object)this.debugPreviousNextNode, (Object)this.debugLastNextNode, (Object)nextNode, (Object)reason);
            if ("AVOID_POSITION".equals(reason) || "AVOID_ENTITY".equals(reason)) {
                ++this.avoidanceOscillationSwaps;
                if (this.avoidanceOscillationSwaps >= 5) {
                    this.avoidanceSprintRequest = true;
                    this.avoidanceOscillationSwaps = 0;
                }
            } else if (this.catchupRecoveryMonitoring && "FOLLOW_PLAYER".equals(reason)) {
                ++this.catchupOscillationSwaps;
                if (this.catchupOscillationSwaps >= 5) {
                    this.catchupFailureRequest = true;
                    this.catchupOscillationSwaps = 0;
                }
            }
        }
        this.debugPreviousNextNode = this.debugLastNextNode;
        this.debugLastNextNode = nextNode;
    }

    private void tickLookAtEntity(MimicPathCommand command) {
        Entity target = command.target;
        if (target == null || !target.isAlive()) {
            this.stop();
            return;
        }
        this.entity.getNavigation().stop();
        this.entity.getLookControl().setLookAt(target);
        --this.lookTicksRemaining;
        if (this.lookTicksRemaining <= 0) {
            this.stop();
        }
    }
}
