/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.core.BlockPos
 *  net.minecraft.core.Direction
 *  net.minecraft.core.Direction$Plane
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.sounds.SoundEvent
 *  net.minecraft.sounds.SoundSource
 *  net.minecraft.util.Mth
 *  net.minecraft.world.InteractionHand
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.EntityType
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.level.BlockGetter
 *  net.minecraft.world.level.GameRules
 *  net.minecraft.world.level.GameType
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.level.block.Blocks
 *  net.minecraft.world.phys.Vec3
 *  org.apache.logging.log4j.LogManager
 *  org.apache.logging.log4j.Logger
 */
package com.jim.mimic.sequence;

import com.jim.mimic.entity.MrBugEntity;
import com.jim.mimic.entity.MrBugPlayerModelEntity;
import com.jim.mimic.entity.PaulasaurusEntity;
import com.jim.mimic.entity.PlayerDummyWideEntity;
import com.jim.mimic.entity.mimicv3Entity;
import com.jim.mimic.init.mimicModEntities;
import com.jim.mimic.init.mimicModSounds;
import com.jim.mimic.movement.MovementClipStore;
import com.jim.mimic.pathing.command.MimicPathCommand;
import com.jim.mimic.pathing.command.MimicPathCommandType;
import com.jim.mimic.sequence.MimicSequence;
import com.jim.mimic.sequence.MimicSequenceController;
import com.jim.mimic.sequence.SequenceRequest;
import com.jim.mimic.setup.JimsMineProgressStore;
import com.jim.mimic.setup.MimicSetupStore;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class MimicRoutine {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final int MASTER_CHECK_INTERVAL_TICKS = 10;
    private static final double PLAYER_DETECTION_RADIUS = 30.0;
    private static final int MIN_TRACKING_RADIUS = 30;
    private static final int MAX_TRACKING_RADIUS = 45;
    private static final int JIMS_MINE_MIN_TRACKING_RADIUS = 9;
    private static final int JIMS_MINE_MAX_TRACKING_RADIUS = 13;
    private static final int MIN_TRACKING_ARRIVAL_RANGE = 4;
    private static final int MAX_TRACKING_ARRIVAL_RANGE = 12;
    private static final int TRACKING_RADIUS_REROLL_TICKS = 1200;
    private static final int MIN_LOITER_TICKS = 1200;
    private static final int MAX_LOITER_TICKS = 3600;
    private static final int MIN_IDLE_LOOK_TICKS = 600;
    private static final int MAX_IDLE_LOOK_TICKS = 1800;
    private static final int MIN_STANDING_STILL_TICKS = 600;
    private static final int MAX_STANDING_STILL_TICKS = 1800;
    private static final double LOADED_MOVEMENT_CHANCE = 0.6;
    private static final int PLAYER_STARE_CHANCE = 8;
    private static final double PLAYER_STARE_RANGE = 30.0;
    private static final int MIN_PLAYER_STARE_TICKS = 40;
    private static final int MAX_PLAYER_STARE_TICKS = 120;
    private static final String NBT_HUNT_TIMER_STARTED = "MimicHuntTimerStarted";
    private static final String NBT_HUNT_TICKS_REMAINING = "MimicHuntTicksRemaining";
    private static final String NBT_HUNTING = "MimicHunting";
    private static final String NBT_KILL_PHASE = "MimicKillPhase";
    private static final int MASTER_TREE_SEARCH_RADIUS = 30;
    private static final int MASTER_CHEST_SEARCH_RADIUS = 30;
    private static final int MASTER_CRAFTING_TABLE_SEARCH_RADIUS = 30;
    private static final int PLAYER_COMMANDED_STOP_TICKS = 100;
    private static final int FAILED_SELECTION_RETRY_TICKS = 100;
    private boolean initialPlayerLoiterCompleted;
    private int focusLevel;
    private static final String NBT_SEQUENCE = "sequence";
    private static final String NBT_MASTER_ENABLED = "MasterSequenceEnabled";
    private static final String NBT_MASTER_STATE = "MasterSequenceState";
    private static final String NBT_STATE_TICKS = "MasterSequenceTicks";
    private static final String NBT_TARGET_PLAYER = "MasterSequencetargetPlayerUuid";
    private static final String NBT_TRACKING_RADIUS = "MimicTrackingRadius";
    private static final String NBT_TRACKING_RADIUS_TICKS = "MimicTrackingRadiusTicksRemaining";
    private static final String NBT_MEETING_CLIP_TRIGGERED = "MimicMeetingClipTriggered";
    private final mimicv3Entity entity;
    private boolean enabled = true;
    private boolean sequence;
    private MasterState state = MasterState.NONE;
    private int stateTicksRemaining;
    private int masterCheckCooldown;
    private UUID targetPlayerUuid;
    private int trackingRadius;
    private int trackingRadiusTicksRemaining;
    private boolean meetingClipTriggered;
    private int enclosureRecoveryCooldownTicks;
    private int enclosurePillarBlocksRemaining;
    private int enclosurePillarPlacementDelay;
    private static final double INITIAL_TARGET_SEARCH_RADIUS = 128.0;
    private static final double HUNT_TIMER_GAZE_DOT = Math.cos(Math.toRadians(10.0));
    private static final int TICKS_PER_MINUTE = 1200;
    private static final int HUNT_APPROACH_RANGE = 5;
    private static final double HUNT_MOVE_SPEED = 1.0;
    private static final double PLAYER_CATCHUP_SPRINT_SPEED = 1.1;
    private static final double PLAYER_CATCHUP_SPRINT_DISTANCE = 25.0;
    private static final int HORROR_TRANSITION_TICKS = 80;
    private static final float TRANSFORMATION_HEAD_PITCH = 52.5f;
    private static final float TRANSFORMATION_SOUND_VOLUME = 1.25f;
    private boolean huntTimerStarted;
    private int huntTicksRemaining;
    private boolean hunting;
    private boolean killPhase;
    private int playerCommandedStopTicks;
    private int horrorTransitionTicksRemaining;
    private double horrorAnchorX;
    private double horrorAnchorY;
    private double horrorAnchorZ;
    private float horrorAnchorYaw;
    private float horrorAnchorPitch;
    private boolean customHorrorTransition;
    private boolean jimsMineMrBugTransition;
    private boolean forcedPaulTransition;
    private static final int FRIENDLY_CROUCH_COOLDOWN_TICKS = 2400;
    private static final float FRIENDLY_CROUCH_CHANCE = 0.2f;
    private static final double FRIENDLY_CROUCH_TRIGGER_RANGE = 100.0;
    private static final double FRIENDLY_CROUCH_STARE_TOLERANCE = 1.25;
    private int friendlyCrouchCooldownTicks;
    private static final double FRIENDLY_CROUCH_NEARBY_LOOK_RANGE = 40.0;
    private static final float FRIENDLY_CROUCH_NEARBY_LOOK_MAX_ANGLE = 20.0f;

    public void setFocusLevel(int focusLevel) {
        this.focusLevel = Mth.clamp((int)focusLevel, (int)0, (int)3);
    }

    public int getFocusLevel() {
        return this.focusLevel;
    }

    public MimicRoutine(mimicv3Entity entity) {
        this.entity = entity;
    }

    public void tick() {
        Level level = this.entity.level();
        if (!(level instanceof ServerLevel)) {
            return;
        }
        ServerLevel serverLevel = (ServerLevel)level;
        if (!this.enabled) {
            return;
        }
        if (this.friendlyCrouchCooldownTicks > 0) {
            --this.friendlyCrouchCooldownTicks;
        }
        if (this.horrorTransitionTicksRemaining > 0) {
            this.tickHorrorTransition(this.resolvetargetPlayerUuid(serverLevel));
            return;
        }
        if (this.playerCommandedStopTicks > 0) {
            --this.playerCommandedStopTicks;
            return;
        }
        this.ensureTargetPlayerExists(serverLevel);
        ServerPlayer targetPlayerUuid = this.resolvetargetPlayerUuid(serverLevel);
        if (targetPlayerUuid == null) {
            if (this.state != MasterState.NONE || this.sequence) {
                this.stopOwnedBehavior();
                this.sequence = false;
                this.state = MasterState.NONE;
            }
            return;
        }
        if (this.tryFirstMeetingClip(serverLevel)) {
            return;
        }
        if (!MimicSetupStore.getSpawnMode().usesJimsMine()) {
            this.updateHuntTimer(targetPlayerUuid);
        }
        this.tickTrackingRadius();
        if (this.hunting) {
            this.tickHuntingState(targetPlayerUuid);
            return;
        }
        if (this.state == MasterState.FOLLOWING_PLAYER) {
            this.tickTrackingFollow();
            return;
        }
        if (this.entity.level() == targetPlayerUuid.level() && this.entity.distanceTo((Entity)targetPlayerUuid) > (float)this.trackingRadius) {
            this.beginTrackingFollow(targetPlayerUuid);
            return;
        }
        if (this.state == MasterState.RUNNING_CHILD_SEQUENCE) {
            this.tickChildSequence();
            return;
        }
        if (this.state == MasterState.LOITERING) {
            this.tickTimedLoiter(serverLevel);
            return;
        }
        if (this.state == MasterState.IDLE_LOOKING) {
            this.tickTimedIdleLook();
            return;
        }
        if (this.state == MasterState.RETRY_DELAY) {
            this.tickRetryDelay();
            return;
        }
        if (this.state == MasterState.STANDING_STILL) {
            this.tickTimedStandingStill();
            return;
        }
        if (this.masterCheckCooldown > 0) {
            --this.masterCheckCooldown;
            return;
        }
        this.masterCheckCooldown = 10;
        this.chooseNextMasterAction(serverLevel, targetPlayerUuid);
    }

    private void beginTimedStandingStill() {
        this.stopOwnedBehavior();
        this.stateTicksRemaining = this.randomBetween(600, 1800);
        int focus = this.focusLevel;
        boolean started = this.entity.getMimicSequenceController().start(SequenceRequest.focused(MimicSequence.STANDING_STILL, this.focusLevel));
        if (!started) {
            this.beginRetryDelay();
            return;
        }
        this.sequence = true;
        this.state = MasterState.STANDING_STILL;
        LOGGER.info("[Spatial Audio Master] Entity {} started standing still for {} ticks with focus {}", (Object)this.entity.getUUID(), (Object)this.stateTicksRemaining, (Object)focus);
    }

    private void tickTimedStandingStill() {
        --this.stateTicksRemaining;
        if (this.stateTicksRemaining > 0) {
            boolean restarted;
            if (!this.entity.getMimicSequenceController().isRunning() && !(restarted = this.entity.getMimicSequenceController().start(SequenceRequest.focused(MimicSequence.STANDING_STILL, this.focusLevel)))) {
                this.beginRetryDelay();
            }
            return;
        }
        this.entity.getMimicSequenceController().stopCurrentSequence();
        this.sequence = false;
        this.state = MasterState.NONE;
        this.initialPlayerLoiterCompleted = false;
        LOGGER.info("[Spatial Audio Master] Entity {} completed standing-still sequence", (Object)this.entity.getUUID());
        this.tryStartLoadedMovement();
    }

    private void ensureTargetPlayerExists(ServerLevel serverLevel) {
        if (this.entity.getTargetPlayerUuid() != null) {
            return;
        }
        ServerPlayer selectedPlayer = this.selectInitialTarget(serverLevel);
        if (selectedPlayer == null) {
            return;
        }
        this.entity.setTargetPlayerUuid(selectedPlayer.getUUID());
        this.initialPlayerLoiterCompleted = false;
        LOGGER.info("[Spatial Audio Master] Entity {} selected permanent target {} ({})", (Object)this.entity.getUUID(), (Object)selectedPlayer.getName().getString(), (Object)selectedPlayer.getUUID());
    }

    private void chooseNextMasterAction(ServerLevel serverLevel, ServerPlayer targetPlayer) {
        if (targetPlayer == null) {
            return;
        }
        if (this.tryStartFriendlyCrouch(serverLevel)) {
            return;
        }
        if (this.entity.getMimicSequenceController().start(SequenceRequest.simple(MimicSequence.CRAFT_WOODEN_TOOL))) {
            this.sequence = true;
            this.state = MasterState.RUNNING_CHILD_SEQUENCE;
            LOGGER.info("[Spatial Audio Master] Entity {} started crafting its first wooden tool", (Object)this.entity.getUUID());
            return;
        }
        double distanceToTarget = this.entity.distanceTo((Entity)targetPlayer);
        if (!this.initialPlayerLoiterCompleted && distanceToTarget <= 30.0) {
            if (this.beginTimedLoiter()) {
                return;
            }
            this.initialPlayerLoiterCompleted = true;
            LOGGER.info("[Spatial Audio Master] Entity {} could not start its look/loiter sequence; continuing to another idle action", (Object)this.entity.getUUID());
            this.tryPostLoiterAction(serverLevel);
            return;
        }
        if (this.tryRandomEnvironmentalActions()) {
            return;
        }
        if (MimicSetupStore.getSpawnMode().usesJimsMine()) {
            this.initialPlayerLoiterCompleted = false;
            this.beginRetryDelay();
            return;
        }
        this.beginTimedStandingStill();
    }

    private Player findNearestEligiblePlayer(ServerLevel serverLevel, double radius) {
        return serverLevel.getNearestPlayer((Entity)this.entity, radius);
    }

    private Player resolveTrackedPlayer(ServerLevel serverLevel) {
        if (this.targetPlayerUuid == null) {
            return null;
        }
        ServerPlayer player = serverLevel.getServer().getPlayerList().getPlayer(this.targetPlayerUuid);
        if (player == null || !player.isAlive() || player.isSpectator()) {
            this.targetPlayerUuid = null;
            this.initialPlayerLoiterCompleted = false;
            return null;
        }
        return player;
    }

    private boolean beginTimedLoiter() {
        boolean started;
        this.stopOwnedBehavior();
        boolean jimsMineMode = MimicSetupStore.getSpawnMode().usesJimsMine();
        this.stateTicksRemaining = jimsMineMode ? 0 : this.randomBetween(1200, 3600);
        boolean bl = started = jimsMineMode ? this.startJimsMineIdleClip() : this.entity.getMimicSequenceController().start(SequenceRequest.focused(MimicSequence.LOITER1, this.focusLevel));
        if (!started) {
            this.sequence = false;
            this.state = MasterState.NONE;
            return false;
        }
        this.sequence = true;
        this.state = MasterState.LOITERING;
        if (jimsMineMode) {
            LOGGER.info("[Spatial Audio Master] Entity {} started Jims Mine idle clip {}", (Object)this.entity.getUUID(), (Object)this.entity.getMimicSequenceController().getCurrentSequence());
        } else {
            LOGGER.info("[Spatial Audio Master] Entity {} loitering for {} ticks near player {}", (Object)this.entity.getUUID(), (Object)this.stateTicksRemaining, (Object)this.targetPlayerUuid);
        }
        return true;
    }

    private boolean startJimsMineIdleClip() {
        MimicSequence fallback;
        int stareTicks;
        MimicSequenceController sequences = this.entity.getMimicSequenceController();
        ServerPlayer stareTarget = this.findVisibleStareTarget();
        if (stareTarget != null && this.entity.getRandom().nextInt(8) == 0 && sequences.start(new SequenceRequest(MimicSequence.PLAYER_STARE, (Player)stareTarget, stareTicks = this.randomBetween(40, 120), false))) {
            LOGGER.info("[Spatial Audio Master] Entity {} selected PLAYER_STARE toward {} for {} ticks", (Object)this.entity.getUUID(), (Object)stareTarget.getGameProfile().getName(), (Object)stareTicks);
            return true;
        }
        boolean chooseMovement = this.entity.getRandom().nextDouble() < 0.6;
        MimicSequence first = chooseMovement ? MimicSequence.LOADED_MOVEMENT : MimicSequence.LOADED_LOOK;
        MimicSequence mimicSequence = fallback = chooseMovement ? MimicSequence.LOADED_LOOK : MimicSequence.LOADED_MOVEMENT;
        if (sequences.start(SequenceRequest.simple(first))) {
            LOGGER.info("[Spatial Audio Master] Entity {} selected {} for its Jims Mine idle slot (LoadedMovement 60%, LoadedLook 40%)", (Object)this.entity.getUUID(), (Object)first);
            return true;
        }
        if (sequences.start(SequenceRequest.simple(fallback))) {
            LOGGER.info("[Spatial Audio Master] Entity {} could not start {}; using available fallback {}", (Object)this.entity.getUUID(), (Object)first, (Object)fallback);
            return true;
        }
        return false;
    }

    private ServerPlayer findVisibleStareTarget() {
        Level level = this.entity.level();
        if (!(level instanceof ServerLevel)) {
            return null;
        }
        ServerLevel level2 = (ServerLevel)level;
        double maximumDistanceSquared = 900.0;
        ServerPlayer closest = null;
        double closestDistanceSquared = maximumDistanceSquared;
        for (ServerPlayer player : level2.players()) {
            double distanceSquared;
            if (!player.isAlive() || player.isRemoved() || player.isSpectator() || (distanceSquared = this.entity.distanceToSqr((Entity)player)) > closestDistanceSquared || !this.entity.hasLineOfSight((Entity)player)) continue;
            closest = player;
            closestDistanceSquared = distanceSquared;
        }
        return closest;
    }

    private void tickTimedLoiter(ServerLevel serverLevel) {
        if (MimicSetupStore.getSpawnMode().usesJimsMine()) {
            if (this.entity.getMimicSequenceController().isRunning()) {
                return;
            }
            this.initialPlayerLoiterCompleted = true;
            this.sequence = false;
            this.state = MasterState.NONE;
            this.tryPostLoiterAction(serverLevel);
            return;
        }
        --this.stateTicksRemaining;
        if (!this.entity.getMimicSequenceController().isRunning() && this.stateTicksRemaining > 0) {
            this.entity.getMimicSequenceController().start(SequenceRequest.focused(MimicSequence.LOITER1, 0));
        }
        if (this.stateTicksRemaining > 0) {
            return;
        }
        this.entity.getMimicSequenceController().stopCurrentSequence();
        this.initialPlayerLoiterCompleted = true;
        this.sequence = false;
        this.state = MasterState.NONE;
        this.tryPostLoiterAction(serverLevel);
    }

    private void tryPostLoiterAction(ServerLevel serverLevel) {
        boolean jimsMineMode = MimicSetupStore.getSpawnMode().usesJimsMine();
        if (!jimsMineMode && this.tryStartLoadedMovement()) {
            return;
        }
        if (this.tryStartFriendlyCrouch(serverLevel)) {
            return;
        }
        if (this.tryRandomEnvironmentalActions()) {
            return;
        }
        if (jimsMineMode) {
            this.initialPlayerLoiterCompleted = false;
            this.beginRetryDelay();
            return;
        }
        this.beginTimedStandingStill();
    }

    private boolean tryStartLoadedMovement() {
        if (this.entity.getRandom().nextDouble() >= 0.6) {
            return false;
        }
        boolean started = this.entity.getMimicSequenceController().start(SequenceRequest.simple(MimicSequence.LOADED_MOVEMENT));
        if (!started) {
            return false;
        }
        this.sequence = true;
        this.state = MasterState.RUNNING_CHILD_SEQUENCE;
        LOGGER.info("[Mimic Loaded Movement] Entity {} selected LoadedMovement at an idle transition", (Object)this.entity.getUUID());
        return true;
    }

    private boolean tryRandomEnvironmentalActions() {
        ArrayList<MasterAction> actions = new ArrayList<MasterAction>(List.of(MasterAction.MINE_TREE, MasterAction.SEARCH_CHESTS, MasterAction.CRAFTING_TABLE, MasterAction.BREAK_GRASS));
        for (int i = actions.size() - 1; i > 0; --i) {
            int swapIndex = this.entity.getRandom().nextInt(i + 1);
            Collections.swap(actions, i, swapIndex);
        }
        for (MasterAction action : actions) {
            if (!this.tryStartAction(action)) continue;
            this.sequence = true;
            this.state = MasterState.RUNNING_CHILD_SEQUENCE;
            LOGGER.info("[Spatial Audio Master] Entity {} selected action {}", (Object)this.entity.getUUID(), (Object)action);
            return true;
        }
        return false;
    }

    private boolean tryStartAction(MasterAction action) {
        MimicSequenceController sequences = this.entity.getMimicSequenceController();
        boolean started = switch (action.ordinal()) {
            default -> throw new MatchException(null, null);
            case 0 -> sequences.start(SequenceRequest.simple(MimicSequence.MINE_TREE));
            case 1 -> sequences.start(SequenceRequest.simple(MimicSequence.SEARCH_CHESTS));
            case 2 -> sequences.start(SequenceRequest.simple(MimicSequence.CRAFTING_TABLE));
            case 3 -> sequences.start(SequenceRequest.simple(MimicSequence.BREAK_GRASS));
            case 4 -> sequences.start(SequenceRequest.simple(MimicSequence.MOVEMENT_CLIP));
        };
        LOGGER.info("[Spatial Audio Master] Tried action {} \u2014 started: {}", (Object)action, (Object)started);
        return started;
    }

    private void tickChildSequence() {
        if (this.entity.getMimicSequenceController().isRunning()) {
            return;
        }
        this.sequence = false;
        this.state = MasterState.NONE;
        if (MimicSetupStore.getSpawnMode().usesJimsMine()) {
            this.initialPlayerLoiterCompleted = false;
            LOGGER.info("[Spatial Audio Master] Entity {} completed its child action and queued the next LoadedLook cycle", (Object)this.entity.getUUID());
        }
    }

    private void beginTimedIdleLook() {
        this.stopOwnedBehavior();
        this.stateTicksRemaining = this.randomBetween(600, 1800);
        boolean started = this.entity.getMimicSequenceController().start(SequenceRequest.timed(MimicSequence.IDLE_LOOK, this.stateTicksRemaining));
        if (!started) {
            this.beginRetryDelay();
            return;
        }
        this.sequence = true;
        this.state = MasterState.IDLE_LOOKING;
        LOGGER.info("[Spatial Audio Master] Entity {} idle-looking for {} ticks", (Object)this.entity.getUUID(), (Object)this.stateTicksRemaining);
    }

    private void tickTimedIdleLook() {
        --this.stateTicksRemaining;
        if (this.stateTicksRemaining > 0 && this.entity.getMimicSequenceController().isRunning()) {
            return;
        }
        this.entity.getMimicSequenceController().stopCurrentSequence();
        this.sequence = false;
        this.state = MasterState.NONE;
    }

    private void tickTrackingRadius() {
        int maximumRadius;
        boolean jimsMineMode = MimicSetupStore.getSpawnMode().usesJimsMine();
        int minimumRadius = jimsMineMode ? 9 : 30;
        int n = maximumRadius = jimsMineMode ? 13 : 45;
        if (this.trackingRadius < minimumRadius || this.trackingRadius > maximumRadius || this.trackingRadiusTicksRemaining <= 0) {
            this.trackingRadius = this.randomBetween(minimumRadius, maximumRadius);
            this.trackingRadiusTicksRemaining = 1200;
            LOGGER.info("[Spatial Audio Master] Entity {} selected a new tracking radius of {} blocks for the next minute", (Object)this.entity.getUUID(), (Object)this.trackingRadius);
            return;
        }
        --this.trackingRadiusTicksRemaining;
    }

    private void beginTrackingFollow(ServerPlayer player) {
        this.stopOwnedBehavior();
        int arrivalRange = this.randomBetween(4, 12);
        boolean started = this.entity.getMimicSequenceController().start(SequenceRequest.follow((Player)player, arrivalRange, true));
        if (!started) {
            this.sequence = false;
            this.state = MasterState.NONE;
            return;
        }
        this.sequence = true;
        this.state = MasterState.FOLLOWING_PLAYER;
        LOGGER.info("[Spatial Audio Master] Entity {} followed tracking target {} after they exceeded {} blocks; arrival range is {} blocks", (Object)this.entity.getUUID(), (Object)player.getName().getString(), (Object)this.trackingRadius, (Object)arrivalRange);
    }

    private boolean tryRecoverFromEnclosure(ServerLevel level) {
        boolean isLoiterOrStandingStill;
        if (this.enclosurePillarBlocksRemaining > 0) {
            return this.tickEnclosurePillarRecovery(level);
        }
        MimicSequence activeSequence = this.entity.getMimicSequenceController().getCurrentSequence();
        boolean bl = isLoiterOrStandingStill = this.state == MasterState.LOITERING || this.state == MasterState.STANDING_STILL || activeSequence == MimicSequence.LOITER1 || activeSequence == MimicSequence.LOITER2 || activeSequence == MimicSequence.SCHIZO_LOOK || activeSequence == MimicSequence.STANDING_STILL;
        if (this.enclosureRecoveryCooldownTicks > 0 || !isLoiterOrStandingStill || !level.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)) {
            return false;
        }
        BlockPos feet = this.entity.blockPosition();
        BlockPos head = feet.above();
        if (!this.isFilledTrapBlock(level, feet.below())) {
            return false;
        }
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            if (this.isFilledTrapBlock(level, feet.relative(direction)) && this.isFilledTrapBlock(level, head.relative(direction))) continue;
            return false;
        }
        for (int offset = 2; offset <= 3; ++offset) {
            BlockPos overhead = feet.above(offset);
            if (level.getBlockState(overhead).getCollisionShape((BlockGetter)level, overhead).isEmpty()) continue;
            return false;
        }
        this.entity.getNavigation().stop();
        this.enclosurePillarBlocksRemaining = 2;
        this.enclosurePillarPlacementDelay = this.randomBetween(9, 14);
        LOGGER.info("[Spatial Audio Master] Entity {} is trapped in a four-sided enclosure during {}; beginning pillar escape", (Object)this.entity.getUUID(), (Object)activeSequence);
        LOGGER.info("[Spatial Audio Master] Entity {} began a two-block dirt pillar to escape a four-sided enclosure before resuming {}", (Object)this.entity.getUUID(), (Object)this.state);
        return this.tickEnclosurePillarRecovery(level);
    }

    private boolean isFilledTrapBlock(ServerLevel level, BlockPos pos) {
        return level.getBlockState(pos).blocksMotion();
    }

    private boolean tickEnclosurePillarRecovery(ServerLevel level) {
        this.entity.getNavigation().stop();
        this.entity.getLookControl().setLookAt(this.entity.getX(), this.entity.getY() - 2.0, this.entity.getZ(), 360.0f, 360.0f);
        this.entity.xRotO = 90.0f;
        this.entity.setXRot(90.0f);
        if (this.enclosurePillarPlacementDelay > 0) {
            --this.enclosurePillarPlacementDelay;
            return true;
        }
        BlockPos placePos = this.entity.blockPosition();
        if (!level.getBlockState(placePos).canBeReplaced()) {
            this.enclosurePillarBlocksRemaining = 0;
            this.enclosureRecoveryCooldownTicks = 20;
            return true;
        }
        this.entity.teleportTo((double)placePos.getX() + 0.5, (double)placePos.getY() + 1.0, (double)placePos.getZ() + 0.5);
        this.entity.swing(InteractionHand.MAIN_HAND);
        level.setBlockAndUpdate(placePos, Blocks.DIRT.defaultBlockState());
        --this.enclosurePillarBlocksRemaining;
        if (this.enclosurePillarBlocksRemaining > 0) {
            this.enclosurePillarPlacementDelay = this.randomBetween(9, 14);
        } else {
            this.enclosureRecoveryCooldownTicks = 20;
            LOGGER.info("[Spatial Audio Master] Entity {} completed its enclosure dirt pillar and resumed {}", (Object)this.entity.getUUID(), (Object)this.state);
        }
        return true;
    }

    private boolean isSolidCollision(ServerLevel level, BlockPos pos) {
        return !level.getBlockState(pos).getCollisionShape((BlockGetter)level, pos).isEmpty();
    }

    private void tickTrackingFollow() {
        if (this.entity.getMimicSequenceController().isRunning()) {
            return;
        }
        this.sequence = false;
        this.state = MasterState.NONE;
        if (MimicSetupStore.getSpawnMode().usesJimsMine()) {
            this.initialPlayerLoiterCompleted = false;
        }
    }

    private void beginRetryDelay() {
        this.stopOwnedBehavior();
        this.stateTicksRemaining = 100;
        this.sequence = true;
        this.state = MasterState.RETRY_DELAY;
    }

    private void tickRetryDelay() {
        --this.stateTicksRemaining;
        if (this.stateTicksRemaining > 0) {
            return;
        }
        this.sequence = false;
        this.state = MasterState.NONE;
    }

    private void stopOwnedBehavior() {
        this.entity.getMimicSequenceController().stopCurrentSequence();
        this.entity.getMimicPathController().setCommand(MimicPathCommand.stop());
        this.entity.getNavigation().stop();
        this.entity.getMimicLookController().stopLooking();
        this.entity.setSprinting(false);
    }

    public void start() {
        this.stopOwnedBehavior();
        this.enabled = true;
        this.sequence = false;
        this.state = MasterState.NONE;
        this.stateTicksRemaining = 0;
        this.masterCheckCooldown = 0;
        this.initialPlayerLoiterCompleted = false;
        this.resetHuntState();
        LOGGER.info("[Spatial Audio Master] Entity {} master sequence started", (Object)this.entity.getUUID());
    }

    public void stop() {
        this.enabled = false;
        this.sequence = false;
        this.state = MasterState.NONE;
        this.stateTicksRemaining = 0;
        this.masterCheckCooldown = 0;
        this.targetPlayerUuid = null;
        this.initialPlayerLoiterCompleted = false;
        this.stopOwnedBehavior();
    }

    public void stopCurrentSequenceForClip() {
        this.stopOwnedBehavior();
        this.resetHuntState();
        this.sequence = false;
        this.state = MasterState.NONE;
        this.stateTicksRemaining = 0;
        this.masterCheckCooldown = 10;
        this.playerCommandedStopTicks = 100;
        LOGGER.info("[Spatial Audio Master] Entity {} stopped its current sequence for movement playback", (Object)this.entity.getUUID());
    }

    public boolean isEnabled() {
        return this.enabled;
    }

    public boolean hasSequence() {
        return this.sequence;
    }

    public MasterState getState() {
        return this.state;
    }

    public void save(CompoundTag tag) {
        tag.putBoolean(NBT_SEQUENCE, this.sequence);
        tag.putBoolean(NBT_MASTER_ENABLED, this.enabled);
        tag.putString(NBT_MASTER_STATE, this.state.name());
        tag.putInt(NBT_STATE_TICKS, this.stateTicksRemaining);
        tag.putInt(NBT_TRACKING_RADIUS, this.trackingRadius);
        tag.putInt(NBT_TRACKING_RADIUS_TICKS, this.trackingRadiusTicksRemaining);
        tag.putBoolean(NBT_MEETING_CLIP_TRIGGERED, this.meetingClipTriggered);
        tag.putBoolean(NBT_HUNT_TIMER_STARTED, this.huntTimerStarted);
        tag.putInt(NBT_HUNT_TICKS_REMAINING, this.huntTicksRemaining);
        tag.putBoolean(NBT_HUNTING, this.hunting);
        tag.putBoolean(NBT_KILL_PHASE, this.killPhase);
        if (this.targetPlayerUuid != null) {
            tag.putUUID(NBT_TARGET_PLAYER, this.targetPlayerUuid);
        }
    }

    private void resetHuntState() {
        this.huntTimerStarted = false;
        this.huntTicksRemaining = 0;
        this.hunting = false;
        this.killPhase = false;
        this.horrorTransitionTicksRemaining = 0;
        this.entity.setHorrorFaceActive(false);
    }

    public void load(CompoundTag tag) {
        this.sequence = tag.contains(NBT_SEQUENCE) && tag.getBoolean(NBT_SEQUENCE);
        this.enabled = !tag.contains(NBT_MASTER_ENABLED) || tag.getBoolean(NBT_MASTER_ENABLED);
        this.stateTicksRemaining = tag.contains(NBT_STATE_TICKS) ? tag.getInt(NBT_STATE_TICKS) : 0;
        this.targetPlayerUuid = tag.hasUUID(NBT_TARGET_PLAYER) ? tag.getUUID(NBT_TARGET_PLAYER) : null;
        this.trackingRadius = tag.getInt(NBT_TRACKING_RADIUS);
        this.trackingRadiusTicksRemaining = tag.getInt(NBT_TRACKING_RADIUS_TICKS);
        this.meetingClipTriggered = tag.getBoolean(NBT_MEETING_CLIP_TRIGGERED);
        this.huntTimerStarted = tag.getBoolean(NBT_HUNT_TIMER_STARTED);
        this.huntTicksRemaining = tag.getInt(NBT_HUNT_TICKS_REMAINING);
        this.hunting = tag.getBoolean(NBT_HUNTING);
        this.killPhase = tag.getBoolean(NBT_KILL_PHASE);
        if (this.hunting) {
            this.state = MasterState.HUNTING;
        }
        if (tag.contains(NBT_MASTER_STATE)) {
            try {
                this.state = MasterState.valueOf(tag.getString(NBT_MASTER_STATE));
            }
            catch (IllegalArgumentException ignored) {
                this.state = MasterState.NONE;
                this.sequence = false;
            }
        } else {
            this.state = MasterState.NONE;
            this.sequence = false;
        }
        if (!this.hunting) {
            this.state = MasterState.NONE;
            this.sequence = false;
            this.stateTicksRemaining = 0;
        } else if (this.killPhase) {
            this.state = MasterState.KILL_PHASE;
            this.sequence = false;
        } else {
            this.state = MasterState.HUNTING;
            this.sequence = false;
        }
    }

    private int randomBetween(int minimum, int maximum) {
        return minimum + this.entity.getRandom().nextInt(maximum - minimum + 1);
    }

    private ServerPlayer selectInitialTarget(ServerLevel serverLevel) {
        List<ServerPlayer> candidates = serverLevel.players().stream().filter(player -> player.isAlive() && !player.isSpectator() && (double)this.entity.distanceTo((Entity)player) <= 128.0).toList();
        if (candidates.isEmpty()) {
            return null;
        }
        return candidates.get(this.entity.getRandom().nextInt(candidates.size()));
    }

    private ServerPlayer resolvetargetPlayerUuid(ServerLevel serverLevel) {
        UUID targetUuid = this.entity.getTargetPlayerUuid();
        if (targetUuid == null) {
            return null;
        }
        return serverLevel.getServer().getPlayerList().getPlayer(targetUuid);
    }

    private boolean hastargetPlayerUuidDied(ServerPlayer targetPlayerUuid) {
        return targetPlayerUuid != null && (!targetPlayerUuid.isAlive() || targetPlayerUuid.isDeadOrDying());
    }

    private void handletargetPlayerUuidDeath(ServerPlayer targetPlayerUuid) {
        LOGGER.info("[Spatial Audio Master] Entity {} completed its objective. Target player {} has died.", (Object)this.entity.getUUID(), (Object)targetPlayerUuid.getName().getString());
        this.entity.getMimicSequenceController().stopCurrentSequence();
        this.entity.getMimicPathController().stop();
        this.hunting = false;
        this.killPhase = false;
        this.huntTimerStarted = false;
        this.huntTicksRemaining = 0;
        this.enabled = false;
        this.sequence = false;
        this.state = MasterState.NONE;
        this.entity.setTargetPlayerUuid(null);
    }

    public boolean tickJimsMineEncounter() {
        ServerLevel serverLevel;
        block11: {
            block10: {
                Level level;
                if (!MimicSetupStore.getSpawnMode().usesJimsMine() || !((level = this.entity.level()) instanceof ServerLevel)) break block10;
                serverLevel = (ServerLevel)level;
                if (this.entity.isAlive()) break block11;
            }
            return false;
        }
        ServerPlayer target = this.resolvetargetPlayerUuid(serverLevel);
        if (this.horrorTransitionTicksRemaining > 0) {
            this.tickHorrorTransition(target);
            return true;
        }
        if (this.hunting || this.killPhase) {
            return false;
        }
        if (!this.huntTimerStarted) {
            if (target == null || !target.isAlive() || target.gameMode.getGameModeForPlayer() != GameType.SURVIVAL || target.level() != this.entity.level()) {
                return false;
            }
            double distanceSqr = this.entity.distanceToSqr((Entity)target);
            if (distanceSqr > 25.0 && (distanceSqr > 400.0 || !this.entity.hasLineOfSight((Entity)target))) {
                return false;
            }
            this.startHuntTimer(target);
            return false;
        }
        if (this.huntTicksRemaining > 0) {
            --this.huntTicksRemaining;
        }
        if (this.huntTicksRemaining <= 0) {
            this.beginHorrorTransition(target);
            return true;
        }
        return false;
    }

    private void updateHuntTimer(ServerPlayer targetPlayerUuid) {
        if (targetPlayerUuid == null || this.hunting) {
            return;
        }
        if (!this.huntTimerStarted) {
            if (!this.isTargetLookingDirectlyAtMimic(targetPlayerUuid)) {
                return;
            }
            this.startHuntTimer(targetPlayerUuid);
        }
        if (this.huntTicksRemaining > 0) {
            --this.huntTicksRemaining;
        }
        if (this.huntTicksRemaining <= 0) {
            this.beginHuntingMode(targetPlayerUuid);
        }
    }

    private boolean isTargetLookingDirectlyAtMimic(ServerPlayer targetPlayer) {
        if (targetPlayer.level() != this.entity.level() || !targetPlayer.isAlive() || targetPlayer.isSpectator() || !this.entity.hasLineOfSight((Entity)targetPlayer)) {
            return false;
        }
        Vec3 fromPlayerEyesToMimic = this.entity.getEyePosition().subtract(targetPlayer.getEyePosition());
        if (fromPlayerEyesToMimic.lengthSqr() < 1.0E-6) {
            return true;
        }
        return targetPlayer.getLookAngle().normalize().dot(fromPlayerEyesToMimic.normalize()) >= HUNT_TIMER_GAZE_DOT;
    }

    private boolean tryFirstMeetingClip(ServerLevel level) {
        if (this.meetingClipTriggered || this.entity.isPlayingMovementClip() || this.horrorTransitionTicksRemaining > 0 || this.hunting || this.killPhase) {
            return false;
        }
        ServerPlayer viewer = null;
        for (ServerPlayer player : level.players()) {
            if (!this.isTargetLookingDirectlyAtMimic(player)) continue;
            viewer = player;
            break;
        }
        if (viewer == null) {
            return false;
        }
        this.meetingClipTriggered = true;
        LOGGER.info("[Mimic Meeting Clip] First-look trigger: mimic={}, viewer={}, distance={}, mimicPos=({}, {}, {}), masterState={}", (Object)this.entity.getUUID(), (Object)viewer.getGameProfile().getName(), (Object)String.format(Locale.ROOT, "%.2f", Float.valueOf(this.entity.distanceTo((Entity)viewer))), (Object)String.format(Locale.ROOT, "%.2f", this.entity.getX()), (Object)String.format(Locale.ROOT, "%.2f", this.entity.getY()), (Object)String.format(Locale.ROOT, "%.2f", this.entity.getZ()), (Object)this.state);
        boolean started = MovementClipStore.playPrerecorded(this.entity, MovementClipStore.PrerecordedKind.MEETING);
        LOGGER.info("[Mimic Meeting Clip] First-look event consumed for mimic {}; playbackStarted={}", (Object)this.entity.getUUID(), (Object)started);
        return started;
    }

    private void startHuntTimer(ServerPlayer targetPlayerUuid) {
        this.huntTimerStarted = true;
        this.huntTicksRemaining = MimicSetupStore.getSpawnMode().usesJimsMine() ? this.randomBetween(300, 500) : this.randomBetween(MimicSetupStore.getMinimumHuntMinutes() * 1200, MimicSetupStore.getMaximumHuntMinutes() * 1200);
        int seconds = this.huntTicksRemaining / 20;
        LOGGER.info("[Spatial Audio Master] Entity {} activated hunt timer for target {}. Hunting begins in {} seconds.", (Object)this.entity.getUUID(), (Object)targetPlayerUuid.getName().getString(), (Object)seconds);
        this.announceHuntTimer(targetPlayerUuid, this.huntTicksRemaining);
    }

    public void startKidnappingHuntTimer(ServerPlayer targetPlayer) {
        if (targetPlayer == null) {
            return;
        }
        this.targetPlayerUuid = targetPlayer.getUUID();
        this.entity.setTargetPlayerUuid(targetPlayer.getUUID());
        this.huntTimerStarted = true;
        this.hunting = false;
        this.killPhase = false;
        this.horrorTransitionTicksRemaining = 0;
        this.huntTicksRemaining = this.randomBetween(800, 1200);
        LOGGER.info("[Spatial Audio Master] Kidnapping mimic {} will transform against {} in {} seconds.", (Object)this.entity.getUUID(), (Object)targetPlayer.getName().getString(), (Object)(this.huntTicksRemaining / 20));
    }

    private void beginHuntingMode(ServerPlayer targetPlayerUuid) {
        this.hunting = true;
        this.killPhase = false;
        this.huntTicksRemaining = 0;
        this.entity.getMimicSequenceController().stopCurrentSequence();
        boolean sprinting = (double)this.entity.distanceTo((Entity)targetPlayerUuid) > 25.0;
        this.entity.setSprinting(sprinting);
        this.entity.getMimicPathController().setCommand(MimicPathCommand.followBreaking((Entity)targetPlayerUuid, 5, sprinting ? 1.1 : 1.0));
        this.sequence = false;
        this.state = MasterState.HUNTING;
        LOGGER.info("[Spatial Audio Master] Entity {} entered hunting mode against target {}", (Object)this.entity.getUUID(), (Object)targetPlayerUuid.getName().getString());
    }

    private void tickHuntingState(ServerPlayer targetPlayerUuid) {
        if (this.hastargetPlayerUuidDied(targetPlayerUuid)) {
            this.handletargetPlayerUuidDeath(targetPlayerUuid);
            return;
        }
        if (this.horrorTransitionTicksRemaining > 0) {
            this.tickHorrorTransition(targetPlayerUuid);
            return;
        }
        if (this.killPhase) {
            this.state = MasterState.KILL_PHASE;
            return;
        }
        this.state = MasterState.HUNTING;
        double distanceToTarget = this.entity.distanceTo((Entity)targetPlayerUuid);
        boolean canSeeTarget = this.entity.hasLineOfSight((Entity)targetPlayerUuid);
        if (distanceToTarget <= 5.0 && canSeeTarget) {
            this.beginHorrorTransition(targetPlayerUuid);
            return;
        }
        int desiredFollowRange = distanceToTarget <= 5.0 && !canSeeTarget ? 1 : 5;
        boolean sprinting = distanceToTarget > 25.0;
        double desiredMoveSpeed = sprinting ? 1.1 : 1.0;
        this.entity.setSprinting(sprinting);
        MimicPathCommand currentCommand = this.entity.getMimicPathController().getCurrentCommand();
        if (currentCommand == null || currentCommand.type != MimicPathCommandType.FOLLOW_ENTITY || currentCommand.target != targetPlayerUuid || currentCommand.range != desiredFollowRange || Double.compare(currentCommand.speed, desiredMoveSpeed) != 0 || !currentCommand.canBreakBlocks) {
            this.entity.getMimicPathController().setCommand(MimicPathCommand.followBreaking((Entity)targetPlayerUuid, desiredFollowRange, desiredMoveSpeed));
        }
    }

    public boolean tickEnclosureRecovery() {
        Level level = this.entity.level();
        if (!(level instanceof ServerLevel)) {
            return false;
        }
        ServerLevel serverLevel = (ServerLevel)level;
        if (this.enclosureRecoveryCooldownTicks > 0) {
            --this.enclosureRecoveryCooldownTicks;
        }
        return this.tryRecoverFromEnclosure(serverLevel);
    }

    public void beginHorrorTransition(ServerPlayer targetPlayerUuid) {
        this.beginHorrorTransition(targetPlayerUuid, HorrorForm.AUTO);
    }

    public void beginHorrorTransition(ServerPlayer targetPlayerUuid, HorrorForm form) {
        if (targetPlayerUuid != null) {
            this.targetPlayerUuid = targetPlayerUuid.getUUID();
        }
        this.hunting = true;
        this.killPhase = false;
        this.horrorTransitionTicksRemaining = 80;
        this.horrorAnchorX = this.entity.getX();
        this.horrorAnchorY = this.entity.getY();
        this.horrorAnchorZ = this.entity.getZ();
        this.horrorAnchorYaw = this.entity.getYRot();
        this.horrorAnchorPitch = this.entity.getXRot();
        boolean jimsMineMode = MimicSetupStore.getSpawnMode().usesJimsMine();
        HorrorForm selectedForm = form == null ? HorrorForm.AUTO : form;
        this.forcedPaulTransition = selectedForm == HorrorForm.PAUL;
        this.jimsMineMrBugTransition = selectedForm == HorrorForm.MRBUG || selectedForm == HorrorForm.AUTO && jimsMineMode && this.entity.getRandom().nextFloat() < 0.65f;
        this.customHorrorTransition = this.jimsMineMrBugTransition || !this.forcedPaulTransition && !jimsMineMode && !MimicSetupStore.getCustomTransformationEntity().isBlank();
        this.state = MasterState.HORROR_TRANSITION;
        this.entity.getMimicSequenceController().stopCurrentSequence();
        this.entity.getMimicPathController().stop();
        this.entity.getNavigation().stop();
        this.entity.setInvulnerable(true);
        this.entity.setHorrorFaceActive(false);
        this.lockMimicToTransformationPose();
        LOGGER.info("[Spatial Audio Master] Entity {} began four-second possessed transformation against target {}", (Object)this.entity.getUUID(), (Object)(targetPlayerUuid == null ? "unavailable" : targetPlayerUuid.getName().getString()));
    }

    private void tickHorrorTransition(ServerPlayer targetPlayer) {
        this.state = MasterState.HORROR_TRANSITION;
        this.entity.getNavigation().stop();
        this.entity.setSprinting(false);
        this.entity.setHorrorFaceActive(false);
        this.lockMimicToTransformationPose();
        --this.horrorTransitionTicksRemaining;
        if (this.horrorTransitionTicksRemaining <= 0) {
            this.finishKillPhase(targetPlayer);
        }
    }

    private void lockMimicToTransformationPose() {
        this.entity.setPos(this.horrorAnchorX, this.horrorAnchorY, this.horrorAnchorZ);
        this.entity.setDeltaMovement(0.0, 0.0, 0.0);
        this.entity.setYRot(this.horrorAnchorYaw);
        this.entity.setYHeadRot(this.horrorAnchorYaw);
        this.entity.yBodyRot = this.horrorAnchorYaw;
        this.entity.setXRot(this.customHorrorTransition ? 0.0f : 52.5f);
    }

    private void lockEyesOnTarget(ServerPlayer targetPlayer) {
        this.entity.getLookControl().setLookAt(targetPlayer.getX(), targetPlayer.getEyeY(), targetPlayer.getZ(), 360.0f, 360.0f);
    }

    private void finishKillPhase(ServerPlayer targetPlayerUuid) {
        this.killPhase = true;
        this.state = MasterState.KILL_PHASE;
        this.horrorTransitionTicksRemaining = 0;
        this.entity.setHorrorFaceActive(false);
        Level level = this.entity.level();
        if (level instanceof ServerLevel) {
            String customTransformation;
            ServerLevel level2 = (ServerLevel)level;
            boolean jimsMineMode = MimicSetupStore.getSpawnMode().usesJimsMine();
            String string = customTransformation = jimsMineMode || this.forcedPaulTransition ? "" : MimicSetupStore.getCustomTransformationEntity();
            if (this.jimsMineMrBugTransition) {
                MrBugEntity mrbug = (MrBugEntity)((EntityType)mimicModEntities.MRBUG.get()).create((Level)level2);
                MrBugPlayerModelEntity playerModel = (MrBugPlayerModelEntity)((EntityType)mimicModEntities.MRBUG_PLAYER_MODEL.get()).create((Level)level2);
                if (mrbug != null && playerModel != null) {
                    playerModel.configureFromMimic(this.entity, this.horrorAnchorX, this.horrorAnchorY, this.horrorAnchorZ, this.horrorAnchorYaw, this.horrorAnchorPitch);
                    mrbug.configureSpawnAnchor(this.horrorAnchorX, this.horrorAnchorY, this.horrorAnchorZ, this.horrorAnchorYaw, this.horrorAnchorPitch);
                    mrbug.setTarget((LivingEntity)targetPlayerUuid);
                    level2.addFreshEntity((Entity)playerModel);
                    level2.addFreshEntity((Entity)mrbug);
                    level2.playSound(null, this.horrorAnchorX, this.horrorAnchorY, this.horrorAnchorZ, (SoundEvent)mimicModSounds.MRBUG_TRANSFORMATION.get(), SoundSource.HOSTILE, 1.0f, 1.0f);
                    this.recordJimsMineTransformation();
                    this.entity.discard();
                } else {
                    LOGGER.error("[Spatial Audio Master] Failed to create Mrbug transformation entities for mimic {}", (Object)this.entity.getUUID());
                }
            } else {
                PlayerDummyWideEntity dummy = (PlayerDummyWideEntity)((EntityType)mimicModEntities.PLAYER_DUMMY_WIDE.get()).create((Level)level2);
                if (!customTransformation.isBlank() && dummy != null) {
                    dummy.configureFromMimic(this.entity, this.horrorAnchorX, this.horrorAnchorY, this.horrorAnchorZ, this.horrorAnchorYaw, this.horrorAnchorPitch, !jimsMineMode);
                    dummy.configureCustomTransformation(customTransformation);
                    level2.addFreshEntity((Entity)dummy);
                    level2.playSound(null, this.horrorAnchorX, this.horrorAnchorY, this.horrorAnchorZ, (SoundEvent)mimicModSounds.GRAHAMCRACKER_YUM.get(), SoundSource.HOSTILE, 1.25f, 1.0f);
                    this.recordJimsMineTransformation();
                    this.entity.discard();
                } else {
                    PaulasaurusEntity paulasaurus = (PaulasaurusEntity)((EntityType)mimicModEntities.PAULASAURUS.get()).create((Level)level2);
                    if (paulasaurus != null && dummy != null) {
                        PaulasaurusEntity.removeNearbyForMimicTransformation(level2, this.horrorAnchorX, this.horrorAnchorY, this.horrorAnchorZ);
                        dummy.configureFromMimic(this.entity, this.horrorAnchorX, this.horrorAnchorY, this.horrorAnchorZ, this.horrorAnchorYaw, this.horrorAnchorPitch, !jimsMineMode);
                        paulasaurus.configureSummonAnchor(this.horrorAnchorX, this.horrorAnchorY, this.horrorAnchorZ, this.horrorAnchorYaw, this.horrorAnchorPitch);
                        paulasaurus.setTarget((LivingEntity)targetPlayerUuid);
                        level2.addFreshEntity((Entity)dummy);
                        level2.addFreshEntity((Entity)paulasaurus);
                        level2.playSound(null, this.horrorAnchorX, this.horrorAnchorY, this.horrorAnchorZ, (SoundEvent)mimicModSounds.GRAHAMCRACKER_YUM.get(), SoundSource.HOSTILE, 1.25f, 1.0f);
                        this.recordJimsMineTransformation();
                        this.entity.discard();
                    } else {
                        LOGGER.error("[Spatial Audio Master] Failed to create transformation entities for mimic {}", (Object)this.entity.getUUID());
                    }
                }
            }
        }
        LOGGER.info("[Spatial Audio Master] Entity {} entered KILL phase against target {}", (Object)this.entity.getUUID(), (Object)(targetPlayerUuid == null ? "unavailable" : targetPlayerUuid.getName().getString()));
    }

    private void announceHuntTimer(ServerPlayer targetPlayerUuid, int durationTicks) {
        int totalSeconds = durationTicks / 20;
        int minutes = totalSeconds / 60;
        int seconds = totalSeconds % 60;
        if (seconds == 0) {
            String duration = minutes + " minute" + (minutes == 1 ? "" : "s");
        } else {
            String duration = minutes + " minute" + (minutes == 1 ? "" : "s") + " " + seconds + " seconds";
        }
    }

    private void recordJimsMineTransformation() {
        if (!MimicSetupStore.getSpawnMode().usesJimsMine() || this.entity.getPersistentData().getBoolean("JimsMineTransformationCounted")) {
            return;
        }
        this.entity.getPersistentData().putBoolean("JimsMineTransformationCounted", true);
        try {
            int total = JimsMineProgressStore.recordTransformation();
            LOGGER.info("[Jims Mine Mode] Recorded completed mimic transformation {}", (Object)total);
        }
        catch (IOException exception) {
            LOGGER.error("[Jims Mine Mode] Could not save transformation progression", (Throwable)exception);
        }
    }

    private List<ServerPlayer> findPlayersStaringAtMimic(ServerLevel serverLevel) {
        double maximumDistanceSquared = 10000.0;
        ArrayList<ServerPlayer> staringPlayers = new ArrayList<ServerPlayer>();
        Vec3 mimicEyePosition = this.entity.getEyePosition();
        for (ServerPlayer player : serverLevel.players()) {
            double distanceSquared;
            if (!player.isAlive() || player.isRemoved() || player.isSpectator() || (distanceSquared = player.distanceToSqr((Entity)this.entity)) > maximumDistanceSquared || !player.hasLineOfSight((Entity)this.entity) || !this.entity.hasLineOfSight((Entity)player)) continue;
            Vec3 playerEyePosition = player.getEyePosition();
            Vec3 playerViewDirection = player.getViewVector(1.0f).normalize();
            Vec3 directionToMimic = mimicEyePosition.subtract(playerEyePosition);
            double distanceToMimic = directionToMimic.length();
            if (distanceToMimic <= 1.0E-4) {
                staringPlayers.add(player);
                continue;
            }
            double forwardDistance = directionToMimic.dot(playerViewDirection);
            boolean directlyStaring = false;
            if (forwardDistance > 0.0) {
                Vec3 closestPointOnViewRay = playerEyePosition.add(playerViewDirection.scale(forwardDistance));
                double perpendicularDistanceSquared = closestPointOnViewRay.distanceToSqr(mimicEyePosition);
                directlyStaring = perpendicularDistanceSquared <= 1.5625;
            }
            boolean nearbyLookingTowardMimic = false;
            if (distanceToMimic <= 40.0) {
                Vec3 normalizedDirectionToMimic = directionToMimic.normalize();
                double dotProduct = Mth.clamp((double)playerViewDirection.dot(normalizedDirectionToMimic), (double)-1.0, (double)1.0);
                double angleDegrees = Math.toDegrees(Math.acos(dotProduct));
                boolean bl = nearbyLookingTowardMimic = angleDegrees <= 20.0;
            }
            if (!directlyStaring && !nearbyLookingTowardMimic) continue;
            staringPlayers.add(player);
        }
        return staringPlayers;
    }

    private boolean tryStartFriendlyCrouch(ServerLevel serverLevel) {
        if (this.entity.getPersistentData().getBoolean("MimicPlayerKidnapping")) {
            return false;
        }
        if (this.friendlyCrouchCooldownTicks > 0) {
            return false;
        }
        List<ServerPlayer> staringPlayers = this.findPlayersStaringAtMimic(serverLevel);
        if (staringPlayers.isEmpty()) {
            return false;
        }
        this.friendlyCrouchCooldownTicks = 2400;
        if (this.entity.getRandom().nextFloat() >= 0.2f) {
            LOGGER.info("[Spatial Audio Master] Entity {} skipped friendly crouch after failing its 20 percent roll", (Object)this.entity.getUUID());
            return false;
        }
        ServerPlayer selectedPlayer = staringPlayers.get(this.entity.getRandom().nextInt(staringPlayers.size()));
        boolean started = this.entity.getMimicSequenceController().start(SequenceRequest.targeted(MimicSequence.FRIENDLY_CROUCH, (Player)selectedPlayer));
        if (!started) {
            return false;
        }
        this.sequence = true;
        this.state = MasterState.RUNNING_CHILD_SEQUENCE;
        LOGGER.info("[Spatial Audio Master] Entity {} started friendly crouch toward {}. Cooldown: {} ticks", (Object)this.entity.getUUID(), (Object)selectedPlayer.getName().getString(), (Object)this.friendlyCrouchCooldownTicks);
        return true;
    }

    public static enum MasterState {
        NONE,
        LOITERING,
        RUNNING_CHILD_SEQUENCE,
        IDLE_LOOKING,
        FOLLOWING_PLAYER,
        RETRY_DELAY,
        HUNTING,
        HORROR_TRANSITION,
        KILL_PHASE,
        STANDING_STILL;

    }

    private static enum MasterAction {
        MINE_TREE,
        SEARCH_CHESTS,
        CRAFTING_TABLE,
        BREAK_GRASS,
        MOVEMENT_CLIP;

    }

    public static enum HorrorForm {
        AUTO,
        PAUL,
        MRBUG;

    }
}
