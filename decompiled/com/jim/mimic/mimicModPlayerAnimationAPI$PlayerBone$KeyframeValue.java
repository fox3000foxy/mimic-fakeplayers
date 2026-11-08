/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.world.phys.Vec3
 */
package com.jim.mimic;

import net.minecraft.world.phys.Vec3;

public static class mimicModPlayerAnimationAPI.PlayerBone.KeyframeValue {
    public final Vec3 vector;
    public final String molang;

    public mimicModPlayerAnimationAPI.PlayerBone.KeyframeValue(Vec3 vector) {
        this.vector = vector;
        this.molang = null;
    }

    public mimicModPlayerAnimationAPI.PlayerBone.KeyframeValue(String molang) {
        this.molang = molang;
        this.vector = null;
    }

    public boolean isMolang() {
        return this.molang != null;
    }
}
