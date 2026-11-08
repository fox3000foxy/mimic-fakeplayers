/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.screens.Screen
 *  net.minecraft.network.protocol.common.custom.CustomPacketPayload
 *  net.neoforged.api.distmarker.Dist
 *  net.neoforged.bus.api.SubscribeEvent
 *  net.neoforged.fml.common.EventBusSubscriber
 *  net.neoforged.neoforge.client.event.ClientTickEvent$Post
 *  net.neoforged.neoforge.network.PacketDistributor
 */
package com.jim.mimic.client;

import com.jim.mimic.client.screen.MicrophoneSettingsScreen;
import com.jim.mimic.network.payload.ToggleMovementRecordingPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

@EventBusSubscriber(modid="jimsmineshaft", value={Dist.CLIENT})
public static final class MicrophoneSettingsKey.GameEvents {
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
