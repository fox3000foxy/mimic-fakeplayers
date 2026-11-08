/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.vertex.PoseStack
 *  com.mojang.blaze3d.vertex.VertexConsumer
 *  net.minecraft.client.model.HierarchicalModel
 *  net.minecraft.client.model.geom.ModelLayerLocation
 *  net.minecraft.client.model.geom.ModelPart
 *  net.minecraft.client.model.geom.PartPose
 *  net.minecraft.client.model.geom.builders.CubeDeformation
 *  net.minecraft.client.model.geom.builders.CubeListBuilder
 *  net.minecraft.client.model.geom.builders.LayerDefinition
 *  net.minecraft.client.model.geom.builders.MeshDefinition
 *  net.minecraft.client.model.geom.builders.PartDefinition
 *  net.minecraft.resources.ResourceLocation
 */
package com.jim.mimic.client.model;

import com.jim.mimic.client.model.PlayerDummyWideAnimations;
import com.jim.mimic.entity.PlayerDummyWideEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;

public class PlayerDummyWideModel
extends HierarchicalModel<PlayerDummyWideEntity> {
    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath((String)"mimic", (String)"player_dummy_wide"), "main");
    private final ModelPart root;
    private final ModelPart Head;
    private final ModelPart Body;
    private final ModelPart RightArm;
    private final ModelPart LeftArm;
    private final ModelPart RightLeg;
    private final ModelPart LeftLeg;

    public PlayerDummyWideModel(ModelPart root) {
        this.root = root;
        this.Head = root.getChild("Head");
        this.Body = root.getChild("Body");
        this.RightArm = root.getChild("RightArm");
        this.LeftArm = root.getChild("LeftArm");
        this.RightLeg = root.getChild("RightLeg");
        this.LeftLeg = root.getChild("LeftLeg");
    }

    public ModelPart root() {
        return this.root;
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();
        PartDefinition Head = partdefinition.addOrReplaceChild("Head", CubeListBuilder.create(), PartPose.offsetAndRotation((float)0.0f, (float)0.0f, (float)0.0f, (float)-0.9163f, (float)0.0f, (float)0.0f));
        PartDefinition HatLayer_r1 = Head.addOrReplaceChild("HatLayer_r1", CubeListBuilder.create().texOffs(32, 0).addBox(-4.0f, -8.0f, -4.0f, 8.0f, 8.0f, 8.0f, new CubeDeformation(0.5f)).texOffs(0, 0).addBox(-4.0f, -8.0f, -4.0f, 8.0f, 8.0f, 8.0f, new CubeDeformation(0.0f)), PartPose.offsetAndRotation((float)0.0f, (float)0.0f, (float)0.0f, (float)0.9163f, (float)0.0f, (float)0.0f));
        PartDefinition Body = partdefinition.addOrReplaceChild("Body", CubeListBuilder.create().texOffs(16, 16).addBox(-4.0f, -12.0f, -2.0f, 8.0f, 12.0f, 4.0f, new CubeDeformation(0.0f)).texOffs(16, 32).addBox(-4.0f, -12.0f, -2.0f, 8.0f, 12.0f, 4.0f, new CubeDeformation(0.25f)), PartPose.offset((float)0.0f, (float)12.0f, (float)0.0f));
        PartDefinition RightArm = partdefinition.addOrReplaceChild("RightArm", CubeListBuilder.create().texOffs(40, 16).addBox(-3.0f, -2.0f, -2.0f, 4.0f, 12.0f, 4.0f, new CubeDeformation(0.0f)).texOffs(40, 32).addBox(-3.0f, -2.0f, -2.0f, 4.0f, 12.0f, 4.0f, new CubeDeformation(0.25f)), PartPose.offset((float)-5.0f, (float)2.0f, (float)0.0f));
        PartDefinition LeftArm = partdefinition.addOrReplaceChild("LeftArm", CubeListBuilder.create().texOffs(32, 48).addBox(-1.0f, -2.0f, -2.0f, 4.0f, 12.0f, 4.0f, new CubeDeformation(0.0f)).texOffs(48, 48).addBox(-1.0f, -2.0f, -2.0f, 4.0f, 12.0f, 4.0f, new CubeDeformation(0.25f)), PartPose.offset((float)5.0f, (float)2.0f, (float)0.0f));
        PartDefinition RightLeg = partdefinition.addOrReplaceChild("RightLeg", CubeListBuilder.create().texOffs(0, 16).addBox(-2.0f, 0.0f, -2.0f, 4.0f, 12.0f, 4.0f, new CubeDeformation(0.0f)).texOffs(0, 32).addBox(-2.0f, 0.0f, -2.0f, 4.0f, 12.0f, 4.0f, new CubeDeformation(0.25f)), PartPose.offset((float)-1.9f, (float)12.0f, (float)0.0f));
        PartDefinition LeftLeg = partdefinition.addOrReplaceChild("LeftLeg", CubeListBuilder.create().texOffs(16, 48).addBox(-2.0f, 0.0f, -2.0f, 4.0f, 12.0f, 4.0f, new CubeDeformation(0.0f)).texOffs(0, 48).addBox(-2.0f, 0.0f, -2.0f, 4.0f, 12.0f, 4.0f, new CubeDeformation(0.25f)), PartPose.offset((float)1.9f, (float)12.0f, (float)0.0f));
        PartDefinition bald = partdefinition.addOrReplaceChild("bald", CubeListBuilder.create(), PartPose.offset((float)-5.0f, (float)2.0f, (float)0.0f));
        PartDefinition lower_body = bald.addOrReplaceChild("lower_body", CubeListBuilder.create(), PartPose.offset((float)0.0f, (float)0.0f, (float)0.0f));
        PartDefinition left_leg = lower_body.addOrReplaceChild("left_leg", CubeListBuilder.create(), PartPose.offset((float)3.0f, (float)10.0f, (float)12.0f));
        PartDefinition right_leg = lower_body.addOrReplaceChild("right_leg", CubeListBuilder.create(), PartPose.offset((float)7.0f, (float)10.0f, (float)12.0f));
        PartDefinition upper_body = bald.addOrReplaceChild("upper_body", CubeListBuilder.create(), PartPose.offset((float)5.0f, (float)10.0f, (float)12.0f));
        PartDefinition left_arm = upper_body.addOrReplaceChild("left_arm", CubeListBuilder.create(), PartPose.offset((float)-4.0f, (float)-12.0f, (float)-20.0f));
        PartDefinition right_arm = upper_body.addOrReplaceChild("right_arm", CubeListBuilder.create(), PartPose.offsetAndRotation((float)4.0f, (float)-7.0f, (float)-20.0f, (float)0.0f, (float)0.0f, (float)-0.1745f));
        PartDefinition torso = upper_body.addOrReplaceChild("torso", CubeListBuilder.create(), PartPose.offsetAndRotation((float)0.0f, (float)0.0f, (float)1.0f, (float)0.6109f, (float)0.0f, (float)0.0f));
        PartDefinition head2 = upper_body.addOrReplaceChild("head2", CubeListBuilder.create(), PartPose.offset((float)0.0f, (float)-9.0f, (float)-12.0f));
        PartDefinition face = head2.addOrReplaceChild("face", CubeListBuilder.create(), PartPose.offset((float)0.0f, (float)0.0f, (float)-11.0f));
        PartDefinition jaw = head2.addOrReplaceChild("jaw", CubeListBuilder.create(), PartPose.offsetAndRotation((float)0.0f, (float)1.0f, (float)-2.0f, (float)-1.789f, (float)0.0f, (float)0.0f));
        PartDefinition upper_ribcage = jaw.addOrReplaceChild("upper_ribcage", CubeListBuilder.create(), PartPose.offset((float)-1.0f, (float)-6.267f, (float)-1.5625f));
        PartDefinition ribcage_right2 = upper_ribcage.addOrReplaceChild("ribcage_right2", CubeListBuilder.create(), PartPose.offsetAndRotation((float)0.0f, (float)0.0f, (float)0.0f, (float)-0.3491f, (float)0.0f, (float)1.5708f));
        PartDefinition ribcage_right = upper_ribcage.addOrReplaceChild("ribcage_right", CubeListBuilder.create(), PartPose.offsetAndRotation((float)0.0f, (float)7.267f, (float)-0.4375f, (float)-0.3491f, (float)0.0f, (float)1.5708f));
        PartDefinition ribcage_left2 = upper_ribcage.addOrReplaceChild("ribcage_left2", CubeListBuilder.create(), PartPose.offsetAndRotation((float)-4.0f, (float)0.0f, (float)1.0f, (float)0.0f, (float)0.0f, (float)-1.7017f));
        PartDefinition ribcage_left = upper_ribcage.addOrReplaceChild("ribcage_left", CubeListBuilder.create(), PartPose.offsetAndRotation((float)-4.0f, (float)7.267f, (float)0.5625f, (float)0.0f, (float)0.0f, (float)-1.7017f));
        PartDefinition lower_ribcage = jaw.addOrReplaceChild("lower_ribcage", CubeListBuilder.create(), PartPose.offset((float)-1.0f, (float)-6.4834f, (float)-0.5862f));
        PartDefinition ribcage_left3 = lower_ribcage.addOrReplaceChild("ribcage_left3", CubeListBuilder.create(), PartPose.offsetAndRotation((float)-4.0f, (float)7.267f, (float)0.5625f, (float)0.0f, (float)0.0f, (float)-1.7017f));
        PartDefinition ribcage_left4 = lower_ribcage.addOrReplaceChild("ribcage_left4", CubeListBuilder.create(), PartPose.offsetAndRotation((float)-4.0f, (float)0.0f, (float)1.0f, (float)0.0f, (float)0.0f, (float)-1.7017f));
        PartDefinition ribcage_right4 = lower_ribcage.addOrReplaceChild("ribcage_right4", CubeListBuilder.create(), PartPose.offsetAndRotation((float)0.0f, (float)7.267f, (float)-0.4375f, (float)-0.3491f, (float)0.0f, (float)1.5708f));
        PartDefinition ribcage_right3 = lower_ribcage.addOrReplaceChild("ribcage_right3", CubeListBuilder.create(), PartPose.offsetAndRotation((float)0.0f, (float)0.0f, (float)0.0f, (float)-0.3491f, (float)0.0f, (float)1.5708f));
        return LayerDefinition.create((MeshDefinition)meshdefinition, (int)64, (int)64);
    }

    public void setupAnim(PlayerDummyWideEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        this.root.getAllParts().forEach(ModelPart::resetPose);
        if (entity.usesGenericTransformation()) {
            this.animate(entity.genericAnimationState, entity.usesGenericAnimationTwo() ? PlayerDummyWideAnimations.generic2 : PlayerDummyWideAnimations.generic1, ageInTicks);
        } else {
            this.animate(entity.possessedAnimationState, PlayerDummyWideAnimations.posessed2, ageInTicks);
        }
    }

    public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight, int packedOverlay, int color) {
        this.Head.render(poseStack, vertexConsumer, packedLight, packedOverlay, color);
        this.Body.render(poseStack, vertexConsumer, packedLight, packedOverlay, color);
        this.RightArm.render(poseStack, vertexConsumer, packedLight, packedOverlay, color);
        this.LeftArm.render(poseStack, vertexConsumer, packedLight, packedOverlay, color);
        this.RightLeg.render(poseStack, vertexConsumer, packedLight, packedOverlay, color);
        this.LeftLeg.render(poseStack, vertexConsumer, packedLight, packedOverlay, color);
    }
}
