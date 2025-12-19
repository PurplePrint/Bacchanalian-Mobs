package com.purplerupter.bacchanalianmobs.innovationai.pathfinding.navdata.newimpl;

import static net.minecraft.util.math.BlockPos.*;
import static net.minecraft.util.math.BlockPos.NUM_Z_BITS;

public class NavDataUtil {
    public static int xFromLong(long in) {
        return (int)(in << 64 - X_SHIFT - NUM_X_BITS >> 64 - NUM_X_BITS);
    }

    public static int yFromLong(long in) {
        return (int)(in << 64 - Y_SHIFT - NUM_Y_BITS >> 64 - NUM_Y_BITS);
    }

    public static int zFromLong(long in) {
        return (int)(in << 64 - NUM_Z_BITS >> 64 - NUM_Z_BITS);
    }

    public static int getChunkX(long chunkPosEncoded) {
        return (int) chunkPosEncoded;
    }
    public static int getChunkZ(long chunkPosEncoded) {
        return (int) (chunkPosEncoded >>> 32);
    }
}