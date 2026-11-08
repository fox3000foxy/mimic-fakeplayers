/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.level.Level
 *  org.apache.logging.log4j.LogManager
 *  org.apache.logging.log4j.Logger
 */
package com.jim.mimic.sequence;

import com.jim.mimic.entity.mimicv3Entity;
import com.jim.mimic.pathing.command.MimicPathCommand;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public static final class MimicMovementController.FOLLOW {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final double SPRINT_DISTANCE = 25.0;
    private static final double ARRIVAL_DISTANCE = 6.0;
    private static final int MIN_FOLLOW_TIME = 600;
    private static final int MAX_FOLLOW_TIME = 3600;
    private static final int MAX_ARRIVAL_TIME = 1800;
    private static final int COMMAND_REFRESH = 20;
    private static final String PLAYER_NBT = "following_player";
    private final mimicv3Entity entity;
    private Stage stage = Stage.NONE;
    private UUID playerUuid;
    private int targetRange = 4;
    private boolean stopWhenReached;
    private int arrivalTicks;
    private int ticksRemaining;
    private int refreshTicks;

    public MimicMovementController.FOLLOW(mimicv3Entity entity) {
        this.entity = entity;
    }

    public boolean start(Player player, int requestedRange, boolean stopWhenReached) {
        if (!(this.entity.level() instanceof ServerLevel) || player == null || !player.isAlive() || player.isSpectator()) {
            return false;
        }
        this.clear();
        this.stage = Stage.ARRIVING;
        this.playerUuid = player.getUUID();
        this.targetRange = requestedRange;
        this.stopWhenReached = stopWhenReached;
        this.entity.getPersistentData().putUUID(PLAYER_NBT, this.playerUuid);
        this.entity.getMimicLookController().stopLooking();
        this.issueCommand(player);
        LOGGER.info("[Spatial Audio Sequence] Entity {} traveling to followed player {} ({})", (Object)this.entity.getUUID(), (Object)player.getName().getString(), (Object)this.playerUuid);
        return true;
    }

    public boolean tick() {
        ServerPlayer player = this.resolvePlayer();
        if (player == null) {
            LOGGER.info("[Spatial Audio Sequence] Entity {} stopped following because the player is unavailable", (Object)this.entity.getUUID());
            return false;
        }
        return switch (this.stage.ordinal()) {
            default -> throw new MatchException(null, null);
            case 1 -> this.tickArriving(player);
            case 2 -> this.tickFollowing(player);
            case 0 -> false;
        };
    }

    public void clear() {
        this.stage = Stage.NONE;
        this.playerUuid = null;
        this.refreshTicks = 0;
        this.ticksRemaining = 0;
        this.arrivalTicks = 0;
        this.targetRange = 4;
        this.stopWhenReached = false;
        this.entity.getPersistentData().remove(PLAYER_NBT);
        this.entity.getMimicPathController().setCommand(MimicPathCommand.stop());
        this.entity.getNavigation().stop();
        this.entity.setSprinting(false);
    }

    public int getTicksRemaining() {
        return this.ticksRemaining;
    }

    public boolean hasReachedPlayer() {
        return this.stage == Stage.FOLLOWING;
    }

    private boolean tickArriving(ServerPlayer player) {
        boolean canFinish;
        ++this.arrivalTicks;
        this.refreshCommand((Player)player);
        double arrivalDistance = this.stopWhenReached ? (double)this.targetRange : 6.0;
        boolean bl = canFinish = !this.stopWhenReached || this.entity.hasLineOfSight((Entity)player);
        if ((double)this.entity.distanceTo((Entity)player) <= arrivalDistance && canFinish) {
            if (this.stopWhenReached) {
                LOGGER.info("[Spatial Audio Sequence] Entity {} reached tracking target {} within {} blocks", (Object)this.entity.getUUID(), (Object)player.getName().getString(), (Object)this.targetRange);
                return false;
            }
            this.stage = Stage.FOLLOWING;
            this.ticksRemaining = this.randomBetween(600, 3600);
            this.refreshTicks = 0;
            this.issueCommand((Player)player);
            LOGGER.info("[Spatial Audio Sequence] Entity {} reached player {} and will continue following for {} seconds", (Object)this.entity.getUUID(), (Object)player.getName().getString(), (Object)(this.ticksRemaining / 20));
            return true;
        }
        if (!this.stopWhenReached && this.arrivalTicks >= 1800) {
            LOGGER.info("[Spatial Audio Sequence] Entity {} could not reach followed player {}", (Object)this.entity.getUUID(), (Object)player.getName().getString());
            return false;
        }
        return true;
    }

    private boolean tickFollowing(ServerPlayer player) {
        --this.ticksRemaining;
        this.refreshCommand((Player)player);
        if (this.ticksRemaining > 0) {
            return true;
        }
        LOGGER.info("[Spatial Audio Sequence] Entity {} completed follow-player sequence for {}", (Object)this.entity.getUUID(), (Object)player.getName().getString());
        return false;
    }

    private void issueCommand(Player player) {
        boolean sprinting = (double)this.entity.distanceTo((Entity)player) > 25.0;
        double speed = sprinting ? 1.1 : 1.0;
        this.entity.setSprinting(sprinting);
        this.entity.getMimicPathController().setCommand(this.stopWhenReached ? MimicPathCommand.followBreaking((Entity)player, this.targetRange, speed) : MimicPathCommand.follow((Entity)player, this.targetRange, speed));
        this.refreshTicks = 20;
    }

    private void refreshCommand(Player player) {
        if (--this.refreshTicks <= 0) {
            this.issueCommand(player);
        }
    }

    private ServerPlayer resolvePlayer() {
        Level level;
        if (this.playerUuid == null || !((level = this.entity.level()) instanceof ServerLevel)) {
            return null;
        }
        ServerLevel level2 = (ServerLevel)level;
        ServerPlayer player = level2.getServer().getPlayerList().getPlayer(this.playerUuid);
        if (player == null || !player.isAlive() || player.isSpectator() || player.level() != this.entity.level()) {
            return null;
        }
        return player;
    }

    private int randomBetween(int min, int max) {
        return min + this.entity.getRandom().nextInt(max - min + 1);
    }

    private static enum Stage {
        NONE,
        ARRIVING,
        FOLLOWING;

    }
}
