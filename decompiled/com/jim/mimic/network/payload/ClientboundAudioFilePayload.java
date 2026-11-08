/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  io.netty.buffer.ByteBuf
 *  net.minecraft.core.UUIDUtil
 *  net.minecraft.network.codec.ByteBufCodecs
 *  net.minecraft.network.codec.StreamCodec
 *  net.minecraft.network.protocol.common.custom.CustomPacketPayload
 *  net.minecraft.network.protocol.common.custom.CustomPacketPayload$Type
 *  net.minecraft.resources.ResourceLocation
 */
package com.jim.mimic.network.payload;

import io.netty.buffer.ByteBuf;
import java.util.UUID;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record ClientboundAudioFilePayload(UUID playerUuid, String fileName, byte[] data) implements CustomPacketPayload
{
    public static final CustomPacketPayload.Type<ClientboundAudioFilePayload> TYPE = new CustomPacketPayload.Type(ResourceLocation.fromNamespaceAndPath((String)"jimsmineshaft", (String)"clientbound_audio_file"));
    public static final StreamCodec<ByteBuf, ClientboundAudioFilePayload> STREAM_CODEC = StreamCodec.composite((StreamCodec)UUIDUtil.STREAM_CODEC, ClientboundAudioFilePayload::playerUuid, (StreamCodec)ByteBufCodecs.STRING_UTF8, ClientboundAudioFilePayload::fileName, (StreamCodec)ByteBufCodecs.byteArray((int)0x800000), ClientboundAudioFilePayload::data, ClientboundAudioFilePayload::new);

    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
