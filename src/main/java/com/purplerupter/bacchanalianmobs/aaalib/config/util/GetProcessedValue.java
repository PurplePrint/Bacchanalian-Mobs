package com.purplerupter.bacchanalianmobs.aaalib.config.util;

import com.google.gson.JsonObject;
import com.purplerupter.bacchanalianmobs.aaalib.provider.entity.EntityLivingBaseDataProvider;
import com.purplerupter.bacchanalianmobs.aaalib.systems.multipliers.Multipliers;
import com.purplerupter.bacchanalianmobs.aaalib.systems.sequences.SequencesHandler;
import com.purplerupter.bacchanalianmobs.aaalib.util.math.IntFromFloatPlusOne;

public class GetProcessedValue {
    /**
     * Удобный способ получить значение @parameterName с учетом Последовательности (Sequence) и Множителей (Multipliers)
     */
    public static int getProcessedInt(final JsonObject rule, final String parameterName, final EntityLivingBaseDataProvider entityData) {
        int value;

        if (SequencesHandler.isSequence(rule, parameterName)) {
            value = SequencesHandler.getSequenceElement(
                    rule, parameterName, entityData
            ).getAsInt();

        } else {
            value = rule.get(parameterName).getAsInt();
        }

        value = IntFromFloatPlusOne.getIntFromDouble(
                value * Multipliers.getMultiplierFromJsonRule(
                        rule, parameterName, entityData
                )
        );

        return value;
    }

    public static double getProcessedDouble(final JsonObject rule, final String parameterName, final EntityLivingBaseDataProvider entityData) {
        double value;

        if (SequencesHandler.isSequence(rule, parameterName)) {
            value = SequencesHandler.getSequenceElement(
                    rule, parameterName, entityData
            ).getAsDouble();

        } else {
            value = rule.get(parameterName).getAsDouble();
        }

        value = value * Multipliers.getMultiplierFromJsonRule(
                rule, parameterName, entityData
        );

        return value;
    }
}