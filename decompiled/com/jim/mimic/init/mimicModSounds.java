/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.core.registries.Registries
 *  net.minecraft.resources.ResourceKey
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.sounds.SoundEvent
 *  net.neoforged.neoforge.registries.DeferredHolder
 *  net.neoforged.neoforge.registries.DeferredRegister
 */
package com.jim.mimic.init;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class mimicModSounds {
    public static final DeferredRegister<SoundEvent> REGISTRY = DeferredRegister.create((ResourceKey)Registries.SOUND_EVENT, (String)"mimic");
    public static final DeferredHolder<SoundEvent, SoundEvent> HORROR_TRANSITION = REGISTRY.register("horror_transition", () -> SoundEvent.createVariableRangeEvent((ResourceLocation)ResourceLocation.fromNamespaceAndPath((String)"mimic", (String)"horror_transition")));
    public static final DeferredHolder<SoundEvent, SoundEvent> GRAHAMCRACKER_YUM = REGISTRY.register("grahamcracker_yum", () -> SoundEvent.createVariableRangeEvent((ResourceLocation)ResourceLocation.fromNamespaceAndPath((String)"mimic", (String)"grahamcracker_yum")));
    public static final DeferredHolder<SoundEvent, SoundEvent> MRBUG_TRANSFORMATION = REGISTRY.register("mrbug_transformation", () -> SoundEvent.createVariableRangeEvent((ResourceLocation)ResourceLocation.fromNamespaceAndPath((String)"mimic", (String)"mrbug_transformation")));

    private mimicModSounds() {
    }
}
