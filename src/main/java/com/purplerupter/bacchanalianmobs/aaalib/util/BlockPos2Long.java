package com.purplerupter.bacchanalianmobs.aaalib.util;

import net.minecraft.util.math.BlockPos;

public class BlockPos2Long {
    private static final long FAILURE = Long.MIN_VALUE;


    private static final int DEFAULT_XZ_MAX_RANGE = 10_000;
    private static final int X_MAX_RANGE = DEFAULT_XZ_MAX_RANGE;
    private static final int Y_MAX_RANGE = 2048;
    private static final int Z_MAX_RANGE = DEFAULT_XZ_MAX_RANGE;

    private static final int X_BIAS = X_MAX_RANGE;
    private static final int Y_BIAS = Y_MAX_RANGE;
    private static final int Z_BIAS = Z_MAX_RANGE;

    public static long pack(final BlockPos pos, final BlockPos posCenter) {
        return pack(
                pos.getX(), pos.getY(), pos.getZ(),
                posCenter.getX(), posCenter.getY(), posCenter.getZ()
        );
    }

    public static long pack(final int x, final int y, final int z, final BlockPos posCenter) {
        return pack(
                x, y, z,
                posCenter.getX(), posCenter.getY(), posCenter.getZ()
        );
    }

    public static long pack(final double x, final double y, final double z, final BlockPos posCenter) {
        return pack(
                (int) x, (int) y, (int) z,
                posCenter.getX(), posCenter.getY(), posCenter.getZ()
        );
    }

    public static long pack(
            final int x, final int y, final int z,
            final int centerX, final int centerY, final int centerZ
    ) {
        final int relativeX = x - centerX;
        final int relativeY = y - centerY;
        final int relativeZ = z - centerZ;

        final long lx = (long) (relativeX + X_BIAS);
        final long ly = (long) (relativeY + Y_BIAS);
        final long lz = (long) (relativeZ + Z_BIAS);
        return (lx << 27) | (ly << 15) | lz;
    }


    public static BlockPos unpack(final long id, final BlockPos center) {
        return unpack(
                id,
                center.getX(), center.getY(), center.getZ()
        );
    }

    public static BlockPos unpack(final long id, final int absoluteX, final int absoluteY, final int absoluteZ) {
        return new BlockPos(
                absoluteX + unpackX(id),
                absoluteY + unpackY(id),
                absoluteZ + unpackZ(id)
        );
    }

    public static int unpackX(final long v) {
        return (int) ((v >> 27) & 0x7FFF) - X_BIAS;
    }
    public static int unpackY(final long v) {
        return (int) ((v >> 15) & 0xFFF) - Y_BIAS;
    }
    public static int unpackZ(final long v) {
        return (int) (v & 0x7FFF) - Z_BIAS;
    }
}