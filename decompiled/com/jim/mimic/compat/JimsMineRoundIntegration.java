/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.server.MinecraftServer
 *  net.neoforged.bus.api.Event
 *  net.neoforged.fml.ModList
 *  net.neoforged.neoforge.common.NeoForge
 */
package com.jim.mimic.compat;

import com.jim.mimic.compat.PlayerKidnapping;
import com.jim.mimic.mimicMod;
import com.jim.mimic.setup.JimsMinePaulasaurusProgressStore;
import com.jim.mimic.setup.JimsMineProgressStore;
import com.jim.mimic.setup.MimicSetupManager;
import java.io.IOException;
import java.lang.reflect.Method;
import net.minecraft.server.MinecraftServer;
import net.neoforged.bus.api.Event;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.common.NeoForge;

public final class JimsMineRoundIntegration {
    private static final String ROUND_EVENT_CLASS = "net.mcreator.jimsmineshaft.api.event.JimsMineRoundStartedEvent";
    private static boolean initialized;

    private JimsMineRoundIntegration() {
    }

    public static synchronized void initialize() {
        if (initialized || !ModList.get().isLoaded("jimsmineshaft")) {
            return;
        }
        mimicMod.LOGGER.info("[MIMIC MOD]: Jims Mine mod detected. Jims Mine mode enabled.");
        try {
            Class<?> loadedClass = Class.forName(ROUND_EVENT_CLASS);
            Class<Event> roundEventClass = loadedClass.asSubclass(Event.class);
            JimsMineRoundIntegration.registerRoundListener(roundEventClass);
            initialized = true;
        }
        catch (ClassCastException | ClassNotFoundException | LinkageError exception) {
            mimicMod.LOGGER.error("[MIMIC MOD]: Jims Mine was detected, but can't register round start: {}", (Object)ROUND_EVENT_CLASS, (Object)exception);
        }
    }

    private static void onEvent(Event event) {
        try {
            Object serverObject = JimsMineRoundIntegration.invokeGetter(event, "getServer");
            if (!(serverObject instanceof MinecraftServer)) {
                mimicMod.LOGGER.error("[MIMIC MOD]: Jims Mine round began, but server was not available; round reset was not run!!");
                return;
            }
            MinecraftServer server = (MinecraftServer)serverObject;
            int deletedFiles = MimicSetupManager.prepareCleanRound(server);
            JimsMineProgressStore.resetForNewRound();
            JimsMinePaulasaurusProgressStore.resetForNewRound();
            PlayerKidnapping.resetForNewRound(server);
            Object player = JimsMineRoundIntegration.invokeGetter(event, "getPlayer");
            Object elevator = JimsMineRoundIntegration.invokeGetter(event, "getElevator");
            mimicMod.LOGGER.info("[MIMIC MOD]: Jims Mine game started! Clean round prepared and {} old file(s) removed. player={}, elevator={}, server={}", (Object)deletedFiles, player, elevator, (Object)server);
        }
        catch (IOException exception) {
            mimicMod.LOGGER.error("[Jims Mine Mode] Could not reset progression; uh mr stark i dont' feel so good", (Throwable)exception);
        }
    }

    private static <T extends Event> void registerRoundListener(Class<T> eventClass) {
        NeoForge.EVENT_BUS.addListener(eventClass, JimsMineRoundIntegration::onEvent);
    }

    private static Object invokeGetter(Event event, String methodName) {
        try {
            Method getter = event.getClass().getMethod(methodName, new Class[0]);
            return getter.invoke((Object)event, new Object[0]);
        }
        catch (ReflectiveOperationException exception) {
            return "unavailable";
        }
    }
}
