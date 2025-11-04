package com.purplerupter.bacchanalianmobs.dynamicdifficulty.passive.effects;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.purplerupter.bacchanalianmobs.aaalib.config.ConfigConstants;
import com.purplerupter.bacchanalianmobs.aaalib.config.PurpleConfigHandler;
import com.purplerupter.bacchanalianmobs.aaalib.provider.entity.EntityPlayerDataProvider;
import com.purplerupter.bacchanalianmobs.aaalib.systems.conditions.Conditions;
import com.purplerupter.bacchanalianmobs.aaalib.systems.multipliers.Multipliers;
import com.purplerupter.bacchanalianmobs.aaalib.systems.sequences.SequencesHandler;
import com.purplerupter.bacchanalianmobs.aaalib.util.math.IntFromFloatPlusOne;
import net.minecraft.entity.player.EntityPlayer;

import javax.annotation.Nullable;
import java.io.File;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class EffectsConfigHandler extends PurpleConfigHandler {

    private static final String configFileName = "points_per_effects.json";

    private static final int DEFAULT_VALUE = 0;

    private static EffectsConfigHandler HANDLER;

    public static void setInstance(final File configDir) {
        setInstance(new EffectsConfigHandler(configDir));
    }
    public static void setInstance(final EffectsConfigHandler configHandler) {
        HANDLER = configHandler;
    }

    public EffectsConfigHandler(final File configDir) {
        super(configDir, configFileName);
    }

    public static double getPointsForPotionLevel(final EntityPlayer player, final String effectId, final int amount) {
        return getPoints(
                EntityPlayerDataProvider.getProvider(player), effectId, amount, ConfigConstants.PointsForEffects.LEVEL
        );
    }

    public static double getPointsForPotionDuration(final EntityPlayer player, final String effectId, final int amount) {
        return getPoints(
                EntityPlayerDataProvider.getProvider(player), effectId, amount, ConfigConstants.PointsForEffects.DURATION
        );
    }

    private static double getPoints(final EntityPlayerDataProvider player, final String effectId, final int amount, final String effectPointsType) {
        double points = DEFAULT_VALUE;

        final Set<String> processedRules = new HashSet<>();
        int rulesCount = HANDLER.getAllRules().size();
        boolean endLoop = false;
        while (!endLoop) {

            rulesCount--;
            if (rulesCount <= 0) {
                endLoop = true;
            }

            final @Nullable JsonObject rule = getRule(processedRules, player);
            if (rule == null) {
                continue;
            }
            if (rule.has(ConfigConstants.ERROR_CODE)) {
                break;
            }
            if (rule.has(ConfigConstants.LAST_RULE_EMPTY)) {
                break;
            }
            if (rule.has(ConfigConstants.LAST_RULE)) {
                endLoop = true;
            }

            processedRules.add(rule.get(ConfigConstants.RULE_NAME).getAsString());

            if (!rule.has(ConfigConstants.PointsForEffects.EFFECT_COST)) {
                continue;
            }

            for (final Map.Entry<String, JsonElement> effectGroupEntry : rule.get(
                    ConfigConstants.PointsForEffects.EFFECT_COST
            ).getAsJsonObject().entrySet()) {
                final JsonObject effectGroup = effectGroupEntry.getValue().getAsJsonObject();

                if (!Conditions.checkConditions(
                        effectGroup.getAsJsonObject(ConfigConstants.CONDITIONS),
                        player, null, true
                )) {
                    continue;
                }

                final JsonArray effectIDs = effectGroup.getAsJsonArray(ConfigConstants.PointsForEffects.EFFECT_IDS);
                if (effectIDs == null || effectIDs.size() <= 0) {
                    continue;
                }

                boolean suitableEffectID = false;
                for (final JsonElement element : effectIDs) {
                    final String effectIDFromRule = element.getAsString();
                    if (effectIDFromRule.equals(effectId)) {
                        suitableEffectID = true;
                        if (HANDLER.debug()) { System.out.println("Effect ID: " + effectIDFromRule + ". Type: " + effectPointsType); } // TODO remove debug
                        break;
                    }
                }

                if (!suitableEffectID) {
                    continue;
                }

                if (HANDLER.debug()) { System.out.println("Amount: " + amount); } // TODO remove debug

                int amountFromConfig;
                if (SequencesHandler.isSequence(effectGroup, effectPointsType)) {
                    amountFromConfig = SequencesHandler.getSequenceElement(effectGroup, effectPointsType, player).getAsInt();
                } else {
                    amountFromConfig = effectGroup.get(effectPointsType).getAsInt();
                }
                amountFromConfig = IntFromFloatPlusOne.getIntFromDouble(
                        Math.max(1, amountFromConfig) * Multipliers.getMultiplierFromJsonRule(
                                effectGroup, effectPointsType, player
                        )
                );
                if (HANDLER.debug()) { System.out.println("Amount from config: " + amountFromConfig); } // TODO remove debug

                double costFromConfig;
                if (SequencesHandler.isSequence(
                        effectGroup, ConfigConstants.PointsForEffects.COST_FOR + effectPointsType)
                ) {
                    costFromConfig = SequencesHandler.getSequenceElement(
                            effectGroup, ConfigConstants.PointsForEffects.COST_FOR + effectPointsType, player
                    ).getAsDouble();
                } else {
                    costFromConfig = effectGroup.get(ConfigConstants.PointsForEffects.COST_FOR + effectPointsType).getAsDouble();
                }
                costFromConfig = costFromConfig * Multipliers.getMultiplierFromJsonRule(effectGroup, effectPointsType, player);
                if (HANDLER.debug()) { System.out.println("Cost from config: " + costFromConfig); } // TODO remove debug

                double add = ((double) amount / amountFromConfig) * costFromConfig;
                if (HANDLER.debug()) { System.out.println("Add " + add + points); } // TODO remove debug
                points += add;
            }
        }

        return points;
    }

    @Nullable
    private static JsonObject getRule(final Set<String> processedRules, final EntityPlayerDataProvider player) {
        for (final Map.Entry<String, JsonElement> ruleEntry : HANDLER.getAllRules()) {
            if (processedRules.contains(ruleEntry.getKey())) {
                continue;
            }

            final JsonObject rule = ruleEntry.getValue().getAsJsonObject();
//            if (HANDLER.ruleAppliesToMob(rule, player)) {
//                return HANDLER.processRule(rule, ruleEntry.getKey(), processedRules);
//
//            } else {
//                return null;
//            }
            if (Conditions.checkConditions(
                    rule.getAsJsonObject(ConfigConstants.CONDITIONS),
                    player, null, true
            )) {
                return HANDLER.processRule(rule, ruleEntry.getKey(), processedRules);

            } else {
                return null;
            }
        }

        // TODO
//        return null;
        return HANDLER.returnEmptyConfigError();
    }
}