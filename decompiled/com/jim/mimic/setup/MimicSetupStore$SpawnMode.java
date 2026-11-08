/*
 * Decompiled with CFR 0.152.
 */
package com.jim.mimic.setup;

public static enum MimicSetupStore.SpawnMode {
    PAUL_MODE,
    AUTOSPAWN,
    EVERYTHING_BAGEL,
    JIMS_MINE;


    public boolean usesPaulMode() {
        return this == PAUL_MODE || this == EVERYTHING_BAGEL;
    }

    public boolean usesAutospawn() {
        return this == AUTOSPAWN || this == EVERYTHING_BAGEL;
    }

    public boolean usesJimsMine() {
        return this == JIMS_MINE;
    }
}
