/*
 * Decompiled with CFR 0.152.
 */
package com.jim.mimic.movement;

import com.jim.mimic.movement.MovementClipStore;
import java.util.LinkedHashMap;
import java.util.Map;

private static final class MovementClipStore.UsageCatalog {
    Map<String, MovementClipStore.UsageEntry> clips = new LinkedHashMap<String, MovementClipStore.UsageEntry>();

    private MovementClipStore.UsageCatalog() {
    }

    long lastUsed(String id) {
        MovementClipStore.UsageEntry entry = this.clips.get(id);
        return entry == null ? Long.MIN_VALUE : entry.lastUsedEpochMillis;
    }

    MovementClipStore.UsageEntry entry(String id) {
        return this.clips.get(id);
    }

    void markUsed(String id) {
        MovementClipStore.UsageEntry entry = this.clips.computeIfAbsent(id, ignored -> new MovementClipStore.UsageEntry());
        entry.lastUsedEpochMillis = System.currentTimeMillis();
        ++entry.timesPlayed;
    }
}
