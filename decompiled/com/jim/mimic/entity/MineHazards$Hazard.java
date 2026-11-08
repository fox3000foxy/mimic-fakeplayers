/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.phys.Vec3
 */
package com.jim.mimic.entity;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

public record MineHazards.Hazard(Entity movingEntity, Vec3 fixedPosition, double detectionDistance, double avoidanceStep, ResourceLocation registryId) {
    private static MineHazards.Hazard block(Vec3 position, double detectionDistance, double avoidanceStep, ResourceLocation registryId) {
        return new MineHazards.Hazard(null, position, detectionDistance, avoidanceStep, registryId);
    }

    private static MineHazards.Hazard entity(Entity entity, double detectionDistance, double avoidanceStep, ResourceLocation registryId) {
        return new MineHazards.Hazard(entity, null, detectionDistance, avoidanceStep, registryId);
    }

    public Vec3 position() {
        return this.movingEntity == null ? this.fixedPosition : this.movingEntity.position();
    }

    private boolean isStillValid(ServerLevel level) {
        if (this.movingEntity == null) {
            return true;
        }
        return this.movingEntity.level() == level && this.movingEntity.isAlive() && !this.movingEntity.isRemoved();
    }
}
