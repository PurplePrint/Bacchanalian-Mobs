package com.purplerupter.bacchanalianmobs.aaalib.systems.multipliers;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.purplerupter.bacchanalianmobs.aaalib.config.ConfigConstants;
import com.purplerupter.bacchanalianmobs.aaalib.provider.entity.EntityLivingBaseDataProvider;
import com.purplerupter.bacchanalianmobs.aaalib.provider.entity.EntityPlayerDataProvider;
import com.purplerupter.bacchanalianmobs.aaalib.systems.sequences.SequencesHandler;
import com.purplerupter.bacchanalianmobs.aaalib.util.math.IntFromFloatPlusOne;
import com.purplerupter.bacchanalianmobs.dynamicdifficulty.utils.NearbyDifficulty;
import net.minecraft.entity.EntityLivingBase;

import java.util.Map;

import static com.purplerupter.bacchanalianmobs.BacchanalianMobs.debug;
import static com.purplerupter.bacchanalianmobs.raid.scheduler.tick.RaidSchedulerTick.TOTAL_RAID_COUNT_FOR_PLAYER;

public class Multipliers {
    public static final byte MODE_DEFAULT;
    public static final byte MODE_RAID_SPAWN;
    public static final byte MODE_LORD;

    static {
        byte inc = 0;
        MODE_DEFAULT = inc++;
        MODE_RAID_SPAWN = inc++;
        MODE_LORD = inc++;
    }

    public static final double DEFAULT_MULTIPLIER = 1D;

    private static MultipliersConfigHandler configHandler;

    public Multipliers(final MultipliersConfigHandler instance) {
        configHandler = instance;
    }

    public static double getMultiplierFromJsonRule(final JsonObject rule, final String parameterName, final EntityLivingBase entity) {
        return getMultiplierFromJsonRule(rule, parameterName, EntityLivingBaseDataProvider.getProvider(entity), MODE_DEFAULT);
    }

    public static double getMultiplierFromJsonRule(final JsonObject rule, final String parameterName, final EntityLivingBase entity, final byte multiplierMode) {
        return getMultiplierFromJsonRule(rule, parameterName, EntityLivingBaseDataProvider.getProvider(entity), multiplierMode);
    }

    public static double getMultiplierFromJsonRule(
            final JsonObject rule, final String parameterName, final EntityLivingBaseDataProvider entity
    ) {
        return getMultiplierFromJsonRule(rule, parameterName, entity, MODE_DEFAULT);
    }

    public static double getMultiplierFromJsonRule(
            final JsonObject rule, final String parameterName, final EntityLivingBaseDataProvider entity, final byte multiplierMode
    ) {
        if (rule.has(parameterName)) {

//            final String multipliersName = ConfigConstants.MULTIPLIERS_PREFIX + parameterName;
            final String multipliersName = getMultipliersParameterName(parameterName);
            if (rule.has(multipliersName) && rule.get(multipliersName).isJsonArray()) {

                final JsonArray multipliersForParameter = rule.get(multipliersName).getAsJsonArray();
                if (multipliersForParameter != null && multipliersForParameter.size() > 0) {

                    return getMultiplierFromJsonRule(multipliersForParameter, entity, multiplierMode);
                }
            }
        }

        return DEFAULT_MULTIPLIER;
    }

//    public static double getMultiplierFromJsonRule(final JsonArray multiplierNamesRaw, final EntityLivingBase entity) {
    public static double getMultiplierFromJsonRule(
            final JsonArray multiplierNamesRaw, final EntityLivingBaseDataProvider entity, final byte multiplierMode
    ) {
        final String[] names = new String[multiplierNamesRaw.size()];

        try {
            for (int i = 0; i < multiplierNamesRaw.size(); i++) {
                names[i] = multiplierNamesRaw.get(i).getAsString();
            }

        } catch (Exception e) {
            printParsingError(e);
            return DEFAULT_MULTIPLIER;
        }

        return getMultiplierFromJsonRule(names, entity, multiplierMode);
    }

    // TODO общий утилитарный класс
    private static void printParsingError(final Exception e) {
        if (debug) {
            System.err.println("Unable to parse this " + JsonArray.class.getSimpleName() + ". Stack trace:");
            e.printStackTrace();
        }
    }

//    public static double getMultiplierFromJsonRule(final String[] multiplierNames, final EntityLivingBase entity) {
    public static double getMultiplierFromJsonRule(final String[] multiplierNames, final EntityLivingBaseDataProvider entity, final byte multiplierMode) {
        double mult = DEFAULT_MULTIPLIER;

        for (final String multiplierRuleNameRaw : multiplierNames) {
            if (multiplierRuleNameRaw == null || multiplierRuleNameRaw.isEmpty()) {
                continue;
            }

            mult *= getSingleMultiplier(multiplierRuleNameRaw, entity, multiplierMode);
        }

        return mult;
    }

    public static double getSingleMultiplier(final String multiplierRuleNameRaw, final EntityLivingBaseDataProvider entity, final byte multiplierMode) {
        double mult = DEFAULT_MULTIPLIER;

        final String multiplierRuleName;
        final EnumMultiplierOperation operation;
        final char charFirst = multiplierRuleNameRaw.charAt(0);
        if (charFirst == EnumMultiplierOperation.MULTIPLICATION.getActualName_Char()
                || charFirst == EnumMultiplierOperation.DIVISION.getActualName_Char()) {
            multiplierRuleName = multiplierRuleNameRaw.substring(1);
            operation = EnumMultiplierOperation.getOperationFromChar(charFirst);

        } else {
            multiplierRuleName = multiplierRuleNameRaw;
            operation = EnumMultiplierOperation.defaultOperation();
        }

        final JsonObject multiplierRule = MultipliersConfigHandler.getMultiplierByName(multiplierRuleName);
        if (multiplierRule == null || multiplierRule.entrySet().isEmpty())
            return mult;

        if (!configHandler.appliedByConditions(multiplierRule, entity)) {
            return mult;
        }

        if (multiplierRule.has(ConfigConstants.Multiplier.SIMPLE)) {

            for (final Map.Entry<String, JsonElement> entrySimple : multiplierRule.get(ConfigConstants.Multiplier.SIMPLE).getAsJsonObject().entrySet()) {
                final JsonObject aSimpleRule = entrySimple.getValue().getAsJsonObject();

                if (!configHandler.appliedByConditions(aSimpleRule, entity)) {
                    continue;
                }

                final double simpleMultiplier = aSimpleRule.get(ConfigConstants.Multiplier.MULTIPLIER).getAsDouble();
                mult = operation.process(mult, simpleMultiplier);
//                    mult *= simpleMultiplier;
            }
        }

        if (multiplierRule.has(ConfigConstants.Multiplier.SEQUENCE)) {

            for (final Map.Entry<String, JsonElement> entrySequence : multiplierRule.get(ConfigConstants.Multiplier.SEQUENCE).getAsJsonObject().entrySet()) {
                final JsonObject aSequenceRule = entrySequence.getValue().getAsJsonObject();

                if (!configHandler.appliedByConditions(aSequenceRule, entity)) {
                    continue;
                }

                final JsonElement elementInSequence = SequencesHandler.getSequenceElement(aSequenceRule, ConfigConstants.Multiplier.MULTIPLIER, entity);

//                    mult *= elementInSequence.getAsDouble();
                mult = operation.process(mult, elementInSequence.getAsDouble());
            }
        }

        if (multiplierRule.has(ConfigConstants.Multiplier.SCALE_BY_DIFFICULTY)) {

            for (final Map.Entry<String, JsonElement> entry : multiplierRule.get(ConfigConstants.Multiplier.SCALE_BY_DIFFICULTY).getAsJsonObject().entrySet()) {
                final JsonObject aDifficultyScaleRule = entry.getValue().getAsJsonObject();

                if (!configHandler.appliedByConditions(aDifficultyScaleRule, entity)) {
                    continue;
                }

                double difficulty = NearbyDifficulty.getNearbyDifficulty(entity, NearbyDifficulty.MODE_MULTIPLIERS);

                if (aDifficultyScaleRule.has(ConfigConstants.DIFFICULTY_MIN)) {
                    if (difficulty < aDifficultyScaleRule.get(ConfigConstants.DIFFICULTY_MIN).getAsDouble()) {
                        continue;
                    }
                }

                if (aDifficultyScaleRule.has(ConfigConstants.DIFFICULTY_MAX)) {
                    difficulty = Math.min(difficulty, aDifficultyScaleRule.get(ConfigConstants.DIFFICULTY_MAX).getAsDouble());
                }

                double difficultyMultiplier = difficulty / aDifficultyScaleRule.get(ConfigConstants.TARGET_DIFFICULTY).getAsDouble();

                if (aDifficultyScaleRule.has(ConfigConstants.Multiplier.SCALE_MAX)) {
                    difficultyMultiplier = Math.min(difficultyMultiplier, aDifficultyScaleRule.get(ConfigConstants.Multiplier.SCALE_MAX).getAsDouble());
                }

                if (aDifficultyScaleRule.has(ConfigConstants.Multiplier.SCALE_MIN)) {
                    difficultyMultiplier = Math.max(difficultyMultiplier, aDifficultyScaleRule.get(ConfigConstants.Multiplier.SCALE_MIN).getAsDouble());
                }

//                    mult *= difficultyMultiplier;
                mult = operation.process(mult, difficultyMultiplier);
            }
        }

        // TODO Don't Repeat Yourself!
        if (multiplierRule.has(ConfigConstants.Multiplier.SCALE_BY_TIME)) {

            for (final Map.Entry<String, JsonElement> entry : multiplierRule.get(ConfigConstants.Multiplier.SCALE_BY_TIME).getAsJsonObject().entrySet()) {
                final JsonObject aTimeScaleRule = entry.getValue().getAsJsonObject();

                if (!configHandler.appliedByConditions(aTimeScaleRule, entity)) {
                    continue;
                }

//                    long time = NearbyDifficulty.getNearbyTime(entity, NearbyDifficulty.MODE_MULTIPLIERS);
//                    long time = NearbyDifficulty.getNearbyTime(EntityDataProvider.getProvider(entity), NearbyDifficulty.MODE_MULTIPLIERS);
                long time = NearbyDifficulty.getNearbyTime(entity, NearbyDifficulty.MODE_MULTIPLIERS);

                if (aTimeScaleRule.has(ConfigConstants.TIME_MIN)) {
                    if (time < aTimeScaleRule.get(ConfigConstants.TIME_MIN).getAsLong()) {
                        continue;
                    }
                }

                if (aTimeScaleRule.has(ConfigConstants.TIME_MAX)) {
                    time = Math.min(time, aTimeScaleRule.get(ConfigConstants.TIME_MAX).getAsLong());
                }

                long timeMultiplier = time / aTimeScaleRule.get(ConfigConstants.TARGET_TIME).getAsLong();

                if (aTimeScaleRule.has(ConfigConstants.Multiplier.SCALE_MAX)) {
                    timeMultiplier = Math.min(timeMultiplier, aTimeScaleRule.get(ConfigConstants.Multiplier.SCALE_MAX).getAsLong());
                }

                if (aTimeScaleRule.has(ConfigConstants.Multiplier.SCALE_MIN)) {
                    timeMultiplier = Math.max(timeMultiplier, aTimeScaleRule.get(ConfigConstants.Multiplier.SCALE_MIN).getAsLong());
                }

//                    mult *= timeMultiplier;
                mult = operation.process(mult, timeMultiplier);
            }
        }

        // TODO Don't Repeat Yourself!
        if (multiplierRule.has(ConfigConstants.Multiplier.SCALE_BY_RAID_NUMBER)
                && multiplierMode == MODE_RAID_SPAWN && entity instanceof EntityPlayerDataProvider) {

            for (final Map.Entry<String, JsonElement> entry : multiplierRule.get(ConfigConstants.Multiplier.SCALE_BY_RAID_NUMBER).getAsJsonObject().entrySet()) {
                final JsonObject aRaidNumberScaleRule = entry.getValue().getAsJsonObject();

                if (!configHandler.appliedByConditions(aRaidNumberScaleRule, entity)) {
                    continue;
                }

//                    long time = NearbyDifficulty.getNearbyTime(entity, NearbyDifficulty.MODE_MULTIPLIERS);
//                    long time = NearbyDifficulty.getNearbyTime(EntityDataProvider.getProvider(entity), NearbyDifficulty.MODE_MULTIPLIERS);
//                long time = NearbyDifficulty.getNearbyTime(entity, NearbyDifficulty.MODE_MULTIPLIERS);
                final EntityPlayerDataProvider playerData = ((EntityPlayerDataProvider) entity);
                int raidNumber = playerData.readFromPersistentNBT(
                        nbt -> nbt.getInteger(TOTAL_RAID_COUNT_FOR_PLAYER)
                );

                if (aRaidNumberScaleRule.has(ConfigConstants.RAID_NUMBER_MIN)) {
                    if (raidNumber < aRaidNumberScaleRule.get(ConfigConstants.RAID_NUMBER_MIN).getAsInt()) {
                        continue;
                    }
                }

                if (aRaidNumberScaleRule.has(ConfigConstants.RAID_NUMBER_MAX)) {
                    try {
                        raidNumber = Math.min(raidNumber, aRaidNumberScaleRule.get(ConfigConstants.RAID_NUMBER_MAX).getAsInt());
                    } catch (Exception e) {
                        // Если максимальный номер рейда не ограничен (запись "x" в конфиге) - ничего не делать
                    }
                }

                int raidNumberMultiplier = IntFromFloatPlusOne.getIntFromFloat(
                        (float) raidNumber / (float) aRaidNumberScaleRule.get(ConfigConstants.TARGET_RAID_NUMBER).getAsInt()
                );

                if (aRaidNumberScaleRule.has(ConfigConstants.Multiplier.SCALE_MAX)) {
                    raidNumberMultiplier = Math.min(raidNumberMultiplier, aRaidNumberScaleRule.get(ConfigConstants.Multiplier.SCALE_MAX).getAsInt());
                }

                if (aRaidNumberScaleRule.has(ConfigConstants.Multiplier.SCALE_MIN)) {
                    raidNumberMultiplier = Math.max(raidNumberMultiplier, aRaidNumberScaleRule.get(ConfigConstants.Multiplier.SCALE_MIN).getAsInt());
                }

//                    mult *= timeMultiplier;
                mult = operation.process(mult, raidNumberMultiplier);
            }

        }

        return mult;
    }

    public static String getMultipliersParameterName(final String parameterName) {
        return ConfigConstants.Multiplier.MULTIPLIERS_PREFIX + parameterName;
    }
}