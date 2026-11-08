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

import com.jim.mimic.client.model.PaulasaurusAnimations;
import com.jim.mimic.entity.PaulasaurusEntity;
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

public class PaulasaurusModel
extends HierarchicalModel<PaulasaurusEntity> {
    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath((String)"mimic", (String)"paulasaurus"), "main");
    private final ModelPart bald;
    private final ModelPart lower_body;
    private final ModelPart left_leg;
    private final ModelPart right_leg;
    private final ModelPart upper_body;
    private final ModelPart left_arm;
    private final ModelPart right_arm;
    private final ModelPart torso;
    private final ModelPart head;
    private final ModelPart neck;
    private final ModelPart face;
    private final ModelPart head_attempt_3;
    private final ModelPart jaw;
    private final ModelPart upper_ribcage;
    private final ModelPart ribcage_right2;
    private final ModelPart ribcage_right;
    private final ModelPart ribcage_left2;
    private final ModelPart ribcage_left;
    private final ModelPart lower_ribcage;
    private final ModelPart ribcage_left3;
    private final ModelPart ribcage_left4;
    private final ModelPart ribcage_right4;
    private final ModelPart ribcage_right3;

    public PaulasaurusModel(ModelPart root) {
        this.bald = root.getChild("bald");
        this.lower_body = this.bald.getChild("lower_body");
        this.left_leg = this.lower_body.getChild("left_leg");
        this.right_leg = this.lower_body.getChild("right_leg");
        this.upper_body = this.bald.getChild("upper_body");
        this.left_arm = this.upper_body.getChild("left_arm");
        this.right_arm = this.upper_body.getChild("right_arm");
        this.torso = this.upper_body.getChild("torso");
        this.head = this.upper_body.getChild("head");
        this.neck = this.head.getChild("neck");
        this.face = this.head.getChild("face");
        this.head_attempt_3 = this.face.getChild("head_attempt_3");
        this.jaw = this.head.getChild("jaw");
        this.upper_ribcage = this.jaw.getChild("upper_ribcage");
        this.ribcage_right2 = this.upper_ribcage.getChild("ribcage_right2");
        this.ribcage_right = this.upper_ribcage.getChild("ribcage_right");
        this.ribcage_left2 = this.upper_ribcage.getChild("ribcage_left2");
        this.ribcage_left = this.upper_ribcage.getChild("ribcage_left");
        this.lower_ribcage = this.jaw.getChild("lower_ribcage");
        this.ribcage_left3 = this.lower_ribcage.getChild("ribcage_left3");
        this.ribcage_left4 = this.lower_ribcage.getChild("ribcage_left4");
        this.ribcage_right4 = this.lower_ribcage.getChild("ribcage_right4");
        this.ribcage_right3 = this.lower_ribcage.getChild("ribcage_right3");
    }

    public ModelPart root() {
        return this.bald;
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();
        PartDefinition bald = partdefinition.addOrReplaceChild("bald", CubeListBuilder.create(), PartPose.offset((float)-5.0f, (float)2.0f, (float)0.0f));
        PartDefinition lower_body = bald.addOrReplaceChild("lower_body", CubeListBuilder.create(), PartPose.offset((float)0.0f, (float)0.0f, (float)0.0f));
        PartDefinition left_leg = lower_body.addOrReplaceChild("left_leg", CubeListBuilder.create(), PartPose.offset((float)3.0f, (float)10.0f, (float)12.0f));
        PartDefinition cube_r1 = left_leg.addOrReplaceChild("cube_r1", CubeListBuilder.create().texOffs(19, 18).addBox(-1.3063f, -2.037f, -1.95f, 1.0f, 6.0f, 0.0f, new CubeDeformation(0.0f)), PartPose.offsetAndRotation((float)0.0f, (float)8.0f, (float)1.0f, (float)-0.0436f, (float)0.0f, (float)0.4363f));
        PartDefinition cube_r2 = left_leg.addOrReplaceChild("cube_r2", CubeListBuilder.create().texOffs(19, 11).addBox(-2.0f, 5.0f, -1.0f, 1.0f, 6.0f, 0.0f, new CubeDeformation(0.0f)), PartPose.offsetAndRotation((float)0.0f, (float)1.0f, (float)0.0f, (float)-0.0873f, (float)0.0f, (float)0.0436f));
        PartDefinition cube_r3 = left_leg.addOrReplaceChild("cube_r3", CubeListBuilder.create().texOffs(21, 37).addBox(-2.0f, 4.0f, -1.0f, 2.0f, 1.0f, 0.0f, new CubeDeformation(0.0f)).texOffs(12, 39).addBox(-1.0f, 2.0f, -1.0f, 1.0f, 2.0f, 0.0f, new CubeDeformation(0.0f)), PartPose.offsetAndRotation((float)0.0f, (float)1.0f, (float)0.0f, (float)-0.0436f, (float)0.0f, (float)0.0436f));
        PartDefinition cube_r4 = left_leg.addOrReplaceChild("cube_r4", CubeListBuilder.create().texOffs(39, 13).addBox(-0.1318f, -1.0408f, -1.0f, 1.0f, 2.0f, 0.0f, new CubeDeformation(0.0f)), PartPose.offsetAndRotation((float)-1.0f, (float)2.0f, (float)0.0f, (float)0.0f, (float)0.0f, (float)-0.5236f));
        PartDefinition cube_r5 = left_leg.addOrReplaceChild("cube_r5", CubeListBuilder.create().texOffs(3, 37).addBox(-2.0f, -1.0f, -1.0f, 1.0f, 3.0f, 0.0f, new CubeDeformation(0.0f)), PartPose.offsetAndRotation((float)0.0f, (float)1.0f, (float)0.0f, (float)0.0f, (float)0.0f, (float)0.0436f));
        PartDefinition right_leg = lower_body.addOrReplaceChild("right_leg", CubeListBuilder.create(), PartPose.offset((float)7.0f, (float)10.0f, (float)12.0f));
        PartDefinition cube_r6 = right_leg.addOrReplaceChild("cube_r6", CubeListBuilder.create().texOffs(15, 37).addBox(0.0f, -1.0f, -1.95f, 1.0f, 3.0f, 0.0f, new CubeDeformation(0.0f)), PartPose.offsetAndRotation((float)1.0f, (float)1.0f, (float)1.0f, (float)0.0f, (float)0.0f, (float)0.48f));
        PartDefinition cube_r7 = right_leg.addOrReplaceChild("cube_r7", CubeListBuilder.create().texOffs(37, 5).addBox(0.0f, -1.0f, -1.0f, 1.0f, 3.0f, 0.0f, new CubeDeformation(0.0f)).texOffs(9, 25).addBox(1.0f, 1.0f, -1.0f, 1.0f, 4.0f, 0.0f, new CubeDeformation(0.0f)), PartPose.offsetAndRotation((float)0.0f, (float)1.0f, (float)0.0f, (float)0.0f, (float)0.0f, (float)-0.0873f));
        PartDefinition cube_r8 = right_leg.addOrReplaceChild("cube_r8", CubeListBuilder.create().texOffs(36, 25).addBox(-0.1246f, -3.0491f, -1.95f, 1.0f, 4.0f, 0.0f, new CubeDeformation(0.0f)), PartPose.offsetAndRotation((float)2.0f, (float)8.0f, (float)1.0f, (float)0.0f, (float)0.0f, (float)0.0436f));
        PartDefinition cube_r9 = right_leg.addOrReplaceChild("cube_r9", CubeListBuilder.create().texOffs(25, 9).addBox(0.0f, 7.0f, -1.0f, 1.0f, 4.0f, 0.0f, new CubeDeformation(0.0f)), PartPose.offsetAndRotation((float)0.0f, (float)1.0f, (float)0.0f, (float)-0.0436f, (float)-0.0019f, (float)-0.1309f));
        PartDefinition upper_body = bald.addOrReplaceChild("upper_body", CubeListBuilder.create(), PartPose.offset((float)5.0f, (float)10.0f, (float)12.0f));
        PartDefinition left_arm = upper_body.addOrReplaceChild("left_arm", CubeListBuilder.create(), PartPose.offset((float)-4.0f, (float)-12.0f, (float)-21.0f));
        PartDefinition cube_r10 = left_arm.addOrReplaceChild("cube_r10", CubeListBuilder.create().texOffs(9, 16).addBox(0.0f, 8.0f, -1.0f, 1.0f, 8.0f, 0.0f, new CubeDeformation(0.0f)), PartPose.offsetAndRotation((float)-2.0731f, (float)8.6482f, (float)0.9332f, (float)0.0436f, (float)0.0f, (float)0.0873f));
        PartDefinition cube_r11 = left_arm.addOrReplaceChild("cube_r11", CubeListBuilder.create().texOffs(22, 11).addBox(0.0f, 8.0f, -1.0f, 1.0f, 6.0f, 0.0f, new CubeDeformation(0.0f)), PartPose.offsetAndRotation((float)-3.0731f, (float)3.6482f, (float)0.9332f, (float)-0.0716f, (float)-1.1324f, (float)-0.006f));
        PartDefinition cube_r12 = left_arm.addOrReplaceChild("cube_r12", CubeListBuilder.create().texOffs(15, 20).addBox(0.0f, 8.0f, -1.0f, 1.0f, 6.0f, 0.0f, new CubeDeformation(0.0f)), PartPose.offsetAndRotation((float)-1.0731f, (float)3.6482f, (float)0.9332f, (float)0.0811f, (float)1.0021f, (float)0.1556f));
        PartDefinition cube_r13 = left_arm.addOrReplaceChild("cube_r13", CubeListBuilder.create().texOffs(16, 11).addBox(0.0f, 1.0f, -1.0f, 1.0f, 8.0f, 0.0f, new CubeDeformation(0.0f)), PartPose.offsetAndRotation((float)-1.0731f, (float)3.6482f, (float)0.9332f, (float)0.0517f, (float)-0.5666f, (float)0.0595f));
        PartDefinition cube_r14 = left_arm.addOrReplaceChild("cube_r14", CubeListBuilder.create().texOffs(25, 4).addBox(0.0f, -1.0f, -1.0f, 1.0f, 4.0f, 0.0f, new CubeDeformation(0.0f)), PartPose.offsetAndRotation((float)-1.0731f, (float)1.6482f, (float)0.9332f, (float)0.0f, (float)0.0f, (float)0.0873f));
        PartDefinition right_arm = upper_body.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(24, 22).addBox(1.0f, 6.0f, -1.0f, 1.0f, 7.0f, 0.0f, new CubeDeformation(0.0f)), PartPose.offsetAndRotation((float)4.0f, (float)-7.0f, (float)-20.0f, (float)0.0f, (float)0.0f, (float)-0.1745f));
        PartDefinition cube_r15 = right_arm.addOrReplaceChild("cube_r15", CubeListBuilder.create().texOffs(12, 16).addBox(0.0f, -1.0f, -1.95f, 1.0f, 7.0f, 0.0f, new CubeDeformation(0.0f)).texOffs(0, 5).addBox(0.0f, -1.0f, -1.95f, 1.0f, 17.0f, 0.0f, new CubeDeformation(0.0f)), PartPose.offsetAndRotation((float)0.0f, (float)0.0f, (float)1.0f, (float)0.0f, (float)0.0f, (float)0.1309f));
        PartDefinition cube_r16 = right_arm.addOrReplaceChild("cube_r16", CubeListBuilder.create().texOffs(0, 38).addBox(0.0f, 13.0f, -1.95f, 1.0f, 3.0f, 0.0f, new CubeDeformation(0.0f)), PartPose.offsetAndRotation((float)0.0f, (float)3.0f, (float)1.0f, (float)0.0f, (float)0.0f, (float)0.1309f));
        PartDefinition cube_r17 = right_arm.addOrReplaceChild("cube_r17", CubeListBuilder.create().texOffs(3, 16).addBox(0.0f, -4.0f, -1.0f, 1.0f, 10.0f, 0.0f, new CubeDeformation(0.0f)), PartPose.offsetAndRotation((float)0.0f, (float)0.0f, (float)0.0f, (float)-0.1309f, (float)0.0f, (float)-0.1309f));
        PartDefinition torso = upper_body.addOrReplaceChild("torso", CubeListBuilder.create().texOffs(3, 5).addBox(-4.0f, -9.0f, -1.0f, 8.0f, 1.0f, 0.0f, new CubeDeformation(0.0f)).texOffs(3, 12).addBox(-3.0f, -1.0f, -1.0f, 6.0f, 1.0f, 0.0f, new CubeDeformation(0.0f)).texOffs(6, 16).addBox(-1.0f, -10.0f, -1.0f, 1.0f, 9.0f, 0.0f, new CubeDeformation(0.0f)), PartPose.offsetAndRotation((float)0.0f, (float)0.0f, (float)1.0f, (float)0.6109f, (float)0.0f, (float)0.0f));
        PartDefinition cube_r18 = torso.addOrReplaceChild("cube_r18", CubeListBuilder.create().texOffs(18, 25).addBox(-1.0f, -4.0f, -1.95f, 1.0f, 4.0f, 0.0f, new CubeDeformation(0.0f)), PartPose.offsetAndRotation((float)-1.0f, (float)-1.0f, (float)1.0f, (float)0.0f, (float)0.0f, (float)0.7854f));
        PartDefinition cube_r19 = torso.addOrReplaceChild("cube_r19", CubeListBuilder.create().texOffs(3, 14).addBox(-3.0f, -1.0f, -1.95f, 6.0f, 1.0f, 0.0f, new CubeDeformation(0.0f)), PartPose.offsetAndRotation((float)0.0f, (float)0.0f, (float)1.0f, (float)0.0f, (float)0.0436f, (float)0.4363f));
        PartDefinition head = upper_body.addOrReplaceChild("head", CubeListBuilder.create(), PartPose.offset((float)0.0f, (float)-9.0f, (float)-12.0f));
        PartDefinition neck = head.addOrReplaceChild("neck", CubeListBuilder.create(), PartPose.offset((float)1.0f, (float)-7.0f, (float)-7.0f));
        PartDefinition cube_r20 = neck.addOrReplaceChild("cube_r20", CubeListBuilder.create().texOffs(39, 16).addBox(-1.0f, 1.0f, -1.15f, 1.0f, 2.0f, 0.0f, new CubeDeformation(0.0f)), PartPose.offsetAndRotation((float)0.0f, (float)0.0f, (float)0.0f, (float)0.0f, (float)0.0f, (float)0.3054f));
        PartDefinition cube_r21 = neck.addOrReplaceChild("cube_r21", CubeListBuilder.create().texOffs(36, 20).addBox(-1.0f, 0.0f, -1.15f, 1.0f, 4.0f, 0.0f, new CubeDeformation(0.0f)), PartPose.offsetAndRotation((float)-1.0f, (float)2.0f, (float)0.0f, (float)0.0f, (float)0.0f, (float)-0.3054f));
        PartDefinition cube_r22 = neck.addOrReplaceChild("cube_r22", CubeListBuilder.create().texOffs(39, 9).addBox(-1.0f, 0.0f, -1.15f, 1.0f, 3.0f, 0.0f, new CubeDeformation(0.0f)), PartPose.offsetAndRotation((float)-1.0f, (float)-2.0f, (float)0.0f, (float)0.0f, (float)0.0f, (float)-0.2182f));
        PartDefinition face = head.addOrReplaceChild("face", CubeListBuilder.create(), PartPose.offset((float)0.0f, (float)0.0f, (float)-11.0f));
        PartDefinition head_attempt_3 = face.addOrReplaceChild("head_attempt_3", CubeListBuilder.create().texOffs(50, 8).addBox(-2.0f, -2.0f, 0.0f, 3.0f, 2.0f, 1.0f, new CubeDeformation(0.0f)).texOffs(48, 7).addBox(-3.0f, -2.0f, 0.0f, 1.0f, 1.0f, 1.0f, new CubeDeformation(0.0f)).texOffs(48, 5).addBox(-4.0f, -5.0f, 0.0f, 5.0f, 3.0f, 1.0f, new CubeDeformation(0.0f)).texOffs(53, 5).addBox(1.0f, -5.0f, 0.0f, 2.0f, 2.0f, 1.0f, new CubeDeformation(0.0f)).texOffs(55, 3).addBox(3.0f, -7.0f, 0.0f, 1.0f, 3.0f, 1.0f, new CubeDeformation(0.0f)).texOffs(48, 2).addBox(-4.0f, -8.0f, 0.0f, 7.0f, 3.0f, 1.0f, new CubeDeformation(0.0f)).texOffs(47, 3).addBox(-5.0f, -7.0f, 0.0f, 1.0f, 2.0f, 1.0f, new CubeDeformation(0.0f)).texOffs(53, 7).addBox(1.0f, -3.0f, 0.0f, 1.0f, 2.0f, 1.0f, new CubeDeformation(0.0f)).texOffs(1, 1).addBox(-2.0f, -5.0f, 0.1f, 2.0f, 2.0f, 1.0f, new CubeDeformation(0.0f)), PartPose.offset((float)0.0f, (float)-9.0f, (float)2.0f));
        PartDefinition cube_r23 = head_attempt_3.addOrReplaceChild("cube_r23", CubeListBuilder.create().texOffs(1, 1).addBox(-1.2f, -1.9f, -1.8f, 2.0f, 2.0f, 1.0f, new CubeDeformation(0.0f)), PartPose.offsetAndRotation((float)-3.0f, (float)-6.0f, (float)2.0f, (float)0.0f, (float)0.0f, (float)-0.6109f));
        PartDefinition cube_r24 = head_attempt_3.addOrReplaceChild("cube_r24", CubeListBuilder.create().texOffs(1, 1).addBox(-1.0f, -2.0f, -1.8f, 2.0f, 2.0f, 1.0f, new CubeDeformation(0.0f)), PartPose.offsetAndRotation((float)-4.0f, (float)-5.0f, (float)2.0f, (float)0.0f, (float)0.0f, (float)-0.1309f));
        PartDefinition cube_r25 = head_attempt_3.addOrReplaceChild("cube_r25", CubeListBuilder.create().texOffs(1, 1).addBox(-1.7f, -2.5f, -1.8f, 2.0f, 2.0f, 1.0f, new CubeDeformation(0.0f)), PartPose.offsetAndRotation((float)2.0f, (float)-5.0f, (float)2.0f, (float)0.0f, (float)0.0f, (float)0.7854f));
        PartDefinition jaw = head.addOrReplaceChild("jaw", CubeListBuilder.create(), PartPose.offsetAndRotation((float)0.0f, (float)1.0f, (float)-2.0f, (float)-1.789f, (float)0.0f, (float)0.0f));
        PartDefinition upper_ribcage = jaw.addOrReplaceChild("upper_ribcage", CubeListBuilder.create(), PartPose.offset((float)-1.0f, (float)-6.267f, (float)-1.5625f));
        PartDefinition ribcage_right2 = upper_ribcage.addOrReplaceChild("ribcage_right2", CubeListBuilder.create().texOffs(18, 30).addBox(4.0f, -4.5f, 0.7f, 1.0f, 4.0f, 0.0f, new CubeDeformation(0.0f)), PartPose.offsetAndRotation((float)0.0f, (float)0.0f, (float)0.0f, (float)-0.3491f, (float)0.0f, (float)1.5708f));
        PartDefinition cube_r26 = ribcage_right2.addOrReplaceChild("cube_r26", CubeListBuilder.create().texOffs(31, 5).addBox(2.4495f, -2.9142f, 0.7f, 1.0f, 4.0f, 0.0f, new CubeDeformation(0.0f)), PartPose.offsetAndRotation((float)3.0f, (float)-1.0f, (float)0.0f, (float)-0.0917f, (float)0.0338f, (float)-0.2597f));
        PartDefinition cube_r27 = ribcage_right2.addOrReplaceChild("cube_r27", CubeListBuilder.create().texOffs(31, 0).addBox(-0.1743f, -3.4924f, 0.7f, 1.0f, 4.0f, 0.0f, new CubeDeformation(0.0f)), PartPose.offsetAndRotation((float)2.0f, (float)-1.0f, (float)0.0f, (float)-0.0025f, (float)-0.0111f, (float)0.2611f));
        PartDefinition cube_r28 = ribcage_right2.addOrReplaceChild("cube_r28", CubeListBuilder.create().texOffs(30, 29).addBox(-2.0f, -3.5f, 0.7f, 1.0f, 4.0f, 0.0f, new CubeDeformation(0.0f)), PartPose.offsetAndRotation((float)2.0f, (float)-1.0f, (float)0.0f, (float)0.2618f, (float)0.0f, (float)0.0f));
        PartDefinition cube_r29 = ribcage_right2.addOrReplaceChild("cube_r29", CubeListBuilder.create().texOffs(30, 24).addBox(-2.6071f, -3.9906f, 0.7f, 1.0f, 4.0f, 0.0f, new CubeDeformation(0.0f)), PartPose.offsetAndRotation((float)2.0f, (float)-1.0f, (float)0.0f, (float)0.1289f, (float)0.0227f, (float)-0.1731f));
        PartDefinition cube_r30 = ribcage_right2.addOrReplaceChild("cube_r30", CubeListBuilder.create().texOffs(30, 19).addBox(-0.6375f, -3.6433f, 0.7f, 1.0f, 4.0f, 0.0f, new CubeDeformation(0.0f)), PartPose.offsetAndRotation((float)2.0f, (float)-1.0f, (float)0.0f, (float)0.1726f, (float)0.0227f, (float)-0.1731f));
        PartDefinition ribcage_right = upper_ribcage.addOrReplaceChild("ribcage_right", CubeListBuilder.create(), PartPose.offsetAndRotation((float)0.0f, (float)7.267f, (float)-0.4375f, (float)-0.3491f, (float)0.0f, (float)1.5708f));
        PartDefinition cube_r31 = ribcage_right.addOrReplaceChild("cube_r31", CubeListBuilder.create().texOffs(15, 27).addBox(2.4495f, -2.9142f, 0.7f, 1.0f, 4.0f, 0.0f, new CubeDeformation(0.0f)), PartPose.offsetAndRotation((float)2.0f, (float)-1.0f, (float)0.0f, (float)0.1265f, (float)0.0338f, (float)-0.2597f));
        PartDefinition cube_r32 = ribcage_right.addOrReplaceChild("cube_r32", CubeListBuilder.create().texOffs(27, 19).addBox(-0.1743f, -3.4924f, 0.7f, 1.0f, 4.0f, 0.0f, new CubeDeformation(0.0f)), PartPose.offsetAndRotation((float)2.0f, (float)-1.0f, (float)0.0f, (float)0.2177f, (float)-0.0114f, (float)0.0865f));
        PartDefinition cube_r33 = ribcage_right.addOrReplaceChild("cube_r33", CubeListBuilder.create().texOffs(21, 27).addBox(-2.0f, -3.5f, 0.7f, 1.0f, 4.0f, 0.0f, new CubeDeformation(0.0f)), PartPose.offsetAndRotation((float)2.0f, (float)-1.0f, (float)0.0f, (float)0.2618f, (float)0.0f, (float)0.0f));
        PartDefinition cube_r34 = ribcage_right.addOrReplaceChild("cube_r34", CubeListBuilder.create().texOffs(24, 27).addBox(-2.6071f, -3.9906f, 0.7f, 1.0f, 4.0f, 0.0f, new CubeDeformation(0.0f)), PartPose.offsetAndRotation((float)2.0f, (float)-1.0f, (float)0.0f, (float)0.1289f, (float)0.0227f, (float)-0.1731f));
        PartDefinition cube_r35 = ribcage_right.addOrReplaceChild("cube_r35", CubeListBuilder.create().texOffs(27, 24).addBox(-0.6375f, -3.6433f, 0.7f, 1.0f, 4.0f, 0.0f, new CubeDeformation(0.0f)), PartPose.offsetAndRotation((float)2.0f, (float)-1.0f, (float)0.0f, (float)0.1726f, (float)0.0227f, (float)-0.1731f));
        PartDefinition cube_r36 = ribcage_right.addOrReplaceChild("cube_r36", CubeListBuilder.create().texOffs(0, 28).addBox(1.0f, -3.5f, 0.7f, 1.0f, 4.0f, 0.0f, new CubeDeformation(0.0f)), PartPose.offsetAndRotation((float)2.0f, (float)-1.0f, (float)0.0f, (float)0.3054f, (float)0.0f, (float)0.0f));
        PartDefinition ribcage_left2 = upper_ribcage.addOrReplaceChild("ribcage_left2", CubeListBuilder.create(), PartPose.offsetAndRotation((float)-4.0f, (float)0.0f, (float)1.0f, (float)0.0f, (float)0.0f, (float)-1.7017f));
        PartDefinition cube_r37 = ribcage_left2.addOrReplaceChild("cube_r37", CubeListBuilder.create().texOffs(30, 14).addBox(0.2633f, -0.3124f, -0.1763f, 1.0f, 4.0f, 0.0f, new CubeDeformation(0.0f)), PartPose.offsetAndRotation((float)-3.0f, (float)1.0f, (float)1.0f, (float)-0.3877f, (float)0.0469f, (float)0.2132f));
        PartDefinition cube_r38 = ribcage_left2.addOrReplaceChild("cube_r38", CubeListBuilder.create().texOffs(9, 30).addBox(-1.6067f, 0.0551f, 0.8f, 1.0f, 4.0f, 0.0f, new CubeDeformation(0.0f)), PartPose.offsetAndRotation((float)-3.0f, (float)1.0f, (float)0.0f, (float)-0.252f, (float)0.0651f, (float)0.2986f));
        PartDefinition cube_r39 = ribcage_left2.addOrReplaceChild("cube_r39", CubeListBuilder.create().texOffs(27, 29).addBox(0.1846f, -2.6547f, -0.1827f, 1.0f, 4.0f, 0.0f, new CubeDeformation(0.0f)), PartPose.offsetAndRotation((float)-7.0f, (float)3.0f, (float)0.0f, (float)-0.3006f, (float)0.0064f, (float)0.1336f));
        PartDefinition cube_r40 = ribcage_left2.addOrReplaceChild("cube_r40", CubeListBuilder.create().texOffs(12, 29).addBox(-0.8609f, -0.378f, 0.8f, 1.0f, 4.0f, 0.0f, new CubeDeformation(0.0f)), PartPose.offsetAndRotation((float)-3.0f, (float)1.0f, (float)0.0f, (float)-0.2164f, (float)0.0283f, (float)0.1278f));
        PartDefinition cube_r41 = ribcage_left2.addOrReplaceChild("cube_r41", CubeListBuilder.create().texOffs(28, 9).addBox(1.0f, -0.5f, 0.8f, 1.0f, 4.0f, 0.0f, new CubeDeformation(0.0f)), PartPose.offsetAndRotation((float)-3.0f, (float)1.0f, (float)0.0f, (float)-0.2182f, (float)0.0f, (float)0.0f));
        PartDefinition cube_r42 = ribcage_left2.addOrReplaceChild("cube_r42", CubeListBuilder.create().texOffs(28, 4).addBox(1.796f, -0.1679f, 0.8f, 1.0f, 4.0f, 0.0f, new CubeDeformation(0.0f)), PartPose.offsetAndRotation((float)-3.0f, (float)1.0f, (float)0.0f, (float)-0.215f, (float)-0.0376f, (float)-0.1705f));
        PartDefinition ribcage_left = upper_ribcage.addOrReplaceChild("ribcage_left", CubeListBuilder.create(), PartPose.offsetAndRotation((float)-4.0f, (float)7.267f, (float)0.5625f, (float)0.0f, (float)0.0f, (float)-1.7017f));
        PartDefinition cube_r43 = ribcage_left.addOrReplaceChild("cube_r43", CubeListBuilder.create().texOffs(3, 27).addBox(0.2633f, -0.3124f, -0.1763f, 1.0f, 4.0f, 0.0f, new CubeDeformation(0.0f)), PartPose.offsetAndRotation((float)-3.0f, (float)1.0f, (float)1.0f, (float)-0.3877f, (float)0.0469f, (float)0.2132f));
        PartDefinition cube_r44 = ribcage_left.addOrReplaceChild("cube_r44", CubeListBuilder.create().texOffs(0, 23).addBox(-1.6067f, 0.0551f, 0.8f, 1.0f, 4.0f, 0.0f, new CubeDeformation(0.0f)), PartPose.offsetAndRotation((float)-3.0f, (float)1.0f, (float)0.0f, (float)-0.252f, (float)0.0651f, (float)0.2986f));
        PartDefinition cube_r45 = ribcage_left.addOrReplaceChild("cube_r45", CubeListBuilder.create().texOffs(12, 24).addBox(-2.389f, 0.5719f, 0.8f, 1.0f, 4.0f, 0.0f, new CubeDeformation(0.0f)), PartPose.offsetAndRotation((float)-3.0f, (float)1.0f, (float)0.0f, (float)-0.202f, (float)0.0829f, (float)0.3843f));
        PartDefinition cube_r46 = ribcage_left.addOrReplaceChild("cube_r46", CubeListBuilder.create().texOffs(36, 30).addBox(-0.8609f, -0.378f, 0.8f, 1.0f, 4.0f, 0.0f, new CubeDeformation(0.0f)), PartPose.offsetAndRotation((float)-3.0f, (float)1.0f, (float)0.0f, (float)-0.2164f, (float)0.0283f, (float)0.1278f));
        PartDefinition cube_r47 = ribcage_left.addOrReplaceChild("cube_r47", CubeListBuilder.create().texOffs(6, 26).addBox(1.0f, -0.5f, 0.8f, 1.0f, 4.0f, 0.0f, new CubeDeformation(0.0f)), PartPose.offsetAndRotation((float)-3.0f, (float)1.0f, (float)0.0f, (float)-0.2182f, (float)0.0f, (float)0.0f));
        PartDefinition cube_r48 = ribcage_left.addOrReplaceChild("cube_r48", CubeListBuilder.create().texOffs(27, 14).addBox(1.796f, -0.1679f, 0.8f, 1.0f, 4.0f, 0.0f, new CubeDeformation(0.0f)), PartPose.offsetAndRotation((float)-3.0f, (float)1.0f, (float)0.0f, (float)-0.215f, (float)-0.0376f, (float)-0.1705f));
        PartDefinition lower_ribcage = jaw.addOrReplaceChild("lower_ribcage", CubeListBuilder.create(), PartPose.offset((float)-1.0f, (float)-6.4834f, (float)-0.5862f));
        PartDefinition ribcage_left3 = lower_ribcage.addOrReplaceChild("ribcage_left3", CubeListBuilder.create(), PartPose.offsetAndRotation((float)-4.0f, (float)7.267f, (float)0.5625f, (float)0.0f, (float)0.0f, (float)-1.7017f));
        PartDefinition cube_r49 = ribcage_left3.addOrReplaceChild("cube_r49", CubeListBuilder.create().texOffs(37, 0).addBox(-0.4175f, -3.3933f, -0.3875f, 1.0f, 4.0f, 0.0f, new CubeDeformation(0.0f)), PartPose.offsetAndRotation((float)-3.0f, (float)4.0f, (float)0.0f, (float)-0.8191f, (float)-0.1132f, (float)0.0646f));
        PartDefinition cube_r50 = ribcage_left3.addOrReplaceChild("cube_r50", CubeListBuilder.create().texOffs(9, 35).addBox(-0.58f, -3.3081f, 0.0032f, 1.0f, 4.0f, 0.0f, new CubeDeformation(0.0f)), PartPose.offsetAndRotation((float)-5.0f, (float)4.0f, (float)0.0f, (float)-0.2926f, (float)0.0778f, (float)0.3405f));
        PartDefinition cube_r51 = ribcage_left3.addOrReplaceChild("cube_r51", CubeListBuilder.create().texOffs(30, 34).addBox(-0.7382f, -3.2821f, 0.1507f, 1.0f, 4.0f, 0.0f, new CubeDeformation(0.0f)), PartPose.offsetAndRotation((float)-6.0f, (float)4.0f, (float)0.0f, (float)-0.1673f, (float)0.056f, (float)0.2559f));
        PartDefinition cube_r52 = ribcage_left3.addOrReplaceChild("cube_r52", CubeListBuilder.create().texOffs(27, 34).addBox(-0.2518f, -3.4124f, 0.1507f, 1.0f, 4.0f, 0.0f, new CubeDeformation(0.0f)), PartPose.offsetAndRotation((float)-4.0f, (float)4.0f, (float)0.0f, (float)-0.218f, (float)0.0094f, (float)0.0426f));
        PartDefinition cube_r53 = ribcage_left3.addOrReplaceChild("cube_r53", CubeListBuilder.create().texOffs(12, 34).addBox(-1.0f, -4.4052f, -0.0658f, 1.0f, 4.0f, 0.0f, new CubeDeformation(0.0f)), PartPose.offsetAndRotation((float)-1.0f, (float)5.0f, (float)0.0f, (float)-0.2182f, (float)0.0f, (float)0.0f));
        PartDefinition cube_r54 = ribcage_left3.addOrReplaceChild("cube_r54", CubeListBuilder.create().texOffs(34, 5).addBox(-0.6499f, -3.5732f, 0.1507f, 1.0f, 4.0f, 0.0f, new CubeDeformation(0.0f)), PartPose.offsetAndRotation((float)0.0f, (float)4.0f, (float)0.0f, (float)-0.2182f, (float)0.0f, (float)0.0f));
        PartDefinition ribcage_left4 = lower_ribcage.addOrReplaceChild("ribcage_left4", CubeListBuilder.create(), PartPose.offsetAndRotation((float)-4.0f, (float)0.0f, (float)1.0f, (float)0.0f, (float)0.0f, (float)-1.7017f));
        PartDefinition cube_r55 = ribcage_left4.addOrReplaceChild("cube_r55", CubeListBuilder.create().texOffs(36, 35).addBox(-1.1356f, -1.9014f, -0.896f, 1.0f, 4.0f, 0.0f, new CubeDeformation(0.0f)), PartPose.offsetAndRotation((float)-2.0f, (float)3.0f, (float)1.0f, (float)-0.475f, (float)0.0469f, (float)0.2132f));
        PartDefinition cube_r56 = ribcage_left4.addOrReplaceChild("cube_r56", CubeListBuilder.create().texOffs(36, 15).addBox(-0.58f, -3.3081f, 0.0032f, 1.0f, 4.0f, 0.0f, new CubeDeformation(0.0f)), PartPose.offsetAndRotation((float)-5.0f, (float)4.0f, (float)0.0f, (float)-0.2582f, (float)0.0321f, (float)0.1718f));
        PartDefinition cube_r57 = ribcage_left4.addOrReplaceChild("cube_r57", CubeListBuilder.create().texOffs(36, 10).addBox(-0.9461f, -3.768f, 0.5115f, 1.0f, 4.0f, 0.0f, new CubeDeformation(0.0f)), PartPose.offsetAndRotation((float)-6.0f, (float)4.0f, (float)-1.0f, (float)-0.3846f, (float)0.045f, (float)0.2587f));
        PartDefinition cube_r58 = ribcage_left4.addOrReplaceChild("cube_r58", CubeListBuilder.create().texOffs(6, 36).addBox(-0.2518f, -3.4124f, 0.1507f, 1.0f, 4.0f, 0.0f, new CubeDeformation(0.0f)), PartPose.offsetAndRotation((float)-4.0f, (float)4.0f, (float)0.0f, (float)-0.215f, (float)0.0376f, (float)0.1705f));
        PartDefinition cube_r59 = ribcage_left4.addOrReplaceChild("cube_r59", CubeListBuilder.create().texOffs(33, 35).addBox(-1.0f, -3.4289f, 0.1507f, 1.0f, 4.0f, 0.0f, new CubeDeformation(0.0f)), PartPose.offsetAndRotation((float)-1.0f, (float)4.0f, (float)0.0f, (float)-0.2164f, (float)0.0283f, (float)0.1278f));
        PartDefinition cube_r60 = ribcage_left4.addOrReplaceChild("cube_r60", CubeListBuilder.create().texOffs(18, 35).addBox(-0.6499f, -3.5732f, 0.1507f, 1.0f, 4.0f, 0.0f, new CubeDeformation(0.0f)), PartPose.offsetAndRotation((float)0.0f, (float)4.0f, (float)0.0f, (float)-0.2132f, (float)0.0469f, (float)0.2132f));
        PartDefinition ribcage_right4 = lower_ribcage.addOrReplaceChild("ribcage_right4", CubeListBuilder.create(), PartPose.offsetAndRotation((float)0.0f, (float)7.267f, (float)-0.4375f, (float)-0.3491f, (float)0.0f, (float)1.5708f));
        PartDefinition cube_r61 = ribcage_right4.addOrReplaceChild("cube_r61", CubeListBuilder.create().texOffs(34, 0).addBox(-0.4483f, -3.6907f, 0.7f, 1.0f, 4.0f, 0.0f, new CubeDeformation(0.0f)), PartPose.offsetAndRotation((float)5.0f, (float)-1.0f, (float)0.0f, (float)0.1304f, (float)-0.0114f, (float)0.0865f));
        PartDefinition cube_r62 = ribcage_right4.addOrReplaceChild("cube_r62", CubeListBuilder.create().texOffs(33, 30).addBox(-0.1857f, -3.7083f, -0.2763f, 1.0f, 4.0f, 0.0f, new CubeDeformation(0.0f)), PartPose.offsetAndRotation((float)2.0f, (float)-1.0f, (float)1.0f, (float)0.1708f, (float)-0.0395f, (float)0.2144f));
        PartDefinition cube_r63 = ribcage_right4.addOrReplaceChild("cube_r63", CubeListBuilder.create().texOffs(33, 25).addBox(-1.0f, -3.7588f, -0.2659f, 1.0f, 4.0f, 0.0f, new CubeDeformation(0.0f)), PartPose.offsetAndRotation((float)1.0f, (float)-1.0f, (float)1.0f, (float)0.3914f, (float)-0.0334f, (float)0.0807f));
        PartDefinition cube_r64 = ribcage_right4.addOrReplaceChild("cube_r64", CubeListBuilder.create().texOffs(33, 20).addBox(-0.6375f, -3.6433f, 0.7f, 1.0f, 4.0f, 0.0f, new CubeDeformation(0.0f)), PartPose.offsetAndRotation((float)0.0f, (float)-1.0f, (float)0.0f, (float)0.0869f, (float)0.0152f, (float)-0.0861f));
        PartDefinition cube_r65 = ribcage_right4.addOrReplaceChild("cube_r65", CubeListBuilder.create().texOffs(33, 15).addBox(-0.6375f, -3.6433f, 0.7f, 1.0f, 4.0f, 0.0f, new CubeDeformation(0.0f)), PartPose.offsetAndRotation((float)2.0f, (float)-1.0f, (float)0.0f, (float)0.0862f, (float)0.0189f, (float)-0.1296f));
        PartDefinition cube_r66 = ribcage_right4.addOrReplaceChild("cube_r66", CubeListBuilder.create().texOffs(33, 10).addBox(-1.0f, -3.8007f, -0.2537f, 1.0f, 4.0f, 0.0f, new CubeDeformation(0.0f)), PartPose.offsetAndRotation((float)4.0f, (float)-1.0f, (float)1.0f, (float)0.0869f, (float)-0.0076f, (float)0.0869f));
        PartDefinition ribcage_right3 = lower_ribcage.addOrReplaceChild("ribcage_right3", CubeListBuilder.create(), PartPose.offsetAndRotation((float)0.0f, (float)0.0f, (float)0.0f, (float)-0.3491f, (float)0.0f, (float)1.5708f));
        PartDefinition cube_r67 = ribcage_right3.addOrReplaceChild("cube_r67", CubeListBuilder.create().texOffs(0, 33).addBox(-0.4145f, -3.5808f, -0.4633f, 1.0f, 4.0f, 0.0f, new CubeDeformation(0.0f)), PartPose.offsetAndRotation((float)6.0f, (float)-1.0f, (float)1.0f, (float)-0.1731f, (float)0.0567f, (float)-0.1307f));
        PartDefinition cube_r68 = ribcage_right3.addOrReplaceChild("cube_r68", CubeListBuilder.create().texOffs(24, 32).addBox(-0.1743f, -3.4924f, 0.7f, 1.0f, 4.0f, 0.0f, new CubeDeformation(0.0f)), PartPose.offsetAndRotation((float)2.0f, (float)-1.0f, (float)0.0f, (float)-0.0884f, (float)-0.0548f, (float)0.134f));
        PartDefinition cube_r69 = ribcage_right3.addOrReplaceChild("cube_r69", CubeListBuilder.create().texOffs(21, 32).addBox(-2.0f, -3.5f, 0.7f, 1.0f, 4.0f, 0.0f, new CubeDeformation(0.0f)), PartPose.offsetAndRotation((float)2.0f, (float)-1.0f, (float)0.0f, (float)0.258f, (float)0.045f, (float)-0.1687f));
        PartDefinition cube_r70 = ribcage_right3.addOrReplaceChild("cube_r70", CubeListBuilder.create().texOffs(15, 32).addBox(-2.6071f, -3.9906f, 0.7f, 1.0f, 4.0f, 0.0f, new CubeDeformation(0.0f)), PartPose.offsetAndRotation((float)2.0f, (float)-1.0f, (float)0.0f, (float)0.0842f, (float)0.0264f, (float)-0.2166f));
        PartDefinition cube_r71 = ribcage_right3.addOrReplaceChild("cube_r71", CubeListBuilder.create().texOffs(3, 32).addBox(-0.6375f, -3.6433f, 0.7f, 1.0f, 4.0f, 0.0f, new CubeDeformation(0.0f)), PartPose.offsetAndRotation((float)2.0f, (float)-1.0f, (float)0.0f, (float)0.0425f, (float)-0.015f, (float)0.0418f));
        PartDefinition cube_r72 = ribcage_right3.addOrReplaceChild("cube_r72", CubeListBuilder.create().texOffs(6, 31).addBox(0.0f, -3.5f, 0.7f, 1.0f, 4.0f, 0.0f, new CubeDeformation(0.0f)), PartPose.offsetAndRotation((float)4.0f, (float)-1.0f, (float)0.0f, (float)-0.1309f, (float)-0.0376f, (float)0.049f));
        return LayerDefinition.create((MeshDefinition)meshdefinition, (int)64, (int)64);
    }

    public void setupAnim(PaulasaurusEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        this.bald.getAllParts().forEach(ModelPart::resetPose);
        this.animate(entity.summonAnimationState, PaulasaurusAnimations.summon2, ageInTicks);
        this.animate(entity.screamAnimationState, PaulasaurusAnimations.scream, ageInTicks);
        if (limbSwingAmount > 0.001f) {
            this.animateWalk(PaulasaurusAnimations.sprint, limbSwing, limbSwingAmount, 1.0f, 2.5f);
        }
        this.animate(entity.duckInAnimationState, PaulasaurusAnimations.duckIn, ageInTicks);
        this.animate(entity.duckAnimationState, PaulasaurusAnimations.duck, ageInTicks);
        this.animate(entity.duckOutAnimationState, PaulasaurusAnimations.duckOut, ageInTicks);
        if (entity.getPhase() != 0) {
            this.head.xRot += headPitch * ((float)Math.PI / 180);
        }
    }

    public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight, int packedOverlay, int color) {
        this.bald.render(poseStack, vertexConsumer, packedLight, packedOverlay, color);
    }
}
