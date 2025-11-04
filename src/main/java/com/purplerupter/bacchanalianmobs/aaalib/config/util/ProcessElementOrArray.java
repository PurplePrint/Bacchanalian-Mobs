package com.purplerupter.bacchanalianmobs.aaalib.config.util;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import com.google.gson.JsonPrimitive;
import com.purplerupter.bacchanalianmobs.BMobsConstants;

public class ProcessElementOrArray {
    public static float processFloatOrFloatArray(final JsonElement floatOrFloatArray, final byte index) {
        if (floatOrFloatArray.isJsonArray()) {
            final JsonArray array = floatOrFloatArray.getAsJsonArray();
            // TODO расчёт что массив будет предоставлять числа, специфические для каждой фазы SRParasites.
            //  Если эта система с выбором чисел из массива или просто числа будет работать не только для фаз эволюции,
            //  нужно будет менять логику!
            if (array.size() >= BMobsConstants.SRP_ALL_PHASES_COUNT) {
                throw new JsonParseException("Json array " + array + " length is more than " + BMobsConstants.SRP_ALL_PHASES_COUNT);
            }

            final JsonElement elementAtIndex = array.get(index);
            if (elementAtIndex.isJsonPrimitive()) {
                return elementAtIndex.getAsFloat();
            } else {
                throw new JsonParseException("Array element " + elementAtIndex + " at index " + index
                        + " is not a " + JsonPrimitive.class.getSimpleName());
            }

        } else if (floatOrFloatArray.isJsonPrimitive()) {
            return floatOrFloatArray.getAsFloat();

        } else {
            throw new JsonParseException("Json element " + floatOrFloatArray + " is not a float or an array of float");
        }
    }
}