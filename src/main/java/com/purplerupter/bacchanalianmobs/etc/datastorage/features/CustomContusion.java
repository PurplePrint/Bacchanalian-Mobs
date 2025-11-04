package com.purplerupter.bacchanalianmobs.etc.datastorage.features;

public class CustomContusion {
    public final byte maxDistance;
    public final int maxDuration;
    public final float durationMultiplier;

    public CustomContusion(byte maxDistance, int maxDuration, float durationMultiplier) {
        this.maxDistance = maxDistance;
        this.maxDuration = maxDuration;
        this.durationMultiplier = durationMultiplier;
    }
}
