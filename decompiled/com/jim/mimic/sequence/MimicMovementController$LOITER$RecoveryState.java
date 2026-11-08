/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.core.BlockPos
 */
package com.jim.mimic.sequence;

import com.jim.mimic.pathing.NavigableLandScanner;
import java.util.Set;
import net.minecraft.core.BlockPos;

private static final class MimicMovementController.LOITER.RecoveryState {
    private int failedTicks;
    private int ticks;
    private BlockPos target;
    private Set<BlockPos> land = Set.of();
    private NavigableLandScanner.Search search;

    private MimicMovementController.LOITER.RecoveryState() {
    }
}
