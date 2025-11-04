package com.purplerupter.bacchanalianmobs.etc.events;

import com.purplerupter.bacchanalianmobs.BacchanalianMobs;
import com.purplerupter.bacchanalianmobs.aaalib.provider.entity.EntityDataProvider;
import com.purplerupter.bacchanalianmobs.etc.CommonConfig;
import com.purplerupter.bacchanalianmobs.etc.utils.object.EntityKey;
import com.purplerupter.bacchanalianmobs.pathfinding.newattempt.PurpleNavigateGround;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.pathfinding.PathNavigate;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import static com.purplerupter.bacchanalianmobs.lords.LordsMain.*;

public class LivingUpdate {

    private static int navigatorCacheCleaningInterval = Integer.MIN_VALUE;

    private static int noDamageTimeBeforeRegen = 15;

//    private static final Int2ObjectOpenHashMap<Long2LongOpenHashMap> ENTITY_MOVEMENT_HISTORY = new Int2ObjectOpenHashMap<>();
    private static final Int2ObjectOpenHashMap<Long2IntOpenHashMap> ENTITY_POS_X = new Int2ObjectOpenHashMap<>();
    private static final Int2ObjectOpenHashMap<Long2IntOpenHashMap> ENTITY_POS_Y = new Int2ObjectOpenHashMap<>();
    private static final Int2ObjectOpenHashMap<Long2IntOpenHashMap> ENTITY_POS_Z = new Int2ObjectOpenHashMap<>();

    private static final int ENTITY_MOVEMENT_CHECK_INTERVAL_DEFAULT = 40; // in ticks
    private static int entityMovementCheckInterval = Integer.MIN_VALUE;

//    private static final int ENTITY_MOVEMENT_UPDATE_THRESHOLD_XZ = 200; // в блоках по осям X или Z
//    private static final int ENTITY_MOVEMENT_UPDATE_THRESHOLD_Y = 100; // в блоках по оси Y
    private static final int ENTITY_MOVEMENT_UPDATE_THRESHOLD = 200; // в блоках по любой оси

    private void initEntityMovementHistory(final Entity entity) {
//        final long entityPositionNow = new BlockPos(entity);
//
//        final int dimensionID = entity.dimension;
//        if (!ENTITY_MOVEMENT_HISTORY.containsKey(dimensionID)) {
//            ENTITY_MOVEMENT_HISTORY.put(dimensionID, new Long2LongOpenHashMap());
//        }
//
//        final Long2LongOpenHashMap movementHistory = ENTITY_MOVEMENT_HISTORY.get(dimensionID);
//        final long entityTBUK = EntityDataProvider.getProvider(entity).getTBUK();
//        if (!movementHistory.containsKey(entityTBUK)) {
//            movementHistory.put(entityTBUK, );
//        }

        final EntityDataProvider provider = EntityDataProvider.getProvider(entity);
        final int dimensionID = provider.getDimensionID();
        final long entityTBUK = provider.getTBUK();

        final int posX = provider.getPosX();
        final int posY = provider.getPosY();
        final int posZ = provider.getPosZ();

        if (!ENTITY_POS_X.containsKey(dimensionID)) {
            // Здесь результаты для одной Map и для всех остальных будут одинаковыми
            ENTITY_POS_X.put(dimensionID, new Long2IntOpenHashMap());
            ENTITY_POS_Y.put(dimensionID, new Long2IntOpenHashMap());
            ENTITY_POS_Z.put(dimensionID, new Long2IntOpenHashMap());
        }

        if (!ENTITY_POS_X.get(dimensionID).containsKey(entityTBUK)) {
            // Здесь результаты для одной Map и для всех остальных будут одинаковыми
            ENTITY_POS_X.get(dimensionID).put(entityTBUK, posX);
            ENTITY_POS_Y.get(dimensionID).put(entityTBUK, posY);
            ENTITY_POS_Z.get(dimensionID).put(entityTBUK, posZ);
        }
    }

    @SubscribeEvent
    public void onLivingUpdate(LivingEvent.LivingUpdateEvent event) {
        if (event.getEntity().world.isRemote || event.getEntity() == null)
            return;

        final EntityLivingBase entityLivingBase = event.getEntityLiving();
        if (entityLivingBase == null || !(entityLivingBase instanceof EntityLiving)) {
            return;
        }

        cleanPathCacheForCustomNavigator((EntityLiving) entityLivingBase);

        updateXYZRelativePathCache((EntityLiving) entityLivingBase);

        // TODO move to the LordEvents class
        if (CommonConfig.enableLordsModule) {

            if (!event.getEntityLiving().getEntityData().hasKey(LORD_DATA_NBT_TAG)) // TODO эта операция занимает низкие позиции в профилировщике Flare, но мне кажется, даже это излишне
                return;

            long currentTime = event.getEntity().world.getTotalWorldTime();
            for (EntityKey mob : LORDS_WITH_REGENERATION.keySet()) {
                EntityKey key = EntityKey.getKey(event.getEntity());
                if (!LORD_LAST_TIMESTAMP_DAMAGE_TOOK.containsKey(key))
                    return;
                if (LORD_LAST_TIMESTAMP_DAMAGE_TOOK.get(key)
                        - currentTime >= noDamageTimeBeforeRegen
                        && event.getEntity().world.getTotalWorldTime() % 20 == 0) {

                    float restoreAmount = event.getEntityLiving().getMaxHealth() / 100F * LORDS_WITH_REGENERATION.get(mob);
                    event.getEntityLiving().heal(
                            Math.min(
                                    restoreAmount,
                                    event.getEntityLiving().getMaxHealth() - event.getEntityLiving().getHealth())
                    );
                }
            }
        }
    }

//    private static final int CLEAN_PATH_CACHE_INTERVAL = 1200; // 1200 тиков = 60 секунд
    private static final int CLEAN_PATH_CACHE_INTERVAL = 800; // 800 тиков = 40 секунд
    private static final int CLEAN_PATH_CACHE_RANDOM_SHIFT = 400;

    private static int getInterval(final int defaultValue, final int randomShift) {
        return defaultValue + BacchanalianMobs.random.nextInt(randomShift);
    }

    public static void cleanPathCacheForCustomNavigator(final EntityLiving entityLiving) {
        if (navigatorCacheCleaningInterval == Integer.MIN_VALUE) {
            navigatorCacheCleaningInterval = getInterval(CLEAN_PATH_CACHE_INTERVAL, CLEAN_PATH_CACHE_RANDOM_SHIFT);
        }

        if (entityLiving.ticksExisted % navigatorCacheCleaningInterval != 0) {
            return;
        }
        navigatorCacheCleaningInterval = getInterval(CLEAN_PATH_CACHE_INTERVAL, CLEAN_PATH_CACHE_RANDOM_SHIFT);

//        System.out.println("Clean navigator's path cache!"); // TODO remove debug

        final PathNavigate navigator = entityLiving.getNavigator();
        if (navigator instanceof PurpleNavigateGround) {
            final PurpleNavigateGround customNavigateGround = (PurpleNavigateGround) navigator;
            customNavigateGround.cleanOutdatedPathCache();
        }
    }

    public static void updateXYZRelativePathCache(final EntityLiving entityLiving) {
        if (entityMovementCheckInterval == Integer.MIN_VALUE) {
            entityMovementCheckInterval = getInterval(ENTITY_MOVEMENT_CHECK_INTERVAL_DEFAULT, ENTITY_MOVEMENT_CHECK_INTERVAL_DEFAULT);
        }

        if (entityLiving.ticksExisted % entityMovementCheckInterval != 0) {
            return;
        }
        entityMovementCheckInterval = getInterval(ENTITY_MOVEMENT_CHECK_INTERVAL_DEFAULT, ENTITY_MOVEMENT_CHECK_INTERVAL_DEFAULT);

        final PathNavigate navigator = entityLiving.getNavigator();
        if (navigator instanceof PurpleNavigateGround) {
            final PurpleNavigateGround customNavigateGround = (PurpleNavigateGround) navigator;
            customNavigateGround.updateXYZRelativePathCache();
        }
    }
}