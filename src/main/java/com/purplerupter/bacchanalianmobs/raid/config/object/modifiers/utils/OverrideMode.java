package com.purplerupter.bacchanalianmobs.raid.config.object.modifiers.utils;

import net.minecraft.nbt.NBTTagCompound;

public enum OverrideMode {
    NATURAL_ONLY,
    RAID_ONLY,
    MIX_PREFER_NATURAL,
    MIX_PREFER_RAID,
    MIX;

//    private OverrideMode() {
//
//    }

    public static OverrideMode defaultValue() {
        return OverrideMode.MIX_PREFER_RAID;
    }

    public static OverrideMode fallback() {
        return OverrideMode.NATURAL_ONLY;
    }

    public static OverrideMode fallbackFromMix() {
        return OverrideMode.MIX_PREFER_RAID;
    }

    public static OverrideMode fallbackFromMixPrefer() {
        return OverrideMode.RAID_ONLY;
    }

    public boolean anyMix() {
        return this == MIX || this == MIX_PREFER_NATURAL || this == MIX_PREFER_RAID;
    }

    public static byte enumToByte(OverrideMode value) {
        for (OverrideMode type : OverrideMode.values()) {
            if (type == value) {
                return (byte) type.ordinal();
            }
        }
        throw new IllegalArgumentException("No enum constant for value: " + value);
    }

    public static OverrideMode enumFromByte(byte index) {
        if (index >= 0 && index < OverrideMode.values().length) {
            return OverrideMode.values()[index];
        } else {
            throw new IllegalArgumentException("Invalid byte value for OverrideMode: " + index);
        }
    }

    public static OverrideMode enumFromByte(NBTTagCompound mobData, String tagName) {
        byte index = 0;
        if (mobData.hasKey(tagName)) {
            if (mobData.getCompoundTag(tagName).hasKey("OverrideMode")) {
                index = mobData.getCompoundTag(tagName).getByte("OverrideMode");
            }
        }
//        try {
//            index = mobData.getCompoundTag(tagName).getByte("OverrideMode");
//        } catch (Exception e) { }

//        System.out.println("Index is: " + index); // TODO remove
        try {
            return enumFromByte(index);
        } catch (IllegalArgumentException e) {
//            System.out.println("Invalid OverrideMode index: " + index + ", falling back to default.");
            return OverrideMode.fallback();
        }
    }
}
