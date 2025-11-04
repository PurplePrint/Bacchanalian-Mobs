package com.purplerupter.bacchanalianmobs.aaalib.cache.manager.main;

import com.purplerupter.bacchanalianmobs.aaalib.util.enumutils.SerializableEnum;
import it.unimi.dsi.fastutil.bytes.Byte2IntOpenHashMap;

import java.util.HashSet;
import java.util.Set;

public enum EnumUpdateFrequencyMode implements SerializableEnum {
    DEFAULT,
    UNDEFINED,
    PRECISE,
    MACHINE,
    HUNTER,
    LIVING,
    CHILD,
    BACKGROUND
    ;

//    public static final Map<Byte, Integer> INTERVAL_PER_MODES = new HashMap<>(); // Время в тиках
    public static final Byte2IntOpenHashMap INTERVAL_PER_MODES = new Byte2IntOpenHashMap(); // Время в тиках
    public static final Set<EnumUpdateFrequencyMode> blackListedModes = new HashSet<>();

    public static int getIntervalForMode(final EnumUpdateFrequencyMode mode) {
        return getIntervalForMode(mode.getByteValue());
    }

    public static int getIntervalForMode(final byte mode) {
        return INTERVAL_PER_MODES.get(mode);
    }

    // Время в тиках
    public static void initIntervals() {
        INTERVAL_PER_MODES.put(BACKGROUND.getByteValue(), 400);
        INTERVAL_PER_MODES.put(CHILD.getByteValue(), 100);
        INTERVAL_PER_MODES.put(LIVING.getByteValue(), 50);
        INTERVAL_PER_MODES.put(HUNTER.getByteValue(), 20);
        INTERVAL_PER_MODES.put(MACHINE.getByteValue(), 10);
        INTERVAL_PER_MODES.put(PRECISE.getByteValue(), 4);

        INTERVAL_PER_MODES.put(DEFAULT.getByteValue(), Integer.MIN_VALUE);
        INTERVAL_PER_MODES.put(UNDEFINED.getByteValue(), Integer.MIN_VALUE);

        blackListedModes.add(DEFAULT);
        blackListedModes.add(UNDEFINED);
    }

    public static final Set<EnumUpdateFrequencyMode> getAllModes() {
        final Set<EnumUpdateFrequencyMode> modes = new HashSet<>();

        for (final byte index : INTERVAL_PER_MODES.keySet()) {
            final EnumUpdateFrequencyMode mode = SerializableEnum.fromByte(EnumUpdateFrequencyMode.class, index);
            if (blackListedModes.contains(mode))
                continue;
            modes.add(mode);
        }

        return modes;
    }

    public static EnumUpdateFrequencyMode defaultModeForEntityMonster() {
        return HUNTER;
    }

    public static EnumUpdateFrequencyMode defaultModeForChunkSnapshot() {
        return defaultModeForWorldSnapshot();
    }

    public static EnumUpdateFrequencyMode defaultModeForWorldSnapshot() {
        return BACKGROUND;
    }
}