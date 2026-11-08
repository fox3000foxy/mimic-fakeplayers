/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.model.HumanoidArmorModel
 *  net.minecraft.client.renderer.entity.RenderLayerParent
 *  net.minecraft.resources.ResourceLocation
 */
package com.jim.mimic.client.renderer;

import com.jim.mimic.client.renderer.MrBugPlayerModelRenderer;
import com.jim.mimic.entity.MrBugPlayerModelEntity;
import net.minecraft.client.model.HumanoidArmorModel;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.resources.ResourceLocation;

class MrBugTransformationArmorLayer.1
implements RenderLayerParent<MrBugPlayerModelEntity, HumanoidArmorModel<MrBugPlayerModelEntity>> {
    final /* synthetic */ MrBugPlayerModelRenderer val$renderer;

    MrBugTransformationArmorLayer.1(MrBugPlayerModelRenderer mrBugPlayerModelRenderer) {
        this.val$renderer = mrBugPlayerModelRenderer;
    }

    public HumanoidArmorModel<MrBugPlayerModelEntity> getModel() {
        return MrBugTransformationArmorLayer.this.armorPose;
    }

    public ResourceLocation getTextureLocation(MrBugPlayerModelEntity entity) {
        return this.val$renderer.getTextureLocation(entity);
    }
}
