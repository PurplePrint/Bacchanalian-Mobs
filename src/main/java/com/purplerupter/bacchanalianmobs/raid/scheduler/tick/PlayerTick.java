package com.purplerupter.bacchanalianmobs.raid.scheduler.tick;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.play.server.SPacketChangeGameState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentTranslation;

import static com.purplerupter.bacchanalianmobs.BacchanalianMobs.debug;
import static com.purplerupter.bacchanalianmobs.aaalib.util.nbt.PlayerTag.getPersistent;
import static com.purplerupter.bacchanalianmobs.raid.RaidMain.RAID_STRING;
import static com.purplerupter.bacchanalianmobs.raid.scheduler.RaidScheduler.playersWithRaidNextNight;
import static com.purplerupter.bacchanalianmobs.raid.scheduler.RaidSchedulerConfig.raidReadyDimensions;
import static com.purplerupter.bacchanalianmobs.raid.scheduler.RaidSchedulerConfig.secondsBeforeTeleport;
import static com.purplerupter.bacchanalianmobs.raid.scheduler.tick.RaidSchedulerTick.globalActiveRaid;

public class PlayerTick {
    public static final String TIME_SPENT_IN_UNSUITABLE_DIMENSION_NBT_TAG_NAME = RAID_STRING + "TimeSpentInUnsuitableDimension";
    private static int timer = 0;
    private static NBTTagCompound persistentData = null;

    public static void playerTickCheckDimension(EntityPlayer player) {
        if (!playersWithRaidNextNight.contains(player.getName())) {
            return;
        }

        short playerDimension = (short) player.dimension;
        if (!raidReadyDimensions.contains(playerDimension)) {
            if (globalActiveRaid) {
                timer++;
                if (persistentData == null) {
                    persistentData = getPersistent(player);
                }
                persistentData.setInteger(TIME_SPENT_IN_UNSUITABLE_DIMENSION_NBT_TAG_NAME, timer);

                if (timer >= secondsBeforeTeleport) {

                    // Teleport
                    if (player instanceof EntityPlayerMP) {
                        player = (EntityPlayer) player.changeDimension(0);
                        if (player != null) {

                            // Даже при использовании Better Player Respawn, актуальные координаты точки возрождения будут записываться в bedLocation
                            BlockPos spawnPos = player.getBedLocation(0);
                            if (spawnPos != null) {
                                spawnPos = EntityPlayer.getBedSpawnLocation(
                                        ((EntityPlayerMP) player).world, spawnPos, false);
                                if (spawnPos == null) {
                                    ((EntityPlayerMP) player).connection.sendPacket(new SPacketChangeGameState(0, 0.0F));
                                }
                            }
                            if (spawnPos == null) {
                                if (debug) { System.out.println("No bed location, use world spawn instead"); }
                                spawnPos = player.world.provider.getRandomizedSpawnPoint();
                            }

                            if (debug) { System.out.println("Spawnpoint to use: " + spawnPos); }
                            ((EntityPlayerMP) player).connection.setPlayerLocation(spawnPos.getX(), spawnPos.getY(), spawnPos.getZ(), player.rotationYaw, player.rotationPitch);
                            player.sendMessage(new TextComponentTranslation("forceTpToOverworldBecauseRaid"));

                        } else {
                            if (debug) { System.out.println("Player is null!!!"); }
                        }
                    } else {
                        if (debug) { System.out.println("Unable to teleport - player is not EntityPlayerMP!!!"); }
                    }

                }

            }
        } else {
            if (persistentData == null) {
                persistentData = player.getEntityData().getCompoundTag(EntityPlayer.PERSISTED_NBT_TAG);
            }
            persistentData.setInteger(TIME_SPENT_IN_UNSUITABLE_DIMENSION_NBT_TAG_NAME, 0);
        }
    }
}
