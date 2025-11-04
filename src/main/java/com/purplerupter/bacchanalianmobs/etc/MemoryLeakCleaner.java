package com.purplerupter.bacchanalianmobs.etc;

import com.purplerupter.bacchanalianmobs.etc.events.EntityJoin;
import com.purplerupter.bacchanalianmobs.etc.utils.object.EntityKey;
import com.purplerupter.bacchanalianmobs.etc.utils.object.EntityKeyLong;
import net.minecraft.entity.EntityLiving;
import net.minecraftforge.event.entity.living.LivingDeathEvent;

public class MemoryLeakCleaner {
    public static void cleanDataForDeadMob(final EntityLiving mob) {
        final EntityKey key = EntityKey.getKey(mob);
        final EntityKeyLong keyLong = EntityKeyLong.getKeyFromEntity(mob);

        EntityJoin.DEFAULT_DATA_FOR_MOBS.remove(key);
        EntityJoin.WAITING_MINIONS.remove(keyLong);
        EntityJoin.WAITING_HYDRA_CLONES.remove(keyLong);
    }

    public void garbageCleanerDeathEvent(final LivingDeathEvent event) {
        if (event.getEntity() == null || event.getEntity().world.isRemote) {
            return;
        }
        if (!(event.getEntity() instanceof EntityLiving)) {
            return;
        }

        cleanDataForDeadMob((EntityLiving) event.getEntity());
    }
}