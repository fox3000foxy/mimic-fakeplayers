/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.Gson
 *  com.google.gson.GsonBuilder
 *  net.minecraft.util.RandomSource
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
import net.minecraft.util.RandomSource;
import net.neoforged.fml.loading.FMLPaths;

public final class JimsMinePaulasaurusProgressStore {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final String FILE_NAME = "jims_mine_paulasaurus_progress.json";
    private static ProgressData cachedData;

    private JimsMinePaulasaurusProgressStore() {
    }

    public static synchronized boolean isRespawnCooldownActive() {
        return JimsMinePaulasaurusProgressStore.data().respawnAllowedAtEpochMillis > System.currentTimeMillis();
    }

    public static synchronized CooldownResult recordNaturalDisappearance(RandomSource random) throws IOException {
        ProgressData data = JimsMinePaulasaurusProgressStore.data();
        data.naturalDisappearances = Math.min(3, data.naturalDisappearances + 1);
        int cooldownSeconds = switch (data.naturalDisappearances) {
            case 1 -> random.nextIntBetweenInclusive(240, 300);
            case 2 -> random.nextIntBetweenInclusive(60, 120);
            default -> 0;
        };
        data.respawnAllowedAtEpochMillis = cooldownSeconds == 0 ? 0L : System.currentTimeMillis() + (long)cooldownSeconds * 1000L;
        JimsMinePaulasaurusProgressStore.save(data);
        return new CooldownResult(data.naturalDisappearances, cooldownSeconds);
    }

    public static synchronized void resetCache() {
        cachedData = null;
    }

    public static synchronized void resetForNewRound() throws IOException {
        Files.deleteIfExists(JimsMinePaulasaurusProgressStore.path());
        cachedData = new ProgressData();
    }

    private static ProgressData data() {
        if (cachedData == null) {
            cachedData = JimsMinePaulasaurusProgressStore.load();
        }
        return cachedData;
    }

    private static ProgressData load() {
        ProgressData progressData;
        block9: {
            Path path = JimsMinePaulasaurusProgressStore.path();
            if (!Files.exists(path, new LinkOption[0])) {
                return new ProgressData();
            }
            BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8);
            try {
                ProgressData data = (ProgressData)GSON.fromJson((Reader)reader, ProgressData.class);
                ProgressData progressData2 = progressData = data == null ? new ProgressData() : data;
                if (reader == null) break block9;
            }
            catch (Throwable throwable) {
                try {
                    if (reader != null) {
                        try {
                            ((Reader)reader).close();
                        }
                        catch (Throwable throwable2) {
                            throwable.addSuppressed(throwable2);
                        }
                    }
                    throw throwable;
                }
                catch (IOException | RuntimeException ignored) {
                    return new ProgressData();
                }
            }
            ((Reader)reader).close();
        }
        return progressData;
    }

    private static void save(ProgressData data) throws IOException {
        Path path = JimsMinePaulasaurusProgressStore.path();
        Files.createDirectories(path.getParent(), new FileAttribute[0]);
        Path temporary = path.resolveSibling("jims_mine_paulasaurus_progress.json.tmp");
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

    private static Path path() {
        return FMLPaths.CONFIGDIR.get().resolve("jimsmineshaft").resolve(FILE_NAME);
    }

    private static final class ProgressData {
        private int naturalDisappearances;
        private long respawnAllowedAtEpochMillis;

        private ProgressData() {
        }
    }

    public record CooldownResult(int disappearanceNumber, int cooldownSeconds) {
    }
}
