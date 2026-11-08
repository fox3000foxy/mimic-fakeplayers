/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.world.entity.player.Player
 */
package com.jim.mimic.sequence;

import com.jim.mimic.sequence.MimicSequence;
import net.minecraft.world.entity.player.Player;

public record SequenceRequest(MimicSequence type, Player target, int value, boolean stopWhenReached) {
    public static SequenceRequest simple(MimicSequence type) {
        return new SequenceRequest(type, null, 0, false);
    }

    public static SequenceRequest focused(MimicSequence type, int focus) {
        return new SequenceRequest(type, null, focus, false);
    }

    public static SequenceRequest timed(MimicSequence type, int ticks) {
        return new SequenceRequest(type, null, ticks, false);
    }

    public static SequenceRequest targeted(MimicSequence type, Player target) {
        return new SequenceRequest(type, target, 0, false);
    }

    public static SequenceRequest follow(Player target, int range, boolean stopWhenReached) {
        return new SequenceRequest(MimicSequence.FOLLOW_PLAYER, target, range, stopWhenReached);
    }
}
