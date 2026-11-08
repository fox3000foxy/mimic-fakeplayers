/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  io.netty.buffer.ByteBuf
 *  net.minecraft.network.codec.ByteBufCodecs
 *  net.minecraft.network.codec.StreamCodec
 *  net.minecraft.network.protocol.common.custom.CustomPacketPayload
 *  net.minecraft.network.protocol.common.custom.CustomPacketPayload$Type
 *  net.minecraft.resources.ResourceLocation
 */
package com.jim.mimic.network.payload;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record BeginAudioUploadPayload(String uploadId, String fileName, double peakDecibels) implements CustomPacketPayload
{
    public static final CustomPacketPayload.Type<BeginAudioUploadPayload> TYPE = new CustomPacketPayload.Type(ResourceLocation.fromNamespaceAndPath((String)"jimsmineshaft", (String)"begin_audio_upload"));
    public static final StreamCodec<ByteBuf, BeginAudioUploadPayload> STREAM_CODEC = StreamCodec.composite((StreamCodec)ByteBufCodecs.STRING_UTF8, BeginAudioUploadPayload::uploadId, (StreamCodec)ByteBufCodecs.STRING_UTF8, BeginAudioUploadPayload::fileName, (StreamCodec)ByteBufCodecs.DOUBLE, BeginAudioUploadPayload::peakDecibels, BeginAudioUploadPayload::new);

    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
