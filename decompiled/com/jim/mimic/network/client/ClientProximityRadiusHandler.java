/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.screens.Screen
 *  net.neoforged.neoforge.network.handling.IPayloadContext
 */
package com.jim.mimic.network.client;

import com.jim.mimic.client.screen.MicrophoneSettingsScreen;
import com.jim.mimic.network.payload.ClientboundProximityRadiusPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public final class ClientProximityRadiusHandler {
    private ClientProximityRadiusHandler() {
    }

    public static void handle(ClientboundProximityRadiusPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            Screen patt0$temp = Minecraft.getInstance().screen;
            if (patt0$temp instanceof MicrophoneSettingsScreen) {
                MicrophoneSettingsScreen screen = (MicrophoneSettingsScreen)patt0$temp;
                screen.setProximityRadius(payload.radius());
            }
        });
    }
}
