package com.purplerupter.bacchanalianmobs.sight.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraft.entity.EntityLiving;

import java.io.File;
import java.io.FileReader;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static com.purplerupter.bacchanalianmobs.BacchanalianMobs.debug;
import static com.purplerupter.bacchanalianmobs.etc.MobList.isMobInList;
import static com.purplerupter.bacchanalianmobs.aaalib.systems.conditions.Conditions.checkConditions;
import static com.purplerupter.bacchanalianmobs.aaalib.config.util.defaultconfig.DefaultConfigCreator.createDefaultConfig;

public class SightConfig {
    private static final String configFileName = "Sight.json";
    private static File configPath;
    public static JsonObject configData;
    private static Gson gson;

    private static final List<String> beaconENABLEDForMobs = new ArrayList<>();
    private static final List<String> beaconDISABLEDForMobs = new ArrayList<>();

    public SightConfig(File configDir) {
        configPath = new File(configDir, configFileName);
        gson = new GsonBuilder().setPrettyPrinting().create();
        loadConfig();
    }

    private static void loadConfig() {
        if (!configPath.exists()) {
            createDefaultConfig(configFileName, configPath);
        }
        try (FileReader reader = new FileReader(configPath)) {
            if (debug) { System.out.println("try to parse..."); }
            configData = gson.fromJson(reader, JsonObject.class);
            if (debug) { System.out.println("success"); }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static boolean enableBeaconsFinderForMob(EntityLiving mob, String mobID) {

        // cache
        if (beaconENABLEDForMobs.contains(mobID)) {
            return true;
        }
        if (beaconDISABLEDForMobs.contains(mobID)) {
            return false;
        }

        for (Map.Entry<String, JsonElement> entry : configData.entrySet()) {
            if (entry.getValue().getAsJsonObject().has("Mob list")) {
                if (!isMobInList(mobID, entry.getValue().getAsJsonObject().get("Mob list").getAsString())) {
                    continue;
                }

                if (entry.getValue().getAsJsonObject().has("Conditions")) {
                    if (!checkConditions(entry.getValue().getAsJsonObject().get("Conditions").getAsJsonObject(), mob)) {
                        continue;
                    }
                }

                try {
                    boolean beaconEnabled = entry.getValue().getAsJsonObject().get("Beacon").getAsBoolean();
                    if (beaconEnabled) {
                        beaconENABLEDForMobs.add(mobID);
                    } else {
                        beaconDISABLEDForMobs.add(mobID); // TODO излишнее использование памяти без смысла! Или нет?
                    }
                    return beaconEnabled;

                } catch (Exception e) {
                    return true;
                }

            }
        }

        return false;
    }
}
