/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.world.entity.Mob
 *  net.minecraft.world.entity.ai.control.BodyRotationControl
 */
package com.jim.mimic.entity;

import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.control.BodyRotationControl;

class mimicv3Entity.1
extends BodyRotationControl {
    mimicv3Entity.1(Mob arg0) {
        super(arg0);
    }

    public void clientTick() {
        double movementZ;
        boolean isMoving;
        double movementX = mimicv3Entity.this.getX() - mimicv3Entity.this.xo;
        boolean bl = isMoving = movementX * movementX + (movementZ = mimicv3Entity.this.getZ() - mimicv3Entity.this.zo) * movementZ > 2.5E-6;
        if (isMoving) {
            super.clientTick();
        }
    }
}
