package com.purplerupter.bacchanalianmobs.raid.scheduler.tick;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import static com.purplerupter.bacchanalianmobs.raid.scheduler.RaidScheduler.startRaidNextNight;
import static com.purplerupter.bacchanalianmobs.raid.scheduler.utils.Notify.notifyPlayerThatAnchorsSafeTimeExpired;
import static com.purplerupter.bacchanalianmobs.raid.scheduler.utils.SpawnAreaUtils.renderDistanceForPlayer;

public class TravelersAnchorSafeTimeTicking {
    public static final String TRAVELERS_ANCHOR_SAFE_TIME_LEFT_NBT_TAG_NAME = "TravelersAnchor_SafeTimeLeft";
    private static final Map<EntityPlayer, BlockPos> playersWithSafeTimeInAnchorArea = new HashMap<>();

    public static void addPlayerToSafeTimeInAnchorArea(EntityPlayer player, BlockPos anchorPos) {
        playersWithSafeTimeInAnchorArea.put(player, anchorPos);
    }

    public static void removePlayerFromSafeTimeInAnchorArea(EntityPlayer player) {
        playersWithSafeTimeInAnchorArea.remove(player);
    }

    public static Set<EntityPlayer> getPlayersWithSafeTimeInAnchorArea() {
        return playersWithSafeTimeInAnchorArea.keySet();
    }

    byte timer = 0;
    @SubscribeEvent
    public void tickServer(TickEvent.ServerTickEvent event) {
        if (timer++ % 20 >= 1) {

            for (EntityPlayer player : playersWithSafeTimeInAnchorArea.keySet()) {
                int timeLeft = getTimeLeft(player);
                timeLeft -= timer;
                if (timeLeft <= 0) {
                    changeTimeLeft(player, 0);
                    removePlayerFromSafeTimeInAnchorArea(player);
                    safeTimeIsOver(player);
                } else {
                    changeTimeLeft(player, timeLeft);
                }
                timer = 0;
            }

        }
    }

    private static int getTimeLeft(EntityPlayer player) {
        return player.getEntityData().getCompoundTag(EntityPlayer.PERSISTED_NBT_TAG).getInteger(TRAVELERS_ANCHOR_SAFE_TIME_LEFT_NBT_TAG_NAME);
    }

    private static void changeTimeLeft(EntityPlayer player, int newValue) {
        player.getEntityData().getCompoundTag(EntityPlayer.PERSISTED_NBT_TAG).setInteger(TRAVELERS_ANCHOR_SAFE_TIME_LEFT_NBT_TAG_NAME, newValue);
    }

    private static void safeTimeIsOver(EntityPlayer player) {
        BlockPos playerSpawnPos = playersWithSafeTimeInAnchorArea.get(player);
        short playerDimension = (short) player.dimension;
        if ( (Math.abs(playerSpawnPos.getX() - player.posX) <= renderDistanceForPlayer(playerDimension))
                && (Math.abs(playerSpawnPos.getZ() - player.posZ) <= renderDistanceForPlayer(playerDimension)) ) {
            // if player still stay in the area
            notifyPlayerThatAnchorsSafeTimeExpired(player);
            startRaidNextNight(player);

        }
        else {
            // if player leave the area
            // do nothing
        }
    }
}
