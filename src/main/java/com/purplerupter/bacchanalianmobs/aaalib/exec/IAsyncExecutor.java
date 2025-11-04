package com.purplerupter.bacchanalianmobs.aaalib.exec;

import com.purplerupter.bacchanalianmobs.aaalib.exec.obj.ImprovedRunnable;

import javax.annotation.Nonnull;

public interface IAsyncExecutor extends ICodeExecutor {
    default void submitBatch(final Runnable task) {
        this.submitBatch(ImprovedRunnable.obtain(task));
    }

    void submitBatch(final ImprovedRunnable task);

    void submitNormal(final Runnable task);

    default void execute(final @Nonnull Runnable runnable) {
        submitBatch(runnable);
    }
}