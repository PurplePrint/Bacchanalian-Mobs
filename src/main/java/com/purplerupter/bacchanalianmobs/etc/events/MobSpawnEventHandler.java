package com.purplerupter.bacchanalianmobs.etc.events;

import com.purplerupter.bacchanalianmobs.BacchanalianMobs;
import com.purplerupter.bacchanalianmobs.ai.RotateBodyAndHeadAI;
import com.purplerupter.bacchanalianmobs.entityconfig.ScalingPropsConfig;
import com.purplerupter.bacchanalianmobs.etc.CommonConfig;
import com.purplerupter.bacchanalianmobs.etc.datastorage.*;
import com.purplerupter.bacchanalianmobs.etc.satellite.SatelliteMob;
import com.purplerupter.bacchanalianmobs.etc.utils.object.EntityKey;
import com.purplerupter.bacchanalianmobs.etc.utils.object.EntityKeyLong;
import com.purplerupter.bacchanalianmobs.lords.LordsMain;
import com.purplerupter.bacchanalianmobs.lords.ability.AbilityHydra;
import com.purplerupter.bacchanalianmobs.lords.ability.AbilityMinions;
import com.purplerupter.bacchanalianmobs.lords.ability.main.AbilityBase;
import com.purplerupter.bacchanalianmobs.lords.ability.utils.minions.MinionEntityAITask;
import com.purplerupter.bacchanalianmobs.lords.event.LordEvents;
import com.purplerupter.bacchanalianmobs.lords.spawn.etc.LordSpawnInputData;
import com.purplerupter.bacchanalianmobs.pillaring.ai.Pillaring;
import com.purplerupter.bacchanalianmobs.raid.config.object.modifiers.*;
import com.purplerupter.bacchanalianmobs.raid.config.object.modifiers.utils.OverrideMode;
import com.purplerupter.bacchanalianmobs.sight.NearbyBeaconEntityAI;
import com.purplerupter.bacchanalianmobs.sight.main.SightTasksPriority;
import com.purplerupter.bacchanalianmobs.transport.config.TransportConfig;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAITasks;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.EnumHand;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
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
import static com.purplerupter.bacchanalianmobs.equipment.EquipmentSpawnHandler_OLD_CLASS.processEquipment;
import static com.purplerupter.bacchanalianmobs.etc.MobList.passForMob;
import static com.purplerupter.bacchanalianmobs.etc.events.EntityJoin.DEFAULT_DATA_FOR_MOBS;
import static com.purplerupter.bacchanalianmobs.etc.events.EntityJoin.TAG_PROCESSED;
import static com.purplerupter.bacchanalianmobs.etc.utils.player.FindNearestPlayer.findNearestPlayer;
import static com.purplerupter.bacchanalianmobs.features.FeaturesSpawnHandler.applyFeaturesToMob;
import static com.purplerupter.bacchanalianmobs.features.FeaturesSpawnHandler.processFeatures;
import static com.purplerupter.bacchanalianmobs.lords.LordsMain.*;
import static com.purplerupter.bacchanalianmobs.lords.spawn.LordSpawnEvent.processLordSpawnSECOND;
import static com.purplerupter.bacchanalianmobs.pathfinding.main.SetCustomNavigator.applyNavigatorIfAllowed;
import static com.purplerupter.bacchanalianmobs.pathfinding.old.ladder.SetLadderAI.setLadderClimbingAIIfAllowed;
import static com.purplerupter.bacchanalianmobs.pillarbreaking.PillarBreakingSpawnHandler.processPillarBreaking;
import static com.purplerupter.bacchanalianmobs.pillaring.PillaringSpawnHandler.processPillaring;
import static com.purplerupter.bacchanalianmobs.raid.RaidMain.RAID_MOB_CONFIG_MIX;
import static com.purplerupter.bacchanalianmobs.raid.executing.RaidTick.TARGET_PLAYER_FOR_MOB_TAG;
import static com.purplerupter.bacchanalianmobs.sight.config.SightConfig.enableBeaconsFinderForMob;
import static com.purplerupter.bacchanalianmobs.transport.TransportSpawnHandler.processTransport;
import static com.purplerupter.bacchanalianmobs.transport.config.TransportConfigHandler.getTransportConfig;

public class MobSpawnEventHandler {
//    private static final String TAG_PROCESSED = "Bacchanalia_ThisEntityAlreadyProcessed";
//    public static final String TAG_PROCESSED = BacchanalianMobs.NBT_PREFIX + "ThisEntityAlreadyProcessed";

    public static final String FORCED_ROTATION_AI_TAG = BacchanalianMobs.NBT_PREFIX + "ForcedRotationAI";

//    public static final Map<EntityKey, DefaultMobData> DEFAULT_DATA_FOR_MOBS = new HashMap<>();

    public static final Map< EntityKeyLong, List<Entity> > WAITING_HYDRA_CLONES = new HashMap<>();
    public static final Map<EntityKey, NBTTagCompound> LORD_DATA_FOR_MOBS = new HashMap<>();

    public static ScalingPropsConfig configTEMPORARY;

    public MobSpawnEventHandler(ScalingPropsConfig configIn) {
        System.out.println("The MobSpawnEventHandler class registered");
        configTEMPORARY = configIn;
    }

//    @SubscribeEvent
//    @SubscribeEvent(priority = EventPriority.HIGHEST)
// TODO приоритет нужен для совместимости с другими модами (например - предотвратить вычисления для мобов, которых запретит InControl!)
    @SubscribeEvent(priority = EventPriority.HIGH)
    public void onEntityJoinWorld(EntityJoinWorldEvent event) {
        // TODO отладка
        if (true) {
            return;
        }

        if (invalidEvent(event)) {
            return;
        }

//        if (debug) { System.out.println("Entity join: " + event.getEntity()); }

        Entity entity = event.getEntity();
        EntityLiving livingEntity = (EntityLiving) entity;
        String entityID = EntityList.getKey(entity).toString();
        EntityKey key = EntityKey.getKey(livingEntity);
        World world = event.getWorld();


        // TODO редундант, использовать проверку других тегов вместо этого
        @Deprecated
        final boolean raidMob = entity.getEntityData().hasKey(RAID_MOB_CONFIG_MIX);

        /**
         * General black list
         */
        if (!raidMob) {
            if (passForMob(entityID)) {
                return;
            }
        }

        if (debug) { System.out.println("Entity join: " + event.getEntity()); }


        // Is entity a minion?
        // TODO БЛЯТЬ СУКА Я УВЕРЕН БЛЯТЬ НАХУЙ ЧТО ОНО СЛОМАЕТСЯ ПРИ ПОВТОРНОЙ ЗАГРУЗКЕ МИРА, ПОТОМУ ЧТО ПОСЛЕДОВАТЕЛЬНОСТЬ ЗАГРУЗКИ СУЩНОСТЕЙ - СПАНТАННАЯ
        boolean minion;
        if (entity.getEntityData().hasKey(AbilityMinions.MINION_NBT_TAG)) {
            if (debug) { System.out.println("This entity is a minion for a lord"); }
            minion = true;
            try {
                EntityKeyLong ownerKey = EntityKeyLong.getKeyFromString(
                        entity.getEntityData().getString(AbilityMinions.MINION_NBT_TAG)
                );
                EntityLiving owner = (EntityLiving) EntityKeyLong.getEntityFromKey(
                        ownerKey,
                        entity.getServer()
                );
                if (debug) { System.out.println("The key for owner is: " + ownerKey); }
                if (debug) { System.out.println("The owner is: " + owner); }
                ((EntityLiving) entity).tasks.addTask(MinionEntityAITask.PRIORITY, new MinionEntityAITask(
                        (EntityLiving) entity,
                        owner,
                        entity.getEntityData().getShort(AbilityMinions.MINION_ALIVE_DISTANCE_NBT_TAG)
                ));

            } catch (Exception e) {
                e.printStackTrace();
            }
        } else {
            minion = false;
        }

        // TODO то же самое: спонтанная последовательность загрузки Entity сломает код
        final boolean hydraClone = AbilityHydra.isClone(entity);
        if (hydraClone) {
            if (debug) { System.out.println("This entity is a clone for a 'hydra' lord!"); }
            try {
                EntityKeyLong hostKey = EntityKeyLong.getKeyFromString(
                        entity.getEntityData().getString(AbilityHydra.HYDRA_HOST_NBT_TAG)
                );
                if (debug) { System.out.println("The host's EntityKeyLong of this hydra clone: " + hostKey); }
                Entity host = EntityKeyLong.getEntityFromKey(
                        hostKey,
                        entity.getServer()
                );
                if (debug) { System.out.println("The host entity: " + host); }

                if (host != null) {
                    processHydraClone(host, entity);

                } else {
                    // Во время загрузки мира: сущность клона загрузилась раньше сущности хоста
                    if (!WAITING_HYDRA_CLONES.containsKey(hostKey)) {
                        WAITING_HYDRA_CLONES.put(hostKey, new ArrayList<>());
                    }
                    WAITING_HYDRA_CLONES.get(hostKey).add(entity);
                }

            } catch (Exception e) {
                System.out.println("Something went wrong when restoring this hydra clone:");
                e.printStackTrace();
            }
        }

        SatelliteMob.SatelliteTypeHUYHUYHUY type = SatelliteMob.SatelliteTypeHUYHUYHUY.NOT_SATELLITE;
//                final boolean satellite = SatelliteMob.getParentForSatellite(entity) != null;
        final boolean satellite = entity.getEntityData().hasKey(SatelliteMob.SATELLITE_MOB_NBT_TAG);
        if (satellite) {
            type = SatelliteMob.SatelliteTypeHUYHUYHUY.enumFromByte(
                    entity.getEntityData().getByte(SatelliteMob.SATELLITE_ENUM_TYPE_NBT_TAG)
            );
            if (type != SatelliteMob.SatelliteTypeHUYHUYHUY.NOT_SATELLITE) {
                // debug?
            }
        }


        long stamp1;
        if (BacchanalianMobs.performanceDebug) {
            stamp1 = System.currentTimeMillis();
            System.out.println(
                    "EntityJoinWorldEvent, entity: " + entity +
                            (raidMob ? " (it is a raid mob)" : "") +
                            (minion ? " (it is a minion for a lord)" : "")
            );
        } else {
            stamp1 = 0;
        }


        EntityPlayer targetPlayer = null;
        String targetPlayerName = null;
        // Если моб заспавнен в рейде - он будет иметь тег целевого игрока, для которого и был создан рейд
        // Но этот тег так же используется и в других целях, кроме как для рейда
        if (livingEntity.getEntityData().hasKey(TARGET_PLAYER_FOR_MOB_TAG)) {
            targetPlayerName = livingEntity.getEntityData().getString(TARGET_PLAYER_FOR_MOB_TAG);
            targetPlayer = world.getMinecraftServer().getPlayerList().getPlayerByUsername(
                    targetPlayerName
            );
        }

        if (targetPlayer == null && (targetPlayerName != null || !targetPlayerName.isEmpty())
                && !minion && !satellite) {
            // Найти ближайшего игрока
            EntityPlayer nearestPlayer = findNearestPlayer(livingEntity, world);

            if (nearestPlayer == null) {
                // TODO Так быть не должно!
                // Так происходит сразу после запуска внутреннего сервера, если моб появился в мире немного раньше игрока
                // Это может происходить так же в середине сессии: Forge может загрузить чанки с мобами дальше дальности прорисовки
                // Ну и, если нет игрока поблизости, а чанки загружены - будет null.
                targetPlayer = null;
//                addEntityToModificationQueue(livingEntity); // изменения для моба будут внесены позже, когда появится любой игрок поблизости // TODO я убираю этот код

            } else {
                targetPlayer = nearestPlayer;
                targetPlayerName = nearestPlayer.getName();

                // Сохранить эти данные для возможных проблем с будущим поиском ближайшего игрока во всём коде
                if (!livingEntity.getEntityData().hasKey(TARGET_PLAYER_FOR_MOB_TAG)) {
                    livingEntity.getEntityData().setString(TARGET_PLAYER_FOR_MOB_TAG, targetPlayerName);
                }
            }
        }


        // Заранее получить конфиг лорда, актуальный для рейдовых мобов
        // TODO будет другой дизайн, этот код может быть не нужен
        RaidSpecificLordConfig raidSpecificLordConfig = null;
        if (raidMob) {
            raidSpecificLordConfig = RaidSpecificLordConfig.getConfigFromNBT(livingEntity.getEntityData());
        }


//                DefaultMobData defaultMobData = null;
//                if (raidMob) {
        /**
         * Сохранить данные по умолчанию и данные которые были назначены мобу как натурально появившемуся,
         * чтобы потом объединить эти данные с конфигом рейда, если настройки для рейда это 'MIX' или 'MIX_PREFER'.
         */
//                float defaultHP = (float) livingEntity.getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).getAttribute().getDefaultValue();
        float defaultHP = (float) livingEntity.getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).getBaseValue();
        float currentHP = livingEntity.getHealth(); // TODO нужно ли???
        Collection<PotionEffect> defaultPotions = livingEntity.getActivePotionEffects();
        List<ItemStack> defaultArmor = new ArrayList<>();
        for (ItemStack itemStack : livingEntity.getArmorInventoryList()) {
            defaultArmor.add(itemStack);
        }
        ItemStack defaultMainHand = livingEntity.getHeldItemMainhand();
        ItemStack defaultOffHand = livingEntity.getHeldItemOffhand();
        Set<EntityAITasks.EntityAITaskEntry> defaultAITasks = livingEntity.tasks.taskEntries;

        DefaultMobData defaultMobData = new DefaultMobData(defaultHP, defaultPotions,
                defaultArmor, defaultMainHand, defaultOffHand, defaultAITasks);
        DEFAULT_DATA_FOR_MOBS.put(key, defaultMobData);
//                }


//        if (CommonConfig.enableLordsModule && !raidMob && !minion && !satellite) {
//            if (!livingEntity.getEntityData().hasKey(LORD_DATA_NBT_TAG)
//                    && !livingEntity.getEntityData().hasKey(TAG_PROCESSED)) {
//                boolean keepThisEntity = processLordSpawnFIRST(livingEntity, entityID, world, targetPlayer);
//                if (!keepThisEntity) {
//                    /** Режим лорда "COMPRESSION":
//                     * спавн этого моба отменяется и счётчик увеличивается
//                     * чтобы один из последующих таких же мобов стал лордом
//                     */
//                    event.setCanceled(true);
//                    return;
//                }
//            }
//        }


        /**
         * Здесь начитается асинхронное выполнение кода
         */
        // TODO асинхронные задачи это большие проблемы при работе с World
//                EntityPlayer finalTargetPlayer = targetPlayer;
//                LordConfigForRaid finalLordConfigForRaid = lordConfigForRaid;
//
//                mobSpawnProcessing.submit(() -> {
//
//
//                });
//                CustomMobLord mobLordNatural = null;
//                if (CommonConfig.enableLordsModule
//                        && !livingEntity.getEntityData().hasKey(LORD_DATA_NBT_TAG)
//                        && !livingEntity.getEntityData().hasKey(TAG_PROCESSED)) {
//                    mobLordNatural = processLordSpawnSECOND(livingEntity, entityID, world, targetPlayer, raidSpecificLordConfig);
//                }
        LordSpawnInputData naturalConfig = null;
        if (CommonConfig.enableLordsModule && !minion
                && !livingEntity.getEntityData().hasKey(LORD_DATA_NBT_TAG)
                && !livingEntity.getEntityData().hasKey(TAG_PROCESSED)) {
            naturalConfig = processLordSpawnSECOND(livingEntity, entityID, world, targetPlayer, raidSpecificLordConfig);
        }

//                for (EntityPlayer player : world.playerEntities) {
//                    player.sendMessage(new TextComponentString("IMPORTANT MESSAGE"));
//                    if (mobLordNatural != null) {
//                        player.sendMessage(new TextComponentString(mobLordNatural.toString()));
//                    } else {
//                        player.sendMessage(new TextComponentString("mob lord is null!!!"));
//                    }
//                }


        // Pathfinding stuff - n1
//                applyNavigatorIfAllowed(livingEntity);
        setLadderClimbingAIIfAllowed(livingEntity);


        if (CommonConfig.enableLordsModule && !minion && type != SatelliteMob.SatelliteTypeHUYHUYHUY.OVERHEAT_CONVERTED_MAGMACUBE && type != SatelliteMob.SatelliteTypeHUYHUYHUY.HYDRA_CLONE) {
//                    if (livingEntity.getEntityData().hasKey(LORD_DATA_NBT_TAG)) {
            if (livingEntity.getEntityData().hasKey(LORD_DATA_NBT_TAG)
                    && livingEntity.getEntityData().hasKey(TAG_PROCESSED)
                    && !AbilityHydra.isClone(livingEntity)) {
                restoreLord(
                        livingEntity.getEntityData().getCompoundTag(LORD_DATA_NBT_TAG),
                        livingEntity
                );
            }
        }


        TransportConfig transportConfigNatural = null;
//                TransportConfig transportConfigRaid = null;
//                if (CommonConfig.enableTransportModule && !minion) {
        if (CommonConfig.enableTransportModule && type != SatelliteMob.SatelliteTypeHUYHUYHUY.OVERHEAT_CONVERTED_MAGMACUBE && type != SatelliteMob.SatelliteTypeHUYHUYHUY.RIDING_HORSE) {
//                    processTransport(livingEntity, entityID);
            transportConfigNatural = getTransportConfig(livingEntity, entityID);
        }
//                if (debug) { System.out.println("List of entity AI tasks: " + livingEntity.tasks.taskEntries); } // TODO delete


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
            equipmentNatural = processEquipment(livingEntity, entityID, null,
                    livingEntity.getEntityData().hasKey(TAG_PROCESSED)
            );
        }


        CustomMobBreaking breakingNatural = null;
        CustomMobBreaking breakingRaid = null;
        if (CommonConfig.enableBreakBlocksModule) {
            breakingNatural = processBreakBlocks(livingEntity, entityID);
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


        CustomMobHealth healthNatural = null;
        CustomMobHealth healthRaid = null;
        if (CommonConfig.enableEntityConfigModule && this.configTEMPORARY != null && !minion) {
            healthNatural = processScalingProps(livingEntity, entityID, configTEMPORARY, defaultMobData.defaultHP,
                    livingEntity.getEntityData().hasKey(TAG_PROCESSED)
            );
        } else {
            if (debug) { System.out.println("Skipping Scaling Props"); }
        }


        // TODO применить все эти данные, учитывая override-режим для аналогичных настроек рейда

        // Лорд
//        CustomMobLord customMobLordFinal = null;
//        if (raidMob && CommonConfig.enableLordsModule) {
//
////                    OverrideMode lordMode = OverrideMode.enumFromByte(
////                            livingEntity.getEntityData()
////                                    .getCompoundTag(SpawnModLords.RAID_CONFIG_LORD)
////                                    .getByte("OverrideMode")
////                    );
//            OverrideMode lordMode = OverrideMode.enumFromByte(
//                    livingEntity.getEntityData(), SpawnModLords.RAID_CONFIG_LORD
//            );
//
//            if (lordMode == OverrideMode.NATURAL_ONLY) {
//                customMobLordFinal = processLordSpawnSECOND(
//                        livingEntity, entityID, world, targetPlayer,
//                        naturalConfig,
//                        raidSpecificLordConfig
//                );
//
//            } else {
//                final LordSpawnInputData raidConfig = new LordSpawnInputData(
//                        raidConfigHandler.getLordModifierFromSpecificMobSpawn(
//                                livingEntity.getEntityData().getString(RAID_PROFILE_NAME_TAG),
//                                livingEntity.getEntityData().getString(RAID_MOB_SPAWN_NAME_TAG)
//                        )
//                );
//
//                boolean mixPreferMode = false;
//                boolean preferRaid = false;
//
//                switch (lordMode) {
//                    case RAID_ONLY:
//                        customMobLordFinal = processLordSpawnSECOND(
//                                livingEntity, entityID, world, targetPlayer,
//                                raidConfig,
//                                raidSpecificLordConfig
//                        );
//                        break;
//                    case MIX_PREFER_NATURAL:
//                        mixPreferMode = true;
//                        preferRaid = false;
//                        break;
//                    case MIX_PREFER_RAID:
//                        mixPreferMode = true;
//                        preferRaid = true;
//                        break;
//                    default:
//                        break;
//                }
//
//                if (mixPreferMode) {
//                    customMobLordFinal = processLordSpawnSECOND(
//                            livingEntity, entityID, world, targetPlayer,
//                            LordSpawnInputData.processPrefer(naturalConfig, raidConfig, preferRaid),
//                            raidSpecificLordConfig
//                    );
//                }
//            }
//
////                } else if (CommonConfig.enableLordsModule && !minion) {
//        } else if (CommonConfig.enableLordsModule && !minion && targetPlayer != null) {
//
//            customMobLordFinal = processLordSpawnSECOND(
//                    livingEntity, entityID, world, targetPlayer,
//                    naturalConfig,
//                    raidSpecificLordConfig
//            );
//        }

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

        } else if (CommonConfig.enableEntityConfigModule && !minion) {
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
//                            customMobEffectsFinal = CustomMobEffect.getPrefer(
//                                    effectsRaid,
//                                    effectsNatural,
//                                    preferRaid
//                            );
                    if (preferRaid) {
                        customMobEffectsFinal = CustomMobEffect.getPrefer(effectsRaid, effectsNatural);
                    } else {
                        customMobEffectsFinal = CustomMobEffect.getPrefer(effectsRaid, effectsNatural);
                    }
                }
            }

        } else if (CommonConfig.enableEntityConfigModule && !minion) {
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
                final List< Pair<String, String> > appointments = CustomMobEquipment.readFromNBT(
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

        } else if (CommonConfig.enableEquipmentModule && !minion) {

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

        else if (CommonConfig.enableTransportModule && !minion) {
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

        } else if (CommonConfig.enableBreakBlocksModule && !minion) {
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

        } else if (CommonConfig.enablePillaringModule && !minion) {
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

        } else if (CommonConfig.enablePillarBreakingModule && !minion) {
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

        } else if (CommonConfig.enableFeaturesModule && !minion) { // TODO нужен ли запрет для миньонов?
            customMobFeaturesFinal = featuresNatural;
        }

        // TODO remove debug
        if (raidMob) {
            for (EntityPlayer player : world.playerEntities) {
                player.sendMessage(new TextComponentString("Raid mob! " + livingEntity.getName() +
                        " at coordinates: X=" + (int) livingEntity.posX + ", Y=" + (int) livingEntity.posY + ", Z=" + (int) livingEntity.posZ
                ));
            }
        }

        // TODO временно
        if (CommonConfig.enableFeaturesModule) { // TODO придумать что-то получше, избегая NPE и ошибок инициализации
//            setAdvancedReachingForMob(livingEntity,
////                            customMobBreakingFinal, customMobPillaringFinal, transportConfigFinal, customMobFeaturesFinal.jumpOverPit, customMobPillarBreakingFinal
//                    customMobBreakingFinal, customMobPillaringFinal, transportConfigFinal,
//                    (customMobFeaturesFinal != null ? customMobFeaturesFinal.jumpOverPit : null),
//                    customMobPillarBreakingFinal
//            );
        }

        // Применить кастомные данные к мобу
        if (!minion) {
//            applyCustomDataToMob(livingEntity,
//                    customMobLordFinal, customMobFeaturesFinal, transportConfigFinal, customMobEquipmentFinal,
//                    customMobBreakingFinal, customMobPillaringFinal, customMobEffectsFinal, customMobHealthFinal,
//                    currentHP
//            );
        }

        // TODO below
//                else {
//                    CustomMobLord mobLordNatural = processLordSpawnSECOND(
//                            livingEntity, entityID, world, targetPlayer,
//                            naturalConfig,
//                            null
//                    );
//                    applyCustomDataToMob(livingEntity, mobLordNatural, featuresNatural, transportConfigNatural, equipmentNatural,
//                            breakingNatural, pillaringNatural, effectsNatural, healthNatural);
//                }


        livingEntity.getEntityData().setBoolean(TAG_PROCESSED, true);


        if (BacchanalianMobs.performanceDebug) {
            long stamp2 = System.currentTimeMillis();
            int result = (int) (stamp2 - stamp1);
            if (result >= CommonConfig.performanceAnalyseWarn) {
                System.out.println("WARNING! Executing EntityJoinWorldEvent for mob: " + livingEntity
                        + " took " + result + " milliseconds, which is quite a long time!");
            } else {
                System.out.println("EntityJoinWorldEvent was finished. It took: " + result + " ms. Entity: " + livingEntity);
            }
        }
    }

    private static void applyCustomDataToMob(EntityLiving mob, @Nullable CustomMobLord mobLord,
                                             @Nullable CustomMobFeatures features,
                                             @Nullable TransportConfig transportConfig, @Nullable CustomMobEquipment equipment,
                                             @Nullable CustomMobBreaking breaking, @Nullable CustomMobPillaring pillaring,
                                             List<CustomMobEffect> effects, @Nullable CustomMobHealth health,
                                             float currentHP // TODO нужно ли???
    ) {

        boolean forcedRotationAI = false;

        if (mobLord != null) {
            if (debug) { System.out.println("Apply custom data: LORD"); }
            applyLordDataToMob(
                    mob,
                    mobLord
            );

            boolean hydraHost = false;
//            for (AbilityBase ability : LordEvents.abilitiesForLord.get( EntityKey.getKey(entity) )) {
            for (AbilityBase ability : mobLord.abilities) {
                if (ability instanceof AbilityHydra) {
                    hydraHost = !((AbilityHydra) ability).isClone;
                    break;
                }
            }

            if (hydraHost) {
                EntityKeyLong hostKey = EntityKeyLong.getKeyFromEntity(mob);
                if (WAITING_HYDRA_CLONES.containsKey(hostKey)) {
                    for (Entity clone : WAITING_HYDRA_CLONES.get(hostKey)) {
                        processHydraClone(mob, clone);
                    }
                }
            }
        }

        if (features != null) {
            if (debug) { System.out.println("Apply custom data: FEATURES"); }
            applyFeaturesToMob(
                    mob,
                    features
            );
        }

        if (transportConfig != null) {
            if (debug) { System.out.println("Apply custom data: TRANSPORT"); }
            processTransport(mob, transportConfig);
        }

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

        if (breaking != null) {
            if (debug) { System.out.println("Apply custom data: DIGGING AI"); }
////            mob.tasks.addTask(3, new Digging(
//            mob.tasks.addTask(1, new Digging_OLD( // TODO priority
//                    mob,
//                    breaking
//            ));
        }

        if (pillaring != null) {
            if (debug) { System.out.println("Apply custom data: PILLARING AI"); }
            mob.tasks.addTask(Pillaring.TASK_PRIORITY, new Pillaring(
                    mob, pillaring.block.toString()
            ));
        }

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

        // Pathfinding stuff - n2
        // Соблюсти очерёдность: учитывать конфиг BreakBlocks
        applyNavigatorIfAllowed(mob, breaking);

        // Применить ИИ принудительного поворота головы и туловища.
        // Полезно, чтобы моб был заинтересован в своей цели, даже когда нет прямого пути (но есть путь через кастомные ИИ этого мода)
        mob.tasks.addTask(RotateBodyAndHeadAI.TASK_PRIORITY, new RotateBodyAndHeadAI(mob));
    }

    private static void processHydraClone(Entity host, Entity clone) {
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
            LordsMain.restoreLord(hostLordNBT, (EntityLiving) clone, true);
        } else {
            if (debug) { System.out.println("Unable to get saved hydra host's Lord data for this clone"); }
        }
    }

    public static void enableForcedRotationAI(EntityLiving mob) {
        mob.getEntityData().setBoolean(FORCED_ROTATION_AI_TAG, true);
    }


    private static boolean invalidEvent(EntityJoinWorldEvent event) {
        if (event.getWorld().isRemote) {
            return true;
        }
        if (event.getEntity() == null) {
            return true;
        }
        if (!(event.getEntity() instanceof EntityLiving)) {
            return true;
        }
        if (!event.getEntity().isEntityAlive()) {
            return true;
        }

        return false;
    }


    /**
     * TODO
     * Оповестить игрока, чтобы это не выглядело как сбой в работе игры
     */
//    @SubscribeEvent
//    public void onSummonCommand(CommandEvent event) {
//        if (event.getCommand() instanceof CommandSummon) {
//            CommandSummon command = (CommandSummon) event.getCommand();
//
//        }
//    }
}