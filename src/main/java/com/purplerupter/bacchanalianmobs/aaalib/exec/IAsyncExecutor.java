package com.purplerupter.bacchanalianmobs.aaalib.exec;

import com.purplerupter.bacchanalianmobs.aaalib.exec.obj.ImprovedRunnable;

import javax.annotation.Nonnull;

public interface IAsyncExecutor extends ICodeExecutor {
    default void submitBatch(final Runnable task) {
        this.submitBatch(ImprovedRunnable.obtain(task));
//        // TODO remove debug
//        System.out.println("submitBatch");
//        try {
//            System.out.println("Inside 'try' (submitBatch)");
////            this.submitBatch(ImprovedRunnable.obtain(task));
//            System.out.println("Before calling real submitBatch");
//            this.submitBatch(ImprovedRunnable.obtain(task));
//            System.out.println("After calling real submitBatch");
//        } catch (Throwable throwable) {
//            System.out.println("Throwable (submitBatch)");
//            throwable.printStackTrace();
//        }
    }

    void submitBatch(final ImprovedRunnable task);

    void submitNormal(final Runnable task);

    default void execute(final @Nonnull Runnable runnable) {
        submitBatch(runnable);
    }
}