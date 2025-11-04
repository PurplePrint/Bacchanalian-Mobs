package com.purplerupter.bacchanalianmobs.dynamicdifficulty.hud;

import net.minecraftforge.common.config.Configuration;

import java.io.File;

public class HUDConfig {

    public static boolean useSimpleMode;

    public static boolean showTotalPoints;
    public static boolean showActionPoints;
    public static boolean showPassivePoints;

    public static int customPosX;
    public static int customPosY;
//    public static float customScale;
    public static boolean visibility = true;

    private static Configuration config;

    public static void init(File configDir) {
        if (!configDir.exists()) {
            configDir.mkdirs();
        }
        File configFile = new File(configDir, "dynamic_difficulty_hud.cfg");
        config = new Configuration(configFile);

        try {
            config.load();

            useSimpleMode = config.getBoolean("Simple mode", Configuration.CATEGORY_GENERAL, true,
                    "Simple mode is alternative HUD mode that shows only numbers, without the background with graphical scale.");

            customPosX = config.getInt("customPosX", Configuration.CATEGORY_GENERAL, 10, 0, 20_000, "X position offset of the HUD");
            customPosY = config.getInt("customPosY", Configuration.CATEGORY_GENERAL, 27, 0, 20_000, "Y position offset of the HUD");
//            customScale = config.getFloat("customScale", Configuration.CATEGORY_GENERAL, 1.0f, 0.1f, Float.MAX_VALUE, "Scale of the HUD");
            visibility = config.getBoolean("visibility", Configuration.CATEGORY_GENERAL, true, "Show/Hide difficulty HUD.");

            showTotalPoints = config.getBoolean("Show total points", Configuration.CATEGORY_GENERAL, true, "Show/Hide total Difficulty points");
            showActionPoints = config.getBoolean("Show action points", Configuration.CATEGORY_GENERAL, true,
                    "Show/Hide recent points earned for actions (for example - killing mobs, skipping night)");
            showPassivePoints = config.getBoolean("Show passive points", Configuration.CATEGORY_GENERAL, true,
                    "Show/Hide recent points earned passive (for example - HP, armor, items, effects)");

        } catch (Exception e) {

        } finally {
            if (config.hasChanged()) {
                config.save();
            }
        }
    }

    public static void saveConfig() {
        config.get(Configuration.CATEGORY_GENERAL, "customPosX", customPosX).set(customPosX);
        config.get(Configuration.CATEGORY_GENERAL, "customPosY", customPosY).set(customPosY);
//        config.get(Configuration.CATEGORY_GENERAL, "customScale", customScale).set(customScale);
        config.get(Configuration.CATEGORY_GENERAL, "visibility", visibility).set(visibility);

        if (config.hasChanged()) {
            config.save();
        }
    }
}
