package com.purplerupter.bacchanalianmobs.dynamicdifficulty.defaultdifficulty;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.purplerupter.bacchanalianmobs.aaalib.provider.entity.EntityDataProvider;
import com.purplerupter.bacchanalianmobs.aaalib.config.PurpleConfigHandler;

import java.io.File;
import java.util.Map;

public class DefaultDifficultyConfigHandler extends PurpleConfigHandler {

    public static final String configFileName = "Default_Difficulty.json";

    private static DefaultDifficultyConfigHandler HANDLER;

    public static final String DEFAULT_DIFFICULTY = "Default Difficulty";

    public DefaultDifficultyConfigHandler(final File configDir) {
        super(configDir, configFileName);
    }

    public static void setInstance(final File configDir) {
        setInstance(new DefaultDifficultyConfigHandler(configDir));
    }

    public static void setInstance(final DefaultDifficultyConfigHandler handler) {
        HANDLER = handler;
    }


    public static double defaultFallback() {
        // Default difficulty level if no matching rule exist
        return 0D;
    }


//    public static double getDefaultDifficulty(final EntityLivingBase entity) {
//        for (final Map.Entry<String, JsonElement> entry : HANDLER.getConfigData().entrySet()) {
//            final JsonObject rule = entry.getValue().getAsJsonObject();
//            if (HANDLER.appliedByConditions(rule, entity)) {
//                if (rule.has(DEFAULT_DIFFICULTY)) {
//                    return rule.get(DEFAULT_DIFFICULTY).getAsDouble();
//                }
//            }
//        }
//
//        return defaultFallback();
//    }

//    public static double getDefaultDifficulty(final CachedEntityData entity) {
    public static double getDefaultDifficulty(final EntityDataProvider entity) {
        for (final Map.Entry<String, JsonElement> entry : HANDLER.getConfigData().entrySet()) {
            final JsonObject rule = entry.getValue().getAsJsonObject();
            if (HANDLER.appliedByConditions(rule, entity)) {
                if (rule.has(DEFAULT_DIFFICULTY)) {
                    return rule.get(DEFAULT_DIFFICULTY).getAsDouble();
                }
            }
        }

        return defaultFallback();
    }
}