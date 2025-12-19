package com.purplerupter.bacchanalianmobs.aaalib.exec;

import com.purplerupter.bacchanalianmobs.BacchanalianMobs;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.common.Loader;

public class AsyncExecutorMain {
    public static final int ALL_PROCESSORS = Runtime.getRuntime().availableProcessors();
//    private static final int CORE_COUNT = Math.min(
//            ALL_PROCESSORS,
//            Math.max(2, ALL_PROCESSORS / 2)
//    );
    @Deprecated
    public static final int CORE_COUNT = Math.max(2, ALL_PROCESSORS - 1); // Оставить хотя бы 1 поток незанятым для основного потока Minecraft

    private static int AVAILABLE_THREADS = -1;

    public static void defineAvailableThreads() {
//        AVAILABLE_THREADS = initAvailableThreads();
        BacchanalianMobs.LOGGER.info("Count of available threads for BM's async code: " + AVAILABLE_THREADS);
    }

    static {
        AVAILABLE_THREADS = initAvailableThreads();
    }

    private static int initAvailableThreads() {
        if (ALL_PROCESSORS == 1) {
            return 1;
        }

        final int clientSidePenalty;
        if (FMLCommonHandler.instance().getSide().isClient()) {
            clientSidePenalty = getClientThreadsCount();
        } else {
            clientSidePenalty = 0;
        }

        final int reserveThreadsPenalty = getThreadsReserveCount();

        return ALL_PROCESSORS
                - clientSidePenalty
                - reserveThreadsPenalty;
    }

    /**
     * Количество потоков, занятых клиентскими вычислениями.
     * Если это одиночная игра (сервер и клиент на одной машине), то нужно оставить клиентские потоки незанятыми.
     */
    public static int getClientThreadsCount() {
        // TODO Задел на случай дополнительных оптимизаций или специфических модов
        return 1;
    }

    public static final int THREADS_RESERVE_MIN = 1;
    public static final int THREADS_RESERVE_MAX = 2;

    /**
     * Если помимо Bacchanalian Mobs в игре установлено много других модов, со своими потоками для вычислений,
     * то нужно оставить некоторые потоки в резерве для них.
     */
    public static int getThreadsReserveCount() {
        // TODO более умная логика

        final int loadedMods = Loader.instance().getActiveModList().size();

        if (loadedMods >= 300) {
            return Math.min(
                    (loadedMods / 100),
                    THREADS_RESERVE_MAX
            );
        }

//        if (loadedMods < 50) {
//            return 0;
//        }

        return THREADS_RESERVE_MIN;
    }


    public static int getThreadCount() {
        return AVAILABLE_THREADS;
    }
}