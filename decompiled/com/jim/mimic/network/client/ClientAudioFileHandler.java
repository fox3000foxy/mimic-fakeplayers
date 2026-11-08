/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.neoforged.neoforge.network.handling.IPayloadContext
 */
package com.jim.mimic.network.client;

import com.jim.mimic.network.payload.ClientboundAudioFilePayload;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.attribute.FileAttribute;
import net.minecraft.client.Minecraft;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public class ClientAudioFileHandler {
    public static void handle(ClientboundAudioFilePayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            try {
                Path baseDir = Minecraft.getInstance().gameDirectory.toPath().resolve("config").resolve("jimsmineshaft").resolve("received_audio").resolve(payload.playerUuid().toString());
                Files.createDirectories(baseDir, new FileAttribute[0]);
                Path outputFile = baseDir.resolve(payload.fileName());
                Files.write(outputFile, payload.data(), new OpenOption[0]);
                System.out.println("Saved received audio to " + String.valueOf(outputFile));
            }
            catch (IOException e) {
                throw new RuntimeException(e);
            }
        });
    }
}
