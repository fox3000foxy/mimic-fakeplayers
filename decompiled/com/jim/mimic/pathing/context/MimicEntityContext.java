/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.core.BlockPos
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.world.phys.Vec3
 */
package com.jim.mimic.pathing.context;

import com.jim.mimic.entity.mimicv3Entity;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;

public class MimicEntityContext {
    private final mimicv3Entity entity;

    public MimicEntityContext(mimicv3Entity entity) {
        this.entity = entity;
    }

    public mimicv3Entity entity() {
        return this.entity;
    }

    public ServerLevel level() {
        return (ServerLevel)this.entity.level();
    }

    public BlockPos feet() {
        return this.entity.blockPosition();
    }

    public Vec3 position() {
        return this.entity.position();
    }

    public Vec3 motion() {
        return this.entity.getDeltaMovement();
    }

    public float yaw() {
        return this.entity.getYRot();
    }

    public float pitch() {
        return this.entity.getXRot();
    }

    public boolean isServerSide() {
        return !this.entity.level().isClientSide;
    }
}
