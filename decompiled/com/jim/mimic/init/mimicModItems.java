/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.world.item.BlockItem
 *  net.minecraft.world.item.Item
 *  net.minecraft.world.item.Item$Properties
 *  net.minecraft.world.level.block.Block
 *  net.neoforged.neoforge.common.DeferredSpawnEggItem
 *  net.neoforged.neoforge.registries.DeferredItem
 *  net.neoforged.neoforge.registries.DeferredRegister
 *  net.neoforged.neoforge.registries.DeferredRegister$Items
 */
package com.jim.mimic.init;

import com.jim.mimic.init.mimicModBlocks;
import com.jim.mimic.init.mimicModEntities;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public class mimicModItems {
    public static final DeferredRegister.Items REGISTRY = DeferredRegister.createItems((String)"mimic");
    public static final DeferredItem<Item> mimicV_3_SPAWN_EGG = REGISTRY.register("mimicv_3_spawn_egg", () -> new DeferredSpawnEggItem(mimicModEntities.mimicV_3, -1, -256, new Item.Properties()));
    public static final DeferredItem<Item> PAULASAURUS_SPAWN_EGG = REGISTRY.register("paulasaurus_spawn_egg", () -> new DeferredSpawnEggItem(mimicModEntities.PAULASAURUS, 526344, 0xE8E8E8, new Item.Properties()));
    public static final DeferredItem<Item> BASIC_STEVE_SPAWN_EGG = REGISTRY.register("basic_steve_spawn_egg", () -> new DeferredSpawnEggItem(mimicModEntities.BASIC_STEVE, 2977418, 12089681, new Item.Properties()));
    public static final DeferredItem<BlockItem> RED_GLOW_BLOCK = REGISTRY.register("red_glow_block", () -> new BlockItem((Block)mimicModBlocks.RED_GLOW_BLOCK.get(), new Item.Properties()));
    public static final DeferredItem<BlockItem> GREEN_GLOW_BLOCK = REGISTRY.register("green_glow_block", () -> new BlockItem((Block)mimicModBlocks.GREEN_GLOW_BLOCK.get(), new Item.Properties()));
    public static final DeferredItem<BlockItem> BLUE_GLOW_BLOCK = REGISTRY.register("blue_glow_block", () -> new BlockItem((Block)mimicModBlocks.BLUE_GLOW_BLOCK.get(), new Item.Properties()));
    public static final DeferredItem<BlockItem> YELLOW_GLOW_BLOCK = REGISTRY.register("yellow_glow_block", () -> new BlockItem((Block)mimicModBlocks.YELLOW_GLOW_BLOCK.get(), new Item.Properties()));
    public static final DeferredItem<BlockItem> ORANGE_GLOW_BLOCK = REGISTRY.register("orange_glow_block", () -> new BlockItem((Block)mimicModBlocks.ORANGE_GLOW_BLOCK.get(), new Item.Properties()));
    public static final DeferredItem<BlockItem> PURPLE_GLOW_BLOCK = REGISTRY.register("purple_glow_block", () -> new BlockItem((Block)mimicModBlocks.PURPLE_GLOW_BLOCK.get(), new Item.Properties()));
    public static final DeferredItem<BlockItem> PINK_GLOW_BLOCK = REGISTRY.register("pink_glow_block", () -> new BlockItem((Block)mimicModBlocks.PINK_GLOW_BLOCK.get(), new Item.Properties()));
}
