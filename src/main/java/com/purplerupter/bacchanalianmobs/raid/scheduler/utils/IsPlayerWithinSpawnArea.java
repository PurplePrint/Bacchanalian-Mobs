package com.purplerupter.bacchanalianmobs.raid.scheduler.utils;

import com.purplerupter.bacchanalianmobs.BacchanalianMobs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.math.BlockPos;

import static com.purplerupter.bacchanalianmobs.BacchanalianMobs.debug;

import static com.purpleprint.betterplayerrespawn.BetterPlayerRespawn.SPAWN_CHOICE_NBT_TAG_NAME;
import static com.purpleprint.betterplayerrespawn.content.blocks.AbstractBetterBed.TAG_SPAWNPOINT;
import static com.purpleprint.betterplayerrespawn.content.blocks.AbstractBetterBed.TAG_TEMP_SPAWNPOINT;
import static com.purpleprint.betterplayerrespawn.utils.SpawnPosUtils.getBlockPosFromNBT;
//import static com.purplerupter.bacchanalianmobs.etc.events.player.HandlePlayerRespawn.trigger;
import static com.purplerupter.bacchanalianmobs.aaalib.util.nbt.PlayerTag.getPersistent;
import static com.purplerupter.bacchanalianmobs.raid.scheduler.RaidSchedulerConfig.*;
import static com.purplerupter.bacchanalianmobs.raid.scheduler.RaidSchedulerConfig.worldSpawnSuitableIfNothingElse;
import static com.purplerupter.bacchanalianmobs.raid.scheduler.tick.TravelersAnchorSafeTimeTicking.addPlayerToSafeTimeInAnchorArea;
import static com.purplerupter.bacchanalianmobs.raid.scheduler.utils.SpawnAreaUtils.isPlayerCloseEnoughToSpawnBlock;

public class IsPlayerWithinSpawnArea {
    public static boolean isPlayerWithinSpawnArea(EntityPlayer player) {
        return isPlayerWithinSpawnArea(player, false);
    }
    public static boolean isPlayerWithinSpawnArea(EntityPlayer player, boolean returnMode) {
        boolean triggerByCloseToArea = false;
        final NBTTagCompound persistentData = getPersistent(player);

        BlockPos playerSpawnPointPos = null;
        if (BacchanalianMobs.betterPlayerRespawnIntegration) {
            playerSpawnPointPos = getBlockPosFromNBT(persistentData, SPAWN_CHOICE_NBT_TAG_NAME);
            if (debug) { System.out.println("Player spawn point (with Better Player Respawn): " + playerSpawnPointPos); }

        } else {
            // vanilla bed
            try {
                playerSpawnPointPos = player.getBedLocation();
            } catch (Exception e) {
                e.printStackTrace();
                return false;
            }
            if (debug) { System.out.println("Player spawn point (vanilla): " + playerSpawnPointPos); }
        }

        boolean isCloseEnough = false;
//        if (!returnMode) {
//            if ((Math.abs(playerPos.getX() - playerSpawnPointPos.getX()) <= 16) && (Math.abs(playerPos.getY() - playerSpawnPointPos.getY()) <= 16)) {
//                isCloseEnough = true;
//            } else {
//                System.out.println("Error! Player too far from the spawnpoint after respawn!");
//            }
//        }

        // Проблема - если у игрока нет кровати, то playerSpawnPointPos будет null
        // TODO Возможно, существует более элегантное решение?
        if (playerSpawnPointPos == null) {
            playerSpawnPointPos = player.world.getSpawnPoint();
        }
        if (playerSpawnPointPos == null) {
            playerSpawnPointPos = new BlockPos(0, 70, 0);
        }

        if (BacchanalianMobs.betterPlayerRespawnIntegration) {

            byte respawnMode = 0;
            try {
                respawnMode = persistentData.getCompoundTag(SPAWN_CHOICE_NBT_TAG_NAME).getByte("mode");
            } catch (Exception e) {
//                e.printStackTrace();
            }
            if (debug) { System.out.println("Respawn mode is: " + respawnMode); }

            switch (respawnMode) {
                case 1:
                    // home point
                    if (isCloseEnough) {
                        triggerByCloseToArea = true;
                    } else if (isPlayerCloseEnoughToSpawnBlock(player, playerSpawnPointPos, respawnMode, returnMode)) {
                        triggerByCloseToArea = true;
                    }
                    break;
                case 2:
                    // traveler's anchor
                    if (isTravelersAnchorSuitable) {
                        if (travelersAnchorSafeTimeAfterRespawn <= 0) {
                            triggerByCloseToArea = true;
                        } else {
                            addPlayerToSafeTimeInAnchorArea(player, playerSpawnPointPos);
                        }
                    }
                    break;
                case 3:
                default: // No spawn point? Use the world spawn.
                    // world spawn
                    playerSpawnPointPos = player.world.getSpawnPoint();
                    if (debug) { System.out.println("Player spawn point is world spawn, and the coordinates is: " + playerSpawnPointPos); }
                    if (isWorldSpawnSuitable) {
                        if (worldSpawnSuitableIfNothingElse) {
                            if (!persistentData.hasKey(TAG_SPAWNPOINT) && !persistentData.hasKey(TAG_TEMP_SPAWNPOINT)) {
                                if (debug) { System.out.println("Player has no better bed or traveler's anchor."); }
//                                triggerByCloseToArea = true;
                                boolean a = isPlayerCloseEnoughToSpawnBlock(player, playerSpawnPointPos, respawnMode, returnMode);
                                if (debug) { System.out.println("Is player close enough to spawn block? " + a); }
                                return a;
                            }
                        } else {
//                            triggerByCloseToArea = true;
                            boolean a = isPlayerCloseEnoughToSpawnBlock(player, playerSpawnPointPos, respawnMode, returnMode);
                            if (debug) { System.out.println("Is player close enough to spawn block? " + a); }
                            return a;
                        }
                    }
                    break;
//                default:
//                    System.out.println("Invalid respawn mode from player's spawn point tag. It is: " + respawnMode);
//                    break;
            }
            if (debug) { System.out.println("triggerByCloseToArea is: " + triggerByCloseToArea); }

        }
        else {

            if (isCloseEnough) {
                triggerByCloseToArea = true;
            } else if (isPlayerCloseEnoughToSpawnBlock(player, playerSpawnPointPos)) {
                triggerByCloseToArea = true;
            }
        }

//        if (triggerByCloseToArea) {
//            trigger(player);
//        }
        return triggerByCloseToArea;
    }

//    private static boolean isCloseEnoughToWorldSpawn(EntityPlayerMP player, BlockPos worldSpawn) {
//
//    }
}
