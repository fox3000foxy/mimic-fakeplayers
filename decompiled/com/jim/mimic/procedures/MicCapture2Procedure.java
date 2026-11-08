/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.neoforged.api.distmarker.Dist
 *  net.neoforged.bus.api.SubscribeEvent
 *  net.neoforged.fml.common.EventBusSubscriber
 *  net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent$LoggingIn
 *  net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent$LoggingOut
 *  org.apache.logging.log4j.LogManager
 *  org.apache.logging.log4j.Logger
 */
package com.jim.mimic.procedures;

import com.jim.mimic.client.audio.MicrophoneDevices;
import com.jim.mimic.network.client.ClientAudioUploader;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import javax.sound.sampled.AudioFileFormat;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.DataLine;
import javax.sound.sampled.Line;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.Mixer;
import javax.sound.sampled.TargetDataLine;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@EventBusSubscriber(value={Dist.CLIENT})
public class MicCapture2Procedure {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final MicCapture2Procedure INSTANCE = new MicCapture2Procedure();
    private volatile TargetDataLine line;
    private Thread captureThread;
    private volatile boolean running = false;
    private final AudioFormat format = MicrophoneDevices.CAPTURE_FORMAT;
    private volatile double audioLevel = 0.0;
    private volatile String activeMicName = "No microphone";
    private final List<byte[]> currentClip = new ArrayList<byte[]>();
    private boolean recording = false;
    private double silenceSeconds = 0.0;
    private static final double END_SILENCE_DELAY_SECONDS = 1.0;
    private static final double SPEECH_THRESHOLD = 1200.0;
    private static final int MAX_SILENCE_FRAMES = 8;
    private static final boolean stoppingThisForGit = false;
    private boolean clipTooLong = false;
    private double peakClipRms;
    private static final double MIN_CLIP_SECONDS = 1.0;
    private static final double MAX_CLIP_SECONDS = 8.0;

    @SubscribeEvent
    public static void onPlayerJoinWorld(ClientPlayerNetworkEvent.LoggingIn event) {
        LOGGER.info("Client player joined world, starting mic capture");
        new Thread(() -> {
            try {
                Thread.sleep(3000L);
                INSTANCE.startCapture();
            }
            catch (InterruptedException ignored) {
                Thread.currentThread().interrupt();
            }
        }, "Delayed-Mic-Start").start();
    }

    @SubscribeEvent
    public static void onPlayerLeaveWorld(ClientPlayerNetworkEvent.LoggingOut event) {
        LOGGER.info("Client player left world, stopping mic capture");
        INSTANCE.stopCapture();
    }

    public void startCapture() {
        if (this.running) {
            return;
        }
        try {
            Mixer.Info mixerInfo = MicrophoneDevices.findSelectedInput();
            TargetDataLine selectedLine = null;
            String selectedMicName = "No microphone";
            if (mixerInfo != null) {
                Mixer mixer = AudioSystem.getMixer(mixerInfo);
                DataLine.Info lineInfo = new DataLine.Info(TargetDataLine.class, this.format);
                selectedLine = (TargetDataLine)mixer.getLine(lineInfo);
                selectedLine.open(this.format);
                selectedLine.start();
                selectedMicName = mixerInfo.getName();
            }
            if (selectedLine == null) {
                return;
            }
            this.line = selectedLine;
            this.activeMicName = selectedMicName;
            this.running = true;
            LOGGER.info("Using mic: {}", (Object)selectedMicName);
            this.captureThread = new Thread(this::captureLoop, "Mic-Capture-Thread");
            this.captureThread.start();
        }
        catch (LineUnavailableException e) {
            LOGGER.error("Failed to start mic capture", (Throwable)e);
        }
    }

    public void stopCapture() {
        Thread oldThread;
        this.running = false;
        this.audioLevel = 0.0;
        if (this.line != null) {
            this.line.stop();
            this.line.close();
            this.line = null;
        }
        if ((oldThread = this.captureThread) != null && oldThread != Thread.currentThread()) {
            try {
                oldThread.join(1000L);
            }
            catch (InterruptedException ignored) {
                Thread.currentThread().interrupt();
            }
        }
        this.captureThread = null;
        LOGGER.info("Mic capture stopped");
    }

    public static double getAudioLevel() {
        return MicCapture2Procedure.INSTANCE.audioLevel;
    }

    public static String getActiveMicName() {
        return MicCapture2Procedure.INSTANCE.activeMicName;
    }

    public static synchronized void restartCapture() {
        INSTANCE.stopCapture();
        INSTANCE.startCapture();
    }

    public static void listMics() {
        Mixer.Info[] mixers;
        for (Mixer.Info info : mixers = AudioSystem.getMixerInfo()) {
            Mixer mixer = AudioSystem.getMixer(info);
            Line.Info[] targetLines = mixer.getTargetLineInfo();
            if (targetLines.length <= 0) continue;
            LOGGER.info("Mic Device: {}", (Object)info.getName());
        }
    }

    private double getClipDurationSeconds() {
        int totalBytes = 0;
        for (byte[] chunk : this.currentClip) {
            totalBytes += chunk.length;
        }
        int totalSamples = totalBytes / 2;
        return (double)totalSamples / 48000.0;
    }

    private double getChunkDurationSeconds(int bytesRead) {
        int samples = bytesRead / 2;
        return (double)samples / 48000.0;
    }

    private void captureLoop() {
        byte[] buffer = new byte[4096];
        while (this.running) {
            double duration;
            int bytesRead = this.line.read(buffer, 0, buffer.length);
            if (bytesRead <= 0) continue;
            byte[] chunk = new byte[bytesRead];
            System.arraycopy(buffer, 0, chunk, 0, bytesRead);
            short[] samples = this.bytesToShorts(chunk, bytesRead);
            double rms = this.calculateRms(samples);
            this.audioLevel = Math.min(1.0, rms / 10000.0);
            double chunkDuration = this.getChunkDurationSeconds(bytesRead);
            if (rms > 1200.0) {
                if (!this.recording) {
                    this.recording = true;
                    this.clipTooLong = false;
                    this.silenceSeconds = 0.0;
                    this.currentClip.clear();
                    this.peakClipRms = 0.0;
                    LOGGER.debug("Voice clip recording started");
                }
                this.silenceSeconds = 0.0;
                this.peakClipRms = Math.max(this.peakClipRms, rms);
                this.currentClip.add(chunk);
                duration = this.getClipDurationSeconds();
                if (!(duration > 8.0)) continue;
                this.clipTooLong = true;
                continue;
            }
            if (!this.recording) continue;
            this.currentClip.add(chunk);
            this.silenceSeconds += chunkDuration;
            duration = this.getClipDurationSeconds();
            if (duration > 8.0) {
                this.clipTooLong = true;
            }
            if (!(this.silenceSeconds >= 1.0)) continue;
            duration = this.getClipDurationSeconds();
            if (this.clipTooLong) {
                LOGGER.info("Discarded voice clip because it exceeded the maximum duration");
            } else if (duration >= 1.0 && duration <= 8.0) {
                this.saveCurrentClip();
            } else {
                LOGGER.debug("Discarded voice clip because it was shorter than the minimum duration");
            }
            this.currentClip.clear();
            this.recording = false;
            this.silenceSeconds = 0.0;
            this.clipTooLong = false;
            this.peakClipRms = 0.0;
        }
    }

    private short[] bytesToShorts(byte[] buffer, int length) {
        short[] samples = new short[length / 2];
        for (int i = 0; i < samples.length; ++i) {
            int low = buffer[i * 2] & 0xFF;
            int high = buffer[i * 2 + 1] << 8;
            samples[i] = (short)(high | low);
        }
        return samples;
    }

    private double calculateRms(short[] samples) {
        double sum = 0.0;
        for (short sample : samples) {
            sum += (double)(sample * sample);
        }
        return Math.sqrt(sum / (double)samples.length);
    }

    private void saveCurrentClip() {
        try {
            boolean created;
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            for (byte[] chunk : this.currentClip) {
                out.write(chunk);
            }
            byte[] audioBytes = out.toByteArray();
            File gameDir = Minecraft.getInstance().gameDirectory;
            File dir = new File(gameDir, "config/jimsmineshaft/skinstealer_audio");
            dir.mkdirs();
            if (!dir.exists() && !(created = dir.mkdirs())) {
                System.out.println("Failed to create directories: " + dir.getAbsolutePath());
            }
            File wavFile = new File(dir, "clip_" + System.currentTimeMillis() + ".wav");
            try (ByteArrayInputStream bais = new ByteArrayInputStream(audioBytes);
                 AudioInputStream ais = new AudioInputStream(bais, this.format, audioBytes.length / 2);){
                AudioSystem.write(ais, AudioFileFormat.Type.WAVE, wavFile);
                LOGGER.info("Saved clip to: {}", (Object)wavFile.getAbsolutePath());
                double peakDecibels = this.peakClipRms <= 0.0 ? -120.0 : 20.0 * Math.log10(this.peakClipRms / 32768.0);
                ClientAudioUploader.uploadAudioToServer(wavFile, peakDecibels);
                if (!wavFile.delete()) {
                    LOGGER.debug("Could not delete uploaded temporary WAV: {}", (Object)wavFile);
                }
            }
        }
        catch (IOException e) {
            LOGGER.error("Failed to save current clip", (Throwable)e);
        }
    }
}
