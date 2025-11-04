package com.purplerupter.bacchanalianmobs.lords.ability.utils.thorns;

public enum EnumThornsMode {
    DEFAULT,
    HP,
    HP_PERCENT;

    public static EnumThornsMode fromString(String string) {
        for (EnumThornsMode mode : EnumThornsMode.values()) {
            if (mode.toString().equals(string)) {
                return mode;
            }
        }
        return null;
    }
}
