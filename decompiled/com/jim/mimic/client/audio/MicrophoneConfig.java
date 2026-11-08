/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.Gson
 *  com.google.gson.GsonBuilder
 *  net.minecraft.client.Minecraft
 */
package com.jim.mimic.client.audio;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.attribute.FileAttribute;
import net.minecraft.client.Minecraft;

public final class MicrophoneConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private MicrophoneConfig() {
    }

    public static String getSelectedMixerName() {
        Path path = MicrophoneConfig.path();
        if (!Files.exists(path, new LinkOption[0])) {
            return "";
        }
        try {
            Data data = (Data)GSON.fromJson(Files.readString(path, StandardCharsets.UTF_8), Data.class);
            return data == null || data.selectedMixerName == null ? "" : data.selectedMixerName;
        }
        catch (Exception ignored) {
            return "";
        }
    }

    public static void setSelectedMixerName(String mixerName) throws IOException {
        Path path = MicrophoneConfig.path();
        Files.createDirectories(path.getParent(), new FileAttribute[0]);
        Data data = new Data();
        data.selectedMixerName = mixerName;
        Files.writeString(path, (CharSequence)GSON.toJson((Object)data), StandardCharsets.UTF_8, new OpenOption[0]);
    }

    private static Path path() {
        return Minecraft.getInstance().gameDirectory.toPath().resolve("config").resolve("jimsmineshaft").resolve("microphone.json");
    }

    private static final class Data {
        private String selectedMixerName = "";

        private Data() {
        }
    }
}
