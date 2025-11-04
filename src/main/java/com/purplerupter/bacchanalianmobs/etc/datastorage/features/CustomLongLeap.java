package com.purplerupter.bacchanalianmobs.etc.datastorage.features;

public class CustomLongLeap {
    public final short minDistanceToLeap;
    public final double flightTime;
    public final short focusTimer;
    public final short sightAngleToFocus;
    public final short torsoAngleToFocus;

    public CustomLongLeap(short minDistanceToLeap, double flightTime, short focusTimer, short sightAngleToFocus, short torsoAngleToFocus) {
        this.minDistanceToLeap = minDistanceToLeap;
        this.flightTime = flightTime;
        this.focusTimer = focusTimer;
        this.sightAngleToFocus = sightAngleToFocus;
        this.torsoAngleToFocus = torsoAngleToFocus;
    }
}
