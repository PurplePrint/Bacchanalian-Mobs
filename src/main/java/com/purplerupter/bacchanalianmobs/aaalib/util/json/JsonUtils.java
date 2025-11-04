package com.purplerupter.bacchanalianmobs.aaalib.util.json;

import com.google.gson.JsonObject;

public class JsonUtils {
    public static boolean jsonBooleanGetOrDefault(final JsonObject json, final String name) {
        if (json.has(name)) {
            return json.get(name).getAsBoolean();
        }

        return false;
    }

    public static float jsonFloatGetOrDefault(final JsonObject json, final String name) {
        if (json.has(name)) {
            return json.get(name).getAsFloat();
        }

        return 0F;
    }
}