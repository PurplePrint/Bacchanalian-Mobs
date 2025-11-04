package com.purplerupter.bacchanalianmobs.etc.events.player;

import com.purplerupter.bacchanalianmobs.etc.CommonConfig;
import com.purplerupter.bacchanalianmobs.sight.XRayFromPlayer;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.PlayerEvent;

import static com.purplerupter.bacchanalianmobs.aaalib.util.nbt.PlayerTag.getPersistent;
import static com.purplerupter.bacchanalianmobs.lords.spawn.LordSpawnEvent.*;

public class PlayerEvents {
    @SubscribeEvent
    public void playerDeath(LivingDeathEvent event) {
        if (event.getEntity() != null && !event.getEntity().world.isRemote && (event.getEntity() instanceof EntityPlayer)) {

            EntityPlayer player = (EntityPlayer) event.getEntity();
            NBTTagCompound playerNBT = getPersistent(player);

            if (CommonConfig.enableLordsModule) {
                resetLordSpawnSpecificData(playerNBT);
                clearBanCauseTooFarTag(playerNBT);
            }

            if (CommonConfig.enableSightModule) {
                XRayFromPlayer.removePlayerBeaconAfterDeath(player);
            }

        }
    }

    @SubscribeEvent
    public void playerRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.player != null && !event.player.world.isRemote) {

            EntityPlayer player = event.player;
            NBTTagCompound playerNBT = getPersistent(player);

            if (CommonConfig.enableLordsModule) {
                // Не знаю, нужно это здесь или нет... Но лучше перебдеть, чем недобдеть
                PlayerJoinWorld.syncNBTWithCache(player);

                resetLordSpawnSpecificData(playerNBT);
                clearBanCauseTooFarTag(playerNBT);
            }

        }
    }

    @SubscribeEvent
    public void changeDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.player != null && !event.player.world.isRemote) {

            EntityPlayer player = event.player;
            NBTTagCompound playerNBT = getPersistent(player);

            if (CommonConfig.enableLordsModule) {
                resetLordSpawnSpecificData(playerNBT);
            }

        }
    }

    public static void resetLordSpawnSpecificData(NBTTagCompound playerNBT) {
        NBTTagCompound lordCompressionTag = new NBTTagCompound();
        playerNBT.setTag(LORD_COMPRESSION_NBT_TAG, lordCompressionTag);
        NBTTagCompound preferredDistancesLordTag = new NBTTagCompound();
        playerNBT.setTag(PREFERRED_DISTANCES_LORD_NBT_TAG, preferredDistancesLordTag);
    }

    public static void clearBanCauseTooFarTag(NBTTagCompound playerNBT) {
        if (playerNBT.hasKey(NEXT_MOB_WILL_BE_LORD_TAG)) {
            NBTTagCompound tag = playerNBT.getCompoundTag(NEXT_MOB_WILL_BE_LORD_TAG);
            for (String key : tag.getKeySet()) {
                tag.removeTag(key);
            }
        }
    }
}
