package com.purplerupter.bacchanalianmobs.aaalib.debug;

import com.purplerupter.bacchanalianmobs.etc.CommonConfig;
import net.minecraftforge.fml.common.FMLCommonHandler;

public class Crash {
    public static void crashGame() {
        System.err.println("Forced crash for debugging convenience!");
        // bruh
        if (true) {
            System.err.println("Stack trace: ");
            for (final StackTraceElement element : Thread.currentThread().getStackTrace()) {
                System.err.println(element);
            }
        }
        FMLCommonHandler.instance().exitJava(777, false);
    }

    public static void crashGameIfAllowed() {
        if (isCrashEnabled()) {
            crashGame();
        }
    }

    public static boolean isCrashEnabled() {
        return CommonConfig.debugCrashGame;
    }
}