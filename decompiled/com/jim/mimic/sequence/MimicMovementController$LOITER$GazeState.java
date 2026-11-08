/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.world.phys.Vec3
 */
package com.jim.mimic.sequence;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

private static final class MimicMovementController.LOITER.GazeState {
    private int looksRemaining;
    private Vec3 point;
    private int ticks;
    private Vec3 preMovePoint;
    private int preMoveTicks;
    private Float lastHallwayYaw;
    private boolean gradual;
    private float headYaw;
    private float pitch;
    private float yawSpeed;
    private float pitchSpeed;
    private ServerPlayer player;
    private boolean reactingToNoise;
    private int noiseCooldown;
    private int focus;

    private MimicMovementController.LOITER.GazeState() {
    }
}
