package com.purplerupter.bacchanalianmobs.raid.config.object.modifiers.utils;

import com.dhanantry.scapeandrunparasites.world.SRPSaveData;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import com.purplerupter.bacchanalianmobs.dynamicdifficulty.DynamicDifficulty;
import com.purplerupter.bacchanalianmobs.etc.CommonConfig;
import com.purplerupter.bacchanalianmobs.raid.config.utils.ScaleMobsCount;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;

import static com.purplerupter.bacchanalianmobs.BacchanalianMobs.debug;
import static com.purplerupter.bacchanalianmobs.etc.utils.DimensionTimeTracker.getTimeInDimension;
import static com.purplerupter.bacchanalianmobs.raid.config.utils.ScaleMobsCount.scaleMobsCount;
import static com.purplerupter.bacchanalianmobs.raid.scheduler.tick.RaidSchedulerTick.TOTAL_RAID_COUNT_FOR_PLAYER;

public class ScaleValue {
//    public static int scaleValue(JsonObject config, float rawValue, String mult1Name, EntityPlayerMP player, World world) {
//        return scaleValue(config, rawValue, mult1Name, null, null, player, world);
//    }
//    public static int scaleValue(JsonObject config, float rawValue, String mult1Name, String mult2Name, EntityPlayerMP player, World world) {
//        return scaleValue(config, rawValue, mult1Name, mult2Name, null, player, world);
//    }

//    public static int scaleValue(JsonObject config, float rawValue, EntityPlayerMP player, World world) {
    public static float scaleValue(JsonObject config, EntityPlayer player, World world) {
        String changeByDifficulty = "ChangeByDifficulty";
        String changeByTime = "ChangeByTime";
        String changeByRaidNumber = "ChangeByRaidNumber";
        float mult = 1F;

        NBTTagCompound persistentData = player.getEntityData().getCompoundTag(EntityPlayer.PERSISTED_NBT_TAG);

        if (config.has(changeByDifficulty) && CommonConfig.enableDifficultyModule) {
            if (debug) { System.out.println("Scale by difficulty..."); }
            float min = config.get(changeByDifficulty).getAsJsonObject().get("Min").getAsFloat();
            float max = config.get(changeByDifficulty).getAsJsonObject().get("Max").getAsFloat();
            float target = config.get(changeByDifficulty).getAsJsonObject().get("Target").getAsFloat();

            double playerDifficulty = persistentData.getDouble(DynamicDifficulty.DIFFICULTY_POINTS_NBT_TAG);
            if (playerDifficulty >= min) {
                if (playerDifficulty > max) {
                    playerDifficulty = max;
                }
                mult *= (float) (playerDifficulty / target);
            }
            if (debug) { System.out.println("Scaled to: " + mult); }
        }

        if (config.has(changeByTime)) {
            if (debug) { System.out.println("Scale by time..."); }
            long min = config.get(changeByTime).getAsJsonObject().get("Min").getAsLong();
//            long max = config.get(changeByTime).getAsJsonObject().get("Max").getAsLong();
            long max = 0;
            JsonPrimitive maxObject = config.get(changeByTime).getAsJsonObject().get("Max").getAsJsonPrimitive();

            if (maxObject.isNumber()) {
                max = maxObject.getAsLong();

            } else if (maxObject.isString()) {
                if (maxObject.getAsString().equals("x")) {
                    max = Long.MAX_VALUE;
                } else {
                    if (debug) { System.out.println("The 'Max' value is String, but it is not 'x' (i.e. Long.MAX_VALUE). It is: " + maxObject); }
                }
            }

            long target = config.get(changeByTime).getAsJsonObject().get("Target").getAsLong();

            long playerTime = getTimeInDimension(player); // TODO передать измерение из world.provider???
            if (playerTime >= min) {
                if (playerTime > max) {
                    playerTime = max;
                }
                mult *= (float) (playerTime / target);
            }
            if (debug) { System.out.println("Scaled to: " + mult); }
        }

        if (config.has(changeByRaidNumber)) {
            if (debug) { System.out.println("Scale by raid number..."); }
            int min = config.get(changeByDifficulty).getAsJsonObject().get("Min").getAsInt();
//            int max = config.get(changeByDifficulty).getAsJsonObject().get("Max").getAsInt();

            int max = 0;
            JsonPrimitive maxObject = config.get(changeByDifficulty).getAsJsonObject().get("Max").getAsJsonPrimitive();

            if (maxObject.isNumber()) {
                max = maxObject.getAsInt();

            } else if (maxObject.isString()) {
                if (maxObject.getAsString().equals("x")) {
                    max = Integer.MAX_VALUE;
                } else {
                    if (debug) { System.out.println("The 'Max' value is String, but it is not 'x' (i.e. Integer.MAX_VALUE). It is: " + maxObject); }
                }
            }

            int target = config.get(changeByDifficulty).getAsJsonObject().get("Target").getAsInt();

            int playerRaidNumber = persistentData.getInteger(TOTAL_RAID_COUNT_FOR_PLAYER);
            if (playerRaidNumber >= min) {
                if (playerRaidNumber > max) {
                    playerRaidNumber = max;
                }
                mult *= (float) (playerRaidNumber / target);
            }
            if (debug) { System.out.println("Scaled to: " + mult); }
        }

        if (mult == 1F) {
            mult = 0F;
        }
        if (debug) { System.out.println("Return: " + mult); }
        return mult;
    }

    public static float processAmountByPhaseSRP(JsonElement amount, World world) {
        float result = 0F;

        if (amount.isJsonArray()) {
            JsonArray amounts = amount.getAsJsonArray();
            if (amounts.size() != 13) {
                if (debug) { System.out.println("Invalid json array! Size is " + amounts.size() + ", but it must be 13."); }
                return 0F;
            }
            byte phaseIndex = (byte) (SRPSaveData.get(world).getEvolutionPhase(world.provider.getDimension()) + 2);
            try {
                result = amounts.get(phaseIndex).getAsFloat();
                return result;
            } catch (Exception e) {
                if (debug) { System.out.println("The Amount is json array, but the element at index " + phaseIndex + " is not a float. It is: " + amounts.get(phaseIndex).toString()); }
                return 0F;
            }

        } else if (amount.isJsonPrimitive()) {
            try {
                result = amount.getAsFloat();
                return result;
            } catch (Exception e) {
                if (debug) { System.out.println("Unable to parse the Amount as float. But it's not a json array too!"); }
                return 0F;
            }
        }

        if (debug) { System.out.println("Unable to process the Amount! Return 0.0"); }
        return 0F;
    }
}
