/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.neoforged.api.distmarker.Dist
 *  net.neoforged.bus.api.SubscribeEvent
 *  net.neoforged.fml.common.EventBusSubscriber
 *  net.neoforged.fml.common.EventBusSubscriber$Bus
 *  net.neoforged.neoforge.client.event.EntityRenderersEvent$RegisterLayerDefinitions
 */
package com.jim.mimic.init;

import com.jim.mimic.client.model.ModelMimicv3;
import com.jim.mimic.client.model.MrBugModel;
import com.jim.mimic.client.model.MrBugPlayerModel;
import com.jim.mimic.client.model.PaulasaurusModel;
import com.jim.mimic.client.model.PlayerDummySlimModel;
import com.jim.mimic.client.model.PlayerDummyWideModel;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

@EventBusSubscriber(bus=EventBusSubscriber.Bus.MOD, value={Dist.CLIENT})
public class mimicModModels {
    @SubscribeEvent
    public static void registerLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(ModelMimicv3.LAYER_LOCATION, ModelMimicv3::createBodyLayer);
        event.registerLayerDefinition(PaulasaurusModel.LAYER_LOCATION, PaulasaurusModel::createBodyLayer);
        event.registerLayerDefinition(PlayerDummyWideModel.LAYER_LOCATION, PlayerDummyWideModel::createBodyLayer);
        event.registerLayerDefinition(PlayerDummySlimModel.LAYER_LOCATION, PlayerDummySlimModel::createBodyLayer);
        event.registerLayerDefinition(MrBugModel.LAYER_LOCATION, MrBugModel::createBodyLayer);
        event.registerLayerDefinition(MrBugPlayerModel.LAYER_LOCATION, MrBugPlayerModel::createBodyLayer);
    }
}
