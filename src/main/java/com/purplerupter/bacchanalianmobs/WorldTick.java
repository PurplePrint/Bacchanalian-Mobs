package com.purplerupter.bacchanalianmobs;

import com.dhanantry.scapeandrunparasites.world.SRPSaveData;
import com.purplerupter.bacchanalianmobs.aaa.DebugPathVisualisation;
import com.purplerupter.bacchanalianmobs.aaalib.event.WorldLoadEventHandler;
import com.purplerupter.bacchanalianmobs.etc.CommonConfig;
import com.purplerupter.bacchanalianmobs.etc.utils.object.EntityKey;
import com.purplerupter.bacchanalianmobs.innovationai.pathfinding.navdata.newimpl.tick.NavDataOnWorldTick;
import com.purplerupter.bacchanalianmobs.lords.LordsMain;
import com.purplerupter.bacchanalianmobs.lords.ability.utils.sapper.EntityTNTNonDestructive;
import com.purplerupter.bacchanalianmobs.lords.config.LordsConfigHandler_NEW;
import com.purplerupter.bacchanalianmobs.pathfinding.ICustomNavigator;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongCollection;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityArmorStand;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

import javax.annotation.Nullable;
import java.util.*;

import static com.purplerupter.bacchanalianmobs.dynamicdifficulty.srparasites.EvolutionPhaseTracker.dimensionPhases;
import static com.purplerupter.bacchanalianmobs.dynamicdifficulty.srparasites.EvolutionPhaseTracker.onPhaseChange;
import static com.purplerupter.bacchanalianmobs.etc.utils.DimensionTimeTracker.updatePlayerTime;
import static com.purplerupter.bacchanalianmobs.lords.ability.AbilitySapper.sapperTNTsInDimensions;
import static com.purplerupter.bacchanalianmobs.raid.scheduler.tick.RaidSchedulerTick.raidSchedulerTickForWorld;

public class WorldTick {

    private static final IntOpenHashSet ALL_LORDS = new IntOpenHashSet();

    public static void addLordToCollection(final EntityLiving lord) {
        addLordToCollection(lord.getEntityId());
    }

    public static void addLordToCollection(final int entityID) {
        ALL_LORDS.add(entityID);
    }

    @Nullable
    private static IntOpenHashSet identifyMissingLordsInCollection(final World world) {
        final IntOpenHashSet missingMobs = new IntOpenHashSet();
        for (final int entityID : ALL_LORDS) {
            final @Nullable Entity entityById = world.getEntityByID(entityID);
            if (isLordMissing(entityById)) {
                missingMobs.add(entityID);
            }
        }

        if (!missingMobs.isEmpty()) {
            return missingMobs;

        } else {
            return null;
        }
    }

    private static boolean isLordMissing(final Entity entityById) {
        if (entityById == null) {
            return true;
        }
//        if (!(entityById instanceof EntityLivingBase) || (entityById instanceof EntityArmorStand)) {
        if (!(entityById instanceof EntityLiving)) {
            return true;
        }

//        if (!entityById.isEntityAlive()) {
        if ( !((EntityLiving) entityById).isEntityAlive() ) {
            return true;
        }

//        if (!LordsMain.isLord((EntityLiving) entityById)) {
//            return true;
//        }

        return false;
    }

//    public static final Int2LongOpenHashMap PATH_CALLS = new Int2LongOpenHashMap(); // TODO remove
//    public static final Int2LongOpenHashMap PATH_NODE_CALLS = new Int2LongOpenHashMap(); // TODO remove
//    private static int counter = 0;

    @Deprecated
    public static void addEntityNavigationToDebug(final int entityId) {
//        if (!PATH_CALLS.containsKey(entityId)) {
//            PATH_CALLS.put(entityId, 0L);
//        } else {
//            if (debug) { System.err.println("Unexpected error! Entity with ID " + entityId + " already added to the map"); }
//            if (CommonConfig.debugCrashGame) {
//                Crash.crashGame();
//            }
//        }
//
//        if (!PATH_NODE_CALLS.containsKey(entityId)) {
//            PATH_NODE_CALLS.put(entityId, 0L);
//        } else {
//            if (debug) { System.err.println("Unexpected error! Entity with ID " + entityId + " already added to the map"); }
//            if (CommonConfig.debugCrashGame) {
//                Crash.crashGame();
//            }
//        }
    }

    // TODO remove
    @Deprecated
    public static void countPathCall(final int entityId) {
//        PATH_CALLS.put(
//                entityId,
//                PATH_CALLS.get(entityId) + 1
//        );
    }

    // TODO remove
    @Deprecated
    public static void countPathNodeCall(final int entityId) {
//        PATH_NODE_CALLS.put(
//                entityId,
//                PATH_NODE_CALLS.get(entityId) + 1
//        );
    }

    // Интервалы: вместо того чтобы выполнять ресурсоёмкое действие каждый тик, можно выполнять его раз в несколько тиков.
    // Time units is ticks
//    private short timer = 0;
    private short timerDimensions = 0;
    private short timerSRP = 0;
    private static final short intervalEvolutionPhase = 40;
    private static final short intervalDimensionTimeTracker = 40;
    private static final byte shift = 20; // Задержка между выполнением разных действий.
    // В теории, должно более равномерно распределить нагрузку вместо единовременного пика. Экономия на спичках.
//    private byte tasks = 0;
//    private final byte totalTasks = 2;

    // Raids
    private static final Map<Short, Integer> currentDayForWorld = new HashMap<>();
    private static final Map<EntityPlayerMP, Boolean> raidTonight = new HashMap<>();
    private static final Map<EntityPlayerMP, Boolean> alreadyNotified = new HashMap<>();
    private static final Map<EntityPlayerMP, Boolean> playersWaitingForRaid = new HashMap<>();

    // Features
    public static final Map<EntityKey, Integer> contusionTimer = new HashMap<>();

    // Lords
    private int playerIndex = 0;

    private static boolean allAreZero(final LongCollection longs) {
        for (final long value : longs) {
            if (value > 0) {
                return false;
            }
        }
        return true;
    }

    @SubscribeEvent
    public void onWorldTick(TickEvent.WorldTickEvent event) {
        if (event.world.isRemote) {
            return;
        }
        if (event.world.getMinecraftServer() == null) {
            // TODO add debug
            return;
        }

        final World world = event.world;
        short dimension = (short) world.provider.getDimension();


//        // TODO remove debug
//        if (event.world.getTotalWorldTime() % 20 == 0) {
//            for (Entity entity : event.world.getLoadedEntityList()) {
//                if (entity instanceof IMob) {
//                    System.out.println("Entity: " + entity
//                            + " || Navigator: " + ((EntityLiving) entity).getNavigator()
//                            + " || PathFinder: " + ((EntityLiving) entity).getNavigator().pathFinder
//                            + " || NodeProcessor: " + ((EntityLiving) entity).getNavigator().nodeProcessor
//
//                            + (((EntityLiving) entity).getNavigator() instanceof ICustomNavigator
//                            ? "Digging: " + ((ICustomNavigator) ((EntityLiving) entity).getNavigator()).isDigging() : "")
//
//                            + (((EntityLiving) entity).getNavigator() instanceof ICustomNavigator
//                            ? "Async: " + ((ICustomNavigator) ((EntityLiving) entity).getNavigator()).isAsync() : "")
//                    );
//                }
//            }
//        }


//        // TODO temporary
//        if (event.phase == TickEvent.Phase.END) {
//            DebugPathVisualisation.worldTick(event.world);
//        }


        if (event.phase == TickEvent.Phase.END) {
            NavDataOnWorldTick.onTick(world);
        }


        tickTimers(world, dimension);


//        long worldAge = event.world.getTotalWorldTime();


        // Features
        if (CommonConfig.enableFeaturesModule) {
            processFeatures(world, dimension);
        }


        // Raids
        if (CommonConfig.enableRaidsModule) {
            processRaids(world, dimension);
        }


        // Lord ability "Sapper"
        if (CommonConfig.enableLordsModule) {
            processLords(world, dimension);
        }

    }

    private void tickTimers(final World world, final short dimension) {
        timerDimensions++;
//        timerSRP++;
//        if ((timerDimensions / 2) >= shift || timerSRP > 0) {
        if (timerDimensions >= shift || timerSRP > 0) {
            timerSRP++;
        }

        // Time spent in dimensions
//        if ((timerDimensions / 2) >= intervalDimensionTimeTracker) {
        if (timerDimensions >= intervalDimensionTimeTracker) {
//            System.out.println((timerDimensions / 2));
//            System.out.println(timerDimensions);

            for (EntityPlayerMP player : world.getMinecraftServer().getPlayerList().getPlayers()) {
//                updatePlayerTime(player, (short)(timerDimensions / 2));
                updatePlayerTime(player, timerDimensions);
            }

            timerDimensions = 0;
        }

        // Evolution phase tracker (SRParasites)
//        if ((timerSRP / 2) >= intervalEvolutionPhase) {
        if (timerSRP >= intervalEvolutionPhase) {
            if (BacchanalianMobs.srParasitesIntegration) {

//                short dimensionId = (short) world.provider.getDimension();

                byte curPhase = SRPSaveData.get(world).getEvolutionPhase(dimension);

                if (dimensionPhases.containsKey(dimension)) {
                    byte previousPhase = dimensionPhases.get(dimension);
                    if (curPhase != previousPhase) {
                        onPhaseChange(world, dimension, previousPhase, curPhase);
                    }
                }

                dimensionPhases.put(dimension, curPhase);
            }

            timerSRP = 0;
        }
    }

    private void processFeatures(final World world, final short dimension) {
        if (!contusionTimer.isEmpty()) {
            final List<EntityKey> toRemove = new ArrayList<>(); // ConcurrentModificationException

            for (EntityKey key : contusionTimer.keySet()) {
                final EntityLiving entity = EntityKey.getEntityLivingFromKey(key, world.getMinecraftServer());
                if (entity == null) {
                    continue;
                }

                contusionTimer.replace(key, contusionTimer.get(key) - 1);
                if (contusionTimer.get(key) <= 0) {

                    entity.setAttackTarget(null);
//                        contusionTimer.remove(entity);
                    toRemove.add(key);
                }
            }

            for (final EntityKey key : toRemove) {
                contusionTimer.remove(key);
            }
        }
    }

    private void processRaids(final World world, final short dimension) {
//        // TODO 'phase start'???
//        if (CommonConfig.enableRaidsModule) {
//
//            raidSchedulerTickForWorld(world, dimension);
//
//        }

        // TODO 'phase start'???
        raidSchedulerTickForWorld(world, dimension);
    }

    private void processLords(final World world, final short dimension) {
        if (sapperTNTsInDimensions.containsKey(dimension)) {
            if (!sapperTNTsInDimensions.get(dimension).isEmpty()) {

                byte activationDistance = 3;
                try {
                    // TODO сохранить в память вместо того чтобы читать json каждый раз!
                    activationDistance = LordsConfigHandler_NEW.HANDLER.getConfigData()
                            .get("Abilities").getAsJsonObject().get("sapper").getAsJsonObject().get("Activation radius").getAsByte();
                } catch (Exception e) {
                    // TODO source of spam
//                    e.printStackTrace();
                    // TODO remove debug
//                    System.out.println(configData);
//                    System.out.println(configData.get("Abilities"));
//                    System.out.println(configData.get("Abilities").getAsJsonObject().get("sapper"));
//                    System.out.println(configData.get("Abilities").getAsJsonObject().get("sapper").getAsJsonObject().get("Activation radius").getAsByte());
//                    Crash.crashGame();
                }

                if (!world.playerEntities.isEmpty()) {
                    EntityPlayer player = world.playerEntities.get(playerIndex);
                    Iterator<BlockPos> iterator = sapperTNTsInDimensions.get(dimension).iterator();
//                        for (BlockPos pos : sapperTNTsInDimensions.get(dimension)) {
                    while (iterator.hasNext()) {
                        BlockPos pos = iterator.next();

                        if (Math.abs(player.posX - pos.getX()) <= activationDistance
                                && Math.abs(player.posY - pos.getY()) <= activationDistance
                                && Math.abs(player.posZ - pos.getZ()) <= activationDistance) {

                            List<EntityTNTNonDestructive> nearbyTNTs = world.getEntitiesWithinAABB(EntityTNTNonDestructive.class, new AxisAlignedBB(
                                    pos.getX() - 1, pos.getY() - 1, pos.getZ() - 1,
                                    pos.getX() + 1, pos.getX() + 1, pos.getZ() + 1
                            ));
                            if (!nearbyTNTs.isEmpty()) {

                                EntityTNTNonDestructive tnt = nearbyTNTs.get(0);
                                tnt.setFuse(10);
                                tnt.world.playEvent(null, 1010, new BlockPos(tnt), 0); // Звук зажигания

//                                    sapperTNTsInDimensions.get(dimension).remove(pos);
                                iterator.remove();

                            }

                        }
                    }
                    if (world.getMinecraftServer() != null) {
                        if (playerIndex + 1 < world.getMinecraftServer().getPlayerList().getCurrentPlayerCount()) {
                            playerIndex++;
                        }
                    }
                }

            }
        }
    }



    @SubscribeEvent
    public void processWaitingSnapshot(TickEvent.WorldTickEvent event) {
        if (invalidEvent(event)) {
            return;
        }
        if (event.phase != TickEvent.Phase.END) {
            return;
        }

        /*
          Получить снимки для ожидающих чанков в текущем измерении.
          (Сразу после загрузки мира, будет много ожидающих чанков.
          Нужно загружать их постепенно, а не все сразу - чтобы избежать бутылочного горлышка.)

          Если функция ожидающих чанков отключена (как сейчас - 07.09.2025),
          то этот вызов просто ничего не делает, хоть и выглядит сложным и запутанным.
         */
        WorldLoadEventHandler.processWaitingChunks(
                event.world.provider.getDimension(),
                WorldLoadEventHandler.getWorldImitation(event.world)
        );

        /*
        Обновить уже кэшированные чанки, нуждающиеся в обновлении во время текущего тика
         */
        WorldLoadEventHandler.getWorldImitation(event.world).updateCachedChunks();

        /*
        Обновить метаданные мира: время, счётчики, числа для погоды
         */
        if (event.world.getTotalWorldTime() % 20 == 0) {
            WorldLoadEventHandler.getWorldImitation(event.world).updateWorldInfo(event.world);
        }
    }


    private static boolean invalidEvent(TickEvent.WorldTickEvent event) {
        if (event.world.isRemote) {
            return true;
        }
        if (!(event.world instanceof WorldServer)) {
            return true;
        }

        return false;
    }

//    private static boolean isPlayerNotified(EntityPlayerMP player) {
//        if (!alreadyNotified.containsKey(player)) {
//            return false;
//        }
//        return alreadyNotified.get(player);
//    }
}
