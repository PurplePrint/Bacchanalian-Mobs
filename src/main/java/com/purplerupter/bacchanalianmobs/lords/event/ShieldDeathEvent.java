package com.purplerupter.bacchanalianmobs.lords.event;

import com.purplerupter.bacchanalianmobs.BacchanalianMobs;
import com.purplerupter.bacchanalianmobs.aaalib.systems.conditions.NearbyPlayers_old;
import com.purplerupter.bacchanalianmobs.etc.utils.object.EntityKey;
import com.purplerupter.bacchanalianmobs.lords.LordsMain;
import com.purplerupter.bacchanalianmobs.lords.ability.AbilityShield;
import com.purplerupter.bacchanalianmobs.lords.ability.main.AbilityBase;
import com.purplerupter.bacchanalianmobs.lords.network.shield.DeleteEntityPackage;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class ShieldDeathEvent {
    @SubscribeEvent
    public void onShieldEntityDeath(LivingDeathEvent event) {
        if (event.getEntity().world.isRemote)
            return;
        if (!(event.getEntity() instanceof EntityLiving))
            return;
        if (!LordsMain.isLord( (EntityLiving) event.getEntity() ))
            return;

        for (final AbilityBase ability : LordEvents.abilitiesForLord.get( EntityKey.getKey(event.getEntity()) )) {
            if (ability instanceof AbilityShield) {
                DeleteEntityPackage deleteEntityPackage = new DeleteEntityPackage(event.getEntity().getEntityId());
                for (final EntityPlayerMP nearbyPlayer : NearbyPlayers_old.getNearbyPlayers(event.getEntity())) {
                    BacchanalianMobs.NETWORK.sendTo(deleteEntityPackage, nearbyPlayer);
                }
                break;
            }
        }
    }
}
