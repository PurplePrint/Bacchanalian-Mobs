package com.purplerupter.bacchanalianmobs.dynamicdifficulty.utils;

public class DifficultyScale {
    public static double scaleDifficulty(
            final double maxDifficulty, final double minDifficulty, final double targetDifficulty,
            final double targetNumber,
            final double difficulty
    ) {
        if (minDifficulty >= maxDifficulty) {
            throw new IllegalArgumentException("The minimum difficulty is more than the maximum difficulty");
        }

        if (difficulty < minDifficulty) {
            return targetNumber;
        }

        return scale(maxDifficulty, difficulty, targetDifficulty, targetNumber);
    }

    // TODO code copupaste
    public static float scaleDifficulty(
            final float maxDifficulty, final float minDifficulty, final float targetDifficulty,
            final float targetNumber,
            final float difficulty
    ) {
        if (minDifficulty >= maxDifficulty) {
            throw new IllegalArgumentException("The minimum difficulty is more than the maximum difficulty");
        }

        if (difficulty < minDifficulty) {
            return targetNumber;
        }

        return scale(maxDifficulty, difficulty, targetDifficulty, targetNumber);
    }

    // TODO code copypaste
    public static byte scaleDifficulty(
            final double maxDifficulty, final double minDifficulty, final double targetDifficulty,
            final byte targetChance,
            final double difficulty
    ) {
        if (minDifficulty >= maxDifficulty) {
            throw new IllegalArgumentException("The minimum difficulty is more than the maximum difficulty");
        }

        if (difficulty < minDifficulty) {
            return targetChance;
        }

        return (byte) Math.min(
                100,
                (int) Math.floor(
                        scale(maxDifficulty, difficulty, targetDifficulty, targetChance)
                )
        );
    }

    private static double scale(final double maxDifficulty, final double difficulty, final double targetDifficulty, final double targetNumber) {
        return targetNumber * ((Math.min(difficulty, maxDifficulty)) / targetDifficulty);
    }

    // TODO code copypaste
    private static float scale(final float maxDifficulty, final float difficulty, final float targetDifficulty, final float targetNumber) {
        return targetNumber * ((Math.min(difficulty, maxDifficulty)) / targetDifficulty);
    }
}