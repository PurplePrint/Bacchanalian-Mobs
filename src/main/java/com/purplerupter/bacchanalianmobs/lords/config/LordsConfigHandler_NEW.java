package com.purplerupter.bacchanalianmobs.lords.config;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.purplerupter.bacchanalianmobs.aaalib.config.ConfigConstants;
import com.purplerupter.bacchanalianmobs.aaalib.config.PurpleConfigHandler;
import com.purplerupter.bacchanalianmobs.aaalib.config.util.FakeConfigObjects;
import com.purplerupter.bacchanalianmobs.aaalib.debug.Crash;
import com.purplerupter.bacchanalianmobs.lords.ability.main.AbilityBase;
import com.purplerupter.bacchanalianmobs.lords.buff.main.EnumBuffType;
import com.purplerupter.bacchanalianmobs.lords.spawn.data.LordLevelMode;
import com.purplerupter.bacchanalianmobs.lords.spawn.data.LordSpawnType;
import it.unimi.dsi.fastutil.floats.FloatOpenHashSet;

import java.io.File;

import static com.purplerupter.bacchanalianmobs.lords.ability.main.AbilityBase.processAbilityName;

public class LordsConfigHandler_NEW extends PurpleConfigHandler {

    public static final String configFileName = "Lords.json";

    public static LordsConfigHandler_NEW HANDLER;

    public static void setInstance(final File configDir) {
        setInstance(new LordsConfigHandler_NEW(configDir));
    }

    public static void setInstance(final LordsConfigHandler_NEW handler) {
        HANDLER = handler;
    }

    public LordsConfigHandler_NEW(final File configDir) {
        super(configDir, configFileName);
    }


//    public static float getBuffAmount(final EnumBuffType type, int buffLevel) {
//
//    }
//
//    public static FloatOpenHashSet getBuffMultipliersForLevels(final EnumBuffType buffType) {
//
//    }
//
//    public static JsonObject getAbilitySpecificConfig(final Class<? extends AbilityBase> abilityClass) {
//
//    }


    public static JsonObject getNaturalSpawnConfig() {
        return getNestedConfig(ConfigConstants.Lords.NATURAL_SPAWN);
    }

    public static JsonObject getSpawnTypeRule(final String ruleName, final LordSpawnType type) {
//        return getSpawnTypes().get(ruleName).getAsJsonObject();
        return getSpawnTypes()
                .get(type.getActualName()).getAsJsonObject()
                .get(ruleName).getAsJsonObject();
    }

    public static JsonObject getSpawnTypes() {
        return getNestedConfig(ConfigConstants.Lords.SPAWN_TYPE);
    }

//    public static JsonObject getLevelModeRule(final String ruleName) {
    public static JsonObject getLevelModeRule(final LordLevelMode mode, final String ruleName) {
        // TODO remove debug
//        System.out.println("Level mode: " + mode);
//        System.out.println("Rule name: " + ruleName);
//        System.out.println("All level modes: " + getLevelModes());
//        System.out.println("All rules for current level mode: " + getLevelModes().get(mode.getActualName()).getAsJsonObject());
        return getLevelModes()
                .get(mode.getActualName()).getAsJsonObject()
                .get(ruleName).getAsJsonObject();
    }

    public static JsonObject getLevelModes() {
//        return getNestedConfig(ConfigConstants.Lords.LEVEL_MODE);
        return getNestedConfig(ConfigConstants.Lords.LEVEL_SELECTION);
    }

    public static JsonObject getNestedConfig(final String sectionName) {
        // TODO remove debug
//        System.out.println("Config data: " + HANDLER.getConfigData());
//        System.out.println("Section name: " + HANDLER.getConfigData().get(sectionName));
        final JsonObject section = HANDLER.getConfigData().get(sectionName).getAsJsonObject();

        if (section == null || section.entrySet().isEmpty()) {
            if (HANDLER.debug()) { System.err.println("The '" + sectionName + "' config is null or empty!"); }
            Crash.crashGameIfAllowed();
//            return null;
            return FakeConfigObjects.emptyJsonObject();

        } else {
            return section;
        }
    }

    public static FloatOpenHashSet getBuffMultipliersForLevels(final EnumBuffType buffType) {
        final FloatOpenHashSet set = new FloatOpenHashSet();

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

            default:
                Crash.crashGame();
                break;
        }

        try {
            // TODO remove debug
//            System.out.println("Buff Type: " + buffType + " // key: " + key);
            JsonArray jsonArray = HANDLER.getConfigData().get(ConfigConstants.Lords.BUFFS).getAsJsonObject().get(key).getAsJsonArray();
            for (JsonElement element : jsonArray) {
                set.add(element.getAsFloat());
            }

        } catch (Exception e) {
            e.printStackTrace();
            Crash.crashGame();
        }

        return set;
    }

    public static JsonObject getAbilitySpecificConfig(Class<? extends AbilityBase> abilityClass) {
        JsonObject config = null;
        try {
            config = HANDLER.getConfigData().get("Abilities").getAsJsonObject().get(
                    processAbilityName(abilityClass)
            ).getAsJsonObject();

        } catch (Exception e) {
            System.err.println("Unable to get ability specific config for " + processAbilityName(abilityClass) + " because: ");
            e.printStackTrace();
        }

        return config;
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

    public static float getBaseRegenerationValue() {
        return HANDLER.getConfigData().get("Buffs").getAsJsonObject().get("Regenerate percent of HP per second").getAsFloat();
    }

    public static int getRegenerationTimeout() {
        return HANDLER.getConfigData().get("Buffs").getAsJsonObject().get("Seconds between last damage received and start of regeneration").getAsInt();
    }

    public static JsonObject getSpawnTypeCompressionConfig() {
        return HANDLER.getConfigData().get("Spawn type").getAsJsonObject().get("COMPRESSION").getAsJsonObject();
    }

    public static JsonObject getSpawnTypeChosen() {
        return HANDLER.getConfigData().get("Spawn type").getAsJsonObject().get("CHOSEN").getAsJsonObject();
    }

}