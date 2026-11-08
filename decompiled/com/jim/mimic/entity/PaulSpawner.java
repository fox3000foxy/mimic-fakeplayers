/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.authlib.properties.Property
 *  net.minecraft.core.BlockPos
 *  net.minecraft.core.Vec3i
 *  net.minecraft.resources.ResourceKey
 *  net.minecraft.server.MinecraftServer
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.util.Mth
 *  net.minecraft.util.RandomSource
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.EntityType
 *  net.minecraft.world.entity.EquipmentSlot
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.entity.player.Inventory
 *  net.minecraft.world.item.ItemStack
 *  net.minecraft.world.level.BlockGetter
 *  net.minecraft.world.level.ClipContext
 *  net.minecraft.world.level.ClipContext$Block
 *  net.minecraft.world.level.ClipContext$Fluid
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.level.entity.EntityTypeTest
 *  net.minecraft.world.phys.BlockHitResult
 *  net.minecraft.world.phys.HitResult$Type
 *  net.minecraft.world.phys.Vec3
 *  net.neoforged.bus.api.SubscribeEvent
 *  net.neoforged.fml.common.EventBusSubscriber
 *  net.neoforged.neoforge.event.entity.living.LivingDeathEvent
 *  org.apache.logging.log4j.LogManager
 *  org.apache.logging.log4j.Logger
 */
package com.jim.mimic.entity;

import com.jim.mimic.entity.PaulasaurusEntity;
import com.jim.mimic.entity.mimicv3Entity;
import com.jim.mimic.init.mimicModEntities;
import com.jim.mimic.setup.MimicSetupStore;
import com.mojang.authlib.properties.Property;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.entity.EntityTypeTest;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@EventBusSubscriber(modid="jimsmineshaft")
public final class PaulSpawner {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final int INITIAL_DELAY_TICKS = 300;
    private static final int RETRY_DELAY_TICKS = 20;
    private static final int CANDIDATE_ATTEMPTS = 48;
    private static final double MAX_SPAWN_DISTANCE = 50.0;
    private static final double VIEW_DOT = Math.cos(Math.toRadians(10.0));
    private static final boolean ALLOW_VICTIM_AS_TEST_TARGET = true;
    private static final List<PendingReplacement> PENDING = new ArrayList<PendingReplacement>();

    private PaulSpawner() {
    }

    @SubscribeEvent
    public static void onPlayerKilled(LivingDeathEvent event) {
        ServerPlayer victim;
        block6: {
            block5: {
                LivingEntity livingEntity = event.getEntity();
                if (!(livingEntity instanceof ServerPlayer)) break block5;
                victim = (ServerPlayer)livingEntity;
                if (event.getSource().getEntity() instanceof PaulasaurusEntity && MimicSetupStore.getSpawnMode().usesPaulMode()) break block6;
            }
            return;
        }
        if (PENDING.stream().anyMatch(pending -> pending.victimUuid.equals(victim.getUUID()))) {
            return;
        }
        Inventory inventory = victim.getInventory();
        ArrayList<ItemStack> carrried = new ArrayList<ItemStack>(36);
        for (int slot = 0; slot < 36; ++slot) {
            carrried.add(inventory.getItem(slot).copy());
        }
        Property texture = victim.getGameProfile().getProperties().get((Object)"textures").stream().findFirst().orElse(null);
        String textureValue = texture == null ? "" : texture.value();
        String textureSignature = texture != null && texture.hasSignature() ? texture.signature() : "";
        PENDING.add(new PendingReplacement(victim.getUUID(), victim.getGameProfile().getName(), inventory.selected, carrried, victim.getOffhandItem().copy(), victim.getItemBySlot(EquipmentSlot.HEAD).copy(), victim.getItemBySlot(EquipmentSlot.CHEST).copy(), victim.getItemBySlot(EquipmentSlot.LEGS).copy(), victim.getItemBySlot(EquipmentSlot.FEET).copy(), textureValue, textureSignature, (ResourceKey<Level>)victim.level().dimension(), victim.position(), 300));
        LOGGER.info("[Paulasaurus Replacement] Queued Mimic for {} after 15 seconds at death position {} in {}", (Object)victim.getGameProfile().getName(), (Object)victim.position(), (Object)victim.level().dimension().location());
        PaulSpawner.logSoloTestReminder();
    }

    public static void tick(MinecraftServer server) {
        if (!MimicSetupStore.getSpawnMode().usesPaulMode()) {
            PENDING.clear();
            return;
        }
        Iterator<PendingReplacement> iterator = PENDING.iterator();
        while (iterator.hasNext()) {
            String targetName;
            PendingReplacement pending = iterator.next();
            if (PaulSpawner.hasLivingMimicFor(server, pending.victimUuid)) {
                iterator.remove();
                continue;
            }
            if (--pending.ticksUntilAttempt > 0) continue;
            pending.ticksUntilAttempt = 20;
            ServerLevel deathLevel = server.getLevel(pending.deathDimension);
            if (deathLevel == null) continue;
            ServerPlayer target = server.getPlayerList().getPlayers().stream().filter(player -> player.isAlive() && !player.isSpectator()).filter(player -> player.serverLevel() == deathLevel).filter(player -> true).min(Comparator.comparingDouble(player -> player.position().distanceToSqr(pending.deathPosition))).orElse(null);
            UUID targetUuid = target == null ? pending.victimUuid : target.getUUID();
            String string = targetName = target == null ? pending.victimName : target.getGameProfile().getName();
            if (targetUuid.equals(pending.victimUuid)) {
                PaulSpawner.logSoloTestReminder();
            }
            if (!PaulSpawner.trySpawnNearDeath(pending, deathLevel, targetUuid, targetName)) continue;
            iterator.remove();
        }
    }

    private static boolean trySpawnNearDeath(PendingReplacement pending, ServerLevel level, UUID targetUuid, String targetName) {
        RandomSource random = level.getRandom();
        for (int attempt = 0; attempt < 48; ++attempt) {
            double angle = random.nextDouble() * 6.2831854820251465;
            double distance = attempt == 0 ? 0.0 : Math.sqrt(random.nextDouble()) * 50.0;
            int x = Mth.floor((double)(pending.deathPosition.x + Math.cos(angle) * distance));
            int z = Mth.floor((double)(pending.deathPosition.z + Math.sin(angle) * distance));
            level.getChunk(x >> 4, z >> 4);
            BlockPos feet = PaulSpawner.findSafePosition(level, Mth.floor((double)pending.deathPosition.y), x, z);
            if (feet == null || PaulSpawner.isSeenByAnyPlayer(level, feet)) continue;
            mimicv3Entity mimic = (mimicv3Entity)((EntityType)mimicModEntities.mimicV_3.get()).create((Level)level);
            if (mimic == null) {
                return false;
            }
            mimic.moveTo((double)feet.getX() + 0.5, feet.getY(), (double)feet.getZ() + 0.5, random.nextFloat() * 360.0f, 0.0f);
            if (!level.noCollision((Entity)mimic, mimic.getBoundingBox())) continue;
            PaulSpawner.applyVictimSnapshot(mimic, pending);
            mimic.setMimickedPlayerIdentity(pending.victimUuid, pending.victimName);
            mimic.setMimickedPlayerTexture(pending.textureValue, pending.textureSignature);
            mimic.setTargetPlayerUuid(targetUuid);
            mimic.getPersistentData().putBoolean("MimicPaulasaurusReplacement", true);
            if (level.addFreshEntity((Entity)mimic)) {
                LOGGER.info("[Paulasaurus Replacement] Spawned Mimic {} for {} near death position {} at {}; target={}", (Object)mimic.getUUID(), (Object)pending.victimName, (Object)pending.deathPosition, (Object)feet.toShortString(), (Object)targetName);
                if (targetUuid.equals(pending.victimUuid)) {
                    PaulSpawner.logSoloTestReminder();
                }
                return true;
            }
            return false;
        }
        return false;
    }

    private static void applyVictimSnapshot(mimicv3Entity mimic, PendingReplacement pending) {
        mimic.getSequenceInventory().clearContent();
        for (int slot = 0; slot < pending.carried.size(); ++slot) {
            if (slot == pending.selectedSlot) continue;
            mimic.getSequenceInventory().setItem(slot, pending.carried.get(slot).copy());
        }
        mimic.getSequenceInventory().setChanged();
        mimic.setItemSlot(EquipmentSlot.MAINHAND, pending.carried.get(pending.selectedSlot).copy());
        mimic.setItemSlot(EquipmentSlot.OFFHAND, pending.offhand.copy());
        mimic.setItemSlot(EquipmentSlot.HEAD, pending.head.copy());
        mimic.setItemSlot(EquipmentSlot.CHEST, pending.chest.copy());
        mimic.setItemSlot(EquipmentSlot.LEGS, pending.legs.copy());
        mimic.setItemSlot(EquipmentSlot.FEET, pending.feet.copy());
    }

    private static boolean hasLivingMimicFor(MinecraftServer server, UUID victimUuid) {
        String uuid = victimUuid.toString();
        for (ServerLevel level : server.getAllLevels()) {
            if (level.getEntities(EntityTypeTest.forClass(mimicv3Entity.class), mimic -> mimic.isAlive() && !mimic.isRemoved() && uuid.equals(mimic.getMimickedPlayerUuidString())).isEmpty()) continue;
            return true;
        }
        return false;
    }

    private static BlockPos findSafePosition(ServerLevel level, int centerY, int x, int z) {
        for (int offset = 0; offset <= 24; ++offset) {
            BlockPos below;
            BlockPos above = PaulSpawner.safeFeetAt(level, centerY + offset, x, z);
            if (above != null) {
                return above;
            }
            if (offset <= 0 || (below = PaulSpawner.safeFeetAt(level, centerY - offset, x, z)) == null) continue;
            return below;
        }
        return null;
    }

    private static BlockPos safeFeetAt(ServerLevel level, int y, int x, int z) {
        if (y < level.getMinBuildHeight() + 1 || y > level.getMaxBuildHeight() - 3) {
            return null;
        }
        BlockPos feet = new BlockPos(x, y, z);
        if (level.getBlockState(feet.below()).getCollisionShape((BlockGetter)level, feet.below()).isEmpty()) {
            return null;
        }
        if (!level.getFluidState(feet).isEmpty() || !level.getFluidState(feet.above()).isEmpty()) {
            return null;
        }
        if (!level.getBlockState(feet).getCollisionShape((BlockGetter)level, feet).isEmpty()) {
            return null;
        }
        if (!level.getBlockState(feet.above()).getCollisionShape((BlockGetter)level, feet.above()).isEmpty()) {
            return null;
        }
        return feet;
    }

    private static boolean isSeenByAnyPlayer(ServerLevel level, BlockPos position) {
        Vec3 center = Vec3.atBottomCenterOf((Vec3i)position).add(0.0, 0.9, 0.0);
        for (ServerPlayer observer : level.players()) {
            BlockHitResult hit;
            if (!observer.isAlive() || observer.isSpectator()) continue;
            Vec3 eyes = observer.getEyePosition();
            Vec3 direction = center.subtract(eyes);
            if (direction.lengthSqr() < 1.0E-6) {
                return true;
            }
            if (observer.getLookAngle().normalize().dot(direction.normalize()) < VIEW_DOT || (hit = level.clip(new ClipContext(eyes, center, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, (Entity)observer))).getType() != HitResult.Type.MISS && !(hit.getLocation().distanceToSqr(center) < 0.25)) continue;
            return true;
        }
        return false;
    }

    private static void logSoloTestReminder() {
        LOGGER.warn("[TEST MODE REMINDER] A killed player may currently be selected as their replacement Mimic's target. Remove ALLOW_VICTIM_AS_TEST_TARGET before multiplayer use!");
    }

    private static final class PendingReplacement {
        private final UUID victimUuid;
        private final String victimName;
        private final int selectedSlot;
        private final List<ItemStack> carried;
        private final ItemStack offhand;
        private final ItemStack head;
        private final ItemStack chest;
        private final ItemStack legs;
        private final ItemStack feet;
        private final String textureValue;
        private final String textureSignature;
        private final ResourceKey<Level> deathDimension;
        private final Vec3 deathPosition;
        private int ticksUntilAttempt;

        private PendingReplacement(UUID victimUuid, String victimName, int selectedSlot, List<ItemStack> carried, ItemStack offhand, ItemStack head, ItemStack chest, ItemStack legs, ItemStack feet, String textureValue, String textureSignature, ResourceKey<Level> deathDimension, Vec3 deathPosition, int ticksUntilAttempt) {
            this.victimUuid = victimUuid;
            this.victimName = victimName;
            this.selectedSlot = selectedSlot;
            this.carried = carried;
            this.offhand = offhand;
            this.head = head;
            this.chest = chest;
            this.legs = legs;
            this.feet = feet;
            this.textureValue = textureValue;
            this.textureSignature = textureSignature;
            this.deathDimension = deathDimension;
            this.deathPosition = deathPosition;
            this.ticksUntilAttempt = ticksUntilAttempt;
        }
    }
}
