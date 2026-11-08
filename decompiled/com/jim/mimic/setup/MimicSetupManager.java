/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.brigadier.arguments.ArgumentType
 *  com.mojang.brigadier.arguments.IntegerArgumentType
 *  com.mojang.brigadier.builder.LiteralArgumentBuilder
 *  com.mojang.brigadier.context.CommandContext
 *  com.mojang.brigadier.suggestion.SuggestionsBuilder
 *  net.minecraft.ChatFormatting
 *  net.minecraft.commands.CommandSourceStack
 *  net.minecraft.commands.Commands
 *  net.minecraft.commands.SharedSuggestionProvider
 *  net.minecraft.commands.arguments.ResourceLocationArgument
 *  net.minecraft.core.registries.BuiltInRegistries
 *  net.minecraft.network.chat.ClickEvent
 *  net.minecraft.network.chat.ClickEvent$Action
 *  net.minecraft.network.chat.Component
 *  net.minecraft.network.chat.HoverEvent
 *  net.minecraft.network.chat.HoverEvent$Action
 *  net.minecraft.network.chat.MutableComponent
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.server.MinecraftServer
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.world.entity.EntityType
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.level.GameRules
 *  net.minecraft.world.level.GameRules$BooleanValue
 *  net.neoforged.bus.api.SubscribeEvent
 *  net.neoforged.fml.common.EventBusSubscriber
 *  net.neoforged.fml.loading.FMLPaths
 *  net.neoforged.neoforge.event.RegisterCommandsEvent
 *  net.neoforged.neoforge.event.entity.player.PlayerEvent$PlayerChangedDimensionEvent
 *  net.neoforged.neoforge.event.entity.player.PlayerEvent$PlayerLoggedInEvent
 *  net.neoforged.neoforge.event.server.ServerStartedEvent
 */
package com.jim.mimic.setup;

import com.jim.mimic.compat.JimsMineSpawnRules;
import com.jim.mimic.mimicMod;
import com.jim.mimic.movement.MoveClipRecorder;
import com.jim.mimic.setup.JimsMinePaulasaurusProgressStore;
import com.jim.mimic.setup.JimsMineProgressStore;
import com.jim.mimic.setup.MimicSetupStore;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.io.IOException;
import java.nio.file.FileVisitOption;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.attribute.FileAttribute;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.ResourceLocationArgument;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameRules;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;

@EventBusSubscriber(modid="jimsmineshaft")
public final class MimicSetupManager {
    private static final int MODERATOR_PERMISSION_LEVEL = 2;
    private static final long CONFIRMATION_WINDOW_MILLIS = 30000L;
    private static final Map<UUID, Long> RESTART_CONFIRMATIONS = new ConcurrentHashMap<UUID, Long>();
    private static final Set<ResourceLocation> INITIALIZED_LEVEL_TIMES = ConcurrentHashMap.newKeySet();
    private static volatile boolean pastRoundDataPresent;

    private MimicSetupManager() {
    }

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        ((GameRules.BooleanValue)event.getServer().getGameRules().getRule(GameRules.RULE_SHOWDEATHMESSAGES)).set(false, event.getServer());
        pastRoundDataPresent = MimicSetupManager.hasPastRoundData();
        RESTART_CONFIRMATIONS.clear();
        INITIALIZED_LEVEL_TIMES.clear();
        for (ServerPlayer player : event.getServer().getPlayerList().getPlayers()) {
            MimicSetupManager.notifyModeratorIfNeeded(player);
        }
    }

    @SubscribeEvent
    public static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        Player player = event.getEntity();
        if (player instanceof ServerPlayer) {
            ServerPlayer player2 = (ServerPlayer)player;
            MimicSetupManager.initializeLevelTime(player2);
            MimicSetupManager.notifyModeratorIfNeeded(player2);
        }
    }

    @SubscribeEvent
    public static void onPlayerChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        Player player = event.getEntity();
        if (player instanceof ServerPlayer) {
            ServerPlayer player2 = (ServerPlayer)player;
            MimicSetupManager.initializeLevelTime(player2);
        }
    }

    private static void initializeLevelTime(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        if (JimsMineSpawnRules.levelNumber(level) == 0 || !INITIALIZED_LEVEL_TIMES.add(level.dimension().location())) {
            return;
        }
        level.setDayTime(18000L);
        ((GameRules.BooleanValue)level.getGameRules().getRule(GameRules.RULE_DAYLIGHT)).set(false, level.getServer());
    }

    @SubscribeEvent
    public static void registerCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register((LiteralArgumentBuilder)Commands.literal((String)"jimsmine").then(((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal((String)"mimic").requires(source -> source.hasPermission(2))).then(((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal((String)"configure").executes(context -> MimicSetupManager.showConfiguration((CommandSourceStack)context.getSource()))).then(Commands.literal((String)"finish").executes(context -> MimicSetupManager.finishConfiguration((CommandSourceStack)context.getSource())))).then(((LiteralArgumentBuilder)Commands.literal((String)"customTransformation").then(Commands.literal((String)"default").executes(context -> MimicSetupManager.setCustomTransformation((CommandSourceStack)context.getSource(), "")))).then(Commands.argument((String)"entity", (ArgumentType)ResourceLocationArgument.id()).suggests((context, builder) -> SharedSuggestionProvider.suggestResource((Iterable)BuiltInRegistries.ENTITY_TYPE.keySet(), (SuggestionsBuilder)builder)).executes(context -> MimicSetupManager.setCustomTransformation((CommandSourceStack)context.getSource(), ResourceLocationArgument.getId((CommandContext)context, (String)"entity").toString()))))).then(((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal((String)"mode").then(Commands.literal((String)"paul").executes(context -> MimicSetupManager.setSpawnMode((CommandSourceStack)context.getSource(), MimicSetupStore.SpawnMode.PAUL_MODE)))).then(Commands.literal((String)"autospawn").executes(context -> MimicSetupManager.setSpawnMode((CommandSourceStack)context.getSource(), MimicSetupStore.SpawnMode.AUTOSPAWN)))).then(Commands.literal((String)"everythingbagel").executes(context -> MimicSetupManager.setSpawnMode((CommandSourceStack)context.getSource(), MimicSetupStore.SpawnMode.EVERYTHING_BAGEL)))).then(Commands.literal((String)"jimsmine").executes(context -> MimicSetupManager.setSpawnMode((CommandSourceStack)context.getSource(), MimicSetupStore.SpawnMode.JIMS_MINE)))))).then(Commands.literal((String)"jimsmine").then(Commands.literal((String)"true").executes(context -> MimicSetupManager.setSpawnMode((CommandSourceStack)context.getSource(), MimicSetupStore.SpawnMode.JIMS_MINE))))).then(Commands.literal((String)"huntTimer").then(Commands.argument((String)"minimumMinutes", (ArgumentType)IntegerArgumentType.integer((int)1, (int)99)).then(Commands.argument((String)"maximumMinutes", (ArgumentType)IntegerArgumentType.integer((int)1, (int)99)).executes(context -> MimicSetupManager.setHuntTimer((CommandSourceStack)context.getSource(), IntegerArgumentType.getInteger((CommandContext)context, (String)"minimumMinutes"), IntegerArgumentType.getInteger((CommandContext)context, (String)"maximumMinutes"))))))).then(Commands.literal((String)"proximityRadius").then(Commands.argument((String)"blocks", (ArgumentType)IntegerArgumentType.integer((int)20, (int)50)).executes(context -> MimicSetupManager.setProximityRadius((CommandSourceStack)context.getSource(), IntegerArgumentType.getInteger((CommandContext)context, (String)"blocks")))))).then(((LiteralArgumentBuilder)Commands.literal((String)"restartGame").executes(context -> MimicSetupManager.requestRestart((CommandSourceStack)context.getSource()))).then(Commands.literal((String)"confirm").executes(context -> MimicSetupManager.confirmRestart((CommandSourceStack)context.getSource()))))));
    }

    private static void notifyModeratorIfNeeded(ServerPlayer player) {
        if (!player.hasPermissions(2)) {
            return;
        }
        if (!MimicSetupStore.isConfigured()) {
            MimicSetupManager.sendSetupInvitation(player);
        }
        if (pastRoundDataPresent) {
            MimicSetupManager.sendPastRoundWarning(player);
        }
    }

    private static void sendSetupInvitation(ServerPlayer player) {
        player.sendSystemMessage((Component)MimicSetupManager.divider(ChatFormatting.DARK_RED));
        player.sendSystemMessage((Component)Component.literal((String)"  JIM'S HORROR MOD \u2014 SERVER SETUP").withStyle(new ChatFormatting[]{ChatFormatting.RED, ChatFormatting.BOLD}));
        player.sendSystemMessage((Component)Component.literal((String)"Configure the mimic's spawning mode, hunt timing, proximity-audio range, and transformation behavior for this server.").withStyle(ChatFormatting.GRAY));
        player.sendSystemMessage((Component)Component.literal((String)"These settings control the mod's normal gameplay systems.").withStyle(ChatFormatting.YELLOW));
        player.sendSystemMessage((Component)MimicSetupManager.clickable("[ CLICK HERE TO CONFIGURE ]", "/jimsmine mimic configure", "Open the server setup", ChatFormatting.GREEN));
        player.sendSystemMessage((Component)Component.literal((String)"Or type: /jimsmine mimic configure").withStyle(ChatFormatting.DARK_GRAY));
        player.sendSystemMessage((Component)MimicSetupManager.divider(ChatFormatting.DARK_RED));
    }

    private static void sendPastRoundWarning(ServerPlayer player) {
        player.sendSystemMessage((Component)MimicSetupManager.divider(ChatFormatting.GOLD));
        player.sendSystemMessage((Component)Component.literal((String)"  WARNING \u2014 PREVIOUS SPATIAL AUDIO ROUND DATA FOUND").withStyle(new ChatFormatting[]{ChatFormatting.GOLD, ChatFormatting.BOLD}));
        player.sendSystemMessage((Component)Component.literal((String)"The jimsmineshaft config folder contains recordings or movement data from an earlier session. Prepare a clean round if those files should not be available during the next game.").withStyle(ChatFormatting.YELLOW));
        player.sendSystemMessage((Component)MimicSetupManager.clickable("[ PREPARE A CLEAN ROUND ]", "/jimsmine mimic restartGame", "Review the restart warning; nothing is deleted yet", ChatFormatting.RED));
        player.sendSystemMessage((Component)Component.literal((String)"Pre-recorded movement clips will be preserved.").withStyle(ChatFormatting.GRAY));
        player.sendSystemMessage((Component)MimicSetupManager.divider(ChatFormatting.GOLD));
    }

    private static int showConfiguration(CommandSourceStack source) {
        source.sendSystemMessage((Component)MimicSetupManager.divider(ChatFormatting.DARK_AQUA));
        source.sendSystemMessage((Component)Component.literal((String)"  SPATIAL AUDIO SERVER SETUP").withStyle(new ChatFormatting[]{ChatFormatting.AQUA, ChatFormatting.BOLD}));
        source.sendSystemMessage((Component)Component.literal((String)("Current hunt delay: " + MimicSetupStore.getMinimumHuntMinutes() + "\u2013" + MimicSetupStore.getMaximumHuntMinutes() + " minutes (recommended default: 3\u20138).")).withStyle(ChatFormatting.YELLOW));
        source.sendSystemMessage((Component)MimicSetupManager.clickableSuggestion("[ CHANGE HUNT TIMER ]", "/jimsmine mimic huntTimer 3 8", "Suggest the hunt timer command; values are minutes from 1 to 99"));
        source.sendSystemMessage((Component)Component.literal((String)("Current proximity voice radius: " + MimicSetupStore.getProximityVoiceRadius() + " blocks. Match this to your voice-chat mod's talk radius.")).withStyle(ChatFormatting.YELLOW));
        source.sendSystemMessage((Component)MimicSetupManager.clickableSuggestion("[ CHANGE PROXIMITY RADIUS ]", "/jimsmine mimic proximityRadius 40", "Suggest the proximity radius command; allowed range is 20\u201350 blocks"));
        String transformation = MimicSetupStore.getCustomTransformationEntity();
        source.sendSystemMessage((Component)Component.literal((String)("Spatial Audio transformation: " + (String)(transformation.isBlank() ? "Paulasaurus (default)" : transformation + " (custom)"))).withStyle(ChatFormatting.YELLOW));
        source.sendSystemMessage((Component)Component.literal((String)"Choose any installed entity by registry ID. Custom entities appear 2.75 seconds into the generic transformation.").withStyle(ChatFormatting.GRAY));
        source.sendSystemMessage((Component)MimicSetupManager.clickableSuggestion("[ SET CUSTOM TRANSFORMATION ]", "/jimsmine mimic configure customTransformation minecraft:warden", "Replace minecraft:warden with any installed entity registry ID"));
        source.sendSystemMessage((Component)MimicSetupManager.clickable("[ USE DEFAULT PAULASAURUS ]", "/jimsmine mimic configure customTransformation default", "Clear the custom transformation entity", ChatFormatting.AQUA));
        String spawnModeName = switch (MimicSetupStore.getSpawnMode()) {
            default -> throw new MatchException(null, null);
            case MimicSetupStore.SpawnMode.PAUL_MODE -> "PAUL MODE";
            case MimicSetupStore.SpawnMode.AUTOSPAWN -> "AUTOSPAWN";
            case MimicSetupStore.SpawnMode.EVERYTHING_BAGEL -> "THE EVERYTHING BAGEL";
            case MimicSetupStore.SpawnMode.JIMS_MINE -> "JIMS MINE";
        };
        source.sendSystemMessage((Component)Component.literal((String)("SPAWNING MODE: " + spawnModeName)).withStyle(new ChatFormatting[]{ChatFormatting.GOLD, ChatFormatting.BOLD}));
        source.sendSystemMessage((Component)Component.literal((String)"Paul Mode creates mimics through the Paulasaurus kill system. Autospawn can create an isolated player's mimic near another player when they are over 150 blocks apart.").withStyle(ChatFormatting.GRAY));
        source.sendSystemMessage((Component)MimicSetupManager.clickable("[ AUTOSPAWN ]", "/jimsmine mimic configure mode autospawn", "Use distance-based automatic mimic spawning", ChatFormatting.RED).append((Component)Component.literal((String)"  ")).append((Component)MimicSetupManager.clickable("[ PAUL MODE ]", "/jimsmine mimic configure mode paul", "Use the Paulasaurus kill replacement system", ChatFormatting.AQUA)));
        source.sendSystemMessage((Component)MimicSetupManager.clickable("[ THE EVERYTHING BAGEL ]", "/jimsmine mimic configure mode everythingbagel", "Combines both the Autospawn and Paul modes", ChatFormatting.LIGHT_PURPLE));
        source.sendSystemMessage((Component)MimicSetupManager.clickable("[ JIMS MINE ]", "/jimsmine mimic configure mode jimsmine", "Use Jims Mine dimensions, level timer, and isolated-player spawning rules", ChatFormatting.GOLD));
        source.sendSystemMessage((Component)MimicSetupManager.clickable("[ FINISH SETUP ]", "/jimsmine mimic configure finish", "Save setup as completed", ChatFormatting.GREEN));
        source.sendSystemMessage((Component)MimicSetupManager.divider(ChatFormatting.DARK_AQUA));
        return 1;
    }

    private static int finishConfiguration(CommandSourceStack source) {
        try {
            MimicSetupStore.markConfigured();
            source.sendSuccess(() -> Component.literal((String)"Spatial Audio setup completed. Moderators will not receive the setup reminder again.").withStyle(ChatFormatting.GREEN), false);
            return 1;
        }
        catch (IOException exception) {
            source.sendFailure((Component)Component.literal((String)("Could not save Spatial Audio setup: " + exception.getMessage())));
            return 0;
        }
    }

    private static int setHuntTimer(CommandSourceStack source, int minimumMinutes, int maximumMinutes) {
        try {
            MimicSetupStore.setHuntMinutes(minimumMinutes, maximumMinutes);
            int minimumSeconds = minimumMinutes * 60;
            int maximumSeconds = maximumMinutes * 60;
            source.sendSuccess(() -> Component.literal((String)("Hunt timer set to " + minimumMinutes + "\u2013" + maximumMinutes + " minutes (" + minimumSeconds + "\u2013" + maximumSeconds + " seconds). New hunt timers will use this range.")).withStyle(ChatFormatting.GREEN), true);
            return 1;
        }
        catch (IOException exception) {
            source.sendFailure((Component)Component.literal((String)exception.getMessage()));
            return 0;
        }
    }

    private static int setProximityRadius(CommandSourceStack source, int radius) {
        try {
            MimicSetupStore.setProximityVoiceRadius(radius);
            source.sendSuccess(() -> Component.literal((String)("Spatial Audio proximity voice radius set to " + radius + " blocks.")).withStyle(ChatFormatting.GREEN), true);
            return 1;
        }
        catch (IOException exception) {
            source.sendFailure((Component)Component.literal((String)exception.getMessage()));
            return 0;
        }
    }

    private static int setCustomTransformation(CommandSourceStack source, String suppliedId) {
        if (suppliedId == null || suppliedId.isBlank()) {
            try {
                MimicSetupStore.setCustomTransformationEntity("");
                source.sendSuccess(() -> Component.literal((String)"Mimics will transform into the default Paulasaurus.").withStyle(ChatFormatting.GREEN), true);
                return 1;
            }
            catch (IOException exception) {
                source.sendFailure((Component)Component.literal((String)("Could not save transformation setting: " + exception.getMessage())));
                return 0;
            }
        }
        ResourceLocation entityId = ResourceLocation.tryParse((String)suppliedId);
        if (entityId == null || !BuiltInRegistries.ENTITY_TYPE.containsKey(entityId)) {
            source.sendFailure((Component)Component.literal((String)("Unknown installed entity type: " + suppliedId)));
            return 0;
        }
        if (BuiltInRegistries.ENTITY_TYPE.get(entityId) == EntityType.PLAYER) {
            source.sendFailure((Component)Component.literal((String)"minecraft:player cannot be created as a transformation entity."));
            return 0;
        }
        try {
            MimicSetupStore.setCustomTransformationEntity(entityId.toString());
            source.sendSuccess(() -> Component.literal((String)("Custom Spatial Audio transformation set to " + String.valueOf(entityId) + ".")).withStyle(ChatFormatting.GREEN), true);
            return 1;
        }
        catch (IOException exception) {
            source.sendFailure((Component)Component.literal((String)("Could not save transformation setting: " + exception.getMessage())));
            return 0;
        }
    }

    private static int setSpawnMode(CommandSourceStack source, MimicSetupStore.SpawnMode mode) {
        try {
            MimicSetupStore.setSpawnMode(mode);
            String modeName = switch (mode) {
                default -> throw new MatchException(null, null);
                case MimicSetupStore.SpawnMode.PAUL_MODE -> "Paul Mode";
                case MimicSetupStore.SpawnMode.AUTOSPAWN -> "Autospawn";
                case MimicSetupStore.SpawnMode.EVERYTHING_BAGEL -> "The Everything Bagel";
                case MimicSetupStore.SpawnMode.JIMS_MINE -> "Jims Mine";
            };
            source.sendSuccess(() -> Component.literal((String)("Spatial Audio spawning mode set to " + modeName + ".")).withStyle(ChatFormatting.GREEN), true);
            return 1;
        }
        catch (IOException exception) {
            source.sendFailure((Component)Component.literal((String)("Could not save spawning mode: " + exception.getMessage())));
            return 0;
        }
    }

    private static int requestRestart(CommandSourceStack source) {
        ServerPlayer player;
        try {
            player = source.getPlayerOrException();
        }
        catch (Exception exception) {
            source.sendFailure((Component)Component.literal((String)"A player moderator must run this command so confirmation can be verified."));
            return 0;
        }
        RESTART_CONFIRMATIONS.put(player.getUUID(), System.currentTimeMillis() + 30000L);
        source.sendSystemMessage((Component)MimicSetupManager.divider(ChatFormatting.DARK_RED));
        source.sendSystemMessage((Component)Component.literal((String)"ARE YOU SURE?").withStyle(new ChatFormatting[]{ChatFormatting.RED, ChatFormatting.BOLD}));
        source.sendSystemMessage((Component)Component.literal((String)"This permanently deletes round recordings and generated clip data in jimsmineshaft. Setup status is stored separately and will be preserved. Pre-recorded meeting and suspicion movement clips will also be preserved. All currently loaded Mimic entities will also be killed.").withStyle(ChatFormatting.YELLOW));
        source.sendSystemMessage((Component)MimicSetupManager.clickable("[ YES \u2014 DELETE PAST ROUND DATA ]", "/jimsmine mimic restartGame confirm", "This deletion cannot be undone", ChatFormatting.RED));
        source.sendSystemMessage((Component)Component.literal((String)"Confirmation expires in 30 seconds.").withStyle(ChatFormatting.DARK_GRAY));
        source.sendSystemMessage((Component)MimicSetupManager.divider(ChatFormatting.DARK_RED));
        return 1;
    }

    private static int confirmRestart(CommandSourceStack source) {
        ServerPlayer player;
        try {
            player = source.getPlayerOrException();
        }
        catch (Exception exception) {
            source.sendFailure((Component)Component.literal((String)"A player moderator must confirm this command."));
            return 0;
        }
        Long expiresAt = RESTART_CONFIRMATIONS.remove(player.getUUID());
        if (expiresAt == null || expiresAt < System.currentTimeMillis()) {
            source.sendFailure((Component)Component.literal((String)"No active confirmation exists. Run /jimsmine mimic restartGame first."));
            return 0;
        }
        try {
            int deleted = MimicSetupManager.prepareCleanRound(source.getServer());
            source.sendSuccess(() -> Component.literal((String)("New Spatial Audio round prepared. Removed " + deleted + " old file(s) and killed all loaded mimics, while preserving pre-recorded movement clips.")).withStyle(new ChatFormatting[]{ChatFormatting.GREEN, ChatFormatting.BOLD}), true);
            return 1;
        }
        catch (IOException exception) {
            source.sendFailure((Component)Component.literal((String)("Could not clear past round data: " + exception.getMessage())));
            return 0;
        }
    }

    public static int prepareCleanRound(MinecraftServer server) throws IOException {
        server.getCommands().performPrefixedCommand(server.createCommandSourceStack().withPermission(4).withSuppressedOutput(), "kill @e[type=mimic:mimicv_3]");
        int deleted = MimicSetupManager.clearRoundData();
        MoveClipRecorder.resetAll();
        JimsMineProgressStore.resetCache();
        JimsMinePaulasaurusProgressStore.resetCache();
        pastRoundDataPresent = false;
        return deleted;
    }

    private static boolean hasPastRoundData() {
        boolean bl;
        block9: {
            Path root = MimicSetupManager.roundDataRoot();
            if (!Files.isDirectory(root, new LinkOption[0])) {
                return false;
            }
            Stream<Path> paths = Files.walk(root, new FileVisitOption[0]);
            try {
                bl = paths.anyMatch(path -> Files.isRegularFile(path, new LinkOption[0]) && !MimicSetupManager.isPreservedRoundPath(root, path));
                if (paths == null) break block9;
            }
            catch (Throwable throwable) {
                try {
                    if (paths != null) {
                        try {
                            paths.close();
                        }
                        catch (Throwable throwable2) {
                            throwable.addSuppressed(throwable2);
                        }
                    }
                    throw throwable;
                }
                catch (IOException exception) {
                    mimicMod.LOGGER.warn("Could not inspect Spatial Audio round data", (Throwable)exception);
                    return false;
                }
            }
            paths.close();
        }
        return bl;
    }

    private static int clearRoundData() throws IOException {
        List<Path> targets;
        Path root = MimicSetupManager.roundDataRoot().toAbsolutePath().normalize();
        if (!Files.exists(root, new LinkOption[0])) {
            Files.createDirectories(root, new FileAttribute[0]);
            return 0;
        }
        try (Stream<Path> paths = Files.walk(root, new FileVisitOption[0]);){
            targets = paths.filter(path -> !path.equals(root)).filter(path -> !MimicSetupManager.isPreservedRoundPath(root, path)).sorted(Comparator.reverseOrder()).toList();
        }
        int deletedFiles = 0;
        for (Path target : targets) {
            if (Files.isRegularFile(target, new LinkOption[0]) || Files.isSymbolicLink(target)) {
                if (!Files.deleteIfExists(target)) continue;
                ++deletedFiles;
                continue;
            }
            if (!Files.isDirectory(target, new LinkOption[0])) continue;
            Files.deleteIfExists(target);
        }
        return deletedFiles;
    }

    private static boolean isPreservedRoundPath(Path root, Path path) {
        Path normalizedRoot = root.toAbsolutePath().normalize();
        Path normalizedPath = path.toAbsolutePath().normalize();
        Path prerecordedRoot = normalizedRoot.resolve("prerecorded_movement");
        return normalizedPath.startsWith(prerecordedRoot);
    }

    private static Path roundDataRoot() {
        return FMLPaths.CONFIGDIR.get().resolve("jimsmineshaft");
    }

    private static MutableComponent divider(ChatFormatting color) {
        return Component.literal((String)"\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501").withStyle(color);
    }

    private static MutableComponent clickable(String text, String command, String hoverText, ChatFormatting color) {
        return Component.literal((String)text).withStyle(style -> style.withColor(color).withBold(Boolean.valueOf(true)).withUnderlined(Boolean.valueOf(true)).withClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, command)).withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, (Object)Component.literal((String)hoverText))));
    }

    private static MutableComponent clickableSuggestion(String text, String command, String hoverText) {
        return Component.literal((String)text).withStyle(style -> style.withColor(ChatFormatting.AQUA).withUnderlined(Boolean.valueOf(true)).withClickEvent(new ClickEvent(ClickEvent.Action.SUGGEST_COMMAND, command)).withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, (Object)Component.literal((String)hoverText))));
    }
}
