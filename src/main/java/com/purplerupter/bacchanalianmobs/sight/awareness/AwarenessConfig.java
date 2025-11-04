package com.purplerupter.bacchanalianmobs.sight.awareness;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.File;
import java.io.FileReader;
import java.io.IOException;

import static com.purplerupter.bacchanalianmobs.BacchanalianMobs.debug;
import static com.purplerupter.bacchanalianmobs.aaalib.config.util.defaultconfig.DefaultConfigCreator.createDefaultConfig;

public class AwarenessConfig {
    private static final String fileName = "awareness.json";
    private static File configPath;
    private static JsonObject configData;

    public AwarenessConfig(File configDir) {
        configPath = new File(configDir, fileName);
        if (!configPath.exists()) {
            createDefaultConfig(fileName, configPath);
        }
        loadConfig();
    }

    private static void loadConfig() {
        try (FileReader reader = new FileReader(configPath)) {
            configData = new JsonParser().parse(reader).getAsJsonObject();
            if (debug) { System.out.println("Config was loaded."); }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
