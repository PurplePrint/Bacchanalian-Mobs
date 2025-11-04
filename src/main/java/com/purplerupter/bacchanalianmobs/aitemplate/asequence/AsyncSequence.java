package com.purplerupter.bacchanalianmobs.aitemplate.asequence;

import com.purplerupter.bacchanalianmobs.aaalib.exec.IAsyncExecutor;

import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.function.Consumer;
import java.util.function.Function;

//public abstract class AsyncSequence<R> {
//    private final IAsyncExecutor executor;
//    private boolean asyncMode;
//    private final Queue<Function<StepContext<R>, StepResult<R>>> steps = new ConcurrentLinkedQueue<>();
//    private Consumer<R> resultHandler;
//    private Consumer<Throwable> errorHandler;
//
//    private volatile boolean inProgress = false;
//
//    public boolean isInProgress() {
//        return this.inProgress;
//    }
//
//    protected AsyncSequence(final IAsyncExecutor executor, final boolean asyncMode) {
//        this.executor = executor;
//        this.asyncMode = asyncMode;
//        define(); // Определить шаги один раз на этапе конструктора
//    }
//
////    protected <R> void ADD_STEP(Function<StepContext<R>, StepResult<R>> fn) {
//    protected final void ADD_STEP(Function<StepContext<R>, StepResult<R>> fn) {
//        //noinspection unchecked
//        this.addStep((Function) fn);
//    }
//
////    protected <R> void RETURN(Consumer<R> handler) {
//    protected final void RETURN(Consumer<R> handler) {
//        //noinspection unchecked
//        this.onResult((Consumer) handler);
//    }
//
//    public AsyncSequence<R> addStep(Function<StepContext<R>, StepResult<R>> step) {
//        steps.add(step);
//        return this;
//    }
//
//    public AsyncSequence<R> onResult(Consumer<R> handler) {
//        this.resultHandler = handler;
//        return this;
//    }
//
//    public AsyncSequence<R> onError(Consumer<Throwable> handler) {
//        this.errorHandler = handler;
//        return this;
//    }
//
//    protected abstract void define();
//
////    /**
////     * Метод, чтобы запустить эту Последовательность кода
////     */
////    public void start() {
//////        define(); // при старте определяем шаги
////        run();
////    }
//
//    public void run() {
//        if (this.inProgress) {
//            return;
//        }
//
//        if (steps.isEmpty()) {
//            define();
//        }
//
//        runNext(new StepContext<>(this));
//    }
//
//    private void runNext(StepContext<R> ctx) {
//        Function<StepContext<R>, StepResult<R>> step = steps.poll();
//        if (step == null)
//            return;
//
//        executor.execute(() -> {
//            try {
//                this.inProgress = true;
//
//                StepResult<R> result = step.apply(ctx);
//                switch (result.status) {
//                    // TODO cleanroom-only mod, modern java features
////                    case CONTINUE -> runNext(ctx);
////                    case RETURN -> {
////                        if (resultHandler != null) resultHandler.accept(result.value);
////                    }
////                    case STOP -> {} // ничего не делаем
//                    case CONTINUE:
//                        runNext(ctx);
//                        break;
//                    case RETURN:
//                        if (resultHandler != null)
//                            resultHandler.accept(result.value);
//                        break;
//                    case STOP:
//                        // ничего не делаем
//                        break;
//                }
//
//            } catch (Throwable t) {
//                if (errorHandler != null)
//                    errorHandler.accept(t);
//
//            } finally {
//                this.inProgress = false;
//            }
//        });
//    }
//
//    public static class StepContext<R> {
//        private final AsyncSequence<R> sequence;
//
//        StepContext(AsyncSequence<R> seq) {
//            this.sequence = seq;
//        }
//
//        public StepResult<R> next() {
//            return StepResult.continueNext();
//        }
//
//        public StepResult<R> returnValue(R value) {
//            return StepResult.returnValue(value);
//        }
//
//        public StepResult<R> stop(String reason) {
//            System.out.println("Sequence stopped: " + reason);
//            return StepResult.stop();
//        }
//    }
//
//    public static class StepResult<R> {
//        enum Status { CONTINUE, RETURN, STOP }
//        final Status status;
//        final R value;
//
//        private StepResult(Status status, R value) {
//            this.status = status;
//            this.value = value;
//        }
//
//        public static <R> StepResult<R> continueNext() {
//            return new StepResult<>(Status.CONTINUE, null);
//        }
//
//        public static <R> StepResult<R> returnValue(R value) {
//            return new StepResult<>(Status.RETURN, value);
//        }
//
//        public static <R> StepResult<R> stop() {
//            return new StepResult<>(Status.STOP, null);
//        }
//    }
//}

public abstract class AsyncSequence<R> {
    private final IAsyncExecutor executor;
    private boolean asyncMode;

    private final Queue<Function<StepContext<R>, StepResult<R>>> steps = new ConcurrentLinkedQueue<>();
    private Consumer<R> resultHandler;
    private Consumer<Throwable> errorHandler;

    private volatile boolean inProgress = false;

    public boolean isInProgress() {
        return this.inProgress;
    }

    protected AsyncSequence(final IAsyncExecutor executor, final boolean asyncMode) {
        this.executor = executor;
        this.asyncMode = asyncMode;
//        define(); // определяем шаги в конструкторе
    }

    protected final void ADD_STEP(Function<StepContext<R>, StepResult<R>> fn) {
        //noinspection unchecked
        this.addStep((Function) fn);
    }

    protected final void RETURN(Consumer<R> handler) {
        //noinspection unchecked
        this.onResult((Consumer) handler);
    }

    public AsyncSequence<R> addStep(Function<StepContext<R>, StepResult<R>> step) {
        steps.add(step);
        return this;
    }

    public AsyncSequence<R> onResult(Consumer<R> handler) {
        this.resultHandler = handler;
        return this;
    }

    public AsyncSequence<R> onError(Consumer<Throwable> handler) {
        this.errorHandler = handler;
        return this;
    }

    protected abstract void define();

    public void run() {
        if (this.inProgress) {
            return;
        }
        if (steps.isEmpty()) {
            define();
        }

        this.inProgress = true;
        executor.execute(() -> {
            try {
                StepContext<R> ctx = new StepContext<>(this);
                Function<StepContext<R>, StepResult<R>> step;
                StepResult<R> result = null;

                while ((step = steps.poll()) != null) {
                    result = step.apply(ctx);
                    switch (result.status) {
                        case CONTINUE:
                            continue;
                        case RETURN:
                            if (resultHandler != null)
                                resultHandler.accept(result.value);
                            return;
                        case STOP:
                            return;
                    }
                }

                // Если дошли до конца без RETURN
//                if (resultHandler != null && result != null && result.value != null)
                // result.value == null - реальный и возможный случай, тоже результат
                if (resultHandler != null && result != null)
                    resultHandler.accept(result.value);

            } catch (Throwable t) {
                if (errorHandler != null)
                    errorHandler.accept(t);
            } finally {
                this.inProgress = false;
            }
        });
    }

    // === Step context ===
    public static class StepContext<R> {
        private final AsyncSequence<R> sequence;

        StepContext(AsyncSequence<R> seq) {
            this.sequence = seq;
        }

        public StepResult<R> next() {
            return StepResult.continueNext();
        }

        public StepResult<R> returnValue(R value) {
            return StepResult.returnValue(value);
        }

        public StepResult<R> stop(String reason) {
            System.out.println("Sequence stopped: " + reason);
            return StepResult.stop();
        }
    }

    // === Step result ===
    public static class StepResult<R> {
        enum Status { CONTINUE, RETURN, STOP }
        final Status status;
        final R value;

        private StepResult(Status status, R value) {
            this.status = status;
            this.value = value;
        }

        public static <R> StepResult<R> continueNext() {
            return new StepResult<>(Status.CONTINUE, null);
        }

        public static <R> StepResult<R> returnValue(R value) {
            return new StepResult<>(Status.RETURN, value);
        }

        public static <R> StepResult<R> stop() {
            return new StepResult<>(Status.STOP, null);
        }
    }
}