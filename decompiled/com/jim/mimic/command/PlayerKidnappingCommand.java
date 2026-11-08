/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.brigadier.arguments.ArgumentType
 *  com.mojang.brigadier.builder.LiteralArgumentBuilder
 *  com.mojang.brigadier.context.CommandContext
 *  net.minecraft.commands.CommandSourceStack
 *  net.minecraft.commands.Commands
 *  net.minecraft.commands.arguments.EntityArgument
 *  net.minecraft.network.chat.Component
 *  net.minecraft.server.level.ServerPlayer
 *  net.neoforged.bus.api.SubscribeEvent
 *  net.neoforged.fml.common.EventBusSubscriber
 *  net.neoforged.neoforge.event.RegisterCommandsEvent
 */
package com.jim.mimic.command;

import com.jim.mimic.compat.PlayerKidnapping;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

@EventBusSubscriber(modid="jimsmineshaft")
public final class PlayerKidnappingCommand {
    private PlayerKidnappingCommand() {
    }

    @SubscribeEvent
    public static void register(RegisterCommandsEvent event) {
        event.getDispatcher().register((LiteralArgumentBuilder)Commands.literal((String)"jimsmine").then(((LiteralArgumentBuilder)Commands.literal((String)"devMode").requires(source -> source.hasPermission(3))).then(Commands.literal((String)"playerKidnap").then(Commands.argument((String)"playername", (ArgumentType)EntityArgument.player()).executes(context -> PlayerKidnappingCommand.kidnap((CommandSourceStack)context.getSource(), EntityArgument.getPlayer((CommandContext)context, (String)"playername")))))));
    }

    private static int kidnap(CommandSourceStack source, ServerPlayer player) {
        PlayerKidnapping.Result result = PlayerKidnapping.forceKidnap(player);
        if (!result.success()) {
            source.sendFailure((Component)Component.literal((String)result.message()));
            return 0;
        }
        source.sendSuccess(() -> Component.literal((String)result.message()), false);
        return 1;
    }
}
