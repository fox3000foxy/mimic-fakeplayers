/*
 * Decompiled with CFR 0.152.
 */
package com.jim.mimic.setup;

import com.jim.mimic.setup.MimicSetupStore;

private static final class MimicSetupStore.SetupData {
    private boolean configured;
    private int minimumHuntMinutes = 3;
    private int maximumHuntMinutes = 8;
    private int proximityVoiceRadius = 40;
    private String customTransformationEntity = "";
    private String spawnMode = MimicSetupStore.SpawnMode.PAUL_MODE.name();

    private MimicSetupStore.SetupData() {
    }
}
