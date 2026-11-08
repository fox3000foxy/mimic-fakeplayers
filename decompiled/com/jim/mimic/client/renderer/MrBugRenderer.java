/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.vertex.PoseStack
 *  net.minecraft.client.renderer.MultiBufferSource
 *  net.minecraft.client.renderer.entity.EntityRendererProvider$Context
 *  net.minecraft.client.renderer.entity.MobRenderer
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.world.entity.LivingEntity
 */
package com.jim.mimic.client.renderer;

import com.jim.mimic.client.model.MrBugModel;
import com.jim.mimic.entity.MrBugEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;

public class MrBugRenderer
extends MobRenderer<MrBugEntity, MrBugModel<MrBugEntity>> {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath((String)"mimic", (String)"textures/entity/mrbug.png");

    public MrBugRenderer(EntityRendererProvider.Context context) {
        super(context, new MrBugModel(context.bakeLayer(MrBugModel.LAYER_LOCATION)), 0.7f);
    }

    public ResourceLocation getTextureLocation(MrBugEntity entity) {
        return TEXTURE;
    }

    public void render(MrBugEntity entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        if (entity.getPhase() == 0 && !entity.spawnAnimationState.isStarted()) {
            entity.spawnAnimationState.start(entity.tickCount);
        }
        super.render((LivingEntity)entity, entityYaw, partialTick, poseStack, buffer, packedLight);
    }

    protected boolean shouldShowName(MrBugEntity entity) {
        return false;
    }
}
