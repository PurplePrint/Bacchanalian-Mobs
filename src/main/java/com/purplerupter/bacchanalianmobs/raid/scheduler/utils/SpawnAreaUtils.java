package com.purplerupter.bacchanalianmobs.raid.scheduler.utils;

import com.purplerupter.bacchanalianmobs.raid.scheduler.RaidSchedulerConfig;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.PlayerEvent;

import java.util.HashMap;
import java.util.Map;

import static com.purplerupter.bacchanalianmobs.BacchanalianMobs.debug;

import static com.purplerupter.bacchanalianmobs.aaalib.systems.conditions.utils.GetRenderDistance.getRenderDistance;

public class SpawnAreaUtils {
    public static int renderDistanceDefault = 12; // value like default settings
    private static final Map<Short, Integer> renderDistancesPerDim = new HashMap<>(); // TODO public access

    public static boolean isPlayerCloseEnoughToSpawnBlock(EntityPlayer player, BlockPos spawnPoint) {
        // vanilla bed
        return isPlayerCloseEnoughToSpawnBlock(player, spawnPoint, (byte) 109, false);
    }

    public static boolean isPlayerCloseEnoughToSpawnBlock(EntityPlayer player, BlockPos spawnPoint, byte mode, boolean returnMode) {
        short playerDimension = (short) player.dimension;
        int renderDistanceInBlocks = renderDistanceForPlayer(playerDimension);
        int areaSize = 0;

        if (renderDistanceInBlocks <= 0) {
            if (debug) { System.out.println("Error! Render distance is invalid (equals 0 or less). Fallback to the default value"
                    + " (" + renderDistanceDefault + " chunks)"); }
            renderDistanceInBlocks = renderDistanceDefault;
        }
        renderDistanceInBlocks *= 16;

        int minimumLimit;
        switch (mode) {
            case 1:
            case 109:
                // home point or vanilla bed
                areaSize = (int) (renderDistanceInBlocks * RaidSchedulerConfig.homeAreaRadiusMult) * (int) (returnMode ? RaidSchedulerConfig.returnHomeRadiusMult : 1);
                if (debug) { System.out.println("areaSize: " + areaSize); }
                if (areaSize < (returnMode ? RaidSchedulerConfig.returnHomeRadiusMinimum : RaidSchedulerConfig.homeAreaRadiusMinimum)) {
                    minimumLimit = (returnMode ? RaidSchedulerConfig.returnHomeRadiusMinimum : RaidSchedulerConfig.homeAreaRadiusMinimum);
                    if (debug) { System.out.println("areaSize is too small: " + areaSize + ". It will be grow up to the minimum limit: " + minimumLimit); }
                    areaSize = minimumLimit;
                }
                break;
            case 2:
                // traveler's anchor
                areaSize = (int) (renderDistanceInBlocks * RaidSchedulerConfig.travelersAnchorRadiusMult) * (int) (returnMode ? RaidSchedulerConfig.returnHomeRadiusMult : 1);
                if (debug) { System.out.println("areaSize: " + areaSize); }
                if (areaSize < (returnMode ? RaidSchedulerConfig.returnHomeRadiusMinimum : RaidSchedulerConfig.travelersAnchorRadiusMinimum)) {
                    minimumLimit = (returnMode ? RaidSchedulerConfig.returnHomeRadiusMinimum : RaidSchedulerConfig.travelersAnchorRadiusMinimum);
                    if (debug) { System.out.println("areaSize is too small: " + areaSize + ". It will be grow up to the minimum limit: " + minimumLimit); }
                    areaSize = minimumLimit;
                }
                break;
            case 3:
            default: // No spawn point? Use the world spawn.
                // world spawn
                areaSize = (int) (renderDistanceInBlocks * RaidSchedulerConfig.worldSpawnAreaRadiusMult) * (int) (returnMode ? RaidSchedulerConfig.returnHomeRadiusMult : 1);
                if (debug) { System.out.println("areaSize: " + areaSize); }
                if (areaSize < (returnMode ? RaidSchedulerConfig.returnHomeRadiusMinimum : RaidSchedulerConfig.worldSpawnAreaRadiusMin)) {
                    minimumLimit = (returnMode ? RaidSchedulerConfig.returnHomeRadiusMinimum : RaidSchedulerConfig.worldSpawnAreaRadiusMin);
                    if (debug) { System.out.println("areaSize is too small: " + areaSize + ". It will be grow up to the minimum limit: " + minimumLimit); }
                    areaSize = minimumLimit;
                }
                break;
//            default:
////                System.out.println("Error! Respawn mode is invalid value!");
//                break;
        }

        if (debug) { System.out.println("Render distance (in blocks) is: " + renderDistanceInBlocks + " // Area size is: " + areaSize); }

        if (Math.abs(player.posX - spawnPoint.getX()) <= areaSize) {
            if (Math.abs(player.posZ - spawnPoint.getZ()) <= areaSize) {
                if (debug) { System.out.println("return true"); }
                return true;
            }
        }

        if (debug) { System.out.println("return false"); }
        return false;
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public void onPlayerJoinWorld(PlayerEvent.PlayerLoggedInEvent event) {
        if (!event.player.world.isRemote) {
            short playerDim = (short) event.player.dimension;
            renderDistancesPerDim.put(playerDim,
                    getRenderDistance(event.player.getServer(), playerDim)
            );
        }
    }

    public static int renderDistanceForPlayer(short playerDimension) {
        return renderDistancesPerDim.get(playerDimension);
    }
}
