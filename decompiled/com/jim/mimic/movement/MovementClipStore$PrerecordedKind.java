/*
 * Decompiled with CFR 0.152.
 */
package com.jim.mimic.movement;

import java.util.List;

public static enum MovementClipStore.PrerecordedKind {
    MEETING("meeting", "Mimic Meeting Clip", List.of("meeting_clips_1-5.json", "meeting_clips_9-27.json", "meeting_clips_second_set_1-4.json")),
    SUSPICION("suspicion", "Mimic Suspicion Clip", List.of("suspicion_clips_1-9.json", "suspicion_clips_second_set_1-6.json")),
    LOADED("loaded", "Mimic Loaded Movement", List.of("loaded_movement_clips.json")),
    LOADED_LOOK("loaded_look", "Mimic Loaded Look", List.of("loaded_look_clips.json"));

    private final String folderName;
    private final String logLabel;
    private final List<String> bundledFiles;

    private MovementClipStore.PrerecordedKind(String folderName, String logLabel, List<String> bundledFiles) {
        this.folderName = folderName;
        this.logLabel = logLabel;
        this.bundledFiles = bundledFiles;
    }
}
