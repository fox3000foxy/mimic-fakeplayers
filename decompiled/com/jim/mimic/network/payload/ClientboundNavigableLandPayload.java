/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  io.netty.buffer.ByteBuf
 *  net.minecraft.core.BlockPos
 *  net.minecraft.network.codec.StreamCodec
 *  net.minecraft.network.protocol.common.custom.CustomPacketPayload
 *  net.minecraft.network.protocol.common.custom.CustomPacketPayload$Type
 *  net.minecraft.resources.ResourceLocation
 */
package com.jim.mimic.network.payload;

import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record ClientboundNavigableLandPayload(int color, List<BlockPos> blocks) implements CustomPacketPayload
{
    public static final CustomPacketPayload.Type<ClientboundNavigableLandPayload> TYPE = new CustomPacketPayload.Type(ResourceLocation.fromNamespaceAndPath((String)"mimic", (String)"navigable_land"));
    public static final StreamCodec<ByteBuf, ClientboundNavigableLandPayload> STREAM_CODEC = StreamCodec.of((buffer, payload) -> {
        buffer.writeInt(payload.color());
        buffer.writeInt(payload.blocks().size());
        for (BlockPos pos : payload.blocks()) {
            buffer.writeLong(pos.asLong());
        }
    }, buffer -> {
        int color = buffer.readInt();
        int count = Math.max(0, Math.min(buffer.readInt(), 65536));
        ArrayList<BlockPos> blocks = new ArrayList<BlockPos>(count);
        for (int i = 0; i < count; ++i) {
            blocks.add(BlockPos.of((long)buffer.readLong()));
        }
        return new ClientboundNavigableLandPayload(color, List.copyOf(blocks));
    });

    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
