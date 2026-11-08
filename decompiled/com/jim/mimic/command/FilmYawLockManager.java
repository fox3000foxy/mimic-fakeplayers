/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.server.MinecraftServer
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.LivingEntity
 */
package com.jim.mimic.command;

import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

public final class FilmYawLockManager {
    private static final double FILM_X = 101.0;
    private static final double FILM_Y = 67.0;
    private static final double FILM_Z = 127.0;
    private static final Set<UUID> LOCKED_ENTITIES = ConcurrentHashMap.newKeySet();

    private FilmYawLockManager() {
    }

    public static void lock(Entity entity) {
        LOCKED_ENTITIES.add(entity.getUUID());
        FilmYawLockManager.applyYawLock(entity);
    }

    public static void tick(MinecraftServer server) {
        LOCKED_ENTITIES.removeIf(uuid -> {
            Entity entity = FilmYawLockManager.findEntity(server, uuid);
            if (entity == null) {
                return false;
            }
            if (entity.isRemoved()) {
                return true;
            }
            FilmYawLockManager.applyYawLock(entity);
            return false;
        });
    }

    private static Entity findEntity(MinecraftServer server, UUID uuid) {
        for (ServerLevel level : server.getAllLevels()) {
            Entity entity = level.getEntity(uuid);
            if (entity == null) continue;
            return entity;
        }
        return null;
    }

    private static void applyYawLock(Entity entity) {
        entity.setPos(101.0, 67.0, 127.0);
        entity.setDeltaMovement(0.0, 0.0, 0.0);
        entity.setYRot(0.0f);
        entity.yRotO = 0.0f;
        if (entity instanceof LivingEntity) {
            LivingEntity living = (LivingEntity)entity;
            living.setYHeadRot(0.0f);
            living.yHeadRotO = 0.0f;
            living.yBodyRot = 0.0f;
            living.yBodyRotO = 0.0f;
        }
    }
}
