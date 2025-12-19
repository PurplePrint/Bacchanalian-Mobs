package com.purplerupter.bacchanalianmobs.aaalib.exec;

import com.purplerupter.bacchanalianmobs.aaalib.exec.obj.ImprovedRunnable;
import net.minecraft.client.Minecraft;
import net.minecraft.server.integrated.IntegratedServer;
import net.minecraftforge.fml.common.FMLCommonHandler;

import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.ForkJoinPool;

public class Executor$ForkJoinPool implements IAsyncExecutor {

    private static final Executor$ForkJoinPool INSTANCE = new Executor$ForkJoinPool();

    public static Executor$ForkJoinPool getInstance() {
        return INSTANCE;
    }

    private static final ForkJoinPool FJ_POOL = new ForkJoinPool(
//            AsyncExecutorMain.CORE_COUNT,  // число воркеров
            AsyncExecutorMain.getThreadCount(),  // число воркеров
            ForkJoinPool.defaultForkJoinWorkerThreadFactory,
            null,
            true // asyncMode = true -> FIFO, полезно для коротких задач
    );

    private static final ForkJoinPool getPool() {
        return FJ_POOL;
    }


    private static final long INVALID_BATCH_TIME = Long.MIN_VALUE;
    private static long batchTime = INVALID_BATCH_TIME;
    private static final Object batchTimeMonitor = new Object();
    private static long getCurrentBatchTime() {
        synchronized (batchTimeMonitor) {
            return batchTime;
        }
    }
    private static Set<ImprovedRunnable> tasksToBatch = initNewBatch();
    private static final Object tasksToBatch_Lock = new Object();

//    private static Set<ImprovedRunnable> clearOrInitBatch() {
    private static Set<ImprovedRunnable> initNewBatch() {
        return new HashSet<>();
    }

    private static void initBatchTimeIfRequired() {
        synchronized (batchTimeMonitor) {
            if (batchTime == INVALID_BATCH_TIME) {
                batchTime = initBatchTime();
            }
        }
    }

    private static long initBatchTime() {
        return System.currentTimeMillis();
    }

    private static void waitForBatch(final ImprovedRunnable task) {
        synchronized (tasksToBatch_Lock) {
            tasksToBatch.add(task);
        }
    }

    private static void completeBatchIfRequired() {
        if (isGamePaused()) {
            return;
        }

        synchronized (tasksToBatch_Lock) {
            if (tasksToBatch.size() >= ImprovedRunnable.getMaxBatchSize()) {
                completeBatch();
                return;
            }
        }

        if (System.currentTimeMillis() - getCurrentBatchTime() >= ImprovedRunnable.getMaxBatchWait()) {
            completeBatch();
            return;
        }
    }

    private static boolean isGamePaused() {
        if (FMLCommonHandler.instance().getSide().isClient()) {
            IntegratedServer server = Minecraft.getMinecraft().getIntegratedServer();
            return server != null && Minecraft.getMinecraft().isGamePaused();

        } else {
            return false;
        }
    }

    private static void completeBatch() {
//        final ImprovedRunnable batch = ImprovedRunnable.obtain(() -> {
//            for (final ImprovedRunnable task : tasksToBatch) {
//                task.run();
//            }
//        });
//        getPool().execute(batch);
//        resetBatch();

        final Set<ImprovedRunnable> batchCopy;
        synchronized (tasksToBatch_Lock) {
            if (tasksToBatch.isEmpty()) {
                tasksToBatch = initNewBatch();
                resetBatch();
                return;
            }

//            batchCopy = tasksToBatch;
            batchCopy = new HashSet<>(tasksToBatch);
            tasksToBatch = initNewBatch();
        }

        resetBatch();

//        if (batchCopy.isEmpty()) {
//            return;
//        }

        final ImprovedRunnable batch = ImprovedRunnable.obtain(() -> {
            for (final ImprovedRunnable task : batchCopy) {
                task.run();
            }
        });
        getPool().execute(batch);
    }

    private static void resetBatch() {
        resetBatchTime();
//        resetBatchCollection();
    }

    private static void resetBatchTime() {
        batchTime = INVALID_BATCH_TIME;
    }

//    private static void resetBatchCollection() {
//        tasksToBatch.clear();
//    }

    private static final void submitBatch_Actual(final ImprovedRunnable task) {
        initBatchTimeIfRequired();
        waitForBatch(task);
        completeBatchIfRequired();
    }

//    private static final void sumbit_actual(final Runnable task) {
//
//    }


//    @Override
//    public void submit(final Runnable task) {
//
//    }

    @Override
    public void submitBatch(final ImprovedRunnable task) {
        submitBatch_Actual(task);
    }

    @Override
    public void submitNormal(final Runnable task) {
        getPool().execute(task);
    }

//    @Override
//    public <T> void submit(final Supplier<T> task) {
//
//    }


    static {
        Thread batchWatcher = new Thread(() -> {
            while (true) {

                try {
                    // Спи меньше или равно maxBatchWait
                    Thread.sleep(Math.max(1, ImprovedRunnable.getMaxBatchWait() / 2));

                } catch (InterruptedException ignored) { }

                try {
                    completeBatchIfRequired();

                } catch (Throwable t) {
                    t.printStackTrace(); // хотя бы не теряем ошибки
                }
            }
        });

        batchWatcher.setDaemon(true);
        batchWatcher.setName("Batch-Executor-Ticker");
        batchWatcher.start();
    }

}