/*
 * Decompiled with CFR 0.152.
 */
package com.jim.mimic;

import com.jim.mimic.mimicModPlayerAnimationAPI;

public static class mimicModPlayerAnimationAPI.PlayerBone.Keyframe {
    public final float time;
    public final mimicModPlayerAnimationAPI.PlayerBone.KeyframeValue value;
    public final mimicModPlayerAnimationAPI.PlayerBone.KeyframeValue pre;
    public final mimicModPlayerAnimationAPI.PlayerBone.KeyframeValue post;
    public final boolean catmullrom;

    public mimicModPlayerAnimationAPI.PlayerBone.Keyframe(float time, mimicModPlayerAnimationAPI.PlayerBone.KeyframeValue value, mimicModPlayerAnimationAPI.PlayerBone.KeyframeValue pre, mimicModPlayerAnimationAPI.PlayerBone.KeyframeValue post, boolean catmullrom) {
        this.time = time;
        this.value = value;
        this.pre = pre != null ? pre : value;
        this.post = post != null ? post : value;
        this.catmullrom = catmullrom;
    }
}
