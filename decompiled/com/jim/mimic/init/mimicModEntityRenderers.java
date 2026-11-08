/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.world.entity.EntityType
 *  net.minecraft.world.level.ItemLike
 *  net.minecraft.world.level.block.Block
 *  net.minecraft.world.level.block.entity.BlockEntityType
 *  net.neoforged.api.distmarker.Dist
 *  net.neoforged.bus.api.SubscribeEvent
 *  net.neoforged.fml.common.EventBusSubscriber
 *  net.neoforged.fml.common.EventBusSubscriber$Bus
 *  net.neoforged.neoforge.client.event.EntityRenderersEvent$RegisterRenderers
 *  net.neoforged.neoforge.client.event.RegisterColorHandlersEvent$Block
 *  net.neoforged.neoforge.client.event.RegisterColorHandlersEvent$Item
 */
package com.jim.mimic.init;

import com.jim.mimic.client.renderer.BasicSteveRenderer;
import com.jim.mimic.client.renderer.MrBugPlayerModelRenderer;
import com.jim.mimic.client.renderer.MrBugRenderer;
import com.jim.mimic.client.renderer.MrBugTentaclesRenderer;
import com.jim.mimic.client.renderer.PaulasaurusRenderer;
import com.jim.mimic.client.renderer.PlayerDummyWideRenderer;
import com.jim.mimic.client.renderer.RedGlowBlockEntityRenderer;
import com.jim.mimic.client.renderer.mimicv3Renderer;
import com.jim.mimic.init.mimicModBlockEntities;
import com.jim.mimic.init.mimicModBlocks;
import com.jim.mimic.init.mimicModEntities;
import com.jim.mimic.init.mimicModItems;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;

@EventBusSubscriber(bus=EventBusSubscriber.Bus.MOD, value={Dist.CLIENT})
public class mimicModEntityRenderers {
    private static final int RED_GRASS_COLOR = 14164000;
    private static final int GREEN_GRASS_COLOR = 2152528;
    private static final int BLUE_GRASS_COLOR = 2130136;
    private static final int YELLOW_GRASS_COLOR = 15259680;
    private static final int ORANGE_GRASS_COLOR = 15761440;
    private static final int PURPLE_GRASS_COLOR = 9576664;
    private static final int PINK_GRASS_COLOR = 15745184;

    @SubscribeEvent
    public static void registerBlockColors(RegisterColorHandlersEvent.Block event) {
        event.register((state, level, position, tintIndex) -> tintIndex == 0 ? 14164000 : 0xFFFFFF, new Block[]{(Block)mimicModBlocks.RED_GLOW_BLOCK.get()});
        event.register((state, level, position, tintIndex) -> tintIndex == 0 ? 2152528 : 0xFFFFFF, new Block[]{(Block)mimicModBlocks.GREEN_GLOW_BLOCK.get()});
        event.register((state, level, position, tintIndex) -> tintIndex == 0 ? 2130136 : 0xFFFFFF, new Block[]{(Block)mimicModBlocks.BLUE_GLOW_BLOCK.get()});
        event.register((state, level, position, tintIndex) -> tintIndex == 0 ? 15259680 : 0xFFFFFF, new Block[]{(Block)mimicModBlocks.YELLOW_GLOW_BLOCK.get()});
        event.register((state, level, position, tintIndex) -> tintIndex == 0 ? 15761440 : 0xFFFFFF, new Block[]{(Block)mimicModBlocks.ORANGE_GLOW_BLOCK.get()});
        event.register((state, level, position, tintIndex) -> tintIndex == 0 ? 9576664 : 0xFFFFFF, new Block[]{(Block)mimicModBlocks.PURPLE_GLOW_BLOCK.get()});
        event.register((state, level, position, tintIndex) -> tintIndex == 0 ? 15745184 : 0xFFFFFF, new Block[]{(Block)mimicModBlocks.PINK_GLOW_BLOCK.get()});
    }

    @SubscribeEvent
    public static void registerItemColors(RegisterColorHandlersEvent.Item event) {
        event.register((stack, tintIndex) -> tintIndex == 0 ? 14164000 : 0xFFFFFF, new ItemLike[]{(ItemLike)mimicModItems.RED_GLOW_BLOCK.get()});
        event.register((stack, tintIndex) -> tintIndex == 0 ? 2152528 : 0xFFFFFF, new ItemLike[]{(ItemLike)mimicModItems.GREEN_GLOW_BLOCK.get()});
        event.register((stack, tintIndex) -> tintIndex == 0 ? 2130136 : 0xFFFFFF, new ItemLike[]{(ItemLike)mimicModItems.BLUE_GLOW_BLOCK.get()});
        event.register((stack, tintIndex) -> tintIndex == 0 ? 15259680 : 0xFFFFFF, new ItemLike[]{(ItemLike)mimicModItems.YELLOW_GLOW_BLOCK.get()});
        event.register((stack, tintIndex) -> tintIndex == 0 ? 15761440 : 0xFFFFFF, new ItemLike[]{(ItemLike)mimicModItems.ORANGE_GLOW_BLOCK.get()});
        event.register((stack, tintIndex) -> tintIndex == 0 ? 9576664 : 0xFFFFFF, new ItemLike[]{(ItemLike)mimicModItems.PURPLE_GLOW_BLOCK.get()});
        event.register((stack, tintIndex) -> tintIndex == 0 ? 15745184 : 0xFFFFFF, new ItemLike[]{(ItemLike)mimicModItems.PINK_GLOW_BLOCK.get()});
    }

    @SubscribeEvent
    public static void registerEntityRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer((EntityType)mimicModEntities.mimicV_3.get(), mimicv3Renderer::new);
        event.registerEntityRenderer((EntityType)mimicModEntities.PAULASAURUS.get(), PaulasaurusRenderer::new);
        event.registerEntityRenderer((EntityType)mimicModEntities.PLAYER_DUMMY_WIDE.get(), PlayerDummyWideRenderer::new);
        event.registerEntityRenderer((EntityType)mimicModEntities.BASIC_STEVE.get(), BasicSteveRenderer::new);
        event.registerEntityRenderer((EntityType)mimicModEntities.MRBUG.get(), MrBugRenderer::new);
        event.registerEntityRenderer((EntityType)mimicModEntities.MRBUG_PLAYER_MODEL.get(), MrBugPlayerModelRenderer::new);
        event.registerEntityRenderer((EntityType)mimicModEntities.MRBUG_TENTACLES.get(), MrBugTentaclesRenderer::new);
        event.registerBlockEntityRenderer((BlockEntityType)mimicModBlockEntities.RED_GLOW.get(), RedGlowBlockEntityRenderer::new);
    }
}
