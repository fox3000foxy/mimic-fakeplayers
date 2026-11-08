/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.authlib.GameProfile
 *  com.mojang.authlib.properties.Property
 *  com.mojang.blaze3d.vertex.PoseStack
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.model.EntityModel
 *  net.minecraft.client.model.HierarchicalModel
 *  net.minecraft.client.renderer.MultiBufferSource
 *  net.minecraft.client.renderer.entity.EntityRendererProvider$Context
 *  net.minecraft.client.renderer.entity.MobRenderer
 *  net.minecraft.client.resources.DefaultPlayerSkin
 *  net.minecraft.client.resources.PlayerSkin
 *  net.minecraft.client.resources.PlayerSkin$Model
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.world.entity.LivingEntity
 */
package com.jim.mimic.client.renderer;

import com.jim.mimic.client.model.PlayerDummySlimModel;
import com.jim.mimic.client.model.PlayerDummyWideModel;
import com.jim.mimic.client.renderer.TransformationArmorLayer;
import com.jim.mimic.entity.PlayerDummyWideEntity;
import com.jim.mimic.entity.mimicv3Entity;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;

public class PlayerDummyWideRenderer
extends MobRenderer<PlayerDummyWideEntity, HierarchicalModel<PlayerDummyWideEntity>> {
    private static final ResourceLocation GORT_TEXTURE = ResourceLocation.fromNamespaceAndPath((String)"mimic", (String)"textures/entity/gort.png");
    private static final ResourceLocation ITSJIM2_TEXTURE = ResourceLocation.fromNamespaceAndPath((String)"mimic", (String)"textures/entity/gort_itsjim2.png");
    private final PlayerDummyWideModel wideModel;
    private final PlayerDummySlimModel slimModel;
    private final Map<UUID, PlayerSkin> loadedSkins = new ConcurrentHashMap<UUID, PlayerSkin>();
    private final Set<UUID> requestedSkins = ConcurrentHashMap.newKeySet();

    public PlayerDummyWideRenderer(EntityRendererProvider.Context context) {
        super(context, (EntityModel)new PlayerDummyWideModel(context.bakeLayer(PlayerDummyWideModel.LAYER_LOCATION)), 0.0f);
        this.wideModel = (PlayerDummyWideModel)this.model;
        this.slimModel = new PlayerDummySlimModel(context.bakeLayer(PlayerDummySlimModel.LAYER_LOCATION));
        this.addLayer(new TransformationArmorLayer(this, context));
    }

    public void render(PlayerDummyWideEntity entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        PlayerSkin loadedSkin = entity.getMimickedPlayerUuid() == null ? null : this.loadedSkins.get(entity.getMimickedPlayerUuid());
        boolean isGort = mimicv3Entity.GORT_PROFILE_UUID.equals(entity.getMimickedPlayerUuid());
        boolean isItsjim2 = mimicv3Entity.ITSJIM2_PROFILE_UUID.equals(entity.getMimickedPlayerUuid());
        boolean slim = isItsjim2 || !isGort && (entity.usesSlimModel() || loadedSkin != null && loadedSkin.model() == PlayerSkin.Model.SLIM);
        this.model = slim ? this.slimModel : this.wideModel;
        this.requestSkin(entity);
        super.render((LivingEntity)entity, entityYaw, partialTick, poseStack, buffer, packedLight);
    }

    public ResourceLocation getTextureLocation(PlayerDummyWideEntity entity) {
        this.requestSkin(entity);
        UUID uuid = entity.getMimickedPlayerUuid();
        if (mimicv3Entity.GORT_PROFILE_UUID.equals(uuid)) {
            return GORT_TEXTURE;
        }
        if (mimicv3Entity.ITSJIM2_PROFILE_UUID.equals(uuid)) {
            return ITSJIM2_TEXTURE;
        }
        if (uuid == null) {
            return DefaultPlayerSkin.get((UUID)entity.getUUID()).texture();
        }
        PlayerSkin skin = this.loadedSkins.get(uuid);
        return skin != null ? skin.texture() : DefaultPlayerSkin.get((UUID)uuid).texture();
    }

    private void requestSkin(PlayerDummyWideEntity entity) {
        UUID uuid = entity.getMimickedPlayerUuid();
        String name = entity.getMimickedPlayerName();
        String value = entity.getMimickedTextureValue();
        if (uuid == null || name.isBlank() || value.isBlank() || this.loadedSkins.containsKey(uuid) || !this.requestedSkins.add(uuid)) {
            return;
        }
        GameProfile profile = new GameProfile(uuid, name);
        String signature = entity.getMimickedTextureSignature();
        profile.getProperties().put((Object)"textures", (Object)(signature.isBlank() ? new Property("textures", value) : new Property("textures", value, signature)));
        ((CompletableFuture)Minecraft.getInstance().getSkinManager().getOrLoad(profile).thenAccept(skin -> {
            if (skin != null) {
                this.loadedSkins.put(uuid, (PlayerSkin)skin);
            }
        })).exceptionally(error -> {
            this.requestedSkins.remove(uuid);
            System.err.println("[Spatial Audio Skin] Failed to load transformation dummy skin for " + name);
            return null;
        });
    }

    protected boolean shouldShowName(PlayerDummyWideEntity entity) {
        return entity.hasCustomName() && entity.isCustomNameVisible();
    }
}
