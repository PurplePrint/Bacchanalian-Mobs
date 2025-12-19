package com.purplerupter.bacchanalianmobs;

import com.purplerupter.bacchanalianmobs.aaalib.exec.AsyncExecutorMain;
import com.purplerupter.bacchanalianmobs.aaalib.exec.Executor$ForkJoinPool;
import com.purplerupter.bacchanalianmobs.aaalib.exec.Executor$ThreadPoolExecutor;
import com.purplerupter.bacchanalianmobs.aaalib.exec.IAsyncExecutor;
import com.purplerupter.bacchanalianmobs.breakblocks.TurretDeathEventHandler;
import com.purplerupter.bacchanalianmobs.breakblocks.config.BreakBlocksConfigHandler;
import com.purplerupter.bacchanalianmobs.breakblocks.config.TurretBlocksConfig;
import com.purplerupter.bacchanalianmobs.content.BlocksAll;
import com.purplerupter.bacchanalianmobs.content.loot.LootConfigHandler;
import com.purplerupter.bacchanalianmobs.content.tab.BacchanalianTab;
import com.purplerupter.bacchanalianmobs.dynamicdifficulty.DynamicDifficulty;
import com.purplerupter.bacchanalianmobs.equipment.EquipmentConfigHandler;
import com.purplerupter.bacchanalianmobs.etc.CommonConfig;
import com.purplerupter.bacchanalianmobs.etc.commands.CommandShowDimensionTime;
import com.purplerupter.bacchanalianmobs.etc.init.*;
import com.purplerupter.bacchanalianmobs.etc.proxy.CommonProxy;
import com.purplerupter.bacchanalianmobs.etc.utils.DimensionTimeTracker;
import com.purplerupter.bacchanalianmobs.aaalib.util.nbt.CommandShowPlayerPersistentNBT;
import com.purplerupter.bacchanalianmobs.lords.debug.CommandMakeSpecificLord;
import com.purplerupter.bacchanalianmobs.pillarbreaking.PillarBreakingConfigHandler;
import com.purplerupter.bacchanalianmobs.pillaring.PillaringConfigHandler;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.SidedProxy;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPostInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.event.FMLServerStartingEvent;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.File;
import java.util.Random;

import static com.purplerupter.bacchanalianmobs.raid.command.main.InitCommands.initRaidCommands;

@Mod(modid = Tags.MOD_ID, name = Tags.MOD_NAME, version = Tags.VERSION, dependencies = BacchanalianMobs.DEPENDENCIES)
public class BacchanalianMobs {
    private static final String DEPENDENCY_AFTER = "after:";
    private static final String DEPENDENCY_REQUIRED_AFTER = "required-after:";
    private static final String DEPENDENCY_REQUIRED_BEFORE = "required-before:";
    private static final String separator = ";";
    private static final String DEPENDENCY_MIXIN_BOOTER = DEPENDENCY_REQUIRED_AFTER + Compat.mixinBooterWithVersion;
    private static final String DEPENDENCY_TECHGUNS = DEPENDENCY_AFTER + Compat.techgunsId;
//    public static final String DEPENDENCIES = "after:techguns";
    public static final String DEPENDENCIES = DEPENDENCY_MIXIN_BOOTER + separator + DEPENDENCY_TECHGUNS;


    public static File configDir;
    public static File configRoot;
//    public static final String CONFIG_DIR_NAME = "Bacchanalian Mobs";
    public static final String CONFIG_ROOT_NAME = "Bacchanalian Mobs";
    public static final String DEFAULT_CONFIG_PREFIX = "default_";
    public static final String BLANK_CONFIG_PREFIX = "blank_";


    public static final String NBT_PREFIX = "BacchanalianMobs_" ;


    public static final String MESSAGE_PREFIX = "message.bacchanalianmobs.";

    public static boolean debug;
    public static boolean performanceDebug;


    public static boolean gameStagesIntegration;
    public static boolean spartanWeaponryIntegration;
    public static boolean srParasitesIntegration;
    public static boolean techgunsIntegration;
    public static boolean betterPlayerRespawnIntegration;
    public static boolean spiders2Integration;
    public static boolean mutantBeastsIntegration;
    // TODO more integrations
    public static boolean hbmIntegration;


    private final DynamicDifficulty dynamicDifficulty = new DynamicDifficulty();

    public static final Random random = new Random();


    public static final SimpleNetworkWrapper NETWORK = NetworkRegistry.INSTANCE.newSimpleChannel(Tags.MOD_ID);
    public static int networkIndex = 0;

    @Mod.Instance
    public static BacchanalianMobs instance = new BacchanalianMobs();

    @SidedProxy(clientSide = "com.purplerupter.bacchanalianmobs.etc.proxy.ClientProxy", serverSide = "com.purplerupter.bacchanalianmobs.etc.proxy.CommonProxy")
    public static CommonProxy proxy;


    public static final CreativeTabs CREATIVE_TAB = new BacchanalianTab();

    public static final String GAME_RULE_GRIEFING = "mobGriefing"; // TODO for the digging and breaking system


    private static final Executor$ForkJoinPool FORK_JOIN_POOL_EXECUTOR = Executor$ForkJoinPool.getInstance();
    private static final Executor$ThreadPoolExecutor THREAD_POOL_EXECUTOR = Executor$ThreadPoolExecutor.getInstance();

    public static final Logger LOGGER = LogManager.getLogger(Tags.MOD_NAME);

    public static IAsyncExecutor getExecutor() {
        // TODO другие executor'ы и логика их выбора

        if (false) {
            return THREAD_POOL_EXECUTOR;
        }

        return FORK_JOIN_POOL_EXECUTOR;
    }



    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {

        gameStagesIntegration = Loader.isModLoaded("gamestages");
        spartanWeaponryIntegration = Loader.isModLoaded("spartanweaponry");
        srParasitesIntegration = Loader.isModLoaded(Compat.srparasitesId);
        techgunsIntegration = Loader.isModLoaded(Compat.techgunsId);
        betterPlayerRespawnIntegration = Loader.isModLoaded("betterplayerrespawn");

        spiders2Integration = Loader.isModLoaded("spiderstpo");
        mutantBeastsIntegration = Loader.isModLoaded("mutantbeasts");

        if (gameStagesIntegration) { System.out.println("Game Stages integration active"); }
        if (spartanWeaponryIntegration) { System.out.println("Spartan Weaponry integration active"); }
        if (srParasitesIntegration) { System.out.println("SRParasites integration active"); }
        if (techgunsIntegration) { System.out.println("Techguns integration active"); }
        if (betterPlayerRespawnIntegration) { System.out.println("Better Player Respawn integration active"); }

        /*
        Define count of available threads
         */
        AsyncExecutorMain.defineAvailableThreads();

//        configDir = new File(event.getModConfigurationDirectory(), CONFIG_ROOT_NAME);
//        if (!configDir.exists()) {
//            configDir.mkdirs();
//        }

        // Config profile
        configRoot = new File(event.getModConfigurationDirectory(), CONFIG_ROOT_NAME);
        if (!configRoot.exists()) {
            configRoot.mkdirs();
        }
        ConfigProfile.createProfileDefault(configRoot);
        ConfigProfile.createProfileBlank(configRoot);
        configDir = ConfigProfile.getConfigProfile(configRoot);

        // Main config and debug flags
        MinecraftForge.EVENT_BUS.register(new CommonConfig(configDir));
        debug = CommonConfig.allowDebugMessages;
        System.out.println("Debug mode is: " + debug);
        performanceDebug = CommonConfig.performanceAnalyse;
        System.out.println("Performance debug mode is: " + performanceDebug);

        // Utils
        MinecraftForge.EVENT_BUS.register(new DimensionTimeTracker());

        // Sounds
        MinecraftForge.EVENT_BUS.register(new InitSounds());

        // Content
        MinecraftForge.EVENT_BUS.register(new InitItems());
        BlocksAll.addBlocksToList();
        MinecraftForge.EVENT_BUS.register(new InitBlocks());
        InitTiles.initTileEntities();
        InitEntities.initEntities();
        MinecraftForge.EVENT_BUS.register(new InitEffects());
        MinecraftForge.EVENT_BUS.register(new LootConfigHandler(configDir));

        // Modules

        if (CommonConfig.enableDifficultyModule) {
            dynamicDifficulty.preInit(event);
            System.out.println("The Dynamic Difficulty module loaded (preInit)");
        } else {
            System.out.println("The Dynamic Difficulty module is disabled");
        }

        if (CommonConfig.enableEquipmentModule) {
//            MinecraftForge.EVENT_BUS.register(new EquipmentConfigHandler_OLD_CLASS(configDir));
            EquipmentConfigHandler.setInstance(configDir);
            System.out.println("The Equipment module loaded (preInit)");
        } else {
            System.out.println("The Equipment module is disabled");
        }

        if (CommonConfig.enableBreakBlocksModule) {
            MinecraftForge.EVENT_BUS.register(new BreakBlocksConfigHandler(configDir));
            if (techgunsIntegration) {
                System.out.println("Techguns integration active, load the 'Turret Destroying' content");
                MinecraftForge.EVENT_BUS.register(new TurretBlocksConfig(configDir));
                MinecraftForge.EVENT_BUS.register(new TurretDeathEventHandler());
            }
            System.out.println("The Break Blocks module loaded (pre init)");
        } else {
            System.out.println("The Break Blocks module is disabled");
        }

        if (CommonConfig.enablePillaringModule) {
            MinecraftForge.EVENT_BUS.register(new PillaringConfigHandler(configDir));
            System.out.println("The Pillaring module loaded (pre init)");
        } else {
            System.out.println("The Pillaring module is disabled");
        }

        if (CommonConfig.enablePillarBreakingModule) {
            MinecraftForge.EVENT_BUS.register(new PillarBreakingConfigHandler(configDir));
            System.out.println("The Pillar Breaking module loaded (pre init)");
        } else {
            System.out.println("The Pillar Breaking module is disabled");
        }

        // Proxies
        proxy.preInit(event);
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        proxy.init(event);
        if (CommonConfig.enableDifficultyModule) {
            dynamicDifficulty.init(event);
            System.out.println("The Dynamic Difficulty module loaded (init)");
        }
    }

    @Mod.EventHandler
    public void postInit(FMLPostInitializationEvent event) {
        proxy.postInit(event);
    }

    @Mod.EventHandler
    public void serverStarting(FMLServerStartingEvent event) {

        // Create multithreaded thread
//        AsyncTaskManager.runAsync(() -> {
//            System.out.println("Wow, multiple threads for Minecraft! That's insane!");
//        });

        // Commands
        event.registerServerCommand(new CommandShowDimensionTime());
        event.registerServerCommand(new CommandShowPlayerPersistentNBT());

        if (CommonConfig.enableDifficultyModule) {
            dynamicDifficulty.serverStarting(event);
            System.out.println("The Dynamic Difficulty module loaded (serverStarting)");
        }

        if (CommonConfig.enableRaidsModule) {
            initRaidCommands(event);
            System.out.println("The Raids module loaded (serverStarting)");
        }

        // TODO перенести в подходящее место
        if (CommonConfig.ingameDebug && CommonConfig.enableLordsModule) {
            event.registerServerCommand(new CommandMakeSpecificLord());
        }
    }

//    @Mod.EventHandler
//    public void onServerStopping(FMLServerStoppingEvent event) {
//        AsyncTaskManager.shutdown();
//    }

    public static String getModName() {
        return Tags.MOD_NAME.replaceAll(" ", "");
    }

}