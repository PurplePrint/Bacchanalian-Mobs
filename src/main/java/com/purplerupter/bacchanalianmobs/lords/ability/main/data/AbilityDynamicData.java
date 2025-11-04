package com.purplerupter.bacchanalianmobs.lords.ability.main.data;

import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.nbt.NBTTagCompound;

import static com.purplerupter.bacchanalianmobs.BacchanalianMobs.NBT_PREFIX;

public class AbilityDynamicData {

    public static final String DYNAMIC_DATA_NBT_TAG = NBT_PREFIX + "LordAbilities_DynamicData_";

    public static final String ENABLE_MODE_PREFIX = "enableMode_";

    public static final String LAST_AIR_NBT_TAG = DYNAMIC_DATA_NBT_TAG + "LastAir";

    public static byte getAbilityMode(EntityLiving mob, String abilityName) {
        if (!mob.getEntityData().hasKey(DYNAMIC_DATA_NBT_TAG)) {
            mob.getEntityData().setTag(DYNAMIC_DATA_NBT_TAG, new NBTTagCompound());
        }

        byte enableMode = 0;

        if (!mob.getEntityData().getCompoundTag(DYNAMIC_DATA_NBT_TAG).hasKey(ENABLE_MODE_PREFIX + abilityName)) {
            mob.getEntityData().getCompoundTag(DYNAMIC_DATA_NBT_TAG).setByte(ENABLE_MODE_PREFIX + abilityName, enableMode);
        } else {
            enableMode = mob.getEntityData().getCompoundTag(DYNAMIC_DATA_NBT_TAG).getByte(ENABLE_MODE_PREFIX + abilityName);
        }

        return enableMode;
    }

    public static void saveAbilityMode(EntityLiving mob, String abilityName, byte abilityMode) {
        mob.getEntityData().getCompoundTag(DYNAMIC_DATA_NBT_TAG).setByte(ENABLE_MODE_PREFIX + abilityName, abilityMode);
    }

    public static int getAirFromPlayerNBT(EntityPlayerMP player, int defaultValue) {
        NBTTagCompound persistentTag = player.getEntityData().getCompoundTag(EntityPlayerMP.PERSISTED_NBT_TAG);
        if (!persistentTag.hasKey(LAST_AIR_NBT_TAG)) {
            return defaultValue;
        } else {
            return persistentTag.getInteger(LAST_AIR_NBT_TAG);
        }
    }

    public static void writeAirToPlayerNBT(EntityPlayerMP player, int amount) {
        NBTTagCompound persistentTag = player.getEntityData().getCompoundTag(EntityPlayerMP.PERSISTED_NBT_TAG);
        persistentTag.setInteger(LAST_AIR_NBT_TAG, amount);
    }

}
