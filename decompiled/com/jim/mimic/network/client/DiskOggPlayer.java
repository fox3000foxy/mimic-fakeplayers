/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.world.entity.Entity
 *  org.lwjgl.openal.AL10
 *  org.lwjgl.stb.STBVorbis
 *  org.lwjgl.system.MemoryStack
 *  org.lwjgl.system.MemoryUtil
 *  org.lwjgl.system.libc.LibCStdlib
 */
package com.jim.mimic.network.client;

import java.nio.Buffer;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.IntBuffer;
import java.nio.ShortBuffer;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import org.lwjgl.openal.AL10;
import org.lwjgl.stb.STBVorbis;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.MemoryUtil;
import org.lwjgl.system.libc.LibCStdlib;

public class DiskOggPlayer {
    private static final Map<Integer, Integer> PLAYING_ENTITY_SOURCES = new ConcurrentHashMap<Integer, Integer>();
    private static final ScheduledExecutorService CLEANUP_TIMER = Executors.newSingleThreadScheduledExecutor(runnable -> {
        Thread thread = new Thread(runnable, "Mimic-Ogg-Cleanup-Timer");
        thread.setDaemon(true);
        return thread;
    });

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static void playOggAt(Path path, double x, double y, double z, int sourceEntityId) {
        if (!Files.exists(path, new LinkOption[0])) {
            System.out.println("[Spatial Audio] OGG file not found: " + String.valueOf(path));
            return;
        }
        try (MemoryStack stack = MemoryStack.stackPush();){
            int format;
            ShortBuffer pcm;
            IntBuffer channelsBuffer = stack.mallocInt(1);
            IntBuffer sampleRateBuffer = stack.mallocInt(1);
            byte[] encodedBytes = Files.readAllBytes(path);
            if (encodedBytes.length < 4 || encodedBytes[0] != 79 || encodedBytes[1] != 103 || encodedBytes[2] != 103 || encodedBytes[3] != 83) {
                System.out.println("[Spatial Audio] Received audio is not an OGG stream: " + String.valueOf(path));
                return;
            }
            ByteBuffer encoded = MemoryUtil.memAlloc((int)encodedBytes.length);
            encoded.put(encodedBytes).flip();
            try {
                pcm = STBVorbis.stb_vorbis_decode_memory((ByteBuffer)encoded, (IntBuffer)channelsBuffer, (IntBuffer)sampleRateBuffer);
            }
            finally {
                MemoryUtil.memFree((Buffer)encoded);
            }
            if (pcm == null) {
                System.out.println("[Spatial Audio] Failed to decode OGG data: " + String.valueOf(path));
                return;
            }
            int channels = channelsBuffer.get(0);
            int sampleRate = sampleRateBuffer.get(0);
            if (pcm.remaining() == 0 || sampleRate < 8000 || sampleRate > 192000) {
                System.out.println("[Spatial Audio] Decoded OGG has invalid PCM metadata: " + String.valueOf(path));
                LibCStdlib.free((ShortBuffer)pcm);
                return;
            }
            if (channels == 1) {
                format = 4353;
            } else if (channels == 2) {
                format = 4355;
            } else {
                System.out.println("[Spatial Audio] Unsupported OGG channel count: " + channels);
                LibCStdlib.free((ShortBuffer)pcm);
                return;
            }
            int buffer = AL10.alGenBuffers();
            int source = AL10.alGenSources();
            try {
                AL10.alBufferData((int)buffer, (int)format, (ShortBuffer)pcm, (int)sampleRate);
            }
            finally {
                LibCStdlib.free((ShortBuffer)pcm);
            }
            DiskOggPlayer.configureAndPlay(source, buffer, x, y, z, sourceEntityId);
        }
        catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static void configureAndPlay(int source, int buffer, double x, double y, double z, int sourceEntityId) {
        AL10.alSourcei((int)source, (int)4105, (int)buffer);
        AL10.alSourcef((int)source, (int)4106, (float)1.0f);
        AL10.alSource3f((int)source, (int)4100, (float)((float)x), (float)((float)y), (float)((float)z));
        AL10.alSourcef((int)source, (int)4128, (float)8.0f);
        AL10.alSourcef((int)source, (int)4131, (float)48.0f);
        AL10.alSourcef((int)source, (int)4129, (float)1.0f);
        AL10.alSourcei((int)source, (int)514, (int)0);
        AL10.alSourcePlay((int)source);
        if (sourceEntityId >= 0) {
            PLAYING_ENTITY_SOURCES.merge(sourceEntityId, 1, Integer::sum);
        }
        DiskOggPlayer.schedulePlaybackCheck(source, buffer, sourceEntityId);
    }

    private static void schedulePlaybackCheck(int source, int buffer, int sourceEntityId) {
        CLEANUP_TIMER.schedule(() -> Minecraft.getInstance().execute(() -> {
            int state = AL10.alGetSourcei((int)source, (int)4112);
            if (state == 4114) {
                Entity sourceEntity;
                Minecraft minecraft = Minecraft.getInstance();
                if (sourceEntityId >= 0 && minecraft.level != null && (sourceEntity = minecraft.level.getEntity(sourceEntityId)) != null && !sourceEntity.isRemoved()) {
                    AL10.alSource3f((int)source, (int)4100, (float)((float)sourceEntity.getX()), (float)((float)sourceEntity.getY()), (float)((float)sourceEntity.getZ()));
                }
                DiskOggPlayer.schedulePlaybackCheck(source, buffer, sourceEntityId);
                return;
            }
            AL10.alDeleteSources((int)source);
            AL10.alDeleteBuffers((int)buffer);
            if (sourceEntityId >= 0) {
                PLAYING_ENTITY_SOURCES.computeIfPresent(sourceEntityId, (ignored, count) -> count > 1 ? Integer.valueOf(count - 1) : null);
            }
        }), 50L, TimeUnit.MILLISECONDS);
    }

    public static boolean isEntitySpeaking(int entityId) {
        return PLAYING_ENTITY_SOURCES.getOrDefault(entityId, 0) > 0;
    }

    public static void playAudioAt(Path path, double x, double y, double z, int sourceEntityId) {
        String fileName = path.getFileName().toString().toLowerCase(Locale.ROOT);
        if (fileName.endsWith(".wav")) {
            DiskOggPlayer.playWavAt(path, x, y, z, sourceEntityId);
        } else {
            DiskOggPlayer.playOggAt(path, x, y, z, sourceEntityId);
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static void playWavAt(Path path, double x, double y, double z, int sourceEntityId) {
        if (!Files.exists(path, new LinkOption[0])) {
            System.out.println("[Spatial Audio] WAV file not found: " + String.valueOf(path));
            return;
        }
        try (AudioInputStream source = AudioSystem.getAudioInputStream(path.toFile());){
            byte[] pcmBytes;
            AudioFormat sourceFormat = source.getFormat();
            int channels = sourceFormat.getChannels();
            if (channels != 1 && channels != 2) {
                System.out.println("[Spatial Audio] Unsupported WAV channel count: " + channels);
                return;
            }
            float sampleRate = sourceFormat.getSampleRate();
            AudioFormat pcmFormat = new AudioFormat(AudioFormat.Encoding.PCM_SIGNED, sampleRate, 16, channels, channels * 2, sampleRate, false);
            try (AudioInputStream pcmStream = AudioSystem.getAudioInputStream(pcmFormat, source);){
                pcmBytes = pcmStream.readAllBytes();
            }
            if (pcmBytes.length < 2) {
                System.out.println("[Spatial Audio] WAV contains no playable samples: " + String.valueOf(path));
                return;
            }
            ShortBuffer pcm = MemoryUtil.memAllocShort((int)(pcmBytes.length / 2));
            pcm.put(ByteBuffer.wrap(pcmBytes).order(ByteOrder.LITTLE_ENDIAN).asShortBuffer()).flip();
            int format = channels == 1 ? 4353 : 4355;
            int buffer = AL10.alGenBuffers();
            int audioSource = AL10.alGenSources();
            try {
                AL10.alBufferData((int)buffer, (int)format, (ShortBuffer)pcm, (int)Math.round(sampleRate));
            }
            finally {
                MemoryUtil.memFree((Buffer)pcm);
            }
            DiskOggPlayer.configureAndPlay(audioSource, buffer, x, y, z, sourceEntityId);
        }
        catch (Exception exception) {
            System.out.println("[Spatial Audio] Failed to decode WAV: " + String.valueOf(path));
            exception.printStackTrace();
        }
    }
}
