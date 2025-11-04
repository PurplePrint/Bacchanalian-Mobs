package com.purplerupter.bacchanalianmobs.raid.executing;

import com.purplerupter.bacchanalianmobs.BacchanalianMobs;
import com.purplerupter.bacchanalianmobs.Tags;
import com.purplerupter.bacchanalianmobs.aaalib.provider.entity.EntityPlayerDataProvider;
import com.purplerupter.bacchanalianmobs.aaalib.debug.Crash;
import com.purplerupter.bacchanalianmobs.aaalib.debug.DebugMessageLimited;
import com.purplerupter.bacchanalianmobs.raid.config.object.RaidMobSpawn;
import com.purplerupter.bacchanalianmobs.raid.config.object.RaidProfile;
import com.purplerupter.bacchanalianmobs.raid.config.object.modifiers.*;
import com.purplerupter.bacchanalianmobs.raid.config.object.modifiers.utils.ModifierBase;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.*;

import static com.purplerupter.bacchanalianmobs.BacchanalianMobs.debug;
import static com.purplerupter.bacchanalianmobs.etc.MobList.getAllMobsFromList;
import static com.purplerupter.bacchanalianmobs.aaalib.systems.conditions.Conditions.checkConditions;
import static com.purplerupter.bacchanalianmobs.etc.utils.server.RenderDistanceManager.getRenderDistanceDimension;
import static com.purplerupter.bacchanalianmobs.aaalib.util.nbt.PlayerTag.getPersistent;
import static com.purplerupter.bacchanalianmobs.raid.RaidMain.*;
import static com.purplerupter.bacchanalianmobs.raid.executing.spawn.FindFreeSpaceToSpawn.findFreeSpaceToSpawn;
import static com.purplerupter.bacchanalianmobs.raid.scheduler.RaidScheduler.playersWithRaid;
import static com.purplerupter.bacchanalianmobs.raid.scheduler.RaidScheduler.stopRaidForPlayer;

public class RaidTick {

    private static final Map<String, Integer> raidTimePassedForPlayer = new HashMap<>();
    public static final String RAID_TIME_PASSED_FOR_PLAYER_NBT_TAG = RAID_STRING + "RaidTimePassed";
    private static final Map<String, Integer> raidTimeTemporaryMap = new HashMap<>();

    private static final Map<String, Integer> lastSpawnForPlayer = new HashMap<>();

    private static final Map<Short, Long> timeStampsPerSpawn = new HashMap<>();

    public static final Map<String, Boolean> oneTimeActionsAlreadyProcessed = new HashMap<>();

    public static final int NBT_WRITE_INTERVAL = 20;

    private static final Map<String, Integer> shiftMap = new HashMap<>();

    public static final byte DEFAULT_DELAY_BEFORE_CHECK = 10;
    public static byte delayBeforeCheckMobsInArea = 0;
    public static final Map<String, Integer> CHECK_TIME_FOR_PLAYERS = new HashMap<>();

    public static final String TARGET_PLAYER_FOR_MOB_TAG = BacchanalianMobs.NBT_PREFIX + "TargetPlayerForMob";

    public static void raidTickForPlayerShifted(final EntityPlayer player, final World world, final RaidProfile profile, final int shift) {
        if (profile == null) {
//            if (debug) { System.out.println("Unable to raid tick for player: profile is null"); } // TODO remove
            return;
        }

        if (shift == 0) {
            // Raid code here
            raidTickForPlayer(player, world, profile);
            return;
        }

        if (!shiftMap.containsKey(player.getName())) {
            shiftMap.put(player.getName(), shift);
        }
//        int s = shiftMap.get(player.getName()) - 1;
        int s = shiftMap.get(player.getName());
        if (s <= 0) {
            shiftMap.remove(player.getName());

            // Raid code here
            raidTickForPlayer(player, world, profile);
            return;

        } else {
//            shiftMap.put(player.getName(), s);
            shiftMap.put(player.getName(), s - 1);
        }

//        if (debug) { System.out.println("The shiftMap is: " + shiftMap); } // TODO remove
    }

    public static void raidTickForPlayer(EntityPlayer player, World world, RaidProfile profile) {
        if (world.isRemote)
            return;
        if (profile == null)
            return;

//        if (!(world instanceof WorldServer)) {
////            if (debug) {System.out.println("This world is not WorldServer!!!");}
////            player.sendMessage(new TextComponentString("This world is not WorldServer!!!")); // TODO remove
//            return;
//        }

        String playerName = player.getName();
        NBTTagCompound persistentData = getPersistent(player);

        // Выполнить один раз в начале рейда
        if (!oneTimeActionsAlreadyProcessed.containsKey(playerName) || !oneTimeActionsAlreadyProcessed.get(playerName)) {
            oneTimeActions(playerName, persistentData, profile);
        }

//        if (!playersWithActiveRaid.contains(playerName)) { // не работает при многократном повторении, но повторения и не будет
//            return;
//        }

        // Счётчик тикает
        raidTimeTemporaryMap.put(playerName, raidTimeTemporaryMap.get(playerName) + 1);
        if (raidTimeTemporaryMap.get(playerName) >= NBT_WRITE_INTERVAL) {
            raidTimePassedForPlayer.put(playerName,
                    raidTimePassedForPlayer.get(playerName) + raidTimeTemporaryMap.get(playerName) / 20);
            raidTimeTemporaryMap.put(playerName, raidTimeTemporaryMap.get(playerName) % 20);
            persistentData.setInteger(RAID_TIME_PASSED_FOR_PLAYER_NBT_TAG, raidTimePassedForPlayer.get(playerName));
        }

        /**
         * Многопоточность вероятно сломана, но нужно провести дополнительные проверки
         */
//        raidTickExecution.submit(() -> {
//
//        });
        // Выбрать один из спавнов
        final List<Short> invalidProfiles = new ArrayList<>();
        boolean endLoop = false;
//        int giveUpCounter = 50_000; // TODO
        int giveUpCounter = 2_000; // TODO
        short randomIndex = Short.MIN_VALUE;

        RaidMobSpawn spawn = null;
        while (!endLoop) {
            giveUpCounter--;
            if (giveUpCounter <= 0) {
                endLoop = true;
            }

            randomIndex = (short) world.rand.nextInt(profile.mobSpawns.size());
            if (invalidProfiles.contains(randomIndex)) {
                continue;
            }

            spawn = profile.mobSpawns.get(randomIndex);
//            if (checkConditions(spawn.conditions, player, true)) {
            if (checkConditions(spawn.conditions, EntityPlayerDataProvider.getProvider(player), true)) {
                endLoop = true;
            } else {
                invalidProfiles.add(randomIndex);
            }
        }

        // Значение, равное дальности прорисовки, может быть определено только здесь
        if (spawn.areaSize == Integer.MIN_VALUE) {
//                spawn.areaSize = getRenderDistanceDimension((short) world.provider.getDimension());
            spawn.areaSize = getRenderDistanceDimension((short) world.provider.getDimension()) * 16;
        }

        // Режим бесконечного спавна (мобы бесконечные, но спавнрейт поддаётся правилам)
        if (spawn.infiniteSpawn) {

            // Определить список мобов из этого спавна
            List<String> mobList = getAllMobsFromList(spawn.mobList);
            if (mobList == null || mobList.isEmpty()) {
//                    System.out.println("List is null or empty!");
                return;
            }
            List<Class <? extends Entity> > entityClasses = new ArrayList<>();
            for (final String mobId : mobList) {
                Class<? extends Entity> entityClass = EntityList.getClass(new ResourceLocation(mobId));
                if (entityClass == null) {
                    if (debug) { System.out.println("entityClass is null!"); }
                    continue;
                }
                entityClasses.add(entityClass);
            }
            int randomMobFromList = world.rand.nextInt(entityClasses.size());

            int actualInterval;
            // Проверка мобов в области будет выполняться не каждый тик, а раз в несколько тиков
            delayBeforeCheckMobsInArea--;
            if (delayBeforeCheckMobsInArea <= 0) {
                delayBeforeCheckMobsInArea = DEFAULT_DELAY_BEFORE_CHECK;

                // Определить, нужно ли спавнить нового моба вообще (или вокруг уже слишком много мобов)
                // и с какой задержкой спавнить (задержка зависит от количества мобов вокруг)
                actualInterval = 0;

                // Определить, превышает ли лимиты текущее количество мобов поблизости
                AxisAlignedBB box = new AxisAlignedBB(new BlockPos(player)).grow(spawn.areaSize); // TODO pool and GC
                int totalCount = 0;
                // Учитывать всех мобов в радиусе
                if (spawn.nonRaidMobsCountToo) {
                    for (Class<? extends Entity> entityClass : entityClasses) {

                        if (entityClass == null) {
                            try {
                                DebugMessageLimited.sendLimitedDebugMessage(
                                        "An entity class is null! List of all classes: " + Arrays.toString(entityClasses.toArray()),
                                        false,
                                        DebugMessageLimited.EnumSOutMode.ERR
                                );
                            } catch (Exception e) {

                            }
                            continue;
                        }

                        totalCount += world.getEntitiesWithinAABB(entityClass, box).size();
                    }
                }
                // Учитывать только рейдовых мобов (каждый из них имеет тег)
                else {
                    for (Class<? extends Entity> entityClass : entityClasses) {

                        if (entityClass == null) {
                            try {
                                DebugMessageLimited.sendLimitedDebugMessage(
                                        "An entity class is null! List of all classes: " + Arrays.toString(entityClasses.toArray()),
                                        false,
                                        DebugMessageLimited.EnumSOutMode.ERR
                                );
                            } catch (Exception e) {

                            }
                            continue;
                        }

                        totalCount += (int) world.getEntitiesWithinAABB(entityClass, box).
                                stream().filter(e -> e.getEntityData().hasKey(RAID_MOB)).count();
                    }
                }

                if (totalCount == 0) {
                    // Дефолтное значение из конфига
                    actualInterval = spawn.spawnInterval;
                } else {
                    // Обработанное значение
                    float difference = (float) totalCount / spawn.spawnCountMultiplied;
                    // Мобов слишком много - новых не будет
//                        if (difference >= spawn.stopSpawnLimit) {
                    if (difference >= ( ((float) spawn.stopSpawnLimit) / 100 )) {
                        return;
                    }
                    // Мобов меньше или больше нормы - интервал до следующего спавна будет масштабирован
//                        if (difference >= spawn.slowdownSpawnLimit || difference <= spawn.speedupSpawnLimit) {
                    if ( difference >= ( ((float) spawn.slowdownSpawnLimit) / 100 )
                            || difference <= ( ((float) spawn.speedupSpawnLimit) / 100 ) ) {
                        actualInterval = (int) (spawn.spawnInterval * difference);
                    }
                }

                CHECK_TIME_FOR_PLAYERS.put(playerName, actualInterval);

                // TODO test
//                player.sendMessage(new TextComponentString("Interval time is: " + (currentTime - lastSpawnTimeStamp)));
            }
            else {
                if (!CHECK_TIME_FOR_PLAYERS.containsKey(playerName)) {
                    CHECK_TIME_FOR_PLAYERS.put(playerName, 0);
                }
                actualInterval = CHECK_TIME_FOR_PLAYERS.get(playerName);
            }

            // Определить, надо ли спавнить нового моба, или временной интервал не позволяет
            long currentTime = world.getTotalWorldTime();
            long lastSpawnTimeStamp = timeStampsPerSpawn.get(randomIndex);
            // TODO целесообразность этого блока 'if'
            if (currentTime < lastSpawnTimeStamp) {
                currentTime = lastSpawnTimeStamp;
            }
            if (currentTime - lastSpawnTimeStamp < actualInterval) {
                return;
            }

            // Проверки пройдены:
            // Следующий этап - найти подходящее место для спавна
            BlockPos posToSpawn = findFreeSpaceToSpawn(world, player, spawn, entityClasses.get(randomMobFromList));

            if (posToSpawn == null) {
                if (debug) { System.out.println("Something went wrong, the pos to spawn is null. Unable to spawn raid mob"); }
                return;
            }

            // Следующий этап - определить данные, с которыми будет заспавнен моб
            // Некоторые настройки конфига могут потребовать так же учитывать данные гипотетического не-рейдового моба в таких же условиях
            try {
                Class<? extends Entity> randomSelectedEntityClass = entityClasses.get(randomMobFromList);
//                Entity raidMob = randomSelectedEntityClass.getConstructor(new Class[]{World.class}).newInstance(world);
                Entity raidMob = randomSelectedEntityClass.getConstructor(World.class).newInstance(world);

                // TODO редундант, так как буль, является ли моб рейдовым, можно понять по наличию в NBT двух тегов ниже
                raidMob.getEntityData().setBoolean(RAID_MOB_CONFIG_MIX, true); // TODO remove
                raidMob.getEntityData().setString(RAID_MOB_SPAWN_NAME_TAG, spawn.spawnName);
                raidMob.getEntityData().setString(RAID_PROFILE_NAME_TAG, profile.profileName);
                if (player != null) { // TODO pointless check?
                    raidMob.getEntityData().setString(TARGET_PLAYER_FOR_MOB_TAG, player.getName());
                }

                for (final ModifierBase modifier : spawn.modifiers) {
                    if (modifier instanceof SpawnModHealthBoost) {
                        try {
                            SpawnModHealthBoost healthBoostModifier = (SpawnModHealthBoost) modifier;
                            NBTTagCompound healthBoostNBT = healthBoostModifier.toNBT();
                            raidMob.getEntityData().setTag(SpawnModHealthBoost.RAID_CONFIG_HEALTH_BOOST, healthBoostNBT);

                        } catch (Exception e) {
                            System.err.println("Unable to get raid-specific health boost config!");
                        }
                        continue;
                    }

                    if (modifier instanceof SpawnModEffects) {
                        try {
                            SpawnModEffects effectsModifier = (SpawnModEffects) modifier;
                            NBTTagCompound effectsNBT = effectsModifier.toNBT();
                            raidMob.getEntityData().setTag(SpawnModEffects.RAID_CONFIG_EFFECTS, effectsNBT);

                        } catch (Exception e) {
                            System.err.println("Unable to get raid-specific effects config!");
                            e.printStackTrace();
                        }
                        continue;
                    }

                    if (modifier instanceof SpawnModEquipment) {
                        try {
                            SpawnModEquipment equipmentModifier = (SpawnModEquipment) modifier;
                            NBTTagCompound equipmentNBT = equipmentModifier.toNBT();
                            raidMob.getEntityData().setTag(SpawnModEquipment.RAID_CONFIG_EQUIPMENT, equipmentNBT);

                        } catch (Exception e) {
                            System.err.println("Unable to get raid-specific equipment config!");
                            e.printStackTrace();
                        }
                        continue;
                    }

                    if (modifier instanceof SpawnModLords) {
                        try {
                            SpawnModLords lordsModifier = (SpawnModLords) modifier;
                            NBTTagCompound lordNBT = lordsModifier.toNBT();
                            raidMob.getEntityData().setTag(SpawnModLords.RAID_CONFIG_LORD, lordNBT);

                        } catch (Exception e) {
                            System.err.println("Unable to get raid-specific lord config!");
                            e.printStackTrace();
                        }
                        continue;
                    }

                    if (modifier instanceof SpawnModTransport) {
                        try {
                            SpawnModTransport transportModifier = (SpawnModTransport) modifier;
                            NBTTagCompound transportNBT = transportModifier.toNBT();
                            raidMob.getEntityData().setTag(SpawnModTransport.RAID_CONFIG_TRANSPORT, transportNBT);

                        } catch (Exception e) {
                            System.err.println("Unable to get raid-specific transport config!");
                            e.printStackTrace();
                        }
                        continue;
                    }

                    if (modifier instanceof SpawnModBreakBlocks) {
                        try {
                            SpawnModBreakBlocks breakBlocksModifier = (SpawnModBreakBlocks) modifier;
                            NBTTagCompound breakBlocksNBT = breakBlocksModifier.toNBT();
                            raidMob.getEntityData().setTag(SpawnModBreakBlocks.RAID_CONFIG_BREAK_BLOCKS, breakBlocksNBT);

                        } catch (Exception e) {
                            System.err.println("Unable to get raid-specific break blocks config!");
                            e.printStackTrace();
                        }
                        continue;
                    }

                    if (modifier instanceof SpawnModPillaring) {
                        try {
                            SpawnModPillaring pillaringModifier = (SpawnModPillaring) modifier;
                            NBTTagCompound pillaringNBT = pillaringModifier.toNBT();
                            raidMob.getEntityData().setTag(SpawnModPillaring.RAID_CONFIG_PILLARING, pillaringNBT);

                        } catch (Exception e) {
                            System.err.println("Unable to get raid-specific pillaring config!");
                            e.printStackTrace();
                        }
                        continue;
                    }

                    if (modifier instanceof SpawnModPillarBreaking) {
                        try {
                            SpawnModPillarBreaking pillarBreaking = (SpawnModPillarBreaking) modifier;
                            NBTTagCompound pillarBreakingNBT = pillarBreaking.toNBT();
                            raidMob.getEntityData().setTag(SpawnModPillarBreaking.RAID_CONFIG_PILLAR_BREAKING, pillarBreakingNBT);

                        } catch (Exception e) {
                            System.err.println("Unable to get raid-specific pillar breaking config!");
                            e.printStackTrace();
                        }
                    }

                    if (modifier instanceof SpawnModFeatures) {
                        try {
                            SpawnModFeatures featuresModifier = (SpawnModFeatures) modifier;
                            NBTTagCompound featuresNBT = featuresModifier.toNBT();
                            raidMob.getEntityData().setTag(SpawnModFeatures.RAID_CONFIG_FEATURES, featuresNBT);

                        } catch (Exception e) {
                            System.err.println("Unable to get raid-specific features config!");
                            e.printStackTrace();
                        }
                        continue;
                    }
                }

                raidMob.setPosition(posToSpawn.getX() + 0.5, posToSpawn.getY(), posToSpawn.getZ() + 0.5);
                world.spawnEntity(raidMob);

            } catch (Exception e) {
                System.err.println("Unable to spawn a new entity for the raid!");
                e.printStackTrace();
            }

            timeStampsPerSpawn.put(randomIndex, world.getTotalWorldTime());
//                for (EntityPlayer player1 : world.playerEntities) {
//                    player1.sendMessage(new TextComponentString("Time stamps: " + timeStampsPerSpawn));
//                }

        }
        // TODO Обычный режим с ограниченным количеством мобов
        else {
            System.err.println("[" + Tags.MOD_NAME + "]");
            System.err.println("'infinite' mob spawn mode is the only available mode for raids!");
            System.err.println("Please change your config.");
            Crash.crashGame();
        }

        // Далее - определить место для спавна нового моба, с учётом типа спавна, коллизии, может быть, каких-то других настроек
        // Наконец - призвать моба с определёнными характеристиками

        // TODO тест
//        if (raidTimePassedForPlayer.get(playerName) - lastSpawnForPlayer.get(playerName) >= 4) {
//            long first = System.currentTimeMillis();
//            AsyncTaskManager.runAsync(() -> {
//                if (!spawnRaidMob(world, player,
//                        profile.mobSpawns.get(BacchanalianMobs.random.nextInt(profile.mobSpawns.size())),
//                        (float) player.posX + 3.5F, (float) player.posY, (float) player.posZ + 3.5F)) {
//                    player.sendMessage(new TextComponentString("Unable to spawn the mob!"));
//                }
//                lastSpawnForPlayer.put(playerName, raidTimePassedForPlayer.get(playerName));
//                long second = System.currentTimeMillis();
//                player.sendMessage(new TextComponentString("Multiple threads! Time to run: " + (second - first) + " (ms)"));
//            });
//        }

        // Завершить рейд
        if (raidTimePassedForPlayer.get(playerName) >= profile.duration) {
            playersWithRaid.remove(playerName);
            persistentData.setInteger(RAID_TIME_PASSED_FOR_PLAYER_NBT_TAG, 0);

            stopRaidForPlayer(player);
        }
    }

    private static void writeSpawnTimeStampToPlayer(EntityPlayer player, short configIndex, short interval) {

    }

    private static void oneTimeActions(String playerName, NBTTagCompound persistentData, RaidProfile profile) {
//        if (!raidTimeTemporaryMap.containsKey(playerName)) {
//            raidTimeTemporaryMap.put(playerName, 0);
//        }
//
//        if (!raidTimePassedForPlayer.containsKey(playerName)) {
//            raidTimePassedForPlayer.put(playerName, 0);
//        }
        raidTimeTemporaryMap.put(playerName, 0);

        raidTimePassedForPlayer.put(playerName, 0);

        lastSpawnForPlayer.put(playerName, 0);

        for (short i = 0; i < profile.mobSpawns.size(); i++) {
            timeStampsPerSpawn.put(i, 0L);
        }

        oneTimeActionsAlreadyProcessed.put(playerName, true);
    }

}