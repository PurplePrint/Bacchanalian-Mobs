package com.purplerupter.bacchanalianmobs.aaalib.config.util;

import com.google.gson.JsonObject;

import javax.annotation.Nonnull;

public class FakeConfigObjects {

    public static final String LAST_RULE = "Last rule";
    public static final String LAST_RULE_EMPTY = "Last rule EMPTY";

    public static @Nonnull JsonObject makeFakeLastRule() {
        final JsonObject fakeLastRule = new JsonObject();
        fakeLastRule.addProperty(LAST_RULE_EMPTY, true);
        return fakeLastRule;
    }

    public static JsonObject emptyJsonObject() {
        return new JsonObject();
    }
}