package com.purplerupter.bacchanalianmobs.aaalib.exec;

import com.google.common.util.concurrent.ThreadFactoryBuilder;
import com.purplerupter.bacchanalianmobs.Tags;
import com.purplerupter.bacchanalianmobs.aaalib.debug.Crash;
import com.purplerupter.bacchanalianmobs.aaalib.exec.obj.ImprovedRunnable;

import java.util.concurrent.*;
import java.util.function.Supplier;

import static com.purplerupter.bacchanalianmobs.BacchanalianMobs.performanceDebug;
import static com.purplerupter.bacchanalianmobs.aaalib.exec.AsyncExecutorMain.CORE_COUNT;

public class Executor$ThreadPoolExecutor implements IAsyncExecutor {

//    private static final int QUEUE_LIMIT = 2048;

    private static final ExecutorService EXECUTOR = new ThreadPoolExecutor(
            CORE_COUNT, CORE_COUNT,
            0L, TimeUnit.MILLISECONDS,
            new LinkedBlockingQueue<>(),
            new ThreadFactoryBuilder().setNameFormat(Tags.MOD_ID + "-thread-%d").setDaemon(true)
                    .setUncaughtExceptionHandler((t, e) -> {
                        System.err.println("Async task failed in " + t.getName());
                        e.printStackTrace();
                        Crash.crashGameIfAllowed();
                    }).build()
    );

    private static final Executor$ThreadPoolExecutor INSTANCE = new Executor$ThreadPoolExecutor();

    public static Executor$ThreadPoolExecutor getInstance() {
        return INSTANCE;
    }

//    private static CompletableFuture<Void> submit_Actual(Runnable task) {
    private static void submit_Actual(final Runnable task) {
//        return CompletableFuture.runAsync(task, EXECUTOR);
        final long timeStart = System.nanoTime();
        CompletableFuture.runAsync(task, EXECUTOR).thenRun(
                () -> debugTaskTime(task, timeStart)
        );
    }

//    private static <T> CompletableFuture<T> submit_Actual(Supplier<T> task) {
    private static <T> void submit_Actual(final Supplier<T> task) {
//        return CompletableFuture.supplyAsync(task, EXECUTOR);
        CompletableFuture.supplyAsync(task, EXECUTOR);
    }

    private static void debugTaskTime(final Runnable task, final long timeStart) {
        if (performanceDebug) {
            final long spendedTime = System.nanoTime() - timeStart;
            System.out.println("Task took " + (spendedTime / 1_000_000.0) + " ms (" + System.identityHashCode(task) + ")");
        }
    }

    public static void showCoreCount() {
        System.out.println("Core count for asynchronous code: " + CORE_COUNT);
        if (CORE_COUNT < 4) {
            System.err.println("====  ====  ====");
            System.err.println("IMPORTANT MESSAGE: There are too few processor cores, multi-threaded code execution may not be an effective measure to improve performance");
            System.err.println("====  ====  ====");
        }
    }

//    @Override
////    public CompletableFuture<Void> submit(final Runnable task) {
//    public void submit(final Runnable task) {
//        submit_Actual(task);
//    }

    @Override
    public void submitBatch(ImprovedRunnable task) {

    }

    @Override
    public void submitNormal(final Runnable task) {

    }

//    @Override
////    public <T> CompletableFuture<T> submit(final Supplier<T> task) {
//    public <T> void submit(final Supplier<T> task) {
//        submit_Actual(task);
//    }

//    public static void shutdown() {
//        EXECUTOR.shutdownNow();
//    }
}