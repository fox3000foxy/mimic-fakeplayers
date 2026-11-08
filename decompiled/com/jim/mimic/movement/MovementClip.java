/*
 * Decompiled with CFR 0.152.
 */
package com.jim.mimic.movement;

import java.util.ArrayList;
import java.util.List;

public class MovementClip {
    public int clipNumber;
    public String recordedAt = "";
    public int durationTicks;
    public int supportBlockY;
    public Bounds relativeBounds = new Bounds();
    public List<TravelBlock> traversedBlocks = new ArrayList<TravelBlock>();
    public List<Frame> frames = new ArrayList<Frame>();

    public static class Bounds {
        public double minX;
        public double minY;
        public double minZ;
        public double maxX;
        public double maxY;
        public double maxZ;
    }

    public static class TravelBlock {
        public int x;
        public int y;
        public int z;

        public TravelBlock() {
        }

        public TravelBlock(int x, int y, int z) {
            this.x = x;
            this.y = y;
            this.z = z;
        }
    }

    public static class Frame {
        public int tick;
        public double x;
        public double y;
        public double z;
        public double velocityX;
        public double velocityY;
        public double velocityZ;
        public float bodyYaw;
        public float headYaw;
        public float pitch;
        public boolean sprinting;
        public boolean crouching;
        public boolean swimming;
        public boolean fallFlying;
        public boolean onGround;
        public boolean jumped;
    }
}
