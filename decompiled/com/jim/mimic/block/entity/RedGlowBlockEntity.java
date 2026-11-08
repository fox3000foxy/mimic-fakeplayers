/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.core.BlockPos
 *  net.minecraft.world.level.block.entity.BlockEntity
 *  net.minecraft.world.level.block.entity.BlockEntityType
 *  net.minecraft.world.level.block.state.BlockState
 */
package com.jim.mimic.block.entity;

import com.jim.mimic.init.mimicModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class RedGlowBlockEntity
extends BlockEntity {
    public RedGlowBlockEntity(BlockPos position, BlockState state) {
        super((BlockEntityType)mimicModBlockEntities.RED_GLOW.get(), position, state);
    }
}
