package com.purplerupter.bacchanalianmobs.transport.config;

import net.minecraft.nbt.NBTTagCompound;

public class TransportConfig {
    public boolean allowFlight;
    public boolean forceToFlight;
    public float flightSpeed;

    public boolean allowBoat;
    public float boatSpeed;

    public TransportConfig() {
        this.allowFlight = false;
        this.forceToFlight = false;
        this.allowBoat = false;

        this.flightSpeed = defaultFlightSpeed();
        this.boatSpeed = defaultBoatSpeed();
    }

//    public TransportConfig(boolean allowFlight, boolean forceToFlight, boolean allowBoat) {
//        this.allowFlight = allowFlight;
//        this.forceToFlight = forceToFlight;
//        this.allowBoat = allowBoat;
//    }

    public boolean anyFalse() {
        return (!this.allowFlight || !this.forceToFlight || !this.allowBoat);
    }

    public static float defaultFlightSpeed() {
        return 8F;
    }

    public static float defaultBoatSpeed() {
        return 8F;
    }

    public static TransportConfig readFromNBT(NBTTagCompound tag) {
        TransportConfig config = null;

        try {
            config = new TransportConfig();
            config.allowFlight = tag.getBoolean("AllowFlight");
            config.forceToFlight = tag.getBoolean("ForceToFlight");
            config.flightSpeed = tag.getFloat("FlightSpeed");
            config.allowBoat = tag.getBoolean("AllowBoat");
            config.boatSpeed = tag.getFloat("BoatSpeed");

        } catch (Exception e) {

        }

        return config;
    }

    public static TransportConfig processPrefer(TransportConfig alpha, TransportConfig beta) {

        // TODO стоит ли переопределять разрешения???
        if (!alpha.allowFlight && beta.allowFlight) {
            alpha.allowFlight = true;
        }
        if (!alpha.allowBoat && beta.allowBoat) {
            alpha.allowBoat = true;
        }

        if (beta.flightSpeed > alpha.flightSpeed) {
            alpha.flightSpeed = beta.flightSpeed;
        }

        if (beta.boatSpeed > alpha.boatSpeed) {
            alpha.boatSpeed = beta.boatSpeed;
        }

        return alpha;
    }

    @Override
    public String toString() {
        return "{Allow flight? " + this.allowFlight + "; Forced to flight? " + this.forceToFlight + " Flight speed: " + this.flightSpeed
                + "; Allow boat? " + this.allowBoat + "; Boat speed: " + this.boatSpeed + "}";
    }
}
