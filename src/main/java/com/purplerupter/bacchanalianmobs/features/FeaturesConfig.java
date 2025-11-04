package com.purplerupter.bacchanalianmobs.features;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.purplerupter.bacchanalianmobs.aaalib.systems.conditions.Conditions;
import net.minecraft.entity.EntityLivingBase;

import java.io.File;
import java.io.FileReader;
import java.util.ArrayList;
import java.util.Map;
import java.util.Set;

import static com.purplerupter.bacchanalianmobs.BacchanalianMobs.debug;
import static com.purplerupter.bacchanalianmobs.aaalib.config.util.defaultconfig.DefaultConfigCreator.createDefaultConfig;
import static com.purplerupter.bacchanalianmobs.etc.MobList.isMobInList;

public class FeaturesConfig {

    private static final String CONFIG_FILE_NAME = "Features.json";
    private static File configPath;
    private static final Gson gson = new GsonBuilder().setPrettyPrinting().create();

    private static JsonObject featuresConfig;
    private static final ArrayList<String> containMobsFeatures = new ArrayList<>();

    public FeaturesConfig(File configDir) {
        configPath = new File(configDir, CONFIG_FILE_NAME);
        if (!configPath.exists()) {
            createDefaultConfig(CONFIG_FILE_NAME, configPath);
        }
        loadConfig();
    }

    private void loadConfig() {
        try (FileReader reader = new FileReader(configPath)) {
            if (debug) { System.out.println("try to parse..."); }
            featuresConfig = gson.fromJson(reader, JsonObject.class);
            if (debug) { System.out.println("success"); }

            parseConfig();

        } catch (Exception e) { e.printStackTrace(); }
    }

    private void parseConfig() {
        for (Map.Entry<String, JsonElement> ruleEntry : featuresConfig.get("Rules").getAsJsonObject().entrySet()) {
            if (ruleEntry.getValue().getAsJsonObject().has("Mob list")) {
//                for (JsonElement mob1 : ruleEntry.getValue().getAsJsonObject().get("Mob list").getAsJsonArray()) {
//
//                    if (!containMobsFeatures.contains(mob1.toString())) {
//                        containMobsFeatures.add(mob1.toString());
//                    }
//                }
                // TODO бесполезный код, т.к. containMobsFeatures нигде более не используется
//                final String listName = ruleEntry.getValue().getAsJsonObject().get("Mob list").getAsString();
//                final List<String> mobList = getAllMobsFromList(listName);
//                final List<String> modIDs = getAllModIDsFromList(listName);
//
//                if (modIDs != null && !modIDs.isEmpty()) {
//                    for (String mobID : modIDs) {
//                        String mobMod = mobID.split(":")[0];
//                        if (mobMod == null)
//                            continue;
//
//                    }
//                }
//
//                if (mobList != null && !mobList.isEmpty()) {
//                    for (String mobID : mobList) {
//                        if (!containMobsFeatures.contains(mobID)) {
//                            containMobsFeatures.add(mobID);
//                        }
//                    }
//                }

            } else { System.out.println("Error: a rule from the Features config has no 'Mob list'! It is: " + ruleEntry); }
        }

        if (debug) { System.out.println("The features config file is: " + featuresConfig); }
    }

//    public static JsonObject getFeaturesRule(List<String> processedRules, String mobID, EntityLivingBase entity) {
    public static JsonObject getFeaturesRule(Set<String> processedRules, String mobID, EntityLivingBase entity) {
        int rulesCount = featuresConfig.getAsJsonObject("Rules").entrySet().size();
        int ruleIndex = 0;
        boolean lastRule = false;

//        System.out.println("IN SECOND METHOD, THE LIST IS: " + processedRules); // TODO remove

        for (Map.Entry<String, JsonElement> entry : featuresConfig.getAsJsonObject("Rules").entrySet()) {
            if (debug) { System.out.println("'for'..."); }
            ruleIndex++;

            if (ruleIndex >= rulesCount) {
                if (debug) { System.out.println("This is the last rule from config"); }
                lastRule = true;
            }

            String ruleName = entry.getKey().toString();
            if (debug) { System.out.println("The Features Config rule name is: " + ruleName); }
//            System.out.println("The list of processed rules is: " + processedRules); // TODO remove
            if (processedRules != null && !processedRules.isEmpty()) {
                if (processedRules.contains(ruleName)) {
                    if (debug) { System.out.println("The rule " + ruleName + " already processed. Skip it"); }
                    continue;
                }
            }

            JsonObject ruleObject = entry.getValue().getAsJsonObject();
//            JsonArray mobs = ruleObject.getAsJsonArray("Mob list");

//            if (arrayContains(mobs, mobID)) {
            if (isMobInList(mobID, ruleObject.get("Mob list").getAsString())) {
                boolean passed = false;
                if (ruleObject.has("Conditions")) {
                    if (Conditions.checkConditions(ruleObject.getAsJsonObject("Conditions"), entity)) {
                        if (debug) { System.out.println("Conditions passed for a Features rule"); }
                        passed = true;
                    }
                } else {
                    passed = true;
                }

                if (passed) {
                    JsonObject features = ruleObject.getAsJsonObject("Features");

                    if (lastRule) {
                        features.addProperty("Last rule", true);
                    }
                    features.addProperty("Rule name", ruleName);

                    return features;

                } else {
                    if (debug) { System.out.println("Conditions not passed for a Features rule"); }
                }
            }
        }

        return null;
    }

}
