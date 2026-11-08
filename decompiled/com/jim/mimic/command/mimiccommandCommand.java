/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.brigadier.Message
 *  com.mojang.brigadier.arguments.ArgumentType
 *  com.mojang.brigadier.arguments.DoubleArgumentType
 *  com.mojang.brigadier.arguments.IntegerArgumentType
 *  com.mojang.brigadier.arguments.StringArgumentType
 *  com.mojang.brigadier.builder.LiteralArgumentBuilder
 *  com.mojang.brigadier.builder.RequiredArgumentBuilder
 *  com.mojang.brigadier.context.CommandContext
 *  com.mojang.brigadier.exceptions.CommandSyntaxException
 *  com.mojang.brigadier.exceptions.SimpleCommandExceptionType
 *  net.minecraft.ChatFormatting
 *  net.minecraft.commands.CommandSourceStack
 *  net.minecraft.commands.Commands
 *  net.minecraft.commands.arguments.EntityArgument
 *  net.minecraft.commands.arguments.coordinates.BlockPosArgument
 *  net.minecraft.core.BlockPos
 *  net.minecraft.core.Position
 *  net.minecraft.core.registries.BuiltInRegistries
 *  net.minecraft.network.chat.Component
 *  net.minecraft.network.protocol.common.custom.CustomPacketPayload
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.server.ServerScoreboard
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.EntityType
 *  net.minecraft.world.entity.Mob
 *  net.minecraft.world.entity.MobSpawnType
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.level.ServerLevelAccessor
 *  net.minecraft.world.level.block.Block
 *  net.minecraft.world.level.chunk.LevelChunk
 *  net.minecraft.world.phys.AABB
 *  net.minecraft.world.phys.Vec3
 *  net.minecraft.world.scores.PlayerTeam
 *  net.neoforged.bus.api.SubscribeEvent
 *  net.neoforged.fml.common.EventBusSubscriber
 *  net.neoforged.neoforge.event.RegisterCommandsEvent
 *  net.neoforged.neoforge.network.PacketDistributor
 */
package com.jim.mimic.command;

import com.jim.mimic.command.FilmYawLockManager;
import com.jim.mimic.entity.MojangProfileResolver;
import com.jim.mimic.entity.mimicv3Entity;
import com.jim.mimic.init.mimicModBlocks;
import com.jim.mimic.init.mimicModEntities;
import com.jim.mimic.mimicMod;
import com.jim.mimic.movement.MovementClip;
import com.jim.mimic.movement.MovementClipStore;
import com.jim.mimic.network.payload.ClientboundNavigableLandPayload;
import com.jim.mimic.pathing.NavigableLandScanner;
import com.jim.mimic.pathing.command.MimicPathCommand;
import com.jim.mimic.perception.SeenPlayerInfo;
import com.jim.mimic.sequence.MimicRoutine;
import com.jim.mimic.sequence.MimicSequence;
import com.jim.mimic.sequence.SequenceRequest;
import com.mojang.brigadier.Message;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Position;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.ServerScoreboard;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.scores.PlayerTeam;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.network.PacketDistributor;

@EventBusSubscriber(modid="jimsmineshaft")
public class mimiccommandCommand {
    private static final int[] NAVIGABLE_LAND_COLORS = new int[]{16726832, 3458905, 689407, 16766474, 12540658, 6607615, 16752394, 16723285};
    private static final AtomicInteger NEXT_NAVIGABLE_LAND_COLOR = new AtomicInteger();
    private static final SimpleCommandExceptionType NOT_mimic = new SimpleCommandExceptionType((Message)Component.literal((String)"Selected entity is not mimicv3."));

    private static Entity getAnyVisiblePlayer(mimicv3Entity mimic) throws CommandSyntaxException {
        List visiblePlayers = mimic.getPerception().getSeenPlayers().stream().filter(info -> info.distance <= 30.0).collect(Collectors.toList());
        if (visiblePlayers.isEmpty()) {
            throw new SimpleCommandExceptionType((Message)Component.literal((String)"No visible players within 30 blocks.")).create();
        }
        SeenPlayerInfo chosen = (SeenPlayerInfo)visiblePlayers.get(mimic.getRandom().nextInt(visiblePlayers.size()));
        Level level = mimic.level();
        if (!(level instanceof ServerLevel)) {
            throw new SimpleCommandExceptionType((Message)Component.literal((String)"Could not resolve server level.")).create();
        }
        ServerLevel serverLevel = (ServerLevel)level;
        Player player = serverLevel.getPlayerByUUID(chosen.playerUuid);
        if (player == null) {
            throw new SimpleCommandExceptionType((Message)Component.literal((String)"Chosen visible player no longer exists.")).create();
        }
        return player;
    }

    private static int startHorrorTransition(CommandContext<CommandSourceStack> context, MimicRoutine.HorrorForm form) throws CommandSyntaxException {
        mimicv3Entity mimic = mimiccommandCommand.getMimic(EntityArgument.getEntity(context, (String)"mimic"));
        ServerPlayer target = EntityArgument.getPlayer(context, (String)"target");
        mimic.getMasterSequenceController().beginHorrorTransition(target, form);
        String formName = switch (form) {
            default -> throw new MatchException(null, null);
            case MimicRoutine.HorrorForm.PAUL -> "Paulasaurus";
            case MimicRoutine.HorrorForm.MRBUG -> "Mrbug";
            case MimicRoutine.HorrorForm.AUTO -> "automatic";
        };
        ((CommandSourceStack)context.getSource()).sendSuccess(() -> Component.literal((String)("Started the four-second " + formName + " horror transition toward " + target.getName().getString())), true);
        return 1;
    }

    private static int startLooseLook(CommandContext<CommandSourceStack> context, int speedType) throws CommandSyntaxException {
        mimicv3Entity mimic = mimiccommandCommand.getMimic(EntityArgument.getEntity(context, (String)"mimic"));
        Entity target = EntityArgument.getEntity(context, (String)"target");
        int ticks = 99999999;
        mimic.getMimicLookController().looselyLookTowardsEntity(target, ticks, speedType);
        ((CommandSourceStack)context.getSource()).sendSuccess(() -> Component.literal((String)("Mimic loose look started with speed type " + speedType + ".")), false);
        return 1;
    }

    private static void spawnResolvedProfileMimic(CommandSourceStack source, ServerLevel level, Vec3 spawnPosition, float spawnYaw, MojangProfileResolver.ResolvedProfile profile) {
        boolean added;
        mimicv3Entity mimic = (mimicv3Entity)((EntityType)mimicModEntities.mimicV_3.get()).create((Level)level);
        if (mimic == null) {
            source.sendFailure((Component)Component.literal((String)"Failed to create mimic entity."));
            return;
        }
        mimic.moveTo(spawnPosition.x, spawnPosition.y, spawnPosition.z, spawnYaw, 0.0f);
        mimic.setMimickedPlayerIdentity(profile.uuid(), profile.username());
        mimic.setMimickedPlayerTexture(profile.textureValue(), profile.textureSignature());
        ServerPlayer onlinePlayer = level.getServer().getPlayerList().getPlayer(profile.uuid());
        if (onlinePlayer != null) {
            mimic.copyInventoryAndEquipmentFrom((Player)onlinePlayer);
        }
        if (!(added = level.addFreshEntity((Entity)mimic))) {
            source.sendFailure((Component)Component.literal((String)"Failed to add mimic to the world."));
            return;
        }
        source.sendSuccess(() -> Component.literal((String)("Spawned mimic " + mimic.getMimicId() + " impersonating " + profile.username() + " (" + String.valueOf(profile.uuid()) + ")")), true);
        mimicMod.LOGGER.info("[Spatial Audio Spawn] Spawned mimic {} impersonating {} ({})", (Object)mimic.getUUID(), (Object)profile.username(), (Object)profile.uuid());
    }

    private static mimicv3Entity getMimicById(CommandSourceStack source, String mimicId) throws CommandSyntaxException {
        ServerLevel serverLevel = source.getLevel();
        if (!(serverLevel instanceof ServerLevel)) {
            throw new SimpleCommandExceptionType((Message)Component.literal((String)"Command must be run on server level.")).create();
        }
        ServerLevel level = serverLevel;
        List mimics = level.getEntitiesOfClass(mimicv3Entity.class, source.getPlayerOrException().getBoundingBox().inflate(256.0), mimic -> mimic.hasMimicId(mimicId));
        if (mimics.isEmpty()) {
            throw new SimpleCommandExceptionType((Message)Component.literal((String)("No mimic found with id: " + mimicId))).create();
        }
        return (mimicv3Entity)((Object)mimics.get(0));
    }

    private static mimicv3Entity findMimicByName(CommandSourceStack source, String name) {
        mimicv3Entity closest = null;
        double closestDistance = Double.MAX_VALUE;
        for (ServerLevel level : source.getServer().getAllLevels()) {
            for (Entity loaded : level.getAllEntities()) {
                double distance;
                mimicv3Entity mimic;
                boolean matches;
                if (!(loaded instanceof mimicv3Entity) || !(matches = (mimic = (mimicv3Entity)loaded).hasMimicId(name) || mimic.getMimickedPlayerName().equalsIgnoreCase(name) || mimic.getName().getString().equalsIgnoreCase(name))) continue;
                double d = distance = level == source.getLevel() ? mimic.distanceToSqr(source.getPosition()) : Double.MAX_VALUE;
                if (closest != null && !(distance < closestDistance)) continue;
                closest = mimic;
                closestDistance = distance;
            }
        }
        return closest;
    }

    private static int playMovementClip(CommandSourceStack source, String mimicName, int clipNumber) {
        mimicv3Entity mimic = mimiccommandCommand.findMimicByName(source, mimicName);
        if (mimic == null) {
            source.sendFailure((Component)Component.literal((String)("No mimic found with name or id: " + mimicName)));
            return 0;
        }
        UUID playerUuid = mimic.getMimickedPlayerUuid();
        if (playerUuid == null) {
            source.sendFailure((Component)Component.literal((String)"That mimic has no player UUID for movement clips."));
            return 0;
        }
        try {
            MovementClip clip = MovementClipStore.get(playerUuid, mimic.getMimickedPlayerName(), clipNumber);
            if (clip == null) {
                source.sendFailure((Component)Component.literal((String)("Movement clip " + clipNumber + " does not exist for " + mimic.getMimickedPlayerName() + ".")));
                return 0;
            }
            if (!mimic.playMovementClip(clip)) {
                source.sendFailure((Component)Component.literal((String)("The Mimic does not have enough clear space to play clip " + clipNumber + ".")));
                return 0;
            }
            source.sendSuccess(() -> Component.literal((String)("Playing movement clip " + clipNumber + " on " + mimicName + ".")), false);
            return 1;
        }
        catch (IOException exception) {
            mimicMod.LOGGER.error("Could not load movement clip {} for {}", (Object)clipNumber, (Object)playerUuid, (Object)exception);
            source.sendFailure((Component)Component.literal((String)("Could not load that movement clip: " + exception.getMessage())));
            return 0;
        }
    }

    private static mimicv3Entity findMostRecentMimic(CommandSourceStack source) {
        mimicv3Entity newest = null;
        for (ServerLevel level : source.getServer().getAllLevels()) {
            for (Entity loaded : level.getAllEntities()) {
                mimicv3Entity mimic;
                if (!(loaded instanceof mimicv3Entity) || !(mimic = (mimicv3Entity)loaded).isAlive() || mimic.isRemoved() || newest != null && mimic.tickCount >= newest.tickCount && (mimic.tickCount != newest.tickCount || mimic.getId() <= newest.getId())) continue;
                newest = mimic;
            }
        }
        return newest;
    }

    private static int debugPlayPrerecordedClip(CommandSourceStack source, MovementClipStore.PrerecordedKind kind, String commandKind, int clipNumber) {
        mimicv3Entity mimic = mimiccommandCommand.findMostRecentMimic(source);
        if (mimic == null) {
            source.sendFailure((Component)Component.literal((String)"there's no living mimic is currently loaded"));
            return 0;
        }
        try {
            MovementClipStore.PrerecordedClip selected = MovementClipStore.getPrerecorded(kind, clipNumber);
            if (selected.clip() == null) {
                source.sendFailure((Component)Component.literal((String)("Prerecorded " + commandKind + " clip " + clipNumber + " does not exist: available library slots: 1-" + selected.librarySize() + ".")));
                return 0;
            }
            if (!mimic.canPlayMovementClip(selected.clip())) {
                source.sendFailure((Component)Component.literal((String)("The most recent mimic does not have enough clear space to play prerecorded " + commandKind + " clip " + clipNumber + ".")));
                return 0;
            }
            if (!mimic.playMovementClip(selected.clip())) {
                source.sendFailure((Component)Component.literal((String)("The most recent mimic could not start prerecorded " + commandKind + " clip " + clipNumber + ".")));
                return 0;
            }
            String mimicName = mimic.getMimickedPlayerName().isBlank() ? mimic.getUUID().toString() : mimic.getMimickedPlayerName();
            source.sendSuccess(() -> Component.literal((String)("Playing prerecorded " + commandKind + " clip " + clipNumber + "/" + selected.librarySize() + " on " + mimicName + " (source clip " + selected.originalClipNumber() + ")")), false);
            mimicMod.LOGGER.info("[Mimic Debug Clip] Playing {} library clip {} ({}, source clip {}) on most recent mimic {}", (Object)commandKind, (Object)clipNumber, (Object)selected.id(), (Object)selected.originalClipNumber(), (Object)mimic.getUUID());
            return 1;
        }
        catch (IOException exception) {
            mimicMod.LOGGER.error("Could not load prerecorded {} clip {}", (Object)commandKind, (Object)clipNumber, (Object)exception);
            source.sendFailure((Component)Component.literal((String)("Could not load that prerecorded clip: " + exception.getMessage())));
            return 0;
        }
    }

    @SubscribeEvent
    public static void registerCommand(RegisterCommandsEvent event) {
        event.getDispatcher().register((LiteralArgumentBuilder)Commands.literal((String)"jimsmine").then(((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal((String)"mimic").requires(source -> source.hasPermission(2))).then(Commands.literal((String)"schizo_look").then(Commands.argument((String)"mimic", (ArgumentType)EntityArgument.entity()).executes(context -> {
            mimicv3Entity mimic = mimiccommandCommand.getMimic(EntityArgument.getEntity((CommandContext)context, (String)"mimic"));
            boolean started = mimic.getMimicSequenceController().start(SequenceRequest.focused(MimicSequence.SCHIZO_LOOK, 0));
            if (!started) {
                ((CommandSourceStack)context.getSource()).sendFailure((Component)Component.literal((String)"SCHIZO_LOOK is excluside for jims mine mode you BROKE ass."));
                return 0;
            }
            ((CommandSourceStack)context.getSource()).sendSuccess(() -> Component.literal((String)"Mimic started SCHIZO_LOOK."), false);
            return 1;
        })))).then(Commands.literal((String)"clipPlay").then(Commands.argument((String)"mimicName", (ArgumentType)StringArgumentType.word()).then(Commands.argument((String)"clipNumber", (ArgumentType)IntegerArgumentType.integer((int)1)).executes(context -> mimiccommandCommand.playMovementClip((CommandSourceStack)context.getSource(), StringArgumentType.getString((CommandContext)context, (String)"mimicName"), IntegerArgumentType.getInteger((CommandContext)context, (String)"clipNumber"))))))).then(Commands.literal((String)"spawn").then(Commands.argument((String)"username", (ArgumentType)StringArgumentType.word()).executes(context -> {
            CommandSourceStack source = (CommandSourceStack)context.getSource();
            String suppliedUsername = StringArgumentType.getString((CommandContext)context, (String)"username");
            if (suppliedUsername.equalsIgnoreCase("gort")) {
                mimiccommandCommand.spawnResolvedProfileMimic(source, source.getLevel(), source.getPosition(), source.getRotation().y, new MojangProfileResolver.ResolvedProfile(mimicv3Entity.GORT_PROFILE_UUID, "steve", "", ""));
                return 1;
            }
            if (suppliedUsername.equalsIgnoreCase("itsjim2")) {
                mimiccommandCommand.spawnResolvedProfileMimic(source, source.getLevel(), source.getPosition(), source.getRotation().y, new MojangProfileResolver.ResolvedProfile(mimicv3Entity.ITSJIM2_PROFILE_UUID, "itsjim2", "", ""));
                return 1;
            }
            ServerLevel level = source.getLevel();
            Vec3 spawnPosition = source.getPosition();
            float spawnYaw = source.getRotation().y;
            source.sendSuccess(() -> Component.literal((String)("Looking up Minecraft profile " + suppliedUsername + "...")), false);
            MojangProfileResolver.resolve(suppliedUsername).whenComplete((profile, error) -> source.getServer().execute(() -> {
                if (error != null) {
                    Throwable cause = error.getCause() != null ? error.getCause() : error;
                    source.sendFailure((Component)Component.literal((String)("Can't resolve Minecraft profile: " + cause.getMessage())));
                    mimicMod.LOGGER.warn("Can't resolve Minecraft username {}", (Object)suppliedUsername, (Object)cause);
                    return;
                }
                mimiccommandCommand.spawnResolvedProfileMimic(source, level, spawnPosition, spawnYaw, profile);
            }));
            return 1;
        })))).then(((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal((String)"sequence").then(Commands.literal((String)"break_grass").then(Commands.argument((String)"mimic", (ArgumentType)EntityArgument.entity()).executes(ctx -> {
            mimicv3Entity mimic = mimiccommandCommand.getMimic(EntityArgument.getEntity((CommandContext)ctx, (String)"mimic"));
            boolean started = mimic.getMimicSequenceController().start(SequenceRequest.simple(MimicSequence.BREAK_GRASS));
            if (!started) {
                ((CommandSourceStack)ctx.getSource()).sendFailure((Component)Component.literal((String)"The mimic could not start breaking grass. There aren't 6 grass blocks present."));
                return 0;
            }
            ((CommandSourceStack)ctx.getSource()).sendSuccess(() -> Component.literal((String)"Mimic started breaking grass."), true);
            return 1;
        })))).then(Commands.literal((String)"craft_wooden_tool").then(Commands.argument((String)"mimic", (ArgumentType)EntityArgument.entity()).executes(ctx -> {
            mimicv3Entity mimic = mimiccommandCommand.getMimic(EntityArgument.getEntity((CommandContext)ctx, (String)"mimic"));
            boolean started = mimic.getMimicSequenceController().start(SequenceRequest.simple(MimicSequence.CRAFT_WOODEN_TOOL));
            if (!started) {
                ((CommandSourceStack)ctx.getSource()).sendFailure((Component)Component.literal((String)"Requires at least 5 logs, no sword/pickaxe/axe/shovel, two empty inventory slots, room to place a table, and some fucking bitches."));
                return 0;
            }
            ((CommandSourceStack)ctx.getSource()).sendSuccess(() -> Component.literal((String)"Mimic started crafting a wooden tool."), true);
            return 1;
        })))).then(Commands.literal((String)"friendly_crouch").then(Commands.argument((String)"mimic", (ArgumentType)EntityArgument.entity()).executes(ctx -> {
            mimicv3Entity mimic = mimiccommandCommand.getMimic(EntityArgument.getEntity((CommandContext)ctx, (String)"mimic"));
            boolean started = mimic.getMimicSequenceController().start(SequenceRequest.simple(MimicSequence.FRIENDLY_CROUCH));
            if (!started) {
                ((CommandSourceStack)ctx.getSource()).sendFailure((Component)Component.literal((String)"The mimic could not start friendly_crouch. No visible player was found within 100 blocks."));
                return 0;
            }
            ((CommandSourceStack)ctx.getSource()).sendSuccess(() -> Component.literal((String)"Mimic started friendly crouching."), true);
            return 1;
        })))).then(Commands.literal((String)"nod_yes").then(((RequiredArgumentBuilder)Commands.argument((String)"mimic", (ArgumentType)EntityArgument.entity()).executes(ctx -> {
            mimicv3Entity mimic = mimiccommandCommand.getMimic(EntityArgument.getEntity((CommandContext)ctx, (String)"mimic"));
            boolean started = mimic.getMimicSequenceController().start(SequenceRequest.simple(MimicSequence.NOD_YES));
            if (!started) {
                ((CommandSourceStack)ctx.getSource()).sendFailure((Component)Component.literal((String)"The mimic could not start nod_yes because no valid nearby player was found!!"));
                return 0;
            }
            ((CommandSourceStack)ctx.getSource()).sendSuccess(() -> Component.literal((String)"Mimic started nod_yes toward the closest player."), true);
            return 1;
        })).then(Commands.argument((String)"player", (ArgumentType)EntityArgument.player()).executes(ctx -> {
            mimicv3Entity mimic = mimiccommandCommand.getMimic(EntityArgument.getEntity((CommandContext)ctx, (String)"mimic"));
            ServerPlayer player = EntityArgument.getPlayer((CommandContext)ctx, (String)"player");
            boolean started = mimic.getMimicSequenceController().start(SequenceRequest.targeted(MimicSequence.NOD_YES, (Player)player));
            if (!started) {
                ((CommandSourceStack)ctx.getSource()).sendFailure((Component)Component.literal((String)"The mimic could not start nod_yes toward that player."));
                return 0;
            }
            ((CommandSourceStack)ctx.getSource()).sendSuccess(() -> Component.literal((String)("Mimic started nod_yes toward " + player.getName().getString() + ".")), true);
            return 1;
        }))))).then(Commands.literal((String)"nod_no").then(((RequiredArgumentBuilder)Commands.argument((String)"mimic", (ArgumentType)EntityArgument.entity()).executes(ctx -> {
            mimicv3Entity mimic = mimiccommandCommand.getMimic(EntityArgument.getEntity((CommandContext)ctx, (String)"mimic"));
            boolean started = mimic.getMimicSequenceController().start(SequenceRequest.simple(MimicSequence.NOD_NO));
            if (!started) {
                ((CommandSourceStack)ctx.getSource()).sendFailure((Component)Component.literal((String)"The mimic could not start nod_no because no valid nearby player was found. yikes!"));
                return 0;
            }
            ((CommandSourceStack)ctx.getSource()).sendSuccess(() -> Component.literal((String)"Mimic started nod_no toward the closest player."), true);
            return 1;
        })).then(Commands.argument((String)"player", (ArgumentType)EntityArgument.player()).executes(ctx -> {
            mimicv3Entity mimic = mimiccommandCommand.getMimic(EntityArgument.getEntity((CommandContext)ctx, (String)"mimic"));
            ServerPlayer player = EntityArgument.getPlayer((CommandContext)ctx, (String)"player");
            boolean started = mimic.getMimicSequenceController().start(SequenceRequest.targeted(MimicSequence.NOD_NO, (Player)player));
            if (!started) {
                ((CommandSourceStack)ctx.getSource()).sendFailure((Component)Component.literal((String)"The mimic could not start nod_no toward that player."));
                return 0;
            }
            ((CommandSourceStack)ctx.getSource()).sendSuccess(() -> Component.literal((String)("Mimic started nod_no toward " + player.getName().getString() + ".")), true);
            return 1;
        }))))).then(Commands.literal((String)"standing_still").then(((RequiredArgumentBuilder)Commands.argument((String)"mimic", (ArgumentType)EntityArgument.entity()).executes(ctx -> {
            mimicv3Entity mimic = mimiccommandCommand.getMimic(EntityArgument.getEntity((CommandContext)ctx, (String)"mimic"));
            boolean started = mimic.getMimicSequenceController().start(SequenceRequest.focused(MimicSequence.STANDING_STILL, 0));
            if (!started) {
                ((CommandSourceStack)ctx.getSource()).sendFailure((Component)Component.literal((String)"The mimic could not start standing_still."));
                return 0;
            }
            ((CommandSourceStack)ctx.getSource()).sendSuccess(() -> Component.literal((String)"Mimic started standing still with focus 0 (10% player-stare chance)."), true);
            return 1;
        })).then(Commands.argument((String)"focus", (ArgumentType)IntegerArgumentType.integer((int)0, (int)3)).executes(ctx -> {
            mimicv3Entity mimic = mimiccommandCommand.getMimic(EntityArgument.getEntity((CommandContext)ctx, (String)"mimic"));
            int focus = IntegerArgumentType.getInteger((CommandContext)ctx, (String)"focus");
            boolean started = mimic.getMimicSequenceController().start(SequenceRequest.focused(MimicSequence.STANDING_STILL, focus));
            if (!started) {
                ((CommandSourceStack)ctx.getSource()).sendFailure((Component)Component.literal((String)"The mimic could not start standing_still."));
                return 0;
            }
            int playerStareChance = switch (focus) {
                case 1 -> 20;
                case 2 -> 40;
                case 3 -> 60;
                default -> 10;
            };
            ((CommandSourceStack)ctx.getSource()).sendSuccess(() -> Component.literal((String)("Mimic started standing still with focus " + focus + " (" + playerStareChance + "% player-stare chance).")), true);
            return 1;
        }))))).then(Commands.literal((String)"loiter1").then(((RequiredArgumentBuilder)Commands.argument((String)"mimic", (ArgumentType)EntityArgument.entity()).executes(ctx -> {
            mimicv3Entity mimic = mimiccommandCommand.getMimic(EntityArgument.getEntity((CommandContext)ctx, (String)"mimic"));
            int focus = 0;
            boolean started = mimic.getMimicSequenceController().start(SequenceRequest.focused(MimicSequence.LOITER1, focus));
            if (!started) {
                ((CommandSourceStack)ctx.getSource()).sendFailure((Component)Component.literal((String)"The mimic could not start the loiter1 sequence."));
                return 0;
            }
            ((CommandSourceStack)ctx.getSource()).sendSuccess(() -> Component.literal((String)"Mimic started loitering with focus 0 (10% player-stare chance)."), true);
            return 1;
        })).then(Commands.argument((String)"focus", (ArgumentType)IntegerArgumentType.integer((int)0, (int)3)).executes(ctx -> {
            mimicv3Entity mimic = mimiccommandCommand.getMimic(EntityArgument.getEntity((CommandContext)ctx, (String)"mimic"));
            int focus = IntegerArgumentType.getInteger((CommandContext)ctx, (String)"focus");
            boolean started = mimic.getMimicSequenceController().start(SequenceRequest.focused(MimicSequence.LOITER1, focus));
            if (!started) {
                ((CommandSourceStack)ctx.getSource()).sendFailure((Component)Component.literal((String)"The mimic could not start the loiter1 sequence."));
                return 0;
            }
            int stareChancePercent = switch (focus) {
                case 1 -> 20;
                case 2 -> 40;
                case 3 -> 60;
                default -> 10;
            };
            ((CommandSourceStack)ctx.getSource()).sendSuccess(() -> Component.literal((String)("Mimic started loitering with focus " + focus + " (" + stareChancePercent + "% player-stare chance).")), true);
            return 1;
        }))))).then(Commands.literal((String)"loiter2").then(Commands.argument((String)"mimic", (ArgumentType)EntityArgument.entity()).executes(ctx -> {
            mimicv3Entity mimic = mimiccommandCommand.getMimic(EntityArgument.getEntity((CommandContext)ctx, (String)"mimic"));
            boolean started = mimic.getMimicSequenceController().start(SequenceRequest.simple(MimicSequence.LOITER2));
            if (!started) {
                ((CommandSourceStack)ctx.getSource()).sendFailure((Component)Component.literal((String)"The mimic could not start the loiter2 sequence."));
                return 0;
            }
            ((CommandSourceStack)ctx.getSource()).sendSuccess(() -> Component.literal((String)"Mimic started sprint-jump loitering."), true);
            return 1;
        })))).then(Commands.literal((String)"loaded_movement").then(Commands.argument((String)"mimic", (ArgumentType)EntityArgument.entity()).executes(ctx -> {
            mimicv3Entity mimic = mimiccommandCommand.getMimic(EntityArgument.getEntity((CommandContext)ctx, (String)"mimic"));
            boolean started = mimic.getMimicSequenceController().start(SequenceRequest.simple(MimicSequence.LOADED_MOVEMENT));
            if (!started) {
                ((CommandSourceStack)ctx.getSource()).sendFailure((Component)Component.literal((String)"no LoadedMovement clip is currently available with enough room"));
                return 0;
            }
            ((CommandSourceStack)ctx.getSource()).sendSuccess(() -> Component.literal((String)"mimic started a LoadedMovement clip"), true);
            return 1;
        })))).then(Commands.literal((String)"loaded_look").then(Commands.argument((String)"mimic", (ArgumentType)EntityArgument.entity()).executes(ctx -> {
            mimicv3Entity mimic = mimiccommandCommand.getMimic(EntityArgument.getEntity((CommandContext)ctx, (String)"mimic"));
            boolean started = mimic.getMimicSequenceController().start(SequenceRequest.simple(MimicSequence.LOADED_LOOK));
            if (!started) {
                ((CommandSourceStack)ctx.getSource()).sendFailure((Component)Component.literal((String)"no LoadedLook clips are currently available with enough room"));
                return 0;
            }
            ((CommandSourceStack)ctx.getSource()).sendSuccess(() -> Component.literal((String)"mimic started LoadedLook"), true);
            return 1;
        })))).then(Commands.literal((String)"mine_tree").then(Commands.argument((String)"mimic", (ArgumentType)EntityArgument.entity()).executes(ctx -> {
            mimicv3Entity mimic = mimiccommandCommand.getMimic(EntityArgument.getEntity((CommandContext)ctx, (String)"mimic"));
            boolean started = mimic.getMimicSequenceController().start(SequenceRequest.simple(MimicSequence.MINE_TREE));
            if (!started) {
                ((CommandSourceStack)ctx.getSource()).sendFailure((Component)Component.literal((String)"no reachable tree was found within 40 blocks."));
                return 0;
            }
            ((CommandSourceStack)ctx.getSource()).sendSuccess(() -> Component.literal((String)"Mimic started mining a tree."), true);
            return 1;
        })))).then(Commands.literal((String)"search_chests").then(Commands.argument((String)"mimic", (ArgumentType)EntityArgument.entity()).executes(ctx -> {
            mimicv3Entity mimic = mimiccommandCommand.getMimic(EntityArgument.getEntity((CommandContext)ctx, (String)"mimic"));
            boolean started = mimic.getMimicSequenceController().start(SequenceRequest.simple(MimicSequence.SEARCH_CHESTS));
            if (!started) {
                ((CommandSourceStack)ctx.getSource()).sendFailure((Component)Component.literal((String)"No reachable chest was found within 60 blocks."));
                return 0;
            }
            ((CommandSourceStack)ctx.getSource()).sendSuccess(() -> Component.literal((String)"Mimic started searching chests."), true);
            return 1;
        })))).then(Commands.literal((String)"crafting_table").then(Commands.argument((String)"mimic", (ArgumentType)EntityArgument.entity()).executes(ctx -> {
            mimicv3Entity mimic = mimiccommandCommand.getMimic(EntityArgument.getEntity((CommandContext)ctx, (String)"mimic"));
            boolean started = mimic.getMimicSequenceController().start(SequenceRequest.simple(MimicSequence.CRAFTING_TABLE));
            if (!started) {
                ((CommandSourceStack)ctx.getSource()).sendFailure((Component)Component.literal((String)"No reachable crafting table was found within 35 blocks."));
                return 0;
            }
            BlockPos target = mimic.getMimicSequenceController().getCraftingTablePos();
            ((CommandSourceStack)ctx.getSource()).sendSuccess(() -> Component.literal((String)("Mimic sequence started: walking to crafting table at " + String.valueOf(target))), true);
            return 1;
        }))))).then(((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal((String)"sequence").then(Commands.literal((String)"follow_player").then(Commands.argument((String)"mimic", (ArgumentType)EntityArgument.entity()).then(Commands.argument((String)"player", (ArgumentType)EntityArgument.player()).executes(ctx -> {
            mimicv3Entity mimic = mimiccommandCommand.getMimic(EntityArgument.getEntity((CommandContext)ctx, (String)"mimic"));
            ServerPlayer player = EntityArgument.getPlayer((CommandContext)ctx, (String)"player");
            boolean started = mimic.getMimicSequenceController().start(SequenceRequest.targeted(MimicSequence.FOLLOW_PLAYER, (Player)player));
            if (!started) {
                ((CommandSourceStack)ctx.getSource()).sendFailure((Component)Component.literal((String)"Could not start follow-player sequence."));
                return 0;
            }
            ((CommandSourceStack)ctx.getSource()).sendSuccess(() -> Component.literal((String)("Mimic is traveling to " + player.getName().getString() + ". The timer will begin after arrival")), true);
            return 1;
        }))))).then(((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal((String)"master").then(Commands.literal((String)"start").then(Commands.argument((String)"mimic", (ArgumentType)EntityArgument.entity()).executes(ctx -> {
            mimicv3Entity mimic = mimiccommandCommand.getMimic(EntityArgument.getEntity((CommandContext)ctx, (String)"mimic"));
            mimic.getMasterSequenceController().start();
            ((CommandSourceStack)ctx.getSource()).sendSuccess(() -> Component.literal((String)"mimic master sequence enabled"), true);
            return 1;
        })))).then(Commands.literal((String)"stop").then(Commands.argument((String)"mimic", (ArgumentType)EntityArgument.entity()).executes(ctx -> {
            mimicv3Entity mimic = mimiccommandCommand.getMimic(EntityArgument.getEntity((CommandContext)ctx, (String)"mimic"));
            mimic.getMasterSequenceController().stop();
            ((CommandSourceStack)ctx.getSource()).sendSuccess(() -> Component.literal((String)"mimic master sequence disabled."), true);
            return 1;
        })))).then(Commands.literal((String)"status").then(Commands.argument((String)"mimic", (ArgumentType)EntityArgument.entity()).executes(ctx -> {
            mimicv3Entity mimic = mimiccommandCommand.getMimic(EntityArgument.getEntity((CommandContext)ctx, (String)"mimic"));
            MimicRoutine master = mimic.getMasterSequenceController();
            ((CommandSourceStack)ctx.getSource()).sendSuccess(() -> Component.literal((String)("Enabled: " + master.isEnabled() + ", sequence: " + master.hasSequence() + ", state: " + String.valueOf((Object)master.getState()))), false);
            return 1;
        }))))).then(Commands.literal((String)"stop").then(Commands.argument((String)"mimic", (ArgumentType)EntityArgument.entity()).executes(ctx -> {
            mimicv3Entity mimic = mimiccommandCommand.getMimic(EntityArgument.getEntity((CommandContext)ctx, (String)"mimic"));
            mimic.getMimicSequenceController().stopCurrentSequence();
            ((CommandSourceStack)ctx.getSource()).sendSuccess(() -> Component.literal((String)"FUCK."), true);
            return 1;
        }))))).then(Commands.literal((String)"goto").then(Commands.argument((String)"mimic", (ArgumentType)EntityArgument.entity()).then(Commands.argument((String)"pos", (ArgumentType)BlockPosArgument.blockPos()).then(Commands.argument((String)"speed", (ArgumentType)DoubleArgumentType.doubleArg((double)0.1, (double)5.0)).executes(ctx -> {
            mimicv3Entity mimic = mimiccommandCommand.getMimic(EntityArgument.getEntity((CommandContext)ctx, (String)"mimic"));
            BlockPos pos = BlockPosArgument.getLoadedBlockPos((CommandContext)ctx, (String)"pos");
            double speed = DoubleArgumentType.getDouble((CommandContext)ctx, (String)"speed");
            mimic.getMimicPathController().setCommand(MimicPathCommand.goNear(pos, 2, speed));
            ((CommandSourceStack)ctx.getSource()).sendSuccess(() -> Component.literal((String)("mimic moving to " + String.valueOf(pos))), true);
            return 1;
        })))))).then(Commands.literal((String)"follow").then(Commands.argument((String)"mimic", (ArgumentType)EntityArgument.entity()).then(Commands.argument((String)"target", (ArgumentType)EntityArgument.entity()).then(Commands.argument((String)"range", (ArgumentType)IntegerArgumentType.integer((int)1, (int)128)).then(Commands.argument((String)"speed", (ArgumentType)DoubleArgumentType.doubleArg((double)0.1, (double)5.0)).executes(ctx -> {
            mimicv3Entity mimic = mimiccommandCommand.getMimic(EntityArgument.getEntity((CommandContext)ctx, (String)"mimic"));
            Entity target = EntityArgument.getEntity((CommandContext)ctx, (String)"target");
            int range = IntegerArgumentType.getInteger((CommandContext)ctx, (String)"range");
            double speed = DoubleArgumentType.getDouble((CommandContext)ctx, (String)"speed");
            mimic.getMimicPathController().setCommand(MimicPathCommand.follow(target, range, speed));
            ((CommandSourceStack)ctx.getSource()).sendSuccess(() -> Component.literal((String)"mimic following target"), true);
            return 1;
        }))))))).then(Commands.literal((String)"avoid").then(Commands.argument((String)"mimic", (ArgumentType)EntityArgument.entity()).then(Commands.argument((String)"target", (ArgumentType)EntityArgument.entity()).then(Commands.argument((String)"range", (ArgumentType)IntegerArgumentType.integer((int)1, (int)128)).then(Commands.argument((String)"speed", (ArgumentType)DoubleArgumentType.doubleArg((double)0.1, (double)5.0)).executes(ctx -> {
            mimicv3Entity mimic = mimiccommandCommand.getMimic(EntityArgument.getEntity((CommandContext)ctx, (String)"mimic"));
            Entity target = EntityArgument.getEntity((CommandContext)ctx, (String)"target");
            int range = IntegerArgumentType.getInteger((CommandContext)ctx, (String)"range");
            double speed = DoubleArgumentType.getDouble((CommandContext)ctx, (String)"speed");
            mimic.getMimicPathController().setCommand(MimicPathCommand.avoid(target, range, speed));
            ((CommandSourceStack)ctx.getSource()).sendSuccess(() -> Component.literal((String)"mimic avoiding target"), true);
            return 1;
        }))))))).then(Commands.literal((String)"look").then(Commands.argument((String)"mimic", (ArgumentType)EntityArgument.entity()).then(Commands.argument((String)"target", (ArgumentType)EntityArgument.entity()).then(Commands.argument((String)"ticks", (ArgumentType)IntegerArgumentType.integer((int)1, (int)1200)).executes(ctx -> {
            mimicv3Entity mimic = mimiccommandCommand.getMimic(EntityArgument.getEntity((CommandContext)ctx, (String)"mimic"));
            Entity target = EntityArgument.getEntity((CommandContext)ctx, (String)"target");
            int ticks = IntegerArgumentType.getInteger((CommandContext)ctx, (String)"ticks");
            mimic.getMimicPathController().setCommand(MimicPathCommand.lookAt(target, ticks));
            ((CommandSourceStack)ctx.getSource()).sendSuccess(() -> Component.literal((String)"mimic looking at target"), true);
            return 1;
        })))))).then(Commands.literal((String)"stalk").then(Commands.argument((String)"mimic", (ArgumentType)EntityArgument.entity()).then(Commands.argument((String)"target", (ArgumentType)EntityArgument.entity()).then(Commands.argument((String)"minRange", (ArgumentType)IntegerArgumentType.integer((int)1, (int)128)).then(Commands.argument((String)"maxRange", (ArgumentType)IntegerArgumentType.integer((int)1, (int)128)).then(Commands.argument((String)"speed", (ArgumentType)DoubleArgumentType.doubleArg((double)0.1, (double)5.0)).executes(ctx -> {
            mimicv3Entity mimic = mimiccommandCommand.getMimic(EntityArgument.getEntity((CommandContext)ctx, (String)"mimic"));
            Entity target = EntityArgument.getEntity((CommandContext)ctx, (String)"target");
            int minRange = IntegerArgumentType.getInteger((CommandContext)ctx, (String)"minRange");
            int maxRange = IntegerArgumentType.getInteger((CommandContext)ctx, (String)"maxRange");
            double speed = DoubleArgumentType.getDouble((CommandContext)ctx, (String)"speed");
            mimic.getMimicPathController().setCommand(MimicPathCommand.stalk(target, minRange, maxRange, speed));
            ((CommandSourceStack)ctx.getSource()).sendSuccess(() -> Component.literal((String)"mimic stalking target"), true);
            return 1;
        })))))))).then(Commands.literal((String)"seen").then(Commands.argument((String)"mimic", (ArgumentType)EntityArgument.entity()).executes(ctx -> {
            mimicv3Entity mimic = mimiccommandCommand.getMimic(EntityArgument.getEntity((CommandContext)ctx, (String)"mimic"));
            Collection<SeenPlayerInfo> seenPlayers = mimic.getPerception().getSeenPlayers();
            if (seenPlayers.isEmpty()) {
                ((CommandSourceStack)ctx.getSource()).sendSuccess(() -> Component.literal((String)"mimic sees no players."), false);
                return 1;
            }
            String names = seenPlayers.stream().map(info -> info.playerName + " (" + Math.round(info.distance) + " blocks)").collect(Collectors.joining(", "));
            ((CommandSourceStack)ctx.getSource()).sendSuccess(() -> Component.literal((String)("mimic sees: " + names)), false);
            return 1;
        })))).then(Commands.literal((String)"watching").then(Commands.argument((String)"mimic", (ArgumentType)EntityArgument.entity()).executes(ctx -> {
            mimicv3Entity mimic = mimiccommandCommand.getMimic(EntityArgument.getEntity((CommandContext)ctx, (String)"mimic"));
            List<Player> watchingPlayers = mimic.getPerception().getWatchingPlayers();
            if (watchingPlayers.isEmpty()) {
                ((CommandSourceStack)ctx.getSource()).sendSuccess(() -> Component.literal((String)"No players are watching the mimic."), false);
                return 1;
            }
            String names = watchingPlayers.stream().map(player -> player.getName().getString() + " (" + Math.round(player.distanceTo((Entity)mimic)) + " blocks)").collect(Collectors.joining(", "));
            ((CommandSourceStack)ctx.getSource()).sendSuccess(() -> Component.literal((String)("Players watching mimic: " + names)), false);
            return 1;
        })))).then(Commands.literal((String)"lookplayer").then(Commands.argument((String)"mimic", (ArgumentType)EntityArgument.entity()).then(Commands.argument((String)"target", (ArgumentType)EntityArgument.entity()).then(Commands.argument((String)"ticks", (ArgumentType)IntegerArgumentType.integer((int)1, (int)1200)).executes(ctx -> {
            mimicv3Entity mimic = mimiccommandCommand.getMimic(EntityArgument.getEntity((CommandContext)ctx, (String)"mimic"));
            Entity target = EntityArgument.getEntity((CommandContext)ctx, (String)"target");
            int ticks = 99999999;
            mimic.getMimicLookController().lookAtEntity(target, ticks);
            ((CommandSourceStack)ctx.getSource()).sendSuccess(() -> Component.literal((String)("Mimic looking at target for " + ticks + " ticks.")), false);
            return 1;
        })))))).then(Commands.literal((String)"lookblock").then(Commands.argument((String)"mimic", (ArgumentType)EntityArgument.entity()).then(Commands.argument((String)"pos", (ArgumentType)BlockPosArgument.blockPos()).then(Commands.argument((String)"ticks", (ArgumentType)IntegerArgumentType.integer((int)1, (int)1200)).executes(ctx -> {
            mimicv3Entity mimic = mimiccommandCommand.getMimic(EntityArgument.getEntity((CommandContext)ctx, (String)"mimic"));
            BlockPos pos = BlockPosArgument.getLoadedBlockPos((CommandContext)ctx, (String)"pos");
            int ticks = 1;
            mimic.getMimicLookController().lookAtBlock(pos, ticks);
            ((CommandSourceStack)ctx.getSource()).sendSuccess(() -> Component.literal((String)("Mimic looking at block " + String.valueOf(pos) + " for " + ticks + " ticks.")), false);
            return 1;
        })))))).then(Commands.literal((String)"stoplook").then(Commands.argument((String)"mimic", (ArgumentType)EntityArgument.entity()).executes(ctx -> {
            mimicv3Entity mimic = mimiccommandCommand.getMimic(EntityArgument.getEntity((CommandContext)ctx, (String)"mimic"));
            mimic.getMimicLookController().stopLooking();
            ((CommandSourceStack)ctx.getSource()).sendSuccess(() -> Component.literal((String)"Mimic stopped looking."), false);
            return 1;
        })))).then(((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal((String)"lookmode").then(Commands.literal((String)"loose").then(Commands.argument((String)"mimic", (ArgumentType)EntityArgument.entity()).then(((RequiredArgumentBuilder)Commands.argument((String)"target", (ArgumentType)EntityArgument.entity()).executes(ctx -> mimiccommandCommand.startLooseLook((CommandContext<CommandSourceStack>)ctx, 2))).then(Commands.argument((String)"speedType", (ArgumentType)IntegerArgumentType.integer((int)1, (int)4)).executes(ctx -> mimiccommandCommand.startLooseLook((CommandContext<CommandSourceStack>)ctx, IntegerArgumentType.getInteger((CommandContext)ctx, (String)"speedType")))))))).then(Commands.literal((String)"direct").then(Commands.argument((String)"mimic", (ArgumentType)EntityArgument.entity()).then(Commands.argument((String)"target", (ArgumentType)EntityArgument.entity()).executes(ctx -> {
            mimicv3Entity mimic = mimiccommandCommand.getMimic(EntityArgument.getEntity((CommandContext)ctx, (String)"mimic"));
            Entity target = EntityArgument.getEntity((CommandContext)ctx, (String)"target");
            int ticks = 99999999;
            mimic.getMimicLookController().lookAtEntity(target, ticks);
            ((CommandSourceStack)ctx.getSource()).sendSuccess(() -> Component.literal((String)("Mimic look mode set to DIRECT_LOOK for " + ticks + " ticks.")), false);
            return 1;
        }))))).then(Commands.literal((String)"playerHigh").then(Commands.argument((String)"mimic", (ArgumentType)EntityArgument.entity()).then(Commands.argument((String)"target", (ArgumentType)EntityArgument.entity()).executes(ctx -> {
            mimicv3Entity mimic = mimiccommandCommand.getMimic(EntityArgument.getEntity((CommandContext)ctx, (String)"mimic"));
            Entity target = EntityArgument.getEntity((CommandContext)ctx, (String)"target");
            int ticks = 99999999;
            mimic.getMimicLookController().playerLookHigh(target, ticks);
            ((CommandSourceStack)ctx.getSource()).sendSuccess(() -> Component.literal((String)("Mimic look mode set to LOOK_AT_PLAYER for " + ticks + " ticks.")), false);
            return 1;
        }))))).then(Commands.literal((String)"playerMedium").then(Commands.argument((String)"mimic", (ArgumentType)EntityArgument.entity()).then(Commands.argument((String)"target", (ArgumentType)EntityArgument.entity()).executes(ctx -> {
            mimicv3Entity mimic = mimiccommandCommand.getMimic(EntityArgument.getEntity((CommandContext)ctx, (String)"mimic"));
            Entity target = EntityArgument.getEntity((CommandContext)ctx, (String)"target");
            int ticks = 99999999;
            mimic.getMimicLookController().playerLookMedium(target, ticks);
            ((CommandSourceStack)ctx.getSource()).sendSuccess(() -> Component.literal((String)("Mimic look mode set to PLAYER_LOOK_MEDIUM for " + ticks + " ticks.")), false);
            return 1;
        }))))).then(Commands.literal((String)"playerAnyMedium").then(Commands.argument((String)"mimic", (ArgumentType)EntityArgument.entity()).executes(ctx -> {
            mimicv3Entity mimic = mimiccommandCommand.getMimic(EntityArgument.getEntity((CommandContext)ctx, (String)"mimic"));
            Entity target = mimiccommandCommand.getAnyVisiblePlayer(mimic);
            int ticks = 99999999;
            mimic.getMimicLookController().playerLookMedium(target, ticks);
            ((CommandSourceStack)ctx.getSource()).sendSuccess(() -> Component.literal((String)"Mimic medium-looking at random visible player."), false);
            return 1;
        })))).then(Commands.literal((String)"playerAnyHigh").then(Commands.argument((String)"mimic", (ArgumentType)EntityArgument.entity()).executes(ctx -> {
            mimicv3Entity mimic = mimiccommandCommand.getMimic(EntityArgument.getEntity((CommandContext)ctx, (String)"mimic"));
            Entity target = mimiccommandCommand.getAnyVisiblePlayer(mimic);
            int ticks = 99999999;
            mimic.getMimicLookController().playerLookHigh(target, ticks);
            ((CommandSourceStack)ctx.getSource()).sendSuccess(() -> Component.literal((String)"Mimic medium-looking at random visible player."), false);
            return 1;
        })))).then(Commands.literal((String)"stop").then(Commands.argument((String)"mimic", (ArgumentType)EntityArgument.entity()).executes(ctx -> {
            mimicv3Entity mimic = mimiccommandCommand.getMimic(EntityArgument.getEntity((CommandContext)ctx, (String)"mimic"));
            mimic.getMimicLookController().stopLooking();
            ((CommandSourceStack)ctx.getSource()).sendSuccess(() -> Component.literal((String)"Mimic look mode stopped."), false);
            return 1;
        }))))).then(((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal((String)"horror").then(Commands.literal((String)"paul").then(Commands.argument((String)"mimic", (ArgumentType)EntityArgument.entity()).then(Commands.argument((String)"target", (ArgumentType)EntityArgument.player()).executes(ctx -> mimiccommandCommand.startHorrorTransition((CommandContext<CommandSourceStack>)ctx, MimicRoutine.HorrorForm.PAUL)))))).then(Commands.literal((String)"mrbug").then(Commands.argument((String)"mimic", (ArgumentType)EntityArgument.entity()).then(Commands.argument((String)"target", (ArgumentType)EntityArgument.player()).executes(ctx -> mimiccommandCommand.startHorrorTransition((CommandContext<CommandSourceStack>)ctx, MimicRoutine.HorrorForm.MRBUG)))))).then(Commands.argument((String)"mimic", (ArgumentType)EntityArgument.entity()).then(Commands.argument((String)"target", (ArgumentType)EntityArgument.player()).executes(ctx -> mimiccommandCommand.startHorrorTransition((CommandContext<CommandSourceStack>)ctx, MimicRoutine.HorrorForm.AUTO)))))).then(Commands.literal((String)"filmsummon").then(Commands.argument((String)"entity_type", (ArgumentType)StringArgumentType.word()).executes(ctx -> mimiccommandCommand.filmSummon((CommandSourceStack)ctx.getSource(), StringArgumentType.getString((CommandContext)ctx, (String)"entity_type")))))).then(Commands.literal((String)"filmkill").executes(ctx -> mimiccommandCommand.filmKill((CommandSourceStack)ctx.getSource())))).then(Commands.literal((String)"filmBlock").then(Commands.argument((String)"color", (ArgumentType)StringArgumentType.word()).executes(ctx -> mimiccommandCommand.filmBlock((CommandSourceStack)ctx.getSource(), StringArgumentType.getString((CommandContext)ctx, (String)"color")))))).then(Commands.literal((String)"highlight").executes(ctx -> mimiccommandCommand.highlightAllMimics((CommandSourceStack)ctx.getSource())))).then(Commands.literal((String)"navigableland").executes(ctx -> mimiccommandCommand.findNavigableLand((CommandSourceStack)ctx.getSource())))).then(((LiteralArgumentBuilder)Commands.literal((String)"debug").then(Commands.literal((String)"hold").executes(ctx -> mimiccommandCommand.debugHoldRandomItem((CommandSourceStack)ctx.getSource())))).then(((LiteralArgumentBuilder)Commands.literal((String)"clipPlay").then(Commands.literal((String)"suspicion").then(Commands.argument((String)"clipNumber", (ArgumentType)IntegerArgumentType.integer((int)1)).executes(ctx -> mimiccommandCommand.debugPlayPrerecordedClip((CommandSourceStack)ctx.getSource(), MovementClipStore.PrerecordedKind.SUSPICION, "suspicion", IntegerArgumentType.getInteger((CommandContext)ctx, (String)"clipNumber")))))).then(Commands.literal((String)"greeting").then(Commands.argument((String)"clipNumber", (ArgumentType)IntegerArgumentType.integer((int)1)).executes(ctx -> mimiccommandCommand.debugPlayPrerecordedClip((CommandSourceStack)ctx.getSource(), MovementClipStore.PrerecordedKind.MEETING, "greeting", IntegerArgumentType.getInteger((CommandContext)ctx, (String)"clipNumber")))))))).then(Commands.literal((String)"stop").then(Commands.argument((String)"mimic", (ArgumentType)EntityArgument.entity()).executes(ctx -> {
            mimicv3Entity mimic = mimiccommandCommand.getMimic(EntityArgument.getEntity((CommandContext)ctx, (String)"mimic"));
            mimic.getMimicPathController().setCommand(MimicPathCommand.stop());
            ((CommandSourceStack)ctx.getSource()).sendSuccess(() -> Component.literal((String)"mimic stopped"), true);
            return 1;
        })))));
    }

    private static int findNavigableLand(CommandSourceStack source) throws CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        BlockPos origin = player.blockPosition();
        source.sendSuccess(() -> Component.literal((String)"Scanning for connected navigable land within set blocks..."), false);
        NavigableLandScanner.Result result = NavigableLandScanner.find(source.getLevel(), origin);
        if (result.blocks().isEmpty()) {
            source.sendFailure((Component)Component.literal((String)"NO NAVIGABLE LAND FOUND"));
            return 0;
        }
        int color = NAVIGABLE_LAND_COLORS[Math.floorMod(NEXT_NAVIGABLE_LAND_COLOR.getAndIncrement(), NAVIGABLE_LAND_COLORS.length)];
        PacketDistributor.sendToPlayer((ServerPlayer)player, (CustomPacketPayload)new ClientboundNavigableLandPayload(color, result.blocks()), (CustomPacketPayload[])new CustomPacketPayload[0]);
        if (!result.largeSetFound()) {
            source.sendFailure((Component)Component.literal((String)("No large block set found; returning the largest set found {" + result.blocks().size() + " connected blocks}")));
            return result.blocks().size();
        }
        source.sendSuccess(() -> Component.literal((String)("Highlighted a connected navigable set of " + result.blocks().size() + " blocks, found " + result.seedDistance() + " blocks from origin")), false);
        return result.blocks().size();
    }

    private static int debugHoldRandomItem(CommandSourceStack source) {
        AABB searchArea = new AABB(source.getPosition(), source.getPosition()).inflate(256.0);
        mimicv3Entity mimic = source.getLevel().getEntitiesOfClass(mimicv3Entity.class, searchArea).stream().min(Comparator.comparingDouble(candidate -> candidate.distanceToSqr(source.getPosition()))).orElse(null);
        if (mimic == null) {
            source.sendFailure((Component)Component.literal((String)"erm no mimic found within 256 blocks."));
            return 0;
        }
        if (!mimic.debugHoldRandomInventoryItem()) {
            source.sendFailure((Component)Component.literal((String)" nearest mimic has nothing in its inventory"));
            return 0;
        }
        source.sendSuccess(() -> Component.literal((String)"The nearest mimic switched its item in hand"), false);
        return 1;
    }

    private static int highlightAllMimics(CommandSourceStack source) {
        String teamName;
        ServerScoreboard scoreboard = source.getServer().getScoreboard();
        PlayerTeam redTeam = scoreboard.getPlayerTeam(teamName = "mimic_red_highlight");
        if (redTeam == null) {
            redTeam = scoreboard.addPlayerTeam(teamName);
        }
        redTeam.setColor(ChatFormatting.RED);
        int highlighted = 0;
        for (ServerLevel level : source.getServer().getAllLevels()) {
            for (Entity entity : level.getAllEntities()) {
                mimicv3Entity mimic;
                if (!(entity instanceof mimicv3Entity) || (mimic = (mimicv3Entity)entity).isRemoved()) continue;
                mimic.setGlowingTag(true);
                scoreboard.addPlayerToTeam(mimic.getScoreboardName(), redTeam);
                ++highlighted;
            }
        }
        int result = highlighted;
        source.sendSuccess(() -> Component.literal((String)("Highlighted " + result + (result == 1 ? " mimic" : " mimics") + " in red.")), true);
        return highlighted;
    }

    private static int filmSummon(CommandSourceStack source, String suppliedId) throws CommandSyntaxException {
        ResourceLocation entityId = ResourceLocation.tryParse((String)suppliedId);
        if (entityId == null || !BuiltInRegistries.ENTITY_TYPE.containsKey(entityId)) {
            throw new SimpleCommandExceptionType((Message)Component.literal((String)("Unknown entity type: " + suppliedId))).create();
        }
        ServerLevel level = source.getLevel();
        EntityType type = (EntityType)BuiltInRegistries.ENTITY_TYPE.get(entityId);
        Entity spawned = type.create((Level)level);
        if (spawned == null) {
            throw new SimpleCommandExceptionType((Message)Component.literal((String)("entity cannot be created directly: " + String.valueOf(entityId)))).create();
        }
        BlockPos filmPosition = new BlockPos(101, 67, 127);
        spawned.moveTo(101.0, 67.0, 127.0, 0.0f, 0.0f);
        if (spawned instanceof Mob) {
            Mob mob = (Mob)spawned;
            mob.finalizeSpawn((ServerLevelAccessor)level, level.getCurrentDifficultyAt(filmPosition), MobSpawnType.COMMAND, null);
        }
        if (!level.addFreshEntity(spawned)) {
            throw new SimpleCommandExceptionType((Message)Component.literal((String)("Failed to add entity to the world: " + String.valueOf(entityId)))).create();
        }
        FilmYawLockManager.lock(spawned);
        source.sendSuccess(() -> Component.literal((String)("summoned " + String.valueOf(entityId) + " at 101, 67, 127 with yaw locked to 0")), true);
        return 1;
    }

    private static int filmKill(CommandSourceStack source) {
        ServerLevel level = source.getLevel();
        AABB filmPoint = new AABB(100.99, 66.99, 126.99, 101.01, 67.01, 127.01);
        ArrayList entities = new ArrayList(level.getEntities((Entity)null, filmPoint, entity -> !entity.isRemoved()));
        entities.forEach(Entity::kill);
        int killed = entities.size();
        source.sendSuccess(() -> Component.literal((String)("Killed " + killed + (killed == 1 ? " entity" : " entities") + " at 101, 67, 127")), true);
        return killed;
    }

    private static int filmBlock(CommandSourceStack source, String requestedColor) {
        Block replacement;
        String color;
        switch (color = requestedColor.toLowerCase(Locale.ROOT)) {
            case "red": {
                Block block = (Block)mimicModBlocks.RED_GLOW_BLOCK.get();
                break;
            }
            case "green": {
                Block block = (Block)mimicModBlocks.GREEN_GLOW_BLOCK.get();
                break;
            }
            case "blue": {
                Block block = (Block)mimicModBlocks.BLUE_GLOW_BLOCK.get();
                break;
            }
            case "yellow": {
                Block block = (Block)mimicModBlocks.YELLOW_GLOW_BLOCK.get();
                break;
            }
            case "orange": {
                Block block = (Block)mimicModBlocks.ORANGE_GLOW_BLOCK.get();
                break;
            }
            case "purple": {
                Block block = (Block)mimicModBlocks.PURPLE_GLOW_BLOCK.get();
                break;
            }
            case "pink": {
                Block block = (Block)mimicModBlocks.PINK_GLOW_BLOCK.get();
                break;
            }
            default: {
                Block block = replacement = null;
            }
        }
        if (replacement == null) {
            source.sendFailure((Component)Component.literal((String)"Unknown glow color. Use red, green, blue, yellow, orange, purple, or pink."));
            return 0;
        }
        ServerLevel level = source.getLevel();
        BlockPos center = BlockPos.containing((Position)source.getPosition());
        int centerChunkX = center.getX() >> 4;
        int centerChunkZ = center.getZ() >> 4;
        int chunkRadius = 8;
        ArrayList<BlockPos> glowPositions = new ArrayList<BlockPos>();
        for (int chunkX = centerChunkX - chunkRadius; chunkX <= centerChunkX + chunkRadius; ++chunkX) {
            for (int chunkZ = centerChunkZ - chunkRadius; chunkZ <= centerChunkZ + chunkRadius; ++chunkZ) {
                LevelChunk chunk = level.getChunkSource().getChunkNow(chunkX, chunkZ);
                if (chunk == null) continue;
                for (BlockPos position : new ArrayList(chunk.getBlockEntities().keySet())) {
                    if (!mimiccommandCommand.isGlowBlock(level.getBlockState(position).getBlock())) continue;
                    glowPositions.add(position.immutable());
                }
            }
        }
        for (BlockPos position : glowPositions) {
            level.setBlock(position, replacement.defaultBlockState(), 3);
        }
        int replaced = glowPositions.size();
        source.sendSuccess(() -> Component.literal((String)("Changed " + replaced + " glow " + (replaced == 1 ? "block" : "blocks") + " to " + color + ".")), true);
        return replaced;
    }

    private static boolean isGlowBlock(Block block) {
        return block == mimicModBlocks.RED_GLOW_BLOCK.get() || block == mimicModBlocks.GREEN_GLOW_BLOCK.get() || block == mimicModBlocks.BLUE_GLOW_BLOCK.get() || block == mimicModBlocks.YELLOW_GLOW_BLOCK.get() || block == mimicModBlocks.ORANGE_GLOW_BLOCK.get() || block == mimicModBlocks.PURPLE_GLOW_BLOCK.get() || block == mimicModBlocks.PINK_GLOW_BLOCK.get();
    }

    private static mimicv3Entity getMimic(Entity entity) throws CommandSyntaxException {
        if (entity instanceof mimicv3Entity) {
            mimicv3Entity mimic = (mimicv3Entity)entity;
            return mimic;
        }
        throw NOT_mimic.create();
    }
}
