/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.neoforged.fml.loading.FMLPaths
 */
package com.jim.mimic.network.server;

import java.io.IOException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import net.neoforged.fml.loading.FMLPaths;

public class ServerAudioLibrary {
    private static final Random RANDOM = new Random();
    private static final long REPLAY_COOLDOWN_TICKS = 6000L;
    private static final Map<String, Long> LAST_PLAYED_TICKS = new HashMap<String, Long>();

    public static String pickRandomClipForUuid(String uuid) {
        return ServerAudioLibrary.pickRandomClipForUuid(uuid, Long.MAX_VALUE);
    }

    public static synchronized String pickRandomClipForUuid(String uuid, long currentTick) {
        try {
            Path dir = FMLPaths.CONFIGDIR.get().resolve("jimsmineshaft").resolve(uuid);
            if (!Files.exists(dir, new LinkOption[0]) || !Files.isDirectory(dir, new LinkOption[0])) {
                return null;
            }
            ArrayList<Path> audioFIles = new ArrayList<Path>();
            try (DirectoryStream<Path> stream = Files.newDirectoryStream(dir, path -> {
                String name = path.getFileName().toString().toLowerCase();
                return name.endsWith(".ogg") || name.endsWith(".wav");
            });){
                for (Path path2 : stream) {
                    audioFIles.add(path2);
                }
            }
            if (audioFIles.isEmpty()) {
                return null;
            }
            ArrayList<Path> eligible = new ArrayList<Path>();
            for (Path path2 : audioFIles) {
                long lastPlayed = LAST_PLAYED_TICKS.getOrDefault(ServerAudioLibrary.clipKey(uuid, path2.getFileName().toString()), Long.MIN_VALUE);
                if (lastPlayed != Long.MIN_VALUE && currentTick != Long.MAX_VALUE && currentTick - lastPlayed < 6000L) continue;
                eligible.add(path2);
            }
            Path chosen = !eligible.isEmpty() ? (Path)eligible.get(RANDOM.nextInt(eligible.size())) : (Path)audioFIles.stream().min(Comparator.comparingLong(path -> LAST_PLAYED_TICKS.getOrDefault(ServerAudioLibrary.clipKey(uuid, path.getFileName().toString()), Long.MIN_VALUE))).orElse(null);
            if (chosen == null) {
                return null;
            }
            return chosen.getFileName().toString();
        }
        catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    public static synchronized void markPlayed(String uuid, String fileName, long currentTick) {
        if (uuid == null || uuid.isBlank() || fileName == null || fileName.isBlank()) {
            return;
        }
        LAST_PLAYED_TICKS.put(ServerAudioLibrary.clipKey(uuid, fileName), currentTick);
    }

    private static String clipKey(String uuid, String fileName) {
        return uuid + "/" + fileName.toLowerCase(Locale.ROOT);
    }
}
