/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.core.BlockPos
 *  net.minecraft.world.entity.Entity
 */
package com.jim.mimic.pathing.command;

import com.jim.mimic.pathing.command.MimicPathCommandType;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;

public class MimicPathCommand {
    public final MimicPathCommandType type;
    public final BlockPos pos;
    public final Entity target;
    public final double speed;
    public final int range;
    public final int durationTicks;
    public final boolean canBreakBlocks;

    private MimicPathCommand(MimicPathCommandType type, BlockPos pos, Entity target, double speed, int range, int durationTicks, boolean canBreakBlocks) {
        this.type = type;
        this.pos = pos;
        this.target = target;
        this.speed = speed;
        this.range = range;
        this.durationTicks = durationTicks;
        this.canBreakBlocks = canBreakBlocks;
    }

    public static MimicPathCommand goTo(BlockPos pos, double speed) {
        return new MimicPathCommand(MimicPathCommandType.GOTO_BLOCK, pos, null, speed, 1, 0, false);
    }

    public static MimicPathCommand goNear(BlockPos pos, int range, double speed) {
        return new MimicPathCommand(MimicPathCommandType.GOTO_NEAR_BLOCK, pos, null, speed, range, 0, false);
    }

    public static MimicPathCommand goToBreaking(BlockPos pos, double speed) {
        return new MimicPathCommand(MimicPathCommandType.GOTO_BLOCK, pos, null, speed, 1, 0, true);
    }

    public static MimicPathCommand follow(Entity target, int range, double speed) {
        return new MimicPathCommand(MimicPathCommandType.FOLLOW_ENTITY, null, target, speed, range, 0, false);
    }

    public static MimicPathCommand followBreaking(Entity target, int range, double speed) {
        return new MimicPathCommand(MimicPathCommandType.FOLLOW_ENTITY, null, target, speed, range, 0, true);
    }

    public static MimicPathCommand avoid(Entity target, int range, double speed) {
        return new MimicPathCommand(MimicPathCommandType.AVOID_ENTITY, null, target, speed, range, 0, false);
    }

    public static MimicPathCommand avoid(BlockPos position, int range, double speed) {
        return new MimicPathCommand(MimicPathCommandType.AVOID_POSITION, position, null, speed, range, 0, false);
    }

    public static MimicPathCommand lookAt(Entity target, int durationTicks) {
        return new MimicPathCommand(MimicPathCommandType.LOOK_AT_ENTITY, null, target, 0.0, 0, durationTicks, false);
    }

    public static MimicPathCommand stop() {
        return new MimicPathCommand(MimicPathCommandType.STOP, null, null, 0.0, 0, 0, false);
    }

    public static MimicPathCommand stalk(Entity target, int minRange, int maxRange, double speed) {
        return new MimicPathCommand(MimicPathCommandType.STALK_ENTITY, null, target, speed, maxRange, minRange, false);
    }
}
