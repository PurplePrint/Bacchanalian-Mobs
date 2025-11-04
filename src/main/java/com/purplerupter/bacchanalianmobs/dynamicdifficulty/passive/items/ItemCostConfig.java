package com.purplerupter.bacchanalianmobs.dynamicdifficulty.passive.items;

import com.google.gson.*;
import com.purplerupter.bacchanalianmobs.aaalib.config.ConfigConstants;
import com.purplerupter.bacchanalianmobs.aaalib.provider.entity.EntityPlayerDataProvider;
import com.purplerupter.bacchanalianmobs.aaalib.systems.multipliers.Multipliers;
import com.purplerupter.bacchanalianmobs.aaalib.systems.sequences.SequencesHandler;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.*;

import static com.purplerupter.bacchanalianmobs.BacchanalianMobs.debug;
import static com.purplerupter.bacchanalianmobs.aaalib.config.util.ArrayContains.arrayContains;
import static com.purplerupter.bacchanalianmobs.aaalib.config.util.defaultconfig.DefaultConfigCreator.createDefaultConfig;

// TODO копипаста кода из класса 'Conditions'
public class ItemCostConfig {

    private final File configPath;
    private static final String CONFIG_FILE_NAME = "difficulty_points_per_items.json";
    private JsonObject configData;

    public ItemCostConfig(File configDir) {
        configPath = new File(configDir, CONFIG_FILE_NAME);
        loadConfig();
    }

    private void loadConfig() {
        try {
            if (!configPath.exists()) {
                createDefaultConfig(CONFIG_FILE_NAME, configPath);
            }
            JsonParser parser = new JsonParser();
            configData = parser.parse(new FileReader(configPath)).getAsJsonObject();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // TODO нужно ли использовать его где-то?
    private void saveConfig() {
        try (FileWriter writer = new FileWriter(configPath)) {
            new GsonBuilder().setPrettyPrinting().create().toJson(configData, writer);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public double getItemCost(EntityPlayerMP player, String itemName, World world, int y, Set<String> playerStages, byte index) {
        JsonObject itemCostData = configData.getAsJsonObject("ItemCost");
        double totalCost = 0.0;

        Set<String> itemGroups = getItemGroups(itemName);
        if (itemGroups.isEmpty()) {
            return totalCost;
        }

        for (String group : itemGroups) {
            if (!itemCostData.has(group))
                continue;

            JsonObject groupData = itemCostData.getAsJsonObject(group);
            double cost = 0.0;

//            JsonElement costElement = groupData.get(ConfigConstants.PointsForItems.COST);
//            if (costElement.isJsonPrimitive()) {
//                cost = costElement.getAsDouble();
//
//            } else if (costElement.isJsonArray()) {
//                index += 2; // minimum SRP phase is -2, minimum index in array is 0
//                JsonArray costArray = costElement.getAsJsonArray();
//                if (index >= 0 && index < costArray.size()) {
//                    cost = costArray.get(index).getAsDouble();
//                } else {
//                    throw new IndexOutOfBoundsException("Invalid index for cost array: " + index);
//                }
//            }
            final EntityPlayerDataProvider playerData = EntityPlayerDataProvider.getProvider(player);
            if (SequencesHandler.isSequence(groupData, ConfigConstants.PointsForItems.COST)) {
                cost = SequencesHandler.getSequenceElement(
                        groupData, ConfigConstants.PointsForItems.COST, playerData
                ).getAsDouble();
            } else {
                cost = groupData.get(ConfigConstants.PointsForItems.COST).getAsDouble();
            }
            cost *= Multipliers.getMultiplierFromJsonRule(groupData, ConfigConstants.PointsForItems.COST, playerData);

            JsonArray dimensionRules = groupData.getAsJsonArray("ChangeByDimension");
            for (JsonElement ruleElement : dimensionRules) {
                final JsonObject rule = ruleElement.getAsJsonObject();
                if (doesDimensionRuleApply(player, rule, world, y)) {
//                    cost = applyOperation(cost, rule.get("operation").getAsString(), rule.get("amount").getAsDouble());
                    double amount;
                    if (SequencesHandler.isSequence(rule, ConfigConstants.PointsForItems.AMOUNT)) {
                        amount = SequencesHandler.getSequenceElement(
                                rule, ConfigConstants.PointsForItems.AMOUNT, playerData
                        ).getAsDouble();
                    } else {
                        amount = rule.get(ConfigConstants.PointsForItems.AMOUNT).getAsDouble();
                    }
                    amount *= Multipliers.getMultiplierFromJsonRule(rule, ConfigConstants.PointsForItems.AMOUNT, playerData);
                    cost = applyOperation(cost, rule.get(ConfigConstants.PointsForItems.OPERATION).getAsString(), amount);
                }
            }

            JsonArray stageRules = groupData.getAsJsonArray("ChangeByGameStage");
            for (JsonElement ruleElement : stageRules) {
                final JsonObject rule = ruleElement.getAsJsonObject();
                if (doesStageRuleApply(rule, playerStages)) {
//                    cost = applyOperation(cost, rule.get("operation").getAsString(), rule.get("amount").getAsDouble());
                    double amount;
                    if (SequencesHandler.isSequence(rule, ConfigConstants.PointsForItems.AMOUNT)) {
                        amount = SequencesHandler.getSequenceElement(
                                rule, ConfigConstants.PointsForItems.AMOUNT, playerData
                        ).getAsDouble();
                    } else {
                        amount = rule.get(ConfigConstants.PointsForItems.AMOUNT).getAsDouble();
                    }
                    amount *= Multipliers.getMultiplierFromJsonRule(rule, ConfigConstants.PointsForItems.AMOUNT, playerData);
                    cost = applyOperation(cost, rule.get(ConfigConstants.PointsForItems.OPERATION).getAsString(), amount);
                }
            }

            totalCost += cost;
        }

        return totalCost;
    }

    private Set<String> getItemGroups(String itemName) {
        JsonObject itemGroups = configData.getAsJsonObject("ItemGroups");
        Set<String> matchingGroups = new HashSet<>();

        for (Map.Entry<String, JsonElement> entry : itemGroups.entrySet()) {
            JsonArray items = entry.getValue().getAsJsonArray();
            for (JsonElement item : items) {
                // TODO сделать так же по ID мода, а не только по ID предмета
                if (item.getAsString().equals(itemName)) {
                    matchingGroups.add(entry.getKey());
                }
            }
        }
        return matchingGroups;
    }

    private boolean doesDimensionRuleApply(final EntityPlayerMP player, final JsonObject rule, final World world, final int y) {
        boolean allDimensions = false;
        boolean matchDimension = true;

        if (rule.has("Dimensions")) {
            if (debug) { System.out.println("That rule has Dimensions!"); }

            try {
                if (rule.get("Dimensions").getAsString().equals("ALL")) {
                    if (debug) { System.out.println("That rule applies to all dimensions"); }
//                    return true;
                    allDimensions = true;
                }

            } catch (Exception e) {}

            if (!allDimensions) {
                final JsonArray dimensionIDs;
                try {
                    dimensionIDs = rule.get("Dimensions").getAsJsonArray();

                } catch (Exception e) {
                    if (debug) { System.out.println("Error! The 'Dimensions' is not json array. It is " + rule.get("Dimensions")); }
                    e.printStackTrace();
                    return false;
                }

                short currentDimension = (short) world.provider.getDimension();
                if (debug) { System.out.println("The player dimension is: " + currentDimension + ", the Dimensions from config is: " + dimensionIDs); }

                boolean arrayContains = arrayContains(dimensionIDs, currentDimension);
                if (arrayContains) {
                    if (debug) { System.out.println("Match"); }
//                return true;
                    matchDimension = true;

                } else {
                    if (debug) { System.out.println("Dimension check failed!"); }
                    matchDimension = false;
                }
            }

            if (!allDimensions && !matchDimension) {
                // Оптимизация
                return false;
            }
        }

        boolean allBiomes = false;
        boolean matchBiome = true;

        if (rule.has("Biomes")) {
            if (debug) { System.out.println("That rule has 'Biomes'!"); }

            try {
                if (rule.get("Biomes").getAsString().equals("ALL")) {
                    if (debug) { System.out.println("That condition applies to all biomes"); }
//                    return true;
                    allBiomes = true;
                }

            } catch (Exception e) {}

            if (!allBiomes) {
                final JsonArray biomeIDs;
                try {
                    biomeIDs = rule.get("Biomes").getAsJsonArray();

                } catch (Exception e) {
                    if (debug) { System.out.println("Error! The biomeIDs is not json array. It is " + rule.get("Biomes")); }
                    e.printStackTrace();
                    return false;
                }

                final BlockPos pos = new BlockPos(player.posX, player.posY, player.posZ);
                String currentBiome = player.world.getBiome(pos).getRegistryName().toString();
                if (debug) { System.out.println("The player biome is: " + currentBiome + ", the biomeIDs from config is: " + biomeIDs); }
                boolean arrayContains = arrayContains(biomeIDs, currentBiome);
                if (arrayContains) {
                    if (debug) { System.out.println("Match!"); }
//                return true;
                    matchBiome = true;

                } else {
                    if (debug) { System.out.println("Biomes check failed!"); }
//            return false;
                    matchBiome = false;
                }
            }

            if (!allBiomes && !matchBiome) {
                // Оптимизация
                return false;
            }
        }

        final int[] yRange = parseYRange(rule.getAsJsonArray("yRange"));
        boolean matchYRange = (yRange[0] <= y && y <= yRange[1]);

        return (matchDimension || allDimensions)
                && (matchBiome || allBiomes)
                && matchYRange;
    }

//    private boolean containsBiome(String biome, String[] biomes) {
//        for (String b : biomes) {
//            if (b.equals(biome)) return true;
//        }
//        return false;
//    }

    private boolean doesStageRuleApply(JsonObject rule, Set<String> playerStages) {
//        String stage = rule.get("stage").getAsString();
//        boolean hasStage = gameStageHaveOrNot(stage);
//
//        if ((hasStage && playerStages.contains(stage)) || (!hasStage && !playerStages.contains(stage))) {
//            return true;
//        }
//        return false;

        JsonArray gameStagesArray = rule.getAsJsonArray("stages");

        List<String> hasStages = new ArrayList<>();
        List<String> hasNotStages = new ArrayList<>();
        for (int i = 0; i < gameStagesArray.size(); i++) {
            String stage = gameStagesArray.get(i).getAsString();
            if (debug) { System.out.println("stage " + stage + "..."); }

//                if (stage.startsWith("+")) {
//                    hasStages.add(stage.substring(1));
////                    if (debug) { System.out.println("must have"); }
//                } else if (stage.startsWith("-")) {
//                    hasNotStages.add(stage.substring(1));
////                    if (debug) { System.out.println("must have not"); }
//                }
            if (stage.startsWith("-")) {
                hasNotStages.add(stage.substring(1));
//                    if (debug) { System.out.println("must have"); }
            } else if (stage.startsWith("+")) {
                hasStages.add(stage.substring(1));
//                    if (debug) { System.out.println("must have not"); }
            } else {
                // Ни плюса, ни минуса не указано. Значит, по умолчанию это плюс
                hasStages.add(stage);
            }
        }
        if (debug) { System.out.println("Player must have stages: " + hasStages); }
        if (debug) { System.out.println("Player must have not stages: " + hasNotStages); }

        for (String stage : hasNotStages) {
            if (playerStages.contains(stage)) {
                return false;
            }
        }

        for (String stage : hasStages) {
            if (!playerStages.contains(stage)) {
                return false;
            }
        }

        return true;
    }

    private int[] parseYRange(JsonArray rangeArray) {
        int minY = rangeArray.get(0).getAsString().equals("x") ? Integer.MIN_VALUE : rangeArray.get(0).getAsInt();
        int maxY = rangeArray.get(1).getAsString().equals("x") ? Integer.MAX_VALUE : rangeArray.get(1).getAsInt();
        return new int[]{minY, maxY};
    }

//    private boolean gameStageHaveOrNot(String stageString) {
//        return stageString.startsWith("+");
//    }

    private static double applyOperation(double cost, String operation, double amount) {
        switch (operation) {
            case "ADD":
                return cost + amount;
            case "MULT":
                return cost * amount;
            default:
                return cost;
        }
    }
}
