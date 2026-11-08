/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.util.Mth
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.level.Level
 */
package com.jim.mimic.sequence;

import com.jim.mimic.entity.mimicv3Entity;
import com.jim.mimic.pathing.command.MimicPathCommand;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;

public static final class MimicSequenceController.PLAYER_STARE {
    private static final double MAX_DISTANCE_SQUARED = 900.0;
    private final mimicv3Entity entity;
    private UUID playerUuid;
    private int remainingTicks;

    public MimicSequenceController.PLAYER_STARE(mimicv3Entity entity) {
        this.entity = entity;
    }

    public boolean start(ServerPlayer player, int durationTicks) {
        if (!this.canStareAt(player)) {
            return false;
        }
        this.clear();
        this.playerUuid = player.getUUID();
        this.remainingTicks = Mth.clamp((int)durationTicks, (int)40, (int)120);
        this.stopMovement();
        this.entity.getMimicLookController().lookAtEntity((Entity)player, this.remainingTicks);
        return true;
    }

    public boolean tick() {
        ServerPlayer player = this.resolvePlayer();
        if (player == null || !this.canStareAt(player) || --this.remainingTicks <= 0) {
            return false;
        }
        this.stopMovement();
        return true;
    }

    public void clear() {
        this.playerUuid = null;
        this.remainingTicks = 0;
    }

    private ServerPlayer resolvePlayer() {
        Level level;
        if (this.playerUuid == null || !((level = this.entity.level()) instanceof ServerLevel)) {
            return null;
        }
        ServerLevel level2 = (ServerLevel)level;
        return level2.getServer().getPlayerList().getPlayer(this.playerUuid);
    }

    private boolean canStareAt(ServerPlayer player) {
        return player != null && player.isAlive() && !player.isRemoved() && !player.isSpectator() && player.level() == this.entity.level() && this.entity.distanceToSqr((Entity)player) <= 900.0 && this.entity.hasLineOfSight((Entity)player);
    }

    private void stopMovement() {
        this.entity.setSprinting(false);
        this.entity.getMimicPathController().setCommand(MimicPathCommand.stop());
        this.entity.getNavigation().stop();
    }
}
