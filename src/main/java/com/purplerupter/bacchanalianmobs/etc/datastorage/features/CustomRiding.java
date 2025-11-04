package com.purplerupter.bacchanalianmobs.etc.datastorage.features;

public class CustomRiding {
//    public final String horseType;
//    public final byte chanceBasic;
//    public final float difficultyTarget;
//    public final float difficultyMin;
//    public final float difficultyMax;
//
//    public CustomRiding(String horseType, byte chanceBasic, float difficultyTarget, float difficultyMin, float difficultyMax) {
//        this.horseType = horseType;
//        this.chanceBasic = chanceBasic;
//        this.difficultyTarget = difficultyTarget;
//        this.difficultyMin = difficultyMin;
//        this.difficultyMax = difficultyMax;
//    }

    public final String horseType;
    public final byte chanceBasic;
//    public final float difficultyTarget;
//    public final float difficultyMin;
//    public final float difficultyMax;
    public final byte chanceMultiplied;

    public CustomRiding(final String horseType, final byte chanceBasic, final byte chanceMultiplied) {
        this.horseType = horseType;
        this.chanceBasic = chanceBasic;
        this.chanceMultiplied = chanceMultiplied;
    }
}