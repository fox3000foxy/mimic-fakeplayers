/*
 * Decompiled with CFR 0.152.
 */
package com.jim.mimic.compat;

public record PlayerKidnapping.Result(boolean success, String message) {
    public static PlayerKidnapping.Result success(String message) {
        return new PlayerKidnapping.Result(true, message);
    }

    public static PlayerKidnapping.Result failure(String message) {
        return new PlayerKidnapping.Result(false, message);
    }
}
