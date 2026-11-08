/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.authlib.GameProfile
 *  com.mojang.authlib.properties.Property
 *  com.mojang.blaze3d.vertex.PoseStack
 *  com.mojang.blaze3d.vertex.PoseStack$Pose
 *  com.mojang.blaze3d.vertex.VertexConsumer
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.model.EntityModel
 *  net.minecraft.client.model.HumanoidArmorModel
 *  net.minecraft.client.model.HumanoidModel
 *  net.minecraft.client.model.PlayerModel
 *  net.minecraft.client.model.geom.ModelLayers
 *  net.minecraft.client.renderer.MultiBufferSource
 *  net.minecraft.client.renderer.RenderType
 *  net.minecraft.client.renderer.entity.EntityRendererProvider$Context
 *  net.minecraft.client.renderer.entity.MobRenderer
 *  net.minecraft.client.renderer.entity.RenderLayerParent
 *  net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer
 *  net.minecraft.client.renderer.entity.layers.ItemInHandLayer
 *  net.minecraft.client.renderer.entity.layers.RenderLayer
 *  net.minecraft.client.renderer.texture.OverlayTexture
 *  net.minecraft.client.renderer.texture.TextureAtlasSprite
 *  net.minecraft.client.resources.DefaultPlayerSkin
 *  net.minecraft.client.resources.PlayerSkin
 *  net.minecraft.client.resources.PlayerSkin$Model
 *  net.minecraft.client.resources.SkinManager
 *  net.minecraft.network.chat.FormattedText
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.world.entity.EntityAttachment
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.phys.Vec3
 *  net.neoforged.fml.ModList
 */
package com.jim.mimic.client.renderer;

import com.jim.mimic.client.renderer.HorrorFaceLayer;
import com.jim.mimic.entity.mimicv3Entity;
import com.jim.mimic.network.client.DiskOggPlayer;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HumanoidArmorModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.client.resources.SkinManager;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityAttachment;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.fml.ModList;

public class mimicv3Renderer
extends MobRenderer<mimicv3Entity, PlayerModel<mimicv3Entity>> {
    private static final ResourceLocation GORT_TEXTURE = ResourceLocation.fromNamespaceAndPath((String)"mimic", (String)"textures/entity/gort.png");
    private static final ResourceLocation ITSJIM2_TEXTURE = ResourceLocation.fromNamespaceAndPath((String)"mimic", (String)"textures/entity/gort_itsjim2.png");
    private static final ResourceLocation VOICECHAT_SPEAKER_ICON = ResourceLocation.fromNamespaceAndPath((String)"voicechat", (String)"icons/speaker");
    private static final boolean HAS_SIMPLE_VOICE_CHAT = ModList.get().isLoaded("voicechat");
    private final PlayerModel<mimicv3Entity> wideModel;
    private final PlayerModel<mimicv3Entity> slimModel;
    private final Map<UUID, PlayerSkin> loadedSkins = new ConcurrentHashMap<UUID, PlayerSkin>();
    private final Set<UUID> requestedSkins = ConcurrentHashMap.newKeySet();

    public mimicv3Renderer(EntityRendererProvider.Context context) {
        super(context, (EntityModel)new PlayerModel(context.bakeLayer(ModelLayers.PLAYER), false), 0.5f);
        this.wideModel = (PlayerModel)this.getModel();
        this.slimModel = new PlayerModel(context.bakeLayer(ModelLayers.PLAYER_SLIM), true);
        this.addLayer((RenderLayer)new HumanoidArmorLayer((RenderLayerParent)this, (HumanoidModel)new HumanoidArmorModel(context.bakeLayer(ModelLayers.PLAYER_INNER_ARMOR)), (HumanoidModel)new HumanoidArmorModel(context.bakeLayer(ModelLayers.PLAYER_OUTER_ARMOR)), context.getModelManager()));
        this.addLayer((RenderLayer)new ItemInHandLayer((RenderLayerParent)this, context.getItemInHandRenderer()));
        this.addLayer(new HorrorFaceLayer((RenderLayerParent<mimicv3Entity, PlayerModel<mimicv3Entity>>)this));
    }

    public void render(mimicv3Entity entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        PlayerSkin playerSkin = this.getLoadedSkin(entity);
        boolean useSlimModel = mimicv3Entity.ITSJIM2_PROFILE_UUID.equals(entity.getMimickedPlayerUuid()) || !mimicv3Entity.GORT_PROFILE_UUID.equals(entity.getMimickedPlayerUuid()) && playerSkin != null && playerSkin.model() == PlayerSkin.Model.SLIM;
        this.model = useSlimModel ? this.slimModel : this.wideModel;
        ((PlayerModel)this.model).crouching = entity.isShiftKeyDown();
        this.requestSkinIfNecessary(entity);
        super.render((LivingEntity)entity, entityYaw, partialTick, poseStack, buffer, packedLight);
        this.renderSpeakingIcon(entity, partialTick, poseStack, buffer, packedLight);
    }

    private void renderSpeakingIcon(mimicv3Entity entity, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        Minecraft minecraft = Minecraft.getInstance();
        if (!HAS_SIMPLE_VOICE_CHAT || minecraft.options.hideGui || !DiskOggPlayer.isEntitySpeaking(entity.getId())) {
            return;
        }
        Vec3 nameTagPoint = entity.getAttachments().getNullable(EntityAttachment.NAME_TAG, 0, entity.getViewYRot(partialTick));
        if (nameTagPoint == null) {
            return;
        }
        poseStack.pushPose();
        poseStack.translate(nameTagPoint.x, nameTagPoint.y + 0.5, nameTagPoint.z);
        poseStack.mulPose(minecraft.getEntityRenderDispatcher().cameraOrientation());
        poseStack.scale(0.025f, -0.025f, 0.025f);
        poseStack.translate(0.0, -1.0, 0.0);
        float iconX = (float)minecraft.font.width((FormattedText)entity.getDisplayName()) / 2.0f + 2.0f;
        TextureAtlasSprite sprite = minecraft.getGuiSprites().getSprite(VOICECHAT_SPEAKER_ICON);
        if (entity.isDiscrete()) {
            mimicv3Renderer.drawIcon(buffer.getBuffer(RenderType.text((ResourceLocation)sprite.atlasLocation())), poseStack, sprite, iconX, packedLight, 32);
        } else {
            mimicv3Renderer.drawIcon(buffer.getBuffer(RenderType.text((ResourceLocation)sprite.atlasLocation())), poseStack, sprite, iconX, packedLight, 255);
            mimicv3Renderer.drawIcon(buffer.getBuffer(RenderType.textSeeThrough((ResourceLocation)sprite.atlasLocation())), poseStack, sprite, iconX, packedLight, 32);
        }
        poseStack.popPose();
    }

    private static void drawIcon(VertexConsumer consumer, PoseStack poseStack, TextureAtlasSprite sprite, float x, int light, int alpha) {
        mimicv3Renderer.iconVertex(consumer, poseStack, x, 10.0f, sprite.getU0(), sprite.getV1(), light, alpha);
        mimicv3Renderer.iconVertex(consumer, poseStack, x + 10.0f, 10.0f, sprite.getU1(), sprite.getV1(), light, alpha);
        mimicv3Renderer.iconVertex(consumer, poseStack, x + 10.0f, 0.0f, sprite.getU1(), sprite.getV0(), light, alpha);
        mimicv3Renderer.iconVertex(consumer, poseStack, x, 0.0f, sprite.getU0(), sprite.getV0(), light, alpha);
    }

    private static void iconVertex(VertexConsumer consumer, PoseStack poseStack, float x, float y, float u, float v, int light, int alpha) {
        PoseStack.Pose pose = poseStack.last();
        consumer.addVertex(pose.pose(), x, y, 0.0f).setColor(255, 255, 255, alpha).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose, 0.0f, 0.0f, -1.0f);
    }

    private void requestSkinIfNecessary(mimicv3Entity entity) {
        UUID playerUuid = entity.getMimickedPlayerUuid();
        if (mimicv3Entity.GORT_PROFILE_UUID.equals(playerUuid) || mimicv3Entity.ITSJIM2_PROFILE_UUID.equals(playerUuid)) {
            return;
        }
        String playerName = entity.getMimickedPlayerName();
        if (playerUuid == null || playerName == null || playerName.isBlank()) {
            return;
        }
        if (this.loadedSkins.containsKey(playerUuid)) {
            return;
        }
        if (!this.requestedSkins.add(playerUuid)) {
            return;
        }
        String textureValue = entity.getMimickedTextureValue();
        String textureSignature = entity.getMimickedTextureSignature();
        if (textureValue == null || textureValue.isBlank()) {
            this.requestedSkins.remove(playerUuid);
            return;
        }
        GameProfile profile = new GameProfile(playerUuid, playerName);
        Property textureProperty = textureSignature != null && !textureSignature.isBlank() ? new Property("textures", textureValue, textureSignature) : new Property("textures", textureValue);
        profile.getProperties().put((Object)"textures", (Object)textureProperty);
        SkinManager skinManager = Minecraft.getInstance().getSkinManager();
        ((CompletableFuture)skinManager.getOrLoad(profile).thenAccept(playerSkin -> {
            if (playerSkin == null) {
                return;
            }
            this.loadedSkins.put(playerUuid, (PlayerSkin)playerSkin);
        })).exceptionally(error -> {
            this.requestedSkins.remove(playerUuid);
            System.err.println("[Spatial Audio Skin] Failed to load skin for " + playerName + " (" + String.valueOf(playerUuid) + ")");
            error.printStackTrace();
            return null;
        });
    }

    private PlayerSkin getLoadedSkin(mimicv3Entity entity) {
        UUID playerUuid = entity.getMimickedPlayerUuid();
        if (playerUuid == null) {
            return null;
        }
        return this.loadedSkins.get(playerUuid);
    }

    public ResourceLocation getTextureLocation(mimicv3Entity entity) {
        UUID playerUuid = entity.getMimickedPlayerUuid();
        if (mimicv3Entity.GORT_PROFILE_UUID.equals(playerUuid)) {
            return GORT_TEXTURE;
        }
        if (mimicv3Entity.ITSJIM2_PROFILE_UUID.equals(playerUuid)) {
            return ITSJIM2_TEXTURE;
        }
        if (playerUuid == null) {
            return DefaultPlayerSkin.get((UUID)entity.getUUID()).texture();
        }
        PlayerSkin loadedSkin = this.loadedSkins.get(playerUuid);
        if (loadedSkin != null) {
            return loadedSkin.texture();
        }
        return DefaultPlayerSkin.get((UUID)playerUuid).texture();
    }

    protected void scale(mimicv3Entity entity, PoseStack poseStack, float partialTickTime) {
        poseStack.scale(0.9375f, 0.9375f, 0.9375f);
    }

    protected boolean shouldShowName(mimicv3Entity entity) {
        return entity.hasCustomName() && entity.isCustomNameVisible();
    }
}
