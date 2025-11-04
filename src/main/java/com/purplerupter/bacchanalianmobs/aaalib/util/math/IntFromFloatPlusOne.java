package com.purplerupter.bacchanalianmobs.aaalib.util.math;

import com.purplerupter.bacchanalianmobs.BacchanalianMobs;

import java.util.Random;

public class IntFromFloatPlusOne {
    public static int getIntFromFloat(final float f) {
        return getIntFromFloat(f, BacchanalianMobs.random);
    }

    public static int getIntFromFloat(final float f, final Random random) {
        int i = (int) f;
        final float remainder = f - i;
        if (remainder < 0.01F) {
            return i;
        }

        final byte chance = (byte) (remainder * 100F);
        if (random.nextInt(100) < chance) {
            i += 1;
        }

        return i;
    }


    public static int getIntFromDouble(final double d) {
        return getIntFromDouble(d, BacchanalianMobs.random);
    }

    public static int getIntFromDouble(final double d, final Random random) {
        int i = (int) d;
        final double remainder = d - i;
        if (remainder < 0.01D) {
            return i;
        }

        final byte chance = (byte) (remainder * 100D);
        if (random.nextInt(100) < chance) {
            i += 1;
        }

        return i;
    }
}