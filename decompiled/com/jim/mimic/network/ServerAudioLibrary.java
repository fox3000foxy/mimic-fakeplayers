/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.neoforged.fml.loading.FMLPaths
 */
package com.jim.mimic.network;

import java.io.IOException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Random;
import net.neoforged.fml.loading.FMLPaths;

public class ServerAudioLibrary {
    private static final Random RANDOM = new Random();

    public static String pickRandomClipForUuid(String uuid) {
        try {
            Path dir = FMLPaths.CONFIGDIR.get().resolve("jimsmineshaft").resolve(uuid);
            if (!Files.exists(dir, new LinkOption[0]) || !Files.isDirectory(dir, new LinkOption[0])) {
                return null;
            }
            ArrayList<Path> audioFiles = new ArrayList<Path>();
            try (DirectoryStream<Path> stream = Files.newDirectoryStream(dir, path -> {
                String name = path.getFileName().toString().toLowerCase();
                return name.endsWith(".ogg") || name.endsWith(".wav");
            });){
                for (Path path2 : stream) {
                    audioFiles.add(path2);
                }
            }
            if (audioFiles.isEmpty()) {
                return null;
            }
            Path chosen = (Path)audioFiles.get(RANDOM.nextInt(audioFiles.size()));
            return chosen.getFileName().toString();
        }
        catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }
}
