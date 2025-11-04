package com.purplerupter.bacchanalianmobs.entityconfig;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.purplerupter.bacchanalianmobs.aaalib.config.ConfigConstants;
import com.purplerupter.bacchanalianmobs.aaalib.provider.entity.EntityLivingBaseDataProvider;
import com.purplerupter.bacchanalianmobs.aaalib.systems.conditions.Conditions;
import com.purplerupter.bacchanalianmobs.aaalib.systems.multipliers.Multipliers;
import com.purplerupter.bacchanalianmobs.aaalib.systems.sequences.SequencesHandler;
import com.purplerupter.bacchanalianmobs.aaalib.util.math.IntFromFloatPlusOne;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLiving;

import java.io.File;
import java.io.FileReader;
import java.util.List;
import java.util.Map;

import static com.purplerupter.bacchanalianmobs.BacchanalianMobs.debug;
import static com.purplerupter.bacchanalianmobs.aaalib.config.util.defaultconfig.DefaultConfigCreator.createDefaultConfig;
import static com.purplerupter.bacchanalianmobs.etc.MobList.isMobInList;

public class PotionEffectsConfig {

    private static final String POTION_EFFECTS_FILE_NAME = "potion_effects.json";
    private static File potionEffectsConfigPath;
    private static JsonObject configData;
    private static Gson gson;

    public PotionEffectsConfig(File configDir) {
        potionEffectsConfigPath = new File(configDir, POTION_EFFECTS_FILE_NAME);
        gson = new GsonBuilder().setPrettyPrinting().create();
        loadConfig();
    }

    private static void loadConfig() {
        if (!potionEffectsConfigPath.exists()) {
            createDefaultConfig(POTION_EFFECTS_FILE_NAME, potionEffectsConfigPath);
        }
        try (FileReader reader = new FileReader(potionEffectsConfigPath)) {
            if (debug) { System.out.println("try to parse..."); }
            configData = gson.fromJson(reader, JsonObject.class);
            if (debug) { System.out.println("success"); }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static JsonObject getAllConfig() {
        return configData;
    }

    public static JsonObject getEffectsRule(List<String> processedRules, EntityLiving entity) {
//        byte index = (byte) (getCurrentPhase(entity) + 2);
        byte index;
        String mobID = EntityList.getKey(entity).toString();

        int rulesCount = configData.getAsJsonObject(ConfigConstants.RULES).entrySet().size();
        int ruleIndex = 0;
        boolean lastRule = false;

        for (Map.Entry<String, JsonElement> entry : configData.getAsJsonObject(ConfigConstants.RULES).entrySet()) {
            // TODO remove debug spam
//            if (debug) { System.out.println("'for'..."); }
            ruleIndex++;
//            if (debug) { System.out.println("that rule element is: " + entry); }

            if (ruleIndex >= rulesCount) {
//                if (debug) { System.out.println("This is the last rule from config"); }
                lastRule = true;
            }

            String ruleName = entry.getKey().toString();
//            if (debug) { System.out.println("The Effects rule name is: " + ruleName); }
            if (processedRules != null && !processedRules.isEmpty()) {
                if (processedRules.contains(ruleName)) {
//                    if (debug) { System.out.println("The rule " + ruleName + " already processed. Skip it"); }
                    continue;
                }
            }

            JsonObject rule = entry.getValue().getAsJsonObject();
//            if (arrayContains(rule.get("Mob list").getAsJsonArray(), mobID)) {
            if (isMobInList(mobID, rule.get("Mob list").getAsString())) {
                if (debug) { System.out.println("Matches MobID!"); }
                if (Conditions.checkConditions(rule.getAsJsonObject("Conditions"), entity)) {

                    if (lastRule) {
                        rule.addProperty("Last rule", true);
                    }
                    rule.addProperty("Rule name", ruleName);

                    return processRule(rule, EntityLivingBaseDataProvider.getProvider(entity));
                }
            }
        }

        if (lastRule) {
            JsonObject lastRuleObject = new JsonObject();
            lastRuleObject.addProperty("Last rule EMPTY", true);
            return lastRuleObject;
        }

        return null;
    }

//    private static JsonObject processRule(JsonObject rule, byte index) {
    private static JsonObject processRule(JsonObject rule, final EntityLivingBaseDataProvider entity) {
        JsonObject processedRule = new JsonObject();
        boolean addName = false;
        String name = "DEFAULT";
        if (rule.has("Rule name")) {
            addName = true;
            name = rule.get("Rule name").getAsString();
        }
        if (rule.has("Effects")) {
            rule = rule.get("Effects").getAsJsonObject();
        }
        if (debug) { System.out.println(rule); }
//        processedRule = processByIndex(rule, index);
        processedRule = processRuleActual(rule, entity);
        if (addName) {
            processedRule.addProperty("Rule name", name);
        }

        return processedRule;
    }

    private static JsonObject processRuleActual(JsonObject rule, final EntityLivingBaseDataProvider entity) {
        JsonObject returnObject = new JsonObject();
        for (Map.Entry<String, JsonElement> entry : rule.entrySet()) {

            String effectID = "DEFAULT";
            short amplifier = ConfigConstants.EffectsIngameData.DEFAULT_AMPLIFIER;
            int duration = ConfigConstants.EffectsIngameData.DEFAULT_DURATION;
            boolean infinite = false;
            JsonObject entryObject = entry.getValue().getAsJsonObject();
            if (entryObject.has(ConfigConstants.Effects.EFFECT_ID)) {
                effectID = entry.getValue().getAsJsonObject().get(ConfigConstants.Effects.EFFECT_ID).getAsString();
            }

            if (entryObject.has(ConfigConstants.Effects.LEVEL)) {
//                if (entryObject.get("Level").isJsonArray()
//                        && entryObject.get("Level").getAsJsonArray().size() == 13) {
//                    amplifier = entryObject.get("Level").getAsJsonArray().get(index).getAsShort();
//                } else {
//                    amplifier = entryObject.get("Level").getAsShort();
//                }
                // Это число будет уменьшено на 1 в EntityConfigSpawnHandler (обработчике событий спавна мобов).
                // Правило "level = amplifier + 1" не нарушено.
                if (SequencesHandler.isSequence(entryObject, ConfigConstants.Effects.LEVEL)) {
                    amplifier = SequencesHandler.getSequenceElement(entryObject, ConfigConstants.Effects.LEVEL, entity).getAsShort();
                } else {
                    amplifier = entryObject.get(ConfigConstants.Effects.LEVEL).getAsShort(); // NPE here
                }
                amplifier = (short) IntFromFloatPlusOne.getIntFromDouble(
                        Math.max(1, amplifier) * Multipliers.getMultiplierFromJsonRule(
                                entryObject, ConfigConstants.Effects.LEVEL, entity
                        )
                );
            }

            if (entryObject.has(ConfigConstants.Effects.INFINITE)) {
                infinite = true;
            }
            else { if (entryObject.has(ConfigConstants.Effects.DURATION)) {
//                if (entryObject.get(ConfigConstants.Effects.DURATION).isJsonArray()
//                        && entryObject.get(ConfigConstants.Effects.DURATION).getAsJsonArray().size() == 13) {
//                    duration = entryObject.get(ConfigConstants.Effects.DURATION).getAsJsonArray().get(index).getAsInt();
//                }
                if (SequencesHandler.isSequence(entryObject, ConfigConstants.Effects.DURATION)) {
                    duration = SequencesHandler.getSequenceElement(entryObject, ConfigConstants.Effects.DURATION, entity).getAsInt();
                } else {
                    duration = entryObject.get(ConfigConstants.Effects.DURATION).getAsInt();
                }
                duration = IntFromFloatPlusOne.getIntFromDouble(
                        Math.max(1, duration) * Multipliers.getMultiplierFromJsonRule(
                                entryObject, ConfigConstants.Effects.DURATION, entity
                        )
                );
            }
            }

            JsonObject object = new JsonObject();
            object.addProperty(ConfigConstants.Effects.LEVEL, amplifier);
            if (infinite) {
                object.addProperty(ConfigConstants.Effects.INFINITE, true);
            } else {
                object.addProperty(ConfigConstants.Effects.DURATION, duration);
            }

            returnObject.add(effectID, object);
        }

        // TODO debug spam
//        System.out.println("The returnable Json object is: ");
//        System.out.println(returnObject);
        return returnObject;
    }
}
