package com.purplerupter.bacchanalianmobs.dynamicdifficulty.utils;

public class CappedDifficultyScale {
    public static float scaleCapped(
            final float maxDifficulty, final float minDifficulty, final float targetDifficulty, final float targetNumber,
            final float difficulty,
            final float lowestCap, final float highestCap
    ) {
        final float plainScale = DifficultyScale.scaleDifficulty(maxDifficulty, minDifficulty, targetDifficulty, targetNumber, difficulty);

        if (plainScale < lowestCap) {
            return lowestCap;

        } else if (plainScale > highestCap) {
            return highestCap;

        } else {
            return plainScale;
        }
    }
}