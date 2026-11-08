/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.core.BlockPos
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.world.phys.Vec3
 */
package com.jim.mimic.movement;

import com.jim.mimic.movement.MovementClip;
import java.util.LinkedHashSet;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

private static final class MoveClipRecorder.RecordingState {
    Vec3 lastPosition;
    Vec3 start;
    BlockPos startBlock;
    int stationaryTicks = 40;
    boolean wasOnGround;
    float lastBodyYaw;
    float lastHeadYaw;
    float lastPitch;
    boolean lastSprinting;
    boolean lastCrouching;
    boolean lastSwimming;
    boolean lastFallFlying;
    boolean manualRecording;
    MovementClip clip;
    final Set<BlockPos> travelBlocks = new LinkedHashSet<BlockPos>();

    MoveClipRecorder.RecordingState(ServerPlayer player) {
        this.remember(player);
    }

    void remember(ServerPlayer player) {
        this.lastPosition = player.position();
        this.wasOnGround = player.onGround();
        this.lastBodyYaw = player.yBodyRot;
        this.lastHeadYaw = player.yHeadRot;
        this.lastPitch = player.getXRot();
        this.lastSprinting = player.isSprinting();
        this.lastCrouching = player.isCrouching();
        this.lastSwimming = player.isSwimming();
        this.lastFallFlying = player.isFallFlying();
    }
}
