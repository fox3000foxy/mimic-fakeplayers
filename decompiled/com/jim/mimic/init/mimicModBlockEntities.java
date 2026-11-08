/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.core.registries.Registries
 *  net.minecraft.resources.ResourceKey
 *  net.minecraft.world.level.block.Block
 *  net.minecraft.world.level.block.entity.BlockEntityType
 *  net.minecraft.world.level.block.entity.BlockEntityType$Builder
 *  net.neoforged.neoforge.registries.DeferredHolder
 *  net.neoforged.neoforge.registries.DeferredRegister
 */
package com.jim.mimic.init;

import com.jim.mimic.block.entity.RedGlowBlockEntity;
import com.jim.mimic.init.mimicModBlocks;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class mimicModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> REGISTRY = DeferredRegister.create((ResourceKey)Registries.BLOCK_ENTITY_TYPE, (String)"mimic");
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<RedGlowBlockEntity>> RED_GLOW = REGISTRY.register("red_glow", () -> BlockEntityType.Builder.of(RedGlowBlockEntity::new, (Block[])new Block[]{(Block)mimicModBlocks.RED_GLOW_BLOCK.get(), (Block)mimicModBlocks.GREEN_GLOW_BLOCK.get(), (Block)mimicModBlocks.BLUE_GLOW_BLOCK.get(), (Block)mimicModBlocks.YELLOW_GLOW_BLOCK.get(), (Block)mimicModBlocks.ORANGE_GLOW_BLOCK.get(), (Block)mimicModBlocks.PURPLE_GLOW_BLOCK.get(), (Block)mimicModBlocks.PINK_GLOW_BLOCK.get()}).build(null));

    private mimicModBlockEntities() {
    }
}
