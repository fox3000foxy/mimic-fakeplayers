/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.level.ClipContext
 *  net.minecraft.world.level.ClipContext$Block
 *  net.minecraft.world.level.ClipContext$Fluid
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.phys.BlockHitResult
 *  net.minecraft.world.phys.HitResult$Type
 *  net.minecraft.world.phys.Vec3
 */
package com.jim.mimic.perception;

import com.jim.mimic.entity.mimicv3Entity;
import com.jim.mimic.perception.SeenPlayerInfo;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class mimicPerception {
    private final mimicv3Entity mimic;
    private final Map<UUID, SeenPlayerInfo> seenPlayers = new HashMap<UUID, SeenPlayerInfo>();
    private final Map<UUID, Long> lastSeenTimes = new HashMap<UUID, Long>();
    private int scanCooldown = 0;
    private static final double mimic_VIEW_DISTANCE = 32.0;
    private static final double PLAYER_WATCHING_DISTANCE = 96.0;
    private static final double VIEW_DOT_THRESHOLD = 0.55;
    private static final double PLAYER_LOOKING_DOT_THRESHOLD = 0.4;

    public mimicPerception(mimicv3Entity mimic) {
        this.mimic = mimic;
    }

    public void tick() {
        Level level = this.mimic.level();
        if (!(level instanceof ServerLevel)) {
            return;
        }
        ServerLevel level2 = (ServerLevel)level;
        if (this.scanCooldown > 0) {
            --this.scanCooldown;
            return;
        }
        this.scanCooldown = 5;
        this.scan(level2);
    }

    private void scan(ServerLevel level) {
        this.seenPlayers.clear();
        List nearbyPlayers = level.getEntitiesOfClass(Player.class, this.mimic.getBoundingBox().inflate(32.0), player -> !player.isSpectator() && player.isAlive());
        long gameTime = level.getGameTime();
        for (Player player2 : nearbyPlayers) {
            double distance = this.mimic.distanceTo((Entity)player2);
            boolean visible = this.canSeePlayer(level, player2);
            boolean lookingAtmimic = this.isPlayerLookingAtmimic(player2);
            if (!visible) continue;
            SeenPlayerInfo info = new SeenPlayerInfo(player2.getUUID(), player2.getName().getString(), distance, true, lookingAtmimic, gameTime);
            this.seenPlayers.put(player2.getUUID(), info);
            this.lastSeenTimes.put(player2.getUUID(), gameTime);
        }
    }

    public boolean canSeePlayer(ServerLevel level, Player player) {
        Vec3 toPlayer;
        if ((double)this.mimic.distanceTo((Entity)player) > 32.0) {
            return false;
        }
        Vec3 mimicLook = this.mimic.getLookAngle().normalize();
        double dot = mimicLook.dot(toPlayer = player.getEyePosition().subtract(this.mimic.getEyePosition()).normalize());
        if (dot < 0.55) {
            return false;
        }
        return this.hasLineOfSight(level, this.mimic.getEyePosition(), player.getEyePosition());
    }

    public boolean canPlayerSeemimic(Player player) {
        Vec3 tomimic;
        if ((double)this.mimic.distanceTo((Entity)player) > 96.0) {
            return false;
        }
        Vec3 playerLook = player.getLookAngle().normalize();
        double dot = playerLook.dot(tomimic = this.mimic.getEyePosition().subtract(player.getEyePosition()).normalize());
        if (dot < 0.4) {
            return false;
        }
        Level level = this.mimic.level();
        if (!(level instanceof ServerLevel)) {
            return false;
        }
        ServerLevel level2 = (ServerLevel)level;
        return this.hasLineOfSight(level2, player.getEyePosition(), this.mimic.getEyePosition());
    }

    private boolean isPlayerLookingAtmimic(Player player) {
        return this.canPlayerSeemimic(player);
    }

    private boolean hasLineOfSight(ServerLevel level, Vec3 from, Vec3 to) {
        BlockHitResult result = level.clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, (Entity)this.mimic));
        return result.getType() == HitResult.Type.MISS;
    }

    public Collection<SeenPlayerInfo> getSeenPlayers() {
        return Collections.unmodifiableCollection(this.seenPlayers.values());
    }

    public boolean seesPlayer(UUID playerUuid) {
        return this.seenPlayers.containsKey(playerUuid);
    }

    public Optional<SeenPlayerInfo> getSeenPlayer(UUID playerUuid) {
        return Optional.ofNullable(this.seenPlayers.get(playerUuid));
    }

    public Optional<SeenPlayerInfo> getNearestSeenPlayer() {
        return this.seenPlayers.values().stream().min(Comparator.comparingDouble(info -> info.distance));
    }

    public boolean isBeingWatched() {
        Level level = this.mimic.level();
        if (!(level instanceof ServerLevel)) {
            return false;
        }
        ServerLevel level2 = (ServerLevel)level;
        List nearbyPlayers = level2.getEntitiesOfClass(Player.class, this.mimic.getBoundingBox().inflate(96.0), player -> !player.isSpectator() && player.isAlive());
        for (Player player2 : nearbyPlayers) {
            if (!this.canPlayerSeemimic(player2)) continue;
            return true;
        }
        return false;
    }

    public List<Player> getWatchingPlayers() {
        Level level = this.mimic.level();
        if (!(level instanceof ServerLevel)) {
            return List.of();
        }
        ServerLevel level2 = (ServerLevel)level;
        List nearbyPlayers = level2.getEntitiesOfClass(Player.class, this.mimic.getBoundingBox().inflate(96.0), player -> !player.isSpectator() && player.isAlive());
        ArrayList<Player> watching = new ArrayList<Player>();
        for (Player player2 : nearbyPlayers) {
            if (!this.canPlayerSeemimic(player2)) continue;
            watching.add(player2);
        }
        return watching;
    }

    public Optional<Long> getLastSeenTime(UUID playerUuid) {
        return Optional.ofNullable(this.lastSeenTimes.get(playerUuid));
    }
}
