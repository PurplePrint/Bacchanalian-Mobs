package com.purplerupter.bacchanalianmobs.aaalib.systems.sequences;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.purplerupter.bacchanalianmobs.BacchanalianMobs;
import com.purplerupter.bacchanalianmobs.aaalib.config.ConfigConstants;
import com.purplerupter.bacchanalianmobs.aaalib.config.EnumSequenceType;
import com.purplerupter.bacchanalianmobs.aaalib.debug.Crash;
import com.purplerupter.bacchanalianmobs.aaalib.provider.entity.EntityLivingBaseDataProvider;
import com.purplerupter.bacchanalianmobs.aaalib.provider.entity.EntityPlayerDataProvider;
import com.purplerupter.bacchanalianmobs.aaalib.systems.targetplayer.GetTargetPlayer;
import com.purplerupter.bacchanalianmobs.aaalib.util.enumutils.SerializableEnum;
import com.purplerupter.bacchanalianmobs.etc.utils.srp.GetEvolutionPhase;

import java.util.Collection;

public class SequencesHandler {

    public static final int NOT_FOUND_IN_SEQUENCE = Integer.MIN_VALUE;

    private static SequencesConfigHandler HANDLER;

    public SequencesHandler(final SequencesConfigHandler configHandler) {
        HANDLER = configHandler;
    }

    private static String processParameterName(final String parameterName) {
        return ConfigConstants.Sequences.SEQUENCE_PREFIX + parameterName;
    }

    public static boolean isSequence(final JsonObject rule, final String parameterName) {
        if (rule.has(processParameterName(parameterName))) {
            return true;

        } else {
            return false;
        }
    }

//    public static JsonElement getSequenceElement(final JsonObject ruleObject, final String dataName, final EntityLivingBase entity) {
    public static JsonElement getSequenceElement(final JsonObject ruleObject, final String dataName, final EntityLivingBaseDataProvider entity) {
        final EnumSequenceType sequenceType = SerializableEnum.fromJsonString(
                EnumSequenceType.class,
//                ruleObject.get(ConfigConstants.Sequences.SEQUENCE_TYPE).getAsString()
                getSequenceTypeForParameter(ruleObject, dataName)
        );
//        final String sequenceName = ruleObject.get(ConfigConstants.Sequences.SEQUENCE_NAME).getAsString();
        final String sequenceName = getSequenceNameForParameter(ruleObject, dataName);

        final JsonArray sequenceOfValues = ruleObject.get(processParameterName(dataName)).getAsJsonArray();
//        final int index = getElementInSequence(sequenceType, sequenceName, entity);
        final int index = getElementInSequence(sequenceType, sequenceName, entity) - 1;

//        if (index == NOT_FOUND_IN_SEQUENCE) { // TODO это баг
        if (index == NOT_FOUND_IN_SEQUENCE || index == NOT_FOUND_IN_SEQUENCE - 1) {
//            if (ruleObject.has(ConfigConstants.Sequences.DEFAULT_VALUE)) {
//                return ruleObject.get(ConfigConstants.Sequences.DEFAULT_VALUE);
            if (ruleObject.has(getSequenceDefaultValueParameterName(dataName))) {
                return ruleObject.get(getSequenceDefaultValueParameterName(dataName));
            } else {
                Crash.crashGame();
                return null;
            }
        }

        return sequenceOfValues.get(index);
    }

    private static String getSequenceTypeForParameter(final JsonObject ruleObject, final String parameterName) {
        return ruleObject.get( processSequenceTypeParameterName(parameterName) ).getAsString();
    }

    private static String processSequenceTypeParameterName(final String parameterName) {
        return ConfigConstants.Sequences.SEQUENCE_TYPE + parameterName;
    }

    private static String getSequenceNameForParameter(final JsonObject ruleObject, final String parameterName) {
        return ruleObject.get( getSequenceNameParameterName(parameterName) ).getAsString();
    }

    private static String getSequenceNameParameterName(final String parameterName) {
        return ConfigConstants.Sequences.SEQUENCE_NAME + parameterName;
    }

    private static String getSequenceDefaultValueParameterName(final String parameterName) {
        return ConfigConstants.Sequences.DEFAULT_VALUE + parameterName;
    }

//    private static int getElementInSequence(final EnumSequenceType sequenceType, final String sequenceName, final EntityLivingBase entity) {
    private static int getElementInSequence(final EnumSequenceType sequenceType, final String sequenceName, final EntityLivingBaseDataProvider entity) {
        final JsonArray sequenceOfSources = HANDLER.getConfigData()
                .get(sequenceType.getActualName()).getAsJsonObject()
                .get(sequenceName).getAsJsonArray();

        switch (sequenceType) {
            case GAME_STAGES:
                if (BacchanalianMobs.gameStagesIntegration) {
//                    final CachedPlayerData targetPlayer = GetTargetPlayer.getTargetPlayerData(entity);
                    final EntityPlayerDataProvider targetPlayer = GetTargetPlayer.getTargetPlayerData(entity);
                    if (targetPlayer == null) {
                        break;
                    }
                    final Collection<String> playerStages = targetPlayer.getGameStages();

                    int index = 0;
                    for (final JsonElement elementInSequence : sequenceOfSources) {
                        index++;

                        if (elementInSequence == null) {
                            continue;
                        }

                        if (elementInSequence.isJsonArray()) {
                            for (final JsonElement elementInNestedArray : elementInSequence.getAsJsonArray()) {
                                String string = elementInNestedArray.getAsString();
                                if (string == null || string.isEmpty()) {
                                    continue;
                                }

                                if (string.startsWith(ConfigConstants.Sequences.MUST_HAVE_NOT_PREFIX)) {
                                    string = string.substring(1);
                                    if (playerStages.contains(string)) {
                                        continue;
                                    }

                                } else if (string.startsWith(ConfigConstants.Sequences.MUST_HAVE_PREFIX)) {
                                    string = string.substring(1);
                                    if (!playerStages.contains(string)) {
                                        continue;
                                    }

                                } else {
                                    if (!playerStages.contains(string)) {
                                        continue;
                                    }
                                }

                                return index;
                            }

                        } else if (elementInSequence.isJsonPrimitive()) {
                            // TODO code copy-paste
                            String string = elementInSequence.getAsString();
                            if (string == null || string.isEmpty()) {
                                continue;
                            }

                            if (string.startsWith(ConfigConstants.Sequences.MUST_HAVE_NOT_PREFIX)) {
                                string = string.substring(1);
                                if (playerStages.contains(string)) {
                                    continue;
                                }

                            } else if (string.startsWith(ConfigConstants.Sequences.MUST_HAVE_PREFIX)) {
                                string = string.substring(1);
                                if (!playerStages.contains(string)) {
                                    continue;
                                }

                            } else {
                                if (!playerStages.contains(string)) {
                                    continue;
                                }
                            }

                            return index;
                        }
                    }

                } else {
                    if (HANDLER.debug()) { System.err.println("A Game Stages sequence used, but the Game Stages mod is not installed!"); }
                    return NOT_FOUND_IN_SEQUENCE;
                }

                break;


            case DAY_NUMBER:
                break;


            case DAYS_MULTIPLE_OF:
                break;


            case SRP_EVO_PHASES:

                if (BacchanalianMobs.srParasitesIntegration) {
                    final byte currentPhase = GetEvolutionPhase.getCurrentPhase(entity);

                    int index = 0;
                    for (final JsonElement elementInSequence : sequenceOfSources) {
                        index++;

                        if (elementInSequence == null) {
                            continue;
                        }

                        if (elementInSequence.isJsonArray()) {
                            for (final JsonElement elementInNestedArray : elementInSequence.getAsJsonArray()) {
                                final byte phase = elementInNestedArray.getAsByte();
                                if (phase != currentPhase) {
                                    continue;
                                }

                                return index;
                            }

                        } else if (elementInSequence.isJsonPrimitive()) {
                            final byte phase = elementInSequence.getAsByte();
                            if (phase != currentPhase) {
                                continue;
                            }

                            return index;
                        }
                    }

                } else {
                    if (HANDLER.debug()) { System.err.println("SRParasites mod not installed, unable to use SRP evolution phases as a sequence"); }
                    return NOT_FOUND_IN_SEQUENCE;
                }

                break;
        }

        if (HANDLER.debug()) { System.out.println("Not found in sequence, so - fallback"); }
        return NOT_FOUND_IN_SEQUENCE; // TODO
    }
}