package com.purplerupter.bacchanalianmobs.transport.config;

import com.google.gson.JsonObject;

public class ProcessTransportConfig {
    public static TransportConfig processTransportConfig(JsonObject json) {
        TransportConfig transportConfig = new TransportConfig();

        if (!transportConfig.allowFlight) {
            transportConfig.allowFlight = json.get("AllowFlight").getAsBoolean();
        }
        if (!transportConfig.forceToFlight) {
            transportConfig.forceToFlight = json.get("ForceToFlight").getAsBoolean();
        }
        if (!transportConfig.allowBoat) {
            transportConfig.allowBoat = json.get("AllowBoat").getAsBoolean();
        }

        if (transportConfig.flightSpeed == TransportConfig.defaultFlightSpeed() && json.has("FlightSpeed")) {
            transportConfig.flightSpeed = json.get("FlightSpeed").getAsFloat();
        }
        if (transportConfig.boatSpeed == TransportConfig.defaultBoatSpeed() && json.has("BoatSpeed")) {
            transportConfig.boatSpeed = json.get("BoatSpeed").getAsFloat();
        }

        return transportConfig;
    }
}
