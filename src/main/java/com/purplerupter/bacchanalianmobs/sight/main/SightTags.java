package com.purplerupter.bacchanalianmobs.sight.main;

import com.purplerupter.bacchanalianmobs.BacchanalianMobs;
import net.minecraft.nbt.NBTTagCompound;

public class SightTags {
    public static final String TARGET_NAME_TAG = BacchanalianMobs.NBT_PREFIX + "TargetName";

    public static final String XRAY_MODE_TAG = BacchanalianMobs.NBT_PREFIX + "XRayMode";
    public static final byte XRAY_MODE_EXACT = 1;
    public static final byte XRAY_MODE_CACHED = 2;

    public static final String X_RAY_MODE_CACHED_HUD_STATE_TAG = BacchanalianMobs.NBT_PREFIX + "XRayModeCachedHUDState";
    public static final String X_RAY_MODE_EXACT_HUD_STATE_TAG = BacchanalianMobs.NBT_PREFIX + "XRayModeExactHUDState";

    public static final String X_RAY_MODE_CACHED_ATTACKERS_LIST_TAG = BacchanalianMobs.NBT_PREFIX + "XRayAttackersList_Cached";
    public static final String X_RAY_MODE_EXACT_ATTACKERS_LIST_TAG = BacchanalianMobs.NBT_PREFIX + "XRayAttackersList_Exact";

    public static NBTTagCompound getCachedAttackersList(NBTTagCompound persistentData) {
        if (persistentData.hasKey(X_RAY_MODE_CACHED_ATTACKERS_LIST_TAG)) {
            return persistentData.getCompoundTag(X_RAY_MODE_CACHED_ATTACKERS_LIST_TAG);
        } else {
            NBTTagCompound attackersList = new NBTTagCompound();
            persistentData.setTag(X_RAY_MODE_CACHED_ATTACKERS_LIST_TAG, attackersList);
            return attackersList;
        }
    }

    public static NBTTagCompound getExactAttackersList(NBTTagCompound persistentData) {
        if (persistentData.hasKey(X_RAY_MODE_EXACT_ATTACKERS_LIST_TAG)) {
            return persistentData.getCompoundTag(X_RAY_MODE_EXACT_ATTACKERS_LIST_TAG);
        } else {
            NBTTagCompound attackersList = new NBTTagCompound();
            persistentData.setTag(X_RAY_MODE_EXACT_ATTACKERS_LIST_TAG, attackersList);
            return attackersList;
        }
    }
}
