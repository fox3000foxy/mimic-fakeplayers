/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.platform.InputConstants$Type
 *  net.minecraft.client.KeyMapping
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.screens.Screen
 *  net.minecraft.network.protocol.common.custom.CustomPacketPayload
 *  net.neoforged.api.distmarker.Dist
 *  net.neoforged.bus.api.SubscribeEvent
 *  net.neoforged.fml.common.EventBusSubscriber
 *  net.neoforged.fml.common.EventBusSubscriber$Bus
 *  net.neoforged.neoforge.client.event.ClientTickEvent$Post
 *  net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent
 *  net.neoforged.neoforge.network.PacketDistributor
 */
package com.jim.mimic.client;

import com.jim.mimic.client.screen.MicrophoneSettingsScreen;
import com.jim.mimic.network.payload.ToggleMovementRecordingPayload;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.network.PacketDistributor;

public final class MicrophoneSettingsKey {
    private static final KeyMapping OPEN_MIC_SETTINGS = new KeyMapping("key.mimic.microphone_settings", InputConstants.Type.KEYSYM, 76, "key.categories.mimic");
    private static final KeyMapping TOGGLE_MOVEMENT_RECORDING = new KeyMapping("key.mimic.toggle_movement_recording", InputConstants.Type.KEYSYM, 91, "key.categories.mimic");

    private MicrophoneSettingsKey() {
    }

    @EventBusSubscriber(modid="jimsmineshaft", value={Dist.CLIENT})
    public static final class GameEvents {
        @SubscribeEvent
        public static void clientTick(ClientTickEvent.Post event) {
            Minecraft minecraft;
            while (OPEN_MIC_SETTINGS.consumeClick()) {
                minecraft = Minecraft.getInstance();
                minecraft.setScreen((Screen)new MicrophoneSettingsScreen());
            }
            while (TOGGLE_MOVEMENT_RECORDING.consumeClick()) {
                minecraft = Minecraft.getInstance();
                if (minecraft.player == null || minecraft.getConnection() == null) continue;
                PacketDistributor.sendToServer((CustomPacketPayload)new ToggleMovementRecordingPayload(), (CustomPacketPayload[])new CustomPacketPayload[0]);
            }
        }
    }

    @EventBusSubscriber(modid="jimsmineshaft", value={Dist.CLIENT}, bus=EventBusSubscriber.Bus.MOD)
    public static final class ModEvents {
        @SubscribeEvent
        public static void registerKeys(RegisterKeyMappingsEvent event) {
            event.register(OPEN_MIC_SETTINGS);
            event.register(TOGGLE_MOVEMENT_RECORDING);
        }
    }
}
