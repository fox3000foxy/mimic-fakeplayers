/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.network.protocol.common.custom.CustomPacketPayload
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.server.level.ServerPlayer
 *  net.neoforged.neoforge.network.PacketDistributor
 *  org.apache.logging.log4j.LogManager
 *  org.apache.logging.log4j.Logger
 */
package com.jim.mimic.network.server;

import com.jim.mimic.network.payload.ClientboundAudioFilePayload;
import com.jim.mimic.network.payload.ClientboundPlayMimicAudioPayload;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class AudioSender {
    private static final Logger LOGGER = LogManager.getLogger();

    public static void sendGeneratedClipToNearbyPlayers(ServerLevel level, double x, double y, double z, UUID audioOwner, String fileName, byte[] data) {
        for (ServerPlayer player : level.players()) {
            PacketDistributor.sendToPlayer((ServerPlayer)player, (CustomPacketPayload)new ClientboundAudioFilePayload(audioOwner, fileName, data), (CustomPacketPayload[])new CustomPacketPayload[0]);
            PacketDistributor.sendToPlayer((ServerPlayer)player, (CustomPacketPayload)new ClientboundPlayMimicAudioPayload(player.getX(), player.getY(), player.getZ(), -1, audioOwner.toString(), fileName), (CustomPacketPayload[])new CustomPacketPayload[0]);
        }
    }

    public static void sendGeneratedClipAtPosition(ServerLevel level, double x, double y, double z, UUID audioOwner, String fileName, byte[] data) {
        for (ServerPlayer player : level.players()) {
            PacketDistributor.sendToPlayer((ServerPlayer)player, (CustomPacketPayload)new ClientboundAudioFilePayload(audioOwner, fileName, data), (CustomPacketPayload[])new CustomPacketPayload[0]);
            PacketDistributor.sendToPlayer((ServerPlayer)player, (CustomPacketPayload)new ClientboundPlayMimicAudioPayload(x, y, z, -1, audioOwner.toString(), fileName), (CustomPacketPayload[])new CustomPacketPayload[0]);
        }
    }

    public static void sendClipToNearbyPlayers(ServerLevel level, double x, double y, double z, int sourceEntityId, String playerUuid, String fileName, Path serverAudioPath) {
        byte[] audioData;
        UUID audioOwner;
        double maxDistanceSq = 4096.0;
        try {
            audioOwner = UUID.fromString(playerUuid);
            audioData = Files.readAllBytes(serverAudioPath);
        }
        catch (IOException | IllegalArgumentException exception) {
            LOGGER.error("Could not prepare mimic audio {} from {} for client playback", (Object)fileName, (Object)serverAudioPath, (Object)exception);
            return;
        }
        for (ServerPlayer player : level.players()) {
            if (!(player.distanceToSqr(x, y, z) <= maxDistanceSq)) continue;
            PacketDistributor.sendToPlayer((ServerPlayer)player, (CustomPacketPayload)new ClientboundAudioFilePayload(audioOwner, fileName, audioData), (CustomPacketPayload[])new CustomPacketPayload[0]);
            PacketDistributor.sendToPlayer((ServerPlayer)player, (CustomPacketPayload)new ClientboundPlayMimicAudioPayload(x, y, z, sourceEntityId, playerUuid, fileName), (CustomPacketPayload[])new CustomPacketPayload[0]);
        }
    }
}
