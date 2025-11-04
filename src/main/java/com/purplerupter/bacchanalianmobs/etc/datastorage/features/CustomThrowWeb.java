package com.purplerupter.bacchanalianmobs.etc.datastorage.features;

public class CustomThrowWeb {
    public final byte chance;
    public final short maxDistanceToThrow;
    public final float velocity;
    public final float inaccuracy;

    public CustomThrowWeb(byte chance, short maxDistanceToThrow, float velocity, float inaccuracy) {
        this.chance = chance;
        this.maxDistanceToThrow = maxDistanceToThrow;
        this.velocity = velocity;
        this.inaccuracy = inaccuracy;
    }
}
