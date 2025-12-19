package com.purplerupter.bacchanalianmobs.etc.events;

import com.purplerupter.bacchanalianmobs.etc.utils.object.EntityKey;
import com.purplerupter.bacchanalianmobs.etc.utils.object.EntityKeyLong;
import com.purplerupter.bacchanalianmobs.lords.ability.AbilityMinions;
import com.purplerupter.bacchanalianmobs.lords.spawn.LordSpawnEvent;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import static com.purplerupter.bacchanalianmobs.BacchanalianMobs.debug;

public class HandleLivingDeath {
    @SubscribeEvent(priority = EventPriority.HIGH)
    public void mobDeathHighest(LivingDeathEvent event) {
        if (event.getEntity().world.isRemote || event.getEntity() == null) {
            return;
        }

        // TODO remove debug
        if (debug) { System.out.println("It was: " + LordSpawnEvent.lordRuleForMobs); }

        LordSpawnEvent.lordRuleForMobs.remove(
                EntityKey.getKey(event.getEntity())
        );

        // TODO remove debug
        if (debug) { System.out.println("It is now: " + LordSpawnEvent.lordRuleForMobs); }
    }

    @SubscribeEvent
    public void mobDeath(LivingDeathEvent event) {
        if (event.getEntity().world.isRemote)
            return;

        if (event.getEntity() instanceof EntityPlayer)
            return;

        if (!(event.getEntity() instanceof EntityLiving))
            return;

        /**
         * Lords: 'Minions' ability
         */
        if (event.getEntity().getEntityData().hasKey(AbilityMinions.MINION_NBT_TAG)) {
            try {

                EntityKeyLong key = EntityKeyLong.getKeyFromString(
                        event.getEntity().getEntityData().getString(AbilityMinions.MINION_NBT_TAG)
                );
                Entity minionOwner = EntityKeyLong.getEntityFromKey(key, event.getEntity().getServer());
                if (minionOwner == null)
                    return;
                minionOwner.getEntityData().setShort(AbilityMinions.MINIONS_COUNT_NBT_TAG,
                        (short) (minionOwner.getEntityData().getShort(AbilityMinions.MINIONS_COUNT_NBT_TAG) - 1)
                );

            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
}
