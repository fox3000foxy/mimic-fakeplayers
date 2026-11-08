/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.vertex.PoseStack
 *  com.mojang.blaze3d.vertex.VertexConsumer
 *  net.minecraft.client.model.PlayerModel
 *  net.minecraft.client.renderer.MultiBufferSource
 *  net.minecraft.client.renderer.RenderType
 *  net.minecraft.client.renderer.entity.LivingEntityRenderer
 *  net.minecraft.client.renderer.entity.RenderLayerParent
 *  net.minecraft.client.renderer.entity.layers.RenderLayer
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.world.entity.LivingEntity
 */
package com.jim.mimic.client.renderer;

import com.jim.mimic.entity.mimicv3Entity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;

public class HorrorFaceLayer
extends RenderLayer<mimicv3Entity, PlayerModel<mimicv3Entity>> {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath((String)"mimic", (String)"textures/entities/horror_face.png");

    public HorrorFaceLayer(RenderLayerParent<mimicv3Entity, PlayerModel<mimicv3Entity>> parent) {
        super(parent);
    }

    public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, mimicv3Entity entity, float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch) {
        if (!entity.isHorrorFaceActive() || entity.isInvisible()) {
            return;
        }
        VertexConsumer consumer = buffer.getBuffer(RenderType.entityTranslucent((ResourceLocation)TEXTURE));
        ((PlayerModel)this.getParentModel()).hat.render(poseStack, consumer, packedLight, LivingEntityRenderer.getOverlayCoords((LivingEntity)entity, (float)0.0f));
    }
}
