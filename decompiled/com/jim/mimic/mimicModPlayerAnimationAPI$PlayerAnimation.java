/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonObject
 */
package com.jim.mimic;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.jim.mimic.mimicModPlayerAnimationAPI;
import java.util.HashMap;
import java.util.Map;

public static class mimicModPlayerAnimationAPI.PlayerAnimation {
    public final float length;
    public boolean loop = false;
    public boolean hold_on_last_frame = false;
    public final Map<String, mimicModPlayerAnimationAPI.PlayerBone> bones;

    public mimicModPlayerAnimationAPI.PlayerAnimation(JsonObject animation) {
        this.length = animation.has("animation_length") ? animation.get("animation_length").getAsFloat() : 0.0f;
        if (animation.has("loop")) {
            JsonElement loopType = animation.get("loop");
            if (loopType.isJsonPrimitive() && loopType.getAsJsonPrimitive().isBoolean()) {
                this.loop = loopType.getAsBoolean();
            } else if (loopType.isJsonPrimitive()) {
                this.hold_on_last_frame = true;
            }
        }
        this.bones = new HashMap<String, mimicModPlayerAnimationAPI.PlayerBone>();
        if (animation.has("bones")) {
            JsonObject bonesObj = animation.getAsJsonObject("bones");
            for (String boneName : bonesObj.keySet()) {
                this.bones.put(boneName, new mimicModPlayerAnimationAPI.PlayerBone(bonesObj.getAsJsonObject(boneName)));
            }
        }
    }
}
