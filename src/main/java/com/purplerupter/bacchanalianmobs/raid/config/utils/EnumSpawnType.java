package com.purplerupter.bacchanalianmobs.raid.config.utils;

public enum EnumSpawnType {
    GROUND,
    CAVE,
    WATER,
    AIR;

//    private EnumSpawnType() {
//
//    }

    public static EnumSpawnType getFromString(String string) {
        for (EnumSpawnType type : EnumSpawnType.values()) {
            if (type.name().equals(string)) {
                return type;
            }
        }
        throw new IllegalArgumentException("Unexpected value: " + string);
    }

    public static byte enumToByte(EnumSpawnType value) {
        for (EnumSpawnType type : EnumSpawnType.values()) {
            if (type == value) {
                return (byte) type.ordinal();
            }
        }
        throw new IllegalArgumentException("No enum constant for value: " + value);
    }

    public static EnumSpawnType enumFromByte(byte index) {
        if (index >= 0 && index < EnumSpawnType.values().length) {
            return EnumSpawnType.values()[index];
        } else {
            throw new IllegalArgumentException("Invalid byte value for EnumSpawnType: " + index);
        }
    }
}
