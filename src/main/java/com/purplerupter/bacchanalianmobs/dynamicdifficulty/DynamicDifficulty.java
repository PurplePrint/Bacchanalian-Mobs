package com.purplerupter.bacchanalianmobs.dynamicdifficulty;

import com.purplerupter.bacchanalianmobs.BacchanalianMobs;
import com.purplerupter.bacchanalianmobs.aaalib.cache.data.entity.CachedEntityData;
import com.purplerupter.bacchanalianmobs.aaalib.provider.entity.EntityDataProvider;
import com.purplerupter.bacchanalianmobs.dynamicdifficulty.actions.PointsPerKill;
import com.purplerupter.bacchanalianmobs.dynamicdifficulty.actions.PointsPerSleep;
import com.purplerupter.bacchanalianmobs.dynamicdifficulty.changers.PassiveDifficultyChanger;
import com.purplerupter.bacchanalianmobs.dynamicdifficulty.commands.*;
import com.purplerupter.bacchanalianmobs.dynamicdifficulty.defaultdifficulty.DefaultDifficultyConfigHandler;
import com.purplerupter.bacchanalianmobs.dynamicdifficulty.event.PlayerLoginEvent;
import com.purplerupter.bacchanalianmobs.dynamicdifficulty.gamestages.GameStageConfigHandler;
import com.purplerupter.bacchanalianmobs.dynamicdifficulty.gamestages.GameStagesSupport;
import com.purplerupter.bacchanalianmobs.dynamicdifficulty.hud.*;
import com.purplerupter.bacchanalianmobs.dynamicdifficulty.passive.HPTracker;
import com.purplerupter.bacchanalianmobs.dynamicdifficulty.passive.effects.EffectsConfigHandler;
import com.purplerupter.bacchanalianmobs.dynamicdifficulty.passive.effects.EffectsDifficulty;
import com.purplerupter.bacchanalianmobs.dynamicdifficulty.passive.effects.EffectsEventHandler;
import com.purplerupter.bacchanalianmobs.dynamicdifficulty.passive.guns.config.GunsDamageConfig;
import com.purplerupter.bacchanalianmobs.dynamicdifficulty.passive.items.ItemCostConfig;
import com.purplerupter.bacchanalianmobs.dynamicdifficulty.passive.items.PointsPerItems;
import com.purplerupter.bacchanalianmobs.dynamicdifficulty.srparasites.DimensionTimeConfigHandler;
import com.purplerupter.bacchanalianmobs.dynamicdifficulty.srparasites.EvolutionPhaseTracker;
import com.purplerupter.bacchanalianmobs.dynamicdifficulty.utils.access.message.PacketDifficultyAction;
import com.purplerupter.bacchanalianmobs.dynamicdifficulty.utils.access.message.PacketDifficultyPassive;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.event.FMLServerStartingEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.text.DecimalFormat;

import static com.purplerupter.bacchanalianmobs.BacchanalianMobs.*;

public class DynamicDifficulty {
    public static final String DIFFICULTY_NBT_PREFIX = NBT_PREFIX + "Difficulty_";

    public static final String DIFFICULTY_POINTS_NBT_TAG = DIFFICULTY_NBT_PREFIX + "PlayerDifficultyPoints";
    public static final String RECENT_CHANGE_PREFIX = DIFFICULTY_NBT_PREFIX + "RecentChange_";
    public static final String RECENT_PASSIVE_DIFFICULTY_CHANGE = RECENT_CHANGE_PREFIX + "Passive";
    public static final String RECENT_ACTIVE_DIFFICULTY_CHANGE = RECENT_CHANGE_PREFIX + "Active";

    public static DecimalFormat df2 = new DecimalFormat("#.##"); // TODO

    public static PassiveDifficultyChanger passiveDifficultyChanger;
//    private static EffectsConfig effectsConfig;
//    private static Effects effects;
    private static EffectsDifficulty effects;
    public static PointsPerItems pointsPerItems;
    public static ItemCostConfig itemCostConfig;

    public void preInit(FMLPreInitializationEvent event) {
        MinecraftForge.EVENT_BUS.register(new DifficultyConfig(configDir));

        if (BacchanalianMobs.techgunsIntegration) {
            System.out.println("Techguns integration active. Load guns damage from the config");
            MinecraftForge.EVENT_BUS.register(new GunsDamageConfig(configDir));
        }

//        effectsConfig = new EffectsConfig(configDir);
//        effects = new Effects(effectsConfig);
        effects = new EffectsDifficulty();
//        final EffectsConfigHandler effectsConfigHandler = new EffectsConfigHandler(configDir);
//        EffectsConfigHandler.setInstance(effectsConfigHandler);
        EffectsConfigHandler.setInstance(configDir);
        MinecraftForge.EVENT_BUS.register(new EffectsEventHandler());

        itemCostConfig = new ItemCostConfig(configDir);
        MinecraftForge.EVENT_BUS.register(itemCostConfig);
        pointsPerItems = new PointsPerItems();

        MinecraftForge.EVENT_BUS.register(new HPTracker());
        passiveDifficultyChanger = new PassiveDifficultyChanger(effects, configDir);
        MinecraftForge.EVENT_BUS.register(passiveDifficultyChanger);

////        NETWORK.registerMessage(PacketDifficulty.Handler.class, PacketDifficulty.class, 0, Side.CLIENT);
//        NETWORK.registerMessage(PacketDifficultyPassive.Handler.class, PacketDifficultyPassive.class, networkIndex++, Side.CLIENT);
//        NETWORK.registerMessage(PacketDifficultyAction.Handler.class, PacketDifficultyAction.class, networkIndex++, Side.CLIENT);

        // Game Stages support
        if (gameStagesIntegration) {
            GameStageConfigHandler configHandlergs = new GameStageConfigHandler(configDir);
            MinecraftForge.EVENT_BUS.register(new GameStagesSupport(configHandlergs));
        }

        if (event.getSide() == Side.CLIENT) {
//            MinecraftForge.EVENT_BUS.register(DifficultyHud.INSTANCE);
            HUDConfig.init(configDir);
            initHUD();
            MinecraftForge.EVENT_BUS.register(new VisibilityKeybind());
        }

        if (BacchanalianMobs.srParasitesIntegration) {
            MinecraftForge.EVENT_BUS.register(new EvolutionPhaseTracker(configDir));
            MinecraftForge.EVENT_BUS.register(new DimensionTimeConfigHandler(configDir));
        }
        MinecraftForge.EVENT_BUS.register(new PointsPerSleep(configDir));
        MinecraftForge.EVENT_BUS.register(new PointsPerKill(configDir));
//        MinecraftForge.EVENT_BUS.register(new MultiplayerDifficultyModeConfig(configDir));
    }

    public void init(FMLInitializationEvent event) {
//        MinecraftForge.EVENT_BUS.register(new ServerEventHandler());
        MinecraftForge.EVENT_BUS.register(new PlayerLoginEvent());
    }

    public void serverStarting(FMLServerStartingEvent event) {
        event.registerServerCommand(new ShowPointsCommand());
        event.registerServerCommand(new CommandAddPoints());

        event.registerServerCommand(new CommandGetItemCost(itemCostConfig));

        event.registerServerCommand(new CommandShowPassiveBonuses());
        event.registerServerCommand(new CommandAddPassiveBonus());
        event.registerServerCommand(new CommandRemovePassiveBonus());

        event.registerServerCommand(new HUDCommand());
    }

    @SideOnly(Side.CLIENT)
    public void initHUD() {
        if (HUDConfig.useSimpleMode) {
            MinecraftForge.EVENT_BUS.register(DifficultyHudSimple.INSTANCE);

        } else {
            MinecraftForge.EVENT_BUS.register(DifficultyHud.INSTANCE);
        }
    }

    @Deprecated
    public static double difficultyFallback(final CachedEntityData entityData) {
        return DefaultDifficultyConfigHandler.getDefaultDifficulty(entityData);
    }

    public static double difficultyFallback(final EntityDataProvider entityData) {
        return DefaultDifficultyConfigHandler.getDefaultDifficulty(entityData);
    }

}