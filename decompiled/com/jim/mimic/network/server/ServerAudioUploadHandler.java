/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.network.protocol.common.custom.CustomPacketPayload
 *  net.minecraft.server.MinecraftServer
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.player.Player
 *  net.neoforged.fml.loading.FMLPaths
 *  net.neoforged.neoforge.network.PacketDistributor
 *  net.neoforged.neoforge.network.handling.IPayloadContext
 *  org.apache.logging.log4j.LogManager
 *  org.apache.logging.log4j.Logger
 */
package com.jim.mimic.network.server;

import com.jim.mimic.compat.PlayerKidnapping;
import com.jim.mimic.entity.mimicv3Entity;
import com.jim.mimic.network.payload.AudioChunkPayload;
import com.jim.mimic.network.payload.BeginAudioUploadPayload;
import com.jim.mimic.network.payload.ClientboundAudioFilePayload;
import com.jim.mimic.network.payload.EndAudioUploadPayload;
import com.jim.mimic.network.server.UploadBuffer;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.attribute.FileAttribute;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ServerAudioUploadHandler {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final Map<String, UploadBuffer> ACTIVE_UPLOADS = new ConcurrentHashMap<String, UploadBuffer>();
    private static final double LOUD_NOISE_THRESHOLD_DBFS = -12.0;
    private static final double LOUD_NOISE_REACTION_RANGE = 20.0;

    public static void handleBegin(BeginAudioUploadPayload payload, IPayloadContext context) {
        Player player = context.player();
        if (!(player instanceof ServerPlayer)) {
            return;
        }
        ServerPlayer player2 = (ServerPlayer)player;
        String safeFileName = ServerAudioUploadHandler.sanitizeFileName(payload.fileName());
        ACTIVE_UPLOADS.put(payload.uploadId(), new UploadBuffer(player2.getUUID(), safeFileName, payload.peakDecibels()));
        LOGGER.info("Started audio upload {} from {}", (Object)payload.uploadId(), (Object)player2.getUUID());
    }

    public static void handleChunk(AudioChunkPayload payload, IPayloadContext context) {
        UploadBuffer buffer = ACTIVE_UPLOADS.get(payload.uploadId());
        if (buffer == null) {
            return;
        }
        buffer.addChunk(payload.index(), payload.data());
    }

    public static void handleEnd(EndAudioUploadPayload payload, IPayloadContext context) {
        Player player = context.player();
        if (!(player instanceof ServerPlayer)) {
            return;
        }
        ServerPlayer player2 = (ServerPlayer)player;
        UploadBuffer buffer = ACTIVE_UPLOADS.remove(payload.uploadId());
        if (buffer == null) {
            return;
        }
        MinecraftServer server = player2.getServer();
        context.enqueueWork(() -> ServerAudioUploadHandler.saveUpload(buffer, server)).exceptionally(error -> {
            LOGGER.error("Failed to save audio upload {}", (Object)payload.uploadId(), error);
            return null;
        });
    }

    private static void saveUpload(UploadBuffer buffer, MinecraftServer server) {
        try {
            Path baseDir = FMLPaths.CONFIGDIR.get().resolve("jimsmineshaft").resolve(buffer.playerUuid().toString());
            Files.createDirectories(baseDir, new FileAttribute[0]);
            Path outputFile = baseDir.resolve(buffer.fileName());
            Files.write(outputFile, buffer.toByteArray(), new OpenOption[0]);
            LOGGER.info("Saved uploaded audio to {}", (Object)outputFile);
            PlayerKidnapping.noteAudioClip(buffer.playerUuid(), server);
            ServerAudioUploadHandler.notifyNearbyMimicsOfLoudNoise(buffer, server);
            byte[] data = Files.readAllBytes(outputFile);
            PacketDistributor.sendToAllPlayers((CustomPacketPayload)new ClientboundAudioFilePayload(buffer.playerUuid(), buffer.fileName(), data), (CustomPacketPayload[])new CustomPacketPayload[0]);
        }
        catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private static void notifyNearbyMimicsOfLoudNoise(UploadBuffer buffer, MinecraftServer server) {
        if (server == null || !Double.isFinite(buffer.peakDecibels()) || buffer.peakDecibels() < -12.0) {
            return;
        }
        ServerPlayer speaker = server.getPlayerList().getPlayer(buffer.playerUuid());
        if (speaker == null || !speaker.isAlive() || speaker.isSpectator()) {
            return;
        }
        double rangeSquared = 400.0;
        for (Entity loaded : speaker.serverLevel().getAllEntities()) {
            mimicv3Entity mimic;
            if (!(loaded instanceof mimicv3Entity) || !(mimic = (mimicv3Entity)loaded).isAlive() || mimic.isRemoved() || mimic.distanceToSqr((Entity)speaker) > rangeSquared) continue;
            mimic.getMimicSequenceController().reactToLoudNoise(speaker, buffer.peakDecibels());
        }
    }

    private static String sanitizeFileName(String fileName) {
        String sanitized = fileName.replaceAll("[^a-zA-Z0-9._-]", "_");
        String lower = sanitized.toLowerCase();
        if (lower.endsWith(".ogg") || lower.endsWith(".wav")) {
            return sanitized;
        }
        if (!sanitized.contains(".")) {
            return sanitized + ".ogg";
        }
        throw new IllegalArgumentException("Unsupported audio file extension: " + fileName);
    }
}
