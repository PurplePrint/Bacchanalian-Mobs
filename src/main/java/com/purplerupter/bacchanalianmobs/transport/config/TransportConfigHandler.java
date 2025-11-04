package com.purplerupter.bacchanalianmobs.transport.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraft.entity.EntityLiving;

import java.io.File;
import java.io.FileReader;
import java.util.Map;

import static com.purplerupter.bacchanalianmobs.BacchanalianMobs.debug;
import static com.purplerupter.bacchanalianmobs.etc.MobList.isMobInList;
import static com.purplerupter.bacchanalianmobs.aaalib.systems.conditions.Conditions.checkConditions;
import static com.purplerupter.bacchanalianmobs.aaalib.config.util.ArrayContains.arrayContains;
import static com.purplerupter.bacchanalianmobs.aaalib.config.util.defaultconfig.DefaultConfigCreator.createDefaultConfig;
import static com.purplerupter.bacchanalianmobs.transport.config.ProcessTransportConfig.processTransportConfig;

public class TransportConfigHandler {

    private static final String transportConfigFileName = "TransportConfig.json";
    private static File transportConfigPath;
    private static JsonObject configData;
    private static Gson gson;

    public TransportConfigHandler(File configDir) {
        transportConfigPath = new File(configDir, transportConfigFileName);
        gson = new GsonBuilder().setPrettyPrinting().create();
        loadConfig();
    }

    private void loadConfig() {
        if (!transportConfigPath.exists()) {
            createDefaultConfig(transportConfigFileName, transportConfigPath);
        }
        try (FileReader reader = new FileReader(transportConfigPath)) {
            if (debug) { System.out.println("try to parse..."); }
            configData = gson.fromJson(reader, JsonObject.class);
            if (debug) { System.out.println("success"); }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static TransportConfig getTransportConfig(EntityLiving mob, String mobID) {
        TransportConfig transportConfig = new TransportConfig();

        for (Map.Entry<String, JsonElement> entry : configData.entrySet()) {

//            if (arrayContains(entry.getValue().getAsJsonObject().get("Mob list").getAsJsonArray(), mobID)) {
            if (isMobInList(mobID, entry.getValue().getAsJsonObject().get("Mob list").getAsString())) {
                if (checkConditions(entry.getValue().getAsJsonObject().get("Conditions").getAsJsonObject(), mob)) {

                    transportConfig = processTransportConfig(entry.getValue().getAsJsonObject());

                    if (transportConfig.anyFalse()) {
                        continue;
                    } else {
                        return transportConfig;
                    }

                }
            }

        }

        return transportConfig;
    }
}
