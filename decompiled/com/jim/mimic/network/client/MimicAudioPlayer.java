/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.neoforged.neoforge.network.handling.IPayloadContext
 */
package com.jim.mimic.network.client;

import com.jim.mimic.network.client.DiskOggPlayer;
import com.jim.mimic.network.payload.ClientboundPlayMimicAudioPayload;
import java.nio.file.Path;
import net.minecraft.client.Minecraft;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public class MimicAudioPlayer {
    public static void handle(ClientboundPlayMimicAudioPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            Path clipPath = Minecraft.getInstance().gameDirectory.toPath().resolve("config").resolve("jimsmineshaft").resolve("received_audio").resolve(payload.playerUuid()).resolve(payload.fileName());
            DiskOggPlayer.playAudioAt(clipPath, payload.x(), payload.y(), payload.z(), payload.sourceEntityId());
        });
    }
}
