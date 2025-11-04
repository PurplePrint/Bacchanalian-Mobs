package com.purplerupter.bacchanalianmobs.lords.client.config;

import net.minecraftforge.common.config.Configuration;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

import static com.purplerupter.bacchanalianmobs.aaalib.config.util.defaultconfig.DefaultConfigCreator.createDefaultConfig;

public class ClientConfig {

    private static final String configFileName = "Lords_Client.cfg";
    private static File configPath;
    private static Configuration config;

    public static boolean showBar;
    public static int distance;
    public static int xOffset;
    public static int yOffset;

    public static boolean showParticles;

    public static final List<Integer> levelColors = new ArrayList<>();
//    public static byte levelIndication;

    public ClientConfig(File configDir) {
        configPath = new File(configDir, configFileName);
        if (!configPath.exists()) {
//            createDefaultConfig();
            createDefaultConfig(configFileName, configPath);
        }

        config = new Configuration(configPath);
        try {
            config.load();

            showBar = config.getBoolean("Show health bar", Configuration.CATEGORY_CLIENT, true,
                    "Show lord's health bar when the player looks directly at lord. This is similar to the boss's health bar.");
            distance = config.getInt("Health bar range", Configuration.CATEGORY_CLIENT, 50, 1, 960,
                    "The maximum range at which the Lord's health bar will be visible.");
            xOffset = config.getInt("X offset", Configuration.CATEGORY_CLIENT, 0, 0, 10_000,
                    "Health bar offset by X (width of the screen)");
            yOffset = config.getInt("Y offset", Configuration.CATEGORY_CLIENT, 0, 0, 10_000,
                    "Health bar offset by Y (height of the screen)");

            showParticles = config.getBoolean("Show lord's particles", Configuration.CATEGORY_CLIENT, true,
                    "Whether to show the particles on lord's body that stand out from the crowd or not");
            String[] levelColorsRaw = config.getString("Color for each level", Configuration.CATEGORY_CLIENT,
//                    "12678774, 14602335, 6539595, 2213776, 14713644, 12407513",
                    "12678774, 14799710, 6143047, 3922597, 14507043, 13714406",
                    "Unique colors for each lord level").split(", ");
            for (String entry : levelColorsRaw) {
                int color = Integer.parseInt(entry);
                levelColors.add(color);
            }

//            levelIndication = (byte) config.getInt("Level indication mode", Configuration.CATEGORY_CLIENT, 1, 1, 3,
//                    "Lord level display mode. " +
//                            "'1' is Roman numeral, '2' is Arabic numeral," +
//                            " '3' is letter (the highest level is equal to the first letter in the alphabet).");

        } catch (Exception e) {
            e.printStackTrace();

        } finally {
            if (config.hasChanged()) {
                config.save();
            }
        }
    }

//    private void createDefaultConfig() {
//        try {
//            configPath.getParentFile().mkdirs();
//            configPath.createNewFile();
//        } catch (IOException e) {
//            e.printStackTrace();
//        }
//    }

}