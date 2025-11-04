package com.purplerupter.bacchanalianmobs.raid.conditions;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.nbt.NBTTagCompound;

import static com.purplerupter.bacchanalianmobs.BacchanalianMobs.debug;
import static com.purplerupter.bacchanalianmobs.aaalib.config.util.ArrayContains.arrayContains;
import static com.purplerupter.bacchanalianmobs.raid.scheduler.RaidScheduler.DELAYED_RAID_TAG;

public class RaidConditions {
    public static boolean checkRaidSpecificConditions(JsonObject raidProfile, Entity entity, int raidNumber) {
        if (raidProfile.has("Raid-Specific Conditions")) {
            if (debug) { System.out.println("Check raid-specific conditions. Entity: " + entity + " // number of this raid: " + raidNumber + "."); }
            JsonObject conditions = raidProfile.getAsJsonObject("Raid-Specific Conditions");

            if (conditions == null) {
                if (debug) { System.out.println("Raid-specific conditions is null. Conditions are passed."); }
                return true;
            }

            if (conditions.has("Raid number Min")) {
                int min = conditions.get("Raid number Min").getAsInt();
                if (raidNumber < min) {
                    return false;
                }
            }

            if (conditions.has("Raid number Max")) {
                int max = 0;
                try {
                    max = conditions.get("Raid number Max").getAsInt();
                } catch (NumberFormatException e) {

                    if (debug) { System.out.println("The 'Raid number Max' number is not a number. Probably - it's 'x' (the maximum possible value)"); }
                    try {
                        if (conditions.get("Raid number Max").getAsString().equals("x")) {
                            max = Integer.MAX_VALUE;
                        }
                    } catch (Exception e1) {
                        if (debug) { System.out.println("Wrong config! 'Raid number Max' is not the 'x', it is: " + conditions.get("Raid number Max").toString()); }
                    }

                }
                if (raidNumber > max) {
                    return false;
                }
            }

            if (conditions.has("Specific")) {
                JsonArray specificArray = conditions.get("Specific").getAsJsonArray();
                if (!arrayContains(specificArray, raidNumber)) {
                    return false;
                }
            }

            if (conditions.has("Delayed raid")) {
                String delayedRaid = conditions.get("Delayed raid").getAsString();
                if (delayedRaid.equals("yes") || delayedRaid.equals("no")) {
                    NBTTagCompound persistentData = ((EntityPlayerMP) entity).getEntityData().getCompoundTag(EntityPlayer.PERSISTED_NBT_TAG);
                    if (persistentData.hasKey(DELAYED_RAID_TAG)) {

                        if (persistentData.getBoolean(DELAYED_RAID_TAG)) {
                            return delayedRaid.equals("yes");
                        } else {
                            return delayedRaid.equals("no");
                        }

                    }
                }
            }

        }
        if (debug) { System.out.println("Return true!"); }
        return true;
    }
}
