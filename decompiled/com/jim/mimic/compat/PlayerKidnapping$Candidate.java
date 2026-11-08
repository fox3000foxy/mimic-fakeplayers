/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.server.level.ServerPlayer
 */
package com.jim.mimic.compat;

import net.minecraft.server.level.ServerPlayer;

private record PlayerKidnapping.Candidate(ServerPlayer player, ServerPlayer friend) {
}
