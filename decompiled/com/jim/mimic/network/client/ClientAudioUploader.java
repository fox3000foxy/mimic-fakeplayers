/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.network.protocol.common.custom.CustomPacketPayload
 *  net.neoforged.neoforge.network.PacketDistributor
 */
package com.jim.mimic.network.client;

import com.jim.mimic.network.payload.AudioChunkPayload;
import com.jim.mimic.network.payload.BeginAudioUploadPayload;
import com.jim.mimic.network.payload.EndAudioUploadPayload;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.Arrays;
import java.util.UUID;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.PacketDistributor;

public class ClientAudioUploader {
    private static final int CHUNK_SIZE = 24576;

    public static void uploadAudioToServer(File audioFile, double peakDecibels) throws IOException {
        byte[] allBytes = Files.readAllBytes(audioFile.toPath());
        String uploadId = UUID.randomUUID().toString();
        PacketDistributor.sendToServer((CustomPacketPayload)new BeginAudioUploadPayload(uploadId, audioFile.getName(), peakDecibels), (CustomPacketPayload[])new CustomPacketPayload[0]);
        int index = 0;
        for (int offset = 0; offset < allBytes.length; offset += 24576) {
            int length = Math.min(24576, allBytes.length - offset);
            byte[] chunk = Arrays.copyOfRange(allBytes, offset, offset + length);
            PacketDistributor.sendToServer((CustomPacketPayload)new AudioChunkPayload(uploadId, index++, chunk), (CustomPacketPayload[])new CustomPacketPayload[0]);
        }
        PacketDistributor.sendToServer((CustomPacketPayload)new EndAudioUploadPayload(uploadId), (CustomPacketPayload[])new CustomPacketPayload[0]);
    }
}
