/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.animation.AnimationChannel
 *  net.minecraft.client.animation.AnimationChannel$Interpolations
 *  net.minecraft.client.animation.AnimationChannel$Targets
 *  net.minecraft.client.animation.AnimationDefinition
 *  net.minecraft.client.animation.AnimationDefinition$Builder
 *  net.minecraft.client.animation.Keyframe
 *  net.minecraft.client.animation.KeyframeAnimations
 */
package com.jim.mimic.client.model;

import net.minecraft.client.animation.AnimationChannel;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.Keyframe;
import net.minecraft.client.animation.KeyframeAnimations;

public final class MrBugTentaclesAnimations {
    public static final AnimationDefinition kidnapSpawn = AnimationDefinition.Builder.withLength((float)1.5f).addAnimation("root", MrBugTentaclesAnimations.rotation(MrBugTentaclesAnimations.frame(0.0417f, 180.0f, 0.0f, 0.0f))).addAnimation("root", MrBugTentaclesAnimations.position(MrBugTentaclesAnimations.framePos(0.0417f, 0.0f, -43.0f, -42.0f))).addAnimation("RightArm", MrBugTentaclesAnimations.rotation(MrBugTentaclesAnimations.frame(0.0417f, -115.0f, 0.0f, 0.0f), MrBugTentaclesAnimations.frame(0.0833f, -101.8128f, -8.8035f, -8.9093f), MrBugTentaclesAnimations.frame(0.875f, -101.81f, -8.8f, -8.91f))).addAnimation("RightArm", MrBugTentaclesAnimations.position(MrBugTentaclesAnimations.framePos(0.0417f, 0.0f, 0.0f, 0.0f), MrBugTentaclesAnimations.framePos(0.875f, 0.0f, 0.0f, 0.0f), MrBugTentaclesAnimations.framePos(1.25f, 0.0f, 0.0f, 33.0f))).addAnimation("mra1", MrBugTentaclesAnimations.rotation(MrBugTentaclesAnimations.frame(0.0417f, 0.0f, 0.0f, -72.5f))).addAnimation("mra2", MrBugTentaclesAnimations.rotation(MrBugTentaclesAnimations.frame(0.0417f, -47.5f, 0.0f, 0.0f), MrBugTentaclesAnimations.frame(0.125f, -47.5f, 0.0f, 0.0f), MrBugTentaclesAnimations.frame(0.375f, -45.7211f, -14.6056f, -13.8147f))).addAnimation("LeftArm", MrBugTentaclesAnimations.rotation(MrBugTentaclesAnimations.frame(0.0417f, -97.5f, 0.0f, 0.0f), MrBugTentaclesAnimations.frame(0.25f, -97.5f, 0.0f, 0.0f))).addAnimation("LeftArm", MrBugTentaclesAnimations.position(MrBugTentaclesAnimations.framePos(0.0417f, 0.0f, 0.0f, 0.0f), MrBugTentaclesAnimations.framePos(0.25f, 0.0f, 0.0f, 0.0f), MrBugTentaclesAnimations.framePos(0.5417f, 0.0f, 0.0f, 47.0f))).addAnimation("mfll1", MrBugTentaclesAnimations.rotation(MrBugTentaclesAnimations.frame(0.0417f, -23.9759f, 7.3011f, -51.5523f))).addAnimation("mfll2", MrBugTentaclesAnimations.rotation(MrBugTentaclesAnimations.frame(0.0417f, 0.0f, 0.0f, 0.0f), MrBugTentaclesAnimations.frame(0.1667f, 0.0f, 0.0f, 0.0f), MrBugTentaclesAnimations.frame(0.5833f, 0.0f, 0.0f, -50.0f))).addAnimation("RightLeg", MrBugTentaclesAnimations.rotation(MrBugTentaclesAnimations.frame(0.0417f, -115.0f, 0.0f, 0.0f), MrBugTentaclesAnimations.frame(0.7083f, -115.0f, 0.0f, 0.0f))).addAnimation("RightLeg", MrBugTentaclesAnimations.position(MrBugTentaclesAnimations.framePos(0.0417f, 0.0f, 0.0f, 0.0f), MrBugTentaclesAnimations.framePos(0.7083f, 0.0f, 0.0f, 0.0f), MrBugTentaclesAnimations.framePos(1.0f, 0.0f, 0.0f, 33.0f))).addAnimation("brl1", MrBugTentaclesAnimations.rotation(MrBugTentaclesAnimations.frame(0.0417f, 0.0f, 0.0f, -92.5f))).addAnimation("LeftLeg", MrBugTentaclesAnimations.rotation(MrBugTentaclesAnimations.frame(0.0417f, -120.0f, 0.0f, 0.0f), MrBugTentaclesAnimations.frame(0.375f, -120.0f, 0.0f, 0.0f), MrBugTentaclesAnimations.frame(0.4583f, -110.0f, 0.0f, 0.0f), MrBugTentaclesAnimations.frame(0.5417f, -110.0f, 0.0f, 0.0f))).addAnimation("LeftLeg", MrBugTentaclesAnimations.position(MrBugTentaclesAnimations.framePos(0.0417f, 0.0f, 0.0f, 0.0f), MrBugTentaclesAnimations.framePos(0.5417f, 0.0f, 0.0f, 0.0f), MrBugTentaclesAnimations.framePos(0.7917f, 0.0f, 0.0f, 36.0f))).addAnimation("bll1", MrBugTentaclesAnimations.rotation(MrBugTentaclesAnimations.frame(0.0417f, 1.4574f, -3.6482f, -88.1405f))).addAnimation("frontLleg", MrBugTentaclesAnimations.rotation(MrBugTentaclesAnimations.frame(0.0417f, 87.5f, 0.0f, 0.0f), MrBugTentaclesAnimations.frame(0.25f, 87.5f, 0.0f, 0.0f), MrBugTentaclesAnimations.frame(0.3333f, 80.0f, 0.0f, 0.0f), MrBugTentaclesAnimations.frame(1.2083f, 80.0f, 0.0f, 0.0f))).addAnimation("frontLleg", MrBugTentaclesAnimations.position(MrBugTentaclesAnimations.framePos(0.0417f, 0.0f, 0.0f, 0.0f), MrBugTentaclesAnimations.framePos(1.2083f, 0.0f, 0.0f, 0.0f), MrBugTentaclesAnimations.framePos(1.375f, 0.0f, 0.0f, 45.0f))).addAnimation("fll1", MrBugTentaclesAnimations.rotation(MrBugTentaclesAnimations.frame(0.0417f, -27.5f, 0.0f, 0.0f))).addAnimation("fll2", MrBugTentaclesAnimations.rotation(MrBugTentaclesAnimations.frame(0.0417f, 0.0f, 32.5f, 0.0f))).addAnimation("fll3", MrBugTentaclesAnimations.rotation(MrBugTentaclesAnimations.frame(0.0417f, -15.0688f, 29.1409f, -28.938f), MrBugTentaclesAnimations.frame(0.4167f, -15.07f, 29.14f, -28.94f), MrBugTentaclesAnimations.frame(0.625f, -21.1983f, 25.2299f, -42.2981f))).addAnimation("frontRleg2", MrBugTentaclesAnimations.rotation(MrBugTentaclesAnimations.frame(0.0417f, 92.5f, 0.0f, 0.0f), MrBugTentaclesAnimations.frame(1.0417f, 92.5f, 0.0f, 0.0f))).addAnimation("frontRleg2", MrBugTentaclesAnimations.position(MrBugTentaclesAnimations.framePos(0.0417f, 0.0f, 0.0f, 0.0f), MrBugTentaclesAnimations.framePos(1.0417f, 0.0f, 0.0f, 0.0f), MrBugTentaclesAnimations.framePos(1.25f, 0.0f, 0.0f, 38.0f))).addAnimation("frl1", MrBugTentaclesAnimations.rotation(MrBugTentaclesAnimations.frame(0.0417f, -37.5f, 0.0f, 0.0f))).build();

    private MrBugTentaclesAnimations() {
    }

    private static AnimationChannel rotation(Keyframe ... frames) {
        return new AnimationChannel(AnimationChannel.Targets.ROTATION, frames);
    }

    private static AnimationChannel position(Keyframe ... frames) {
        return new AnimationChannel(AnimationChannel.Targets.POSITION, frames);
    }

    private static Keyframe frame(float time, float x, float y, float z) {
        return new Keyframe(time, KeyframeAnimations.degreeVec((float)x, (float)y, (float)z), AnimationChannel.Interpolations.CATMULLROM);
    }

    private static Keyframe framePos(float time, float x, float y, float z) {
        return new Keyframe(time, KeyframeAnimations.posVec((float)x, (float)y, (float)z), AnimationChannel.Interpolations.CATMULLROM);
    }
}
