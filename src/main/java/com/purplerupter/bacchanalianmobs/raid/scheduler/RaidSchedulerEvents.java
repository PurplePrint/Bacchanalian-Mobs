package com.purplerupter.bacchanalianmobs.raid.scheduler;

import com.purplerupter.bacchanalianmobs.raid.scheduler.utils.RaidPlayerList;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.PlayerEvent;

import static com.purplerupter.bacchanalianmobs.aaalib.util.nbt.PlayerTag.getPersistent;
import static com.purplerupter.bacchanalianmobs.raid.scheduler.RaidScheduler.ACTIVE_RAID_TAG;
import static com.purplerupter.bacchanalianmobs.raid.scheduler.RaidScheduler.playersWithRaid;
import static com.purplerupter.bacchanalianmobs.raid.scheduler.RaidSchedulerConfig.raidReadyDimensions;
import static com.purplerupter.bacchanalianmobs.raid.scheduler.tick.PlayerTick.TIME_SPENT_IN_UNSUITABLE_DIMENSION_NBT_TAG_NAME;
import static com.purplerupter.bacchanalianmobs.raid.scheduler.tick.PlayerTick.playerTickCheckDimension;

public class RaidSchedulerEvents {
    @SubscribeEvent(priority = EventPriority.LOW)
    public void onPlayerJoinWorld(PlayerEvent.PlayerLoggedInEvent event) {
        // TODO восстановить профиль рейда из NBT игрока
        if (!event.player.world.isRemote) {
//            if (!isDaysLeftBeforeRaidEntryForPlayer((EntityPlayerMP) event.player)) {
//                setDaysLeftBeforeRaidForPlayer((EntityPlayerMP) event.player, intervalBetweenRaids, true);
//            }
            if (event.player instanceof EntityPlayerMP) {
                EntityPlayerMP player = (EntityPlayerMP) event.player;

                short playerDimension = (short) player.dimension;
                NBTTagCompound persistentData = getPersistent(player);

                if (persistentData.hasKey(ACTIVE_RAID_TAG)) {
                    if (persistentData.getBoolean(ACTIVE_RAID_TAG)) {
                        playersWithRaid.add(new RaidPlayerList(player.getName(), playerDimension));
                    }
                }

                if (raidReadyDimensions.contains(playerDimension)) {
                    if (persistentData.hasKey(TIME_SPENT_IN_UNSUITABLE_DIMENSION_NBT_TAG_NAME)) {
                        persistentData.setInteger(TIME_SPENT_IN_UNSUITABLE_DIMENSION_NBT_TAG_NAME, 0);
                    }
                }

            }
        }
    }

    @SubscribeEvent
    public void entityTick(LivingEvent.LivingUpdateEvent event) {
        if (event.getEntity() instanceof EntityPlayer) {
            if (event.getEntity().world.getTotalWorldTime() % 20 == 0) {
                if (event.getEntity().world.isRemote) return;
                playerTickCheckDimension((EntityPlayer) event.getEntity());
            }
        }
    }
}