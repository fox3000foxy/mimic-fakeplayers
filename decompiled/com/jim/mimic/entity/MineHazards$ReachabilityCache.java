/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.world.phys.Vec3
 */
package com.jim.mimic.entity;

import net.minecraft.world.phys.Vec3;

private record MineHazards.ReachabilityCache(Vec3 mimicPosition, Vec3 threatPosition, long checkedAtTick, boolean reachable, int failedChecks) {
}
