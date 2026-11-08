/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.core.BlockPos
 *  net.minecraft.core.Position
 *  net.minecraft.core.Vec3i
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.world.level.BlockGetter
 *  net.minecraft.world.level.block.state.BlockState
 *  net.minecraft.world.phys.Vec3
 */
package com.jim.mimic.sequence;

import com.jim.mimic.entity.mimicv3Entity;
import com.jim.mimic.sequence.MimicMovementController;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Position;
import net.minecraft.core.Vec3i;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

static final class MimicMovementController.HallwayScanner {
    private static final int DIRECTIONS = 8;
    private static final int SCAN_DISTANCE = 64;
    private static final double MIN_DISTANCE = 6.0;

    private MimicMovementController.HallwayScanner() {
    }

    public static List<MimicMovementController.HallwayLook> scan(mimicv3Entity entity, ServerLevel level) {
        ArrayList<MimicMovementController.HallwayLook> snapshot = new ArrayList<MimicMovementController.HallwayLook>();
        Vec3 eye = entity.getEyePosition();
        for (int directionIndex = 0; directionIndex < 8; ++directionIndex) {
            Vec3 sample;
            BlockPos samplePos;
            float yaw = (float)directionIndex * 45.0f;
            Vec3 direction = Vec3.directionFromRotation((float)0.0f, (float)yaw);
            Vec3 farthestPoint = eye;
            double farthestDistance = 0.0;
            for (double distance = 0.5; distance <= 64.0 && level.hasChunkAt(samplePos = BlockPos.containing((Position)(sample = eye.add(direction.scale(distance))))); distance += 0.5) {
                BlockState state = level.getBlockState(samplePos);
                if (!state.getCollisionShape((BlockGetter)level, samplePos).isEmpty()) {
                    farthestPoint = Vec3.atCenterOf((Vec3i)samplePos);
                    double dx = farthestPoint.x - eye.x;
                    double dz = farthestPoint.z - eye.z;
                    farthestDistance = Math.sqrt(dx * dx + dz * dz);
                    break;
                }
                farthestPoint = sample;
                farthestDistance = distance;
            }
            if (!(farthestDistance >= 6.0)) continue;
            snapshot.add(new MimicMovementController.HallwayLook(farthestPoint, yaw, farthestDistance, MimicMovementController.HallwayScanner.directionName(directionIndex)));
        }
        return snapshot;
    }

    private static String directionName(int directionIndex) {
        return switch (Math.floorMod(directionIndex, 8)) {
            case 0 -> "south";
            case 1 -> "southwest";
            case 2 -> "west";
            case 3 -> "northwest";
            case 4 -> "north";
            case 5 -> "northeast";
            case 6 -> "east";
            default -> "southeast";
        };
    }
}
