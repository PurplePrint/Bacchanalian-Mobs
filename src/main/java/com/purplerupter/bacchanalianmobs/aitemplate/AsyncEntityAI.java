package com.purplerupter.bacchanalianmobs.aitemplate;

import com.purplerupter.bacchanalianmobs.BacchanalianMobs;
import com.purplerupter.bacchanalianmobs.aaalib.cache.data.world.WorldImitation;
import com.purplerupter.bacchanalianmobs.aaalib.event.WorldLoadEventHandler;
import com.purplerupter.bacchanalianmobs.aaalib.provider.entity.EntityLivingDataProvider;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import net.minecraft.entity.EntityLiving;

import java.util.*;

public abstract class AsyncEntityAI extends EntityAITemplate {

    protected boolean asyncMode;
    public void executeTask(final Runnable task) {
        if (this.asyncMode) {
            BacchanalianMobs.getExecutor().submitBatch(task);
        } else {
            this.world.getMinecraftServer().addScheduledTask(task);
        }
    }

    protected final WorldImitation worldImitation;
    protected final EntityLivingDataProvider entityDataProvider;

    private short dataContainerIndex = 0;
    short getDataContainerIndex() {
        return this.dataContainerIndex++;
    }
//    private final Set<AsyncDataContainer<?>> allContainers = new HashSet<>();
    private final Int2ObjectOpenHashMap<AsyncDataContainer<?>> allContainers = new Int2ObjectOpenHashMap<>();

    private short groupIndex = 0;
    short getGroupIndex() {
        return this.groupIndex++;
    }
    private final Set<DataActionGroup> allGroups = new HashSet<>();

    /**
     * Хранилище всех 'waiting tasks' (Runnable-задач, выполняемых в фоне, пока группа занята вычислением своих данных).
     * Предполагается, что одна и та же Runnable-задача может использоваться в нескольких группах,
     * поэтому эта структура данных - 'Map', чтобы брать несколько раз один и тот же Runnable по одному ключу.
     */
    private final Int2ObjectOpenHashMap<Runnable> allWaitingTasks = new Int2ObjectOpenHashMap<>();
    private int waitingTasksIndex = 0;

    protected Runnable getStoredWaitingTask(final int runnableID) {
        return this.allWaitingTasks.get(runnableID);
    }

    private final Set<Runnable> waitingTasksReusable = Collections.newSetFromMap(new IdentityHashMap<>());

    public AsyncEntityAI(final EntityLiving entity, final boolean asyncMode) {
        super(entity);

        this.asyncMode = asyncMode;
        this.entityDataProvider = EntityLivingDataProvider.getProvider(entity);
        this.worldImitation = WorldLoadEventHandler.getWorldImitation(this.world);

        createGroupsAndContainers(this.allContainers, this.allWaitingTasks, this.allGroups);
    }

    /**
     * Разработчик асинхронной ИИ задачи должен переопределить этот метод и в нём создать необходимые данные:
     * @param containers - хранилище всех Контейнеров в этой ИИ задаче
     * @param waitingTasks - хранилище всех фоновых задач в этой ИИ задаче
     * @param groups - хранилище всех Групп в этой ИИ задаче
     */
    protected abstract void createGroupsAndContainers(
            final Int2ObjectOpenHashMap<AsyncDataContainer<?>> containers,
            final Int2ObjectOpenHashMap<Runnable> waitingTasks,
            final Set<DataActionGroup> groups
    );

    /**
     * @param task можно назначить повторно в несколько групп, используя
     * @return ключ, присвоенный этой Runnable.
     */
    protected int addWaitingTaskToStorage(final Runnable task) {
        final int index = this.waitingTasksIndex++;
        this.allWaitingTasks.put(index, task);
        return index;
    }


    public Runnable concatTasks(final Collection<Runnable> tasks) {
        return () -> {
            for (final Runnable task : tasks) {
                task.run();
            }
        };
    }

    public Runnable concatTasks(final Runnable[] tasks) {
        return () -> {
            for (final Runnable task : tasks) {
                task.run();
            }
        };
    }

//    public Set<Runnable> getRunnableSet() {
//        return Collections.newSetFromMap(new IdentityHashMap<>());
//    }


    @Override
    protected final void updateTaskCustom() {
        boolean anyWait = false;
//        final Set<ImprovedRunnable> waitingTasks = Collections.newSetFromMap(new IdentityHashMap<>());
//        for (final AsyncDataContainer<?> container : this.allContainers) {
        for (final DataActionGroup group : this.allGroups) {
            if (group.dataIsNotInitialized()) {
                /*
                Если данные ещё не были инициализированы (начало работы, или после сброса),
                паузы быть не должно (иначе будет бесконечный цикл).
                 */
                continue;
            }
            if (group.waitingForCompletion()) {
                if (!anyWait)
                    anyWait = true;
                waitingTasksReusable.add(group.getWaitingTask());
            }
        }

        for (final Runnable waitingTask : waitingTasksReusable) {
            // TODO mutex
            waitingTask.run();
        }
        waitingTasksReusable.clear();

        if (anyWait) {
            return;
        }

        this.updateTask_Custom_Child();
    }

    /**
     * Повторение одного и того же названия с разницей лишь в подчёркивании - весьма небрежно,
     * но я не знаю, как сделать лучше.
     * И EntityAITemplate, и AsyncEntityAI - оба класса разделяют метод updateTask() на "базовую" часть,
     * недоступную для вмешательств и выполняемую раньше, и "кастомную" часть, выполняемую позже, которую нужно переопределить.
     */
    protected abstract void updateTask_Custom_Child();


    @Override
    protected final void resetTaskCustom() {
        for (final AsyncDataContainer<?> container : this.allContainers.values()) {
            container.resetContainerIfAllowed();
        }

        this.resetTask_Custom_Child();
    }

    protected abstract void resetTask_Custom_Child();
}