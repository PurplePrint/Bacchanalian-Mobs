package com.purplerupter.bacchanalianmobs.etc.proxy;

import com.purplerupter.bacchanalianmobs.BacchanalianMobs;
import com.purplerupter.bacchanalianmobs.Compat;
import com.purplerupter.bacchanalianmobs.ServerTick;
import com.purplerupter.bacchanalianmobs.WorldTick;
import com.purplerupter.bacchanalianmobs.aaa.DebugMutexBits;
import com.purplerupter.bacchanalianmobs.aaalib.cache.manager.main.EnumDataLifespanMode;
import com.purplerupter.bacchanalianmobs.aaalib.cache.manager.main.EnumUpdateFrequencyMode;
import com.purplerupter.bacchanalianmobs.aaalib.event.EntityDeathEventHandler;
import com.purplerupter.bacchanalianmobs.aaalib.event.EntityUpdateEventHandler;
import com.purplerupter.bacchanalianmobs.aaalib.event.WorldLoadEventHandler;
import com.purplerupter.bacchanalianmobs.aaalib.exec.Executor$ThreadPoolExecutor;
import com.purplerupter.bacchanalianmobs.aaalib.systems.multipliers.Multipliers;
import com.purplerupter.bacchanalianmobs.aaalib.systems.multipliers.MultipliersConfigHandler;
import com.purplerupter.bacchanalianmobs.aaalib.systems.sequences.SequencesConfigHandler;
import com.purplerupter.bacchanalianmobs.aaalib.systems.sequences.SequencesHandler;
import com.purplerupter.bacchanalianmobs.aiutils.passability.ComplexFreeSpaceChecker;
import com.purplerupter.bacchanalianmobs.consequences.ConsequenceEventHandler;
import com.purplerupter.bacchanalianmobs.consequences.ConsequencesConfigHandler;
import com.purplerupter.bacchanalianmobs.content.etc.events.RestorePlayerMaxHealth;
import com.purplerupter.bacchanalianmobs.content.loot.LootDrop;
import com.purplerupter.bacchanalianmobs.dynamicdifficulty.MultiplayerDifficultyAndTimeModeConfig;
import com.purplerupter.bacchanalianmobs.dynamicdifficulty.defaultdifficulty.DefaultDifficultyConfigHandler;
import com.purplerupter.bacchanalianmobs.entityconfig.DamageConfig;
import com.purplerupter.bacchanalianmobs.entityconfig.DamageEventHandler;
import com.purplerupter.bacchanalianmobs.entityconfig.PotionEffectsConfig;
import com.purplerupter.bacchanalianmobs.entityconfig.ScalingPropsConfig;
import com.purplerupter.bacchanalianmobs.etc.CommonConfig;
import com.purplerupter.bacchanalianmobs.etc.MemoryLeakCleaner;
import com.purplerupter.bacchanalianmobs.etc.MobList;
import com.purplerupter.bacchanalianmobs.etc.events.*;
import com.purplerupter.bacchanalianmobs.etc.events.player.HandlePlayerRespawn;
import com.purplerupter.bacchanalianmobs.etc.events.player.PlayerEvents;
import com.purplerupter.bacchanalianmobs.etc.events.player.PlayerJoinWorld;
import com.purplerupter.bacchanalianmobs.etc.network.NetworkHandler;
import com.purplerupter.bacchanalianmobs.etc.utils.DimensionTracker;
import com.purplerupter.bacchanalianmobs.etc.utils.entity.ValidEntityClass;
import com.purplerupter.bacchanalianmobs.etc.utils.server.RenderDistanceManager;
import com.purplerupter.bacchanalianmobs.features.FeaturesConfig;
import com.purplerupter.bacchanalianmobs.features.creeper.CreeperFireCrater;
import com.purplerupter.bacchanalianmobs.features.general.avoidexplosions.HandleCreeper;
import com.purplerupter.bacchanalianmobs.features.general.avoidexplosions.HandleTNT;
import com.purplerupter.bacchanalianmobs.features.general.contusion.ExplosionHandler;
import com.purplerupter.bacchanalianmobs.features.general.longleap.DisableFallDamage;
import com.purplerupter.bacchanalianmobs.features.general.riding.StartRiding;
import com.purplerupter.bacchanalianmobs.features.spider.web.WebOnAttack;
import com.purplerupter.bacchanalianmobs.innovationai.pathfinding.navdata.InitNavData;
import com.purplerupter.bacchanalianmobs.lords.config.LordsConfigHandler_NEW;
import com.purplerupter.bacchanalianmobs.lords.debug.DebugEvent;
import com.purplerupter.bacchanalianmobs.lords.event.LordEvents;
import com.purplerupter.bacchanalianmobs.lords.loot.LootEventHandler;
import com.purplerupter.bacchanalianmobs.lords.spawn.LordSpawnEvent;
import com.purplerupter.bacchanalianmobs.raid.config.RaidConfig;
import com.purplerupter.bacchanalianmobs.raid.config.RaidConfigHandler;
import com.purplerupter.bacchanalianmobs.raid.scheduler.RaidSchedulerEvents;
import com.purplerupter.bacchanalianmobs.raid.scheduler.tick.TravelersAnchorSafeTimeTicking;
import com.purplerupter.bacchanalianmobs.raid.scheduler.utils.SpawnAreaUtils;
import com.purplerupter.bacchanalianmobs.reaching.main.AdvancedTargetReachingMain;
import com.purplerupter.bacchanalianmobs.sight.config.SightConfig;
import com.purplerupter.bacchanalianmobs.sight.tracking.event.DifficultyChange;
import com.purplerupter.bacchanalianmobs.sight.tracking.event.MobDeath;
import com.purplerupter.bacchanalianmobs.sight.tracking.event.PlayerLoginEvent;
import com.purplerupter.bacchanalianmobs.sight.tracking.event.PlayerRespawn;
import com.purplerupter.bacchanalianmobs.transport.config.TransportConfigHandler;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPostInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;

import static com.purplerupter.bacchanalianmobs.BacchanalianMobs.configDir;
import static com.purplerupter.bacchanalianmobs.BacchanalianMobs.debug;
import static com.purplerupter.bacchanalianmobs.etc.tweaks.MaxHealthLimit.changeMaxHealthLimit;
import static com.purplerupter.bacchanalianmobs.lords.ability.main.AbilityManager.initAbilities;
import static com.purplerupter.bacchanalianmobs.lords.buff.main.BuffManager.loadBuffClasses;

public class CommonProxy {

    public static DamageConfig damageConfig;

    public static ScalingPropsConfig scalingPropsConfig;

    public void preInit(FMLPreInitializationEvent event) {

        System.out.println("preInit from CommonProxy");

        // TODO remove debug
        if (false) {
            MinecraftForge.EVENT_BUS.register(new DebugMutexBits.Tick());
        }


        // TODO упорядочить
        MinecraftForge.EVENT_BUS.register(new LootDrop());
        AdvancedTargetReachingMain.initReachAIPriorities();
        Executor$ThreadPoolExecutor.showCoreCount();
        EnumUpdateFrequencyMode.initIntervals();
        EnumDataLifespanMode.initLifespans();

        // TODO упорядочить
        // Config-specific stuff
        final SequencesConfigHandler sequencesConfigHandler = new SequencesConfigHandler(configDir);
        MinecraftForge.EVENT_BUS.register(sequencesConfigHandler);
        SequencesConfigHandler.setInstance(sequencesConfigHandler);
        MinecraftForge.EVENT_BUS.register(new SequencesHandler(sequencesConfigHandler));

        // TODO упорядочить
        InitNavData.initNavData$Pre(event);

        final MultipliersConfigHandler multipliersConfigHandler = new MultipliersConfigHandler(configDir);
        MinecraftForge.EVENT_BUS.register(multipliersConfigHandler);
        MultipliersConfigHandler.setInstance(multipliersConfigHandler);
        MinecraftForge.EVENT_BUS.register(new Multipliers(multipliersConfigHandler));

        final DefaultDifficultyConfigHandler defaultDifficultyConfigHandler = new DefaultDifficultyConfigHandler(configDir);
        MinecraftForge.EVENT_BUS.register(defaultDifficultyConfigHandler);
        DefaultDifficultyConfigHandler.setInstance(defaultDifficultyConfigHandler);

        // TODO реструктурировать вызов методов для многопотока и кэша
        MinecraftForge.EVENT_BUS.register(new WorldLoadEventHandler());
        // TODO упорядочить
        MinecraftForge.EVENT_BUS.register(new EntityUpdateEventHandler());
        MinecraftForge.EVENT_BUS.register(new EntityDeathEventHandler());



        // Снять лимит 1024 для максимального ХП мобов
        changeMaxHealthLimit(CommonConfig.newMaxHealthLimit);


        // Enderman bullet dodge
        MinecraftForge.EVENT_BUS.register(new EndermanHit());
        Compat.initNotRangedWeapon(null); // Дополнительный список ближнего Techguns оружия на будущее


        // configs
//        ScalingPropsConfig config1 = null;
        MinecraftForge.EVENT_BUS.register(new MultiplayerDifficultyAndTimeModeConfig(configDir));


        MinecraftForge.EVENT_BUS.register(new MobList(configDir));


        // Event handlers
        // TODO регистрировать обработчики событий позже, так как некоторые структуры данных не инициализированы на этом этапе
//        MinecraftForge.EVENT_BUS.register(new LivingUpdate());
//        MinecraftForge.EVENT_BUS.register(new LivingHurt());

        // TODO перенести в подходящее место
        MinecraftForge.EVENT_BUS.register(new MemoryLeakCleaner());


        if (CommonConfig.enableContentModule) {
//            MinecraftForge.EVENT_BUS.register(new UpdatePotionEffects());
        }


        if (CommonConfig.enableEntityConfigModule) {
            if (debug) { System.out.println("[EntityConfig] Pre-Initialization started."); }

            // deprecated
//            AttackAndDefenseConfig_OLD config = new AttackAndDefenseConfig_OLD(configDir);
//            MinecraftForge.EVENT_BUS.register(new AttackAndDefenseEventHandler_OLD(config));

            damageConfig = new DamageConfig(configDir);
            MinecraftForge.EVENT_BUS.register(new DamageEventHandler());

            scalingPropsConfig = new ScalingPropsConfig(configDir);
//            MinecraftForge.EVENT_BUS.register(new ScalingPropsEventHandler(config1));

            MinecraftForge.EVENT_BUS.register(new PotionEffectsConfig(configDir));

            if (debug) { System.out.println("[EntityConfig] Pre-Initialization completed."); }

        } else {
            System.out.println("The Entity Config module is disabled");
        }


        if (CommonConfig.enableConsequencesModule) {
            if (debug) { System.out.println("[Consequence] Pre-Initialization started."); }

            final ConsequencesConfigHandler consequencesConfigHandler = new ConsequencesConfigHandler(configDir);
            MinecraftForge.EVENT_BUS.register(consequencesConfigHandler);
            ConsequencesConfigHandler.setInstance(consequencesConfigHandler);
            MinecraftForge.EVENT_BUS.register(new ConsequenceEventHandler(consequencesConfigHandler));

            if (debug) { System.out.println("[Consequence] Pre-Initialization completed."); }

        } else {
            System.out.println("The Consequences module is disabled");
        }


        if (CommonConfig.enableConsequencesModule) {
            if (debug) { System.out.println("[Consequences] Pre-Initialization started."); }
            MinecraftForge.EVENT_BUS.register(new ConsequencesConfigHandler(configDir));

        } else {
            System.out.println("The Consequences module is disabled");
        }


//        if (CommonConfig.enableEquipmentModule) {
//            if (debug) { System.out.println("[Equipment] Pre-Initialization started."); }
//
//        } else {
//            System.out.println("The Equipment module is disabled");
//        }


        if (CommonConfig.enableTransportModule) {
            System.out.println("Init 'Transport' module classes on server side (CommonProxy)");

            MinecraftForge.EVENT_BUS.register(new TransportConfigHandler(configDir));
        } else {
            System.out.println("The Transport module is disabled");
        }


        System.out.println("Init event handlers on server side (CommonProxy)");
//        MinecraftForge.EVENT_BUS.register(new MobSpawnEventHandler(scalingPropsConfig));
        MinecraftForge.EVENT_BUS.register(new EntityJoin());
        MinecraftForge.EVENT_BUS.register(new HandleEntityAttack());
        MinecraftForge.EVENT_BUS.register(new ServerTick());
        MinecraftForge.EVENT_BUS.register(new WorldTick());
//        MinecraftForge.EVENT_BUS.register(new LivingHurtHandler());


        if (CommonConfig.enableFeaturesModule) {
            System.out.println("Init 'Features' module classes on server side (CommonProxy)");

            MinecraftForge.EVENT_BUS.register(new FeaturesConfig(configDir));

            MinecraftForge.EVENT_BUS.register(new HandleCreeper());
            MinecraftForge.EVENT_BUS.register(new HandleTNT());
            MinecraftForge.EVENT_BUS.register(new DisableFallDamage());
//            MinecraftForge.EVENT_BUS.register(new ChargedCreeper());
            MinecraftForge.EVENT_BUS.register(new CreeperFireCrater());
            MinecraftForge.EVENT_BUS.register(new StartRiding());
            MinecraftForge.EVENT_BUS.register(new WebOnAttack());
            MinecraftForge.EVENT_BUS.register(new ExplosionHandler());
        } else {
            System.out.println("The Features module is disabled");
        }


        if (CommonConfig.enableSightModule) {
            System.out.println("Init 'Sight' module classes on server side (CommonProxy)");
            MinecraftForge.EVENT_BUS.register(new SightConfig(configDir));

            MinecraftForge.EVENT_BUS.register(new PlayerLoginEvent());
            MinecraftForge.EVENT_BUS.register(new PlayerRespawn());
            MinecraftForge.EVENT_BUS.register(new MobDeath());
            MinecraftForge.EVENT_BUS.register(new DifficultyChange());

//            SightNetwork.registerSightPacketsClient();

//            MinecraftForge.EVENT_BUS.register(new AwarenessEvents());
        } else {
            System.out.println("The 'Sight' module is disabled");
        }


        if (CommonConfig.enableHealthBoostModule) {
            System.out.println("Init 'Health Boost' module classes on server side (CommonProxy)");

            MinecraftForge.EVENT_BUS.register(new RestorePlayerMaxHealth());
        } else {
            System.out.println("The Health Boost module is disabled");
        }


        if (CommonConfig.enableLordsModule) {
            if (CommonConfig.ingameDebug) {
                MinecraftForge.EVENT_BUS.register(new DebugEvent());
            }
            initAbilities();
//            AbilityBase.initAbilityNames();
            loadBuffClasses();
//            MinecraftForge.EVENT_BUS.register(new LordsConfigHandler_OLD(configDir));
            final LordsConfigHandler_NEW lordConfigHandler_Instance = new LordsConfigHandler_NEW(configDir);
            MinecraftForge.EVENT_BUS.register(lordConfigHandler_Instance);
            LordsConfigHandler_NEW.setInstance(lordConfigHandler_Instance);
            LordSpawnEvent.setHandler(lordConfigHandler_Instance);
            NetworkHandler.registerLordsCommon();
//            MinecraftForge.EVENT_BUS.register(new RoughSpeedBooster());
//            MinecraftForge.EVENT_BUS.register(new AttackEvent());
            MinecraftForge.EVENT_BUS.register(new LordEvents());
            MinecraftForge.EVENT_BUS.register(new LootEventHandler());
        }


        if (CommonConfig.enableRaidsModule) {
            System.out.println("Init 'Raids' module classes on server side (CommonProxy)");

            MinecraftForge.EVENT_BUS.register(new HandlePlayerRespawn());
            MinecraftForge.EVENT_BUS.register(new PlayerJoinWorld());
            MinecraftForge.EVENT_BUS.register(new SpawnAreaUtils());
            MinecraftForge.EVENT_BUS.register(new RaidSchedulerEvents());

            // Config
            RaidConfigHandler raidConfigHandler = new RaidConfigHandler(configDir);
            MinecraftForge.EVENT_BUS.register(new RaidConfig(raidConfigHandler));

            if (BacchanalianMobs.betterPlayerRespawnIntegration) {
                MinecraftForge.EVENT_BUS.register(new TravelersAnchorSafeTimeTicking());
            }
        } else {
            System.out.println("The Raids module is disabled");
        }


        // Event handlers
        MinecraftForge.EVENT_BUS.register(new LivingUpdate());
        MinecraftForge.EVENT_BUS.register(new HandleLivingDeath());
//        MinecraftForge.EVENT_BUS.register(new LivingHurt());


        // Utils
        ComplexFreeSpaceChecker.initPseudoNotFullBlocks(null); // Вероятно, совместная работа с другими модами потребует создать список их "псевдо-прозрачных" блоков
        ValidEntityClass.initFlyingEntities(null);
        MinecraftForge.EVENT_BUS.register(new DimensionTracker());
        MinecraftForge.EVENT_BUS.register(new RenderDistanceManager());
        MinecraftForge.EVENT_BUS.register(new PlayerEvents());
    }

    public void init(FMLInitializationEvent event) {
//        addMapping(EntityBatSmart.class, "bat_smart", 0, 64, 2, true);
    }

    public void postInit(FMLPostInitializationEvent event) {

    }

    public void onAirPacket(int air) {

    }

//    public void addMapping(Class par0Class, String par1Str, int entityId, int distSync, int tickRateSync, boolean syncMotion) {
//        EntityRegistry.registerModEntity(new ResourceLocation(Tags.MOD_ID, par1Str), par0Class, par1Str, entityId, BacchanalianMobs.instance, distSync, tickRateSync, syncMotion);
//    }
}
