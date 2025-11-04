package com.purplerupter.bacchanalianmobs.aaalib.exec;

public class AsyncExecutorMain {
    public static final int ALL_PROCESSORS = Runtime.getRuntime().availableProcessors();
//    private static final int CORE_COUNT = Math.min(
//            ALL_PROCESSORS,
//            Math.max(2, ALL_PROCESSORS / 2)
//    );
    public static final int CORE_COUNT = Math.max(2, ALL_PROCESSORS - 1); // Оставить хотя бы 1 поток незанятым для основного потока Minecraft
}