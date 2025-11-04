package com.purplerupter.bacchanalianmobs.aaalib.systems.conditions;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import com.purplerupter.bacchanalianmobs.BMobsConstants;
import com.purplerupter.bacchanalianmobs.BacchanalianMobs;
import com.purplerupter.bacchanalianmobs.aaalib.cache.data.entity.CachedEntityData;
import com.purplerupter.bacchanalianmobs.aaalib.cache.data.entity.CachedPlayerData;
import com.purplerupter.bacchanalianmobs.aaalib.config.ConfigConstants;
import com.purplerupter.bacchanalianmobs.aaalib.debug.Crash;
import com.purplerupter.bacchanalianmobs.aaalib.provider.entity.EntityDataProvider;
import com.purplerupter.bacchanalianmobs.aaalib.provider.entity.EntityPlayerDataProvider;
import com.purplerupter.bacchanalianmobs.aaalib.systems.targetplayer.GetTargetPlayer;
import com.purplerupter.bacchanalianmobs.dynamicdifficulty.DifficultyConfig;
import com.purplerupter.bacchanalianmobs.dynamicdifficulty.DynamicDifficulty;
import com.purplerupter.bacchanalianmobs.dynamicdifficulty.utils.NearbyDifficulty;
import com.purplerupter.bacchanalianmobs.etc.CommonConfig;
import com.purplerupter.bacchanalianmobs.etc.debug.DebugMessages;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.BlockPos;

import javax.annotation.Nullable;
import java.util.*;

import static com.purplerupter.bacchanalianmobs.BacchanalianMobs.debug;
import static com.purplerupter.bacchanalianmobs.aaalib.config.util.ArrayContains.arrayContains;
import static com.purplerupter.bacchanalianmobs.aaalib.systems.targetplayer.GetTargetPlayer.getTargetPlayerData;
import static com.purplerupter.bacchanalianmobs.etc.utils.DimensionTimeTracker.TIME_SPENT_TAG;

public class Conditions {

    public static final class Constants{
        public static final String CHANCE = "chance";
        public static final String DIMENSIONS = "Dimensions";
        public static final String BIOMES = "Biomes";
        public static final String Y_RANGE = "yRange";
        public static final String SRP_PHASES = "Phases";
        public static final String STAGES = "stages";
        public static final String TIME = "time";
        public static final String DIFFICULTY = "difficulty";
    }

    @Deprecated
    public static boolean checkConditions(final JsonObject json, final Entity entity) {
        return checkConditions(json, EntityDataProvider.getProvider(entity));
    }

    /**
     * @param json
     * может быть как самим разделом 'Conditions', так и любым правилом, содержащим раздел условий. Оба варианта сработают.
     */
    public static boolean checkConditions(final JsonObject json, final EntityDataProvider entity) {
        if (json.has(ConfigConstants.CONDITIONS)) {
            return checkConditions(json.get(ConfigConstants.CONDITIONS).getAsJsonObject(), entity, false);

        } else {
            return checkConditions(json, entity, false);
        }
    }

//    public static boolean checkConditions(final JsonObject conditions, final Entity entity, final boolean entityIsThePlayer) {
    public static boolean checkConditions(final JsonObject conditions, final EntityDataProvider entity, final boolean entityIsThePlayer) {
//        return checkConditions(conditions, entity, null, entityIsThePlayer);
//        return checkConditions(conditions, entity, getTargetPlayerData(entity), entityIsThePlayer);
        if (invalidOrMissingConditionSection(conditions)) {
            /*
            Если раздел с условиями отсутствует или заполнен неправильно (пустой)
            - нечего проверять, проверка условий всегда возвращает "Да"
             */
            return true;

        } else {
            return checkConditions(conditions, entity, getTargetPlayerData(entity), entityIsThePlayer);
        }
    }

    private static boolean invalidOrMissingConditionSection(final JsonObject conditions) {
        if (conditions == null)
            return true;
        if (conditions.entrySet().isEmpty())
            return true;
//        if (!conditions.has(ConfigConstants.CONDITIONS) || (!hasAnyConditionRule(conditions)))
        if (!hasAnyConditionRule(conditions))
            return true;

        return false;
    }

    private static boolean hasAnyConditionRule(final JsonObject conditions) {
        return conditions.has(Constants.CHANCE)
                || conditions.has(Constants.DIMENSIONS) || conditions.has(Constants.BIOMES) || conditions.has(Constants.Y_RANGE)
                || conditions.has(Constants.SRP_PHASES) || conditions.has(Constants.STAGES)
                || conditions.has(Constants.DIFFICULTY) || conditions.has(Constants.TIME);
    }

    public static boolean checkConditions(
            final JsonObject conditions, final Entity entity, final @Nullable CachedPlayerData targetPlayerData,
            final boolean entityIsThePlayer
    ) {
//        return checkConditions(conditions, CachedEntityData.getCacheFromEntity(entity), targetPlayerData, entityIsThePlayer);
        return checkConditions(conditions, EntityDataProvider.getProvider(entity), targetPlayerData, entityIsThePlayer);
    }

    public static boolean checkConditions(
            final JsonObject conditions, final CachedEntityData entityData,
            final boolean entityIsThePlayer
    ) {
        return checkConditions(conditions, entityData, null, entityIsThePlayer);
    }

    public static boolean checkConditions(
            final JsonObject conditions, final CachedEntityData entityData
    ) {
        return checkConditions(
                conditions,
                entityData,
                GetTargetPlayer.getTargetPlayerData(entityData), // TODO этот метод используется в т.ч. для получения дефолтной сложности, а оно в принципе нужно только когда нет целевого игрока
                false
        );
    }

    public static boolean checkConditions(
//            final JsonObject conditions, final CachedEntityData entityData,
//            final @Nullable CachedPlayerData targetPlayerData, final boolean entityIsThePlayer
            final JsonObject conditions, final EntityDataProvider entityData,
            final @Nullable EntityPlayerDataProvider targetPlayerData, final boolean entityIsThePlayer
    ) {
        if (debug) { System.out.println("checkConditions..."); }
        if (debug) { System.out.println(conditions); }

        if (conditions == null) {
            if (debug) { System.out.println("Conditions object is null. Nothing to check - return true"); }
            return true;
        }

        for (Map.Entry<String, JsonElement> entry : conditions.entrySet()) {
            if (debug) { System.out.println("Checking conditions for a one of groups..."); }
            JsonObject conditionSet = entry.getValue().getAsJsonObject();

            if (!checkRandom(conditionSet)) continue;
            if (!checkDimensions(conditionSet, entityData)) continue;
            if (!checkBiomes(conditionSet, entityData, targetPlayerData, entityIsThePlayer)) continue;
            if (!checkYRange(conditionSet, entityData, targetPlayerData, entityIsThePlayer)) continue;

            if (BacchanalianMobs.srParasitesIntegration) {
                if (!checkPhase(conditionSet, entityData, targetPlayerData, entityIsThePlayer)) continue;
            }

            if (BacchanalianMobs.gameStagesIntegration) {
                if (!checkStages(conditionSet, entityData, entityIsThePlayer)) continue;
            }

            if (!checkDifficulty(conditionSet, entityData, entityIsThePlayer)) continue;
            if (!checkTime(conditionSet, entityData, entityIsThePlayer)) continue;

            if (debug) { System.out.println("All conditions return true or not processed!"); }
            return true;
        }
        if (debug) { System.out.println("All conditions return false. Conditions check failed!"); }
        return false;
    }

    private static boolean checkRandom(JsonObject conditionSet) {
        if (debug) { System.out.println("checkRandom..."); }
        if (conditionSet.has(Constants.CHANCE)) {
            if (debug) { System.out.println("That condition group has 'chance'!"); }
            Random random = new Random();
            int chance = conditionSet.get(Constants.CHANCE).getAsInt();
            if (debug) { System.out.println("The chance from config is: " + chance); }
            int randomNumber = random.nextInt(100);
            if (debug) { System.out.println("A random number from 0 to 100 is: " + randomNumber); }
            return (randomNumber < chance);
        }
        return true;
    }

//    private static boolean checkDimensions(final JsonObject conditionSet, final CachedEntityData entityData) {
    private static boolean checkDimensions(final JsonObject conditionSet, final EntityDataProvider entityData) {
        if (debug) { System.out.println("checkDimensions..."); }
        if (conditionSet.has(Constants.DIMENSIONS)) {
            if (debug) { System.out.println("That condition group has Dimensions!"); }

            try {
                if (conditionSet.get(Constants.DIMENSIONS).getAsString().equals("ALL")) {
                    if (debug) { System.out.println("That condition applies to all dimensions"); }
                    return true;
                }

            } catch (Exception e) {}

            JsonArray dimensionIDs;
            try {
                dimensionIDs = conditionSet.get(Constants.DIMENSIONS).getAsJsonArray();

            } catch (Exception e) {
                if (debug) { System.out.println("Error! The 'Dimensions' is not json array. It is " + conditionSet.get(Constants.DIMENSIONS)); }
                e.printStackTrace();
                return false;
            }

//            short currentDimension = (short) entity.getEntityWorld().provider.getDimension();
            short currentDimension = (short) entityData.getDimensionID();
            if (debug) { System.out.println("The entity dimension is: " + currentDimension + ", the Dimensions from config is: " + dimensionIDs); }


            boolean arrayContains = arrayContains(dimensionIDs, currentDimension);
            if (arrayContains) {
                if (debug) { System.out.println("The entity " + entityData + " dimension is " + currentDimension + ", and it equals to one of dimension from the 'Dimensions' condition!"); }
                return true;
            }

            if (debug) { System.out.println("The entity " + entityData + " dimension is " + currentDimension + ", and the 'Dimensions' list does not match.");
                System.out.println("Dimension condition failed!"); }
            return false;
        }
        return true;
    }

//    private static boolean checkBiomes(JsonObject conditionSet, Entity entity, @Nullable CachedPlayerData playerData, boolean entityIsThePlayer) {
    private static boolean checkBiomes(
            final JsonObject conditionSet,
//            final CachedEntityData entityData, final @Nullable CachedPlayerData playerData, final boolean entityIsThePlayer
            final EntityDataProvider entityData, final @Nullable EntityPlayerDataProvider playerData, final boolean entityIsThePlayer
    ) {
        if (debug) { System.out.println("checkBiomes..."); }
        if (conditionSet.has(Constants.BIOMES)) {
            if (debug) { System.out.println("That condition group has 'Biomes'!"); }

            try {
                if (conditionSet.get(Constants.BIOMES).getAsString().equals("ALL")) {
                    if (debug) { System.out.println("That condition applies to all biomes"); } return true;
            } } catch (Exception e) {}

            JsonArray biomeIDs;
            try {
                biomeIDs = conditionSet.get(Constants.BIOMES).getAsJsonArray();
            } catch (Exception e) {
                if (debug) { System.out.println("Error! The biomeIDs is not json array. It is " + conditionSet.get(Constants.BIOMES)); }
                e.printStackTrace();
                return false;
            }

//            BlockPos pos = new BlockPos(entity.posX, entity.posY, entity.posZ);
            final BlockPos pos;
            String currentBiome;
            boolean usePlayerBiome = CommonConfig.alternativeBiomeCheck;
            if (entityIsThePlayer) {
                usePlayerBiome = false; // в этом случае - 'entity' здесь это уже Entity игрока
            }
            if (usePlayerBiome) {
                if (debug) { System.out.println("Alternative biome checking mode: use player biome instead of entity."); }

                if (playerData == null) {
                    if (debug) { System.err.println("Unable to get data of the target player"); }
                    Crash.crashGameIfAllowed();
//                    pos = entityData.position;
                    currentBiome = entityData.getBiomeName(); // TODO
                } else {
//                    pos = playerData.position;
                    currentBiome = playerData.getBiomeName();
                }

//                final CachedPlayerData actualPlayerData;
//                if (playerData != null) {
//                    actualPlayerData = playerData;
//                } else {
//                    actualPlayerData = WorldCachedPlayersData.get();
//                }
//                currentBiome = actualPlayerData.biomeName;

            } else {
//                pos = new BlockPos(entity);
//                pos = entityData.position;
                currentBiome = entityData.getBiomeName();
            }

            if (debug) { System.out.println("The entity biome is: " + currentBiome + ", the biomeIDs from config is: " + biomeIDs); }
            final boolean arrayContains = arrayContains(biomeIDs, currentBiome);
            if (arrayContains) {
                if (debug) { System.out.println("The entity " + entityData.toString() + " biome is " + currentBiome + ", and it equals to one of biomes from the 'Biomes' condition!"); }
                return true;
            }

            if (debug) { System.out.println("The entity " + entityData.toString() + " biome is " + currentBiome + ", and the biomeIDs list does not match.");
            System.out.println("Biome condition failed!"); }
            return false;
        }
        return true;
    }

//    private static boolean checkYRange(JsonObject conditionSet, CachedEntityData entityData, @Nullable CachedPlayerData targetPlayerData, boolean isRaid) {
    private static boolean checkYRange(
            final JsonObject conditionSet, final EntityDataProvider entityData,
            final @Nullable EntityPlayerDataProvider targetPlayerData, final boolean isRaid
    ) {
        if (debug) { System.out.println("checkYRange..."); }
        if (conditionSet.has(Constants.Y_RANGE)) {
            if (debug) { System.out.println("That condition group has yRange!"); }
            JsonArray yRange = conditionSet.get(Constants.Y_RANGE).getAsJsonArray();
            short yMin = 0;
            short yMax = 255;
            try {
                yMin = yRange.get(0).getAsShort();
                if (debug) { System.out.println("The first (minimum) Y coordinate in that Y Range condition successfully parsed as a short number"); }
            } catch (NumberFormatException e1) {
                if (debug) { System.out.println("The first (minimum) Y coordinate in that Y Range condition is not a number. Try to parse it as 'x' (minimum value)..."); }
                try {
                    if (yRange.get(0).getAsString().equals("x")) {
                        if (debug) { System.out.println("Apply the minimum value (0) to the first Y coordinate in that Y Range"); }
                        yMin = 0;
                    } else {
                        if (debug) { System.out.println("Wrong config! The first (minimum) Y coordinate in that Y Range condition is not a number and not the 'x' (minimum value)!"); }
                    }
                } catch (Exception e2) {
                    if (debug) { System.out.println("The first (minimum) Y coordinate in that Y Range is not a String. Error!"); }
                }
            }
            try {
                yMax = yRange.get(1).getAsShort();
                if (debug) { System.out.println("The second (maximum) Y coordinate in that Y Range condition successfully parsed as a short number"); }
            } catch (NumberFormatException e1) {
                if (debug) { System.out.println("The second (maximum) Y coordinate in that Y Range condition is not a number. Try to parse it as 'x' (maximum value)..."); }
                try {
                    if (yRange.get(1).getAsString().equals("x")) {
                        if (debug) { System.out.println("Apply the maximum value (255) to the second Y coordinate in that Y Range"); }
                        yMax = 255;
                    } else {
                        if (debug) { System.out.println("Wrong config! The second (maximum) Y coordinate in that Y Range condition is not a number and not the 'x' (maximum value)!"); }
                    }
                } catch (Exception e2) {
                    if (debug) { System.out.println("The second (maximum) Y coordinate in that Y Range is not a String. Error!"); }
                }
            }
            if (debug) { System.out.println("The yMin is: " + yMin + ", the yMax is: " + yMax); }
            if (debug) { System.out.println("Y coordinate of the entity is: " + entityData.getPosY()); }
            if (entityData.getPosY() > BMobsConstants.WORLD_HIGHEST_Y) {
                if (debug) { System.out.println("Achtung! The entity is out of the build limit: Y coordinate is " + entityData.getPosY() + " and it's above 255!"); }
                if (debug) { System.out.println("Any Y Range condition is always FALSE for such huge Y coordinate!"); }
            }

//            return entity.posY >= yMin && entity.posY <= yMax;
            int posY;
            if (!isRaid && targetPlayerData != null) {
                // Entity - это не игрок, и данные целевого игрока определены
                posY = targetPlayerData.getPosY();
            } else {
                // Сущность - это игрок, либо сущность это моб и данные целевого игрока имеются
                posY = entityData.getPosY();
            }

            return posY >= yMin && posY <= yMax;
        }
        return true;
    }

//    private static boolean checkPhase(JsonObject conditionSet, Entity entity, @Nullable CachedPlayerData targetPlayerData, boolean isRaid) {
//    private static boolean checkPhase(JsonObject conditionSet, CachedEntityData entityData, @Nullable CachedPlayerData targetPlayerData, boolean isRaid) {
    private static boolean checkPhase(
            final JsonObject conditionSet, final EntityDataProvider entityData,
            final @Nullable EntityPlayerDataProvider targetPlayerData, final boolean isRaid
    ) {
        // TODO CachedPlayerData здесь - это задел на будущее, потому что мод SRPMixins делает фазы эволюции зависимыми от местности или игрока, а не просто от мира

        if (debug) { System.out.println("checkPhase..."); }
        if (conditionSet.has(Constants.SRP_PHASES)) {
            if (debug) { System.out.println("That condition group has phase!"); }

//            if (conditionSet.get("Phases").getAsString().equals("ALL")) {
            if (conditionSet.get(Constants.SRP_PHASES).getAsJsonArray().size() == 1) {
                if (conditionSet.get(Constants.SRP_PHASES).getAsJsonArray().get(0).getAsString().equals("ALL")) {
                    if (debug) { System.out.println("That condition applies to all phases."); }
                    return true;
                }
            }

            JsonArray phases;
            try {
                phases = conditionSet.get(Constants.SRP_PHASES).getAsJsonArray();
            } catch (Exception e) {
                if (debug) { System.out.println("Error! The Phases is not json array. It is " + conditionSet.get(Constants.SRP_PHASES)); } e.printStackTrace();
                return false;
            }

//            byte phase = getCurrentPhase(entity);
            byte phase = entityData.getEvolutionPhase(); // TODO
            boolean arrayContains = arrayContains(phases, phase);
            if (arrayContains) {
                if (debug) { System.out.println("The evolution phase in entity dimension is: " + phase + ", and it's match for one of phase from 'Phases' condition"); }
                return true;
            }
        }
        if (debug) { System.out.println("That condition group has no Phase condition. Phase condition return true!"); }
        return true;
    }

//    private static boolean checkStages(JsonObject conditionSet, CachedEntityData entityData, boolean entityIsThePlayer) {
    private static boolean checkStages(
            final JsonObject conditionSet, final EntityDataProvider entityData, final boolean entityIsThePlayer
    ) {
        if (debug) { System.out.println("checkStages..."); }
        if (conditionSet.has(Constants.STAGES)) {
            if (debug) { System.out.println("That condition group has stages!"); }
            JsonArray gameStagesArray = conditionSet.getAsJsonArray(Constants.STAGES);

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

            // TODO сократить количество вызовов, передавая весь List<> целиком
            for (String stage : hasNotStages) {
                if (!entityIsThePlayer) {
                    if (GameStageCondition_new.isGameStageNearby_new(entityData, stage)) {
                        if (debug) { System.out.println("A player in the small radius (server-side render distance) near the entity have a stage " + stage + " that (s)he should not have"); }
                        if (debug) { System.out.println("Stage condition failed"); }
                        return false;
                    }
                } else {
                    // Для проверки профилей рейда проверяется сам игрок, а не сущности поблизости
                    if (entityData instanceof EntityPlayerDataProvider) {
                        if ( ((EntityPlayerDataProvider) entityData).getGameStages().contains(stage) ) {
                            return false;
                        }

                    } else {
                        DebugMessages.cachedDataIsNotPlayer(entityData);
                        return false;
                    }
                }
            }

            boolean hasStagesBoolean;
            if (!entityIsThePlayer) {
                hasStagesBoolean = GameStageCondition_new.isGameStageNearby_new(entityData, hasStages);
            } else {
                // Для проверки профилей рейда проверяется сам игрок, а не сущности поблизости
                if (entityData instanceof EntityPlayerDataProvider) {
                    hasStagesBoolean = ((EntityPlayerDataProvider) entityData).getGameStages().containsAll(hasStages);

                } else {
                    if (debug) { System.err.println("'entityIsThePlayer' is true, but this " + CachedEntityData.class.getSimpleName()
                            + " is not instance of " + CachedPlayerData.class.getSimpleName()); }
//                    if (CommonConfig.debugCrashGame) {
//                        Crash.crashGame();
//                    }
                    Crash.crashGame();
                    return false;
                }
            }

            if (hasStagesBoolean) {
                if (debug) { System.out.println("A player in the small radius (server-side render distance) near the entity have all stages that (s)he should have"); }
                if (debug) { System.out.println("Stage condition passed!"); }
            } else {
                if (debug) { System.out.println("A player in the small radius (server-side render distance) near the entity have not one of stages that (s)he should have"); }
            }
            return hasStagesBoolean;

        }
        if (debug) { System.out.println("That condition group has no game stages. Stages condition return true!"); }
        return true;
    }

//    private static boolean checkTime(JsonObject conditionSet, CachedEntityData entityData, boolean isRaid) {
    private static boolean checkTime(
            final JsonObject conditionSet, final EntityDataProvider entityData, final boolean isRaid
    ) {
        if (debug) { System.out.println("checkTime..."); }
        return bigMethod(Constants.TIME, conditionSet, entityData, isRaid);
    }

//    private static boolean checkDifficulty(JsonObject conditionSet, CachedEntityData entityData, boolean isRaid) {
    private static boolean checkDifficulty(
            final JsonObject conditionSet, final EntityDataProvider entityData, final boolean isRaid
    ) {
        if (debug) { System.out.println("checkDifficulty..."); }
        return bigMethod(Constants.DIFFICULTY, conditionSet, entityData, isRaid);
    }

    private static boolean bigMethod(
//            final String type, final JsonObject conditionSet, final CachedEntityData entityData, final boolean isRaid
            final String type, final JsonObject conditionSet, final EntityDataProvider entityData, final boolean isRaid
    ) {
        if (debug) { System.out.println("Called a big method for check difficulty or time condition..."); }
        if (conditionSet.has(type)) {
            if (debug) { System.out.println("That condition group has " + type + "!"); }
            boolean validTypeConfig = true;  // Флаг для проверки корректности данных

            double typeDataMin = 0;
            double typeDataMax;
            if (type.equals(Constants.DIFFICULTY)) {
                if (debug) { System.out.println("The 'type' equals " + type + "."); }
                typeDataMax = DifficultyConfig.difficultyPointsMaximum;
            } else if (type.equals(Constants.TIME)) {
                if (debug) { System.out.println("The 'type' equals " + type + "."); }
                typeDataMax = Long.MAX_VALUE;
            } else {
                if (debug) { System.out.println("Error! The bigMethod call is not the difficulty and not the time! It's: " + type); }
                typeDataMax = 0;
                return false;
            }

            JsonArray typeDataRange = conditionSet.getAsJsonArray(type);
            if (typeDataRange.size() != 2) {
                if (debug) { System.out.println("Config file is wrong! The '" + type + "' condition is wrong, array size is not 2, it's not a range!"); }
                return false;
            }

            // The minimum value in a range
            if (typeDataRange.get(0).isJsonPrimitive()) {
                JsonPrimitive primitiveMin = typeDataRange.get(0).getAsJsonPrimitive();
                if (primitiveMin.isNumber()) {
                    typeDataMin = (type.equals(Constants.DIFFICULTY) ? primitiveMin.getAsDouble() : primitiveMin.getAsLong());
                    if (debug) { System.out.println("The minimum " + type + " value is: " + typeDataMin); }
                } else if (primitiveMin.isString()) {
                    String minValue = primitiveMin.getAsString();
                    if (minValue.equals("x")) {
                        typeDataMin = 0;
                        if (debug) { System.out.println("The first element in that " + type + " array is 'x', setting minimum value to 0."); }
                    } else {
                        if (debug) { System.out.println("Error! That " + type + " array in that condition is wrong! It's not a number and not the 'x' (the minimum value)! It's: " + primitiveMin); }
                        validTypeConfig = false;
                    }
                }
            } else {
                if (debug) { System.out.println("Error! " + typeDataRange.get(0) + ", the first element in that " + type + " array is not a primitive type."); }
                validTypeConfig = false;
            }

            // The maximum value in a range
            if (typeDataRange.get(1).isJsonPrimitive()) {
                JsonPrimitive primitiveMax = typeDataRange.get(1).getAsJsonPrimitive();
                if (primitiveMax.isNumber()) {
                    typeDataMax = (type.equals(Constants.DIFFICULTY) ? primitiveMax.getAsDouble() : primitiveMax.getAsLong());
                    if (debug) { System.out.println("The maximum " + type + " value is " + typeDataMax); }
                } else if (primitiveMax.isString()) {
                    String maxValue = primitiveMax.getAsString();
                    if (maxValue.equals("x")) {
                        if (debug) { System.out.println("The second element in that " + type + " array is 'x', setting maximum value to " + typeDataMax + "."); }
                    } else {
                        if (debug) { System.out.println("Error! That " + type + " array in that condition is wrong! It's not a number and not the 'x' (the maximum value)!"); }
                        validTypeConfig = false;
                    }
                }
            } else {
                if (debug) { System.out.println("Error! " + typeDataRange.get(1) + ", the second element in that " + type + " array is not a primitive type."); }
                validTypeConfig = false;
            }

            if (!validTypeConfig) {
                if (debug) { System.out.println("Invalid " + type + " values. Exiting check."); }
                return false;
            }

            Object playerTypeDataAmount = 0;

            if (isRaid) {
                if (entityData instanceof CachedPlayerData) {
                    return bigMethodPerPlayer((CachedPlayerData) entityData, type, playerTypeDataAmount, typeDataMin, typeDataMax);

                } else {
                    DebugMessages.cachedDataIsNotPlayer(entityData);
                    return false;
                }
            }

            // Check nearby players

//            List<EntityPlayerMP> nearbyPlayers = getNearbyPlayers(entity);
//            for (EntityPlayerMP player : nearbyPlayers) {
//                if (bigMethodPerPlayer(player, type, playerTypeDataAmount, typeDataMin, typeDataMax)) {
//                    return true;
//                }
//            }

//            final List<CachedPlayerData> nearbyPlayersData = NearbyPlayers_new.getNearbyPlayersData(entityData);
//            for (final CachedPlayerData playerData : nearbyPlayersData) {
//                if (bigMethodPerPlayer(playerData, type, playerTypeDataAmount, typeDataMin, typeDataMax)) {
//                    return true;
//                }
//            }

            if (type.equals(Constants.DIFFICULTY)) {
                final double difficultyPoints = NearbyDifficulty.getNearbyDifficulty(entityData, NearbyDifficulty.MODE_CONDITIONS);
                if (difficultyPoints >= typeDataMin && difficultyPoints <= typeDataMax) {
                    // TODO add debug
                    return true;
                }
            }

            if (type.equals(Constants.TIME)) {
                final long timeSpent = NearbyDifficulty.getNearbyTime(entityData, NearbyDifficulty.MODE_CONDITIONS); // TODO
                if (timeSpent >= typeDataMin && timeSpent <= typeDataMax) {
                    // TODO add debug
                    return true;
                }
            }

            return false;

        } else {
            if (debug) { System.out.println("That condition group has no " + type + " condition."); }
            return true;
        }
    }

//    private static boolean bigMethodPerPlayer(EntityPlayerMP player, String type, Object playerTypeDataAmount, double typeDataMin, double typeDataMax) {
    private static boolean bigMethodPerPlayer(final CachedPlayerData playerData, String type, Object playerTypeDataAmount, double typeDataMin, double typeDataMax) {
//        NBTTagCompound playerData = player.getEntityData();
//        NBTTagCompound persistentData;
//        final NBTTagCompound persistentData = playerData.persistent;
//        final NBTTagCompound persistentData = playerData.getPersistentNBT();

//        persistentData = playerData.getCompoundTag(EntityPlayer.PERSISTED_NBT_TAG);
//                    playerTypeDataAmount = persistentData.getDouble("PlayerDifficultyPoints");
        if (type.equals(Constants.DIFFICULTY)) {
            if (debug) { System.out.println("Try to get data from the NBT for the PlayerDifficultyPoints tag..."); }
//            playerTypeDataAmount = persistentData.getDouble(DynamicDifficulty.DIFFICULTY_POINTS_NBT_TAG);
            playerTypeDataAmount = playerData.readFromPersistentNBT(nbt -> nbt.getDouble(DynamicDifficulty.DIFFICULTY_POINTS_NBT_TAG));
            if (debug) { System.out.println("The amount of player's difficulty points is: " + playerTypeDataAmount); }
        } else if (type.equals(Constants.TIME)) {
            if (debug) { System.out.println("Try to get data from the NBT for the " + TIME_SPENT_TAG + " tag for the current dimension..."); }

//            updateTimeSpent(player); // TODO целесообразность, если время проведенное в игре обновляется каждый тик?
//            NBTTagCompound timeSpentTag = persistentData.getCompoundTag(TIME_SPENT_TAG);
            final Set<String> tags = playerData.readFromPersistentNBT(nbt -> nbt.getCompoundTag(TIME_SPENT_TAG).getKeySet());

//            for (String key : timeSpentTag.getKeySet()) {
            for (final String key : tags) {
//                if (debug) { System.out.println("The key is: " + key + " // The value is: " + timeSpentTag.getLong(key)); } // TODO debug spam
//                if (debug) { System.out.println("The player " + player + " // " + player.getName() + " is in dimension: " + player.dimension); }
//                if (debug) { System.out.println("The player " + playerData.name + " is in dimension: " + playerData.dimensionID); } // TODO debug spam
                short dimId = Short.parseShort(key);
                if (dimId == playerData.dimensionID) {
                    if (debug) { System.out.println("The player's dimension equals to a one of dimensions from NBT!"); }
//                    playerTypeDataAmount = timeSpentTag.getLong(key);
                    playerTypeDataAmount = playerData.readFromPersistentNBT(nbt -> nbt.getCompoundTag(TIME_SPENT_TAG).getLong(key));
                    if (debug) { System.out.println("The player " + playerData.name + " spent " + playerTypeDataAmount + " ticks in dimension " + dimId); }
                }
                if (debug) { System.out.println("The 'for' block of code is end"); }
            }
        }
        if (debug) { System.out.println("Player " + playerData.name + " has " + type + " amount: " + playerTypeDataAmount); }

        if ((type.equals(Constants.DIFFICULTY) ? (double)playerTypeDataAmount : (long)playerTypeDataAmount) >= (double)typeDataMin
                && (type.equals(Constants.DIFFICULTY) ? (double)playerTypeDataAmount : (long)playerTypeDataAmount) <= (double)typeDataMax) {
            if (debug) { System.out.println(type + " condition passed, return true!"); }
            return true;

        } else {
            if (debug) { System.out.println("Condition not passed: the 'playerTypeDataAmount' is: " + playerTypeDataAmount + ", it's not in the range between minimum " + typeDataMin + " and maximum " + typeDataMax); }
        }

        return false;
    }
}