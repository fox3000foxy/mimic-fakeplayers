/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.server.level.ServerLevel
 */
package com.jim.mimic.compat;

import net.minecraft.server.level.ServerLevel;

public final class JimsMineSpawnRules {
    private static final int[][] SPAWN_ROLLS = new int[][]{{2352, 2116, 1884, 1648}, {1800, 1600, 1400, 1200}, {1400, 1200, 1000, 800}, {1100, 1000, 800, 700}, {800, 640, 560, 480}, {700, 600, 500, 400}};

    private JimsMineSpawnRules() {
    }

    public static int levelNumber(ServerLevel level) {
        if (!"jimsmineshaft".equals(level.dimension().location().getNamespace())) {
            return 0;
        }
        return switch (level.dimension().location().getPath()) {
            case "level_1_dimension" -> 1;
            case "level_2_dimension" -> 2;
            case "level_3_dimension" -> 3;
            case "level_4_dimension" -> 4;
            case "level_5_dimension" -> 5;
            case "level_6_dimension" -> 6;
            default -> 0;
        };
    }

    public static int spawnRoll(int levelNumber, double levelDurationTick) {
        if (levelNumber < 1 || levelNumber > SPAWN_ROLLS.length) {
            return 0;
        }
        int durationColumn = levelDurationTick < 6000.0 ? 0 : (levelDurationTick < 12000.0 ? 1 : (levelDurationTick < 18000.0 ? 2 : 3));
        return SPAWN_ROLLS[levelNumber - 1][durationColumn];
    }
}
