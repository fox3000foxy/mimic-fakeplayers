/*
 * Decompiled with CFR 0.152.
 */
package com.jim.mimic.network.server;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.SortedMap;
import java.util.TreeMap;
import java.util.UUID;

public class UploadBuffer {
    private final UUID playerUuid;
    private final String fileName;
    private final double peakDecibels;
    private final SortedMap<Integer, byte[]> chunks = new TreeMap<Integer, byte[]>();

    public UploadBuffer(UUID playerUuid, String fileName, double peakDecibels) {
        this.playerUuid = playerUuid;
        this.fileName = fileName;
        this.peakDecibels = peakDecibels;
    }

    public void addChunk(int index, byte[] data) {
        this.chunks.put(index, data);
    }

    public byte[] toByteArray() throws IOException {
        ByteArrayOutputStream otu = new ByteArrayOutputStream();
        for (byte[] chunk : this.chunks.values()) {
            otu.write(chunk);
        }
        return otu.toByteArray();
    }

    public UUID playerUuid() {
        return this.playerUuid;
    }

    public String fileName() {
        return this.fileName;
    }

    public double peakDecibels() {
        return this.peakDecibels;
    }
}
