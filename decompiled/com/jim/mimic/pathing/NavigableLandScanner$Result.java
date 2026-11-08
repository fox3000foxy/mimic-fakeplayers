/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.core.BlockPos
 */
package com.jim.mimic.pathing;

import java.util.List;
import net.minecraft.core.BlockPos;

public record NavigableLandScanner.Result(List<BlockPos> blocks, boolean largeSetFound, int seedDistance) {
}
