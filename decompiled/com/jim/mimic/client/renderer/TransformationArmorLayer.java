/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.vertex.PoseStack
 *  net.minecraft.client.model.HierarchicalModel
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
 *  org.joml.Vector3f
 */
package com.jim.mimic.client.renderer;

import com.jim.mimic.client.renderer.PlayerDummyWideRenderer;
import com.jim.mimic.entity.PlayerDummyWideEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.HierarchicalModel;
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
import org.joml.Vector3f;

public final class TransformationArmorLayer
extends RenderLayer<PlayerDummyWideEntity, HierarchicalModel<PlayerDummyWideEntity>> {
    private final HumanoidArmorModel<PlayerDummyWideEntity> pose;
    private final HumanoidArmorLayer<PlayerDummyWideEntity, HumanoidArmorModel<PlayerDummyWideEntity>, HumanoidArmorModel<PlayerDummyWideEntity>> armor;

    public TransformationArmorLayer(final PlayerDummyWideRenderer renderer, EntityRendererProvider.Context context) {
        super((RenderLayerParent)renderer);
        this.pose = new HumanoidArmorModel(context.bakeLayer(ModelLayers.PLAYER_OUTER_ARMOR));
        RenderLayerParent<PlayerDummyWideEntity, HumanoidArmorModel<PlayerDummyWideEntity>> parent = new RenderLayerParent<PlayerDummyWideEntity, HumanoidArmorModel<PlayerDummyWideEntity>>(){

            public HumanoidArmorModel<PlayerDummyWideEntity> getModel() {
                return TransformationArmorLayer.this.pose;
            }

            public ResourceLocation getTextureLocation(PlayerDummyWideEntity entity) {
                return renderer.getTextureLocation(entity);
            }
        };
        this.armor = new HumanoidArmorLayer((RenderLayerParent)parent, (HumanoidModel)new HumanoidArmorModel(context.bakeLayer(ModelLayers.PLAYER_INNER_ARMOR)), (HumanoidModel)new HumanoidArmorModel(context.bakeLayer(ModelLayers.PLAYER_OUTER_ARMOR)), context.getModelManager());
    }

    public void render(PoseStack stack, MultiBufferSource buffer, int light, PlayerDummyWideEntity entity, float limbSwing, float limbSwingAmount, float partialTick, float age, float headYaw, float headPitch) {
        ModelPart root = ((HierarchicalModel)this.getParentModel()).root();
        ((HierarchicalModel)this.getParentModel()).copyPropertiesTo(this.pose);
        this.pose.head.copyFrom(root.getChild("Head"));
        if (root.getChild("Head").hasChild("HatLayer_r1")) {
            this.pose.head.xRot += root.getChild((String)"Head").getChild((String)"HatLayer_r1").xRot;
        }
        this.pose.hat.copyFrom(this.pose.head);
        this.pose.body.copyFrom(root.getChild("Body"));
        Vector3f offset = new Vector3f(0.0f, -12.0f * this.pose.body.yScale, 0.0f).rotateX(this.pose.body.xRot).rotateY(this.pose.body.yRot).rotateZ(this.pose.body.zRot);
        this.pose.body.x += offset.x;
        this.pose.body.y += offset.y;
        this.pose.body.z += offset.z;
        this.pose.rightArm.copyFrom(root.getChild("RightArm"));
        this.pose.leftArm.copyFrom(root.getChild("LeftArm"));
        this.pose.rightLeg.copyFrom(root.getChild("RightLeg"));
        this.pose.leftLeg.copyFrom(root.getChild("LeftLeg"));
        stack.pushPose();
        root.translateAndRotate(stack);
        this.armor.render(stack, buffer, light, (LivingEntity)entity, limbSwing, limbSwingAmount, partialTick, age, headYaw, headPitch);
        stack.popPose();
    }
}
