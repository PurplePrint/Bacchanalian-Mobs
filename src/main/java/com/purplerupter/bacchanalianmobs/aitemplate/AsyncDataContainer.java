package com.purplerupter.bacchanalianmobs.aitemplate;

import com.purplerupter.bacchanalianmobs.aaalib.cache.manager.main.EnumDataLifespanMode;

import javax.annotation.Nullable;
import java.util.function.Consumer;
import java.util.function.Supplier;

import static com.purplerupter.bacchanalianmobs.BacchanalianMobs.getExecutor;

//public class AsyncDataContainer<T> implements IDataContainer<T> {
public class AsyncDataContainer<T> {
    public static final byte NO_VALUE_IS_COMPLETE = 5;
    public static final byte NEW_VALUE_COMPLETED = 10;
    public static final byte PREVIOUS_VALUE_COMPLETED = 15;
    public static final byte BOTH_VALUES_ARE_COMPLETE = 20;

    public static final long INVALID_TIMESTAMP = Long.MIN_VALUE;

    private volatile T value = null;
    private volatile long valueCompletionTime = 0;
    private volatile T previousValue = null;
    private volatile long previousValueCompletionTime = 0;
//    private volatile boolean updating;

//    public T getData() {
//        return this.value;
//    }
//
//    public T getData(final EnumDataLifespanMode dataLifespanMode) {
//        if (recentlyEnoughForCurrentValue(dataLifespanMode)) {
//            return this.value;
//        } else {
//
//        }
//    }

    final Supplier<T> supplier;

    private volatile byte completionState = 0;
    private final EnumDataLifespanMode dataLifespanMode;

//    private final Consumer<T> action; // TODO перенести
//    private final Runnable failureAction; // TODO перенести

    private final AsyncEntityAI aiTask;
//    private final Runnable waitingTask; // TODO перенести
//    private final int mutex; // TODO перенести
    private final boolean resetContainerOnAIReset;

    private final short indexInTask;

    public AsyncDataContainer(
            final AsyncEntityAI aiTask,
//            final Runnable waitingTask, final int mutex,
            final boolean resetContainerOnAIReset,
            final EnumDataLifespanMode dataLifespanMode,
//            final Consumer<T> action,
            final Supplier<T> supplier
//            final @Nullable Runnable failureAction
    ) {
        this.aiTask = aiTask;
        this.indexInTask = this.aiTask.getDataContainerIndex();
//        this.waitingTask = waitingTask;
//        this.mutex = mutex;
        this.resetContainerOnAIReset = resetContainerOnAIReset;

        this.supplier = supplier;
//        this.action = action;
//        this.failureAction = failureAction;

        this.dataLifespanMode = dataLifespanMode;
    }

    public boolean dataIsNotInitialized() {
        return this.valueCompletionTime == 0;
    }

    /**
     * Проверка, ожидает ли контейнер завершение вычисления данных.
     * Если да, то код updateTask() ИИ задачи ставится на паузу, и выполняется фоновая задача, присвоенная этому контейнеру.
     */
    public boolean waitingForCompletion() {
//        return this.valueCompletionTime != Long.MIN_VALUE && this.valueCompletionTime != 0;
        return validTimeStamp(this.valueCompletionTime);
    }

    private boolean validTimeStamp(final long timeStamp) {
        return timeStamp != INVALID_TIMESTAMP && timeStamp != 0;
    }

    private boolean recentlyEnoughForCurrentValue() {
        return recentlyEnoughForCurrentValue(this.dataLifespanMode);
    }

    /**
     * Проверка, насколько давно было обновление данных (текущее значение).
     * Если обновление данных было недавно - новое обновление не нужно.
     */
    private boolean recentlyEnoughForCurrentValue(final EnumDataLifespanMode frequencyMode) {
//        if (this.valueCompletionTime == 0 || this.valueCompletionTime == Long.MIN_VALUE) {
        if (!validTimeStamp(this.valueCompletionTime)) {
            return false;
        }
        return getCurrentTime() - this.valueCompletionTime <= EnumDataLifespanMode.getIntervalForMode(frequencyMode);
    }

    private boolean recentlyEnoughForPreviousValue() {
        return recentlyEnoughForPreviousValue(this.dataLifespanMode);
    }

    /**
     * Проверка, насколько давно было обновление данных (предыдущее значение).
     * Если обновление данных было недавно - новое обновление не нужно.
     */
    private boolean recentlyEnoughForPreviousValue(final EnumDataLifespanMode frequencyMode) {
//        if (this.previousValueCompletionTime == 0 || this.previousValueCompletionTime == Long.MIN_VALUE) {
        if (!validTimeStamp(this.previousValueCompletionTime)) {
            return false;
        }
        return getCurrentTime() - this.previousValueCompletionTime <= EnumDataLifespanMode.getIntervalForMode(frequencyMode);
    }

    /**
     * Для использования в DataActionGroup
     */
    public T supplyData() {
        if (recentlyEnoughForCurrentValue()) {
            return this.value;
        }

        try {
            return supplier.get();

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

//    /**
//     * Запросить обновление данных (нормальный режим - обновление произойдёт в любом случае).
//     */
////    public void requestUpdate_Force(final Supplier<T> supplier) {
//    public void requestUpdate_Force() {
//        if (this.updating)
//            return;
//
//        update(this.supplier);
//    }

//    public void requestUpdate_Lazy() {
//        requestUpdate_Lazy(this.supplier, this.dataLifespanMode);
//    }

//    /**
//     * Запросить обновление данных (ленивый режим - обновление произойдёт только если
//     * последнее обновление было слишком давно).
//     */
//    public void requestUpdate_Lazy(final Supplier<T> supplier, final EnumDataLifespanMode requiredMode) {
//        if (this.updating)
//            return;
//
//        if (recentlyEnoughForCurrentValue(requiredMode) || recentlyEnoughForPreviousValue(requiredMode)) {
//            return;
//        }
//
//        update(supplier);
//    }

//    private void update(final Supplier<T> supplier) {
//        update(supplier);
//    }

//    /**
//     * Обновить данные (this.value): Предоставленный supplier будет запущен асинхронно, и его результат, по готовности,
//     * будет сохранён в поле контейнера. Текущее значение будет сохранено как предыдущее,
//     * временные метки и состояние контейнера обновятся.
//     */
////    private void update(final Supplier<T> supplier) {
//    private void update(final Supplier<T> supplier) {
////        if (this.updating)
////            return;
//        this.updating = true;
//        updatePreviousValue();
//        clearCurrentValue();
//        updateCompletionState();
//
//        getExecutor().submitBatch(() -> {
//            try {
//                T result = supplier.get();
//                updateValue(result);
//                updateCompletionState();
//
////                action.accept(result);
//
//            } catch (Exception e) {
//                e.printStackTrace();
////                failureAction.run();
//
//            } finally {
//                this.updating = false;
//            }
//        });
//    }

    private void updatePreviousValue() {
        this.previousValue = this.value;
        this.previousValueCompletionTime = this.valueCompletionTime;
    }

    private void clearCurrentValue() {
        this.value = null;
        // Обозначает, что данные в процессе обновления
        this.valueCompletionTime = INVALID_TIMESTAMP;
    }

    private void updateValue(final T newValue) {
        this.value = newValue;
        this.valueCompletionTime = getCurrentTime();
    }

    private long getCurrentTime() {
        return System.currentTimeMillis();
    }

    private void updateCompletionState() {
        if (this.previousValue != null && this.value != null) {
            this.completionState = BOTH_VALUES_ARE_COMPLETE;
            return;
        }

        if (this.previousValue != null && this.value == null) {
            this.completionState = PREVIOUS_VALUE_COMPLETED;
            return;
        }

        if (this.value != null) {
            this.completionState = NEW_VALUE_COMPLETED;
            return;
        }

        if (this.previousValue == null && this.value == null) {
            this.completionState = NO_VALUE_IS_COMPLETE;
            return;
        }
    }


//    public Runnable getWaitingTask() {
//        return this.waitingTask;
//    }

//    public ImprovedRunnable getWaitingTask_Encapsulate() {
//        return ImprovedRunnable.obtain(this.waitingTask);
//    }

    @Nullable
    public T getValue() {
        return this.value;
    }

    @Nullable
    public T getPreviousValue() {
        return this.previousValue;
    }


    public void resetContainerIfAllowed() {
        if (this.resetContainerOnAIReset) {
            resetContainer();
        }
    }

    public void resetContainer() {
        this.value = null;
        this.valueCompletionTime = 0;
        this.previousValue = null;
        this.previousValueCompletionTime = 0;
        this.completionState = 0;
    }


    @Override
    public boolean equals(final Object obj) {
        if (this == obj)
            return true;
        if (obj == null || this.getClass() != obj.getClass())
            return false;

        final AsyncDataContainer<?> that = (AsyncDataContainer<?>) obj;
        return this.value.getClass() == that.value.getClass()
                && this.aiTask.getClass() == that.aiTask.getClass()
                && this.indexInTask == that.indexInTask;
    }

    @Override
    public int hashCode() {
        return this.indexInTask;
    }
}