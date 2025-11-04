package com.purplerupter.bacchanalianmobs.lords.spawn.etc;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.purplerupter.bacchanalianmobs.aaalib.config.ConfigConstants;
import com.purplerupter.bacchanalianmobs.aaalib.systems.multipliers.Multipliers;
import com.purplerupter.bacchanalianmobs.etc.datastorage.RaidSpecificLordConfig;
import com.purplerupter.bacchanalianmobs.lords.config.LordsConfigHandler_NEW;
import com.purplerupter.bacchanalianmobs.lords.spawn.data.LordLevelMode;
import com.purplerupter.bacchanalianmobs.lords.spawn.data.LordSpawnType;

import javax.annotation.Nullable;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class LordSpawnInputData {

    public LordSpawnType spawnType;
    public LordLevelMode levelMode;
    public String spawnRuleName;
    public String levelRuleName;
//    public List<String> multipliersForSpawn;
//    public List<String> multipliersForLevel;
    public Set<String> multipliersForSpawn;
    public Set<String> multipliersForLevel;

    public boolean dynamicCompressionEnabled;
    public String dynamicCompressionRule;

    public boolean hideLordData;
    public boolean showParticlesWhenDataHidden;

    public RaidSpecificLordConfig raidConfig; // TODO ???

    public LordSpawnInputData(final JsonObject inputConfig) {
//        this.spawnType = LordSpawnType.fromJson(inputConfig.get("Spawn type").getAsString());
//        this.levelMode = LordLevelMode.fromJson(inputConfig.get("Level mode").getAsString());

        this.spawnType = LordSpawnType.getDefaultValue();
        if (inputConfig.has(ConfigConstants.Lords.SPAWN_TYPE)) {
            this.spawnType = LordSpawnType.fromJson(inputConfig.get(ConfigConstants.Lords.SPAWN_TYPE).getAsString());
        }
        this.levelMode = LordLevelMode.getDefaultValue();
        if (inputConfig.has(ConfigConstants.Lords.LEVEL_MODE)) {
            this.levelMode = LordLevelMode.fromJson(inputConfig.get(ConfigConstants.Lords.LEVEL_MODE).getAsString());
        }

//        this.hideLordData = inputConfig.get(ConfigConstants.Lords.HIDE_LORD_DATA).getAsBoolean();
//        this.showParticlesWhenDataHidden = inputConfig.get(ConfigConstants.Lords.SHOW_PARTICLES_WHEN_HIDDEN).getAsBoolean();
        if (inputConfig.has(ConfigConstants.Lords.HIDE_LORD_DATA)) {
            this.hideLordData = inputConfig.get(ConfigConstants.Lords.HIDE_LORD_DATA).getAsBoolean();
        } else {
            this.hideLordData = false;
        }

        if (inputConfig.has(ConfigConstants.Lords.SHOW_PARTICLES_WHEN_HIDDEN)) {
            this.showParticlesWhenDataHidden = inputConfig.get(ConfigConstants.Lords.SHOW_PARTICLES_WHEN_HIDDEN).getAsBoolean();
        } else {
            this.showParticlesWhenDataHidden = false;
        }

        this.spawnRuleName = inputConfig.get(ConfigConstants.Lords.SPAWN_TYPE_RULE).getAsString();
        this.levelRuleName = inputConfig.get(ConfigConstants.Lords.LEVEL_MODE_RULE).getAsString();

        this.multipliersForSpawn = new HashSet<>();
        final JsonObject spawnRule = LordsConfigHandler_NEW.getSpawnTypeRule(this.spawnRuleName, this.spawnType);
        final @Nullable String spawnMultipliersParameterName = getParameterNameForSpawnType(spawnRule);
        if (spawnMultipliersParameterName != null) {
            final JsonArray multipliersRaw = spawnRule.get(spawnMultipliersParameterName).getAsJsonArray();
            if (multipliersRaw != null) {
                for (final JsonElement element : multipliersRaw) {
                    if (element != null) {
                        this.multipliersForSpawn.add(element.getAsString());
                    }
                }
            }
        }

        this.multipliersForLevel = new HashSet<>();
        final JsonObject levelRule = LordsConfigHandler_NEW.getLevelModeRule(this.levelMode, this.levelRuleName);
        final @Nullable String levelMultipliersParameterName = getParameterNameForLevelMode(levelRule);
        if (levelMultipliersParameterName != null) {
            final JsonArray multipliersRaw = levelRule.get(levelMultipliersParameterName).getAsJsonArray();
            if (multipliersRaw != null) {
                for (final JsonElement element : multipliersRaw) {
                    if (element != null) {
                        this.multipliersForLevel.add(element.getAsString());
                    }
                }
            }
        }

        this.dynamicCompressionEnabled = false;
        if (inputConfig.has("Dynamic Conpression")) {
            this.dynamicCompressionEnabled = inputConfig.get("Dynamic Conpression").getAsBoolean();
        }
        this.dynamicCompressionRule = null;
        if (inputConfig.has("Dynamic Compression rule")) {
            this.dynamicCompressionRule = inputConfig.get("Dynamic Compression rule").getAsString();
        }
    }

//    private static String getParameterNameForSpawnType(final LordSpawnType spawnType) {
//        switch (spawnType) {
//            case COMPRESSION:
//                return ConfigConstants.Lords.CANCELED_MOBS_PARAMETER_NAME;
//
//            case CHOSEN:
//                return ConfigConstants.Lords.MODE_CHOSEN_CHANCE;
//
//            case RAID:
//                // TODO
//                return "";
//
//            default:
//                return "";
//        }
//    }

    private static String getParameterNameForSpawnType(final JsonObject rule) {
        // TODO shitty code
        final String s1 = Multipliers.getMultipliersParameterName(ConfigConstants.Lords.CANCELED_MOBS_PARAMETER_NAME);
        final String s2 = Multipliers.getMultipliersParameterName(ConfigConstants.Lords.MODE_CHOSEN_CHANCE);

        // TODO copypaste here
        for (final Map.Entry<String, JsonElement> entry : rule.entrySet()) {
            final String parameterName = entry.getKey();
            if (parameterName.equals(s1)) {
                return s1;
            } else if (parameterName.equals(s2)) {
                return s2;
            }
        }

        return null;
    }

//    private static String getParameterNameForLevelMode(final LordLevelMode levelMode) {
//        switch (levelMode) {
//            case TRUE_RANDOM:
//                return "";
//
//            case RANDOM_SCALED:
//                return ConfigConstants.Lords.RANDOM_SCALED_MULTIPLIERS_ALL_LEVELS;
//
//            case LINEAR:
//                return ConfigConstants.Lords.MODE_LINEAR_BASIC_VALUE;
//
//            default:
//                return "";
//        }
//    }

    private static String getParameterNameForLevelMode(final JsonObject rule) {
        // TODO shitty code
        final String s1 = Multipliers.getMultipliersParameterName(ConfigConstants.Lords.MODE_LINEAR_BASIC_VALUE);
        final String s2 = Multipliers.getMultipliersParameterName(ConfigConstants.Lords.RANDOM_SCALED_MULTIPLIERS_ALL_LEVELS);

        // TODO copypaste here
        for (final Map.Entry<String, JsonElement> entry : rule.entrySet()) {
            final String parameterName = entry.getKey();
            if (parameterName.equals(s1)) {
                return s1;
            } else if (parameterName.equals(s2)) {
                return s2;
            }
        }

        return null;
    }

    public static LordSpawnInputData processPrefer(
            final LordSpawnInputData naturalConfig, final LordSpawnInputData raidConfig, final boolean preferRaid
    ) {
        final LordSpawnInputData finalConfig;
        if (preferRaid) {
            finalConfig = raidConfig;
            mixMultipliers(finalConfig, naturalConfig);

        } else {
            finalConfig = naturalConfig;
            mixMultipliers(finalConfig, raidConfig);

        }

        return finalConfig;
    }

    private static void mixMultipliers(LordSpawnInputData oldConfig, LordSpawnInputData newConfig) {
        for (String spawnMult : newConfig.multipliersForSpawn) {
            if (!oldConfig.multipliersForSpawn.contains(spawnMult)) {
                oldConfig.multipliersForSpawn.add(spawnMult);
            }
        }
        for (String levelMult : newConfig.multipliersForLevel) {
            if (!oldConfig.multipliersForLevel.contains(levelMult)) {
                oldConfig.multipliersForLevel.add(levelMult);
            }
        }
    }
}
