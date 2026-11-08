/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.Gson
 *  com.google.gson.JsonObject
 *  net.minecraft.network.RegistryFriendlyByteBuf
 *  net.minecraft.network.chat.Component
 *  net.minecraft.network.codec.StreamCodec
 *  net.minecraft.network.protocol.PacketFlow
 *  net.minecraft.network.protocol.common.custom.CustomPacketPayload
 *  net.minecraft.network.protocol.common.custom.CustomPacketPayload$Type
 *  net.minecraft.resources.ResourceLocation
 *  net.neoforged.bus.api.SubscribeEvent
 *  net.neoforged.fml.common.EventBusSubscriber
 *  net.neoforged.fml.common.EventBusSubscriber$Bus
 *  net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent
 *  net.neoforged.neoforge.network.handling.IPayloadContext
 */
package com.jim.mimic.network;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.jim.mimic.mimicMod;
import com.jim.mimic.mimicModPlayerAnimationAPI;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;

@EventBusSubscriber(bus=EventBusSubscriber.Bus.MOD)
public record LoadPlayerAnimationMessage(String animationfile) implements CustomPacketPayload
{
    public static final CustomPacketPayload.Type<LoadPlayerAnimationMessage> TYPE = new CustomPacketPayload.Type(ResourceLocation.fromNamespaceAndPath((String)"mimic", (String)"load_player_animation"));
    public static final StreamCodec<RegistryFriendlyByteBuf, LoadPlayerAnimationMessage> STREAM_CODEC = StreamCodec.of((buffer, message) -> buffer.writeUtf(message.animationfile), buffer -> new LoadPlayerAnimationMessage(buffer.readUtf()));

    public CustomPacketPayload.Type<LoadPlayerAnimationMessage> type() {
        return TYPE;
    }

    public static void handleData(LoadPlayerAnimationMessage message, IPayloadContext context) {
        if (context.flow() == PacketFlow.CLIENTBOUND) {
            context.enqueueWork(() -> {
                JsonObject received = null;
                try {
                    received = (JsonObject)new Gson().fromJson(message.animationfile, JsonObject.class);
                }
                catch (Exception e) {
                    e.printStackTrace();
                }
                mimicModPlayerAnimationAPI.loadAnimationFile(received);
            }).exceptionally(e -> {
                context.connection().disconnect((Component)Component.literal((String)e.getMessage()));
                return null;
            });
        }
    }

    @SubscribeEvent
    public static void registerMessage(FMLCommonSetupEvent event) {
        mimicMod.addNetworkMessage(TYPE, STREAM_CODEC, LoadPlayerAnimationMessage::handleData);
    }
}
