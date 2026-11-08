/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.world.level.LevelAccessor
 *  net.neoforged.fml.ModList
 */
package com.jim.mimic.compat;

import com.jim.mimic.mimicMod;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.OptionalDouble;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.LevelAccessor;
import net.neoforged.fml.ModList;

public final class JimsMineCompatibility {
    private static final String VARIABLES_CLASS = "net.mcreator.jimsmineshaft.network.JimsmineshaftModVariables$MapVariables";
    private static boolean reflectionAttempted;
    private static boolean failureLogged;
    private static Method getVariables;
    private static Field levelDurationTick;

    private JimsMineCompatibility() {
    }

    public static OptionalDouble getLevelDurationTick(ServerLevel level) {
        if (!ModList.get().isLoaded("jimsmineshaft")) {
            JimsMineCompatibility.logFailureOnce("Jims Mine mode is selected, but da jimsmineshaft mod is not loaded", null);
            return OptionalDouble.empty();
        }
        JimsMineCompatibility.initializeReflection();
        if (getVariables == null || levelDurationTick == null) {
            return OptionalDouble.empty();
        }
        try {
            Object variables = getVariables.invoke(null, level);
            return OptionalDouble.of(levelDurationTick.getDouble(variables));
        }
        catch (ReflectiveOperationException | RuntimeException exception) {
            JimsMineCompatibility.logFailureOnce("Could not read Jims Mine levelDurationTick FAHHHHHH", exception);
            return OptionalDouble.empty();
        }
    }

    private static synchronized void initializeReflection() {
        if (reflectionAttempted) {
            return;
        }
        reflectionAttempted = true;
        try {
            Class<?> mapVariables = Class.forName(VARIABLES_CLASS);
            getVariables = mapVariables.getMethod("get", LevelAccessor.class);
            levelDurationTick = mapVariables.getField("levelDurationTick");
        }
        catch (LinkageError | ReflectiveOperationException exception) {
            getVariables = null;
            levelDurationTick = null;
            JimsMineCompatibility.logFailureOnce("CANNOT GET JIMS MINE VARIABLES ", exception);
        }
    }

    private static void logFailureOnce(String message, Throwable throwable) {
        if (failureLogged) {
            return;
        }
        failureLogged = true;
        if (throwable == null) {
            mimicMod.LOGGER.warn("[Jims Mine Mode] {}", (Object)message);
        } else {
            mimicMod.LOGGER.warn("[Jims Mine Mode] {}", (Object)message, (Object)throwable);
        }
    }
}
