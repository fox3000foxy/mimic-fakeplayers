/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.resources.ResourceKey
 *  net.minecraft.world.level.Level
 */
package com.jim.mimic.compat;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;

private record PlayerKidnapping.NearbyTime(ResourceKey<Level> dimension, long since) {
}
