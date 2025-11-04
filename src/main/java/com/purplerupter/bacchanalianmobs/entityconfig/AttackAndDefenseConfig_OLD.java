package com.purplerupter.bacchanalianmobs.entityconfig;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.purplerupter.bacchanalianmobs.aaalib.config.util.ProcessElementOrArray;
import com.purplerupter.bacchanalianmobs.aaalib.systems.conditions.Conditions;
import com.purplerupter.bacchanalianmobs.dynamicdifficulty.utils.CappedDifficultyScale;
import it.unimi.dsi.fastutil.floats.FloatOpenHashSet;
import net.minecraft.entity.Entity;

import java.io.File;
import java.io.FileReader;
import java.util.List;
import java.util.Map;

import static com.purplerupter.bacchanalianmobs.BacchanalianMobs.debug;
import static com.purplerupter.bacchanalianmobs.aaalib.config.util.defaultconfig.DefaultConfigCreator.createDefaultConfig;
import static com.purplerupter.bacchanalianmobs.etc.MobList.isMobInList;

public class AttackAndDefenseConfig_OLD {
    private static final String attackAndDefenseConfigFileName = "attack_and_defense_config.json";
    private static File attackAndDefenseConfigPath;
    private JsonObject configData;
    private Gson gson;

    public AttackAndDefenseConfig_OLD(File configDir) {
        attackAndDefenseConfigPath = new File(configDir, attackAndDefenseConfigFileName);
        this.gson = new GsonBuilder().setPrettyPrinting().create();
        loadConfig();
    }

    private void loadConfig() {
        if (!attackAndDefenseConfigPath.exists()) {
            createDefaultConfig(attackAndDefenseConfigFileName, attackAndDefenseConfigPath);
        }
        try (FileReader reader = new FileReader(attackAndDefenseConfigPath)) {
            if (debug) { System.out.println("try to parse..."); }
            this.configData = gson.fromJson(reader, JsonObject.class);
            if (debug) { System.out.println("success"); }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public JsonObject getAllConfigOffense() {
        return this.configData.getAsJsonObject("MobOffense");
    }

    public JsonObject getAllConfigDefense() {
        return this.configData.getAsJsonObject("MobDefense");
    }

    // Raid content
    public JsonObject getSpecificRule(String section, String ruleName, byte index, Entity entity, boolean useConditions) {
        if (configData.has(section)) {
            for (Map.Entry<String, JsonElement> entry : configData.getAsJsonObject(section).entrySet()) {

                if (entry.getKey().equals(ruleName)) {
//                    if (debug) { System.out.println("Find the " + ruleName + " rule in " + section + " section of AttackAndDefense config."); }
                    if (entry.getValue().getAsJsonObject().has("Conditions") && useConditions) {
                        if (Conditions.checkConditions( entry.getValue().getAsJsonObject().get("Conditions").getAsJsonObject(), entity )) {
                            return processRule(entry, index);
                        }
                    }
                    return processRule(entry, index);
                }

            }
        }
        if (debug && !useConditions) { System.out.println("Find nothing!"); }
        if (debug && useConditions) { System.out.println("Conditions not passed for this rule"); }
        return null;
    }

    public JsonObject getMobOffenseRule(List<String> processedRules, String mobID, Entity entity, byte index) {
        return getRule("MobOffense", processedRules, mobID, entity, index);
    }

    public JsonObject getMobDefenseRule(List<String> processedRules, String mobID, Entity entity, byte index) {
        return getRule("MobDefense", processedRules, mobID, entity, index);
    }

    private JsonObject getRule(String section, List<String> processedRules, String mobID, Entity entity, byte index) {

        int rulesCount = configData.getAsJsonObject(section).entrySet().size();
        int ruleIndex = 0;
        boolean lastRule = false;

        if (configData.has(section)) {
//            if (debug) { System.out.println("has section and it is: " + section); }

            for (Map.Entry<String, JsonElement> entry : configData.getAsJsonObject(section).entrySet()) {
//                if (debug) { System.out.println("'for'..."); }
                ruleIndex++;
//                if (debug) { System.out.println("that rule element is: " + entry); }

                if (ruleIndex >= rulesCount) {
                    if (debug) { System.out.println("This is the last rule from config"); }
                    lastRule = true;
                }

                String ruleName = entry.getKey().toString();
                if (debug) { System.out.println("The AttackAndDefense rule name is: " + ruleName); }
                if (processedRules != null && !processedRules.isEmpty()) {
                    if (processedRules.contains(ruleName)) {
                        if (debug) { System.out.println("The rule " + ruleName + " already processed. Skip it"); }
                        continue;
                    }
                }

                JsonObject rule = entry.getValue().getAsJsonObject();
//                if (arrayContains(rule.get("Mob list").getAsJsonArray(), mobID)) {
                if (isMobInList(mobID, rule.get("Mob list").getAsString())) {
                    if (debug) { System.out.println("matchesMobID!"); }
                    if (Conditions.checkConditions(rule.getAsJsonObject("Conditions"), entity)) {

                        if (lastRule) {
                            rule.addProperty("Last rule", true);
                        }
                        rule.addProperty("Rule name", ruleName);

                        return processRule(rule, index);
                    }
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

    private JsonObject processRule(Map.Entry<String, JsonElement> entry, byte index) {
        JsonObject processedRule = processRule(entry.getValue().getAsJsonObject(), index);
        processedRule.addProperty("Rule name", entry.getKey());
        return processedRule;
    }

    private JsonObject processRule(JsonObject rule, byte index) {
        JsonObject processedRule = new JsonObject();
        if (rule.has("Damage")) {
            processedRule.add("Damage", processDamage(rule.getAsJsonObject("Damage"), index));
        }
        if (rule.has("Effects")) {
            processedRule.add("Effects", processEffect(rule.getAsJsonObject("Effects"), index));
        }
        if (rule.has("Conditions")) {
            processedRule.add("Conditions", rule.getAsJsonObject("Conditions"));
        }
        if (rule.has("Multipliers")) {
            processedRule.add("Multipliers", rule.getAsJsonObject("Multipliers"));
        }
        if (rule.has("Rule name")) {
            processedRule.addProperty("Rule name", rule.get("Rule name").getAsString());
        }
        return processedRule;
    }

    private JsonObject processEffect(JsonObject source, byte index) {
        JsonObject result = new JsonObject();
        for (Map.Entry<String, JsonElement> entry : source.entrySet()) {
            String key = entry.getKey();
            JsonElement value = entry.getValue();

            if (value.isJsonObject()) {
                JsonObject nestedObject = value.getAsJsonObject();
                JsonObject processedNested = new JsonObject();

                for (Map.Entry<String, JsonElement> nestedEntry : nestedObject.entrySet()) {
                    String nestedKey = nestedEntry.getKey();
                    JsonElement nestedValue = nestedEntry.getValue();

                    if (nestedValue.isJsonArray() && nestedValue.getAsJsonArray().size() == 13) {
                        processedNested.addProperty(nestedKey, nestedValue.getAsJsonArray().get(index).getAsInt());
                    } else {
                        processedNested.add(nestedKey, nestedValue);
                    }
                }

                result.add(key, processedNested);
            } else {
                result.add(key, value);
            }
        }
        return result;
    }

    private JsonObject processDamage(JsonObject source, byte index) {
        JsonObject result = new JsonObject();
        for (Map.Entry<String, JsonElement> entry : source.entrySet()) {
            String key = entry.getKey();
            JsonElement value = entry.getValue();
            if (value.isJsonArray() && value.getAsJsonArray().size() == 13) {
                result.addProperty(key, value.getAsJsonArray().get(index).getAsInt());
            } else {
                result.add(key, value);
            }
        }
        return result;
    }

//    public static List<Float> getMultipliersForRule(JsonObject multipliersConfig, float playerDifficulty, byte phaseIndex) {
    public static FloatOpenHashSet getMultipliersForRule(
            final JsonObject multipliersConfig, float playerDifficulty, final byte phaseIndex
    ) {
//        List<Float> multipliers = new ArrayList<>();
        final FloatOpenHashSet multipliers = new FloatOpenHashSet();
        if (multipliersConfig.has("Multipliers")) {
            if (playerDifficulty > 0) {

                for (Map.Entry<String, JsonElement> entry : multipliersConfig.get("Multipliers").getAsJsonObject().entrySet()) {
//                    float difficultyMin = entry.getValue().getAsJsonObject().get("DifficultyMin").getAsFloat();
//                    if (playerDifficulty > difficultyMin) {
//                        float difficultyMax = entry.getValue().getAsJsonObject().get("DifficultyMax").getAsFloat();
//                        playerDifficulty = Math.min(playerDifficulty, difficultyMax);
//                        float targetDifficulty = entry.getValue().getAsJsonObject().get("TargetDifficulty").getAsFloat();
//                        JsonArray phaseArray = entry.getValue().getAsJsonObject().get("TargetAmount").getAsJsonArray();
//                        float targetAmountForPhase = getAmountForPhase(phaseArray, phaseIndex);
//                        if (targetAmountForPhase != Float.MIN_VALUE) {
//                            float multiplier = playerDifficulty / targetDifficulty;
//                            multipliers.add(multiplier);
//
//                        } else if (debug) { System.out.println("WARNING: Unable to get" +
//                                " SRParasites phase-specific amount from array: " + phaseArray); }
//                    }

                    final float difficultyMax = entry.getValue().getAsJsonObject().get("DifficultyMax").getAsFloat();
                    final float difficultyMin = entry.getValue().getAsJsonObject().get("DifficultyMin").getAsFloat();
                    final float targetDifficulty = entry.getValue().getAsJsonObject().get("TargetDifficulty").getAsFloat();
//                    final float targetAmount = entry.getValue().getAsJsonObject().get("TargetAmount").getAsFloat();

                    final JsonElement floatOrFloatArray = entry.getValue().getAsJsonObject().get("TargetAmount");
                    final float targetAmount = ProcessElementOrArray.processFloatOrFloatArray(floatOrFloatArray, phaseIndex);

                    final float lowestCap = entry.getValue().getAsJsonObject().get("LowestMultiplier").getAsFloat();
                    final float highestCap = entry.getValue().getAsJsonObject().get("HighestMultiplier").getAsFloat();

                    final float multiplier = CappedDifficultyScale.scaleCapped(
                            difficultyMax, difficultyMin, targetDifficulty, playerDifficulty, targetAmount,
                            lowestCap, highestCap
                    );
                    multipliers.add(multiplier);
                }

            }
        }

        return multipliers;
    }

//    public static float getAmountForPhase(final JsonArray array, final byte phaseIndex) {
//        if (array.size() == 13) {
//            if (array.get(phaseIndex).isJsonPrimitive()) {
//                return array.get(phaseIndex).getAsFloat();
//            }
//        }
//
//        return Float.MIN_VALUE;
//    }

}