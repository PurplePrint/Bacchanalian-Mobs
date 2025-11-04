package com.purplerupter.bacchanalianmobs.aaalib.config.util;

import com.google.gson.JsonArray;

public class ArrayContains {
    public static boolean arrayContains(final JsonArray array, final String value) {
        if (array != null) {
            for (int i = 0; i < array.size(); i++) {
                if (array.get(i).getAsString().equals(value)) {
                    return true;
                }
            }
        }
        return false;
    }

    public static boolean arrayContains(final JsonArray array, final int value) {
        if (array != null) {
            for (int i = 0; i < array.size(); i++) {
                if (array.get(i).getAsInt() == value) {
                    return true;
                }
            }
        }
        return false;
    }
}
