/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.core.BlockPos
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.world.level.BlockGetter
 */
package com.jim.mimic.sequence;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.BlockGetter;

public final class SequenceWorldChecks {
    private SequenceWorldChecks() {
    }

    public static BlockPos findStandingPosition(ServerLevel level, BlockPos initialPos) {
        BlockPos[] possiblePositions;
        for (BlockPos candidate : possiblePositions = new BlockPos[]{initialPos, initialPos.above(), initialPos.below()}) {
            if (!SequenceWorldChecks.canStandAt(level, candidate)) continue;
            return candidate;
        }
        return null;
    }

    public static boolean canStandAt(ServerLevel level, BlockPos feetPos) {
        boolean feetClear = level.getBlockState(feetPos).getCollisionShape((BlockGetter)level, feetPos).isEmpty();
        boolean headClear = level.getBlockState(feetPos.above()).getCollisionShape((BlockGetter)level, feetPos.above()).isEmpty();
        boolean supported = !level.getBlockState(feetPos.below()).getCollisionShape((BlockGetter)level, feetPos.below()).isEmpty();
        return feetClear && headClear && supported;
    }
}
