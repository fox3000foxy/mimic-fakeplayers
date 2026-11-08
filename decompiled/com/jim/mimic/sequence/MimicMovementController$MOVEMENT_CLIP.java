/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.apache.logging.log4j.LogManager
 *  org.apache.logging.log4j.Logger
 */
package com.jim.mimic.sequence;

import com.jim.mimic.entity.mimicv3Entity;
import com.jim.mimic.movement.MovementClip;
import com.jim.mimic.movement.MovementClipStore;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public static final class MimicMovementController.MOVEMENT_CLIP {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final int COOLDOWN = 2400;
    private final mimicv3Entity entity;
    private final Map<Integer, Integer> cooldowns = new HashMap<Integer, Integer>();
    private int activeClipNumber;

    public MimicMovementController.MOVEMENT_CLIP(mimicv3Entity entity) {
        this.entity = entity;
    }

    public void tickCooldowns() {
        this.cooldowns.replaceAll((clipNumber, ticks) -> ticks - 1);
        this.cooldowns.entrySet().removeIf(entry -> (Integer)entry.getValue() <= 0);
    }

    public boolean start() {
        ArrayList<MovementClip> clips;
        UUID playerUuid = this.entity.getMimickedPlayerUuid();
        if (playerUuid == null) {
            return false;
        }
        try {
            clips = new ArrayList<MovementClip>(MovementClipStore.getAll(playerUuid, this.entity.getMimickedPlayerName()));
        }
        catch (IOException exception) {
            LOGGER.warn("[Spatial Audio Movement Clip] Could not load clips for entity {}", (Object)this.entity.getUUID(), (Object)exception);
            return false;
        }
        Collections.shuffle(clips, new Random(this.entity.getRandom().nextLong()));
        for (MovementClip clip : clips) {
            if (this.cooldowns.getOrDefault(clip.clipNumber, 0) > 0 || !this.entity.canPlayMovementClip(clip)) continue;
            this.activeClipNumber = clip.clipNumber;
            if (!this.entity.playMovementClipAsSequence(clip)) {
                this.activeClipNumber = 0;
                continue;
            }
            LOGGER.info("[Spatial Audio Movement Clip] Entity {} selected player clip {} as a sequence", (Object)this.entity.getUUID(), (Object)clip.clipNumber);
            return true;
        }
        return false;
    }

    public boolean isStillPlaying() {
        if (this.entity.isPlayingMovementClip()) {
            return true;
        }
        this.finishAndStartCooldown();
        return false;
    }

    public void cancel() {
        this.entity.cancelMovementClip();
        this.finishAndStartCooldown();
    }

    private void finishAndStartCooldown() {
        if (this.activeClipNumber > 0) {
            this.cooldowns.put(this.activeClipNumber, 2400);
            LOGGER.info("[Spatial Audio Movement Clip] Entity {} put clip {} on cooldown for {} ticks", (Object)this.entity.getUUID(), (Object)this.activeClipNumber, (Object)2400);
        }
        this.activeClipNumber = 0;
    }
}
