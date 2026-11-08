/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.network.FriendlyByteBuf
 *  net.minecraft.network.codec.StreamCodec
 *  net.minecraft.network.protocol.common.custom.CustomPacketPayload
 *  net.minecraft.network.protocol.common.custom.CustomPacketPayload$Type
 *  net.minecraft.util.Tuple
 *  net.neoforged.bus.api.IEventBus
 *  net.neoforged.bus.api.SubscribeEvent
 *  net.neoforged.fml.util.thread.SidedThreadGroups
 *  net.neoforged.neoforge.common.NeoForge
 *  net.neoforged.neoforge.event.tick.ServerTickEvent$Post
 *  net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent
 *  net.neoforged.neoforge.network.handling.IPayloadHandler
 *  net.neoforged.neoforge.network.registration.PayloadRegistrar
 *  org.apache.logging.log4j.LogManager
 *  org.apache.logging.log4j.Logger
 */
package com.jim.mimic;

import com.jim.mimic.command.FilmYawLockManager;
import com.jim.mimic.compat.JimsMineRoundIntegration;
import com.jim.mimic.compat.PlayerKidnapping;
import com.jim.mimic.entity.MimicAutospawner;
import com.jim.mimic.entity.PaulasaurusNightSpawner;
import com.jim.mimic.init.mimicModBlockEntities;
import com.jim.mimic.init.mimicModBlocks;
import com.jim.mimic.init.mimicModEntities;
import com.jim.mimic.init.mimicModItems;
import com.jim.mimic.init.mimicModSounds;
import com.jim.mimic.init.mimicModTabs;
import com.jim.mimic.movement.MoveClipRecorder;
import com.jim.mimic.movement.MovementClipStore;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentLinkedQueue;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.util.Tuple;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.util.thread.SidedThreadGroups;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadHandler;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class mimicMod {
    public static final Logger LOGGER = LogManager.getLogger(mimicMod.class);
    public static final String MODID = "mimic";
    private static boolean networkingRegistered = false;
    private static final Map<CustomPacketPayload.Type<?>, NetworkMessage<?>> MESSAGES = new HashMap();
    private static final Collection<Tuple<Runnable, Integer>> workQueue = new ConcurrentLinkedQueue<Tuple<Runnable, Integer>>();

    public mimicMod(IEventBus modEventBus) {
        NeoForge.EVENT_BUS.register((Object)this);
        JimsMineRoundIntegration.initialize();
        MovementClipStore.initializePrerecordedFolders();
        modEventBus.addListener(this::registerNetworking);
        mimicModItems.REGISTRY.register(modEventBus);
        mimicModEntities.REGISTRY.register(modEventBus);
        mimicModSounds.REGISTRY.register(modEventBus);
        mimicModBlocks.REGISTRY.register(modEventBus);
        mimicModBlockEntities.REGISTRY.register(modEventBus);
        mimicModTabs.REGISTRY.register(modEventBus);
    }

    public static <T extends CustomPacketPayload> void addNetworkMessage(CustomPacketPayload.Type<T> id, StreamCodec<? extends FriendlyByteBuf, T> reader, IPayloadHandler<T> handler) {
        if (networkingRegistered) {
            throw new IllegalStateException("Cannot register new network messages after networking has been registered");
        }
        MESSAGES.put(id, new NetworkMessage<T>(reader, handler));
    }

    private void registerNetworking(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar(MODID);
        MESSAGES.forEach((id, networkMessage) -> registrar.playBidirectional(id, networkMessage.reader(), networkMessage.handler()));
        networkingRegistered = true;
    }

    public static void queueServerWork(int tick, Runnable action) {
        if (Thread.currentThread().getThreadGroup() == SidedThreadGroups.SERVER) {
            workQueue.add((Tuple<Runnable, Integer>)new Tuple((Object)action, (Object)tick));
        }
    }

    @SubscribeEvent
    public void tick(ServerTickEvent.Post event) {
        PaulasaurusNightSpawner.tick(event.getServer());
        MimicAutospawner.tick(event.getServer());
        FilmYawLockManager.tick(event.getServer());
        MoveClipRecorder.tick(event.getServer());
        PlayerKidnapping.tick(event.getServer());
        ArrayList actions = new ArrayList();
        workQueue.forEach(work -> {
            work.setB((Object)((Integer)work.getB() - 1));
            if ((Integer)work.getB() == 0) {
                actions.add(work);
            }
        });
        actions.forEach(e -> ((Runnable)e.getA()).run());
        workQueue.removeAll(actions);
    }

    private record NetworkMessage<T extends CustomPacketPayload>(StreamCodec<? extends FriendlyByteBuf, T> reader, IPayloadHandler<T> handler) {
    }
}
