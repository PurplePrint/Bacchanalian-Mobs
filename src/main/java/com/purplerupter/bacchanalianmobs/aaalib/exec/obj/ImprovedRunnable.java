package com.purplerupter.bacchanalianmobs.aaalib.exec.obj;

import java.util.ArrayDeque;
import java.util.Deque;

public class ImprovedRunnable implements Runnable {
//    private static final int MAX_QUEUE_SIZE = 16_384;
    private static final int MAX_BATCH_SIZE_DEFAULT = 300;

    public static final int getMaxBatchSize() {
        return MAX_BATCH_SIZE_DEFAULT;
    }

    private static final int MAX_BATCH_WAIT_DEFAULT = 10; // (В миллисекундах) Учитывая, что игровой тик в норме длится 50 миллисекунд

    public static final int getMaxBatchWait() {
        return MAX_BATCH_WAIT_DEFAULT;
    }

    //    private static final Deque<ImprovedRunnable> POOL = new ArrayDeque<>();
    private static final Deque<ImprovedRunnable> MAIN_POOL = new ArrayDeque<>();
    private static final Deque<ImprovedRunnable> RETURN_QUEUE = new ArrayDeque<>();
    private static final Object LOCK = new Object();
//    private static final int MAX_POOL_SIZE = 16_384;
    private static final int MAX_POOL_SIZE = 32_000;

    private Runnable inner;

    public static ImprovedRunnable obtain(final Runnable r) {
        synchronized (LOCK) {
            ImprovedRunnable task = MAIN_POOL.pollFirst();
            if (task == null)
                task = new ImprovedRunnable();
            task.inner = r;
            return task;
        }
    }

    @Override
    public final void run() {
        try {
            if (inner != null)
                inner.run();

        } finally {
            inner = null;
            returnTask(this);
        }
    }

    private static void returnTask(ImprovedRunnable task) {
        synchronized (LOCK) {
            if (RETURN_QUEUE.size() < MAX_POOL_SIZE) {
                RETURN_QUEUE.offerFirst(task);
            }
        }
    }

    // Вернуть в основной пул всё, что накопилось
    public static void syncReturned() {
        synchronized (LOCK) {
            while (!RETURN_QUEUE.isEmpty()) {
                if (MAIN_POOL.size() >= MAX_POOL_SIZE)
                    break;
                MAIN_POOL.offerFirst(RETURN_QUEUE.pollFirst());
            }
        }
    }

    @Override
    public int hashCode() {
        return System.identityHashCode(this);
    }

    @Override
    public boolean equals(final Object that) {
//        if (that == this)
//            return true;
//        if (!(that instanceof ImprovedRunnable))
//            return false;
//
//        return that.hashCode() == this.hashCode();

        return that == this;
    }
}