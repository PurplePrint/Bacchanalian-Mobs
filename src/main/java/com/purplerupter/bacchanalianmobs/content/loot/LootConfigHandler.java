package com.purplerupter.bacchanalianmobs.content.loot;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.entity.EntityLiving;

import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static com.purplerupter.bacchanalianmobs.BacchanalianMobs.debug;
import static com.purplerupter.bacchanalianmobs.content.loot.LootRule.getLootRuleFromConfig;
import static com.purplerupter.bacchanalianmobs.etc.MobList.isMobInList;
import static com.purplerupter.bacchanalianmobs.aaalib.systems.conditions.Conditions.checkConditions;
import static com.purplerupter.bacchanalianmobs.aaalib.config.util.defaultconfig.DefaultConfigCreator.createDefaultConfig;

public class LootConfigHandler {
    public static final List<String> LIVING_SHARD_DROP_MOBS = new ArrayList<>();

    private static final String CONFIG_FILE_NAME = "Loot.json";
    private static File configPath;
    private static JsonObject configData;

    public LootConfigHandler(File configDir) {
        configPath = new File(configDir, CONFIG_FILE_NAME);
        if (!configPath.exists()) {
            createDefaultConfig(CONFIG_FILE_NAME, configPath);
        }
        loadConfig();
    }

    private void loadConfig() {
        try (FileReader reader = new FileReader(configPath)) {
            configData = new JsonParser().parse(reader).getAsJsonObject();
            if (debug) { System.out.println("Config was loaded."); }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static LootRule getLivingShardRuleForMob(EntityLiving entity, String entityID) {

        if (!configData.has("Living Shard")) {
            return null;
        }

        for (Map.Entry<String, JsonElement> rule : configData.get("Living Shard").getAsJsonObject().entrySet()) {
            if (!rule.getValue().getAsJsonObject().has("Mob list")) {
                continue;
            }
            if (!isMobInList(entityID, rule.getValue().getAsJsonObject().get("Mob list").getAsString())) {
                continue;
            }

            if (rule.getValue().getAsJsonObject().has("Conditions")) {
                if (!checkConditions(rule.getValue().getAsJsonObject().get("Conditions").getAsJsonObject(), entity)) {
                    continue;
                }
            }

            JsonObject processedConfig = rule.getValue().getAsJsonObject();
//            processedConfig.remove("Conditions");
//            processedConfig.remove("Mob list");
            return getLootRuleFromConfig(processedConfig);
        }

        return null;
    }
}
