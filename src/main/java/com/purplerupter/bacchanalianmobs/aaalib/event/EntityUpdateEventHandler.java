package com.purplerupter.bacchanalianmobs.aaalib.event;

import com.purplerupter.bacchanalianmobs.aaalib.cache.data.entity.CachedEntityData;
import com.purplerupter.bacchanalianmobs.aaalib.cache.data.entity.CachedEntityLivingBaseData;
import com.purplerupter.bacchanalianmobs.aaalib.cache.data.entity.CachedEntityLivingData;
import com.purplerupter.bacchanalianmobs.aaalib.cache.data.world.WorldImitation;
import com.purplerupter.bacchanalianmobs.aaalib.provider.entity.EntityLivingDataProvider;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import static com.purplerupter.bacchanalianmobs.aaalib.event.WorldLoadEventHandler.getWorldImitation;

public class EntityUpdateEventHandler {

//    public static final int ENTITY_UPDATE_INTERVAL_DEFAULT = 80;
//    public static final int ENTITY_UPDATE_INTERVAL_DEFAULT = 2; // TODO
    public static final int ENTITY_UPDATE_INTERVAL_DEFAULT = 1; // TODO
    public static final int INTERVAL_RANDOM_SHIFT = 20;

    // Обновление кэша сущностей для кэша чанков.
    // Это лучшее решение, чем обновлять CachedEntityBaseData при обновлении кэша чанков.
    @SubscribeEvent(priority = EventPriority.LOW)
    public void onLivingUpdate(LivingEvent.LivingUpdateEvent event) {
        if (event.getEntityLiving() == null)
            return;
        if (event.getEntityLiving().getEntityWorld().isRemote)
            return;
        if (!event.getEntityLiving().isEntityAlive())
            return;

        if (event.getEntityLiving().getEntityWorld().getTotalWorldTime() % ENTITY_UPDATE_INTERVAL_DEFAULT != 0)
            return;

        final EntityLivingBase entityLivingBase = event.getEntityLiving();

        if (!entityLivingBase.getEntityData().hasKey(CachedEntityData.LINK_TO_ENTITY_CACHE)) {
//            System.out.println("No link tag!"); // TODO remove debug
            return;
        }

        final WorldImitation worldImitation = getWorldImitation(entityLivingBase);
//        final CachedEntityBaseData entityCachedData = entityCachedWorld.getEntityByID(entityLivingBase.getEntityId()); // из NBT!
        final CachedEntityData entityData = worldImitation.getCachedDataForEntity(entityLivingBase);

        if (entityData == null) {
            // TODO срабатывает сразу после повторной загрузки мира
//            System.err.println("Unexpected error: cached entityLivingBase data is null! Entity: " + entityLivingBase);
//            if (CommonConfig.debugCrashGame) {
//                Crash.crashGame();
//            }
            return;
        }

        if (entityLivingBase.world.getTotalWorldTime() % 5 == 0) {
            entityData.updateImportantData(entityLivingBase.onGround, entityLivingBase.isInWater());
        }

        final CachedEntityLivingBaseData entityLivingBaseData;
        if (entityData.isEntitySuitable(entityLivingBase)) {
            entityLivingBaseData = (CachedEntityLivingBaseData) entityData;

        } else {
            return;
        }

        // TODO другие изменения у моба

        if (entityLivingBaseData.healthChanged(entityLivingBase)) {
            entityLivingBaseData.updateHealth(entityLivingBase.getHealth());
        }

        if (entityLivingBaseData.positionChanged(entityLivingBase)) {
            // Позиция моба поменялась. Нужно обновить данные внутри кэша этой сущности,
            // и так же обновить привязку кэша сущности к кэшу чанков.

//            final int oldX = entityData.position.getX();
//            final int oldZ = entityData.position.getZ();
            final int oldX = entityLivingBaseData.getPosX();
            final int oldZ = entityLivingBaseData.getPosZ();

            entityLivingBaseData.updatePosition(entityLivingBase.posX, entityLivingBase.posY, entityLivingBase.posZ);
            worldImitation.updateEntityCacheForChunks(entityLivingBaseData, oldX, oldZ);
        }

        if (entityLivingBaseData instanceof CachedEntityLivingData && entityLivingBase instanceof EntityLiving) {
            ((CachedEntityLivingData) entityLivingBaseData).updateAttackTarget(
                    ((EntityLiving) entityLivingBase).getAttackTarget()
            );
        }
    }
}