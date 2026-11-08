/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.core.registries.Registries
 *  net.minecraft.resources.ResourceKey
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.EntityType
 *  net.minecraft.world.entity.EntityType$Builder
 *  net.minecraft.world.entity.MobCategory
 *  net.neoforged.bus.api.SubscribeEvent
 *  net.neoforged.fml.common.EventBusSubscriber
 *  net.neoforged.fml.common.EventBusSubscriber$Bus
 *  net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent
 *  net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent
 *  net.neoforged.neoforge.registries.DeferredHolder
 *  net.neoforged.neoforge.registries.DeferredRegister
 */
package com.jim.mimic.init;

import com.jim.mimic.entity.BasicSteveEntity;
import com.jim.mimic.entity.MrBugEntity;
import com.jim.mimic.entity.MrBugPlayerModelEntity;
import com.jim.mimic.entity.MrBugTentaclesEntity;
import com.jim.mimic.entity.PaulasaurusEntity;
import com.jim.mimic.entity.PlayerDummyWideEntity;
import com.jim.mimic.entity.mimicv3Entity;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

@EventBusSubscriber(bus=EventBusSubscriber.Bus.MOD)
public class mimicModEntities {
    public static final DeferredRegister<EntityType<?>> REGISTRY = DeferredRegister.create((ResourceKey)Registries.ENTITY_TYPE, (String)"mimic");
    public static final DeferredHolder<EntityType<?>, EntityType<mimicv3Entity>> mimicV_3 = mimicModEntities.register("mimicv_3", EntityType.Builder.of(mimicv3Entity::new, (MobCategory)MobCategory.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(3).sized(0.6f, 1.8f));
    public static final DeferredHolder<EntityType<?>, EntityType<PaulasaurusEntity>> PAULASAURUS = mimicModEntities.register("paulasaurus", EntityType.Builder.of(PaulasaurusEntity::new, (MobCategory)MobCategory.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(96).setUpdateInterval(2).sized(0.55f, 1.7f));
    public static final DeferredHolder<EntityType<?>, EntityType<PlayerDummyWideEntity>> PLAYER_DUMMY_WIDE = mimicModEntities.register("player_dummy_wide", EntityType.Builder.of(PlayerDummyWideEntity::new, (MobCategory)MobCategory.MISC).setShouldReceiveVelocityUpdates(true).setTrackingRange(96).setUpdateInterval(1).sized(0.6f, 1.8f));
    public static final DeferredHolder<EntityType<?>, EntityType<BasicSteveEntity>> BASIC_STEVE = mimicModEntities.register("basic_steve", EntityType.Builder.of(BasicSteveEntity::new, (MobCategory)MobCategory.CREATURE).setShouldReceiveVelocityUpdates(true).setTrackingRange(32).setUpdateInterval(3).sized(0.6f, 1.8f));
    public static final DeferredHolder<EntityType<?>, EntityType<MrBugEntity>> MRBUG = mimicModEntities.register("mrbug", EntityType.Builder.of(MrBugEntity::new, (MobCategory)MobCategory.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(192).setUpdateInterval(2).sized(0.9f, 1.7f));
    public static final DeferredHolder<EntityType<?>, EntityType<MrBugPlayerModelEntity>> MRBUG_PLAYER_MODEL = mimicModEntities.register("mrbug_player_model", EntityType.Builder.of(MrBugPlayerModelEntity::new, (MobCategory)MobCategory.MISC).setShouldReceiveVelocityUpdates(true).setTrackingRange(96).setUpdateInterval(1).sized(0.6f, 1.8f));
    public static final DeferredHolder<EntityType<?>, EntityType<MrBugTentaclesEntity>> MRBUG_TENTACLES = mimicModEntities.register("mrbug_tentacles", EntityType.Builder.of(MrBugTentaclesEntity::new, (MobCategory)MobCategory.MISC).setShouldReceiveVelocityUpdates(false).setTrackingRange(64).setUpdateInterval(1).sized(0.1f, 0.1f));

    private static <T extends Entity> DeferredHolder<EntityType<?>, EntityType<T>> register(String registryname, EntityType.Builder<T> entityTypeBuilder) {
        return REGISTRY.register(registryname, () -> entityTypeBuilder.build(registryname));
    }

    @SubscribeEvent
    public static void init(RegisterSpawnPlacementsEvent event) {
        mimicv3Entity.init(event);
    }

    @SubscribeEvent
    public static void registerAttributes(EntityAttributeCreationEvent event) {
        event.put((EntityType)mimicV_3.get(), mimicv3Entity.createAttributes().build());
        event.put((EntityType)PAULASAURUS.get(), PaulasaurusEntity.createAttributes().build());
        event.put((EntityType)PLAYER_DUMMY_WIDE.get(), PlayerDummyWideEntity.createAttributes().build());
        event.put((EntityType)BASIC_STEVE.get(), BasicSteveEntity.createAttributes().build());
        event.put((EntityType)MRBUG.get(), MrBugEntity.createAttributes().build());
        event.put((EntityType)MRBUG_PLAYER_MODEL.get(), MrBugPlayerModelEntity.createAttributes().build());
        event.put((EntityType)MRBUG_TENTACLES.get(), MrBugTentaclesEntity.createAttributes().build());
    }
}
