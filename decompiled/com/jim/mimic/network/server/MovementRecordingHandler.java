/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.network.chat.Component
 *  net.minecraft.network.chat.MutableComponent
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.world.entity.player.Player
 *  net.neoforged.neoforge.network.handling.IPayloadContext
 */
package com.jim.mimic.network.server;

import com.jim.mimic.movement.MoveClipRecorder;
import com.jim.mimic.network.payload.ToggleMovementRecordingPayload;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public final class MovementRecordingHandler {
    private MovementRecordingHandler() {
    }

    public static void handle(ToggleMovementRecordingPayload payload, IPayloadContext context) {
        Player player = context.player();
        if (!(player instanceof ServerPlayer)) {
            return;
        }
        ServerPlayer player2 = (ServerPlayer)player;
        context.enqueueWork(() -> {
            MoveClipRecorder.ManualToggleResult result = MoveClipRecorder.toggleManualRecording(player2);
            MutableComponent message = switch (result) {
                default -> throw new MatchException(null, null);
                case MoveClipRecorder.ManualToggleResult.STARTED -> Component.literal((String)"Movement recording started");
                case MoveClipRecorder.ManualToggleResult.SAVED -> Component.literal((String)"Movement recording stopped and saved");
                case MoveClipRecorder.ManualToggleResult.FAILED -> Component.literal((String)"Movement recording could not be started or saved");
            };
            player2.displayClientMessage((Component)message, true);
        });
    }
}
