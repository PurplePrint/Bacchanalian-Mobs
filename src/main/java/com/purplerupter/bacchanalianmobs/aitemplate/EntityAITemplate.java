package com.purplerupter.bacchanalianmobs.aitemplate;

import com.purplerupter.bacchanalianmobs.aaalib.util.enumutils.NamedEnum;
import com.purplerupter.bacchanalianmobs.aiutils.target.LawfulTarget;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.World;

import javax.annotation.Nullable;
import java.util.HashSet;
import java.util.Random;
import java.util.Set;

public abstract class EntityAITemplate extends EntityAIBase {

    protected final EntityLiving entity;
    protected final World world;
    protected final MinecraftServer server;

    protected final Random random;

    @Nullable
    protected EntityLivingBase attackTarget = null;

//    // TODO убедиться, действительно ли нужно кешировать shouldExecute()
//    private int shouldExecuteTimer = INVALID_SHOULD_EXECUTE_TIMER;
//    private static final int INVALID_SHOULD_EXECUTE_TIMER = Integer.MIN_VALUE;
//    protected boolean shouldExecuteCached = false;
////    private boolean skipShouldExecuteCache = true;

    private int shouldContinueExecutingTimer = 0;
    protected boolean shouldContinueExecutingCached = true;

    private boolean resetOnNextTick = false;

    protected void resetOnNextTick() {
        this.resetOnNextTick = true;
    }

    protected void resetOnNextTick_ServerSync() {
        this.server.addScheduledTask(
                this::resetOnNextTick
        );
    }

    protected int tickTimerAll = 0;
    protected int tickTimerMain = 0;
    protected int tickTimerWait = 0;
//    @Deprecated
//    protected int tickTimerIdle = 0; // TODO если задача idle (выключена), невозможно выполнить код, который будет тикать счётчик.
    protected long timestampIdleStart = -1;

    private byte taskState = TASK_STATE_UNDEFINED;
    private static final byte TASK_STATE_UNDEFINED = Byte.MIN_VALUE;

    public static final byte TASK_STATE_ACTIVE = 1;
    public static final byte TASK_STATE_WAIT = 2; // ИИ задача активна, но ожидает
    public static final byte TASK_STATE_IDLE = 3;
    public static final byte TASK_STATE_DISABLED = 5; // ИИ задача не выполняется - 'shouldContinueExecuting()' вернул false
//    public static final byte TASK_STATE_ACTION_CAN_DO = 11; // 11 == Активна; Главное действие МОЖЕТ быть выполнено
//    public static final byte TASK_STATE_ACTION_MUST_DO = 13; // 13 == Активна; Главное действие ДОЛЖНО быть выполнено
//    public static final byte TASK_STATE_ACTION_MUST_NOT_DO = 16; // 16 == Активна; Главное действие НЕ МОЖЕТ быть выполнено
    public static final byte TASK_STATE_WAIT_FOR_ASYNC_RESULT = 20; // Задача ожидает завершения асинхронных вычислений результата

    protected LifeCyclePhase phase = LifeCyclePhase.defaultPhase();

    protected enum LifeCyclePhase {
        WAITING_FOR_START,
        PREPARATION,
        ACTION,
        ACTION_PRE,
        ACTION_POST,
        COMPLETION,
        COOLDOWN,

        FAILURE_ACTION,
        FAILURE_ACTION_PRE,
        FAILURE_ACTION_POST,

        ALT_ACTION,
        ALT_ACTION_PRE,
        ALT_ACTION_POST,

        FALLBACK_ACTION,
        FALLBACK_ACTION_PRE,
        FALLBACK_ACTION_POST,
        ;

        public static LifeCyclePhase defaultPhase() {
            return WAITING_FOR_START;
        }
    }

    protected void updateTaskPhase(final LifeCyclePhase phase) {
        this.phase = phase;
    }

    private void markAsIdle() {
        this.timestampIdleStart = this.world.getTotalWorldTime();
    }

    private void resetIdleTimestamp() {
        this.timestampIdleStart = -1;
    }

    protected int getIdleTime() {
        return (int) (this.world.getTotalWorldTime() - this.timestampIdleStart);
    }

    /**
     * Индивидуальное значение для каждого класса-наследника.
     */
    public abstract int getTaskPriority();

    /**
     * Mutex задаётся вручную в каждой ИИ задаче.
     * Чтобы не использовать mutex - нужно оставить '0'.
     * @return 0
     */
    public abstract int getMutexBit();

    /**
     * Индивидуальное значение для каждого класса-наследника.
     * Потому что частота обновления shouldContinueExecuting() может различаться в разных задачах
     * (адаптация под разные цели).
     */
    public abstract int shouldContinueUpdateInterval();

    public int getDefaultShouldContinueInterval() {
        return Default.getDefaultShouldContinueInterval();
    }

    public EntityAITemplate(final EntityLiving entity) {
        this(entity, entity.getEntityWorld(), entity.getRNG());
    }

    public EntityAITemplate(final EntityLiving entity, final World world, final Random random) {
        this.entity = entity;
        this.world = world;
        this.server = entity.getServer();
        this.random = random;

        if (this.getMutexBit() != 0) {
            this.setMutexBits(this.getMutexBit());
        }
    }


    /**
     * Если shouldExecute() вызывается слишком часто - будет использован кэш предыдущего вычисления,
     * периодически обновляемый новым результатом
     */
    @Override
    public boolean shouldExecute() {
//        return this.shouldExecuteCached;

//        /*
//        При первом запуске, или после сброса задачи, не нужно использовать кэш - результат да/нет вычисляется напрямую.
//         */
//        if (skipShouldExecuteCache()) {
//            return this.shouldExecuteCustom();
//        }
//
//        updateShouldExecuteCachedIfTimer();
//
//        updateTaskState(this.shouldExecuteCached);
//        return this.shouldExecuteCached;

        // TODO сдаюсь. Нужно придумать что-то лучше, или отказаться от этой идеи
//        return this.shouldExecuteCustom();
//        final boolean result = this.shouldExecuteCustom();
        boolean result;
        try {
            result = this.shouldExecuteCustom();
        } catch (Exception e) {
            result = false;
            printException(e, MethodName.SHOULD_EXECUTE);
        }

        if (!result) {
            this.failedToStart();
        }
        return result;
    }

    private void failedToStart() {
        this.markAsIdle();
        this.resetAllCounters();
    }

//    private boolean getShouldExecuteCached() {
////        if (this.shouldExecuteTimer == 0) {
////            return true;
////        }
//
//        return this.shouldExecuteCached;
//    }

//    private boolean skipShouldExecuteCache() {
////        return this.shouldExecuteTimer == 0;
//        return this.shouldExecuteTimer == INVALID_SHOULD_EXECUTE_TIMER;
//    }

//    private void updateShouldExecuteCachedIfTimer() {
//        if (this.shouldExecuteTimer >= this.shouldExecuteUpdateInterval()) {
//            updateShouldExecuteCached();
//        }
//    }

//    private void updateShouldExecuteCached() {
//        this.shouldExecuteTimer = 0;
//        this.shouldExecuteCached = this.shouldExecuteCustom();
//    }

//    /**
//     * Интервал, как часто обновлять кэшированное значение для метода shouldExecute().
//     */
////    public abstract int shouldExecuteUpdateInterval();
//    @Deprecated
//    public int shouldExecuteUpdateInterval() {
//        return this.getDefaultShouldExecuteInterval();
//    }

//    public int getDefaultShouldExecuteInterval() {
//        return Default.getDefaultShouldExecuteInterval();
//    }

//    private void callShouldExecuteUpdate() {
//        this.shouldExecuteCached = this.shouldExecuteCustom();
//    }

    /**
     * Этот метод используется в ИИ задачах вместо shouldExecute(), его и нужно переопределять при разработке своих задач.
     */
    public abstract boolean shouldExecuteCustom();

    public boolean defaultShouldExecute() {
        return shouldExecuteByLawfulTarget();
    }

    private boolean shouldExecuteByLawfulTarget() {
        return this.lawfulAttackTarget(true);
    }

    public boolean defaultShouldContinue() {
//        return this.fastProtection();
        return this.lawfulAttackTarget(true);
    }


    @Override
    public boolean shouldContinueExecuting() {
        this.shouldContinueExecutingTimer++;

        if (this.resetOnNextTick) {
            return false;
        }

        if (this.shouldUpdateShouldContinueCached()) {
            this.callShouldContinueCachedUpdate();
        }

//        return this.shouldContinueExecutingCached;

        final boolean result = this.shouldContinueExecutingCached;
        updateTaskState(result);
        return result;
    }

    private boolean shouldUpdateShouldContinueCached() {
        return this.shouldContinueExecutingTimer % this.shouldContinueUpdateInterval() == 0;
    }

    private void callShouldContinueCachedUpdate() {
        try {
            this.shouldContinueExecutingCached = this.updateShouldContinue();
        } catch (Exception e) {
            this.shouldContinueExecutingCached = false;
            printException(e, MethodName.SHOULD_CONTINUE);
        }
    }

    /**
     * Непосредственно boolean, решающий следует или не следует продолжать выполнение задачи (shouldContinueExecuting).
     * Переопределение в каждом классе-наследнике,
     * потому что у каждой задачи свои собственные условия для shouldContinueCached().
     * @return this.shouldContinueExecutingCached
     */
    public abstract boolean updateShouldContinue();

    @Override
    public final void startExecuting() {
        this.startExecutingBase();
        this.startExecutingCustom();
    }

    @Override
    public final void updateTask() {
        this.updateTaskBase();

        try {
            this.updateTaskCustom();
        } catch (Exception e) {
            printException(e, MethodName.UPDATE_TASK);
        }
    }

    // TODO rename
    protected boolean fastProtection() {
        // TODO излишне частые вызовы '.isEntityAlive()' это излишне частое обращение к EntityDataManager,
        //  это может сказаться на производительности, если код хранилища не быстрый.
        return this.entity != null && this.attackTarget != null && this.attackTarget.isEntityAlive();
    }

    @Override
    public final void resetTask() {
        this.resetTaskBase();

        try {
            this.resetTaskCustom();
        } catch (Exception e) {
            // TODO add good debug
            printException(e, MethodName.RESET_TASK);
        }
    }


    /**
     * Basic logic from parent for startExecuting()
     */
    private void startExecutingBase() {
        this.resetAllCounters();
        this.resetAllFields();
//        this.enableShouldExecuteCache();
        this.taskState = TASK_STATE_ACTIVE;
        this.resetIdleTimestamp();
    }

    /**
     * Basic logic from parent for updateTask()
     */
    private void updateTaskBase() {
        this.tickCounters();
    }

    private void tickCounters() {
        // TODO Как определить, активна ли задача сейчас или нет?

        this.tickTimerAll++;

//        tickShouldExecuteTimer();

        if (this.isTaskActive()) {
            this.tickTimerMain++;

        } else if (this.isTaskWaiting()) {
            this.tickTimerWait++;
        }
    }

//    private void tickShouldExecuteTimer() {
//        // TODO нужно ли?
////        /*
////        Кэшированное значение для shouldExecute() обновляется именно здесь (метод вызывается в updateTask()),
////        потому что сам shouldExecute() вызывается слишком редко и нестабильно, полагаться на него нельзя.
////         */
////        this.shouldExecuteTimer++;
////        if (this.shouldExecuteTimer % this.shouldExecuteUpdateInterval() == 0) {
////            this.callShouldExecuteUpdate();
////        }
//
//        this.shouldExecuteTimer++;
//    }

    /**
     * Basic logic from parent for resetTask()
     */
    private void resetTaskBase() {
        this.resetLifeCycleData();
        this.resetAllFields();
        this.resetAllCounters();
        this.resetTaskState();
//        this.resetShouldExecuteTimer();
        this.markAsIdle();
    }

    // TODO объединить с другим методом?
    public void resetLifeCycleData() {
        this.resetOnNextTick = false;
    }

    public void resetAllFields() {
        this.attackTarget = null;
    }

//    private void enableShouldExecuteCache() {
//        this.skipShouldExecuteCache = false;
//    }

    public void resetAllCounters() {
//        this.shouldExecuteTimer = 0;
        this.shouldContinueExecutingTimer = 0;
//        this.tickTimerAll = 0;
        this.resetTimerAll();
        this.tickTimerMain = 0;
        this.tickTimerWait = 0;
//        this.tickTimerIdle = 0;
    }

    public void resetTimerAll() {
        this.tickTimerAll = 0;
    }

    public void resetTaskState() {
//        this.shouldExecuteCached = false;
        this.shouldContinueExecutingCached = true;
        this.taskState = TASK_STATE_UNDEFINED;
    }

//    private void resetShouldExecuteTimer() {
////        this.skipShouldExecuteCache = true;
////        this.shouldExecuteTimer = 0;
////        this.shouldExecuteTimer = INVALID_SHOULD_EXECUTE_TIMER;
//    }


    /**
     * Все три метода ниже должны быть переопределены в каждом классе-наследнике,
     * чтобы обратить внимание: нужно добавлять свой код именно сюда, а не переопределять
     * непосредственные методы из EntityAIBase, которые уже переопределены, чтобы вызывать и 'Basic'- и 'Custom'-логику.
     */

    protected abstract void startExecutingCustom();

    protected abstract void updateTaskCustom();

    protected abstract void resetTaskCustom();


    private boolean isTaskActive() {
        return this.taskState == TASK_STATE_ACTIVE;
    }

    private boolean isTaskIdle() {
        return this.taskState == TASK_STATE_IDLE;
    }

    private boolean isTaskWaiting() {
        return this.taskState == TASK_STATE_WAIT;
    }


    protected boolean lawfulAttackTarget() {
        return lawfulAttackTarget(false);
    }

    protected boolean lawfulAttackTarget(final boolean updateField) {
        if (this.entity == null) {
            return false;
        }

        final @Nullable EntityLivingBase target = this.entity.getAttackTarget();
        if (updateField) {
            this.attackTarget = target;
        }

        return lawfulEntityAsTarget(target);
    }

    protected boolean lawfulEntityAsTarget(final @Nullable EntityLivingBase entity) {
        return LawfulTarget.lawfulTarget(entity);
    }


    private void updateTaskState(final boolean shouldRun) {
        if (shouldRun) {

        } else {
            changeTaskStateToDisabled();
        }
    }

//    private void changeTaskStateToIdle() {
//        this.taskState = TASK_STATE_IDLE;
//    }

    private void changeTaskStateToDisabled() {
        this.taskState = TASK_STATE_DISABLED;
    }


    private static Set<String> alreadyPrintedTasks = new HashSet<>();
    private static Set<String> alreadyPrintedExceptions = new HashSet<>();

    private void printException(Exception exception, MethodName methodName) {
        System.err.println("An Exception " + exception.getClass().getSimpleName()
                + " occurs in the " + methodName.getActualName()
                + " method of an entity's AI task " + this.getClass().getSimpleName()
                + ". Affected entity: " + this.entity
        );
        if (!alreadyPrintedTasks.contains(this.getClass().getSimpleName())
                || !alreadyPrintedExceptions.contains(exception.getClass().getSimpleName())
        ) {
            alreadyPrintedTasks.add(this.getClass().getSimpleName());
            alreadyPrintedExceptions.add(exception.getClass().getSimpleName());
            exception.printStackTrace();
        }
    }

    private enum MethodName implements NamedEnum {
        SHOULD_EXECUTE("shouldExecute"),
        SHOULD_CONTINUE("shouldContinueExecuting"),
        UPDATE_TASK("updateTask"),
        RESET_TASK("resetTask"),
        ;

        private final String name;

        MethodName(final String name) {
            this.name = name;
        }

        @Override
        public String getActualName() {
            return this.name;
        }
    }


    public static final class Default {

        public static int getDefaultShouldExecuteInterval() {
            return 20;
        }

        public static int getDefaultShouldContinueInterval() {
            return 20;
        }
    }
}