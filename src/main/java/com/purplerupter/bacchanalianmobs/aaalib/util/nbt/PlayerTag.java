package com.purplerupter.bacchanalianmobs.aaalib.util.nbt;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;

import static com.purplerupter.bacchanalianmobs.BacchanalianMobs.debug;

public class PlayerTag {

    public static NBTTagCompound getPersistent(EntityPlayer player) {
//        if (player == null) {
//            if (debug) { System.out.println("Cannot get persistent NBT tag: Player is null"); }
//            return null;
//        }

        NBTTagCompound playerData = player.getEntityData();
        NBTTagCompound persistentData;

        if (!playerData.hasKey(EntityPlayer.PERSISTED_NBT_TAG)) {
            persistentData = new NBTTagCompound();
            playerData.setTag(EntityPlayer.PERSISTED_NBT_TAG, persistentData);
        } else {
            persistentData = playerData.getCompoundTag(EntityPlayer.PERSISTED_NBT_TAG);
        }

        return persistentData;
    }

}
