package com.purplerupter.bacchanalianmobs.sight.client;

import net.minecraftforge.common.config.Configuration;

import java.io.File;

public class SightHUDConfig {
    public static boolean ICON_CACHED_VISIBILITY;
    public static boolean ICON_EXACT_VISIBILITY;

    public static int ICONS_PAIR_POS_X;
    public static int ICONS_PAIR_POS_Y;
    public static int ICONS_X_OFFSET_IN_PAIR = 8;
    public static float CUSTOM_ICONS_SCALE = 1.0F;
    public static byte ICON_SEQUENCE;

    private static Configuration config;
    public static final String CONFIG_FILE_NAME = "sight_hud.cfg";

    public static void init(File configDir) {
        if (!configDir.exists()) {
            configDir.mkdirs();
        }
        File configFile = new File(configDir, CONFIG_FILE_NAME);
        config = new Configuration(configFile);

        try {
            config.load();

            ICON_CACHED_VISIBILITY = config.getBoolean("X-Ray mode cached visibility", Configuration.CATEGORY_CLIENT, true,
                    "Will the game notify the player when an entity with X-Ray mode cached wants to attack?");
            ICON_EXACT_VISIBILITY = config.getBoolean("X-Ray mode exact visibility", Configuration.CATEGORY_CLIENT, true,
                    "Will the game notify the player when an entity with X-Ray mode exact wants to attack?");

            ICONS_PAIR_POS_X = config.getInt("X position of pair of the icons", Configuration.CATEGORY_CLIENT, 30, 0, 20_000, "X");
            ICONS_PAIR_POS_Y = config.getInt("Y position of pair of the icons", Configuration.CATEGORY_CLIENT, 0, 0, 20_000, "Y");
            ICONS_X_OFFSET_IN_PAIR = config.getInt("X offset between the icons", Configuration.CATEGORY_CLIENT, 8, 0, 20_1000,
                    "Two icons are placed in the pair, and this parameter determines the indentation between them.");
            CUSTOM_ICONS_SCALE = config.getFloat("Custom icons scale", Configuration.CATEGORY_CLIENT, 1.0F, 0.0001F, 1_000F,
                    "Amount of scale");
            ICON_SEQUENCE = (byte) config.getInt("Sequence of icons in pair (left to right)", Configuration.CATEGORY_CLIENT, (byte) 1, (byte) 1, (byte) 2,
                    "'1' means that mode cached will be first from left to right, '2' means that mode exact will be first");

            ICONS_X_OFFSET_IN_PAIR = (int) (ICONS_X_OFFSET_IN_PAIR * CUSTOM_ICONS_SCALE);

        } catch (Exception e) {

        } finally {
            if (config.hasChanged()) {
                config.save();
            }
        }
    }
}
