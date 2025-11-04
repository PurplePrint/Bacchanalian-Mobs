package com.purplerupter.bacchanalianmobs.etc.utils.world;

import net.minecraft.world.World;

public class TimeUtils {
    public static int getDayLength() {
        return 24000;
    }

    /**
     * Use instead of vanilla methods, as they are light based, which thunder affects and cause it to count as night
     *
     * - night time first tick = 12542
     * - day time first tick = 23460
     *
     */
    public static boolean isNight(World world) {
        long timeMod = world.getWorldTime() % getDayLength();
        return timeMod >= getNightFirstTick() && timeMod <= getDayFirstTick();
    }

    public static boolean isNightPadded(World world) {
        return isNightPadded(world, 5);
    }

    public static boolean isNightPadded(World world, int padding) {
        long timeMod = world.getWorldTime() % getDayLength();
        return timeMod >= getNightFirstTick() + padding && timeMod <= getDayFirstTick() - padding;
    }

    public static int getNightFirstTick() {
        return 12542;
    }

    public static int getDayFirstTick() {
        return 23460;
    }

    public static int getCurrentDayNumber(World world) {
        return (int) (world.getTotalWorldTime() / getDayLength());
    }

}
