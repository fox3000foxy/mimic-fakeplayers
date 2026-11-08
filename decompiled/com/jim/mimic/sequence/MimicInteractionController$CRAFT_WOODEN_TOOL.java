/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.core.BlockPos
 *  net.minecraft.core.Direction
 *  net.minecraft.core.Direction$Plane
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.tags.BlockTags
 *  net.minecraft.tags.ItemTags
 *  net.minecraft.util.Mth
 *  net.minecraft.world.InteractionHand
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.entity.item.ItemEntity
 *  net.minecraft.world.item.BlockItem
 *  net.minecraft.world.item.Item
 *  net.minecraft.world.item.ItemStack
 *  net.minecraft.world.item.Items
 *  net.minecraft.world.level.BlockGetter
 *  net.minecraft.world.level.ItemLike
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.level.block.Blocks
 *  net.minecraft.world.level.block.state.BlockState
 *  net.minecraft.world.phys.AABB
 *  org.apache.logging.log4j.LogManager
 *  org.apache.logging.log4j.Logger
 */
package com.jim.mimic.sequence;

import com.jim.mimic.entity.mimicv3Entity;
import com.jim.mimic.pathing.command.MimicPathCommand;
import java.util.Comparator;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public static final class MimicInteractionController.CRAFT_WOODEN_TOOL {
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

    public MimicInteractionController.CRAFT_WOODEN_TOOL(mimicv3Entity entity) {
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
