/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.authlib.GameProfile
 *  com.mojang.authlib.properties.Property
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.model.EntityModel
 *  net.minecraft.client.renderer.entity.EntityRendererProvider$Context
 *  net.minecraft.client.renderer.entity.MobRenderer
 *  net.minecraft.client.renderer.entity.RenderLayerParent
 *  net.minecraft.client.renderer.entity.layers.ItemInHandLayer
 *  net.minecraft.client.renderer.entity.layers.RenderLayer
 *  net.minecraft.client.resources.DefaultPlayerSkin
 *  net.minecraft.client.resources.PlayerSkin
 *  net.minecraft.resources.ResourceLocation
 */
package com.jim.mimic.client.renderer;

import com.jim.mimic.client.model.MrBugPlayerModel;
import com.jim.mimic.client.renderer.MrBugTransformationArmorLayer;
import com.jim.mimic.entity.MrBugPlayerModelEntity;
import com.jim.mimic.entity.mimicv3Entity;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.resources.ResourceLocation;

public class MrBugPlayerModelRenderer
extends MobRenderer<MrBugPlayerModelEntity, MrBugPlayerModel> {
    private static final ResourceLocation GORT_TEXTURE = ResourceLocation.fromNamespaceAndPath((String)"mimic", (String)"textures/entity/gort.png");
    private static final ResourceLocation ITSJIM2_TEXTURE = ResourceLocation.fromNamespaceAndPath((String)"mimic", (String)"textures/entity/gort_itsjim2.png");
    private final Map<UUID, PlayerSkin> loadedSkins = new ConcurrentHashMap<UUID, PlayerSkin>();
    private final Set<UUID> requestedSkins = ConcurrentHashMap.newKeySet();

    public MrBugPlayerModelRenderer(EntityRendererProvider.Context context) {
        super(context, (EntityModel)new MrBugPlayerModel(context.bakeLayer(MrBugPlayerModel.LAYER_LOCATION)), 0.0f);
        this.addLayer(new MrBugTransformationArmorLayer(this, context));
        this.addLayer((RenderLayer)new ItemInHandLayer((RenderLayerParent)this, context.getItemInHandRenderer()));
    }

    public ResourceLocation getTextureLocation(MrBugPlayerModelEntity entity) {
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
        return skin == null ? DefaultPlayerSkin.get((UUID)uuid).texture() : skin.texture();
    }

    private void requestSkin(MrBugPlayerModelEntity entity) {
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
            System.err.println("[Spatial Audio Skin] Failed to load Mrbug transition skin for " + name);
            return null;
        });
    }

    protected boolean shouldShowName(MrBugPlayerModelEntity entity) {
        return false;
    }
}
