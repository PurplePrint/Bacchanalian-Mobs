package com.purplerupter.bacchanalianmobs.lords.ability.utils;

public enum EnumLightState {
    DEFAULT,
    BRIGHT,
    NORMAL,
    DARK;

    public static EnumLightState getStateFromLightLevel(byte value, byte thresholdBright, byte thresholdDark) {
        if (value >= thresholdBright)
            return BRIGHT;
        if (value <= thresholdDark)
            return DARK;

        return NORMAL;
    }
}
