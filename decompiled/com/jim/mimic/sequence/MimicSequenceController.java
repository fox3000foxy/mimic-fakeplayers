/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.core.BlockPos
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.util.Mth
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.Pose
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.phys.Vec3
 *  org.apache.logging.log4j.LogManager
 *  org.apache.logging.log4j.Logger
 */
package com.jim.mimic.sequence;

import com.jim.mimic.entity.mimicv3Entity;
import com.jim.mimic.pathing.command.MimicPathCommand;
import com.jim.mimic.sequence.MimicInteractionController;
import com.jim.mimic.sequence.MimicMovementController;
import com.jim.mimic.sequence.MimicSequence;
import com.jim.mimic.sequence.SequenceRequest;
import com.jim.mimic.setup.MimicSetupStore;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class MimicSequenceController {
    private final mimicv3Entity entity;
    private final MimicMovementController movement;
    private final MimicInteractionController interactions;
    private final LOOK_AT_PLAYER idleLook;
    private final PLAYER_STARE playerStare;
    private final CROUCH friendlyCrouch;
    private final NOD nods;
    private MimicSequence currentSequence = MimicSequence.IDLE;

    public MimicSequenceController(mimicv3Entity entity) {
        this.entity = entity;
        this.movement = new MimicMovementController(entity);
        this.interactions = new MimicInteractionController(entity);
        this.nods = new NOD(entity);
        this.friendlyCrouch = new CROUCH(entity);
        this.idleLook = new LOOK_AT_PLAYER(entity);
        this.playerStare = new PLAYER_STARE(entity);
    }

    public boolean start(SequenceRequest request) {
        boolean started;
        if (request == null || request.type() == MimicSequence.IDLE) {
            return false;
        }
        this.stopCurrentSequence();
        switch (request.type()) {
            case STANDING_STILL: 
            case MOVEMENT_CLIP: 
            case LOADED_MOVEMENT: 
            case LOADED_LOOK: 
            case FOLLOW_PLAYER: 
            case LOITER1: 
            case SCHIZO_LOOK: 
            case LOITER2: {
                boolean bl = this.movement.start(request);
                break;
            }
            case NOD_YES: {
                boolean bl = this.startNod(request, true);
                break;
            }
            case NOD_NO: {
                boolean bl = this.startNod(request, false);
                break;
            }
            case FRIENDLY_CROUCH: {
                boolean bl = this.startCrouch(request);
                break;
            }
            case BREAK_GRASS: {
                boolean bl = this.interactions.start(MimicInteractionController.InteractionType.BREAK_GRASS);
                break;
            }
            case CRAFTING_TABLE: {
                boolean bl = this.interactions.start(MimicInteractionController.InteractionType.CRAFTING_TABLE);
                break;
            }
            case CRAFT_WOODEN_TOOL: {
                boolean bl = this.interactions.start(MimicInteractionController.InteractionType.CRAFT_WOODEN_TOOL);
                break;
            }
            case IDLE_LOOK: {
                boolean bl = this.idleLook.start(request.value());
                break;
            }
            case PLAYER_STARE: {
                ServerPlayer player;
                boolean bl;
                Player player2 = request.target();
                if (player2 instanceof ServerPlayer && this.playerStare.start(player = (ServerPlayer)player2, request.value())) {
                    bl = true;
                    break;
                }
                bl = false;
                break;
            }
            case MINE_TREE: {
                boolean bl = this.interactions.start(MimicInteractionController.InteractionType.MINE_TREE);
                break;
            }
            case SEARCH_CHESTS: {
                boolean bl = this.interactions.start(MimicInteractionController.InteractionType.OPEN_CHEST);
                break;
            }
            default: {
                boolean bl = started = false;
            }
        }
        if (!started) {
            return false;
        }
        this.currentSequence = MimicMovementController.handles(request.type()) ? this.movement.current() : request.type();
        return true;
    }

    public void tick() {
        boolean stillRunning;
        if (this.entity.level().isClientSide()) {
            return;
        }
        this.movement.tickCooldowns();
        this.interactions.tickCooldowns();
        if (this.currentSequence == MimicSequence.IDLE) {
            return;
        }
        switch (this.currentSequence) {
            case STANDING_STILL: 
            case MOVEMENT_CLIP: 
            case LOADED_MOVEMENT: 
            case LOADED_LOOK: 
            case FOLLOW_PLAYER: 
            case LOITER1: 
            case SCHIZO_LOOK: 
            case LOITER2: {
                boolean bl = this.movement.tick();
                break;
            }
            case NOD_YES: {
                boolean bl = this.nods.tickYes();
                break;
            }
            case NOD_NO: {
                boolean bl = this.nods.tickNo();
                break;
            }
            case FRIENDLY_CROUCH: {
                boolean bl = this.friendlyCrouch.tick();
                break;
            }
            case BREAK_GRASS: {
                boolean bl = this.interactions.tick();
                break;
            }
            case CRAFTING_TABLE: 
            case CRAFT_WOODEN_TOOL: {
                boolean bl = this.interactions.tick();
                break;
            }
            case IDLE_LOOK: {
                boolean bl = this.idleLook.tick();
                break;
            }
            case PLAYER_STARE: {
                boolean bl = this.playerStare.tick();
                break;
            }
            case MINE_TREE: 
            case SEARCH_CHESTS: {
                boolean bl = this.interactions.tick();
                break;
            }
            default: {
                boolean bl = stillRunning = false;
            }
        }
        if (!stillRunning) {
            this.stopCurrentSequence();
        }
    }

    public void stopCurrentSequence() {
        if (this.currentSequence != MimicSequence.IDLE) {
            this.entity.getMimicPathController().stop();
            this.entity.getNavigation().stop();
            this.entity.getMimicLookController().stopLooking();
            switch (this.currentSequence) {
                case STANDING_STILL: 
                case MOVEMENT_CLIP: 
                case LOADED_MOVEMENT: 
                case LOADED_LOOK: 
                case FOLLOW_PLAYER: 
                case LOITER1: 
                case SCHIZO_LOOK: 
                case LOITER2: {
                    this.movement.stop();
                    break;
                }
                case NOD_YES: 
                case NOD_NO: {
                    this.nods.clear();
                    break;
                }
                case FRIENDLY_CROUCH: {
                    this.friendlyCrouch.clear();
                    break;
                }
                case BREAK_GRASS: {
                    this.interactions.stop();
                    break;
                }
                case CRAFTING_TABLE: 
                case CRAFT_WOODEN_TOOL: {
                    this.interactions.stop();
                    break;
                }
                case IDLE_LOOK: {
                    this.idleLook.clear();
                    break;
                }
                case PLAYER_STARE: {
                    this.playerStare.clear();
                    break;
                }
                case MINE_TREE: 
                case SEARCH_CHESTS: {
                    this.interactions.stop();
                    break;
                }
            }
        }
        this.currentSequence = MimicSequence.IDLE;
    }

    private boolean startNod(SequenceRequest request, boolean yes) {
        ServerPlayer player;
        ServerPlayer target;
        Player player2 = request.target();
        ServerPlayer serverPlayer = target = player2 instanceof ServerPlayer ? (player = (ServerPlayer)player2) : this.nods.findClosestPlayer();
        return target != null && (yes ? this.nods.startYes(target) : this.nods.startNo(target));
    }

    private boolean startCrouch(SequenceRequest request) {
        ServerPlayer player;
        Player player2 = request.target();
        ServerPlayer target = player2 instanceof ServerPlayer ? (player = (ServerPlayer)player2) : this.friendlyCrouch.findClosestPlayer();
        return target != null && this.friendlyCrouch.start(target);
    }

    public boolean canStartCraftWoodenToolSequence() {
        return this.interactions.canCraftWoodenTool();
    }

    public boolean isFollowingPlayer() {
        return this.currentSequence == MimicSequence.FOLLOW_PLAYER;
    }

    public int getFollowPlayerTicksRemaining() {
        return this.movement.followTicksRemaining();
    }

    public boolean hasReachedFollowedPlayer() {
        return this.movement.reachedFollowTarget();
    }

    public boolean isRunning() {
        return this.currentSequence != MimicSequence.IDLE;
    }

    public MimicSequence getCurrentSequence() {
        return this.currentSequence;
    }

    public boolean reactToLoudNoise(ServerPlayer player, double peakDecibels) {
        return this.movement.reactToLoudNoise(player, peakDecibels);
    }

    public BlockPos getCraftingTablePos() {
        return this.interactions.getCraftingTablePos();
    }

    public static final class NOD {
        private static final Logger LOGGER = LogManager.getLogger();
        private static final int MIN_TIME = 60;
        private static final int MAX_TIME = 100;
        private static final float YES_UP = -30.0f;
        private static final float YES_DOWN = 40.0f;
        private static final float NO_LEFT = -35.0f;
        private static final float NO_RIGHT = 35.0f;
        private static final float MIN_SPEED = 10.0f;
        private static final float MAX_SPEED = 20.0f;
        private static final float ARRIVAL_TOLERANCE = 0.5f;
        private static final float LOOK_TOLERANCE = 6.0f;
        private static final int MAX_LOOK_TIME = 40;
        private final mimicv3Entity entity;
        private YesStage yesStage = YesStage.NONE;
        private NoStage noStage = NoStage.NONE;
        private UUID playerUuid;
        private int lookTicks;
        private int ticksRemaining;
        private float startPitch;
        private float controlledPitch;
        private float targetPitch;
        private float pitchSpeed;
        private float startYaw;
        private float controlledYaw;
        private float targetYaw;
        private float yawSpeed;
        private float turningYaw;
        private float turningPitch;

        public NOD(mimicv3Entity entity) {
            this.entity = entity;
        }

        public ServerPlayer findClosestPlayer() {
            Level level = this.entity.level();
            if (!(level instanceof ServerLevel)) {
                return null;
            }
            ServerLevel level2 = (ServerLevel)level;
            double maxDistance = 10000.0;
            ServerPlayer closest = null;
            double closestDistance = Double.MAX_VALUE;
            for (ServerPlayer player : level2.players()) {
                double distance;
                if (!this.isValid(player) || !this.entity.hasLineOfSight((Entity)player) || !((distance = this.entity.distanceToSqr((Entity)player)) <= maxDistance) || !(distance < closestDistance)) continue;
                closest = player;
                closestDistance = distance;
            }
            return closest;
        }

        public boolean startYes(ServerPlayer player) {
            if (!this.isValid(player)) {
                return false;
            }
            this.clear();
            this.playerUuid = player.getUUID();
            this.yesStage = YesStage.TURNING;
            this.prepareTurn();
            LOGGER.info("[Spatial Audio Sequence] Entity {} turning toward {} before nodding", (Object)this.entity.getUUID(), (Object)player.getName().getString());
            return true;
        }

        public boolean startNo(ServerPlayer player) {
            if (!this.isValid(player)) {
                return false;
            }
            this.clear();
            this.playerUuid = player.getUUID();
            this.noStage = NoStage.TURNING;
            this.prepareTurn();
            LOGGER.info("[Spatial Audio Sequence] Entity {} turning toward {} before nodding", (Object)this.entity.getUUID(), (Object)player.getName().getString());
            return true;
        }

        public boolean tickYes() {
            ServerPlayer player = this.resolvePlayer();
            if (player == null) {
                return false;
            }
            this.stopMovement();
            if (this.yesStage == YesStage.TURNING) {
                if (this.turnToward(player)) {
                    this.beginYes();
                }
                return true;
            }
            return (this.yesStage == YesStage.DOWN || this.yesStage == YesStage.UP) && this.tickYesMovement();
        }

        public boolean tickNo() {
            ServerPlayer player = this.resolvePlayer();
            if (player == null) {
                return false;
            }
            this.stopMovement();
            if (this.noStage == NoStage.TURNING) {
                if (this.turnToward(player)) {
                    this.beginNo();
                }
                return true;
            }
            return (this.noStage == NoStage.LEFT || this.noStage == NoStage.RIGHT) && this.tickNoMovement();
        }

        public void clear() {
            this.yesStage = YesStage.NONE;
            this.noStage = NoStage.NONE;
            this.playerUuid = null;
            this.ticksRemaining = 0;
            this.lookTicks = 0;
            this.pitchSpeed = 0.0f;
            this.targetPitch = 0.0f;
            this.controlledPitch = 0.0f;
            this.startPitch = 0.0f;
            this.yawSpeed = 0.0f;
            this.targetYaw = 0.0f;
            this.controlledYaw = 0.0f;
            this.startYaw = 0.0f;
        }

        private void prepareTurn() {
            this.turningYaw = this.entity.yHeadRot;
            this.turningPitch = this.entity.getXRot();
            this.entity.getMimicLookController().stopLooking();
            this.stopMovement();
        }

        private boolean turnToward(ServerPlayer player) {
            ++this.lookTicks;
            Vec3 target = player.getEyePosition();
            Vec3 eye = this.entity.getEyePosition();
            double dx = target.x - eye.x;
            double dy = target.y - eye.y;
            double dz = target.z - eye.z;
            double horizontal = Math.sqrt(dx * dx + dz * dz);
            float wantedYaw = (float)(Mth.atan2((double)dz, (double)dx) * 57.29577951308232) - 90.0f;
            wantedYaw = this.entity.yBodyRot + Mth.clamp((float)Mth.wrapDegrees((float)(wantedYaw - this.entity.yBodyRot)), (float)-75.0f, (float)75.0f);
            float wantedPitch = (float)(-Mth.atan2((double)dy, (double)horizontal) * 57.29577951308232);
            if (MimicSetupStore.getSpawnMode().usesJimsMine()) {
                wantedPitch = Math.max(wantedPitch, -5.0f);
            }
            this.turningYaw = Mth.approachDegrees((float)this.turningYaw, (float)wantedYaw, (float)this.randomSpeed(3.0f));
            this.turningPitch = Mth.approachDegrees((float)this.turningPitch, (float)wantedPitch, (float)this.randomSpeed(2.5f));
            this.turningPitch = Mth.clamp((float)this.turningPitch, (float)-80.0f, (float)80.0f);
            this.entity.setYHeadRot(this.turningYaw);
            this.entity.setXRot(this.turningPitch);
            return Math.abs(Mth.wrapDegrees((float)(wantedYaw - this.entity.yHeadRot))) <= 6.0f || this.lookTicks >= 40;
        }

        private void beginYes() {
            this.ticksRemaining = this.randomTicks(60, 100);
            this.startPitch = this.controlledPitch = this.entity.getXRot();
            this.setNextYes(YesStage.DOWN);
            LOGGER.info("[Spatial Audio Sequence] Entity {} began nodding for {} ticks", (Object)this.entity.getUUID(), (Object)this.ticksRemaining);
        }

        private void setNextYes(YesStage stage) {
            this.yesStage = stage;
            this.pitchSpeed = this.random(10.0f, 20.0f);
            this.targetPitch = Mth.clamp((float)(this.startPitch + (stage == YesStage.DOWN ? 40.0f : -30.0f)), (float)-80.0f, (float)80.0f);
        }

        private boolean tickYesMovement() {
            if (--this.ticksRemaining <= 0) {
                LOGGER.info("[Spatial Audio Sequence] Entity {} completed nod_yes", (Object)this.entity.getUUID());
                return false;
            }
            this.controlledPitch = Mth.clamp((float)Mth.approach((float)this.controlledPitch, (float)this.targetPitch, (float)this.pitchSpeed), (float)-80.0f, (float)80.0f);
            this.entity.setXRot(this.controlledPitch);
            if (Math.abs(this.targetPitch - this.controlledPitch) <= 0.5f) {
                this.controlledPitch = this.targetPitch;
                this.entity.setXRot(this.controlledPitch);
                this.setNextYes(this.yesStage == YesStage.DOWN ? YesStage.UP : YesStage.DOWN);
            }
            return true;
        }

        private void beginNo() {
            this.ticksRemaining = this.randomTicks(60, 100);
            this.startYaw = this.controlledYaw = this.entity.yHeadRot;
            this.setNextNo(NoStage.LEFT);
        }

        private void setNextNo(NoStage stage) {
            this.noStage = stage;
            this.yawSpeed = this.random(10.0f, 20.0f);
            this.targetYaw = this.startYaw + (stage == NoStage.LEFT ? -35.0f : 35.0f);
        }

        private boolean tickNoMovement() {
            if (--this.ticksRemaining <= 0) {
                LOGGER.info("[Spatial Audio Sequence] Entity {} completed nod_no", (Object)this.entity.getUUID());
                return false;
            }
            this.controlledYaw = Mth.approachDegrees((float)this.controlledYaw, (float)this.targetYaw, (float)this.yawSpeed);
            this.entity.setYHeadRot(this.controlledYaw);
            if (Math.abs(Mth.wrapDegrees((float)(this.targetYaw - this.controlledYaw))) <= 0.5f) {
                this.controlledYaw = this.targetYaw;
                this.entity.setYHeadRot(this.controlledYaw);
                this.setNextNo(this.noStage == NoStage.LEFT ? NoStage.RIGHT : NoStage.LEFT);
            }
            return true;
        }

        private ServerPlayer resolvePlayer() {
            Level level;
            if (this.playerUuid == null || !((level = this.entity.level()) instanceof ServerLevel)) {
                return null;
            }
            ServerLevel level2 = (ServerLevel)level;
            ServerPlayer player = level2.getServer().getPlayerList().getPlayer(this.playerUuid);
            return this.isValid(player) && player.level() == this.entity.level() ? player : null;
        }

        private boolean isValid(ServerPlayer player) {
            return player != null && player.isAlive() && !player.isRemoved() && !player.isSpectator();
        }

        private void stopMovement() {
            this.entity.setSprinting(false);
            this.entity.getMimicPathController().setCommand(MimicPathCommand.stop());
            this.entity.getNavigation().stop();
        }

        private float randomSpeed(float minimum) {
            return Math.max(minimum, this.random(1.0f, 5.5f));
        }

        private float random(float min, float max) {
            return min + this.entity.getRandom().nextFloat() * (max - min);
        }

        private int randomTicks(int min, int max) {
            return min + this.entity.getRandom().nextInt(max - min + 1);
        }

        private static enum YesStage {
            NONE,
            TURNING,
            DOWN,
            UP;

        }

        private static enum NoStage {
            NONE,
            TURNING,
            LEFT,
            RIGHT;

        }
    }

    public static final class CROUCH {
        private static final Logger LOGGER = LogManager.getLogger();
        private static final int MIN_PHASE_TIME = 2;
        private static final int MAX_PHASE_TIME = 5;
        private static final int MIN_COUNT = 7;
        private static final int MAX_COUNT = 12;
        private static final int MAX_TIME = 100;
        private static final float LOOK_TOLERANCE = 6.0f;
        private static final int MAX_LOOK_TIME = 20;
        private final mimicv3Entity entity;
        private Stage stage = Stage.NONE;
        private UUID playerUuid;
        private int targetCount;
        private int completed;
        private int phaseTicks;
        private int sequenceTicks;
        private int lookTicks;
        private float controlledYaw;
        private float controlledPitch;

        public CROUCH(mimicv3Entity entity) {
            this.entity = entity;
        }

        public ServerPlayer findClosestPlayer() {
            Level level = this.entity.level();
            if (!(level instanceof ServerLevel)) {
                return null;
            }
            ServerLevel level2 = (ServerLevel)level;
            double maxDistance = 10000.0;
            ServerPlayer closest = null;
            double closestDistance = Double.MAX_VALUE;
            for (ServerPlayer player : level2.players()) {
                double distance;
                if (!this.valid(player) || !this.entity.hasLineOfSight((Entity)player) || !((distance = this.entity.distanceToSqr((Entity)player)) <= maxDistance) || !(distance < closestDistance)) continue;
                closest = player;
                closestDistance = distance;
            }
            return closest;
        }

        public boolean start(ServerPlayer player) {
            if (!this.valid(player) || player.level() != this.entity.level()) {
                return false;
            }
            this.clear();
            this.playerUuid = player.getUUID();
            this.targetCount = this.randomBetween(7, 12);
            this.controlledYaw = this.entity.yHeadRot;
            this.controlledPitch = this.entity.getXRot();
            this.stage = Stage.TURNING;
            this.stopMovement();
            this.entity.getMimicLookController().stopLooking();
            LOGGER.info("[Spatial Audio Sequence] Entity {} preparing to friendly crouch {} times toward {}", (Object)this.entity.getUUID(), (Object)this.targetCount, (Object)player.getName().getString());
            return true;
        }

        public boolean tick() {
            Level level = this.entity.level();
            if (!(level instanceof ServerLevel)) {
                return false;
            }
            ServerLevel level2 = (ServerLevel)level;
            if (++this.sequenceTicks >= 100) {
                LOGGER.info("[Spatial Audio Sequence] Entity {} stopped friendly crouch after {} crouches", (Object)this.entity.getUUID(), (Object)this.completed);
                return false;
            }
            ServerPlayer player = this.resolve(level2);
            if (player == null) {
                return false;
            }
            this.stopMovement();
            return switch (this.stage.ordinal()) {
                default -> throw new MatchException(null, null);
                case 1 -> this.tickTurning(player);
                case 2 -> this.tickCrouching();
                case 3 -> this.tickStanding();
                case 0 -> false;
            };
        }

        public void clear() {
            this.entity.setShiftKeyDown(false);
            this.entity.setPose(Pose.STANDING);
            this.stage = Stage.NONE;
            this.playerUuid = null;
            this.lookTicks = 0;
            this.sequenceTicks = 0;
            this.phaseTicks = 0;
            this.completed = 0;
            this.targetCount = 0;
        }

        private boolean tickTurning(ServerPlayer player) {
            ++this.lookTicks;
            Vec3 target = player.getEyePosition();
            Vec3 eye = this.entity.getEyePosition();
            double dx = target.x - eye.x;
            double dy = target.y - eye.y;
            double dz = target.z - eye.z;
            double horizontal = Math.sqrt(dx * dx + dz * dz);
            float targetYaw = (float)(Mth.atan2((double)dz, (double)dx) * 57.29577951308232) - 90.0f;
            targetYaw = this.entity.yBodyRot + Mth.clamp((float)Mth.wrapDegrees((float)(targetYaw - this.entity.yBodyRot)), (float)-75.0f, (float)75.0f);
            float targetPitch = (float)(-Mth.atan2((double)dy, (double)horizontal) * 57.29577951308232);
            if (MimicSetupStore.getSpawnMode().usesJimsMine()) {
                targetPitch = Math.max(targetPitch, -5.0f);
            }
            this.controlledYaw = Mth.approachDegrees((float)this.controlledYaw, (float)targetYaw, (float)3.0f);
            this.controlledPitch = Mth.approachDegrees((float)this.controlledPitch, (float)targetPitch, (float)2.5f);
            this.entity.setYHeadRot(this.controlledYaw);
            this.entity.setXRot(Mth.clamp((float)this.controlledPitch, (float)-80.0f, (float)80.0f));
            if (Math.abs(Mth.wrapDegrees((float)(targetYaw - this.entity.yHeadRot))) <= 6.0f || this.lookTicks >= 20) {
                this.beginCrouching();
            }
            return true;
        }

        private boolean tickCrouching() {
            this.entity.setShiftKeyDown(true);
            this.entity.setPose(Pose.CROUCHING);
            if (--this.phaseTicks > 0) {
                return true;
            }
            this.entity.setShiftKeyDown(false);
            this.entity.setPose(Pose.STANDING);
            this.phaseTicks = this.randomBetween(2, 5);
            this.stage = Stage.STANDING;
            return true;
        }

        private boolean tickStanding() {
            this.entity.setShiftKeyDown(false);
            this.entity.setPose(Pose.STANDING);
            if (--this.phaseTicks > 0) {
                return true;
            }
            ++this.completed;
            if (this.completed >= this.targetCount) {
                LOGGER.info("[Spatial Audio Sequence] Entity {} completed {} friendly crouches", (Object)this.entity.getUUID(), (Object)this.completed);
                return false;
            }
            this.beginCrouching();
            return true;
        }

        private void beginCrouching() {
            this.phaseTicks = this.randomBetween(2, 5);
            this.stage = Stage.CROUCHING;
            this.entity.setShiftKeyDown(true);
            this.entity.setPose(Pose.CROUCHING);
        }

        private ServerPlayer resolve(ServerLevel level) {
            if (this.playerUuid == null) {
                return null;
            }
            ServerPlayer player = level.getServer().getPlayerList().getPlayer(this.playerUuid);
            return this.valid(player) && player.level() == this.entity.level() ? player : null;
        }

        private boolean valid(ServerPlayer player) {
            return player != null && player.isAlive() && !player.isRemoved() && !player.isSpectator();
        }

        private void stopMovement() {
            this.entity.setSprinting(false);
            this.entity.getMimicPathController().setCommand(MimicPathCommand.stop());
            this.entity.getNavigation().stop();
        }

        private int randomBetween(int min, int max) {
            return min + this.entity.getRandom().nextInt(max - min + 1);
        }

        private static enum Stage {
            NONE,
            TURNING,
            CROUCHING,
            STANDING;

        }
    }

    public static final class LOOK_AT_PLAYER {
        private static final Logger LOGGER = LogManager.getLogger();
        private final mimicv3Entity entity;
        private int remainingTicks;
        private int lookTicks;
        private Vec3 target;
        private float controlledYaw;
        private float controlledPitch;

        public LOOK_AT_PLAYER(mimicv3Entity entity) {
            this.entity = entity;
        }

        public boolean start(int durationTicks) {
            Level level = this.entity.level();
            if (!(level instanceof ServerLevel)) {
                return false;
            }
            ServerLevel level2 = (ServerLevel)level;
            this.clear();
            this.remainingTicks = Math.max(1, durationTicks);
            this.controlledYaw = this.entity.yHeadRot;
            this.controlledPitch = this.entity.getXRot();
            this.entity.setSprinting(false);
            this.entity.getMimicPathController().setCommand(MimicPathCommand.stop());
            this.entity.getNavigation().stop();
            this.entity.getMimicLookController().stopLooking();
            this.selectLook(level2);
            LOGGER.info("[Spatial Audio Sequence] Entity {} started idle-looking for {} ticks", (Object)this.entity.getUUID(), (Object)this.remainingTicks);
            return true;
        }

        public boolean tick() {
            Level level = this.entity.level();
            if (!(level instanceof ServerLevel)) {
                return false;
            }
            ServerLevel level2 = (ServerLevel)level;
            if (--this.remainingTicks <= 0) {
                LOGGER.info("[Spatial Audio Sequence] Entity {} finished idle-looking", (Object)this.entity.getUUID());
                return false;
            }
            this.entity.setSprinting(false);
            this.entity.getMimicPathController().setCommand(MimicPathCommand.stop());
            this.entity.getNavigation().stop();
            if (this.target == null || --this.lookTicks <= 0) {
                this.selectLook(level2);
            }
            this.turnToward(this.target);
            return true;
        }

        public void clear() {
            this.lookTicks = 0;
            this.remainingTicks = 0;
            this.target = null;
        }

        private void selectLook(ServerLevel level) {
            Vec3 eye = this.entity.getEyePosition();
            boolean atOrBelow = this.entity.getRandom().nextDouble() < 0.7;
            for (int attempt = 0; attempt < 32; ++attempt) {
                int z;
                int x = this.random(-10, 10);
                if (x * x + (z = this.random(-10, 10)) * z > 100) continue;
                int y = atOrBelow ? this.random(-6, 0) : this.random(1, 8);
                Vec3 candidate = eye.add((double)x, (double)y, (double)z);
                this.target = this.constrainPitch(eye, candidate);
                this.lookTicks = this.random(60, 300);
                return;
            }
            this.target = eye.add(Vec3.directionFromRotation((float)this.entity.getXRot(), (float)this.entity.yHeadRot).scale(6.0));
            this.lookTicks = 60;
        }

        private Vec3 constrainPitch(Vec3 eye, Vec3 point) {
            double dx = point.x - eye.x;
            double dy = point.y - eye.y;
            double dz = point.z - eye.z;
            double horizontal = Math.sqrt(dx * dx + dz * dz);
            double maxAngle = MimicSetupStore.getSpawnMode().usesJimsMine() ? 5.0 : 80.0;
            double minDy = -Math.tan(Math.toRadians(maxAngle)) * horizontal;
            return dy < minDy ? new Vec3(point.x, eye.y + minDy, point.z) : point;
        }

        private void turnToward(Vec3 point) {
            if (point == null) {
                return;
            }
            Vec3 eye = this.entity.getEyePosition();
            double dx = point.x - eye.x;
            double dy = point.y - eye.y;
            double dz = point.z - eye.z;
            double h = Math.sqrt(dx * dx + dz * dz);
            float yaw = (float)(Mth.atan2((double)dz, (double)dx) * 57.29577951308232) - 90.0f;
            yaw = this.entity.yBodyRot + Mth.clamp((float)Mth.wrapDegrees((float)(yaw - this.entity.yBodyRot)), (float)-75.0f, (float)75.0f);
            float wantedPitch = (float)(-Mth.atan2((double)dy, (double)h) * 57.29577951308232);
            this.controlledYaw = Mth.approachDegrees((float)this.controlledYaw, (float)yaw, (float)Math.max(3.0f, 1.4f + this.entity.getRandom().nextFloat() * 4.1f));
            this.controlledPitch = Mth.approachDegrees((float)this.controlledPitch, (float)wantedPitch, (float)Math.max(2.5f, 1.0f + this.entity.getRandom().nextFloat() * 4.5f));
            this.entity.setYHeadRot(this.controlledYaw);
            this.entity.setXRot(Mth.clamp((float)this.controlledPitch, (float)-80.0f, (float)80.0f));
        }

        private int random(int min, int max) {
            return min + this.entity.getRandom().nextInt(max - min + 1);
        }
    }

    public static final class PLAYER_STARE {
        private static final double MAX_DISTANCE_SQUARED = 900.0;
        private final mimicv3Entity entity;
        private UUID playerUuid;
        private int remainingTicks;

        public PLAYER_STARE(mimicv3Entity entity) {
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
}
