package com.purplerupter.bacchanalianmobs.entityconfig.objects;

public enum EnumDamageMode {
    INVALID,
    AMOUNT,
    PERCENT,
    AMOUNT_NO_ARMOR,
    PERCENT_NO_ARMOR;

    public static EnumDamageMode fromString(String string) {
        for (EnumDamageMode mode : EnumDamageMode.values()) {
            if (mode.name().equals(string)) {
                return mode;
            }
        }
        throw new IllegalArgumentException("Unexpected value: " + string);
    }

    public boolean isAmount() {
        return this == AMOUNT || this == AMOUNT_NO_ARMOR;
    }

    public boolean isPercent() {
        return this == PERCENT || this == PERCENT_NO_ARMOR;
    }

    public boolean passArmor() {
        return this == AMOUNT_NO_ARMOR || this == PERCENT_NO_ARMOR;
    }
}
