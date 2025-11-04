package com.purplerupter.bacchanalianmobs.aaalib.cache.manager.main;

import com.purplerupter.bacchanalianmobs.aaalib.util.enumutils.SerializableEnum;
import it.unimi.dsi.fastutil.bytes.Byte2IntOpenHashMap;

import java.util.HashSet;
import java.util.Set;

public enum EnumDataLifespanMode implements SerializableEnum {
    DEFAULT,
    UNDEFINED,
    PRECISE,
    MACHINE,
    HUNTER,
    LIVING,
//    CHILD,
//    BACKGROUND
    ;

    public static final Byte2IntOpenHashMap INTERVAL_PER_MODES = new Byte2IntOpenHashMap(); // Время в тиках
    public static final Set<EnumDataLifespanMode> blackListedModes = new HashSet<>();

    public static int getIntervalForMode(final EnumDataLifespanMode mode) {
        return getIntervalForMode(mode.getByteValue());
    }

    public static int getIntervalForMode(final byte mode) {
        return INTERVAL_PER_MODES.get(mode);
    }

    public static void initLifespans() {
//        INTERVAL_PER_MODES.put(BACKGROUND.getByteValue(), 400);
//        INTERVAL_PER_MODES.put(CHILD.getByteValue(), 100);
//        INTERVAL_PER_MODES.put(LIVING.getByteValue(), 50);
//        INTERVAL_PER_MODES.put(HUNTER.getByteValue(), 20);
//        INTERVAL_PER_MODES.put(MACHINE.getByteValue(), 10);
//        INTERVAL_PER_MODES.put(PRECISE.getByteValue(), 4);

//        INTERVAL_PER_MODES.put(BACKGROUND.getByteValue(), 400);
//        INTERVAL_PER_MODES.put(CHILD.getByteValue(), 40);
        INTERVAL_PER_MODES.put(LIVING.getByteValue(), 20);
        INTERVAL_PER_MODES.put(HUNTER.getByteValue(), 10);
        INTERVAL_PER_MODES.put(MACHINE.getByteValue(), 4);
        INTERVAL_PER_MODES.put(PRECISE.getByteValue(), 1);

        INTERVAL_PER_MODES.put(DEFAULT.getByteValue(), Integer.MIN_VALUE);
        INTERVAL_PER_MODES.put(UNDEFINED.getByteValue(), Integer.MIN_VALUE);

        blackListedModes.add(DEFAULT);
        blackListedModes.add(UNDEFINED);
    }

    public static final Set<EnumDataLifespanMode> getAllModes() {
        final Set<EnumDataLifespanMode> modes = new HashSet<>();

        for (final byte index : INTERVAL_PER_MODES.keySet()) {
            final EnumDataLifespanMode mode = SerializableEnum.fromByte(EnumDataLifespanMode.class, index);
            if (blackListedModes.contains(mode))
                continue;
            modes.add(mode);
        }

        return modes;
    }

    public static EnumDataLifespanMode defaultModeForEntityMonster() {
        return HUNTER;
    }

//    public static EnumDataLifespanMode defaultModeForChunkSnapshot() {
//        return defaultModeForWorldSnapshot();
//    }
//
//    public static EnumDataLifespanMode defaultModeForWorldSnapshot() {
//        return BACKGROUND;
//    }
}