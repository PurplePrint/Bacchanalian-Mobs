package com.purplerupter.bacchanalianmobs.raid.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.purplerupter.bacchanalianmobs.aaalib.provider.entity.EntityDataProvider;
import com.purplerupter.bacchanalianmobs.aaalib.systems.conditions.Conditions;
import net.minecraft.entity.Entity;
import net.minecraftforge.fml.common.Loader;

import java.io.File;
import java.io.FileReader;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static com.purplerupter.bacchanalianmobs.BacchanalianMobs.debug;
import static com.purplerupter.bacchanalianmobs.aaalib.config.util.defaultconfig.DefaultConfigCreator.createDefaultConfig;
import static com.purplerupter.bacchanalianmobs.etc.MobList.getAllMobsFromList;
import static com.purplerupter.bacchanalianmobs.raid.conditions.RaidConditions.checkRaidSpecificConditions;

public class RaidConfigHandler {

    public static final List<String> profileNames = new ArrayList<>();

//    private static final String raidConfigFileName = "Raid_Profiles.json";
    private static final String raidConfigFileName = "RaidProfiles.json";
    private static File raidConfigPath;
    private JsonObject configData;
    private Gson gson;

    public RaidConfigHandler(File configDir) {
        raidConfigPath = new File(configDir, raidConfigFileName);
        this.gson = new GsonBuilder().setPrettyPrinting().create();
        loadConfig();
    }

    private void loadConfig() {
        if (!raidConfigPath.exists()) {
            createDefaultConfig(raidConfigFileName, raidConfigPath);
        }
        try (FileReader reader = new FileReader(raidConfigPath)) {
            if (debug) { System.out.println("try to parse..."); }
            this.configData = gson.fromJson(reader, JsonObject.class);
            if (debug) { System.out.println("success"); }
        } catch (Exception e) {
            e.printStackTrace();
        }

        for (Map.Entry<String, JsonElement> profileEntry : this.configData.entrySet()) {
            profileNames.add(profileEntry.getKey());
            if (debug) { System.out.println("Profile with name " + profileEntry.getKey() + " was added to the list"); }
        }
    }

//    public List<String> getMatchedProfiles(Entity entity, World world, int raidNumber) {
    public List<String> getMatchedProfiles(Entity entity, int raidNumber) {
//        byte evolutionPhase = 2; // Без установленного мода та же запись как и для 0 фазы
//        if (BacchanalianMobs.srParasitesIntegration) {
//            evolutionPhase = SRPSaveData.get(world).getEvolutionPhase(world.provider.getDimension()); // TODO -2
//        }
        List<String> returnList = new ArrayList<>();
        for (Map.Entry<String, JsonElement> profileEntry : this.configData.entrySet()) {
            if (debug) { System.out.println("that profile element is: " + profileEntry); }

            JsonObject profileJson = profileEntry.getValue().getAsJsonObject();
            if (profileJson == null) {
                System.err.println("Unable to parse this profile element as JsonObject!");
                return null;
            }
            if (!profileJson.has("Mob spawn")) {
                System.err.println("Invalid config: the 'Mob spawn' is missing!");
                return null;
            }

            // Если в сборке отсутствуют моды, добавляющие мобов, которые указаны в этом профиле - пропустить
            boolean shouldUse = false;

            for (final Map.Entry<String, JsonElement> e1 : profileJson.get("Mob spawn").getAsJsonObject().entrySet()) {
                if (!e1.getValue().getAsJsonObject().has("Mob list")) {
                    continue;
                }

                final String mobListName = e1.getValue().getAsJsonObject().get("Mob list").getAsString();
                // TODO здесь нельзя указывать ModID! Это не проверка условий, а указание КОНКРЕТНЫХ мобов для спавна. Я прав?
//                List<String> modIDs = getAllModIDsFromList(mobListName);
                List<String> entities = getAllMobsFromList(mobListName);
                if (entities == null || entities.isEmpty()) {
                    continue;
                }

                int successCounter = 0;
                for (final String entityFromList : entities) {

                    final String[] split = entityFromList.split(":");
                    if (split == null)
                        continue;
                    if (split.length != 2)
                        continue;
                    if (split[0] == null || split[1] == null)
                        continue;

                    final String modID = split[0];
                    if (!Loader.isModLoaded(modID)) {
                        // Проблема конфига и/или модпака: мобы в списке присутствуют, но необходимые модификации не добавлены
                        continue;
                    }

                    successCounter += 1;
                }

                if (successCounter == 0) {
                    continue;
                }

                // TODO реализовать дополнительную логику, проверяющую количество. А не просто ' == 0' или ' >= 1', как сейчас.
                shouldUse = true;
            }

            if (!shouldUse) {
                System.err.println("Cannot use this profile: many mobs listed in it are not available in this modpack (no mods)!");
                continue;
            }

            if (debug) { System.out.println("Check raid-specific conditions..."); }
            if (checkRaidSpecificConditions(profileJson, entity, raidNumber)) {
                if (debug) { System.out.println("Raid-specific conditions passed"); }
                if (debug) { System.out.println("Check conditions..."); }
//                if (Conditions.checkConditions(profileJson.getAsJsonObject("Conditions"), entity, true)) {
                if (Conditions.checkConditions(profileJson.getAsJsonObject("Conditions"), EntityDataProvider.getProvider(entity), true)) {
                    if (debug) { System.out.println("Both conditions are passed. Element will be added."); }
                    returnList.add(profileEntry.getKey());

                } else {
                    if (debug) { System.out.println("Conditions not passed"); }
                }
            } else {
                if (debug) { System.out.println("Raid-specific conditions not passed"); }
            }

        }

        if (debug) { System.out.println("Count of elements in returnList is: " + returnList.size()); }
        return returnList;
    }

    public JsonObject getProfileConfigByName(String profileName) {
        for (Map.Entry<String, JsonElement> entry : this.configData.entrySet()) {
            if (entry.getKey().equals(profileName)) {
                return entry.getValue().getAsJsonObject();
            }
        }
        System.out.println("Profile name is: " + profileName);
        System.out.println("Find nothing");
        return null;
    }

    public JsonObject getLordModifierFromSpecificMobSpawn(String profileName, String mobSpawnName) {
        for (Map.Entry<String, JsonElement> entry : this.configData.entrySet()) {
            if (entry.getKey().equals(profileName)) {

                for (Map.Entry<String, JsonElement> mobSpawn : entry.getValue().getAsJsonObject()
                        .get("Mob spawn").getAsJsonObject().entrySet()) {
                    if (mobSpawn.getKey().equals(mobSpawnName)) {

                        try {
                            return mobSpawn.getValue().getAsJsonObject()
                                    .get("Modifiers").getAsJsonObject()
                                    .get("Lord").getAsJsonObject();

                        } catch (Exception e) {
                            return null;
                        }

                    }
                }

            }
        }

        return null;
    }

//    private JsonObject processProfile(JsonObject profile, byte index) {
//        if (profile.has("Modifiers")) {
//            JsonObject modifiers = profile.getAsJsonObject("Modifiers");
//            if (modifiers.has("MobOffense rules")) {
//
//            }
//        }
//    }
}
