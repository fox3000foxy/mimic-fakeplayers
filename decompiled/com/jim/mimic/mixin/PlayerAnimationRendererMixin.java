/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.vertex.PoseStack
 *  com.mojang.math.Axis
 *  net.minecraft.client.model.PlayerModel
 *  net.minecraft.client.player.AbstractClientPlayer
 *  net.minecraft.client.renderer.entity.EntityRendererProvider$Context
 *  net.minecraft.client.renderer.entity.LivingEntityRenderer
 *  net.minecraft.client.renderer.entity.player.PlayerRenderer
 *  net.minecraft.world.phys.Vec3
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package com.jim.mimic.mixin;

import com.jim.mimic.mimicModPlayerAnimationAPI;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={PlayerRenderer.class})
public abstract class PlayerAnimationRendererMixin
extends LivingEntityRenderer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
    private String master = null;

    public PlayerAnimationRendererMixin(EntityRendererProvider.Context context, PlayerModel<AbstractClientPlayer> entityModel, float f) {
        super(context, entityModel, f);
    }

    @Inject(method={"Lnet/minecraft/client/renderer/entity/player/PlayerRenderer;setupRotations(Lnet/minecraft/client/player/AbstractClientPlayer;Lcom/mojang/blaze3d/vertex/PoseStack;FFFF)V"}, at={@At(value="RETURN")})
    private void setupRotations(AbstractClientPlayer player, PoseStack poseStack, float f, float bodyYaw, float deltaTick, float g, CallbackInfo ci) {
        Vec3 rotation;
        Vec3 position;
        if (this.master == null) {
            if (!mimicModPlayerAnimationAPI.animations.isEmpty()) {
                this.master = "mimic";
            } else {
                return;
            }
        }
        if (!this.master.equals("mimic")) {
            return;
        }
        mimicModPlayerAnimationAPI.PlayerAnimation animation = mimicModPlayerAnimationAPI.active_animations.get(player);
        if (animation == null) {
            return;
        }
        mimicModPlayerAnimationAPI.PlayerBone bone = animation.bones.get("body");
        if (bone == null) {
            return;
        }
        float animationProgress = player.getPersistentData().getFloat("PlayerAnimationProgress");
        Vec3 scale = mimicModPlayerAnimationAPI.PlayerBone.interpolate(bone.scales, animationProgress);
        if (scale != null) {
            poseStack.scale((float)scale.x, (float)scale.y, (float)scale.z);
        }
        if ((position = mimicModPlayerAnimationAPI.PlayerBone.interpolate(bone.positions, animationProgress)) != null) {
            poseStack.translate((float)(-position.x) * 0.0625f, (float)(position.y * 0.0625), (float)position.z * 0.0625f);
        }
        if ((rotation = mimicModPlayerAnimationAPI.PlayerBone.interpolate(bone.rotations, animationProgress)) != null) {
            poseStack.mulPose(Axis.ZP.rotationDegrees((float)rotation.z));
            poseStack.mulPose(Axis.YP.rotationDegrees((float)(-rotation.y)));
            poseStack.mulPose(Axis.XP.rotationDegrees((float)(-rotation.x)));
        }
        if (position != null) {
            poseStack.translate(0.0f, 0.425f, 0.0f);
        }
    }
}
