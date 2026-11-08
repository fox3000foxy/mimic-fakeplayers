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

public record AudioChunkPayload(String uploadId, int index, byte[] data) implements CustomPacketPayload
{
    public static final CustomPacketPayload.Type<AudioChunkPayload> TYPE = new CustomPacketPayload.Type(ResourceLocation.fromNamespaceAndPath((String)"jimsmineshaft", (String)"audio_chunk"));
    public static final int MAX_CHUNK_BYTES = 24576;
    public static final StreamCodec<ByteBuf, AudioChunkPayload> STREAM_CODEC = StreamCodec.composite((StreamCodec)ByteBufCodecs.STRING_UTF8, AudioChunkPayload::uploadId, (StreamCodec)ByteBufCodecs.VAR_INT, AudioChunkPayload::index, (StreamCodec)ByteBufCodecs.byteArray((int)24576), AudioChunkPayload::data, AudioChunkPayload::new);

    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
