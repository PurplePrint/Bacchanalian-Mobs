package com.purplerupter.bacchanalianmobs.etc;

import net.minecraftforge.common.config.Configuration;

import java.io.File;
import java.io.IOException;

public class CommonConfig {
    private static File configPath;
    private static final String CONFIG_FILE_NAME = "Common_Config.cfg";
    private static Configuration config;

    public static boolean allowDebugMessages;
    public static boolean performanceAnalyse;
    public static int performanceAnalyseWarn;
    public static boolean ingameDebug;
    public static boolean debugCrashGame;

    public static boolean asyncCodeWorld;
    public static boolean asyncCodeEntity;

    public static int newMaxHealthLimit;

    public static boolean alternativeBiomeCheck;

    public static boolean enableContentModule;
    public static boolean enableDifficultyModule;
    public static boolean enableEntityConfigModule;
    public static boolean enableConsequencesModule;
    public static boolean enableEquipmentModule;
    public static boolean enableBreakBlocksModule;
    public static boolean enablePillaringModule;
    public static boolean enablePillarBreakingModule;
    public static boolean enableTransportModule;
    public static boolean enableFeaturesModule;
    public static boolean enableReachingSystem;
    public static boolean enableSightModule;
    public static boolean enableLordsModule;
    public static boolean enableRaidsModule;
    public static boolean enableForcedInvincibilityFrames;

    public static int parasitesInvincibilityFrames;

    public static boolean endermanBulletDodge;
    public static byte chanceToDodge;

    public static boolean enableHealthBoostModule;

    public static boolean advancedFeaturesForNonPlayerEntities;

    public CommonConfig(File configDir) {
        configPath = new File(configDir, CONFIG_FILE_NAME);
        loadConfig();
    }

    public void loadConfig() {
        if (!configPath.exists()) {
            createDefaultConfig();
        }

        config = new Configuration(configPath);
        try {
            config.load();
            allowDebugMessages = config.getBoolean("Allow debug messages", Configuration.CATEGORY_GENERAL, false,
                    "Messages in debug.log file. Don't enable it unless absolutely necessary, it can bloat your log to 100 megabytes or more.");
//            System.out.println("Common Config successfully parsed, and the debug mode is: " + allowDebugMessages);
            performanceAnalyse = config.getBoolean("Allow performance analysis messages", Configuration.CATEGORY_GENERAL, false,
                    "Print to debug.log the difference in milliseconds between start and end of execution of significant code fragments. Shows how quickly the server executes code. Values above 50 indicate performance issues.");
            performanceAnalyseWarn = config.getInt("Ms amount to trigger warn", Configuration.CATEGORY_GENERAL, 50, 1, 10_000,
                    "debug.log will emit a special warning message for entities for which the EntityJoinWorldEvent took more than the specified number of milliseconds to run.");
            ingameDebug = config.getBoolean("Allow ingame debug features", Configuration.CATEGORY_GENERAL, false,
                    "In-game items and options for debugging.");
            debugCrashGame = config.getBoolean("Crash game for debug purposes", Configuration.CATEGORY_GENERAL, false,
                    "Any significant problem will result in a forced game crash. Player will be informed!");

            asyncCodeWorld = config.getBoolean("Async code: World", Configuration.CATEGORY_GENERAL, true,
                    "Asynchronous code execution for World.class");
            asyncCodeEntity = config.getBoolean("Async code: Entity", Configuration.CATEGORY_GENERAL, true,
                    "Asynchronous code execution for Entity.class and related classes");

            newMaxHealthLimit = config.getInt("New maximum health limit", Configuration.CATEGORY_GENERAL, 20_000, 1, Integer.MAX_VALUE,
                    "Change the maximum amount of HP a mob can have. Attribute \"SharedMonsterAttributes.MAX_HEALTH\".");

            alternativeBiomeCheck = config.getBoolean("Alternative biome check", Configuration.CATEGORY_GENERAL, false,
                    "With 'true', the biome check in the 'Conditions' will use target player's biome instead of mob's biome.");

            advancedFeaturesForNonPlayerEntities = config.getBoolean("Advanced mob features for non-player entities", Configuration.CATEGORY_GENERAL, false,
                    "Many functions (from different Modules) work only if mob interacts with player. With this option, these functions will work when mobs fight each other too.");

//            enableContentModule = config.getBoolean("Enable the Content module", Configuration.CATEGORY_GENERAL, true,
//                    "hmmmm");
//            enableCreativeTab = config.getBoolean("Enable custom creative tab", Configuration.CATEGORY_GENERAL, true,
//                    "Otherwise all new items will be in the \"misc\" tab");
            enableContentModule = true;
            enableDifficultyModule = config.getBoolean("Enable the Dynamic Difficulty module", Configuration.CATEGORY_GENERAL, true,
                    "The Dynamic Difficulty module doesn't do anything on its own, but it can be used to scale and allow/disallow features from other modules.");
            enableEntityConfigModule = config.getBoolean("Enable the Entity Config module", Configuration.CATEGORY_GENERAL, true,
                    "The Entity Config module provides access to various settings and features that change HP, damage, potion effects for mobs in different ways.");
            enableConsequencesModule = config.getBoolean("Enable the Consequences module", Configuration.CATEGORY_GENERAL, true,
                    "When mobs attack player, or when player attacks mobs - the consequences of these offense/defense will be applied to the player.");
            enableEquipmentModule = config.getBoolean("Enable the Equipment module", Configuration.CATEGORY_GENERAL, true,
                    "The Equipment module allows mobs to spawn with equipment (armor, weapon, tools, etc).");
            enableBreakBlocksModule = config.getBoolean("Enable the Break Blocks module", Configuration.CATEGORY_GENERAL, true,
                    "[WIP, not working!] The Break Blocks module allows mobs to break blocks to reach their target");
            enablePillaringModule = config.getBoolean("Enable the Pillaring module", Configuration.CATEGORY_GENERAL, false,
                    "[WIP, not working!] module allows mobs to pillar up to reach their target");
            enablePillarBreakingModule = config.getBoolean("Enable the Pillar Breaking module", Configuration.CATEGORY_GENERAL, true,
                    "The Pillar Breaking module allows mobs to break down towering structures that players build to take cover.");
            enableTransportModule = config.getBoolean("Enable the Transport module", Configuration.CATEGORY_GENERAL, true,
                    "The Transport module allows mobs to call special entity as vehicle and riding it to reach the target");
            enableFeaturesModule = config.getBoolean("Enable the Features module", Configuration.CATEGORY_GENERAL, true,
                    "Various minor and local changes to behavior, tweaks, entity AI.");
            enableReachingSystem = config.getBoolean("Enable the Reaching system", Configuration.CATEGORY_GENERAL, true,
                    "Allow mobs to use advanced methods to reach their target if the normal path is unavailable.");
            enableSightModule = config.getBoolean("Enable the Sight module", Configuration.CATEGORY_GENERAL, true,
                    "X-Ray vision mode for mobs, which can be used in different cases. [Requires for the Raid module to work]");
            enableHealthBoostModule = config.getBoolean("Enable the Health Boost module", Configuration.CATEGORY_GENERAL, true,
                    "Items that can increase the maximum player HP.");
            enableLordsModule = config.getBoolean("Enable the Lords module", Configuration.CATEGORY_GENERAL, true,
                    "Lords are rare, enhanced versions of mobs that have a set of abilities and enhanced stats. " +
                            "It is also possible to replace more mobs with fewer lords.");
            enableRaidsModule = config.getBoolean("Enable the Raids module", Configuration.CATEGORY_GENERAL, true,
                    "Raids are a recurring event where the player is attacked by multiple enemies spawning nearby.");

            enableForcedInvincibilityFrames = config.getBoolean("Force invincibility frames", Configuration.CATEGORY_GENERAL, true,
                    "Forced invulnerability frames will prevent situations where a mob attacks the player abnormally often" +
                            " (more than 2 times per second) and thus deals too much damage (oneshot).");
            parasitesInvincibilityFrames = config.getInt("SRParasites invincibility frames mode", Configuration.CATEGORY_GENERAL, 1, 0, 2,
                    "'0' - ignore I-frames (default for SRParasites)," +
                            " '1' - fully comply with vanilla I-frames system," +
                            " '2' - damage will be dealt as if I-frames were ignored, but the amount will be significantly reduced.");

            endermanBulletDodge = config.getBoolean("Enderman dodging bullets", Configuration.CATEGORY_GENERAL, true,
                    "Enderman (and other Enderman based mobs) will dodge Techguns projectiles as well as arrows.");
            chanceToDodge = (byte) config.getInt("Chance enderman to dodge", Configuration.CATEGORY_GENERAL, 90, 1, 100,
                    "Chance of dodge (100 = always, 1 = minimum)");

            System.out.println("Common Config successfully parsed, and the debug mode is: " + allowDebugMessages);

        } catch (Exception e) {
            e.printStackTrace();

        } finally {
            if (config.hasChanged()) {
                config.save();
            }
        }
    }

    private void createDefaultConfig() {
        try {
            configPath.getParentFile().mkdirs();
            configPath.createNewFile();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}