/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.neoforged.bus.api.SubscribeEvent
 *  net.neoforged.fml.common.EventBusSubscriber
 *  net.neoforged.fml.common.EventBusSubscriber$Bus
 *  net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent
 *  net.neoforged.neoforge.network.registration.PayloadRegistrar
 */
package com.jim.mimic.network;

import com.jim.mimic.network.client.ClientAudioFileHandler;
import com.jim.mimic.network.client.ClientNavigableLandHandler;
import com.jim.mimic.network.client.ClientProximityRadiusHandler;
import com.jim.mimic.network.client.MimicAudioPlayer;
import com.jim.mimic.network.payload.AudioChunkPayload;
import com.jim.mimic.network.payload.BeginAudioUploadPayload;
import com.jim.mimic.network.payload.ClientboundAudioFilePayload;
import com.jim.mimic.network.payload.ClientboundNavigableLandPayload;
import com.jim.mimic.network.payload.ClientboundPlayMimicAudioPayload;
import com.jim.mimic.network.payload.ClientboundProximityRadiusPayload;
import com.jim.mimic.network.payload.EndAudioUploadPayload;
import com.jim.mimic.network.payload.ServerboundProximityRadiusPayload;
import com.jim.mimic.network.payload.ToggleMovementRecordingPayload;
import com.jim.mimic.network.server.MovementRecordingHandler;
import com.jim.mimic.network.server.ProximityHandler;
import com.jim.mimic.network.server.ServerAudioUploadHandler;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

@EventBusSubscriber(bus=EventBusSubscriber.Bus.MOD)
public class ModPayloadRegistrar {
    @SubscribeEvent
    public static void register(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registar = event.registrar("1");
        registar.playToServer(BeginAudioUploadPayload.TYPE, BeginAudioUploadPayload.STREAM_CODEC, ServerAudioUploadHandler::handleBegin);
        registar.playToServer(AudioChunkPayload.TYPE, AudioChunkPayload.STREAM_CODEC, ServerAudioUploadHandler::handleChunk);
        registar.playToServer(EndAudioUploadPayload.TYPE, EndAudioUploadPayload.STREAM_CODEC, ServerAudioUploadHandler::handleEnd);
        registar.playToClient(ClientboundAudioFilePayload.TYPE, ClientboundAudioFilePayload.STREAM_CODEC, ClientAudioFileHandler::handle);
        registar.playToServer(ServerboundProximityRadiusPayload.TYPE, ServerboundProximityRadiusPayload.STREAM_CODEC, ProximityHandler::handle);
        registar.playToClient(ClientboundProximityRadiusPayload.TYPE, ClientboundProximityRadiusPayload.STREAM_CODEC, ClientProximityRadiusHandler::handle);
        registar.playToClient(ClientboundPlayMimicAudioPayload.TYPE, ClientboundPlayMimicAudioPayload.STREAM_CODEC, MimicAudioPlayer::handle);
        registar.playToClient(ClientboundNavigableLandPayload.TYPE, ClientboundNavigableLandPayload.STREAM_CODEC, ClientNavigableLandHandler::handle);
        registar.playToServer(ToggleMovementRecordingPayload.TYPE, ToggleMovementRecordingPayload.STREAM_CODEC, MovementRecordingHandler::handle);
    }
}
