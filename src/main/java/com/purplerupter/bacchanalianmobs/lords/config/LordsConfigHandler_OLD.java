package com.purplerupter.bacchanalianmobs.lords.config;

import com.google.gson.*;
import com.purplerupter.bacchanalianmobs.lords.ability.main.AbilityBase;
import com.purplerupter.bacchanalianmobs.lords.buff.main.EnumBuffType;

import java.io.File;
import java.io.FileReader;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static com.purplerupter.bacchanalianmobs.BacchanalianMobs.debug;
import static com.purplerupter.bacchanalianmobs.aaalib.config.util.defaultconfig.DefaultConfigCreator.createDefaultConfig;
import static com.purplerupter.bacchanalianmobs.lords.ability.main.AbilityBase.processAbilityName;

public class LordsConfigHandler_OLD {

    private static final String configFileName = "Lords.json";
    private static File configPath;
    public static JsonObject configData;
    private static Gson gson;

    public LordsConfigHandler_OLD(File configDir) {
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

    public static float getBuffAmount(EnumBuffType type, int buffLevel) {
        int i = 0;
        switch (type) {
            case REGENERATION:
//                    System.out.println(EnumBuffType.REGENERATION);
                float regenerationAmount = getBaseRegenerationValue();
                float regenerationAmountForLevel = 1F;
                for (float eachLevel : getBuffMultipliersForLevels(type)) {
                    if (i >= buffLevel)
                        break;
                    regenerationAmountForLevel *= eachLevel;
                    i++;
                }
                regenerationAmount *= regenerationAmountForLevel;
//                LORDS_WITH_REGENERATION.put(
//                        EntityKey.getKey(mob),
//                        regenerationAmount
//                );
                i = 0;
//                break;
                return regenerationAmount;

            case ENVIRONMENT_DAMAGE:
//                    System.out.println(EnumBuffType.ENVIRONMENT_DAMAGE);
                float environmentDamage = 1F;
                float environmentTemp = 1F;
                for (float eachLevel : getBuffMultipliersForLevels(type)) {
                    environmentTemp *= eachLevel;
                    i++;
                    if (i >= buffLevel)
                        break;
                }
                environmentDamage *= environmentTemp;
//                LORDS_WITH_ENVIRONMENT_DAMAGE_MULT.put(
//                        EntityKey.getKey(mob),
//                        environmentDamage
//                );
                i = 0;
                return environmentDamage;
//                break;

            case ATTACK_DAMAGE:
                float attackDamage = 1F;
                float attackDamageTemp = 1F;
                for (float eachLevel : getBuffMultipliersForLevels(type)) {
                    if (i >= buffLevel)
                        break;
                    attackDamageTemp *= eachLevel;
                    i++;
                }
                attackDamage *= attackDamageTemp;
                i = 0;
//                break;
                return attackDamage;
        }

        return 0F;
    }

    private static List<Float> getBuffMultipliersForLevels(EnumBuffType buffType) {
        List<Float> list = new ArrayList<>();

        String key = null;
        switch (buffType) {
            case HEALTH:
                key = "Health multiplier per level";
                break;
            case REGENERATION:
                key = "Regeneration multiplier per level";
                break;
            case ENVIRONMENT_DAMAGE:
                key = "Environment damage multiplier per level";
                break;
            case ATTACK_DAMAGE:
                key = "Attack damage multiplier per level";
                break;
            case MOVEMENT_SPEED:
                key = "Speed multiplier per level";
                break;
            case SIGHT:
                key = "Sight multiplier per level";
                break;
        }

        try {
            System.out.println("Buff Type: " + buffType + " // key: " + key);
            JsonArray jsonArray = configData.get("Buffs").getAsJsonObject().get(key).getAsJsonArray();
            for (JsonElement element : jsonArray) {
                list.add(element.getAsFloat());
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }

    public static JsonObject getAbilitySpecificConfig(Class<? extends AbilityBase> abilityClass) {
        JsonObject config = null;
        try {
            config = configData.get("Abilities").getAsJsonObject().get(
                    processAbilityName(abilityClass)
            ).getAsJsonObject();
        } catch (Exception e) {
            System.out.println("Unable to get ability specific config for " + processAbilityName(abilityClass) + " because: ");
            e.printStackTrace();
        }
        return config;
    }

    public static float getBaseRegenerationValue() {
//        System.out.println("configData: " + configData.toString());
        return configData.get("Buffs").getAsJsonObject().get("Regenerate percent of HP per second").getAsFloat();
    }

    public static int getRegenerationTimeout() {
        return configData.get("Buffs").getAsJsonObject().get("Seconds between last damage received and start of regeneration").getAsInt();
    }

    public static JsonObject getNaturalSpawnConfig() {
        return configData.get("Natural spawn").getAsJsonObject();
    }

    public static JsonObject getSpawnTypeCompressionConfig() {
        return configData.get("Spawn type").getAsJsonObject().get("COMPRESSION").getAsJsonObject();
    }

    public static JsonObject getMultiplierConfig(String name) {
        for (Map.Entry<String, JsonElement> entry : configData.get("Multipliers").getAsJsonObject().entrySet()) {
            if (entry.getKey().equals(name)) {
                return entry.getValue().getAsJsonObject();
            }
        }

        return null;
    }

    public static JsonObject getSpawnTypeChosen() {
        return configData.get("Spawn type").getAsJsonObject().get("CHOSEN").getAsJsonObject();
    }

    public static JsonObject getLinearLevelSelection() {
        return configData.get("Level selection").getAsJsonObject().get("LINEAR").getAsJsonObject();
    }

    public static JsonObject getRandomScaledLevelSelection() {
        return configData.get("Level selection").getAsJsonObject().get("RANDOM_SCALED").getAsJsonObject();
    }
}
