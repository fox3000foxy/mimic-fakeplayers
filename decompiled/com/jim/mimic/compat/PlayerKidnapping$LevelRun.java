/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.util.RandomSource
 */
package com.jim.mimic.compat;

import com.jim.mimic.mimicMod;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import net.minecraft.util.RandomSource;

private static final class PlayerKidnapping.LevelRun {
    private final long startedAt;
    private final boolean enabled;
    private final int firstDue;
    private final int secondDue;
    private final Set<UUID> kidnappedPlayers = new HashSet<UUID>();
    private int completed;
    private boolean firstExpired;
    private boolean secondExpired;
    private UUID pendingPlayer;
    private UUID pendingFriend;
    private long pendingUntil;

    private PlayerKidnapping.LevelRun(long startedAt, RandomSource random) {
        this.startedAt = startedAt;
        this.enabled = random.nextFloat() < 0.75f;
        this.firstDue = PlayerKidnapping.LevelRun.randomBetween(random, 3600, 9600);
        this.secondDue = PlayerKidnapping.LevelRun.randomBetween(random, 4800, 14400);
        mimicMod.LOGGER.info("[MIMIC MOD]: Player kidnapping level roll: enabled={}, first={}s, second={}s.", (Object)this.enabled, (Object)(this.firstDue / 20), (Object)(this.secondDue / 20));
    }

    private static int randomBetween(RandomSource random, int minimum, int maximum) {
        return minimum + random.nextInt(maximum - minimum + 1);
    }

    private boolean hasPendingKidnapping() {
        return this.pendingPlayer != null;
    }

    private void beginVisibilityWindow(UUID player, UUID friend, long now) {
        this.pendingPlayer = player;
        this.pendingFriend = friend;
        this.pendingUntil = now + 380L;
    }

    private void clearVisibilityWindow() {
        this.pendingPlayer = null;
        this.pendingFriend = null;
        this.pendingUntil = 0L;
    }
}
