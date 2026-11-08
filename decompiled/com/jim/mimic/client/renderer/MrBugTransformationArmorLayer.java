/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.vertex.PoseStack
 *  net.minecraft.client.model.EntityModel
 *  net.minecraft.client.model.HumanoidArmorModel
 *  net.minecraft.client.model.HumanoidModel
 *  net.minecraft.client.model.geom.ModelLayers
 *  net.minecraft.client.model.geom.ModelPart
 *  net.minecraft.client.renderer.MultiBufferSource
 *  net.minecraft.client.renderer.entity.EntityRendererProvider$Context
 *  net.minecraft.client.renderer.entity.RenderLayerParent
 *  net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer
 *  net.minecraft.client.renderer.entity.layers.RenderLayer
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.world.entity.LivingEntity
 */
package com.jim.mimic.client.renderer;

import com.jim.mimic.client.model.MrBugPlayerModel;
import com.jim.mimic.client.renderer.MrBugPlayerModelRenderer;
import com.jim.mimic.entity.MrBugPlayerModelEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HumanoidArmorModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;

public final class MrBugTransformationArmorLayer
extends RenderLayer<MrBugPlayerModelEntity, MrBugPlayerModel> {
    private final HumanoidArmorModel<MrBugPlayerModelEntity> armorPose;
    private final HumanoidArmorLayer<MrBugPlayerModelEntity, HumanoidArmorModel<MrBugPlayerModelEntity>, HumanoidArmorModel<MrBugPlayerModelEntity>> armor;

    public MrBugTransformationArmorLayer(final MrBugPlayerModelRenderer renderer, EntityRendererProvider.Context context) {
        super((RenderLayerParent)renderer);
        this.armorPose = new HumanoidArmorModel(context.bakeLayer(ModelLayers.PLAYER_OUTER_ARMOR));
        RenderLayerParent<MrBugPlayerModelEntity, HumanoidArmorModel<MrBugPlayerModelEntity>> parent = new RenderLayerParent<MrBugPlayerModelEntity, HumanoidArmorModel<MrBugPlayerModelEntity>>(){

            public HumanoidArmorModel<MrBugPlayerModelEntity> getModel() {
                return MrBugTransformationArmorLayer.this.armorPose;
            }

            public ResourceLocation getTextureLocation(MrBugPlayerModelEntity entity) {
                return renderer.getTextureLocation(entity);
            }
        };
        this.armor = new HumanoidArmorLayer((RenderLayerParent)parent, (HumanoidModel)new HumanoidArmorModel(context.bakeLayer(ModelLayers.PLAYER_INNER_ARMOR)), (HumanoidModel)new HumanoidArmorModel(context.bakeLayer(ModelLayers.PLAYER_OUTER_ARMOR)), context.getModelManager());
    }

    public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, MrBugPlayerModelEntity entity, float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
        ModelPart root = ((MrBugPlayerModel)this.getParentModel()).root();
        ((MrBugPlayerModel)this.getParentModel()).copyPropertiesTo((EntityModel)this.armorPose);
        this.armorPose.head.copyFrom(root.getChild("Head"));
        this.armorPose.hat.copyFrom(this.armorPose.head);
        this.armorPose.body.copyFrom(root.getChild("Body"));
        this.armorPose.rightArm.copyFrom(root.getChild("Right Arm"));
        this.armorPose.leftArm.copyFrom(root.getChild("Left Arm"));
        this.armorPose.rightLeg.copyFrom(root.getChild("Right Leg"));
        this.armorPose.leftLeg.copyFrom(root.getChild("Left Leg"));
        this.armor.render(poseStack, buffer, packedLight, (LivingEntity)entity, limbSwing, limbSwingAmount, partialTick, ageInTicks, netHeadYaw, headPitch);
    }
}
