/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.resources.ResourceKey
 *  net.minecraft.world.item.ItemStack
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.phys.Vec3
 */
package com.jim.mimic.entity;

import java.util.List;
import java.util.UUID;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

private static final class PaulSpawner.PendingReplacement {
    private final UUID victimUuid;
    private final String victimName;
    private final int selectedSlot;
    private final List<ItemStack> carried;
    private final ItemStack offhand;
    private final ItemStack head;
    private final ItemStack chest;
    private final ItemStack legs;
    private final ItemStack feet;
    private final String textureValue;
    private final String textureSignature;
    private final ResourceKey<Level> deathDimension;
    private final Vec3 deathPosition;
    private int ticksUntilAttempt;

    private PaulSpawner.PendingReplacement(UUID victimUuid, String victimName, int selectedSlot, List<ItemStack> carried, ItemStack offhand, ItemStack head, ItemStack chest, ItemStack legs, ItemStack feet, String textureValue, String textureSignature, ResourceKey<Level> deathDimension, Vec3 deathPosition, int ticksUntilAttempt) {
        this.victimUuid = victimUuid;
        this.victimName = victimName;
        this.selectedSlot = selectedSlot;
        this.carried = carried;
        this.offhand = offhand;
        this.head = head;
        this.chest = chest;
        this.legs = legs;
        this.feet = feet;
        this.textureValue = textureValue;
        this.textureSignature = textureSignature;
        this.deathDimension = deathDimension;
        this.deathPosition = deathPosition;
        this.ticksUntilAttempt = ticksUntilAttempt;
    }
}
