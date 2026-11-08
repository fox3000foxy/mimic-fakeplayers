/*
 * Decompiled with CFR 0.152.
 */
package com.jim.mimic.perception;

import java.util.UUID;

public class SeenPlayerInfo {
    public final UUID playerUuid;
    public final String playerName;
    public final double distance;
    public final boolean visible;
    public final boolean lookingAtmimic;
    public final long gameTime;

    public SeenPlayerInfo(UUID playerUuid, String playerName, double distance, boolean visible, boolean lookingAtmimic, long gameTime) {
        this.playerUuid = playerUuid;
        this.playerName = playerName;
        this.distance = distance;
        this.visible = visible;
        this.lookingAtmimic = lookingAtmimic;
        this.gameTime = gameTime;
    }
}
