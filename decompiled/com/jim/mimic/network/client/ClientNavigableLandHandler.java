/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.neoforged.neoforge.network.handling.IPayloadContext
 */
package com.jim.mimic.network.client;

import com.jim.mimic.client.renderer.NavigableLandOutlineRenderer;
import com.jim.mimic.network.payload.ClientboundNavigableLandPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public final class ClientNavigableLandHandler {
    private ClientNavigableLandHandler() {
    }

    public static void handle(ClientboundNavigableLandPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> NavigableLandOutlineRenderer.addSet(payload.color(), payload.blocks()));
    }
}
