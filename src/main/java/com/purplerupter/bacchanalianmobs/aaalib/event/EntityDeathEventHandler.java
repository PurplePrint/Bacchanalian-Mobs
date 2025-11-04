package com.purplerupter.bacchanalianmobs.aaalib.event;

import com.purplerupter.bacchanalianmobs.aaalib.cache.data.entity.CachedEntityData;
import com.purplerupter.bacchanalianmobs.aaalib.cache.data.world.WorldImitation;
import net.minecraft.entity.EntityLivingBase;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import static com.purplerupter.bacchanalianmobs.aaalib.event.WorldLoadEventHandler.getWorldImitation;

public class EntityDeathEventHandler {
    @SubscribeEvent(priority = EventPriority.LOW)
    public void onLivingDeath(LivingDeathEvent event) {
        if (event.getEntityLiving() == null)
            return;
        if (event.getEntityLiving().world.isRemote)
            return;

        final EntityLivingBase entity = event.getEntityLiving();

        if (!entity.getEntityData().hasKey(CachedEntityData.LINK_TO_ENTITY_CACHE)) {
            return;
        }

        final WorldImitation worldImitation = getWorldImitation(entity);

        final CachedEntityData entityData = worldImitation.getCachedDataForEntity(entity);
        if (entityData == null) {
            return;
        }

        entityData.markDead(worldImitation);
    }
}