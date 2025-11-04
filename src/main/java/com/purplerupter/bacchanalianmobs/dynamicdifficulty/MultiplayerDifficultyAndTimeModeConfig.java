package com.purplerupter.bacchanalianmobs.dynamicdifficulty;

import net.minecraftforge.common.config.Configuration;

import java.io.File;

import static com.purplerupter.bacchanalianmobs.aaalib.config.util.defaultconfig.DefaultConfigCreator.createDefaultConfig;

public class MultiplayerDifficultyAndTimeModeConfig {


    private static final String CONFIG_FILE_NAME = "multiplayer_difficulty_and_time_mode.cfg";
    private static File configPath;
    private static Configuration config;

    public static String equipmentDifficultyMode;
    public static String scalingPropsHealthDifficultyMode;
    public static String scalingPropsHealthTimeMode;
    public static String featuresScaleDifficultyMode;
    public static String conditionsDifficultyMode;
    public static String conditionsTimeMode;
    public static String multipliersDifficultyMode;
    public static String multipliersTimeMode;

    public MultiplayerDifficultyAndTimeModeConfig(File configDir) {
        configPath = new File(configDir, CONFIG_FILE_NAME);
        if (!configPath.exists()) {
            createDefaultConfig(CONFIG_FILE_NAME, configPath);
        }
        loadConfig();
    }

    private static void loadConfig() {
        config = new Configuration(configPath);

        try {
            config.load();

            equipmentDifficultyMode = config.getString("Difficulty mode for equipment", Configuration.CATEGORY_GENERAL, "MAX",
                    "Difficulty selection mode for equipment when there are players with different difficulty points nearby. \"MIN\", \"MAX\", \"RANDOM\", \"AVERAGE\", \"NEAREST\".");
            scalingPropsHealthDifficultyMode = config.getString("Difficulty mode for scaling props (health)", Configuration.CATEGORY_GENERAL, "MAX",
                    "Difficulty selection mode for scaling props (health) when there are players with different difficulty points nearby. \"MIN\", \"MAX\", \"RANDOM\", \"AVERAGE\", \"NEAREST\".");
            scalingPropsHealthTimeMode = config.getString("Time mode for scaling props (health)", Configuration.CATEGORY_GENERAL, "MAX",
                    "Time selection mode for scaling props (health) where there are players with different amount of time nearby. \"MIN\", \"MAX\", \"RANDOM\", \"AVERAGE\".");
            featuresScaleDifficultyMode = config.getString("Difficulty mode for all the Features config", Configuration.CATEGORY_GENERAL, "MAX",
                    "Difficulty selection mode for all the Features scaling when there are players with different difficulty points nearby. \"MIN\", \"MAX\", \"RANDOM\", \"AVERAGE\", \"NEAREST\".");
            conditionsDifficultyMode = config.getString("Difficulty selection mode for checking Conditions", Configuration.CATEGORY_GENERAL, "NEAREST",
                    "Difficulty selection mode for the Conditions systems when there are players with different difficulty points nearby. \"MIN\", \"MAX\", \"RANDOM\", \"AVERAGE\", \"NEAREST\".");
            conditionsTimeMode = config.getString("Time selection mode for checking Conditions", Configuration.CATEGORY_GENERAL, "NEAREST",
                    "Time selection mode for the Conditions systems when there are players with different time spent nearby. \"MIN\", \"MAX\", \"RANDOM\", \"AVERAGE\", \"NEAREST\".");
            multipliersDifficultyMode = config.getString("Difficulty selection mode for the Multipliers system", Configuration.CATEGORY_GENERAL, "MAX",
                    "Difficulty selection mode for the Multipliers systems when there are players with different difficulty points nearby. \"MIN\", \"MAX\", \"RANDOM\", \"AVERAGE\", \"NEAREST\".");
            multipliersTimeMode = config.getString("Time selection mode for the Multipliers system", Configuration.CATEGORY_GENERAL, "MAX",
                    "Time selection mode for the Multipliers systems when there are players with different time spent nearby. \"MIN\", \"MAX\", \"RANDOM\", \"AVERAGE\", \"NEAREST\".");

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (config.hasChanged()) {
                config.save();
            }
        }
    }
}
