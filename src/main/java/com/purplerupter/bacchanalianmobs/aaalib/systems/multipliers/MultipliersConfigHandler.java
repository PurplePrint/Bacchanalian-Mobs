package com.purplerupter.bacchanalianmobs.aaalib.systems.multipliers;

import com.google.gson.JsonObject;
import com.purplerupter.bacchanalianmobs.aaalib.config.PurpleConfigHandler;

import java.io.File;

public class MultipliersConfigHandler extends PurpleConfigHandler {
    public static final String configFileName = "multipliers.json";

    private static MultipliersConfigHandler HANDLER;

    public MultipliersConfigHandler(final File configDir) {
        super(configDir, configFileName);
    }

    public static void setInstance(final File configDir) {
        setInstance(new MultipliersConfigHandler(configDir));
    }

    public static void setInstance(final MultipliersConfigHandler handler) {
        HANDLER = handler;
    }

    public static JsonObject getMultiplierByName(final String multiplierName) {
        if (HANDLER.getConfigData().has(multiplierName)) {
            return HANDLER.getConfigData().get(multiplierName).getAsJsonObject();
        }

        return null;
    }
}