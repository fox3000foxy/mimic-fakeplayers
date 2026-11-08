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

public record ClientboundPlayMimicAudioPayload(double x, double y, double z, int sourceEntityId, String playerUuid, String fileName) implements CustomPacketPayload
{
    public static final CustomPacketPayload.Type<ClientboundPlayMimicAudioPayload> TYPE = new CustomPacketPayload.Type(ResourceLocation.fromNamespaceAndPath((String)"jimsmineshaft", (String)"play_mimic_audio"));
    public static final StreamCodec<ByteBuf, ClientboundPlayMimicAudioPayload> STREAM_CODEC = StreamCodec.composite((StreamCodec)ByteBufCodecs.DOUBLE, ClientboundPlayMimicAudioPayload::x, (StreamCodec)ByteBufCodecs.DOUBLE, ClientboundPlayMimicAudioPayload::y, (StreamCodec)ByteBufCodecs.DOUBLE, ClientboundPlayMimicAudioPayload::z, (StreamCodec)ByteBufCodecs.INT, ClientboundPlayMimicAudioPayload::sourceEntityId, (StreamCodec)ByteBufCodecs.STRING_UTF8, ClientboundPlayMimicAudioPayload::playerUuid, (StreamCodec)ByteBufCodecs.STRING_UTF8, ClientboundPlayMimicAudioPayload::fileName, ClientboundPlayMimicAudioPayload::new);

    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
