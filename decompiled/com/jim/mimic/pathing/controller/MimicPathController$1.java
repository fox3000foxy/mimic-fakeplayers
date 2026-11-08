/*
 * Decompiled with CFR 0.152.
 */
package com.jim.mimic.pathing.controller;

import com.jim.mimic.pathing.command.MimicPathCommandType;

static class MimicPathController.1 {
    static final /* synthetic */ int[] $SwitchMap$com$jim$mimic$pathing$command$MimicPathCommandType;

    static {
        $SwitchMap$com$jim$mimic$pathing$command$MimicPathCommandType = new int[MimicPathCommandType.values().length];
        try {
            MimicPathController.1.$SwitchMap$com$jim$mimic$pathing$command$MimicPathCommandType[MimicPathCommandType.GOTO_BLOCK.ordinal()] = 1;
        }
        catch (NoSuchFieldError noSuchFieldError) {
            // empty catch block
        }
        try {
            MimicPathController.1.$SwitchMap$com$jim$mimic$pathing$command$MimicPathCommandType[MimicPathCommandType.GOTO_NEAR_BLOCK.ordinal()] = 2;
        }
        catch (NoSuchFieldError noSuchFieldError) {
            // empty catch block
        }
        try {
            MimicPathController.1.$SwitchMap$com$jim$mimic$pathing$command$MimicPathCommandType[MimicPathCommandType.FOLLOW_ENTITY.ordinal()] = 3;
        }
        catch (NoSuchFieldError noSuchFieldError) {
            // empty catch block
        }
        try {
            MimicPathController.1.$SwitchMap$com$jim$mimic$pathing$command$MimicPathCommandType[MimicPathCommandType.AVOID_ENTITY.ordinal()] = 4;
        }
        catch (NoSuchFieldError noSuchFieldError) {
            // empty catch block
        }
        try {
            MimicPathController.1.$SwitchMap$com$jim$mimic$pathing$command$MimicPathCommandType[MimicPathCommandType.AVOID_POSITION.ordinal()] = 5;
        }
        catch (NoSuchFieldError noSuchFieldError) {
            // empty catch block
        }
        try {
            MimicPathController.1.$SwitchMap$com$jim$mimic$pathing$command$MimicPathCommandType[MimicPathCommandType.STOP.ordinal()] = 6;
        }
        catch (NoSuchFieldError noSuchFieldError) {
            // empty catch block
        }
    }
}
