/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.world.Difficulty
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.entity.Mob
 *  net.minecraft.world.entity.NeutralMob
 *  net.minecraft.world.entity.ai.attributes.Attributes
 *  net.minecraft.world.entity.ai.targeting.TargetingConditions
 *  net.minecraft.world.entity.monster.Enemy
 *  net.neoforged.bus.api.SubscribeEvent
 *  net.neoforged.fml.common.EventBusSubscriber
 *  net.neoforged.neoforge.event.tick.EntityTickEvent$Post
 */
package com.jim.mimic.entity;

import com.jim.mimic.entity.PaulasaurusEntity;
import com.jim.mimic.entity.mimicv3Entity;
import com.jim.mimic.mimicMod;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.monster.Enemy;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

@EventBusSubscriber(modid="jimsmineshaft")
public final class MimicHostileTargetingHandler {
    private static final int TARGET_SEARCH_INTERVAL_TICKS = 10;

    private MimicHostileTargetingHandler() {
    }

    @SubscribeEvent
    public static void onEntityTick(EntityTickEvent.Post event) {
        ServerLevel level;
        Mob hostile;
        block8: {
            block7: {
                Entity entity = event.getEntity();
                if (!(entity instanceof Mob) || !((entity = (hostile = (Mob)entity).level()) instanceof ServerLevel)) break block7;
                level = (ServerLevel)entity;
                if (hostile instanceof Enemy && !(hostile instanceof NeutralMob) && !(hostile instanceof mimicv3Entity) && !(hostile instanceof PaulasaurusEntity) && level.getDifficulty() != Difficulty.PEACEFUL && hostile.tickCount % 10 == 0) break block8;
            }
            return;
        }
        LivingEntity exisitingTarget = hostile.getTarget();
        if (exisitingTarget instanceof mimicv3Entity && (!exisitingTarget.isAlive() || exisitingTarget.isRemoved())) {
            hostile.setTarget(null);
            hostile.getNavigation().stop();
            hostile.setAggressive(false);
            if (hostile.getLastHurtByMob() == exisitingTarget) {
                hostile.setLastHurtByMob(null);
            }
            mimicMod.LOGGER.info("[Spatial Audio Targeting] Cleared dead mimic {} from hostile {} ({})", (Object)exisitingTarget.getUUID(), (Object)hostile.getUUID(), (Object)hostile.getType());
            exisitingTarget = null;
        }
        if (exisitingTarget != null && exisitingTarget.isAlive() && !exisitingTarget.isRemoved()) {
            return;
        }
        double followRange = Math.max(1.0, hostile.getAttributeValue(Attributes.FOLLOW_RANGE));
        TargetingConditions conditions = TargetingConditions.forCombat().range(followRange).selector(candidate -> {
            mimicv3Entity mimic;
            return candidate instanceof mimicv3Entity && (mimic = (mimicv3Entity)((Object)candidate)).isAlive() && !mimic.isRemoved() && hostile.canAttack((LivingEntity)mimic);
        });
        mimicv3Entity nearestMimic = (mimicv3Entity)level.getNearestEntity(mimicv3Entity.class, conditions, (LivingEntity)hostile, hostile.getX(), hostile.getY(), hostile.getZ(), hostile.getBoundingBox().inflate(followRange));
        if (nearestMimic != null) {
            hostile.setTarget((LivingEntity)nearestMimic);
        }
    }
}
