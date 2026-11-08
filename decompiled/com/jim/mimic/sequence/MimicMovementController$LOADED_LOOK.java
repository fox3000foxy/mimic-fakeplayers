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
import java.util.List;
import java.util.Map;
import java.util.Random;
import net.minecraft.util.Mth;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public static final class MimicMovementController.LOADED_LOOK {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final int COOLDOWN = 2400;
    private static final int MIN_CLIPS = 1;
    private static final int MAX_CLIPS = 3;
    private static final float BODY_TURN_SPEED = 6.0f;
    private static final float HEAD_TURN_SPEED = 9.0f;
    private static final float PITCH_SPEED = 4.0f;
    private static final float TURN_EPSILON = 1.5f;
    private static final int MAX_ALIGNMENT_TICKS = 60;
    private final mimicv3Entity entity;
    private final Map<String, Integer> cooldowns = new HashMap<String, Integer>();
    private List<MovementClipStore.PrerecordedClip> chosenClips = List.of();
    private MovementClipStore.PrerecordedClip currentClip;
    private int nextClipIndex;
    private float targetBodyYaw;
    private float targetHeadYaw;
    private float targetPitch;
    private boolean playbackStarted;
    private int frameIndex;
    private int alignmentTicks;

    public MimicMovementController.LOADED_LOOK(mimicv3Entity entity) {
        this.entity = entity;
    }

    public void tickCooldowns() {
        this.cooldowns.replaceAll((clipId, ticks) -> ticks - 1);
        this.cooldowns.entrySet().removeIf(entry -> (Integer)entry.getValue() <= 0);
    }

    public boolean start() {
        ArrayList<MovementClipStore.PrerecordedClip> library;
        try {
            library = new ArrayList<MovementClipStore.PrerecordedClip>(MovementClipStore.getPrerecordedClips(MovementClipStore.PrerecordedKind.LOADED_LOOK, Integer.MAX_VALUE));
        }
        catch (IOException exception) {
            LOGGER.warn("[Mimic Loaded Look] Could not load the look library for entity {}", (Object)this.entity.getUUID(), (Object)exception);
            return false;
        }
        Collections.shuffle(library, new Random(this.entity.getRandom().nextLong()));
        int wanted = this.randomBetween(1, 3);
        ArrayList<MovementClipStore.PrerecordedClip> available = new ArrayList<MovementClipStore.PrerecordedClip>(wanted);
        for (MovementClipStore.PrerecordedClip candidate : library) {
            float startingYaw;
            MovementClip clip = candidate.clip();
            if (clip == null || clip.frames == null || clip.frames.isEmpty() || this.cooldowns.getOrDefault(candidate.id(), 0) > 0 || !this.entity.canPlayMovementClipAtBodyYaw(clip, startingYaw = Mth.wrapDegrees((float)clip.frames.get((int)0).bodyYaw))) continue;
            available.add(candidate);
            if (available.size() < wanted) continue;
            break;
        }
        if (available.isEmpty()) {
            LOGGER.info("[Mimic Loaded Look] Entity {} found no available look clip with enough room", (Object)this.entity.getUUID());
            this.clear();
            return false;
        }
        this.chosenClips = List.copyOf(available);
        this.nextClipIndex = 0;
        LOGGER.info("[Mimic Loaded Look] Entity {} selected {} look clip(s): {}", (Object)this.entity.getUUID(), (Object)this.chosenClips.size(), this.chosenClips.stream().map(MovementClipStore.PrerecordedClip::libraryNumber).toList());
        return this.prepareNextClip();
    }

    public boolean tick() {
        boolean pitchReady;
        if (this.currentClip == null) {
            return false;
        }
        if (this.playbackStarted) {
            MovementClip clip = this.currentClip.clip();
            if (clip == null || clip.frames == null || this.frameIndex >= clip.frames.size()) {
                this.finishCurrentClip();
                return this.prepareNextClip();
            }
            MovementClip.Frame frame = clip.frames.get(this.frameIndex++);
            float bodyYaw = Mth.wrapDegrees((float)frame.bodyYaw);
            float headYaw = Mth.wrapDegrees((float)frame.headYaw);
            this.entity.yBodyRotO = this.entity.yBodyRot;
            this.entity.setYBodyRot(bodyYaw);
            this.entity.setYRot(bodyYaw);
            this.entity.setYHeadRot(headYaw);
            this.entity.setXRot(Mth.clamp((float)frame.pitch, (float)-90.0f, (float)90.0f));
            if (this.frameIndex >= clip.frames.size()) {
                this.finishCurrentClip();
                return this.prepareNextClip();
            }
            return true;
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
            LOGGER.warn("[Mimic Loaded Look] Entity {} reached the swivel time limit for look clip {}; starting it without holding physics any longer", (Object)this.entity.getUUID(), (Object)this.currentClip.libraryNumber());
        }
        this.entity.setYBodyRot(this.targetBodyYaw);
        this.entity.setYRot(this.targetBodyYaw);
        this.entity.setYHeadRot(this.targetHeadYaw);
        this.entity.setXRot(this.targetPitch);
        this.playbackStarted = true;
        this.frameIndex = 0;
        LOGGER.info("[Mimic Loaded Look] Entity {} aligned and started look clip {}", (Object)this.entity.getUUID(), (Object)this.currentClip.libraryNumber());
        return true;
    }

    public void cancel() {
        if (this.playbackStarted && this.currentClip != null) {
            this.startCooldown(this.currentClip);
        }
        this.clear();
    }

    private boolean prepareNextClip() {
        while (this.nextClipIndex < this.chosenClips.size()) {
            MovementClipStore.PrerecordedClip candidate;
            MovementClip clip;
            if ((clip = (candidate = this.chosenClips.get(this.nextClipIndex++)).clip()) == null || clip.frames == null || clip.frames.isEmpty()) continue;
            MovementClip.Frame first = clip.frames.get(0);
            this.targetBodyYaw = Mth.wrapDegrees((float)first.bodyYaw);
            if (!this.entity.canPlayMovementClipAtBodyYaw(clip, this.targetBodyYaw)) continue;
            this.currentClip = candidate;
            this.targetHeadYaw = Mth.wrapDegrees((float)first.headYaw);
            this.targetPitch = Mth.clamp((float)first.pitch, (float)-90.0f, (float)90.0f);
            this.playbackStarted = false;
            this.frameIndex = 0;
            this.alignmentTicks = 0;
            this.entity.getNavigation().stop();
            this.entity.getMimicPathController().stop();
            this.entity.getMimicLookController().stopLooking();
            this.entity.clearWalkingGaze();
            LOGGER.info("[Mimic Loaded Look] Entity {} is aligning from body yaw {} to {} for look clip {}", (Object)this.entity.getUUID(), (Object)Float.valueOf(this.entity.yBodyRot), (Object)Float.valueOf(this.targetBodyYaw), (Object)candidate.libraryNumber());
            return true;
        }
        this.clear();
        return false;
    }

    private void finishCurrentClip() {
        if (this.currentClip != null) {
            this.startCooldown(this.currentClip);
        }
        this.currentClip = null;
        this.playbackStarted = false;
        this.frameIndex = 0;
        this.alignmentTicks = 0;
    }

    private void startCooldown(MovementClipStore.PrerecordedClip clip) {
        this.cooldowns.put(clip.id(), 2400);
        LOGGER.info("[Mimic Loaded Look] Entity {} put look clip {} on cooldown for {} ticks", (Object)this.entity.getUUID(), (Object)clip.libraryNumber(), (Object)2400);
    }

    private void clear() {
        this.chosenClips = List.of();
        this.currentClip = null;
        this.nextClipIndex = 0;
        this.playbackStarted = false;
        this.frameIndex = 0;
        this.alignmentTicks = 0;
    }

    private int randomBetween(int minimum, int maximum) {
        return minimum + this.entity.getRandom().nextInt(maximum - minimum + 1);
    }
}
