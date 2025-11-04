package com.purplerupter.bacchanalianmobs.dynamicdifficulty.utils.access;

import com.purplerupter.bacchanalianmobs.dynamicdifficulty.DynamicDifficulty;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;

import static com.purplerupter.bacchanalianmobs.aaalib.util.nbt.PlayerTag.getPersistent;

public class GetDifficultyPoints {
    public static double getDifficultyPoints(EntityPlayer player) {
        NBTTagCompound persistentData = getPersistent(player);
        if (persistentData == null) return 0D;
        if (!persistentData.hasKey(DynamicDifficulty.DIFFICULTY_POINTS_NBT_TAG)) return 0D;

        return persistentData.getDouble(DynamicDifficulty.DIFFICULTY_POINTS_NBT_TAG);
    }
}
