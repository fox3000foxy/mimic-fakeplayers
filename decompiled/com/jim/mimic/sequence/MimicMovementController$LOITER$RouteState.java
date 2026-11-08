/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.core.BlockPos
 */
package com.jim.mimic.sequence;

import net.minecraft.core.BlockPos;

private static final class MimicMovementController.LOITER.RouteState {
    private BlockPos anchor;
    private BlockPos target;
    private int travelTicks;
    private int waitTicks;
    private int jumpCooldown;
    private int destinationRetryTicks;
    private boolean sprinting;

    private MimicMovementController.LOITER.RouteState() {
    }
}
