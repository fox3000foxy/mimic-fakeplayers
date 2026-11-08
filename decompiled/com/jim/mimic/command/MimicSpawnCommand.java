/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.brigadier.CommandDispatcher
 *  com.mojang.brigadier.arguments.ArgumentType
 *  com.mojang.brigadier.builder.LiteralArgumentBuilder
 *  com.mojang.brigadier.context.CommandContext
 *  net.minecraft.commands.CommandSourceStack
 *  net.minecraft.commands.Commands
 *  net.minecraft.commands.arguments.EntityArgument
 *  net.minecraft.core.registries.BuiltInRegistries
 *  net.minecraft.network.chat.Component
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.EntityType
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.phys.Vec3
 */
package com.jim.mimic.command;

import com.jim.mimic.entity.mimicv3Entity;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public final class MimicSpawnCommand {
    private static final ResourceLocation MIMIC_ENTITY_ID = ResourceLocation.fromNamespaceAndPath((String)"mimic", (String)"mimicv3");

    private MimicSpawnCommand() {
    }

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register((LiteralArgumentBuilder)Commands.literal((String)"jimsmine").then(((LiteralArgumentBuilder)Commands.literal((String)"mimic").requires(source -> source.hasPermission(2))).then(Commands.literal((String)"spawn").then(Commands.argument((String)"player", (ArgumentType)EntityArgument.player()).executes(context -> MimicSpawnCommand.spawnMimic((CommandSourceStack)context.getSource(), EntityArgument.getPlayer((CommandContext)context, (String)"player")))))));
    }

    private static int spawnMimic(CommandSourceStack source, ServerPlayer mimickedPlayer) {
        ServerLevel level = source.getLevel();
        Vec3 spawnPosition = source.getPosition();
        EntityType entityType = (EntityType)BuiltInRegistries.ENTITY_TYPE.get(MIMIC_ENTITY_ID);
        if (entityType == null) {
            source.sendFailure((Component)Component.literal((String)("Could not find mimic entity: type: " + String.valueOf(MIMIC_ENTITY_ID))));
            return 0;
        }
        Entity createdEntity = entityType.create((Level)level);
        if (!(createdEntity instanceof mimicv3Entity)) {
            source.sendFailure((Component)Component.literal((String)("Entity " + String.valueOf(MIMIC_ENTITY_ID) + " is not a mimicv3Entity.")));
            return 0;
        }
        mimicv3Entity mimic = (mimicv3Entity)createdEntity;
        mimic.moveTo(spawnPosition.x, spawnPosition.y, spawnPosition.z, source.getRotation().y, 0.0f);
        String playerUuid = mimickedPlayer.getUUID().toString();
        mimic.getPersistentData().putString("MimickedPlayerUUID", playerUuid);
        mimic.getPersistentData().putString("MimickedPlayerName", mimickedPlayer.getGameProfile().getName());
        mimic.setCustomName((Component)Component.literal((String)mimickedPlayer.getGameProfile().getName()));
        mimic.setCustomNameVisible(true);
        mimic.copyInventoryAndEquipmentFrom((Player)mimickedPlayer);
        boolean added = level.addFreshEntity((Entity)mimic);
        if (!added) {
            source.sendFailure((Component)Component.literal((String)"mimic spawning failed"));
            return 0;
        }
        source.sendSuccess(() -> Component.literal((String)("Spawned mimic for " + mimickedPlayer.getGameProfile().getName() + " with UUID " + playerUuid)), true);
        return 1;
    }
}
