/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.Gson
 *  com.google.gson.GsonBuilder
 *  com.google.gson.JsonArray
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonParser
 *  net.neoforged.fml.loading.FMLPaths
 *  org.apache.logging.log4j.LogManager
 *  org.apache.logging.log4j.Logger
 */
package com.jim.mimic.movement;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.jim.mimic.entity.mimicv3Entity;
import com.jim.mimic.movement.MovementClip;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.FileAttribute;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
import java.util.stream.Stream;
import net.neoforged.fml.loading.FMLPaths;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public final class MovementClipStore {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final String FILE_NAME = "movement_clips.json";
    private static final String PRERECORDED_DIRECTORY = "prerecorded_movement";
    private static final String USAGE_FILE = "usage.json";
    private static final String INSTRUCTIONS_FILE = "README.txt";
    private static boolean prerecordedFoldersAnnounced;
    private static boolean bundledClipsInstalled;

    private MovementClipStore() {
    }

    public static synchronized MovementClip append(UUID playerUuid, String playerName, MovementClip clip) throws IOException {
        Catalog catalog = MovementClipStore.load(playerUuid);
        catalog.playerUuid = playerUuid.toString();
        catalog.playerName = playerName;
        clip.clipNumber = catalog.clips.size() + 1;
        catalog.clips.add(clip);
        MovementClipStore.save(playerUuid, catalog);
        return clip;
    }

    public static synchronized MovementClip get(UUID playerUuid, int oneBasedNumber) throws IOException {
        Catalog catalog = MovementClipStore.load(playerUuid);
        if (oneBasedNumber < 1 || oneBasedNumber > catalog.clips.size()) {
            return null;
        }
        return catalog.clips.get(oneBasedNumber - 1);
    }

    public static synchronized MovementClip get(UUID preferredUuid, String playerName, int oneBasedNumber) throws IOException {
        MovementClip dierct = MovementClipStore.get(preferredUuid, oneBasedNumber);
        if (dierct != null || playerName == null || playerName.isBlank()) {
            return dierct;
        }
        Path root = FMLPaths.CONFIGDIR.get().resolve("jimsmineshaft");
        if (!Files.isDirectory(root, new LinkOption[0])) {
            return null;
        }
        try (Stream<Path> directories = Files.list(root);){
            for (Path directory : directories.filter(x$0 -> Files.isDirectory(x$0, new LinkOption[0])).toList()) {
                Catalog catalog;
                Path file = directory.resolve(FILE_NAME);
                if (!Files.isRegularFile(file, new LinkOption[0])) continue;
                try {
                    catalog = (Catalog)GSON.fromJson(Files.readString(file, StandardCharsets.UTF_8), Catalog.class);
                }
                catch (RuntimeException exception) {
                    continue;
                }
                if (catalog == null || catalog.clips == null || !playerName.equalsIgnoreCase(catalog.playerName)) continue;
                if (oneBasedNumber < 1 || oneBasedNumber > catalog.clips.size()) continue;
                MovementClip movementClip = catalog.clips.get(oneBasedNumber - 1);
                return movementClip;
            }
        }
        return null;
    }

    public static synchronized List<MovementClip> getAll(UUID preferredUuid, String playerName) throws IOException {
        Catalog direct = MovementClipStore.load(preferredUuid);
        if (!direct.clips.isEmpty()) {
            return new ArrayList<MovementClip>(direct.clips);
        }
        if (playerName == null || playerName.isBlank()) {
            return List.of();
        }
        Path root = FMLPaths.CONFIGDIR.get().resolve("jimsmineshaft");
        if (!Files.isDirectory(root, new LinkOption[0])) {
            return List.of();
        }
        try (Stream<Path> directories = Files.list(root);){
            for (Path directory : directories.filter(x$0 -> Files.isDirectory(x$0, new LinkOption[0])).toList()) {
                Catalog catalog;
                Path file = directory.resolve(FILE_NAME);
                if (!Files.isRegularFile(file, new LinkOption[0])) continue;
                try {
                    catalog = (Catalog)GSON.fromJson(Files.readString(file, StandardCharsets.UTF_8), Catalog.class);
                }
                catch (RuntimeException exception) {
                    continue;
                }
                if (catalog == null || catalog.clips == null || !playerName.equalsIgnoreCase(catalog.playerName)) continue;
                ArrayList<MovementClip> arrayList = new ArrayList<MovementClip>(catalog.clips);
                return arrayList;
            }
        }
        return List.of();
    }

    public static synchronized void initializePrerecordedFolders() {
        for (PrerecordedKind kind : PrerecordedKind.values()) {
            try {
                Path directory = MovementClipStore.prerecordedPath(kind);
                Files.createDirectories(directory, new FileAttribute[0]);
                Path instructions = directory.resolve(INSTRUCTIONS_FILE);
                if (!Files.exists(instructions, new LinkOption[0])) {
                    Files.writeString(instructions, (CharSequence)"Drop movement clip JSON files into this folder.\n\nAccepted formats:\n- the movement_clips.json catalog created in a player's config folder\n- one MovementClip JSON object containing a frames array\n- a JSON array of MovementClip objects\n\nFiles can be renamed freely. usage.json is managed by the mod and tracks\nwhich clips were played most recently. Restarting is not required; JSON\nfiles are read whenever the mod tries to select a clip.\n", StandardCharsets.UTF_8, new OpenOption[0]);
                }
                if (bundledClipsInstalled) continue;
                MovementClipStore.installBundledClips(kind, directory);
            }
            catch (IOException exception) {
                LOGGER.warn("Could not prepare {} prerecorded movement folder", (Object)kind.folderName, (Object)exception);
            }
        }
        if (!prerecordedFoldersAnnounced) {
            prerecordedFoldersAnnounced = true;
            LOGGER.info("[Mimic Prerecorded Clips] Meeting folder: {}", (Object)MovementClipStore.prerecordedPath(PrerecordedKind.MEETING).toAbsolutePath());
            LOGGER.info("[Mimic Prerecorded Clips] Suspicion folder: {}", (Object)MovementClipStore.prerecordedPath(PrerecordedKind.SUSPICION).toAbsolutePath());
            LOGGER.info("[Mimic Prerecorded Clips] Loaded movement folder: {}", (Object)MovementClipStore.prerecordedPath(PrerecordedKind.LOADED).toAbsolutePath());
            LOGGER.info("[Mimic Prerecorded Clips] Loaded look folder: {}", (Object)MovementClipStore.prerecordedPath(PrerecordedKind.LOADED_LOOK).toAbsolutePath());
        }
        bundledClipsInstalled = true;
    }

    private static void installBundledClips(PrerecordedKind kind, Path directory) throws IOException {
        for (String fileName : kind.bundledFiles) {
            Path destination = directory.resolve(fileName);
            String resourcePath = "/data/mimic/prerecorded_movement/" + kind.folderName + "/" + fileName;
            InputStream input = MovementClipStore.class.getResourceAsStream(resourcePath);
            try {
                if (input == null) {
                    LOGGER.warn("Bundled prerecorded movement file is missing from the mod: {}", (Object)resourcePath);
                    continue;
                }
                Files.copy(input, destination, StandardCopyOption.REPLACE_EXISTING);
                LOGGER.info("[Mimic Prerecorded Clips] Installed bundled {} file: {}", (Object)kind.folderName, (Object)destination.toAbsolutePath());
            }
            finally {
                if (input == null) continue;
                input.close();
            }
        }
    }

    public static synchronized boolean playPrerecorded(mimicv3Entity entity, PrerecordedKind kind) {
        MovementClipStore.initializePrerecordedFolders();
        Path directory = MovementClipStore.prerecordedPath(kind);
        try {
            List<LibraryClip> clips = MovementClipStore.loadPrerecorded(directory);
            LOGGER.info("[{}] Entity {} scanned {} and loaded {} valid clip(s)", (Object)kind.logLabel, (Object)entity.getUUID(), (Object)directory.toAbsolutePath(), (Object)clips.size());
            if (clips.isEmpty()) {
                LOGGER.info("[{}] No prerecorded clips are available", (Object)kind.logLabel);
                return false;
            }
            UsageCatalog usage = MovementClipStore.loadUsage(directory);
            Collections.shuffle(clips, new Random(entity.getRandom().nextLong()));
            clips.sort(Comparator.comparingLong(clip -> usage.lastUsed(clip.id)));
            int rejectedForSpace = 0;
            for (LibraryClip candidate : clips) {
                if (!entity.canPlayMovementClip(candidate.clip)) {
                    ++rejectedForSpace;
                    continue;
                }
                if (!entity.playMovementClipAsSequence(candidate.clip)) continue;
                UsageEntry previousUse = usage.entry(candidate.id);
                long previousLastUsed = previousUse == null ? Long.MIN_VALUE : previousUse.lastUsedEpochMillis;
                int previousPlayCount = previousUse == null ? 0 : previousUse.timesPlayed;
                usage.markUsed(candidate.id);
                MovementClipStore.saveUsage(directory, usage);
                LOGGER.info("[{}] Entity {} selected clip {} after rejecting {} clip(s) for space; previousUse={}, previousPlayCount={}, frames={}, durationTicks={}", (Object)kind.logLabel, (Object)entity.getUUID(), (Object)candidate.id, (Object)rejectedForSpace, previousLastUsed == Long.MIN_VALUE ? "never" : Long.valueOf(previousLastUsed), (Object)previousPlayCount, (Object)candidate.clip.frames.size(), (Object)candidate.clip.durationTicks);
                return true;
            }
            LOGGER.info("[{}] Entity {} could not play any clip; {} of {} failed the room check", (Object)kind.logLabel, (Object)entity.getUUID(), (Object)rejectedForSpace, (Object)clips.size());
            return false;
        }
        catch (IOException | RuntimeException exception) {
            LOGGER.warn("[{}] Could not play a clip for entity {}", (Object)kind.logLabel, (Object)entity.getUUID(), (Object)exception);
            return false;
        }
    }

    public static synchronized PrerecordedClip getPrerecorded(PrerecordedKind kind, int oneBasedNumber) throws IOException {
        MovementClipStore.initializePrerecordedFolders();
        List<LibraryClip> clips = MovementClipStore.loadPrerecorded(MovementClipStore.prerecordedPath(kind));
        if (oneBasedNumber < 1 || oneBasedNumber > clips.size()) {
            return new PrerecordedClip(null, 0, "", oneBasedNumber, clips.size());
        }
        LibraryClip selected = clips.get(oneBasedNumber - 1);
        return new PrerecordedClip(selected.clip, selected.clip.clipNumber, selected.id, oneBasedNumber, clips.size());
    }

    public static synchronized List<PrerecordedClip> getPrerecordedClips(PrerecordedKind kind, int limit) throws IOException {
        MovementClipStore.initializePrerecordedFolders();
        List<LibraryClip> clips = MovementClipStore.loadPrerecorded(MovementClipStore.prerecordedPath(kind));
        int count = Math.min(Math.max(limit, 0), clips.size());
        ArrayList<PrerecordedClip> result = new ArrayList<PrerecordedClip>(count);
        for (int index = 0; index < count; ++index) {
            LibraryClip selected = clips.get(index);
            result.add(new PrerecordedClip(selected.clip, selected.clip.clipNumber, selected.id, index + 1, count));
        }
        return List.copyOf(result);
    }

    private static List<LibraryClip> loadPrerecorded(Path directory) throws IOException {
        ArrayList<LibraryClip> clips = new ArrayList<LibraryClip>();
        if (!Files.isDirectory(directory, new LinkOption[0])) {
            return clips;
        }
        try (Stream<Path> paths = Files.list(directory);){
            for (Path path : paths.filter(x$0 -> Files.isRegularFile(x$0, new LinkOption[0])).filter(file -> file.getFileName().toString().toLowerCase().endsWith(".json")).filter(file -> !USAGE_FILE.equalsIgnoreCase(file.getFileName().toString())).sorted().toList()) {
                try {
                    MovementClipStore.addJsonClips(path, JsonParser.parseString((String)Files.readString(path, StandardCharsets.UTF_8)), clips);
                }
                catch (RuntimeException exception) {
                    LOGGER.warn("Ignoring invalid prerecorded movement file {}: {}", (Object)path, (Object)exception.getMessage());
                }
            }
        }
        return clips;
    }

    private static void addJsonClips(Path source, JsonElement root, List<LibraryClip> destination) {
        JsonArray clipArray;
        if (root.isJsonArray()) {
            clipArray = root.getAsJsonArray();
        } else if (root.isJsonObject() && root.getAsJsonObject().has("clips")) {
            clipArray = root.getAsJsonObject().getAsJsonArray("clips");
        } else if (root.isJsonObject() && root.getAsJsonObject().has("frames")) {
            clipArray = new JsonArray();
            clipArray.add(root);
        } else {
            return;
        }
        int index = 0;
        for (JsonElement element : clipArray) {
            MovementClip clip = (MovementClip)GSON.fromJson(element, MovementClip.class);
            if (clip == null || clip.frames == null || clip.frames.isEmpty()) {
                ++index;
                continue;
            }
            if (clip.clipNumber <= 0) {
                clip.clipNumber = index + 1;
            }
            destination.add(new LibraryClip(source.getFileName().toString() + "#" + index, clip));
            ++index;
        }
    }

    private static UsageCatalog loadUsage(Path directory) throws IOException {
        Path file = directory.resolve(USAGE_FILE);
        if (!Files.isRegularFile(file, new LinkOption[0])) {
            return new UsageCatalog();
        }
        try {
            UsageCatalog usage = (UsageCatalog)GSON.fromJson(Files.readString(file, StandardCharsets.UTF_8), UsageCatalog.class);
            if (usage == null) {
                usage = new UsageCatalog();
            }
            if (usage.clips == null) {
                usage.clips = new LinkedHashMap<String, UsageEntry>();
            }
            return usage;
        }
        catch (RuntimeException exception) {
            LOGGER.warn("Resetting invalid prerecorded movement usage file {}", (Object)file);
            return new UsageCatalog();
        }
    }

    private static void saveUsage(Path directory, UsageCatalog usage) throws IOException {
        Path destination = directory.resolve(USAGE_FILE);
        Path temporary = directory.resolve("usage.json.tmp");
        Files.writeString(temporary, (CharSequence)GSON.toJson((Object)usage), StandardCharsets.UTF_8, new OpenOption[0]);
        try {
            Files.move(temporary, destination, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        }
        catch (AtomicMoveNotSupportedException ignored) {
            Files.move(temporary, destination, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    private static Path prerecordedPath(PrerecordedKind kind) {
        return FMLPaths.CONFIGDIR.get().resolve("jimsmineshaft").resolve(PRERECORDED_DIRECTORY).resolve(kind.folderName);
    }

    private static Catalog load(UUID playerUuid) throws IOException {
        Path file = MovementClipStore.path(playerUuid);
        if (!Files.isRegularFile(file, new LinkOption[0])) {
            return new Catalog();
        }
        Catalog loaded = (Catalog)GSON.fromJson(Files.readString(file, StandardCharsets.UTF_8), Catalog.class);
        if (loaded == null) {
            loaded = new Catalog();
        }
        if (loaded.clips == null) {
            loaded.clips = new ArrayList<MovementClip>();
        }
        return loaded;
    }

    private static void save(UUID playerUuid, Catalog catalog) throws IOException {
        Path file = MovementClipStore.path(playerUuid);
        Files.createDirectories(file.getParent(), new FileAttribute[0]);
        Path temporary = file.resolveSibling("movement_clips.json.tmp");
        Files.writeString(temporary, (CharSequence)GSON.toJson((Object)catalog), StandardCharsets.UTF_8, new OpenOption[0]);
        try {
            Files.move(temporary, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        }
        catch (IOException ignored) {
            Files.move(temporary, file, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    private static Path path(UUID playerUuid) {
        return FMLPaths.CONFIGDIR.get().resolve("jimsmineshaft").resolve(playerUuid.toString()).resolve(FILE_NAME);
    }

    private static class Catalog {
        String playerUuid = "";
        String playerName = "";
        List<MovementClip> clips = new ArrayList<MovementClip>();

        private Catalog() {
        }
    }

    public static enum PrerecordedKind {
        MEETING("meeting", "Mimic Meeting Clip", List.of("meeting_clips_1-5.json", "meeting_clips_9-27.json", "meeting_clips_second_set_1-4.json")),
        SUSPICION("suspicion", "Mimic Suspicion Clip", List.of("suspicion_clips_1-9.json", "suspicion_clips_second_set_1-6.json")),
        LOADED("loaded", "Mimic Loaded Movement", List.of("loaded_movement_clips.json")),
        LOADED_LOOK("loaded_look", "Mimic Loaded Look", List.of("loaded_look_clips.json"));

        private final String folderName;
        private final String logLabel;
        private final List<String> bundledFiles;

        private PrerecordedKind(String folderName, String logLabel, List<String> bundledFiles) {
            this.folderName = folderName;
            this.logLabel = logLabel;
            this.bundledFiles = bundledFiles;
        }
    }

    private static final class UsageCatalog {
        Map<String, UsageEntry> clips = new LinkedHashMap<String, UsageEntry>();

        private UsageCatalog() {
        }

        long lastUsed(String id) {
            UsageEntry entry = this.clips.get(id);
            return entry == null ? Long.MIN_VALUE : entry.lastUsedEpochMillis;
        }

        UsageEntry entry(String id) {
            return this.clips.get(id);
        }

        void markUsed(String id) {
            UsageEntry entry = this.clips.computeIfAbsent(id, ignored -> new UsageEntry());
            entry.lastUsedEpochMillis = System.currentTimeMillis();
            ++entry.timesPlayed;
        }
    }

    private record LibraryClip(String id, MovementClip clip) {
    }

    private static final class UsageEntry {
        long lastUsedEpochMillis;
        int timesPlayed;

        private UsageEntry() {
        }
    }

    public record PrerecordedClip(MovementClip clip, int originalClipNumber, String id, int libraryNumber, int librarySize) {
    }
}
