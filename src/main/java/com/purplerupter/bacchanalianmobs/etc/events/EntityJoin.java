package com.purplerupter.bacchanalianmobs.etc.events;

import com.purplerupter.bacchanalianmobs.BacchanalianMobs;
import com.purplerupter.bacchanalianmobs.aaa.DebugEntityAIAttackMelee;
import com.purplerupter.bacchanalianmobs.aaa.DebugPathVisualisation;
import com.purplerupter.bacchanalianmobs.aaalib.cache.WorldCachedPlayersData;
import com.purplerupter.bacchanalianmobs.aaalib.cache.data.entity.CachedPlayerData;
import com.purplerupter.bacchanalianmobs.aaalib.datastructures.set.RandomElement;
import com.purplerupter.bacchanalianmobs.aaalib.debug.Crash;
import com.purplerupter.bacchanalianmobs.aaalib.provider.entity.EntityLivingDataProvider;
import com.purplerupter.bacchanalianmobs.aaalib.provider.entity.EntityPlayerDataProvider;
import com.purplerupter.bacchanalianmobs.ai.RotateBodyAndHeadAI;
import com.purplerupter.bacchanalianmobs.ai.TaskReseter;
import com.purplerupter.bacchanalianmobs.breakblocks_new.InitBreakBlocks;
import com.purplerupter.bacchanalianmobs.equipment.EquipmentConfigHandler;
import com.purplerupter.bacchanalianmobs.etc.CommonConfig;
import com.purplerupter.bacchanalianmobs.etc.datastorage.*;
import com.purplerupter.bacchanalianmobs.etc.proxy.CommonProxy;
import com.purplerupter.bacchanalianmobs.etc.satellite.SatelliteMob;
import com.purplerupter.bacchanalianmobs.etc.satellite.SatelliteType;
import com.purplerupter.bacchanalianmobs.etc.utils.object.EntityKey;
import com.purplerupter.bacchanalianmobs.etc.utils.object.EntityKeyLong;
import com.purplerupter.bacchanalianmobs.lords.LordsMain;
import com.purplerupter.bacchanalianmobs.lords.ability.AbilityHydra;
import com.purplerupter.bacchanalianmobs.lords.ability.main.AbilityBase;
import com.purplerupter.bacchanalianmobs.lords.event.LordEvents;
import com.purplerupter.bacchanalianmobs.lords.spawn.etc.LordSpawnInputData;
import com.purplerupter.bacchanalianmobs.pillaring.ai.Pillaring;
import com.purplerupter.bacchanalianmobs.raid.RaidMain;
import com.purplerupter.bacchanalianmobs.raid.config.object.modifiers.*;
import com.purplerupter.bacchanalianmobs.raid.config.object.modifiers.utils.OverrideMode;
import com.purplerupter.bacchanalianmobs.reaching.ai.AdvancedReachingAI;
import com.purplerupter.bacchanalianmobs.sight.NearbyBeaconEntityAI;
import com.purplerupter.bacchanalianmobs.sight.main.SightTasksPriority;
import com.purplerupter.bacchanalianmobs.transport.config.TransportConfig;
import net.minecraft.entity.*;
import net.minecraft.entity.ai.EntityAIAttackMelee;
import net.minecraft.entity.ai.EntityAITasks;
import net.minecraft.entity.monster.EntityCreeper;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.EnumHand;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.fml.common.eventhandler.Event;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import org.apache.commons.lang3.tuple.Pair;

import javax.annotation.Nullable;
import java.util.*;

import static com.purplerupter.bacchanalianmobs.BacchanalianMobs.debug;
import static com.purplerupter.bacchanalianmobs.breakblocks.BreakBlocksSpawnHandler.processBreakBlocks;
import static com.purplerupter.bacchanalianmobs.entityconfig.main.EntityConfigSpawnHandler.processEntityConfig;
import static com.purplerupter.bacchanalianmobs.entityconfig.main.EntityConfigSpawnHandler.processScalingProps;
import static com.purplerupter.bacchanalianmobs.equipment.EquipmentSpawnHandler_OLD_CLASS.getEquipmentFromRaidConfig;
import static com.purplerupter.bacchanalianmobs.etc.MobList.passForMob;
import static com.purplerupter.bacchanalianmobs.etc.events.MobSpawnEventHandler.LORD_DATA_FOR_MOBS;
import static com.purplerupter.bacchanalianmobs.etc.utils.player.FindNearestPlayer.findNearestPlayer;
import static com.purplerupter.bacchanalianmobs.features.FeaturesSpawnHandler.applyFeaturesToMob;
import static com.purplerupter.bacchanalianmobs.features.FeaturesSpawnHandler.processFeatures;
import static com.purplerupter.bacchanalianmobs.lords.LordsMain.*;
import static com.purplerupter.bacchanalianmobs.lords.ability.AbilityHydra.HYDRA_HOST_NBT_TAG;
import static com.purplerupter.bacchanalianmobs.lords.ability.AbilityMinions.MINION_NBT_TAG;
import static com.purplerupter.bacchanalianmobs.lords.spawn.LordSpawnEvent.processLordSpawnFIRST;
import static com.purplerupter.bacchanalianmobs.lords.spawn.LordSpawnEvent.processLordSpawnSECOND;
import static com.purplerupter.bacchanalianmobs.pathfinding.EntityPathPriority.processPrioritiesForEntity;
import static com.purplerupter.bacchanalianmobs.pathfinding.main.SetCustomNavigator.applyNavigatorIfAllowed;
import static com.purplerupter.bacchanalianmobs.pathfinding.old.ladder.SetLadderAI.setLadderClimbingAIIfAllowed;
import static com.purplerupter.bacchanalianmobs.pillarbreaking.PillarBreakingSpawnHandler.processPillarBreaking;
import static com.purplerupter.bacchanalianmobs.pillaring.PillaringSpawnHandler.processPillaring;
import static com.purplerupter.bacchanalianmobs.raid.RaidMain.RAID_MOB_SPAWN_NAME_TAG;
import static com.purplerupter.bacchanalianmobs.raid.RaidMain.RAID_PROFILE_NAME_TAG;
import static com.purplerupter.bacchanalianmobs.raid.config.RaidConfig.raidConfigHandler;
import static com.purplerupter.bacchanalianmobs.raid.executing.RaidTick.TARGET_PLAYER_FOR_MOB_TAG;
import static com.purplerupter.bacchanalianmobs.reaching.main.AdvancedTargetReachingMain.setAdvancedReachingForMob;
import static com.purplerupter.bacchanalianmobs.sight.config.SightConfig.enableBeaconsFinderForMob;
import static com.purplerupter.bacchanalianmobs.transport.TransportSpawnHandler.processTransport;
import static com.purplerupter.bacchanalianmobs.transport.config.TransportConfigHandler.getTransportConfig;

public class EntityJoin {

    public static final String NATURAL_SPAWN_TARGET_PLAYER_NAME = BacchanalianMobs.NBT_PREFIX + "TargetPlayerName_NaturalSpawn";

    public static final String TAG_PROCESSED = BacchanalianMobs.NBT_PREFIX + "ThisEntityAlreadyProcessed";

//    public static final Map< UUID, Pair<EntityLiving, EntityKeyLong> > WAITING_SATELLITES = new HashMap<>();
//    public static final Map< EntityKeyLong, Pair<UUID, EntityLiving> > WAITING_SATELLITES = new HashMap<>();
//    public static final Map< EntityKeyLong, List<EntityLiving> > WAITING_SATELLITES = new HashMap<>();

    public static final Map< EntityKeyLong, List<EntityLiving> > WAITING_MINIONS = new HashMap<>(); // TODO утечка памяти, если не очищать вручную!
    public static final Map< EntityKeyLong, List<EntityLiving> > WAITING_HYDRA_CLONES = new HashMap<>(); // TODO утечка памяти, если не очищать вручную!

    public static final Map<EntityKey, DefaultMobData> DEFAULT_DATA_FOR_MOBS = new HashMap<>(); // TODO утечка памяти, если не очищать вручную!

    @SubscribeEvent(priority = EventPriority.HIGH)
    public void onEntityJoinWorld(final EntityJoinWorldEvent event) {

        // Только правильные события
        if (invalidEvent(event)) {
            return;
        }

//        // TODO test
//        if (!(event.getEntity() instanceof EntityCreeper)) {
//            event.setCanceled(true);
//            return;
//        }


        /*
          Хранилище всех ранее присутствующих в мире игроков.
          Решает проблему, когда мобы могут присоединиться к миру раньше целевого игрока:
          в таком случае, данные целевого игрока будут получены из кэша.
         */
        final WorldCachedPlayersData cachedPlayers = WorldCachedPlayersData.get(event.getWorld());

        // Кэшировать данные всех игроков в этом мире.
        // Мобы присоединяются к миру достаточно часто, чтобы данные об игроках были актуальными,
        // и достаточно редко чтобы не создать проблем с производительностью.
        // "Ленивый режим": данные игрока не будут обновляться чаще, чем раз в N секунд (по умолчанию - 7 секунд).
        for (final EntityPlayer player : event.getWorld().playerEntities) {
            cachedPlayers.updatePlayerLazy(player);
        }


        // Определить основные данные моба
        final Entity entity = event.getEntity();
        final EntityLiving livingEntity = (EntityLiving) entity;
        final String entityID = EntityList.getKey(entity).toString();
        final EntityKey key = EntityKey.getKey(livingEntity);
        final World world = event.getWorld();

        // Определить статус рейдового моба (или его отсутствие)
//        final SatelliteType satelliteType = SatelliteMob.getSatelliteStatus(livingEntity);
        final boolean raidMob = livingEntity.getEntityData().hasKey(RaidMain.RAID_MOB);


        /*
          General black list
          Пропустить мобов, внесенных в черный список
         */
        if (!raidMob) {
            if (passForMob(entityID)) {
                return;
            }
        }


        if (debug) { System.out.println(
                "[" + event.getClass().getSimpleName() + "] Entity: " + livingEntity.getName()
                        + "; Position: " + (int) livingEntity.posX + ", " + (int) livingEntity.posY + ", " + (int) livingEntity.posZ
                        + "; Unique Key: " + key.toString()
        ); }


        /*
          Определить статус спутника для этого моба.
          Если это моб-спутник - попытаться найти его моба-владельца.
          Если моб-владелец не найден - добавить спутника в очередь и ждать присоединения владельца к миру.
         */
        // TODO Copy-paste. Don't Repeat Yourself!
        final SatelliteType satelliteType = SatelliteMob.getSatelliteStatus(livingEntity);
        // Некоторые миньоны не могут получать те же усиления, которые могут получать обычные мобы.
        final boolean weakenedSatellite = satelliteType.isWeakenedSatellite();
        final boolean minion;
        final boolean hydraClone;
        if (satelliteType.isSatellite()) {

            EntityKeyLong ownerKey = null;
            @Nullable Entity owner;

            minion = livingEntity.getEntityData().hasKey(MINION_NBT_TAG);
            if (minion) {
                ownerKey = getOwnerKey(livingEntity, MINION_NBT_TAG);
                owner = EntityKeyLong.getEntityFromKey(ownerKey, world);
                if (owner == null) {
                    // Моб-владелец ещё не приссоединился к миру
                    final List<EntityLiving> waitingMinions = WAITING_MINIONS.computeIfAbsent(ownerKey, k -> new ArrayList<>());
                    waitingMinions.add(livingEntity);
                } else {
                    // Моб-владелец есть в мире - выполнить нужный код-привязку сразу же
                    processSatelliteMinion(livingEntity, (EntityLiving) owner);
                }
            }

            hydraClone = livingEntity.getEntityData().hasKey(HYDRA_HOST_NBT_TAG);
            if (hydraClone) {
                ownerKey = getOwnerKey(livingEntity, HYDRA_HOST_NBT_TAG);
                owner = EntityKeyLong.getEntityFromKey(ownerKey, world);
                if (owner == null) {
                    final List<EntityLiving> waitingHydraClones = WAITING_HYDRA_CLONES.computeIfAbsent(ownerKey, k -> new ArrayList<>());
                    waitingHydraClones.add(livingEntity);
                } else {
                    processHydraClone(livingEntity, (EntityLiving) owner);
                }
            }

        } else {
            minion = hydraClone = false;

            // Проверять каждого присоединяющегося моба - является ли он хозяином для ждущих мобов-спутников
            // Лучше буду выполнять этот код позже, вслед за обработкой данных лорда для моба.

//            final EntityKeyLong keyLong = EntityKeyLong.getKeyFromEntity(livingEntity);
//            List<EntityLiving> satellitesForThisOwner;
//            if (WAITING_MINIONS.containsKey(keyLong)) {
//                satellitesForThisOwner = WAITING_MINIONS.get(keyLong);
//                if (debug) { System.out.println("This is a Minions owner. Processing " + satellitesForThisOwner.size() + " satellites..."); }
//                for (final EntityLiving satellite : satellitesForThisOwner) {
//                    processSatelliteMinion(satellite, livingEntity);
//                }
//            }
//            if (WAITING_HYDRA_CLONES.containsKey(keyLong)) {
//                satellitesForThisOwner = WAITING_HYDRA_CLONES.get(keyLong);
//                if (debug) { System.out.println("This is a Hydra host. Processing " + satellitesForThisOwner.size() + " satellites..."); }
//                for (final EntityLiving satellite : satellitesForThisOwner) {
//                    processHydraClone(satellite, livingEntity);
//                }
//            }
        }


        /*
          Определить целевого игрока.
          Данные так или иначе будут взяты из кэша, чтобы решить проблему с порядком загрузки Entity.
         */
        CachedPlayerData playerData = null;
        @Nullable EntityPlayer targetPlayer = null;
        @Nullable String targetPlayerName = null;

        // Если моб заспавнен в рейде - он будет иметь тег целевого игрока, для которого и был создан рейд
        // Но этот тег так же используется и в других целях, кроме как для рейда // TODO в каких целях?
        if (livingEntity.getEntityData().hasKey(TARGET_PLAYER_FOR_MOB_TAG)) {
            targetPlayerName = livingEntity.getEntityData().getString(TARGET_PLAYER_FOR_MOB_TAG);
            targetPlayer = world.getMinecraftServer().getPlayerList().getPlayerByUsername(
                    targetPlayerName
            );

            if (targetPlayer == null) {
                // Получить данные об отсутствующем в данный момент игроке, если именно этот игрок является целевым.
                playerData = cachedPlayers.getPlayerDataFromCache(targetPlayerName);
            }
        }

        // Найти игрока поблизости, если данные о цели не заполнены, и целевой игрок не найден.
//        if (targetPlayer == null) {
        if (playerData == null) {
            if (targetPlayer == null) {
                targetPlayer = findNearestPlayer(livingEntity, world);
            }
        }

        // Получить все нужные данные об игроке в кастомном формате (кэш), и работать с этим форматом, а не с Entity напрямую.
        // Только если данные о цели всё ещё не заполнены.
        if (playerData == null) {
            if (targetPlayer != null) {
                // Получить кэш из существующего сейчас в мире EntityPlayer
                playerData = CachedPlayerData.getDataForPlayer(targetPlayer); // TODO это правильное использование или нет?

            } else {
                /*
                  Получить данные о ближайшем игроке, взятые из World
                 */
                final Set<CachedPlayerData> suitablePlayers = new HashSet<>();
                final Set<CachedPlayerData> oldPlayers = new HashSet<>();

                final List<CachedPlayerData> worldCachedPlayers = cachedPlayers.getSortedByDistanceXZ(entity.posX, entity.posZ);
                for (final CachedPlayerData aPlayerDataFromWorld : worldCachedPlayers) {
//                    if (aPlayerDataFromWorld.isSuitableByOnlineTime()) { // Если игрок был на этом месте когда-то давно, и больше не появлялся - он не подходит
                    // Если игрок был на этом месте когда-то давно, и больше не появлялся - он не подходит.
                    // Но в одиночной игре это не имеет смысла - игрок только один.
                    // TODO а что если одиночный мир был расшарен по сети, туда подключилась пара человек, и больше не заходили? Проблема!!!
                    if (worldCachedPlayers.size() == 1 || aPlayerDataFromWorld.isSuitableByOnlineTime()) {
                        suitablePlayers.add(aPlayerDataFromWorld);
                    } else {
                        oldPlayers.add(aPlayerDataFromWorld);
                    }
                }

                // Выбор случайного игрока.
                // Это лучшее решение, если на небольшой территории находится несколько игроков.
                if (!suitablePlayers.isEmpty()) {
                    playerData = RandomElement.getRandomElement(suitablePlayers, livingEntity);

                } else if (playerData == null && suitablePlayers.isEmpty() && !oldPlayers.isEmpty()) {
                    if (oldPlayers.size() != 1) { // Don't send message for single player
                        if (debug) { System.out.println("Could not find data for a player who was online recently. Old player data will be used."); }
                    }
                    playerData = RandomElement.getRandomElement(oldPlayers, livingEntity);
                }
            }
        }

        if (playerData == null) {
//            if (debug) { System.err.println("Player data is null. This is unexpected behavior! Entity: " + livingEntity); }
            if (debug) { System.err.println("Player data is null! Entity: " + livingEntity +
                    " This is either unexpected behavior, or it is behavior that is possible for mobs" +
                    " that are spawned too early right after creation a new world."); }

//            if (debug) { System.err.println("Possible explanation: For some reason, the mob spawned far away from the nearest players." +
//                    " This may or may not be normal in your case."); }

            // TODO Отладочные вылеты, когда в одиночном режиме единственный игрок с креативом (gm1)
//            Crash.crashGameIfAllowed();

            // На самом деле, мобу не обязательно иметь целевого игрока, чтобы заполучить усиления!
//            markEntityAsAlreadyProcessed(livingEntity); // Перед завершением кода
//            return; // TODO более умное поведение

        } else {
            if (debug) { System.out.println("Data of the target player: " + playerData); }
            livingEntity.getEntityData().setString(NATURAL_SPAWN_TARGET_PLAYER_NAME, playerData.name);
        }


        // Отменить событие, если нужно
        if (shouldCancel(livingEntity, entityID, raidMob, world, playerData, targetPlayer)) {
            if (debug) { System.out.println(event.getClass().getSimpleName() + " was canceled for this mob"); }
            event.setCanceled(true);
            return;
        }


        // Заранее получить конфиг лорда, актуальный для рейдовых мобов
        // TODO будет другой дизайн, этот код может быть не нужен
        RaidSpecificLordConfig raidSpecificLordConfig = null;
        if (raidMob) {
            raidSpecificLordConfig = RaidSpecificLordConfig.getConfigFromNBT(livingEntity.getEntityData());
        }


        /*
          Сохранить данные по умолчанию и данные которые были назначены мобу как натурально появившемуся,
          чтобы потом объединить эти данные с конфигом рейда, если настройки для рейда это 'MIX' или 'MIX_PREFER'.
         */
//        float defaultHP = (float) livingEntity.getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).getAttribute().getDefaultValue();
        float defaultHP = (float) livingEntity.getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).getBaseValue();
        float currentHP = livingEntity.getHealth(); // TODO нужно ли???
        final Collection<PotionEffect> defaultPotions = livingEntity.getActivePotionEffects();
        final List<ItemStack> defaultArmor = new ArrayList<>();
        for (ItemStack itemStack : livingEntity.getArmorInventoryList()) {
            defaultArmor.add(itemStack);
        }
        final ItemStack defaultMainHand = livingEntity.getHeldItemMainhand();
        final ItemStack defaultOffHand = livingEntity.getHeldItemOffhand();
        final Set<EntityAITasks.EntityAITaskEntry> defaultAITasks = livingEntity.tasks.taskEntries;

        final DefaultMobData defaultMobData = new DefaultMobData(defaultHP, defaultPotions,
                defaultArmor, defaultMainHand, defaultOffHand, defaultAITasks);
        DEFAULT_DATA_FOR_MOBS.put(key, defaultMobData);


        LordSpawnInputData naturalConfig = null;
        if (CommonConfig.enableLordsModule && !weakenedSatellite
                && !livingEntity.getEntityData().hasKey(LORD_DATA_NBT_TAG)
                && !livingEntity.getEntityData().hasKey(TAG_PROCESSED)) {
            naturalConfig = processLordSpawnSECOND(livingEntity, entityID, world, targetPlayer, raidSpecificLordConfig);

//            // TODO спагетти-код
//            if (naturalConfig != null) {
//                LordsMain.getLordTag(livingEntity).setBoolean(HIDE_FOR_CLIENTS_NBT_TAG, naturalConfig.hideLordData);
//                LordsMain.getLordTag(livingEntity).setBoolean(SHOW_ONLY_PARTICLES_NBT_TAG, naturalConfig.showParticlesWhenDataHidden);
//            }
        }


//        // Pathfinding stuff - n1
//        setLadderClimbingAIIfAllowed(livingEntity);


        // Восстановить данные лорда для этого моба, которые уже были получены ранее (в прошлой сессии сервера)
        if (CommonConfig.enableLordsModule && !weakenedSatellite) {
            if (livingEntity.getEntityData().hasKey(LORD_DATA_NBT_TAG)
                    && livingEntity.getEntityData().hasKey(TAG_PROCESSED)
                    && !AbilityHydra.isClone(livingEntity)) {
                restoreLord(
//                        livingEntity.getEntityData().getCompoundTag(LORD_DATA_NBT_TAG),
                        LordsMain.getLordTag(livingEntity),
                        livingEntity
                );
            }
        }


        TransportConfig transportConfigNatural = null;
        if (CommonConfig.enableTransportModule && !weakenedSatellite) {
            transportConfigNatural = getTransportConfig(livingEntity, entityID);
        }


        // TODO for satellite mobs?
        if (CommonConfig.enableSightModule) {
            // TODO стоит ли давать перманентный x-ray некоторым мобам?
            if (enableBeaconsFinderForMob(livingEntity, entityID)) {
                // TODO remove debug
                if (debug) { System.out.println("Base sight value for this entity (" + entityID + ") is: "
                        + livingEntity.getEntityAttribute(SharedMonsterAttributes.FOLLOW_RANGE).getBaseValue()); }
                livingEntity.targetTasks.addTask(SightTasksPriority.BEACON_FINDER_TASK_PRIORITY,
                        new NearbyBeaconEntityAI(livingEntity, world, (short) livingEntity.dimension,
                                (float) livingEntity.getEntityAttribute(SharedMonsterAttributes.FOLLOW_RANGE).getBaseValue()
                        ));
            }
        }


        CustomMobFeatures featuresNatural = null;
        CustomMobFeatures featuresRaid = null; // TODO
        if (CommonConfig.enableFeaturesModule) {
            featuresNatural = processFeatures(livingEntity, entityID);
        }


        CustomMobEquipment equipmentNatural = null;
//                CustomMobEquipment equipmentRaid = null;
        if (CommonConfig.enableEquipmentModule && !minion) {
            equipmentNatural = EquipmentConfigHandler.processEquipment(
                    livingEntity, entityID, playerData
            );
        }


        CustomMobBreaking breakingNatural = null;
        CustomMobBreaking breakingRaid = null;
        if (CommonConfig.enableBreakBlocksModule) {
            breakingNatural = processBreakBlocks(livingEntity, entityID);
//            // TODO временно
//            InitBreakBlocks.initBreakBlocks(livingEntity, );
        }


        CustomMobPillaring pillaringNatural = null;
        CustomMobPillaring pillaringRaid = null;
        if (CommonConfig.enablePillaringModule) {
            pillaringNatural = processPillaring(livingEntity);
        }


        CustomMobPillarBreaking pillarBreakingNatural = null;
        if (CommonConfig.enablePillarBreakingModule) {
            pillarBreakingNatural = processPillarBreaking(livingEntity);
        }


        final List<CustomMobEffect> effectsNatural = new ArrayList<>();
        List<CustomMobEffect> effectsRaid = null;
        if (CommonConfig.enableEntityConfigModule) {
            processEntityConfig(livingEntity,
                    livingEntity.getEntityData().hasKey(TAG_PROCESSED), effectsNatural
            );
        }


        // TODO переделать конфиг
        CustomMobHealth healthNatural = null;
        CustomMobHealth healthRaid = null;
        if (CommonConfig.enableEntityConfigModule && CommonProxy.scalingPropsConfig != null && !minion) {
            healthNatural = processScalingProps(livingEntity, entityID, CommonProxy.scalingPropsConfig, defaultMobData.defaultHP,
                    livingEntity.getEntityData().hasKey(TAG_PROCESSED)
            );
        } else {
            if (debug) { System.out.println("Skipping Scaling Props"); }
        }


        // Лорд
        CustomMobLord customMobLordFinal = null;
        if (raidMob && CommonConfig.enableLordsModule) {

            final OverrideMode lordMode = OverrideMode.enumFromByte(
                    livingEntity.getEntityData(), SpawnModLords.RAID_CONFIG_LORD
            );

            if (lordMode == OverrideMode.NATURAL_ONLY) {
                customMobLordFinal = processLordSpawnSECOND(
//                        livingEntity, entityID, world, targetPlayer,
                        livingEntity, entityID, world, null, playerData,
                        naturalConfig,
                        raidSpecificLordConfig
                );

            } else {
                final LordSpawnInputData raidConfig = new LordSpawnInputData(
                        raidConfigHandler.getLordModifierFromSpecificMobSpawn(
                                livingEntity.getEntityData().getString(RAID_PROFILE_NAME_TAG),
                                livingEntity.getEntityData().getString(RAID_MOB_SPAWN_NAME_TAG)
                        )
                );

//                final String spawnTypeRuleName_Raid = ; // TODO read from nbt
                final String spawnTypeRuleName_Raid = null; // temporary

                boolean mixPreferMode = false;
                boolean preferRaid = false;

                switch (lordMode) {
                    case RAID_ONLY:
                        customMobLordFinal = processLordSpawnSECOND(
                                livingEntity, entityID, world, spawnTypeRuleName_Raid, playerData,
                                raidConfig,
                                raidSpecificLordConfig
                        );
                        break;
                    case MIX_PREFER_NATURAL:
                        mixPreferMode = true;
                        preferRaid = false;
                        break;
                    case MIX_PREFER_RAID:
                        mixPreferMode = true;
                        preferRaid = true;
                        break;
                    default:
                        break;
                }

                if (mixPreferMode) {
                    customMobLordFinal = processLordSpawnSECOND(
                            livingEntity, entityID, world, spawnTypeRuleName_Raid, playerData,
                            LordSpawnInputData.processPrefer(naturalConfig, raidConfig, preferRaid),
                            raidSpecificLordConfig
                    );
                }
            }

//        } else if (CommonConfig.enableLordsModule && !minion) {
//        } else if (CommonConfig.enableLordsModule && !minion && targetPlayer != null) {
        } else if (CommonConfig.enableLordsModule && !weakenedSatellite && playerData != null) {

            customMobLordFinal = processLordSpawnSECOND(
                    livingEntity, entityID, world, null, playerData,
                    naturalConfig,
                    raidSpecificLordConfig
            );

            // TODO эта хуйня не работает
//            // TODO спагетти код
//            if (naturalConfig != null && customMobLordFinal != null && customMobLordFinal.level >= 1) {
//                if (naturalConfig.hideLordData) {
//                    LordsMain.hideLordDataForMob(livingEntity);
//                }
//                if (naturalConfig.showParticlesWhenDataHidden) {
//                    LordsMain.markShowParticlesWhenHiddenForMob(livingEntity);
//                }
//            }
        }


        // Здоровье
        CustomMobHealth customMobHealthFinal = null;
        if (raidMob && CommonConfig.enableEntityConfigModule) {

            OverrideMode healthMode = OverrideMode.enumFromByte(
                    livingEntity.getEntityData(), SpawnModHealthBoost.RAID_CONFIG_HEALTH_BOOST
            );

            if (healthMode == OverrideMode.NATURAL_ONLY) {
                customMobHealthFinal = healthNatural;

            } else {
                // pointless?
                if (healthNatural == null) {
                    healthNatural = new CustomMobHealth(defaultHP, defaultHP);
                }

                float finalHealth;
                float raidMult = livingEntity.getEntityData()
                        .getCompoundTag(SpawnModHealthBoost.RAID_CONFIG_HEALTH_BOOST)
                        .getFloat("ModifiedHealthMult");

                switch (healthMode) {
                    case RAID_ONLY:
                        finalHealth = defaultHP * raidMult;
                        break;
                    case MIX:
                        finalHealth = healthNatural.customMobHealth * raidMult;
                        break;
                    default:
                        // TODO
                        finalHealth = defaultHP;
                        break;
                }

                customMobHealthFinal = new CustomMobHealth(defaultHP, finalHealth);
            }

        } else if (CommonConfig.enableEntityConfigModule && !weakenedSatellite) {
            customMobHealthFinal = healthNatural;
        }


        // Эффекты
        List<CustomMobEffect> customMobEffectsFinal = new ArrayList<>();
        if (raidMob && CommonConfig.enableEntityConfigModule) {
            boolean mixPreferMode = false;
            boolean preferRaid = false;
            OverrideMode effectsMode = OverrideMode.enumFromByte(
                    livingEntity.getEntityData(), SpawnModEffects.RAID_CONFIG_EFFECTS
            );

            if (effectsMode == OverrideMode.NATURAL_ONLY) {
                customMobEffectsFinal = effectsNatural;

            } else {
                effectsRaid = CustomMobEffect.readFromNBT(
                        livingEntity.getEntityData().getCompoundTag(SpawnModEffects.RAID_CONFIG_EFFECTS)
                );

                switch (effectsMode) {
                    case RAID_ONLY:
                        customMobEffectsFinal = effectsRaid;
                        break;

                    case MIX_PREFER_RAID:
                        mixPreferMode = true;
                        preferRaid = true;
                        break;

                    case MIX_PREFER_NATURAL:
                        mixPreferMode = true;
                        preferRaid = false;
                        break;

                    default:
                        break;
                }

                if (mixPreferMode) {
                    if (preferRaid) {
                        customMobEffectsFinal = CustomMobEffect.getPrefer(effectsRaid, effectsNatural);
                    } else {
                        customMobEffectsFinal = CustomMobEffect.getPrefer(effectsRaid, effectsNatural);
                    }
                }
            }

        } else if (CommonConfig.enableEntityConfigModule && !weakenedSatellite) {
            customMobEffectsFinal = effectsNatural;
        }


        // Снаряжение
        CustomMobEquipment customMobEquipmentFinal = null;

        if (raidMob && CommonConfig.enableEquipmentModule) {
            OverrideMode equipmentMode = OverrideMode.enumFromByte(
                    livingEntity.getEntityData(), SpawnModEquipment.RAID_CONFIG_EQUIPMENT
            );

            if (equipmentMode == OverrideMode.NATURAL_ONLY) {
                customMobEquipmentFinal = equipmentNatural;

            } else {
                final List<Pair<String, String>> appointments = CustomMobEquipment.readFromNBT(
                        livingEntity.getEntityData().getCompoundTag(SpawnModEquipment.RAID_CONFIG_EQUIPMENT)
                );
                CustomMobEquipment equipmentRaid = getEquipmentFromRaidConfig(livingEntity, appointments);

                if (equipmentMode == OverrideMode.RAID_ONLY) {
                    customMobEquipmentFinal = equipmentRaid;

                } else {

                    boolean mixPreferMode = false;
                    boolean preferRaid = false;
                    switch (equipmentMode) {
                        case MIX_PREFER_RAID:
                            mixPreferMode = true;
                            preferRaid = true;
                            break;
                        case MIX_PREFER_NATURAL:
                            mixPreferMode = true;
                            preferRaid = false;
                            break;
                        default:
                            break;
                    }

                    if (mixPreferMode) {
                        customMobEquipmentFinal = CustomMobEquipment.processPrefer(
                                equipmentRaid, equipmentNatural, preferRaid
                        );
                    }
                }
            }

        } else if (CommonConfig.enableEquipmentModule && !weakenedSatellite) {

            customMobEquipmentFinal = equipmentNatural;
        }


        // Транспорт
        TransportConfig transportConfigFinal = null;

        if (raidMob && CommonConfig.enableTransportModule) {
            OverrideMode transportMode = OverrideMode.enumFromByte(
                    livingEntity.getEntityData(), SpawnModTransport.RAID_CONFIG_TRANSPORT
            );

            if (transportMode == OverrideMode.NATURAL_ONLY) {
                transportConfigFinal = transportConfigNatural;

            } else {

                TransportConfig transportConfigRaid = TransportConfig.readFromNBT(
                        livingEntity.getEntityData().getCompoundTag(SpawnModTransport.RAID_CONFIG_TRANSPORT)
                );

                if (transportMode == OverrideMode.RAID_ONLY) {
                    transportConfigFinal = transportConfigRaid;

                } else {
                    boolean mixPreferMode = false;
                    boolean preferRaid = false;
                    switch (transportMode) {
                        case MIX_PREFER_RAID:
                            mixPreferMode = true;
                            preferRaid = true;
                            break;
                        case MIX_PREFER_NATURAL:
                            mixPreferMode = true;
                            preferRaid = false;
                            break;
                        default:
                            break;
                    }

                    if (mixPreferMode) {
                        if (preferRaid) {
                            transportConfigFinal = TransportConfig.processPrefer(transportConfigRaid, transportConfigNatural);
                        } else {
                            transportConfigFinal = TransportConfig.processPrefer(transportConfigNatural, transportConfigRaid);
                        }
                    }
                }
            }
        }

        else if (CommonConfig.enableTransportModule && !weakenedSatellite) {
            transportConfigFinal = transportConfigNatural;
        }


        // Ломание блоков
        CustomMobBreaking customMobBreakingFinal = null;

        if (raidMob && CommonConfig.enableBreakBlocksModule) {

            OverrideMode breakingMode = OverrideMode.enumFromByte(
                    livingEntity.getEntityData(), SpawnModBreakBlocks.RAID_CONFIG_BREAK_BLOCKS
            );

            if (breakingMode == OverrideMode.NATURAL_ONLY) {
                customMobBreakingFinal = breakingNatural;

            } else {

                CustomMobBreaking customMobBreakingRaid = CustomMobBreaking.readFromNBT(
                        livingEntity.getEntityData().getCompoundTag(SpawnModBreakBlocks.RAID_CONFIG_BREAK_BLOCKS)
                );
                if (breakingMode == OverrideMode.RAID_ONLY) {
                    customMobBreakingFinal = customMobBreakingRaid;
                }

                else {
                    boolean mixPreferMode = false;
                    boolean preferRaid = false;
                    switch (breakingMode) {
                        case MIX_PREFER_RAID:
                            mixPreferMode = true;
                            preferRaid = true;
                            break;
                        case MIX_PREFER_NATURAL:
                            mixPreferMode = true;
                            preferRaid = false;
                            break;
                        default:
                            break;
                    }

                    if (mixPreferMode) {
                        if (preferRaid) {
                            customMobBreakingFinal = CustomMobBreaking.processPrefer(customMobBreakingRaid, breakingNatural);
                        } else {
                            customMobBreakingFinal = CustomMobBreaking.processPrefer(breakingNatural, customMobBreakingRaid);
                        }
                    }
                }
            }

        } else if (CommonConfig.enableBreakBlocksModule && !weakenedSatellite) {
            customMobBreakingFinal = breakingNatural;
        }


        // Простройка
        CustomMobPillaring customMobPillaringFinal = null;

        if (raidMob && CommonConfig.enablePillaringModule) {
            OverrideMode pillaringMode = OverrideMode.enumFromByte(
                    livingEntity.getEntityData(), SpawnModPillaring.RAID_CONFIG_PILLARING
            );

            if (pillaringMode == OverrideMode.NATURAL_ONLY) {
                customMobPillaringFinal = pillaringNatural;

            } else if (pillaringMode == OverrideMode.RAID_ONLY) {
//                        CustomMobPillaring customMobPillaringRaid = CustomMobPillaring.readFromNBT(
//                                livingEntity.getEntityData().getCompoundTag(SpawnModPillaring.RAID_CONFIG_PILLARING)
//                        );
                // Raid only
                customMobPillaringFinal = CustomMobPillaring.readFromNBT(
                        livingEntity.getEntityData().getCompoundTag(SpawnModPillaring.RAID_CONFIG_PILLARING)
                );
            }

        } else if (CommonConfig.enablePillaringModule && !weakenedSatellite) {
            customMobPillaringFinal = pillaringNatural;
        }


        // Ломание столбов
        // TODO
        CustomMobPillarBreaking customMobPillarBreakingFinal = null;

        if (raidMob && CommonConfig.enablePillarBreakingModule) {
            OverrideMode pillarBreakingMode = OverrideMode.enumFromByte(
                    livingEntity.getEntityData(), SpawnModPillarBreaking.RAID_CONFIG_PILLAR_BREAKING
            );

            if (pillarBreakingMode == OverrideMode.NATURAL_ONLY) {
                customMobPillarBreakingFinal = pillarBreakingNatural;
            } else {

                CustomMobPillarBreaking pillarBreakingRaid = CustomMobPillarBreaking.readFromNBT(
                        livingEntity.getEntityData().getCompoundTag(SpawnModPillarBreaking.RAID_CONFIG_PILLAR_BREAKING)
                );
                if (pillarBreakingMode == OverrideMode.RAID_ONLY) {
                    customMobPillarBreakingFinal = pillarBreakingRaid;
                }

                else {
                    boolean mixPreferMode = false;
                    boolean preferRaid = false;
                    switch (pillarBreakingMode) {
                        case MIX_PREFER_RAID:
                            mixPreferMode = true;
                            preferRaid = true;
                            break;
                        case MIX_PREFER_NATURAL:
                            mixPreferMode = true;
                            preferRaid = false;
                            break;
                        default:
                            break;
                    }

                    if (mixPreferMode) {
                        if (preferRaid) {
                            customMobPillarBreakingFinal = CustomMobPillarBreaking.processPrefer(pillarBreakingRaid, pillarBreakingNatural);
                        } else {
                            customMobPillarBreakingFinal = CustomMobPillarBreaking.processPrefer(pillarBreakingNatural, pillarBreakingRaid);
                        }
                    }
                }
            }

        } else if (CommonConfig.enablePillarBreakingModule && !weakenedSatellite) {
            customMobPillarBreakingFinal = pillarBreakingNatural;
        }


        // Фичи
        // TODO сделать код сохранения
        CustomMobFeatures customMobFeaturesFinal = null;

        if (raidMob && CommonConfig.enableFeaturesModule) {
            OverrideMode featuresMode = OverrideMode.enumFromByte(
                    livingEntity.getEntityData(), SpawnModFeatures.RAID_CONFIG_FEATURES
            );

            if (featuresMode == OverrideMode.NATURAL_ONLY) {
                customMobFeaturesFinal = featuresNatural;

            } else {
                CustomMobFeatures customMobFeaturesRaid = CustomMobFeatures.readFromNBTAndProcess(
                        livingEntity, entityID
                );

                boolean mixPreferMode = false;
                boolean preferRaid = false;
                switch (featuresMode) {
                    case RAID_ONLY:
                        customMobFeaturesFinal = customMobFeaturesRaid;
                        break;
                    case MIX_PREFER_NATURAL:
                        mixPreferMode = true;
                        preferRaid = false;
                        break;
                    case MIX_PREFER_RAID:
                        mixPreferMode = true;
                        preferRaid = true;
                        break;
                    default:
                        break;
                }

                if (mixPreferMode) {
                    if (preferRaid) {
                        customMobFeaturesFinal = CustomMobFeatures.processPrefer(customMobFeaturesRaid, featuresNatural);
                    } else {
                        customMobFeaturesFinal = CustomMobFeatures.processPrefer(featuresNatural, customMobFeaturesRaid);
                    }
                }
            }

        } else if (CommonConfig.enableFeaturesModule && !weakenedSatellite) { // TODO нужен ли запрет для сателитов?
            customMobFeaturesFinal = featuresNatural;
        }


//        // TODO временно
//        if (CommonConfig.enableFeaturesModule) { // TODO придумать что-то получше, избегая NPE и ошибок инициализации
//            setAdvancedReachingForMob(livingEntity,
////                            customMobBreakingFinal, customMobPillaringFinal, transportConfigFinal, customMobFeaturesFinal.jumpOverPit, customMobPillarBreakingFinal
//                    customMobBreakingFinal, customMobPillaringFinal, transportConfigFinal,
//                    (customMobFeaturesFinal != null ? customMobFeaturesFinal.jumpOverPit : null),
//                    customMobPillarBreakingFinal
//            );
//        }


        /*
        Общие изменения, не связанные с каким-то контентом, а скорее утилитарные
         */
        applyGenericChangesToMob(livingEntity);


        applyCustomDataToMob(livingEntity,
                customMobLordFinal, customMobFeaturesFinal, transportConfigFinal, customMobEquipmentFinal,
                customMobBreakingFinal, customMobPillaringFinal, customMobEffectsFinal, customMobHealthFinal,
                currentHP,
                customMobPillarBreakingFinal
        );

        // Применить ИИ принудительного поворота головы и туловища.
        // Полезно, чтобы моб был заинтересован в своей цели, даже когда нет прямого пути (но есть путь через кастомные ИИ этого мода)
        livingEntity.tasks.addTask(RotateBodyAndHeadAI.TASK_PRIORITY, new RotateBodyAndHeadAI(livingEntity));

        markEntityAsAlreadyProcessed(livingEntity);
    }

    private static void applyGenericChangesToMob(final EntityLiving mob) {
        /*
        Утилита, чтобы выполнять 'resetTask()' в нужных ИИ задачах ровно на этапе сброса ИИ задач
         */
        mob.tasks.addTask(0, new TaskReseter(mob));

        // TODO remove debug
        // TODO test
        if (false) {
            if (mob instanceof EntityZombie) {
                for (EntityAITasks.EntityAITaskEntry entry : mob.tasks.taskEntries) {
                    if (entry.action instanceof EntityAIAttackMelee) {
                        mob.tasks.removeTask(entry.action);
                        mob.tasks.addTask(
                                entry.priority,
                                new DebugEntityAIAttackMelee(
                                        (EntityCreature) mob,
                                        1.0D,
                                        false
                                )
                        );
                        break;
                    }
                }
            }
        }
    }

    private static void applyCustomDataToMob(
            final EntityLiving mob, final @Nullable CustomMobLord mobLord,
            final @Nullable CustomMobFeatures features,
            final @Nullable TransportConfig transportConfig, final @Nullable CustomMobEquipment equipment,
            final @Nullable CustomMobBreaking breaking, final @Nullable CustomMobPillaring pillaring,
            final List<CustomMobEffect> effects, final @Nullable CustomMobHealth health,
            final float currentHP, // TODO нужно ли???
            final @Nullable CustomMobPillarBreaking pillarBreaking
    ) {
        if (true) {
            // Перед кастомным поиском пути
            processPrioritiesForEntity(mob);
        }

        if (true) {
            // Pathfinding stuff - n1 (перенесено из кода выше вниз)
            setLadderClimbingAIIfAllowed(mob);
        }

        if (true) {
            // TODO проблема с криперами - здесь?! Или нет? Тесты показывают что здесь.
            // Pathfinding stuff - n2 (перенесено из кода ниже наверх)
            // Соблюсти очерёдность: учитывать конфиг BreakBlocks
            applyNavigatorIfAllowed(mob, breaking);
        }

//        // TODO test
//        if (false) {
//            return;
//        }

        final @Nullable AdvancedReachingAI reachingLauncher;
        if (true) {
            if (CommonConfig.enableReachingSystem) {
                reachingLauncher = setAdvancedReachingForMob(mob,
//                    customMobBreakingFinal, customMobPillaringFinal, transportConfigFinal, customMobFeaturesFinal.jumpOverPit, customMobPillarBreakingFinal
                        features,
                        breaking, pillaring, transportConfig,
                        (features != null ? features.jumpOverPit : null), pillarBreaking

                );

            } else {
                reachingLauncher = null;
            }
        }

        if (true) {
            if (mobLord != null) {
                if (debug) { System.out.println("Apply custom data: LORD"); }
                applyLordDataToMob(
                        mob,
                        mobLord
                );

                // Этот код уже выполнен ранее
//            boolean hydraHost = false;
////            for (AbilityBase ability : LordEvents.abilitiesForLord.get( EntityKey.getKey(entity) )) {
//            for (AbilityBase ability : mobLord.abilities) {
//                if (ability instanceof AbilityHydra) {
//                    hydraHost = !((AbilityHydra) ability).isClone;
//                    break;
//                }
//            }
//
//            if (hydraHost) {
//                EntityKeyLong hostKey = EntityKeyLong.getKeyFromEntity(mob);
//                if (WAITING_HYDRA_CLONES.containsKey(hostKey)) {
//                    for (EntityLiving clone : WAITING_HYDRA_CLONES.get(hostKey)) {
//                        processSatelliteHydraClone(clone, mob);
//                    }
//                }
//            }

                final EntityKeyLong keyLong = EntityKeyLong.getKeyFromEntity(mob);
                List<EntityLiving> satellitesForThisOwner;
                if (WAITING_MINIONS.containsKey(keyLong)) {
                    satellitesForThisOwner = WAITING_MINIONS.get(keyLong);
                    if (satellitesForThisOwner != null) {
                        if (debug) { System.out.println("This is a Minions owner. Processing " + satellitesForThisOwner.size() + " satellites..."); }
                        for (final EntityLiving satellite : satellitesForThisOwner) {
                            processSatelliteMinion(satellite, mob);
                        }
                    }
                }
                if (WAITING_HYDRA_CLONES.containsKey(keyLong)) {
                    satellitesForThisOwner = WAITING_HYDRA_CLONES.get(keyLong);
                    if (satellitesForThisOwner != null) {
                        if (debug) { System.out.println("This is a Hydra host. Processing " + satellitesForThisOwner.size() + " satellites..."); }
                        for (final EntityLiving satellite : satellitesForThisOwner) {
                            processHydraClone(satellite, mob);
                        }
                    }
                }
            }
        }

        if (true) {
            if (features != null) {
                if (debug) { System.out.println("Apply custom data: FEATURES"); }
                applyFeaturesToMob(
                        mob,
                        features
                );
            }
        }

        if (true) {
            if (transportConfig != null) {
                if (debug) { System.out.println("Apply custom data: TRANSPORT"); }
                processTransport(mob, transportConfig);
            }
        }

        if (true) {
            if (equipment != null) {
                if (debug) { System.out.println("Apply custom data: EQUIPMENT"); }
                if (equipment.mainHand != null && !equipment.mainHand.isEmpty()) {
                    mob.setHeldItem(EnumHand.MAIN_HAND, equipment.mainHand);
                }
                if (equipment.offHand != null && !equipment.offHand.isEmpty()) {
                    mob.setHeldItem(EnumHand.OFF_HAND, equipment.offHand);
                }
                if (equipment.helmet != null && !equipment.helmet.isEmpty()) {
                    mob.setItemStackToSlot(EntityEquipmentSlot.HEAD, equipment.helmet);
                }
                if (equipment.chestplate != null && !equipment.chestplate.isEmpty()) {
                    mob.setItemStackToSlot(EntityEquipmentSlot.CHEST, equipment.chestplate);
                }
                if (equipment.leggings != null && !equipment.leggings.isEmpty()) {
                    mob.setItemStackToSlot(EntityEquipmentSlot.LEGS, equipment.leggings);
                }
                if (equipment.feet != null && !equipment.feet.isEmpty()) {
                    mob.setItemStackToSlot(EntityEquipmentSlot.FEET, equipment.feet);
                }
            }
        }

        if (true) {
            if (breaking != null) {
                if (debug) { System.out.println("Apply custom data: DIGGING AI"); }
                InitBreakBlocks.initBreakBlocks(mob, breaking, reachingLauncher);
            }
        }

        if (false) { // TODO временная заглушка
            if (pillaring != null) {
                if (debug) { System.out.println("Apply custom data: PILLARING AI"); }
                mob.tasks.addTask(Pillaring.TASK_PRIORITY, new Pillaring(
                        mob, pillaring.block.toString()
                ));
            }
        }

        if (true) {
            if (!effects.isEmpty()) {
                if (debug) { System.out.println("Apply custom data: POTION EFFECTS"); }
            }
            for (CustomMobEffect effect : effects) {
                Potion apply = Potion.getPotionFromResourceLocation(effect.effectID);
                if (apply == null) {
                    // TODO
                    continue;
                }
                mob.addPotionEffect(new PotionEffect(
                        apply,
                        effect.duration,
                        effect.amplifier,
                        false, // TODO ???
                        effect.particles
                ));
            }
        }

        if (true) {
            if (health != null) {
                if (debug) { System.out.println("Apply custom data: HEALTH"); }
                mob.getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(health.customMobHealth);

                // Нужно ли???
                float currentHealthCustom;
                if (health.defaultMobHealth == currentHP) {
                    currentHealthCustom = health.customMobHealth;
                } else {
                    currentHealthCustom = (health.defaultMobHealth / currentHP) * health.customMobHealth;
                }
//            mob.setHealth(health.customMobHealth);
                mob.setHealth(currentHealthCustom);
            }
        }

        // TODO remove debug
        if (true) {
            DebugPathVisualisation.initDebugPathVisualisation(mob);
        }

//        // Pathfinding stuff - n2
//        // Соблюсти очерёдность: учитывать конфиг BreakBlocks
//        applyNavigatorIfAllowed(mob, breaking);
    }

    private static boolean invalidEvent(final EntityJoinWorldEvent event) {
        if (event == null || event.getWorld() == null)
            return true;
        if (event.getWorld().isRemote)
            return true;

        if (event.getResult() == Event.Result.DENY)
            return true;

        if (event.getEntity() == null)
            return true;
        if (!(event.getEntity() instanceof EntityLiving))
            return true;
        if (!event.getEntity().isEntityAlive())
            return true;

        return false;
    }

    private static boolean shouldCancel(
            final EntityLiving livingEntity, final String entityID, final boolean raidMob,
            final World world, final CachedPlayerData playerData, final @Nullable EntityPlayer targetPlayer
    ) {

        // Мобы, для которых это событие уже было выполнено ранее (повторная загрузка мира с мобами),
        // не могут быть отменены.
        if (wasEntityJoinProcessedBefore(livingEntity)) {
            return false;
        }

        /* Режим лорда "COMPRESSION":
          спавн этого моба отменяется и счётчик увеличивается
          чтобы один из последующих таких же мобов стал лордом
         */
        if (CommonConfig.enableLordsModule && !raidMob) {
            final boolean keepThisEntity;

//            if (targetPlayer != null) {
//                keepThisEntity = processLordSpawnFIRST(livingEntity, entityID, world, targetPlayer);
//
//            } else {
//                keepThisEntity = processLordSpawnFIRST_copypaste(livingEntity, entityID, world, playerData);
//            }

            keepThisEntity = processLordSpawnFIRST(
                    EntityLivingDataProvider.getProvider(livingEntity),
                    entityID, world,
//                    EntityPlayerDataProvider.getProvider(targetPlayer)
                    targetPlayer != null ? EntityPlayerDataProvider.getProvider(targetPlayer) : playerData // TODO почистить эту хуйню
            );

            if (!keepThisEntity) {
                return true;
            }
        }

        return false;
    }

//    private static void entityJoinAsync(final EntityLiving mob, final World actualWorld) {
//
//    }

    private static EntityKeyLong getOwnerKey(final EntityLiving satellite, final String tagName) {
        return EntityKeyLong.getKeyFromString(satellite.getEntityData().getString(tagName));
    }

    private static void processSatelliteMinion(final EntityLiving satellite, final EntityLiving owner) {

    }

    private static void processHydraClone(final EntityLiving clone, final EntityLiving host) {
        EntityKey hostKeyShort = EntityKey.getKey(host);
        for (AbilityBase ability : LordEvents.abilitiesForLord.get(hostKeyShort)) {
            if (ability instanceof AbilityHydra) {
                ((AbilityHydra) ability).restoreCloneInList(clone);
                break;
            }
        }

        // Apply the host's Lord data to the clone
        if (LORD_DATA_FOR_MOBS.containsKey( EntityKey.getKey(host) ) && (clone instanceof EntityLiving)) {
            if (debug) { System.out.println("Apply the hydra host's Lord data to the clone"); }
            NBTTagCompound hostLordNBT = LORD_DATA_FOR_MOBS.get( EntityKey.getKey(host) );
            if (debug) { System.out.println("NBT is: " + hostLordNBT); }
            LordsMain.restoreLord(hostLordNBT, clone, true);
        } else {
            if (debug) { System.out.println("Unable to get saved hydra host's Lord data for this clone"); }
        }
    }

    private static void markEntityAsAlreadyProcessed(final EntityLiving mob) {
        mob.getEntityData().setBoolean(TAG_PROCESSED, true);
    }

    public static boolean wasEntityJoinProcessedBefore(final EntityLiving mob) {
        if (mob.getEntityData().hasKey(TAG_PROCESSED)) {
            return mob.getEntityData().getBoolean(TAG_PROCESSED);
        }
        return false;
    }

    // TODO remove debug
//    @SubscribeEvent(priority = EventPriority.LOWEST)
//    public void onEntityJoinWorld_LOWEST(final EntityJoinWorldEvent event) {
//        if (invalidEvent(event)) {
//            return;
//        }
//
//        final EntityLiving living = (EntityLiving) event.getEntity();
//        final PathNavigate nav = living.getNavigator();
//
//        for (final EntityPlayer player : living.world.playerEntities) {
//            player.sendMessage(new TextComponentString(nav.getClass().getSimpleName()));
//        }
//    }
}