/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.vertex.PoseStack
 *  net.minecraft.client.model.EntityModel
 *  net.minecraft.client.renderer.MultiBufferSource
 *  net.minecraft.client.renderer.entity.EntityRendererProvider$Context
 *  net.minecraft.client.renderer.entity.MobRenderer
 *  net.minecraft.core.BlockPos
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.world.entity.LivingEntity
 */
package com.jim.mimic.client.renderer;

import com.jim.mimic.client.model.PaulasaurusModel;
import com.jim.mimic.entity.PaulasaurusEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;

public class PaulasaurusRenderer
extends MobRenderer<PaulasaurusEntity, PaulasaurusModel> {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath((String)"mimic", (String)"textures/entity/paulasaurus.png");

    public PaulasaurusRenderer(EntityRendererProvider.Context context) {
        super(context, (EntityModel)new PaulasaurusModel(context.bakeLayer(PaulasaurusModel.LAYER_LOCATION)), 0.0f);
    }

    public ResourceLocation getTextureLocation(PaulasaurusEntity entity) {
        return TEXTURE;
    }

    public void render(PaulasaurusEntity entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        if (!(entity.getPhase() != 0 || entity.tickCount >= 2 && entity.summonAnimationState.isStarted())) {
            return;
        }
        super.render((LivingEntity)entity, entityYaw, partialTick, poseStack, buffer, packedLight);
    }

    protected int getBlockLightLevel(PaulasaurusEntity entity, BlockPos position) {
        return 13;
    }

    protected boolean shouldShowName(PaulasaurusEntity entity) {
        return false;
    }
}
