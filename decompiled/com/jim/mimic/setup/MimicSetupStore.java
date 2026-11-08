/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.Gson
 *  com.google.gson.GsonBuilder
 *  net.neoforged.fml.ModList
 *  net.neoforged.fml.loading.FMLPaths
 */
package com.jim.mimic.setup;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.FileAttribute;
import net.neoforged.fml.ModList;
import net.neoforged.fml.loading.FMLPaths;

public final class MimicSetupStore {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final String DIRECTORY_NAME = "mimic";
    private static final String FILE_NAME = "server_setup.json";
    private static SpawnMode cachedSpawnMode;

    private MimicSetupStore() {
    }

    public static synchronized boolean isConfigured() {
        return MimicSetupStore.load().configured;
    }

    public static synchronized void markConfigured() throws IOException {
        SetupData data = MimicSetupStore.load();
        data.configured = true;
        MimicSetupStore.save(data);
    }

    public static synchronized int getMinimumHuntMinutes() {
        return MimicSetupStore.load().minimumHuntMinutes;
    }

    public static synchronized int getMaximumHuntMinutes() {
        return MimicSetupStore.load().maximumHuntMinutes;
    }

    public static synchronized int getProximityVoiceRadius() {
        return MimicSetupStore.load().proximityVoiceRadius;
    }

    public static synchronized String getCustomTransformationEntity() {
        String entityId = MimicSetupStore.load().customTransformationEntity;
        return entityId == null ? "" : entityId.trim();
    }

    public static synchronized SpawnMode getSpawnMode() {
        if (ModList.get().isLoaded("jimsmineshaft")) {
            cachedSpawnMode = SpawnMode.JIMS_MINE;
            return cachedSpawnMode;
        }
        if (cachedSpawnMode != null) {
            return cachedSpawnMode;
        }
        try {
            String savedMode = MimicSetupStore.load().spawnMode;
            cachedSpawnMode = "CLASSIC".equals(savedMode) ? SpawnMode.PAUL_MODE : SpawnMode.valueOf(savedMode);
        }
        catch (IllegalArgumentException | NullPointerException ignored) {
            cachedSpawnMode = SpawnMode.PAUL_MODE;
        }
        return cachedSpawnMode;
    }

    public static synchronized void setSpawnMode(SpawnMode spawnMode) throws IOException {
        SetupData data = MimicSetupStore.load();
        data.spawnMode = (spawnMode == null ? SpawnMode.PAUL_MODE : spawnMode).name();
        MimicSetupStore.save(data);
        cachedSpawnMode = SpawnMode.valueOf(data.spawnMode);
    }

    public static synchronized void setCustomTransformationEntity(String entityId) throws IOException {
        SetupData data = MimicSetupStore.load();
        data.customTransformationEntity = entityId == null ? "" : entityId.trim();
        MimicSetupStore.save(data);
    }

    public static synchronized void setProximityVoiceRadius(int radius) throws IOException {
        if (radius < 20 || radius > 50) {
            throw new IOException("Proximity voice radius must be between 20 and 50 blocks.");
        }
        SetupData data = MimicSetupStore.load();
        data.proximityVoiceRadius = radius;
        MimicSetupStore.save(data);
    }

    public static synchronized void setHuntMinutes(int minimumMinutes, int maximumMinutes) throws IOException {
        if (minimumMinutes < 1 || minimumMinutes > 99 || maximumMinutes < 1 || maximumMinutes > 99) {
            throw new IOException("Hunt timer values must be between 1 and 99 minutes.");
        }
        if (minimumMinutes > maximumMinutes) {
            throw new IOException("Minimum hunt time cannot exceed maximum hunt time!!");
        }
        SetupData data = MimicSetupStore.load();
        data.minimumHuntMinutes = minimumMinutes;
        data.maximumHuntMinutes = maximumMinutes;
        MimicSetupStore.save(data);
    }

    private static Path path() {
        return FMLPaths.CONFIGDIR.get().resolve(DIRECTORY_NAME).resolve(FILE_NAME);
    }

    /*
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    private static SetupData load() {
        Path path = MimicSetupStore.path();
        if (!Files.exists(path, new LinkOption[0])) {
            return new SetupData();
        }
        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8);){
            SetupData data = (SetupData)GSON.fromJson((Reader)reader, SetupData.class);
            if (data == null) {
                SetupData setupData2 = new SetupData();
                return setupData2;
            }
            if (data.customTransformationEntity == null) {
                data.customTransformationEntity = "";
            }
            try {
                if ("CLASSIC".equals(data.spawnMode)) {
                    data.spawnMode = SpawnMode.PAUL_MODE.name();
                } else {
                    SpawnMode.valueOf(data.spawnMode);
                }
            }
            catch (IllegalArgumentException | NullPointerException ignored) {
                data.spawnMode = SpawnMode.PAUL_MODE.name();
            }
            if (data.minimumHuntMinutes < 1 || data.minimumHuntMinutes > 99) {
                data.minimumHuntMinutes = 3;
            }
            if (data.maximumHuntMinutes < 1 || data.maximumHuntMinutes > 99) {
                data.maximumHuntMinutes = 8;
            }
            if (data.minimumHuntMinutes > data.maximumHuntMinutes) {
                data.minimumHuntMinutes = 3;
                data.maximumHuntMinutes = 8;
            }
            if (data.proximityVoiceRadius < 20 || data.proximityVoiceRadius > 50) {
                data.proximityVoiceRadius = 40;
            }
            SetupData setupData = data;
            return setupData;
        }
        catch (IOException | RuntimeException exception) {
            return new SetupData();
        }
    }

    private static void save(SetupData data) throws IOException {
        Path path = MimicSetupStore.path();
        Files.createDirectories(path.getParent(), new FileAttribute[0]);
        Path temporary = path.resolveSibling("server_setup.json.tmp");
        try (BufferedWriter writer = Files.newBufferedWriter(temporary, StandardCharsets.UTF_8, new OpenOption[0]);){
            GSON.toJson((Object)data, (Appendable)writer);
        }
        try {
            Files.move(temporary, path, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        }
        catch (AtomicMoveNotSupportedException ignored) {
            Files.move(temporary, path, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    private static final class SetupData {
        private boolean configured;
        private int minimumHuntMinutes = 3;
        private int maximumHuntMinutes = 8;
        private int proximityVoiceRadius = 40;
        private String customTransformationEntity = "";
        private String spawnMode = SpawnMode.PAUL_MODE.name();

        private SetupData() {
        }
    }

    public static enum SpawnMode {
        PAUL_MODE,
        AUTOSPAWN,
        EVERYTHING_BAGEL,
        JIMS_MINE;


        public boolean usesPaulMode() {
            return this == PAUL_MODE || this == EVERYTHING_BAGEL;
        }

        public boolean usesAutospawn() {
            return this == AUTOSPAWN || this == EVERYTHING_BAGEL;
        }

        public boolean usesJimsMine() {
            return this == JIMS_MINE;
        }
    }
}
