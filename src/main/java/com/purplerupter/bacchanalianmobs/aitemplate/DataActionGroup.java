package com.purplerupter.bacchanalianmobs.aitemplate;

import com.purplerupter.bacchanalianmobs.pathfinding.ExtendedPath;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;

public class DataActionGroup {
    private final int index;

    private final AsyncEntityAI hostReference;
    public AsyncEntityAI getHostReference() {
        return this.hostReference;
    }

    private final Runnable waitingTask;

//    private final Int2ObjectOpenHashMap<AsyncDataContainer<?>> containers = new Int2ObjectOpenHashMap<>();
//    @SuppressWarnings("unchecked")
//    public <T> AsyncDataContainer<T> getContainer(final int id) {
//        return (AsyncDataContainer<T>) containers.get(id);
//    }

    private final Map<Class<?>, AsyncDataContainer<?>> containers = new HashMap<>();

    public <T> void registerContainer(Class<T> type, AsyncDataContainer<T> container) {
        containers.put(type, container);
    }

    @SuppressWarnings("unchecked")
    public <T> AsyncDataContainer<T> getContainer(Class<T> type) {
        return (AsyncDataContainer<T>) containers.get(type);
    }

    private Runnable test = () -> {
        whenReady(
                this,
                this.getContainer(Integer.class),
                this.getContainer(ExtendedPath.class),
                (result2) -> {
                    System.out.println("Number: " + result2.a());
                    System.out.println("Path: " + result2.b());
                }
        );
    };

    public DataActionGroup(final AsyncEntityAI hostReference, final Runnable waitingTask) {
        this.index = hostReference.getGroupIndex();
        this.hostReference = hostReference;
        this.waitingTask = waitingTask;
    }

    public DataActionGroup(final AsyncEntityAI hostReference, final Runnable... waitingTasks) {
        this(
                hostReference,
                hostReference.concatTasks(waitingTasks)
        );
    }

    public boolean dataIsNotInitialized() {
        for (final AsyncDataContainer<?> container : this.containers.values()) {
            if (container.dataIsNotInitialized()) {
                return true;
            }
        }

        return false;
    }

    public boolean waitingForCompletion() {
        for (final AsyncDataContainer<?> container : this.containers.values()) {
            if (container.waitingForCompletion()) {
                return true;
            }
        }

        return false;
    }

    public Runnable getWaitingTask() {
        return this.waitingTask;
    }


    @Override
    public int hashCode() {
        return this.index;
    }

//    @Override
//    public boolean equals(final Object obj) {
//        return this == obj;
//    }


    public static  <A> void whenReady(
            final DataActionGroup dataAction,
            AsyncDataContainer<A> a,
            Consumer<ConsumerBoilerPlate.Result1<A>> action
    ) {
        dataAction.getHostReference().executeTask(() -> {
            A valA = a.supplyData();
            action.accept(new ConsumerBoilerPlate.Result1<>(valA));
        });
    }

    public static  <A, B> void whenReady(
//            final AsyncEntityAI hostReference,
            final DataActionGroup dataAction,
            AsyncDataContainer<A> a,
            AsyncDataContainer<B> b,
            Consumer<ConsumerBoilerPlate.Result2<A, B>> action
    ) {
        dataAction.getHostReference().executeTask(() -> {
            // Всё выполняется в одном фоне, последовательно
            A valA = a.supplyData();
            B valB = b.supplyData();
            action.accept(new ConsumerBoilerPlate.Result2<>(valA, valB));
        });
    }

    // TODO cleanroom-only mod, modern java features
//    public record Result2<A, B>(A a, B b) {}
}