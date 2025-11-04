package com.purplerupter.bacchanalianmobs.dynamicdifficulty.passive.guns.multiplier.logic;

import com.purplerupter.bacchanalianmobs.aaalib.util.nbt.PlayerTag;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.nbt.NBTTagCompound;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

import static com.purplerupter.bacchanalianmobs.etc.events.HandleEntityAttack.recentEntitiesCount;
import static com.purplerupter.bacchanalianmobs.aaalib.util.nbt.TagNBT.getOrCreatePersistentData;

public class AddDistanceToNBT {
    public static final String DISTANCES_TAG = "RecentDistancesList";
    public static final String WIDTH_TAG = "RecentWidthList";

    public static void addDistanceAndWidthToNBT(EntityPlayerMP player, float[] recentDistancesList, float[] recentWidthList) {
        NBTTagCompound persistentData = getOrCreatePersistentData(player);

        persistentData.setTag(DISTANCES_TAG, tagFromArray(recentDistancesList));
        persistentData.setTag(WIDTH_TAG, tagFromArray(recentWidthList));
    }

    private static NBTTagCompound tagFromArray(float[] array) {
        NBTTagCompound tag = new NBTTagCompound();
        for (byte i = 0; i < array.length; i++) {
            tag.setFloat(String.valueOf((byte)(i + 1)), array[i]);
        }
        return tag;
    }

    public static float[] getOrDefaultFloatArray(EntityPlayerMP player, String tagName) {
        NBTTagCompound persistent = PlayerTag.getPersistent(player);
        if (persistent.hasKey(tagName)) {
            return arrayFromTag(persistent.getCompoundTag(tagName));

        } else {
            return new float[recentEntitiesCount];
        }
    }

    private static float[] arrayFromTag(NBTTagCompound tag) {
        float[] array = new float[recentEntitiesCount];
        for (String key : tag.getKeySet()) {
            byte index = Byte.parseByte(key);
            index -= 1;
            array[index] = tag.getFloat(key);
        }
        return array;
    }

    public static byte getActualIndexForPlayer(EntityPlayerMP player) {
        NBTTagCompound persistent = PlayerTag.getPersistent(player);
        Set<Byte> indexes = new HashSet<>();
        if (persistent.hasKey(DISTANCES_TAG)) {
            for (String key : persistent.getCompoundTag(DISTANCES_TAG).getKeySet()) {
                byte index = Byte.parseByte(key);
                index -= 1;
                indexes.add(index);
            }
        }

        if (indexes.isEmpty()) {
            return 0;
        } else {
            return Collections.max(indexes);
        }
    }
}
