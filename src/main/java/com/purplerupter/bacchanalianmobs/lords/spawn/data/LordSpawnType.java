package com.purplerupter.bacchanalianmobs.lords.spawn.data;

import com.purplerupter.bacchanalianmobs.aaalib.util.enumutils.NamedEnum;
import com.purplerupter.bacchanalianmobs.aaalib.util.enumutils.SerializableEnum;

public enum LordSpawnType implements SerializableEnum, NamedEnum {
    DEFAULT,
    DEBUG,
    DEBUG_SPECIFIC,
    RAID,
    COMPRESSION,
    CHOSEN
    ;

    private final String actualName;

    LordSpawnType() {
        this.actualName = this.name();
    }

    LordSpawnType(final String name) {
        this.actualName = name;
    }

    public static byte enumToByte(LordSpawnType value) {
        for (LordSpawnType type : LordSpawnType.values()) {
            if (type == value) {
                return (byte) type.ordinal();
            }
        }
        throw new IllegalArgumentException("No enum constant for value: " + value);
    }

    public static LordSpawnType fromJson(String string) {
        for (LordSpawnType mode : LordSpawnType.values()) {
            if (mode.name().equals(string)) {
                return mode;
            }
        }
        throw new IllegalArgumentException("Unexpected value: " + string);
    }

    public static LordSpawnType getDefaultValue() {
        return CHOSEN;
    }

    @Override
    public String getActualName() {
        return this.actualName;
    }
}
