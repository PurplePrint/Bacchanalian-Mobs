package com.purplerupter.bacchanalianmobs.aaalib.config.util;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class JsonCleaner {

    public static final String RULE_NAME_ELEMENT_NAME = "Rule name";
    public static final String COMMENT_ELEMENT_NAME = "comment";
    private static final Set<String> BLACK_LISTED_ELEMENTS = new HashSet<>(Arrays.asList(
            COMMENT_ELEMENT_NAME,
            "Mob list",
            "Conditions"
    ));

    public static JsonObject cleanJsonObject(final Map.Entry<String, JsonElement> entry) {
        JsonObject cleanedObject = new JsonObject();

        for (Map.Entry<String, JsonElement> elementEntry : entry.getValue().getAsJsonObject().entrySet()) {
            if (BLACK_LISTED_ELEMENTS.contains(elementEntry.getKey())) {
                continue;
            }
            cleanedObject.add(elementEntry.getKey(), elementEntry.getValue());
        }
        cleanedObject.addProperty(RULE_NAME_ELEMENT_NAME, entry.getKey());

        return cleanedObject;
    }
}
