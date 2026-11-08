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
 *  net.minecraft.client.renderer.RenderType
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.world.entity.Mob
 */
package com.jim.mimic.client.model;

import com.jim.mimic.client.model.MrBugAnimations;
import com.jim.mimic.client.model.MrBugTentaclesAnimations;
import com.jim.mimic.entity.MrBugEntity;
import com.jim.mimic.entity.MrBugTentaclesEntity;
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
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Mob;

public class MrBugModel<T extends Mob>
extends HierarchicalModel<T> {
    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath((String)"mimic", (String)"mrbug"), "main");
    private final ModelPart playa;
    private final ModelPart Head;
    private final ModelPart Body;
    private final ModelPart RightArm;
    private final ModelPart midRightArm;
    private final ModelPart mra1;
    private final ModelPart mra2;
    private final ModelPart LeftArm;
    private final ModelPart midFrontLeftLeg;
    private final ModelPart mfll1;
    private final ModelPart mfll2;
    private final ModelPart RightLeg;
    private final ModelPart BackRightLeg;
    private final ModelPart brl1;
    private final ModelPart brl2;
    private final ModelPart LeftLeg;
    private final ModelPart backLeftLeg;
    private final ModelPart bll1;
    private final ModelPart bll2;
    private final ModelPart frontLleg;
    private final ModelPart fll1;
    private final ModelPart fll2;
    private final ModelPart fll3;
    private final ModelPart frontRleg2;
    private final ModelPart frl1;
    private final ModelPart frl2;
    private final ModelPart frl3;

    public MrBugModel(ModelPart root) {
        super(RenderType::entityTranslucent);
        this.playa = root.getChild("playa");
        this.Head = this.playa.getChild("Head");
        this.Body = this.playa.getChild("Body");
        this.RightArm = this.playa.getChild("RightArm");
        this.midRightArm = this.RightArm.getChild("midRightArm");
        this.mra1 = this.midRightArm.getChild("mra1");
        this.mra2 = this.mra1.getChild("mra2");
        this.LeftArm = this.playa.getChild("LeftArm");
        this.midFrontLeftLeg = this.LeftArm.getChild("midFrontLeftLeg");
        this.mfll1 = this.midFrontLeftLeg.getChild("mfll1");
        this.mfll2 = this.mfll1.getChild("mfll2");
        this.RightLeg = this.playa.getChild("RightLeg");
        this.BackRightLeg = this.RightLeg.getChild("BackRightLeg");
        this.brl1 = this.BackRightLeg.getChild("brl1");
        this.brl2 = this.brl1.getChild("brl2");
        this.LeftLeg = this.playa.getChild("LeftLeg");
        this.backLeftLeg = this.LeftLeg.getChild("backLeftLeg");
        this.bll1 = this.backLeftLeg.getChild("bll1");
        this.bll2 = this.bll1.getChild("bll2");
        this.frontLleg = this.playa.getChild("frontLleg");
        this.fll1 = this.frontLleg.getChild("fll1");
        this.fll2 = this.fll1.getChild("fll2");
        this.fll3 = this.fll2.getChild("fll3");
        this.frontRleg2 = this.playa.getChild("frontRleg2");
        this.frl1 = this.frontRleg2.getChild("frl1");
        this.frl2 = this.frl1.getChild("frl2");
        this.frl3 = this.frl2.getChild("frl3");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();
        PartDefinition playa = partdefinition.addOrReplaceChild("playa", CubeListBuilder.create(), PartPose.offsetAndRotation((float)0.0f, (float)3.0f, (float)20.0f, (float)1.5708f, (float)0.0f, (float)0.0f));
        PartDefinition Head = playa.addOrReplaceChild("Head", CubeListBuilder.create().texOffs(0, 29).addBox(-4.0f, -8.0f, -4.0f, 8.0f, 8.0f, 8.0f, new CubeDeformation(0.0f)), PartPose.offsetAndRotation((float)0.0f, (float)-24.0f, (float)0.0f, (float)-1.309f, (float)0.0f, (float)0.0f));
        PartDefinition Body = playa.addOrReplaceChild("Body", CubeListBuilder.create().texOffs(0, 54).addBox(-4.0f, -11.0f, -2.0f, 8.0f, 12.0f, 4.0f, new CubeDeformation(0.0f)), PartPose.offset((float)0.0f, (float)-13.0f, (float)0.0f));
        PartDefinition RightArm = playa.addOrReplaceChild("RightArm", CubeListBuilder.create().texOffs(38, 75).addBox(-3.0f, -2.0f, -2.0f, 4.0f, 6.0f, 4.0f, new CubeDeformation(0.0f)), PartPose.offsetAndRotation((float)-5.0f, (float)-22.0f, (float)0.0f, (float)1.0036f, (float)0.0f, (float)1.3963f));
        PartDefinition midRightArm = RightArm.addOrReplaceChild("midRightArm", CubeListBuilder.create(), PartPose.offsetAndRotation((float)-3.0f, (float)9.0f, (float)-2.0f, (float)-0.9242f, (float)0.7489f, (float)2.458f));
        PartDefinition cube_r1 = midRightArm.addOrReplaceChild("cube_r1", CubeListBuilder.create().texOffs(0, 20).addBox(-4.0f, -5.0f, -3.0f, 16.0f, 5.0f, 4.0f, new CubeDeformation(0.0f)), PartPose.offsetAndRotation((float)0.0f, (float)3.0f, (float)1.0f, (float)0.1563f, (float)0.2664f, (float)-0.4298f));
        PartDefinition mra1 = midRightArm.addOrReplaceChild("mra1", CubeListBuilder.create(), PartPose.offset((float)9.0f, (float)-2.0f, (float)-2.0f));
        PartDefinition cube_r2 = mra1.addOrReplaceChild("cube_r2", CubeListBuilder.create().texOffs(36, 46).addBox(-1.0f, -4.0f, -3.0f, 14.0f, 4.0f, 4.0f, new CubeDeformation(0.0f)), PartPose.offsetAndRotation((float)0.0f, (float)1.0f, (float)1.0f, (float)0.3088f, (float)0.1119f, (float)0.7057f));
        PartDefinition mra2 = mra1.addOrReplaceChild("mra2", CubeListBuilder.create(), PartPose.offset((float)11.0f, (float)10.0f, (float)0.0f));
        PartDefinition cube_r3 = mra2.addOrReplaceChild("cube_r3", CubeListBuilder.create().texOffs(0, 5).addBox(-3.0f, -2.0f, -3.0f, 24.0f, 2.0f, 3.0f, new CubeDeformation(0.0f)), PartPose.offsetAndRotation((float)0.0f, (float)0.0f, (float)0.0f, (float)0.1821f, (float)0.0213f, (float)1.3529f));
        PartDefinition LeftArm = playa.addOrReplaceChild("LeftArm", CubeListBuilder.create().texOffs(22, 75).addBox(-1.0f, -2.0f, -2.0f, 4.0f, 7.0f, 4.0f, new CubeDeformation(0.0f)), PartPose.offsetAndRotation((float)5.0f, (float)-22.0f, (float)0.0f, (float)0.6981f, (float)0.0f, (float)-2.0071f));
        PartDefinition midFrontLeftLeg = LeftArm.addOrReplaceChild("midFrontLeftLeg", CubeListBuilder.create(), PartPose.offsetAndRotation((float)1.0f, (float)9.0f, (float)-1.0f, (float)-1.5824f, (float)0.6501f, (float)2.2379f));
        PartDefinition cube_r4 = midFrontLeftLeg.addOrReplaceChild("cube_r4", CubeListBuilder.create().texOffs(32, 29).addBox(-4.0f, -5.0f, -3.0f, 15.0f, 5.0f, 4.0f, new CubeDeformation(0.0f)), PartPose.offsetAndRotation((float)0.0f, (float)1.0f, (float)2.0f, (float)0.2252f, (float)0.3022f, (float)-0.1449f));
        PartDefinition mfll1 = midFrontLeftLeg.addOrReplaceChild("mfll1", CubeListBuilder.create(), PartPose.offset((float)10.0f, (float)-1.0f, (float)-2.0f));
        PartDefinition cube_r5 = mfll1.addOrReplaceChild("cube_r5", CubeListBuilder.create().texOffs(0, 46).addBox(-1.0f, -4.0f, -3.0f, 14.0f, 4.0f, 4.0f, new CubeDeformation(0.0f)), PartPose.offsetAndRotation((float)-1.0f, (float)0.0f, (float)1.0f, (float)0.3088f, (float)0.1119f, (float)0.7057f));
        PartDefinition mfll2 = mfll1.addOrReplaceChild("mfll2", CubeListBuilder.create(), PartPose.offsetAndRotation((float)10.0f, (float)7.0f, (float)-2.0f, (float)0.2182f, (float)0.0f, (float)0.0f));
        PartDefinition cube_r6 = mfll2.addOrReplaceChild("cube_r6", CubeListBuilder.create().texOffs(0, 0).addBox(-3.0f, -2.0f, -3.0f, 24.0f, 2.0f, 3.0f, new CubeDeformation(0.0f)), PartPose.offsetAndRotation((float)0.0f, (float)2.0f, (float)2.0f, (float)0.1821f, (float)0.0213f, (float)1.3529f));
        PartDefinition RightLeg = playa.addOrReplaceChild("RightLeg", CubeListBuilder.create().texOffs(54, 75).addBox(-2.0f, 0.0f, -2.0f, 4.0f, 6.0f, 4.0f, new CubeDeformation(0.0f)), PartPose.offsetAndRotation((float)-1.9f, (float)-12.0f, (float)0.0f, (float)0.4363f, (float)0.0f, (float)0.9163f));
        PartDefinition BackRightLeg = RightLeg.addOrReplaceChild("BackRightLeg", CubeListBuilder.create(), PartPose.offsetAndRotation((float)-3.1f, (float)9.0f, (float)1.0f, (float)-1.5891f, (float)0.4775f, (float)1.7487f));
        PartDefinition cube_r7 = BackRightLeg.addOrReplaceChild("cube_r7", CubeListBuilder.create().texOffs(50, 10).addBox(-4.0f, -5.0f, -3.0f, 10.0f, 5.0f, 4.0f, new CubeDeformation(0.0f)), PartPose.offsetAndRotation((float)3.0f, (float)3.0f, (float)-2.0f, (float)0.0985f, (float)0.424f, (float)-0.6416f));
        PartDefinition brl1 = BackRightLeg.addOrReplaceChild("brl1", CubeListBuilder.create(), PartPose.offset((float)6.0f, (float)0.0f, (float)-6.0f));
        PartDefinition cube_r8 = brl1.addOrReplaceChild("cube_r8", CubeListBuilder.create().texOffs(32, 38).addBox(-2.0f, -4.0f, -3.0f, 15.0f, 4.0f, 4.0f, new CubeDeformation(0.0f)), PartPose.offsetAndRotation((float)0.0f, (float)-1.0f, (float)1.0f, (float)0.325f, (float)0.0436f, (float)0.9136f));
        PartDefinition brl2 = brl1.addOrReplaceChild("brl2", CubeListBuilder.create(), PartPose.offset((float)8.0f, (float)8.0f, (float)0.0f));
        PartDefinition cube_r9 = brl2.addOrReplaceChild("cube_r9", CubeListBuilder.create().texOffs(0, 15).addBox(0.0f, -2.0f, -3.0f, 21.0f, 2.0f, 3.0f, new CubeDeformation(0.0f)), PartPose.offsetAndRotation((float)0.0f, (float)0.0f, (float)0.0f, (float)0.1821f, (float)0.0213f, (float)1.3529f));
        PartDefinition LeftLeg = playa.addOrReplaceChild("LeftLeg", CubeListBuilder.create().texOffs(70, 77).addBox(-2.0f, 0.0f, -2.0f, 4.0f, 6.0f, 4.0f, new CubeDeformation(0.0f)), PartPose.offsetAndRotation((float)1.9f, (float)-12.0f, (float)0.0f, (float)0.48f, (float)0.0f, (float)-0.829f));
        PartDefinition backLeftLeg = LeftLeg.addOrReplaceChild("backLeftLeg", CubeListBuilder.create(), PartPose.offsetAndRotation((float)-0.9f, (float)9.0f, (float)2.0f, (float)-1.6261f, (float)0.4635f, (float)1.5522f));
        PartDefinition cube_r10 = backLeftLeg.addOrReplaceChild("cube_r10", CubeListBuilder.create().texOffs(54, 0).addBox(-4.0f, -5.0f, -3.0f, 10.0f, 5.0f, 4.0f, new CubeDeformation(0.0f)), PartPose.offsetAndRotation((float)3.0f, (float)3.0f, (float)0.0f, (float)0.0901f, (float)-0.0974f, (float)-0.691f));
        PartDefinition bll1 = backLeftLeg.addOrReplaceChild("bll1", CubeListBuilder.create(), PartPose.offset((float)5.0f, (float)0.0f, (float)0.0f));
        PartDefinition cube_r11 = bll1.addOrReplaceChild("cube_r11", CubeListBuilder.create().texOffs(40, 20).addBox(-2.0f, -4.0f, -3.0f, 15.0f, 4.0f, 4.0f, new CubeDeformation(0.0f)), PartPose.offsetAndRotation((float)1.0f, (float)-1.0f, (float)1.0f, (float)0.3202f, (float)0.0713f, (float)0.8307f));
        PartDefinition bll2 = bll1.addOrReplaceChild("bll2", CubeListBuilder.create(), PartPose.offset((float)10.0f, (float)8.0f, (float)-1.0f));
        PartDefinition cube_r12 = bll2.addOrReplaceChild("cube_r12", CubeListBuilder.create().texOffs(0, 10).addBox(-1.0f, -2.0f, -3.0f, 22.0f, 2.0f, 3.0f, new CubeDeformation(0.0f)), PartPose.offsetAndRotation((float)0.0f, (float)0.0f, (float)1.0f, (float)0.1949f, (float)-0.04f, (float)1.2084f));
        PartDefinition frontLleg = playa.addOrReplaceChild("frontLleg", CubeListBuilder.create(), PartPose.offsetAndRotation((float)0.0f, (float)-29.0f, (float)2.0f, (float)-1.6334f, (float)0.148f, (float)0.1843f));
        PartDefinition cube_r13 = frontLleg.addOrReplaceChild("cube_r13", CubeListBuilder.create().texOffs(70, 28).addBox(-1.984f, 0.5729f, -3.262f, 4.0f, 11.0f, 4.0f, new CubeDeformation(0.0f)), PartPose.offsetAndRotation((float)1.0f, (float)0.0f, (float)1.0f, (float)-1.9945f, (float)-0.2905f, (float)-0.0012f));
        PartDefinition fll1 = frontLleg.addOrReplaceChild("fll1", CubeListBuilder.create(), PartPose.offset((float)3.0f, (float)-5.0f, (float)-8.0f));
        PartDefinition cube_r14 = fll1.addOrReplaceChild("cube_r14", CubeListBuilder.create().texOffs(24, 54).addBox(-0.7211f, 0.8625f, -2.8567f, 4.0f, 16.0f, 5.0f, new CubeDeformation(0.0f)), PartPose.offsetAndRotation((float)0.0f, (float)0.0f, (float)0.0f, (float)-1.1235f, (float)-0.315f, (float)-0.5769f));
        PartDefinition fll2 = fll1.addOrReplaceChild("fll2", CubeListBuilder.create(), PartPose.offset((float)9.0f, (float)3.0f, (float)-13.0f));
        PartDefinition cube_r15 = fll2.addOrReplaceChild("cube_r15", CubeListBuilder.create().texOffs(60, 54).addBox(-1.0831f, -0.8709f, -4.051f, 3.0f, 16.0f, 4.0f, new CubeDeformation(0.0f)), PartPose.offsetAndRotation((float)0.0f, (float)0.0f, (float)0.0f, (float)-0.5741f, (float)-0.1569f, (float)-0.5007f));
        PartDefinition fll3 = fll2.addOrReplaceChild("fll3", CubeListBuilder.create(), PartPose.offset((float)8.0f, (float)9.0f, (float)-9.0f));
        PartDefinition cube_r16 = fll3.addOrReplaceChild("cube_r16", CubeListBuilder.create().texOffs(14, 70).addBox(-1.169f, -0.3935f, -1.4421f, 2.0f, 17.0f, 2.0f, new CubeDeformation(0.0f)), PartPose.offsetAndRotation((float)0.0f, (float)0.0f, (float)0.0f, (float)-0.2164f, (float)-0.0283f, (float)-0.1278f));
        PartDefinition frontRleg2 = playa.addOrReplaceChild("frontRleg2", CubeListBuilder.create(), PartPose.offsetAndRotation((float)-3.0f, (float)-29.0f, (float)2.0f, (float)-1.6353f, (float)0.0563f, (float)-0.5999f));
        PartDefinition cube_r17 = frontRleg2.addOrReplaceChild("cube_r17", CubeListBuilder.create().texOffs(74, 43).addBox(-1.984f, 0.5729f, -3.262f, 4.0f, 11.0f, 4.0f, new CubeDeformation(0.0f)), PartPose.offsetAndRotation((float)1.0f, (float)0.0f, (float)1.0f, (float)-1.9835f, (float)0.1898f, (float)-0.212f));
        PartDefinition frl1 = frontRleg2.addOrReplaceChild("frl1", CubeListBuilder.create(), PartPose.offset((float)-4.0f, (float)-6.0f, (float)-8.0f));
        PartDefinition cube_r18 = frl1.addOrReplaceChild("cube_r18", CubeListBuilder.create().texOffs(42, 54).addBox(-0.7211f, 0.8625f, -2.8567f, 4.0f, 16.0f, 5.0f, new CubeDeformation(0.0f)), PartPose.offsetAndRotation((float)0.0f, (float)0.0f, (float)0.0f, (float)-1.1387f, (float)0.066f, (float)0.289f));
        PartDefinition frl2 = frl1.addOrReplaceChild("frl2", CubeListBuilder.create(), PartPose.offset((float)-3.0f, (float)7.0f, (float)-16.0f));
        PartDefinition cube_r19 = frl2.addOrReplaceChild("cube_r19", CubeListBuilder.create().texOffs(0, 70).addBox(-1.0831f, -0.8709f, -4.051f, 3.0f, 16.0f, 4.0f, new CubeDeformation(0.0f)), PartPose.offsetAndRotation((float)0.0f, (float)1.0f, (float)2.0f, (float)-0.7495f, (float)0.1289f, (float)0.113f));
        PartDefinition frl3 = frl2.addOrReplaceChild("frl3", CubeListBuilder.create(), PartPose.offset((float)-2.0f, (float)11.0f, (float)-10.0f));
        PartDefinition cube_r20 = frl3.addOrReplaceChild("cube_r20", CubeListBuilder.create().texOffs(74, 58).addBox(-1.169f, -0.3935f, -1.4421f, 2.0f, 17.0f, 2.0f, new CubeDeformation(0.0f)), PartPose.offsetAndRotation((float)0.0f, (float)0.0f, (float)0.0f, (float)-0.2164f, (float)-0.0283f, (float)-0.1278f));
        return LayerDefinition.create((MeshDefinition)meshdefinition, (int)128, (int)128);
    }

    public ModelPart root() {
        return this.playa;
    }

    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        this.root().getAllParts().forEach(ModelPart::resetPose);
        if (entity instanceof MrBugTentaclesEntity) {
            MrBugTentaclesEntity tentacles = (MrBugTentaclesEntity)((Object)entity);
            this.animate(tentacles.kidnapSpawnAnimationState, MrBugTentaclesAnimations.kidnapSpawn, ageInTicks);
            return;
        }
        if (entity instanceof MrBugEntity) {
            MrBugEntity mrbug = (MrBugEntity)((Object)entity);
            if (mrbug.canUseWalkAnimation()) {
                this.animateWalk(MrBugAnimations.walk, limbSwing, limbSwingAmount, 1.0f, 2.5f);
            }
            this.animate(mrbug.spawnAnimationState, MrBugAnimations.playerSpawn, ageInTicks);
            this.animate(mrbug.attackAnimationState, MrBugAnimations.attack, ageInTicks);
            this.animate(mrbug.attack2AnimationState, MrBugAnimations.attack2, ageInTicks);
        }
    }

    public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight, int packedOverlay, int color) {
        this.playa.render(poseStack, vertexConsumer, packedLight, packedOverlay, color);
    }
}
