/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.util.Mth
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
import net.minecraft.util.Mth;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public static final class MimicMovementController.LOADED_MOVEMENT {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final int LIBRARY_SIZE = 25;
    private static final int COOLDOWN = 2400;
    private static final float BODY_TURN_SPEED = 6.0f;
    private static final float HEAD_TURN_SPEED = 9.0f;
    private static final float PITCH_SPEED = 4.0f;
    private static final float TURN_EPSILON = 1.5f;
    private static final int MAX_ALIGNMENT_TICKS = 60;
    private final mimicv3Entity entity;
    private final Map<String, Integer> cooldowns = new HashMap<String, Integer>();
    private MovementClip selectedClip;
    private String selectedClipId;
    private float targetBodyYaw;
    private float targetHeadYaw;
    private float targetPitch;
    private boolean playbackStarted;
    private int alignmentTicks;

    public MimicMovementController.LOADED_MOVEMENT(mimicv3Entity entity) {
        this.entity = entity;
    }

    public void tickCooldowns() {
        this.cooldowns.replaceAll((clipId, ticks) -> ticks - 1);
        this.cooldowns.entrySet().removeIf(entry -> (Integer)entry.getValue() <= 0);
    }

    public boolean start() {
        ArrayList<MovementClipStore.PrerecordedClip> candidates;
        try {
            candidates = new ArrayList<MovementClipStore.PrerecordedClip>(MovementClipStore.getPrerecordedClips(MovementClipStore.PrerecordedKind.LOADED, 25));
        }
        catch (IOException exception) {
            LOGGER.warn("[Mimic Loaded Movement] Could not load the movement library for entity {}", (Object)this.entity.getUUID(), (Object)exception);
            return false;
        }
        Collections.shuffle(candidates, new Random(this.entity.getRandom().nextLong()));
        for (MovementClipStore.PrerecordedClip candidate : candidates) {
            MovementClip clip = candidate.clip();
            if (clip == null || clip.frames == null || clip.frames.isEmpty() || this.cooldowns.getOrDefault(candidate.id(), 0) > 0) continue;
            MovementClip.Frame first = clip.frames.get(0);
            float startingBodyYaw = Mth.wrapDegrees((float)first.bodyYaw);
            if (!this.entity.canPlayMovementClipAtBodyYaw(clip, startingBodyYaw)) continue;
            this.selectedClip = clip;
            this.selectedClipId = candidate.id();
            this.targetBodyYaw = startingBodyYaw;
            this.targetHeadYaw = Mth.wrapDegrees((float)first.headYaw);
            this.targetPitch = Mth.clamp((float)first.pitch, (float)-90.0f, (float)90.0f);
            this.playbackStarted = false;
            this.alignmentTicks = 0;
            this.entity.getNavigation().stop();
            this.entity.getMimicPathController().stop();
            this.entity.getMimicLookController().stopLooking();
            this.entity.clearWalkingGaze();
            LOGGER.info("[Mimic Loaded Movement] Entity {} selected library clip {} and is swiveling from body yaw {} to {}", (Object)this.entity.getUUID(), (Object)candidate.libraryNumber(), (Object)Float.valueOf(this.entity.yBodyRot), (Object)Float.valueOf(this.targetBodyYaw));
            return true;
        }
        LOGGER.info("[Mimic Loaded Movement] Entity {} found no available library clip with enough room", (Object)this.entity.getUUID());
        this.clearSelection();
        return false;
    }

    public boolean tick() {
        boolean pitchReady;
        if (this.selectedClip == null) {
            return false;
        }
        if (this.playbackStarted) {
            if (this.entity.isPlayingMovementClip()) {
                return true;
            }
            this.finishAndStartCooldown();
            return false;
        }
        this.entity.getNavigation().stop();
        this.entity.getMimicPathController().stop();
        ++this.alignmentTicks;
        float nextBodyYaw = Mth.approachDegrees((float)this.entity.yBodyRot, (float)this.targetBodyYaw, (float)6.0f);
        float nextHeadYaw = Mth.approachDegrees((float)this.entity.getYHeadRot(), (float)this.targetHeadYaw, (float)9.0f);
        float nextPitch = Mth.approach((float)this.entity.getXRot(), (float)this.targetPitch, (float)4.0f);
        this.entity.yBodyRotO = this.entity.yBodyRot;
        this.entity.setYBodyRot(nextBodyYaw);
        this.entity.setYRot(nextBodyYaw);
        this.entity.setYHeadRot(nextHeadYaw);
        this.entity.setXRot(nextPitch);
        boolean bodyReady = Math.abs(Mth.wrapDegrees((float)(this.targetBodyYaw - nextBodyYaw))) <= 1.5f;
        boolean headReady = Math.abs(Mth.wrapDegrees((float)(this.targetHeadYaw - nextHeadYaw))) <= 1.5f;
        boolean bl = pitchReady = Math.abs(this.targetPitch - nextPitch) <= 1.5f;
        if (!(bodyReady && headReady && pitchReady || this.alignmentTicks >= 60)) {
            return true;
        }
        if (!(this.alignmentTicks < 60 || bodyReady && headReady && pitchReady)) {
            LOGGER.warn("[Mimic Loaded Movement] Entity {} reached the swivel time limit for clip {}; forcing playback to prevent a movement lock", (Object)this.entity.getUUID(), (Object)this.selectedClip.clipNumber);
        }
        this.entity.setYBodyRot(this.targetBodyYaw);
        this.entity.setYRot(this.targetBodyYaw);
        this.entity.setYHeadRot(this.targetHeadYaw);
        this.entity.setXRot(this.targetPitch);
        if (!this.entity.playMovementClipAsSequence(this.selectedClip)) {
            LOGGER.info("[Mimic Loaded Movement] Entity {} could not start clip {} after swiveling", (Object)this.entity.getUUID(), (Object)this.selectedClip.clipNumber);
            this.clearSelection();
            return false;
        }
        this.playbackStarted = true;
        LOGGER.info("[Mimic Loaded Movement] Entity {} finished swiveling and started library clip {}", (Object)this.entity.getUUID(), (Object)this.selectedClip.clipNumber);
        return true;
    }

    public void cancel() {
        if (this.playbackStarted) {
            this.entity.cancelMovementClip();
            this.finishAndStartCooldown();
            return;
        }
        this.clearSelection();
    }

    private void finishAndStartCooldown() {
        if (this.selectedClipId != null) {
            this.cooldowns.put(this.selectedClipId, 2400);
            LOGGER.info("[Mimic Loaded Movement] Entity {} put library clip {} on cooldown for {} ticks", (Object)this.entity.getUUID(), (Object)(this.selectedClip == null ? -1 : this.selectedClip.clipNumber), (Object)2400);
        }
        this.clearSelection();
    }

    private void clearSelection() {
        this.selectedClip = null;
        this.selectedClipId = null;
        this.playbackStarted = false;
        this.alignmentTicks = 0;
    }
}
