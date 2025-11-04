package com.purplerupter.bacchanalianmobs.etc.datastorage;

public class CustomMobTransport {
    public final boolean allowFlight;
    public final boolean forceToFlight;
    public final float flightSpeed;
    public final boolean allowBoat;
    public final float boatSpeed;

    public CustomMobTransport(boolean allowFlight, boolean forceToFlight, float flightSpeed, boolean allowBoat, float boatSpeed) {
        this.allowFlight = allowFlight;
        this.forceToFlight = forceToFlight;
        this.flightSpeed = flightSpeed;
        this.allowBoat = allowBoat;
        this.boatSpeed = boatSpeed;
    }
}
