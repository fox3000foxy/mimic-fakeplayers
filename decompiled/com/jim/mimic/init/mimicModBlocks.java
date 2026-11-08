/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.world.level.block.Block
 *  net.minecraft.world.level.block.SoundType
 *  net.minecraft.world.level.block.state.BlockBehaviour$Properties
 *  net.minecraft.world.level.material.MapColor
 *  net.neoforged.neoforge.registries.DeferredBlock
 *  net.neoforged.neoforge.registries.DeferredRegister
 *  net.neoforged.neoforge.registries.DeferredRegister$Blocks
 */
package com.jim.mimic.init;

import com.jim.mimic.block.RedGlowBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class mimicModBlocks {
    public static final DeferredRegister.Blocks REGISTRY = DeferredRegister.createBlocks((String)"mimic");
    public static final DeferredBlock<Block> RED_GLOW_BLOCK = mimicModBlocks.registerGlowBlock("red_glow_block", MapColor.FIRE);
    public static final DeferredBlock<Block> GREEN_GLOW_BLOCK = mimicModBlocks.registerGlowBlock("green_glow_block", MapColor.COLOR_GREEN);
    public static final DeferredBlock<Block> BLUE_GLOW_BLOCK = mimicModBlocks.registerGlowBlock("blue_glow_block", MapColor.COLOR_BLUE);
    public static final DeferredBlock<Block> YELLOW_GLOW_BLOCK = mimicModBlocks.registerGlowBlock("yellow_glow_block", MapColor.COLOR_YELLOW);
    public static final DeferredBlock<Block> ORANGE_GLOW_BLOCK = mimicModBlocks.registerGlowBlock("orange_glow_block", MapColor.COLOR_ORANGE);
    public static final DeferredBlock<Block> PURPLE_GLOW_BLOCK = mimicModBlocks.registerGlowBlock("purple_glow_block", MapColor.COLOR_PURPLE);
    public static final DeferredBlock<Block> PINK_GLOW_BLOCK = mimicModBlocks.registerGlowBlock("pink_glow_block", MapColor.COLOR_PINK);

    private static DeferredBlock<Block> registerGlowBlock(String name, MapColor mapColor) {
        return REGISTRY.register(name, () -> new RedGlowBlock(BlockBehaviour.Properties.of().mapColor(mapColor).strength(1.5f).sound(SoundType.GLASS).lightLevel(state -> 15)));
    }

    private mimicModBlocks() {
    }
}
