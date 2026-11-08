/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.model.EntityModel
 *  net.minecraft.client.model.PlayerModel
 *  net.minecraft.client.model.geom.ModelLayers
 *  net.minecraft.client.renderer.entity.EntityRendererProvider$Context
 *  net.minecraft.client.renderer.entity.MobRenderer
 *  net.minecraft.resources.ResourceLocation
 */
package com.jim.mimic.client.renderer;

import com.jim.mimic.entity.BasicSteveEntity;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class BasicSteveRenderer
extends MobRenderer<BasicSteveEntity, PlayerModel<BasicSteveEntity>> {
    private static final ResourceLocation STEVE_TEXTURE = ResourceLocation.withDefaultNamespace((String)"textures/entity/player/wide/steve.png");

    public BasicSteveRenderer(EntityRendererProvider.Context context) {
        super(context, (EntityModel)new PlayerModel(context.bakeLayer(ModelLayers.PLAYER), false), 0.5f);
    }

    public ResourceLocation getTextureLocation(BasicSteveEntity entity) {
        return STEVE_TEXTURE;
    }
}
