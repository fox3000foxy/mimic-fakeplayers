/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  baritone.api.BaritoneAPI
 *  net.minecraft.client.Minecraft
 *  net.neoforged.api.distmarker.Dist
 *  net.neoforged.bus.api.SubscribeEvent
 *  net.neoforged.fml.common.EventBusSubscriber
 *  net.neoforged.fml.common.EventBusSubscriber$Bus
 *  net.neoforged.fml.event.lifecycle.FMLClientSetupEvent
 */
package com.jim.mimic;

import baritone.api.BaritoneAPI;
import java.util.Locale;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;

@EventBusSubscriber(modid="jimsmineshaft", bus=EventBusSubscriber.Bus.MOD, value={Dist.CLIENT})
static class mimic.ClientModEvents {
    mimic.ClientModEvents() {
    }

    @SubscribeEvent
    static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            LOGGER.info("HELLO FROM CLIENT SETUP");
            LOGGER.info("MINECRAFT NAME >> {}", (Object)Minecraft.getInstance().getUser().getName());
            Consumer baritoneLogger = (Consumer)BaritoneAPI.getSettings().logger.value;
            BaritoneAPI.getSettings().logger.value = message -> {
                String text = message.getString().trim();
                String normalized = text.toLowerCase(Locale.ROOT);
                if (normalized.equals("position saved.") || normalized.equals("[baritone] position saved.") || normalized.equals("death position saved.") || normalized.equals("[baritone] death position saved.")) {
                    return;
                }
                baritoneLogger.accept(message);
            };
        });
    }
}
