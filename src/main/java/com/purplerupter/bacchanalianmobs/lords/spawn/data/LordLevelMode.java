package com.purplerupter.bacchanalianmobs.lords.spawn.data;

import com.purplerupter.bacchanalianmobs.aaalib.util.enumutils.NamedEnum;
import com.purplerupter.bacchanalianmobs.aaalib.util.enumutils.SerializableEnum;

public enum LordLevelMode implements SerializableEnum, NamedEnum {
    DEFAULT,
    DEBUG,
    DEBUG_SPECIFIC,
    TRUE_RANDOM,
    RANDOM_SCALED,
    LINEAR
    ;

    public static byte enumToByte(LordLevelMode value) {
        for (LordLevelMode type : LordLevelMode.values()) {
            if (type == value) {
                return (byte) type.ordinal();
            }
        }
        throw new IllegalArgumentException("No enum constant for value: " + value);
    }

    public static LordLevelMode fromJson(String string) {
        for (LordLevelMode mode : LordLevelMode.values()) {
            if (mode.name().equals(string)) {
                return mode;
            }
        }
        throw new IllegalArgumentException("Unexpected value: " + string);
    }

    public static LordLevelMode getDefaultValue() {
        return RANDOM_SCALED;
    }

    @Override
    public String getActualName() {
        return this.name();
    }
}
