/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.network.chat.Component
 *  net.minecraft.network.protocol.common.custom.CustomPacketPayload
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.world.entity.player.Player
 *  net.neoforged.neoforge.network.PacketDistributor
 *  net.neoforged.neoforge.network.handling.IPayloadContext
 */
package com.jim.mimic.network.server;

import com.jim.mimic.network.payload.ClientboundProximityRadiusPayload;
import com.jim.mimic.network.payload.ServerboundProximityRadiusPayload;
import com.jim.mimic.setup.MimicSetupStore;
import java.io.IOException;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public final class ProximityHandler {
    private ProximityHandler() {
    }

    public static void handle(ServerboundProximityRadiusPayload payload, IPayloadContext context) {
        Player player = context.player();
        if (!(player instanceof ServerPlayer)) {
            return;
        }
        ServerPlayer player2 = (ServerPlayer)player;
        context.enqueueWork(() -> {
            int requested = payload.radius();
            if (requested != 0) {
                if (!player2.createCommandSourceStack().hasPermission(2)) {
                    player2.displayClientMessage((Component)Component.literal((String)"You must be a server moderator to change the voice proximity range."), false);
                } else if (requested < 20 || requested > 50) {
                    player2.displayClientMessage((Component)Component.literal((String)"Voice proximity range must be between 20 and 50 blocks."), false);
                } else {
                    try {
                        MimicSetupStore.setProximityVoiceRadius(requested);
                        player2.displayClientMessage((Component)Component.literal((String)("Voice proximity range set to " + requested + " blocks.")), false);
                    }
                    catch (IOException error) {
                        player2.displayClientMessage((Component)Component.literal((String)"Could not save the voice proximity range."), false);
                    }
                }
            }
            PacketDistributor.sendToPlayer((ServerPlayer)player2, (CustomPacketPayload)new ClientboundProximityRadiusPayload(MimicSetupStore.getProximityVoiceRadius()), (CustomPacketPayload[])new CustomPacketPayload[0]);
        });
    }
}
