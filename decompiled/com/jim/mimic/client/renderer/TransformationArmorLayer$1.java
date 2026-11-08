/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.model.HumanoidArmorModel
 *  net.minecraft.client.renderer.entity.RenderLayerParent
 *  net.minecraft.resources.ResourceLocation
 */
package com.jim.mimic.client.renderer;

import com.jim.mimic.client.renderer.PlayerDummyWideRenderer;
import com.jim.mimic.entity.PlayerDummyWideEntity;
import net.minecraft.client.model.HumanoidArmorModel;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.resources.ResourceLocation;

class TransformationArmorLayer.1
implements RenderLayerParent<PlayerDummyWideEntity, HumanoidArmorModel<PlayerDummyWideEntity>> {
    final /* synthetic */ PlayerDummyWideRenderer val$renderer;

    TransformationArmorLayer.1(PlayerDummyWideRenderer playerDummyWideRenderer) {
        this.val$renderer = playerDummyWideRenderer;
    }

    public HumanoidArmorModel<PlayerDummyWideEntity> getModel() {
        return TransformationArmorLayer.this.pose;
    }

    public ResourceLocation getTextureLocation(PlayerDummyWideEntity entity) {
        return this.val$renderer.getTextureLocation(entity);
    }
}
