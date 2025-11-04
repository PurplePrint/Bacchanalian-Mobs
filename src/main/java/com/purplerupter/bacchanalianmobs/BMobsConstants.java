package com.purplerupter.bacchanalianmobs;

public final class BMobsConstants {
    public static final String PLAYER_REGISTRY_NAME = "minecraft:player";

    public static final int WORLD_HEIGHT = 256;
    public static final int WORLD_HIGHEST_Y = 255;
    public static final int WORLD_LOWEST_Y = 0;

    public static final int NETHER_WORLD_ACTUAL_HEIGHT = 128;
    public static final int NETHER_WORLD_ACTUAL_HIGHEST_Y = 127;

    public static final float XZ_SHIFT_TO_BLOCK_CENTER_FLOAT = 0.5F;
    public static final double XZ_SHIFT_TO_BLOCK_CENTER_DOUBLE = 0.5D;

    public static final byte SRP_HIGHEST_EVOLUTION_PHASE = 10;
    public static final byte SRP_LOWEST_EVOLUTION_PHASE = -2;
    public static final byte SRP_DEFAULT_EVOLUTION_PHASE = 0;
//    public static final byte SRP_ALL_PHASES_COUNT = 13; // -2 ... 0 ... 10 == 2 + 1 + 10 == 13
    public static final byte SRP_ALL_PHASES_COUNT = getSrpAllPhasesCount();

    private static byte getSrpAllPhasesCount() {
        return (byte) (
                SRP_HIGHEST_EVOLUTION_PHASE - SRP_LOWEST_EVOLUTION_PHASE
                        + (SRP_LOWEST_EVOLUTION_PHASE < 0 ? 1 : 0)
        );
    }

    public static final int TICK_LENGTH = 20;

    public static final int BITS_IN_BYTE = 8;
    public static final int INTEGER_BYTE_LENGTH = 4;
    public static final int BITS_IN_INTEGER = INTEGER_BYTE_LENGTH * BITS_IN_BYTE;

    private static final String UNKNOWN = "unknown";
    public static final String UNKNOWN_ID = UNKNOWN + ":" + UNKNOWN;
}