/*
 * Decompiled with CFR 0.152.
 */
package com.jim.mimic.client.audio;

import com.jim.mimic.client.audio.MicrophoneConfig;
import java.util.ArrayList;
import java.util.List;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.DataLine;
import javax.sound.sampled.Mixer;
import javax.sound.sampled.TargetDataLine;

public final class MicrophoneDevices {
    public static final AudioFormat CAPTURE_FORMAT = new AudioFormat(48000.0f, 16, 1, true, false);

    private MicrophoneDevices() {
    }

    public static List<Mixer.Info> availableInputs() {
        ArrayList<Mixer.Info> result = new ArrayList<Mixer.Info>();
        DataLine.Info lineInfro = new DataLine.Info(TargetDataLine.class, CAPTURE_FORMAT);
        for (Mixer.Info info : AudioSystem.getMixerInfo()) {
            if (!AudioSystem.getMixer(info).isLineSupported(lineInfro)) continue;
            result.add(info);
        }
        return result;
    }

    public static Mixer.Info findSelectedInput() {
        List<Mixer.Info> inputs = MicrophoneDevices.availableInputs();
        String configured = MicrophoneConfig.getSelectedMixerName();
        if (!configured.isBlank()) {
            for (Mixer.Info info : inputs) {
                if (!MicrophoneDevices.stableName(info).equals(configured)) continue;
                return info;
            }
        }
        return inputs.isEmpty() ? null : inputs.getFirst();
    }

    public static String stableName(Mixer.Info info) {
        return info.getName() + "|" + info.getVendor() + "|" + info.getVersion();
    }
}
