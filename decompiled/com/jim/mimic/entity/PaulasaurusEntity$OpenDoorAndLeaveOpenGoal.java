/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.world.entity.Mob
 *  net.minecraft.world.entity.ai.goal.DoorInteractGoal
 */
package com.jim.mimic.entity;

import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.DoorInteractGoal;

private static final class PaulasaurusEntity.OpenDoorAndLeaveOpenGoal
extends DoorInteractGoal {
    private PaulasaurusEntity.OpenDoorAndLeaveOpenGoal(Mob mob) {
        super(mob);
    }

    public boolean canContinueToUse() {
        return false;
    }

    public void start() {
        this.setOpen(true);
        this.mob.getNavigation().recomputePath();
    }

    public void stop() {
    }
}
