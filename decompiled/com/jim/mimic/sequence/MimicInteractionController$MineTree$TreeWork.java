/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.core.BlockPos
 *  net.minecraft.world.phys.Vec3
 */
package com.jim.mimic.sequence;

import com.jim.mimic.sequence.MimicInteractionController;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;

private static final class MimicInteractionController.MineTree.TreeWork {
    private MimicInteractionController.MineTree.TreePhase phase = MimicInteractionController.MineTree.TreePhase.FIND;
    private BlockPos tree;
    private BlockPos target;
    private BlockPos moveTarget;
    private BlockPos actionBlock;
    private final Set<BlockPos> logs = new HashSet<BlockPos>();
    private final Set<UUID> ignoredDrops = new HashSet<UUID>();
    private int ticks;
    private int actionTicks;
    private int requiredTicks;
    private int stuckTicks;
    private int broken;
    private Vec3 lastPos;

    private MimicInteractionController.MineTree.TreeWork() {
    }
}
