package com.purplerupter.bacchanalianmobs.etc.datastorage;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;

public class CustomMobPillaring {
    public boolean allowPillaring;
    public ResourceLocation block;
    public int taskPriority;

    public CustomMobPillaring(boolean allowPillaring, ResourceLocation block) {
        this.allowPillaring = allowPillaring;
        this.block = block;
        this.taskPriority = 4;
    }

    public CustomMobPillaring(boolean allowPillaring, ResourceLocation block, int taskPriority) {
        this.allowPillaring = allowPillaring;
        this.block = block;
        this.taskPriority = taskPriority;
    }

    public static CustomMobPillaring readFromNBT(NBTTagCompound tag) {
        CustomMobPillaring pillaring = null;

        try {
            pillaring = new CustomMobPillaring(
                    tag.getBoolean("PillaringEnabled"),
                    new ResourceLocation(tag.getString("PillaringBlock"))
            );

        } catch (Exception e) {
            e.printStackTrace();
        }

        return pillaring;
    }
}
