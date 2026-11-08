/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.renderer.entity.EntityRendererProvider$Context
 *  net.minecraft.client.renderer.entity.MobRenderer
 *  net.minecraft.resources.ResourceLocation
 */
package com.jim.mimic.client.renderer;

import com.jim.mimic.client.model.MrBugModel;
import com.jim.mimic.entity.MrBugTentaclesEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class MrBugTentaclesRenderer
extends MobRenderer<MrBugTentaclesEntity, MrBugModel<MrBugTentaclesEntity>> {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath((String)"mimic", (String)"textures/entity/mrbug.png");

    public MrBugTentaclesRenderer(EntityRendererProvider.Context context) {
        super(context, new MrBugModel(context.bakeLayer(MrBugModel.LAYER_LOCATION)), 0.0f);
    }

    public ResourceLocation getTextureLocation(MrBugTentaclesEntity entity) {
        return TEXTURE;
    }

    protected boolean shouldShowName(MrBugTentaclesEntity entity) {
        return false;
    }
}
