package com.purplerupter.bacchanalianmobs.etc.utils;

import com.purplerupter.bacchanalianmobs.aaalib.cache.data.entity.CachedPlayerData;
import com.purplerupter.bacchanalianmobs.aaalib.provider.entity.EntityPlayerDataProvider;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.nbt.NBTTagCompound;

import java.util.HashMap;
import java.util.Map;

import static com.purplerupter.bacchanalianmobs.BacchanalianMobs.debug;
import static com.purplerupter.bacchanalianmobs.aaalib.util.nbt.PlayerTag.getPersistent;

public class DimensionTimeTracker {

    public static final String TIME_SPENT_TAG = "TimeSpentInDimensions";
    public static final String LAST_ENTERED_TAG = "LastEnteredDimensions";

    public static void updatePlayerTime(EntityPlayerMP player, short amount) {
        NBTTagCompound persistentData = getOrCreatePersistentData(player);
        Map<Short, Long> timeSpent = getTimeSpentMap(persistentData);
        short dimension = (short) player.dimension;

//        System.out.println("The amount is: " + amount);
        timeSpent.put(dimension, timeSpent.getOrDefault(dimension, 0L) + amount);

        persistentData.setTag(TIME_SPENT_TAG, serializeMap(timeSpent));
    }

    public static void updateTimeSpent(EntityPlayer player) {
        updateTimeSpent(player, (short)player.dimension);
    }

    public static void updateTimeSpent(EntityPlayer player, short dimensionId) {
        NBTTagCompound persistentData = getPersistent(player);
        Map<Short, Long> timeSpent = getTimeSpentMap(persistentData);
        Map<Short, Long> lastEntered = getLastEnteredMap(persistentData);

        long currentTime = player.world.getTotalWorldTime();

        if (lastEntered.containsKey(dimensionId)) {
            long timeInDimension = currentTime - lastEntered.get(dimensionId);
            timeSpent.put(dimensionId, timeSpent.getOrDefault(dimensionId, 0L) + timeInDimension);
        }

        persistentData.setTag(TIME_SPENT_TAG, serializeMap(timeSpent));
    }

    private static NBTTagCompound getOrCreatePersistentData(EntityPlayerMP player) {
        NBTTagCompound playerData = player.getEntityData();
        if (!playerData.hasKey(EntityPlayerMP.PERSISTED_NBT_TAG)) {
            NBTTagCompound persistentData = new NBTTagCompound();
            playerData.setTag(EntityPlayerMP.PERSISTED_NBT_TAG, persistentData);
            return persistentData;
        } else {
            return playerData.getCompoundTag(EntityPlayerMP.PERSISTED_NBT_TAG);
        }
    }

    private static Map<Short, Long> getTimeSpentMap(NBTTagCompound persistentData) {
        Map<Short, Long> timeSpent = new HashMap<>();
        if (persistentData.hasKey(TIME_SPENT_TAG)) {
            NBTTagCompound timeSpentTag = persistentData.getCompoundTag(TIME_SPENT_TAG);
            for (String key : timeSpentTag.getKeySet()) {
                short dimensionId = Short.parseShort(key);
                long time = timeSpentTag.getLong(key);
                timeSpent.put(dimensionId, time);
            }
        }
        return timeSpent;
    }

    private static Map<Short, Long> getLastEnteredMap(NBTTagCompound persistentData) {
        Map<Short, Long> lastEntered = new HashMap<>();
        if (persistentData.hasKey(LAST_ENTERED_TAG)) {
            NBTTagCompound lastEnteredTag = persistentData.getCompoundTag(LAST_ENTERED_TAG);
            for (String key : lastEnteredTag.getKeySet()) {
                short dimensionId = Short.parseShort(key);
                long time = lastEnteredTag.getLong(key);
                lastEntered.put(dimensionId, time);
            }
        }
        return lastEntered;
    }

    private static NBTTagCompound serializeMap(Map<Short, Long> map) {
        NBTTagCompound tag = new NBTTagCompound();
        for (Map.Entry<Short, Long> entry : map.entrySet()) {
            tag.setLong(entry.getKey().toString(), entry.getValue());
        }
        return tag;
    }

    @Deprecated
    public static long getTimeInDimension(final EntityPlayer player) {
        short playerDimension = (short) player.dimension;
        NBTTagCompound persistentData = getPersistent(player);
        updateTimeSpent(player);
//        NBTTagCompound timeSpentTag = persistentData.getCompoundTag(TIME_SPENT_TAG);

//        return getTimeInDimension(player.getName(), timeSpentTag, playerDimension);
        return getTimeInDimension(player.getName(), EntityPlayerDataProvider.getProvider(player), playerDimension);
    }

    @Deprecated
    public static long getTimeInDimension(final CachedPlayerData playerData) {
        final int playerDimension = playerData.dimensionID;
//        final NBTTagCompound timeSpentTag = playerData.getPersistentNBT().getCompoundTag(TIME_SPENT_TAG);

//        return getTimeInDimension(playerData.name, timeSpentTag, playerDimension);
        return getTimeInDimension(playerData.name, playerData, playerDimension);
    }

    public static long getTimeInDimension(final EntityPlayerDataProvider playerData) {
        final int playerDimension = playerData.getDimensionID();
//        final NBTTagCompound timeSpentTag = playerData.getPersistentNBT().getCompoundTag(TIME_SPENT_TAG);

//        return getTimeInDimension(playerData.getCustomName(), timeSpentTag, playerDimension);
        return getTimeInDimension(playerData.getCustomName(), playerData, playerDimension);
    }

//    public static long getTimeInDimension(final String playerName, final NBTTagCompound timeSpentTag, final int playerDimension) {
    public static long getTimeInDimension(final String playerName, final EntityPlayerDataProvider playerData, final int playerDimension) {
        long dimensionTimeAmount = 0;

//        for (String key : timeSpentTag.getKeySet()) {
        for (final String key : playerData.readFromPersistentNBT(nbt -> nbt.getCompoundTag(TIME_SPENT_TAG).getKeySet())) {
//            if (debug) { System.out.println("The key is: " + key + " // The value is: " + timeSpentTag.getLong(key)); }
//            if (debug) { System.out.println("The player " + player + " // " + player.getName() + " is in dimension: " + playerDimension); }
            short dimId = Short.parseShort(key);
            if (dimId == playerDimension) {
                if (debug) { System.out.println("The player's dimension equals to a one of dimensions from NBT!"); }
//                dimensionTimeAmount = timeSpentTag.getLong(key);
                dimensionTimeAmount = playerData.readFromPersistentNBT(nbt -> nbt.getCompoundTag(TIME_SPENT_TAG).getLong(key));
                if (debug) { System.out.println("The player " + playerName + " spent " + dimensionTimeAmount + " ticks in dimension " + dimId); }
//                if (debug) { System.out.println("This player spent " + dimensionTimeAmount + " ticks in dimension " + dimId); }
            }
            if (debug) { System.out.println("The 'for' block of code is end"); }
        }

        return dimensionTimeAmount;
    }
}
