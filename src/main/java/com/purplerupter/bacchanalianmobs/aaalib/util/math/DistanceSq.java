package com.purplerupter.bacchanalianmobs.aaalib.util.math;

public class DistanceSq {
    public static double getDistanceSq(
            final double originX, final double originY, final double originZ,
            final double targetX, final double targetY, final double targetZ
    ) {
        /*
        from vanilla code:
        Entity#getDistanceSq()
         */
        final double d0 = originX - targetX;
        final double d1 = originY - targetY;
        final double d2 = originZ - targetZ;
        return d0 * d0 + d1 * d1 + d2 * d2;
    }
}