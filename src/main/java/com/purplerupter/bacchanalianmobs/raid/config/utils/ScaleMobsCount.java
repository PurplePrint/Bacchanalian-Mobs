package com.purplerupter.bacchanalianmobs.raid.config.utils;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import com.purplerupter.bacchanalianmobs.aaalib.provider.entity.EntityPlayerDataProvider;
import com.purplerupter.bacchanalianmobs.dynamicdifficulty.DynamicDifficulty;
import com.purplerupter.bacchanalianmobs.etc.CommonConfig;
import com.purplerupter.bacchanalianmobs.etc.utils.DimensionTimeTracker;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;

import static com.purplerupter.bacchanalianmobs.BacchanalianMobs.debug;
import static com.purplerupter.bacchanalianmobs.raid.scheduler.tick.RaidSchedulerTick.TOTAL_RAID_COUNT_FOR_PLAYER;

public class ScaleMobsCount {

    public static float scaleMobsCount(float countRaw, EnumScaleMode mode, JsonObject config, EntityPlayer player, World world) {
        if (player == null) {
            return countRaw;
        }

        return scaleMobsCount(
                countRaw, mode, config,
//                PlayerTag.getPersistent(player),
                EntityPlayerDataProvider.getProvider(player),
                DimensionTimeTracker.getTimeInDimension(player),
                world
        );
    }

//    public static float scaleMobsCount(float countRaw, EnumScaleMode mode, JsonObject config, CachedPlayerData playerData, World world) {
    public static float scaleMobsCount(float countRaw, EnumScaleMode mode, JsonObject config, EntityPlayerDataProvider playerData, World world) {
        return scaleMobsCount(
                countRaw, mode, config,
//                playerData.persistent,
//                playerData.getPersistentNBT(),
                playerData,
                DimensionTimeTracker.getTimeInDimension(playerData),
                world
        );
    }

//    public static float scaleMobsCount(float countRaw, EnumScaleMode mode, JsonObject config, NBTTagCompound persistentData, long playerTime, World world) {
    public static float scaleMobsCount(
            float countRaw, final EnumScaleMode mode, final JsonObject config, final EntityPlayerDataProvider playerData, long playerTime, World world
    ) {

//        NBTTagCompound persistentData = player.getEntityData().getCompoundTag(EntityPlayer.PERSISTED_NBT_TAG);

//        player.sendMessage(new TextComponentString("Scale mode: " + mode));
//        switch (mode) {
//            case DIFFICULTY:
//                player.sendMessage(new TextComponentString("Difficulty!"));
//                break;
//            case TIME:
//                player.sendMessage(new TextComponentString("Time!"));
//                break;
//            default:
//                player.sendMessage(new TextComponentString("Huynya polnaya!"));
//                break;
//        }

        if (mode == EnumScaleMode.DIFFICULTY) {
            if (!CommonConfig.enableDifficultyModule) {
                return (int) countRaw;
            }

            float min = config.get("Min").getAsFloat();
            float max = config.get("Max").getAsFloat();
            float target = config.get("Target").getAsFloat();

//            double playerDifficulty = persistentData.getDouble(DynamicDifficulty.DIFFICULTY_POINTS_NBT_TAG);
            double playerDifficulty = playerData.readFromPersistentNBT(nbt -> nbt.getDouble(DynamicDifficulty.DIFFICULTY_POINTS_NBT_TAG));
//            player.sendMessage(new TextComponentString("Your difficulty: " + playerDifficulty));
            if (playerDifficulty >= min) {
                if (playerDifficulty > max) {
                    playerDifficulty = max;
                }
                if (debug) { System.out.println("Raw count was: " + countRaw); }
                countRaw *= (float) (playerDifficulty / target);
                if (debug) { System.out.println("Count now is: " + countRaw); }
            }
//            else { player.sendMessage(new TextComponentString("Difficulty is " + playerDifficulty + " and it's less than " + min)); }

            return countRaw;
        }

        if (mode == EnumScaleMode.TIME) {
            long min = config.get("Min").getAsLong();
//            long max = config.get("Max").getAsLong();
            long max = 0;
            JsonElement maxElement = config.get("Max");
            try {
                max = maxElement.getAsLong();
            } catch (NumberFormatException e) {
                try {
                    if (maxElement.getAsString().equals("x")) {
                        max = Long.MAX_VALUE;
                    }
                } catch (Exception exception) {

                }
            }
            long target = config.get("Target").getAsLong();

//            long playerTime = getTimeInDimension(player); // TODO передать измерение из world.provider???
            if (playerTime >= min) {
                if (playerTime > max) {
                    playerTime = max;
                }
                if (debug) { System.out.println("Raw count was: " + countRaw); }
                countRaw *= (float) (playerTime / target);
                if (debug) { System.out.println("Count now is: " + countRaw); }
            }

            return countRaw;
        }

        if (mode == EnumScaleMode.RAID_NUMBER) {
            int min = config.get("Min").getAsInt();
//            int max = config.get("Max").getAsInt();
            int max = 0;
            JsonPrimitive maxObject = config.get("Max").getAsJsonPrimitive();

            if (maxObject.isNumber()) {
                max = maxObject.getAsInt();

            } else if (maxObject.isString()) {
                if (maxObject.getAsString().equals("x")) {
                    max = Integer.MAX_VALUE;
                } else {
                    if (debug) { System.out.println("The 'Max' value is String, but it is not 'x' (i.e. Integer.MAX_VALUE). It is: " + maxObject); }
                }
            }

            int target = config.get("Target").getAsInt();

//            int playerRaidNumber = persistentData.getInteger(TOTAL_RAID_COUNT_FOR_PLAYER);
            int playerRaidNumber = playerData.readFromPersistentNBT(nbt -> nbt.getInteger(TOTAL_RAID_COUNT_FOR_PLAYER));
            if (playerRaidNumber >= min) {
                if (playerRaidNumber > max) {
                    playerRaidNumber = max;
                }
                countRaw *= (float) (playerRaidNumber / target);
            }

            return countRaw;
        }

        return countRaw;

//        switch (mode) {
//            case DIFFICULTY:
//                if (!CommonConfig.enableDifficultyModule) {
//                    return (int) countRaw;
//                }
//                float min = config.get("Min").getAsFloat();
//                float max = config.get("Max").getAsFloat();
//                float target = config.get("Target").getAsFloat();
//
//                double playerDifficulty = persistentData.getDouble("PlayerDifficultyPoints");
//                if (playerDifficulty >= min) {
//                    if (playerDifficulty > max) {
//                        playerDifficulty = max;
//                    }
//                    countRaw *= (float) (playerDifficulty / target);
//                }
//                break;
//            case TIME:
//                long min1 = config.get("Min").getAsLong();
//                long max2 = config.get("Max").getAsLong();
//                long target2 = config.get("Target").getAsLong();
//
//                long playerTime = getTimeInDimension(player); // TODO передать измерение из world.provider???
//                if (playerTime >= min1) {
//                    if (playerTime > max2) {
//                        playerTime = max2;
//                    }
//                }
//                break;
//        }
    }

    public static enum EnumScaleMode {
        DIFFICULTY,
        TIME,
        RAID_NUMBER;
    }

//    public static EnumScaleMode getFromString(String string) {
//        for (EnumScaleMode mode : EnumScaleMode.values()) {
//            if (mode.equals(string)) {
//                return mode;
//            }
//        }
//        throw new IllegalArgumentException("Unexpected value: " + string);
//    }
}
