package com.purplerupter.bacchanalianmobs.aaalib.util.potion;

public class PotionAmplifierConverter {
    public static final int DEFAULT_AMPLIFIER = 0;

    public static int getAmplifierFromLevel(final int potionLevel) {
        if (potionLevel < 1) {
            throw new IllegalArgumentException("Potion level must be 1 or higher");
        }
        return potionLevel - 1;
    }

    public static int getLevelFromAmplifier(final int potionAmplifier) {
        return potionAmplifier + 1;
    }
}