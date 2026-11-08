/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.vertex.DefaultVertexFormat
 *  com.mojang.blaze3d.vertex.PoseStack
 *  com.mojang.blaze3d.vertex.VertexConsumer
 *  com.mojang.blaze3d.vertex.VertexFormat
 *  com.mojang.blaze3d.vertex.VertexFormat$Mode
 *  net.minecraft.client.renderer.MultiBufferSource
 *  net.minecraft.client.renderer.RenderStateShard
 *  net.minecraft.client.renderer.RenderType
 *  net.minecraft.client.renderer.RenderType$CompositeState
 *  net.minecraft.client.renderer.blockentity.BlockEntityRenderer
 *  net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider$Context
 *  net.minecraft.core.Position
 *  net.minecraft.core.Vec3i
 *  net.minecraft.world.level.block.Block
 *  net.minecraft.world.level.block.state.BlockState
 *  net.minecraft.world.phys.Vec3
 *  org.joml.Matrix4f
 */
package com.jim.mimic.client.renderer;

import com.jim.mimic.block.entity.RedGlowBlockEntity;
import com.jim.mimic.init.mimicModBlocks;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Position;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

public class RedGlowBlockEntityRenderer
implements BlockEntityRenderer<RedGlowBlockEntity> {
    private static final RenderType THROUGH_WALL_GLOW = RenderType.create((String)"mimic_colored_glow_through_walls", (VertexFormat)DefaultVertexFormat.POSITION_COLOR, (VertexFormat.Mode)VertexFormat.Mode.QUADS, (int)1536, (boolean)false, (boolean)true, (RenderType.CompositeState)RenderType.CompositeState.builder().setShaderState(RenderStateShard.POSITION_COLOR_SHADER).setTransparencyState(RenderStateShard.TRANSLUCENT_TRANSPARENCY).setDepthTestState(RenderStateShard.NO_DEPTH_TEST).setWriteMaskState(RenderStateShard.COLOR_WRITE).setCullState(RenderStateShard.NO_CULL).createCompositeState(false));

    public RedGlowBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
    }

    public void render(RedGlowBlockEntity blockEntity, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
        float pulse = blockEntity.getLevel() == null ? 0.28f : 0.24f + 0.08f * (float)((Math.sin((double)((float)blockEntity.getLevel().getGameTime() + partialTick) * 0.1) + 1.0) * 0.5);
        float[] color = RedGlowBlockEntityRenderer.getColor(blockEntity);
        VertexConsumer vertices = bufferSource.getBuffer(THROUGH_WALL_GLOW);
        Matrix4f matrix = poseStack.last().pose();
        RedGlowBlockEntityRenderer.addCube(vertices, matrix, -0.01f, 1.01f, color[0], color[1], color[2], pulse);
    }

    private static float[] getColor(RedGlowBlockEntity blockEntity) {
        BlockState state = blockEntity.getBlockState();
        if (state.is((Block)mimicModBlocks.GREEN_GLOW_BLOCK.get())) {
            return new float[]{0.1f, 1.0f, 0.2f};
        }
        if (state.is((Block)mimicModBlocks.BLUE_GLOW_BLOCK.get())) {
            return new float[]{0.05f, 0.35f, 1.0f};
        }
        if (state.is((Block)mimicModBlocks.YELLOW_GLOW_BLOCK.get())) {
            return new float[]{1.0f, 0.9f, 0.05f};
        }
        if (state.is((Block)mimicModBlocks.ORANGE_GLOW_BLOCK.get())) {
            return new float[]{1.0f, 0.35f, 0.02f};
        }
        if (state.is((Block)mimicModBlocks.PURPLE_GLOW_BLOCK.get())) {
            return new float[]{0.55f, 0.08f, 1.0f};
        }
        if (state.is((Block)mimicModBlocks.PINK_GLOW_BLOCK.get())) {
            return new float[]{1.0f, 0.12f, 0.55f};
        }
        return new float[]{1.0f, 0.0f, 0.0f};
    }

    private static void addCube(VertexConsumer out, Matrix4f matrix, float min, float max, float red, float green, float blue, float alpha) {
        RedGlowBlockEntityRenderer.quad(out, matrix, min, min, min, min, max, min, max, max, min, max, min, min, red, green, blue, alpha);
        RedGlowBlockEntityRenderer.quad(out, matrix, max, min, max, max, max, max, min, max, max, min, min, max, red, green, blue, alpha);
        RedGlowBlockEntityRenderer.quad(out, matrix, min, min, max, min, max, max, min, max, min, min, min, min, red, green, blue, alpha);
        RedGlowBlockEntityRenderer.quad(out, matrix, max, min, min, max, max, min, max, max, max, max, min, max, red, green, blue, alpha);
        RedGlowBlockEntityRenderer.quad(out, matrix, min, max, min, min, max, max, max, max, max, max, max, min, red, green, blue, alpha);
        RedGlowBlockEntityRenderer.quad(out, matrix, min, min, max, min, min, min, max, min, min, max, min, max, red, green, blue, alpha);
    }

    private static void quad(VertexConsumer out, Matrix4f matrix, float x1, float y1, float z1, float x2, float y2, float z2, float x3, float y3, float z3, float x4, float y4, float z4, float red, float green, float blue, float alpha) {
        out.addVertex(matrix, x1, y1, z1).setColor(red, green, blue, alpha);
        out.addVertex(matrix, x2, y2, z2).setColor(red, green, blue, alpha);
        out.addVertex(matrix, x3, y3, z3).setColor(red, green, blue, alpha);
        out.addVertex(matrix, x4, y4, z4).setColor(red, green, blue, alpha);
    }

    public boolean shouldRenderOffScreen(RedGlowBlockEntity blockEntity) {
        return true;
    }

    public int getViewDistance() {
        return 256;
    }

    public boolean shouldRender(RedGlowBlockEntity blockEntity, Vec3 cameraPosition) {
        return Vec3.atCenterOf((Vec3i)blockEntity.getBlockPos()).closerThan((Position)cameraPosition, (double)this.getViewDistance());
    }
}
