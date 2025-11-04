package com.purplerupter.bacchanalianmobs.etc;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.purplerupter.bacchanalianmobs.BacchanalianMobs;
import com.purplerupter.bacchanalianmobs.aaalib.debug.Crash;

import javax.annotation.Nullable;
import java.io.File;
import java.io.FileReader;
import java.util.*;

import static com.purplerupter.bacchanalianmobs.BacchanalianMobs.debug;
import static com.purplerupter.bacchanalianmobs.aaalib.config.util.defaultconfig.DefaultConfigCreator.createDefaultConfig;

public class MobList {

    private static final String configFileName = "MobList.json";
    private static File mobListConfigPath;
    private static JsonObject configData;
    private static Gson gson;

    public static final Set<String> entitiesWithCustomNavigator = new HashSet<>();
    public static final Set<String> modIDsWithCustomNavigator = new HashSet<>();

    public static final Set<String> entitiesWithAsyncNavigator = new HashSet<>();
    public static final Set<String> modIDsWithAsyncNavigator = new HashSet<>();

    public static final Set<String> entitiesWithLadderAI = new HashSet<>();
    public static final Set<String> modIDsWithLadderAI = new HashSet<>();

    public MobList(File configDir) {
        mobListConfigPath = new File(configDir, configFileName);
        gson = new GsonBuilder().setPrettyPrinting().create();
        loadConfig();
    }

    private void loadConfig() {
        if (!mobListConfigPath.exists()) {
            createDefaultConfig(configFileName, mobListConfigPath);
        }
        try (FileReader reader = new FileReader(mobListConfigPath)) {
            if (debug) { System.out.println("try to parse..."); }
            configData = gson.fromJson(reader, JsonObject.class);
            if (debug) { System.out.println("success"); }
        } catch (Exception e) {
            e.printStackTrace();
        }

        if (configData.entrySet().isEmpty()) {
            return;
        }

        // Custom pathfinding
        for (Map.Entry<String, JsonElement> entry : configData.entrySet()) {
            boolean ladderClimbing = false;
            boolean betterPathfinding = false;
            boolean asyncNavigator = false;

            final JsonObject mobList = entry.getValue().getAsJsonObject();

            if (mobList.has("Better Pathfinding")) {
                if (mobList.get("Better Pathfinding").getAsBoolean()) {
                    betterPathfinding = true;
                }
            }

            if (mobList.has("Ladder Climbing")) {
                if (mobList.get("Ladder Climbing").getAsBoolean()) {
                    ladderClimbing = true;
                }
            }

            if (mobList.has("Async Navigator")) {
                if (mobList.get("Async Navigator").getAsBoolean()) {
                    asyncNavigator = true;
                }
            }

            if (mobList.has("ModIDs")) {
                for (JsonElement element : mobList.get("ModIDs").getAsJsonArray()) {

                    if (betterPathfinding) {
                        modIDsWithCustomNavigator.add(element.getAsString());
                    }
                    if (ladderClimbing) {
                        modIDsWithLadderAI.add(element.getAsString());
                    }
                    if (asyncNavigator) {
                        modIDsWithAsyncNavigator.add(element.getAsString());
                    }

                }
            }

            if (mobList.has("Entities")) {
                for (JsonElement element : mobList.get("Entities").getAsJsonArray()) {

                    if (betterPathfinding) {
                        entitiesWithCustomNavigator.add(element.getAsString());
                    }
                    if (ladderClimbing) {
                        entitiesWithLadderAI.add(element.getAsString());
                    }
                    if (asyncNavigator) {
                        entitiesWithAsyncNavigator.add(element.getAsString());
                    }

                }
            }

            // TODO code copy-paste here!
            if (mobList.has("Lists")) {
                final Set<String> processedLists = new HashSet<>();
                for (JsonElement listElement : mobList.get("Lists").getAsJsonArray()) {
                    final String listName = listElement.getAsString();
//                    processedLists.add(listName);
                    processNestedLists(
                            listName, processedLists,
                            betterPathfinding, asyncNavigator, ladderClimbing
                    );
                }
            }
        }
    }

    // TODO code copy-paste
    private static void processNestedLists(
            final String listName, final Set<String> processedLists,
            final boolean betterPathfinding, final boolean asyncNavigator, final boolean ladderClimbing
    ) {
        processedLists.add(listName);

        if (!configData.has(listName)) {
            return;
        }

        final JsonObject listContent = configData.get(listName).getAsJsonObject();

        if (listContent.has("ModIDs")) {
            for (final JsonElement modIDElement : listContent.get("ModIDs").getAsJsonArray()) {
                final String modID = modIDElement.getAsString();

                if (betterPathfinding) {
                    modIDsWithCustomNavigator.add(modID);
                }
                if (asyncNavigator) {
                    modIDsWithAsyncNavigator.add(modID);
                }
                if (ladderClimbing) {
                    modIDsWithLadderAI.add(modID);
                }
            }
        }

        if (listContent.has("Entities")) {
            for (final JsonElement entityElement : listContent.get("Entities").getAsJsonArray()) {
                final String entityID = entityElement.getAsString();

                if (betterPathfinding) {
                    entitiesWithCustomNavigator.add(entityID);
                }
                if (asyncNavigator) {
                    entitiesWithAsyncNavigator.add(entityID);
                }
                if (ladderClimbing) {
                    entitiesWithLadderAI.add(entityID);
                }
            }
        }

        if (listContent.has("Lists")) {
            for (final JsonElement nestedListElement : listContent.get("Lists").getAsJsonArray()) {
                final String nestedListName = nestedListElement.getAsString();

                if (processedLists.contains(nestedListName)) {
                    continue;
                }

//                processedLists.add(nestedListName);
                processNestedLists(
                        nestedListName, processedLists,
                        betterPathfinding, asyncNavigator, ladderClimbing
                );
            }
        }
    }

    public static boolean isMobInList(final String mobID, final String listName) {
        return isMobInList(mobID, listName, false);
    }

    public static boolean isMobInList(final String mobID, final String listName, final boolean generalBlackList) {
        return isMobInList(mobID, listName, generalBlackList, null);
    }

    public static boolean isMobInList(final String mobID, final String listName, final boolean generalBlackList, final @Nullable Set<String> processedListsArgument) {
        JsonObject list = null;
        try {
            list = configData.get(listName).getAsJsonObject();

        } catch (Exception e) {

        }

        if (list == null) {
            if (debug) { System.err.println("The list with name " + listName + " does not exist. Return false."); }
            Crash.crashGameIfAllowed();
            return false;
        }

        boolean blackList = false;
        if (!generalBlackList) {
            try {
                blackList = list.get("Blacklist").getAsBoolean();

            } catch (Exception e) {

            }
        }

        boolean containsByMod = false;
        boolean containsByEntity = false;
        boolean containsByList = false;
//        boolean isChild = false;

        if (list.has("Lists")) {
            // prevent infinite recursion
//            final Set<String> processedLists = new HashSet<>();
//            processedLists.add(listName);
//            if (processedListsArgument != null) {
//                processedLists.addAll(processedListsArgument);
//            }
            final Set<String> processedLists = processedListsArgument != null
                    ? new HashSet<>(processedListsArgument)
                    : new HashSet<>();
            processedLists.add(listName);

            for (final JsonElement element : list.getAsJsonArray("Lists")) {
                try {
                    final String embeddedListName = element.getAsString();
                    if (processedLists.contains(embeddedListName)) {
                        continue;
                    }

                    processedLists.add(embeddedListName);

                    if (isMobInList(mobID, embeddedListName, generalBlackList, processedLists)) {
//                        return true;
                        containsByList = true;
                        break;
                    }

                } catch (Exception e) {
                    continue;
                }
            }
        }

        if (!containsByList) {
            if (list.has("ModIDs")) {
                for (JsonElement element : list.getAsJsonArray("ModIDs")) {
                    try {
                        containsByMod = element.getAsString().equals(
                                mobID.split(":")[0]
                        );
                        if (containsByMod) {
                            break;
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            }
        }

        if (!containsByList && !containsByMod) {
            if (list.has("Entities")) {
                for (JsonElement element : list.getAsJsonArray("Entities")) {
                    try {
//                        System.out.println("Element: " + element.toString()); // TODO remove debug
                        containsByEntity = element.getAsString().equals(mobID);

                        // TODO проверить, является ли моб детской версией (для этого - принимать EntityLiving на вход)
//                        if (containsByEntity) {
//                            boolean requireChild = false;
//                            if (element.getAsString().split(":").length >= 3) {
//                                if (element.getAsString().split(":")[2].equals("child")) {
//                                    requireChild = true;
//                                }
//                            }
//                            if (requireChild) {
//                                if (!ChildEntities.isEntityChild()) {
//
//                                }
//                            }
//                        }

                        if (containsByEntity) {
                            break;
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            }
        }

        if (containsByList || containsByMod || containsByEntity) {
            if (generalBlackList)
                return true;

            if (debug) { System.out.println("Contains! Black list mod is: " + blackList + ", so the result is: " + !blackList); }
            return !blackList;
        }

        if (debug) { System.out.println("return false"); }
        return false;
    }

    public static List<String> getAllMobsFromList(final String listName) {
        List<String> listContent = new ArrayList<>();
        try {
//            if (configData == null) {
//                if (debug) { System.out.println("Config data is null!"); }
//                return null;
//            }

            JsonObject list = configData.get(listName).getAsJsonObject();
//            String result;

            if (list == null) {
                if (debug) { System.err.println("List is null!"); }
                return null;
            }

            if (!list.has("Entities") && !list.has("Lists")) {
                return null;
            }

            for (JsonElement element : list.get("Entities").getAsJsonArray()) {
                listContent.add(element.getAsString());
            }

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }

        return listContent;
    }

//    // TODO copy paste
//    public static List<String> getAllModIDsFromList(final String listName) {
//        List<String> listContent = new ArrayList<>();
//        try {
//            JsonObject list = configData.get(listName).getAsJsonObject();
//
//            if (list == null) {
//                if (debug) { System.err.println("List is null!"); }
//                return null;
//            }
//
//            if (!list.has("ModIDs") && !list.has("Lists")) {
//                return null;
//            }
//
//            for (JsonElement element : list.get("ModIDs").getAsJsonArray()) {
//                listContent.add(element.getAsString());
//            }
//
//        } catch (Exception e) {
//            e.printStackTrace();
//            return null;
//        }
//
//        return listContent;
//    }

    public static String getRandomMobFromList(String listName) {
        try {
            JsonObject list = configData.get(listName).getAsJsonObject();
            String result;

            if (!list.has("Entities")) {
                return null;
            }

            int index = BacchanalianMobs.random.nextInt(list.get("Entities").getAsJsonArray().size());
            result = list.get("Entities").getAsJsonArray().get(index).getAsString();
            return result;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public static boolean passForMob(final String mobId) {
        for (Map.Entry<String, JsonElement> entry : configData.entrySet()) {
            if (entry.getKey().equals("General Blacklist")) {
                return isMobInList(mobId, entry.getKey(), true);
            }
        }

        return false;
    }
}
