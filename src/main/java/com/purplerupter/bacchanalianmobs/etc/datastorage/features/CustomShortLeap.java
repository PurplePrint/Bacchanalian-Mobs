package com.purplerupter.bacchanalianmobs.etc.datastorage.features;

public class CustomShortLeap {
    public final short minimumInterval;
    public final short maximumInteval;
    public final byte chancePerSecond;
    public final double minimumDistanceToTarget;
    public final double leapDistance;

    public CustomShortLeap(short minimumInterval, short maximumInteval, byte chancePerSecond, double minimumDistanceToTarget, double leapDistance) {
        this.minimumInterval = minimumInterval;
        this.maximumInteval = maximumInteval;
        this.chancePerSecond = chancePerSecond;
        this.minimumDistanceToTarget = minimumDistanceToTarget;
        this.leapDistance = leapDistance;
    }
}
