/*
 * Decompiled with CFR 0.152.
 */
package com.jim.mimic.network.server;

import com.jim.mimic.movement.MoveClipRecorder;

static class MovementRecordingHandler.1 {
    static final /* synthetic */ int[] $SwitchMap$com$jim$mimic$movement$MoveClipRecorder$ManualToggleResult;

    static {
        $SwitchMap$com$jim$mimic$movement$MoveClipRecorder$ManualToggleResult = new int[MoveClipRecorder.ManualToggleResult.values().length];
        try {
            MovementRecordingHandler.1.$SwitchMap$com$jim$mimic$movement$MoveClipRecorder$ManualToggleResult[MoveClipRecorder.ManualToggleResult.STARTED.ordinal()] = 1;
        }
        catch (NoSuchFieldError noSuchFieldError) {
            // empty catch block
        }
        try {
            MovementRecordingHandler.1.$SwitchMap$com$jim$mimic$movement$MoveClipRecorder$ManualToggleResult[MoveClipRecorder.ManualToggleResult.SAVED.ordinal()] = 2;
        }
        catch (NoSuchFieldError noSuchFieldError) {
            // empty catch block
        }
        try {
            MovementRecordingHandler.1.$SwitchMap$com$jim$mimic$movement$MoveClipRecorder$ManualToggleResult[MoveClipRecorder.ManualToggleResult.FAILED.ordinal()] = 3;
        }
        catch (NoSuchFieldError noSuchFieldError) {
            // empty catch block
        }
    }
}
