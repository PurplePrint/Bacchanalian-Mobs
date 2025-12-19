package com.purplerupter.bacchanalianmobs.reaching.ai;

import com.purplerupter.bacchanalianmobs.BacchanalianMobs;
import com.purplerupter.bacchanalianmobs.aaa.ValidPath;
import com.purplerupter.bacchanalianmobs.aaalib.debug.Crash;
import com.purplerupter.bacchanalianmobs.aaalib.event.WorldLoadEventHandler;
import com.purplerupter.bacchanalianmobs.aaalib.util.enumutils.SerializableEnum;
import com.purplerupter.bacchanalianmobs.ai.TaskReseter;
import com.purplerupter.bacchanalianmobs.aitemplate.EntityAITemplate;
import com.purplerupter.bacchanalianmobs.etc.datastorage.CustomMobBreaking;
import com.purplerupter.bacchanalianmobs.etc.datastorage.CustomMobPillarBreaking;
import com.purplerupter.bacchanalianmobs.etc.datastorage.CustomMobPillaring;
import com.purplerupter.bacchanalianmobs.etc.datastorage.features.CustomJumpOverPit;
import com.purplerupter.bacchanalianmobs.pathfinding.ExtendedPath;
import com.purplerupter.bacchanalianmobs.pathfinding.ExtendedPathPoint;
import com.purplerupter.bacchanalianmobs.pathfinding.ICustomNavigator;
import com.purplerupter.bacchanalianmobs.pathfinding.newattempt.PurpleNavigateGround;
import com.purplerupter.bacchanalianmobs.reaching.main.EnumReachTargetAI;
import com.purplerupter.bacchanalianmobs.reaching.main.IReachingMethod;
import com.purplerupter.bacchanalianmobs.transport.config.TransportConfig;
import it.unimi.dsi.fastutil.ints.Int2ByteOpenHashMap;
import it.unimi.dsi.fastutil.ints.Int2FloatOpenHashMap;
import it.unimi.dsi.fastutil.ints.Int2IntOpenHashMap;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.pathfinding.Path;
import net.minecraft.pathfinding.PathNavigate;
import net.minecraft.pathfinding.PathNavigateGround;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.IBlockAccess;
import net.minecraftforge.common.DimensionManager;

import javax.annotation.Nullable;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;

import static com.purplerupter.bacchanalianmobs.aaalib.util.AsyncMCUtils.serverSynchronizedConsumer;
import static com.purplerupter.bacchanalianmobs.aaalib.util.AsyncMCUtils.serverSynchronizedRunnable;
import static com.purplerupter.bacchanalianmobs.reaching.ReachingTaskSelectionLogic.selectReachingAI;

public class AdvancedReachingAI extends EntityAITemplate {

    public static final String TARGETS_REACHING_STATE = BacchanalianMobs.NBT_PREFIX + "TargetsReachingState";

    protected final List<IReachingMethod> reachingAIs = new ArrayList<>();

    public void addReachingMethod(final IReachingMethod method) {
        this.reachingAIs.add(method);
    }

    protected final Set<EnumReachTargetAI> availableAIs;

    public final @Nullable CustomMobBreaking breaking;
    public final @Nullable CustomMobPillaring pillaring;
    public final @Nullable TransportConfig transport;
    public final @Nullable CustomJumpOverPit jumpOverPit;
    public final @Nullable CustomMobPillarBreaking pillarBreaking;

    private final PathNavigate navigator;
    private final ICustomNavigator customNavigator;

    /*
    Более гибкий способ нелинейного начисления успешных/неудавшихся попыток поиска пути.
     */
//    protected float reachabilityConfidence = 0.0F; // от -1.0 (недостижимо) до +1.0 (достижимо)
    // Индивидуально для каждого Entity, на основе их ID
    protected Int2FloatOpenHashMap reachabilityConfidenceMap = new Int2FloatOpenHashMap(); // от -1.0 (недостижимо) до +1.0 (достижимо)
    public static final float confidence_min = -1.0F;
    public static final float confidence_max = 1.0F;
    public static final float confidence_default = 0.0F;
    public static final float confidence_increase = 0.1F;
    public static final float confidence_decrease = -0.2F;
    public static final float confidence_to_fail = -0.8F;

    /*
    Интервалы и таймеры - в тиках (20 тиков к 1 секунде)
     */
    private final int pathCheckInterval;
    private static final int pathCheckIntervalDefault = 40;
    private final int normalPathFindInterval;
    private static final int normalPathFindIntervalDefault = 20;

    private final Int2IntOpenHashMap pathToEntitiesHash = new Int2IntOpenHashMap();
//    private final IntOpenHashSet nullPathToEntities = new IntOpenHashSet();

    private int targetIDPrevious = INVALID_TARGET_ID;
    private int targetIDCurrent = INVALID_TARGET_ID;
    private static final int INVALID_TARGET_ID = Integer.MIN_VALUE;

    @Nullable
    protected EnumReachTargetAI selectedReaching = null;
    protected final Set<EnumReachTargetAI> turnedOffMethods = EnumSet.noneOf(EnumReachTargetAI.class);

    public void selectReachingMethod(final EnumReachTargetAI method) {
//        // TODO remove debug
//        System.out.println("Select Reaching method - " + method);
        this.selectedReaching = method;
    }

    public boolean isThisReachingMethodAllowed(IReachingMethod method) {
        return isThisReachingMethodAllowed(method.getVariant());
    }

    public boolean isThisReachingMethodAllowed(EnumReachTargetAI method) {
        if (this.turnedOffMethods.contains(method)) {
//            // TODO remove debug
//            System.out.println("huy");
            return false;
        }
//        // TODO remove debug
//        System.out.println("this.selectedReaching: " + this.selectedReaching + " || method: " + method);
        return this.selectedReaching != null && this.selectedReaching == method;
    }

//    protected ReachabilityState reachabilityState = ReachabilityState.defaultState();
    private final Int2ByteOpenHashMap reachabilityStateMap = new Int2ByteOpenHashMap(); // Отдельное значение для каждой сущности (по числовому ID)

    protected enum ReachabilityState implements SerializableEnum {
        REACHABLE,
        UNREACHABLE,
        UNDEFINED,
        ;

        public static ReachabilityState defaultState() {
            return UNDEFINED;
        }
    }

    private final IntOpenHashSet unreliableEntities = new IntOpenHashSet();

    private final IntOpenHashSet entitiesWithReachingAlreadyProcessed = new IntOpenHashSet();

    private boolean waitForAsyncReachingCheck = false;
    private boolean asyncReachingResultForDifferentEntity = false;
    private boolean asyncRequestCanceled = false;

    private boolean reachingPermission = true;

    public boolean isReachingAllowed() {
        return this.reachingPermission;
    }

    public AdvancedReachingAI(
            final EntityLiving entity, final Set<EnumReachTargetAI> availableAIs,
            final @Nullable CustomMobBreaking breaking, final @Nullable CustomMobPillaring pillaring, final @Nullable TransportConfig transport,
            final @Nullable CustomJumpOverPit jumpOverPit, final @Nullable CustomMobPillarBreaking pillarBreaking
    ) {
        super(entity);

        this.navigator = entity.getNavigator();
        if (this.navigator instanceof ICustomNavigator) {
            this.customNavigator = (ICustomNavigator) this.navigator;
        } else {
            this.customNavigator = null;
        }

        this.availableAIs = availableAIs;

        this.breaking = breaking;
        this.pillaring = pillaring;
        this.transport = transport;
        this.jumpOverPit = jumpOverPit;
        this.pillarBreaking = pillarBreaking;

        this.pathCheckInterval = pathCheckIntervalDefault; // TODO config
        this.normalPathFindInterval = normalPathFindIntervalDefault; // TODO config
    }

    @Override
    public int getTaskPriority() {
        return 1;
    }

    @Override
    public int getMutexBit() {
        // TODO
//        MutexConstants.REACHING_AND_RELATED
        return 0;
    }

    @Override
    public int shouldContinueUpdateInterval() {
        return 1;
    }

    @Override
    public boolean shouldExecuteCustom() {
        return super.defaultShouldExecute();
    }

    @Override
    public boolean updateShouldContinue() {
        return super.defaultShouldContinue();
    }

    @Override
    public void updateTaskCustom() {
        /*
        Обновлять ID цели в самом начале каждого тика - это важно для всей логики.
         */
        updateTargetID();

        if (this.waitForAsyncReachingCheck
                && this.asyncReachingResultForDifferentEntity) {
            cancelAsyncRequest();
        }

        if (this.asyncRequestCanceled) {
            disableReachingPermission();
            resetAsyncFlags();
        }

        if (isUnreachable()) {
            updateTaskPhase(LifeCyclePhase.ACTION);

//            // TODO remove debug
//            System.out.println("01");

            // TODO remove debug
            // TODO test
//            if (false) {
////            if (this.entity.ticksExisted % 10 == 0) {
////            }
////            // TODO test
////            if (this.entity.getAttackTarget() != null) {
////                this.entity.getNavigator().setPath(
////                        this.entity.getNavigator().getPathToEntityLiving(
////                                this.entity.getAttackTarget()
////                        ),
////                        this.entity.getAIMoveSpeed()
////                );
////            }
//                // TODO test
//                attackTarget = entity.getAttackTarget();
//
//                if (attackTarget == null) {
//                    return;
//                }
//
//                entity.getNavigator().clearPath();
//                if (entity.getNavigator() instanceof PathNavigateGround) {
//                    ((PathNavigateGround) entity.getNavigator()).setCanSwim(false); // просто для сброса внутренних флагов
//                }
//                entity.getNavigator().tryMoveToEntityLiving(attackTarget, entity.getAIMoveSpeed());
//
//                entity.getNavigator().onUpdateNavigation();
//
//                entity.getMoveHelper().setMoveTo(
//                        attackTarget.posX + 0.1,
//                        attackTarget.posY,
//                        attackTarget.posZ + 0.1,
//                        entity.getAIMoveSpeed()
//                );
//            }

//            // TODO test
//            if (true) {
//                System.out.println("test-01");
//                try {
//                    PathNavigateGround nav = (PathNavigateGround)entity.getNavigator();
//                    // NoSuchFieldException
////                    Field indexField = PathNavigate.class.getDeclaredField("currentPathIndex");
////                    indexField.setAccessible(true);
////                    indexField.setInt(nav, 0);
//
//                    if (nav instanceof PurpleNavigateGround) {
//                        System.out.println("test-02");
//                        PurpleNavigateGround customNav = (PurpleNavigateGround) nav;
//                        Path newPath = customNav.getPath_DebugCalculateNew(attackTarget);
//                        customNav.setPath(newPath, entity.getAIMoveSpeed());
//
//                        Path path = entity.getNavigator().getPath();
//                        if (path != null) {
//                            try {
//                                System.out.println("Path length: " + path.getCurrentPathLength());
//                                // метод getCurrentPathIndex может быть приватным — выводим через рефлексию
//                                Field idx = Path.class.getDeclaredField("currentPathIndex");
//                                idx.setAccessible(true);
//                                System.out.println("Path index: " + idx.getInt(path));
//                            } catch (Exception e) {
//                                // fallback — распечатать все поля для отладки
//                                System.out.println("Path fields:");
//                                for (Field f : Path.class.getDeclaredFields()) {
//                                    f.setAccessible(true);
//                                    System.out.println(f.getName() + " = " + f.get(path));
//                                }
//                            }
//                        } else {
//                            System.out.println("path == null");
//                        }
//                    } else {
//                        System.out.println("test-03");
//                    }
//                } catch (Exception e) {
//                    e.printStackTrace();
//                    System.out.println("test-04");
//                }
//
////                Path path = entity.getNavigator().getPathToEntityLiving(attackTarget);
////                if (path != null) {
////                    entity.getNavigator().setPath(path, entity.getAIMoveSpeed());
////                }
//            }

            if (!isReachingAlreadyProcessed()) {
                /*
                Сохранить в память флаг, что алгоритм Достижения уже выполнен, если это ещё не сохранено.
                 */
                markReachingAlreadyProcessed();

//                // TODO remove debug
//                System.out.println("02");

                /*
                Основной код здесь.
                 */
                // Вызвать запрос. Он сам включит нужное поведение у моба, и так же подаст сигнал обратно сюда.
                selectReaching();
                this.waitForAsyncReachingCheck = true;

//                // TODO remove debug
//                System.out.println("03");
            }

            if (!unreachableStateTagForEntityAlreadyExist()) {
                /*
                Сохранить запись о текущей цели для атаки в тег, если её ещё не существует.
                // TODO и для чего это нужно?
                 */
                setUnreachableTag();
            }

            /*
            Попытаться найти нормальный путь к цели, и, если таковой существует, прекратить продвинутое достижение
             */
            if (true) {
                if (this.tickTimerMain % this.normalPathFindInterval == 0) {
                    tryToFindNormalPath();
                }
            }

            return;
        }

        updateTaskPhase(LifeCyclePhase.WAITING_FOR_START);

        if (this.tickTimerMain % this.pathCheckInterval == 0) {
            /*
            Раз в N тиков (не слишком часто), выполнять логику, определяющую, что цель недосягаема.
             */

            updateTaskPhase(LifeCyclePhase.PREPARATION); // По классификации из Шаблона, эти действия - подготовка

//            updateTargetID(); // С момента последнего запуска этой логики, цель атаки у моба могла поменяться
            initStoragesIfRequired();

            if (!isSameTarget()) {
                /*
                Если цель для атаки у моба поменялась - путь к этой цели может быть другим, и это нужно учитывать.
                 */
                onTargetChange();
                return;
            }

            checkPathToTarget();
            updateReachabilityState();
        }
    }

//    @Nullable
//    protected EnumReachTargetAI selectReaching() {
    protected void selectReaching() {
        selectReachingAI(
                this.entity, this.availableAIs,
                this.breaking, this.pillaring, this.transport,
                this.jumpOverPit, this.pillarBreaking,
                makeCallbackSuccess(), makeCallbackFail()
        );
        enableReachingPermission();
    }

//    private Runnable makeCallbackSuccess() {
    private Consumer<EnumReachTargetAI> makeCallbackSuccess() {
        return serverSynchronizedConsumer(
                this::asyncRequestSuccess,
                this.entity
        );
    }

    private Runnable makeCallbackFail() {
        return serverSynchronizedRunnable(
                this::asyncRequestFailed,
                this.entity
        );
    }

    private void cancelAsyncRequest() {
        this.waitForAsyncReachingCheck = false;
        this.asyncReachingResultForDifferentEntity = false;
        this.asyncRequestCanceled = true;
    }

    private void asyncRequestCommon() {
        resetAsyncFlags();
    }

//    private void asyncRequestSuccess() {
    private void asyncRequestSuccess(final EnumReachTargetAI selectedMethod) {
//        // TODO remove debug
//        System.out.println("Yo-ho-ho");
        asyncRequestCommon();
        if (selectedMethod != null) {
            selectReachingMethod(selectedMethod); // Выбрать этот способ как активный для этой задачи
            turnOnMethod(selectedMethod); // Если этот метод был выключен ранее - включить обратно
        }
    }

    private void asyncRequestFailed() {
//        // TODO remove debug
//        System.out.println("eeeeeh");
        asyncRequestCommon();
        targetStillUnavailable();
    }

    private void disableReachingPermission() {
        this.reachingPermission = false;
    }

    private void enableReachingPermission() {
        this.reachingPermission = true;
    }

    @Override
    protected void startExecutingCustom() {

    }

    /*
    Выполняется, когда дефолтное условие для shouldContinue не срабатывает (то есть -
    когда текущая цель для атаки недействительна). Значит - нужно сбросить все сохранённые данные о ней.
     */
    @Override
    protected void resetTaskCustom() {
        this.clearAllStructuresForEntity(this.targetIDCurrent);
        this.resetTargetIDs();
        resetAsyncFlags();
        resetReachingPermissionFlag();
    }

    private void resetAsyncFlags() {
        this.waitForAsyncReachingCheck = false;
        this.asyncReachingResultForDifferentEntity = false;
        this.asyncRequestCanceled = false;
    }

    private void resetReachingPermissionFlag() {
        this.reachingPermission = true;
    }

    private void checkPathToTarget() {
//        if (!lawfulAttackTarget(true)) { // TODO pointless check (duplicate)?
//            return;
//        }

//        final boolean noPath = this.navigator.noPath(); // Не отражает реального положения дел

        final Path newPathToTarget = this.getPathToTarget();
        final boolean pathIsInvalid = sameFailedPath(newPathToTarget)
                || pathIsInvalid(this.navigator, newPathToTarget, this.attackTarget);
        savePathHash(newPathToTarget); // Сохранить краткие сведения о текущем пути (объект Path), чтобы в будущем
        // можно было выполнить быструю проверку 'sameFailedPath()'

        if (pathIsInvalid) {
            /*
            Новый путь до цели недействительный - значит, цель недоступна.
            Сочетание с проверкой 'noPath' даёт ненадёжные результаты. Видимо, когда моб стоит вплотную к крайней доступной точке,
            но не может пройти дальше к цели из-за препятствия, это вся ещё не считается как 'noPath'.
             */
            updateReachabilityConfidence(false);

        } else {
            /*
            Цель доступна обычными способами, без ухищрений.
             */
            updateReachabilityConfidence(true);
        }
    }

    private void savePathHash(final Path path) {
        if (path == null) {
//            this.nullPathToEntities.add(entityID); // pointless

        } else {
            this.pathToEntitiesHash.put(
                    this.targetIDCurrent,
                    getPathHash(path)
            );
//            this.nullPathToEntities.remove(entityID);
        }
    }

    private int getPathHash(final Path path) {
        return System.identityHashCode(path);
    }

    private boolean sameFailedPath(final Path path) {
        /*
        Ускоренная проверка - сравнивает новый Path с предыдущим по его уникальному коду.
        Предыдущий путь недействителен, и новый путь тот же? -> Новый путь недействителен.
         */
//        final int entityID = this.attackTarget.getEntityId();

        if (path == null) {
//            if (this.nullPathToEntities.contains(entityID)) {
//                return true;
//            }
            /*
            Никакие дополнительные проверки не требуются - null это не объект, он в принципе не может быть валидным
             */
            return true;

        } else {
            final int hash = getPathHash(path);
            if (this.pathToEntitiesHash.get(this.targetIDCurrent) == hash) {
                return true;
            }
        }

        return false;
    }

    private static boolean pathIsInvalid(final PathNavigate navigator, final Path path, final Entity attackTarget) {
        return ValidPath.pathIsInvalid(navigator, path, attackTarget);
    }

    /*
    Особый подход к работе с моим кастомным навигатором
     */
    private Path getPathToTarget() {
        final @Nullable Path pathToTarget;

//        // TODO pointless check?
//        if (attackTarget == null || !attackTarget.isEntityAlive()) {
//            return null;
//        }

        if (this.customNavigator != null) {
            /*
            Получить путь до текущей цели из кэша
             */
            pathToTarget = this.customNavigator.getCachedPathWithoutNewCall(this.attackTarget);

        } else {
            pathToTarget = this.navigator.getPathToEntityLiving(this.attackTarget);
        }

        return pathToTarget;
    }


    protected void updateReachabilityConfidence(final boolean success) {
        if (success) {
            updateReachabilityConfidence(confidence_increase);
        } else {
            updateReachabilityConfidence(confidence_decrease);
        }
    }

    protected void updateReachabilityConfidence(final float amount) {
        updateReachabilityConfidence(this.targetIDCurrent, amount);
    }

    protected void updateReachabilityConfidence(final int entityID, final float amount) {
        float newConfidence = this.getReachabilityConfidence(entityID) + amount;
        if (isTargetUnreliable(entityID)) {
            /*
            "Ненадёжный" означает - это существо было целью для атаки раньше, но потом цель атаки сменилась.
            И вот, это существо снова стало целью для атаки моба, спустя некоторое время.
            За этот промежуток времени, цель могла передвинуться, а значит - нужно добавить penalty,
            который вынудит провести ещё одну дополнительную проверку.
            То есть - в крайнем случае, будет хотя бы одна проверка,
            даже если до этого у существа был очень низкий confidence.
             */
            newConfidence += getUnreliablePenalty();
            notUnreliable(entityID);
        }
        newConfidence = MathHelper.clamp(
                newConfidence,
                confidence_min, confidence_max
        );
        setReachabilityConfidence(entityID, newConfidence);
    }

    protected void resetReachabilityConfidence(final int entityID) {
        setReachabilityConfidence(entityID, confidence_default);
    }

    protected float getReachabilityConfidence(final int entityID) {
//        return reachabilityConfidenceMap.get(entityID);
        if (this.reachabilityConfidenceMap.containsKey(entityID)) {
            return this.reachabilityConfidenceMap.get(entityID);

        } else {
            return confidence_default;
        }
    }

    private void setReachabilityConfidence(final int entityID, final float newConfidence) {
        this.reachabilityConfidenceMap.put(entityID, newConfidence);
    }

    public boolean isConfidenceFailed(final int entityID) {
        return this.getReachabilityConfidence(entityID) <= confidence_to_fail;
    }


    private void updateReachabilityState() {
        updateReachabilityState(this.targetIDCurrent);
    }

    private void updateReachabilityState(final int entityID) {
        if (isConfidenceFailed(entityID)) {
            markUnreachable();
        } else {
            markReachable();
        }
    }

    private void markUnreachable() {
//        // TODO remove debug
//        System.out.println("Mark unreachable");
        /*
        Вся логика по назначению мобу продвинутых способов достижения
        выполняется в классе ReachTaskSelectionLogic (вызов его метода из updateTask()).
         */
//        this.reachabilityState = ReachabilityState.UNREACHABLE;
        this.reachabilityStateMap.put(
                this.targetIDCurrent,
                ReachabilityState.UNREACHABLE.getByteValue()
        );
    }

    private void markReachable() {
        this.reachabilityStateMap.put(
                this.targetIDCurrent,
                ReachabilityState.REACHABLE.getByteValue()
        );
    }

    private void resetReachabilityState(final int entityID) {
        this.reachabilityStateMap.put(
                entityID,
                ReachabilityState.defaultState().getByteValue()
        );
    }

    public boolean isUnreachable() {
        return isUnreachable(this.targetIDCurrent);
    }

    public boolean isUnreachable(final int entityID) {
        if (this.reachabilityStateMap.containsKey(entityID)) {
            return this.reachabilityStateMap.get(entityID) == ReachabilityState.UNREACHABLE.getByteValue();

        } else {
            return false;
        }
    }


    private void updateTargetID() {
        // TODO Это происходит, несмотря на то что shouldContinueExecuting() выполняется каждый тик, и, по идее,
        //  должен предотвращать такие проблемы
        if (this.attackTarget == null) {
            return;
        }

        this.targetIDPrevious = this.targetIDCurrent;
        this.targetIDCurrent = this.attackTarget.getEntityId();

        if (!isSameTarget()) {
            resetAsyncWaitingOnTargetChange();
        }
    }

    private void resetAsyncWaitingOnTargetChange() {
        if (this.waitForAsyncReachingCheck) {
            this.asyncReachingResultForDifferentEntity = true;
        }
    }

    private void initStoragesIfRequired() {
        if (this.targetIDCurrent == INVALID_TARGET_ID) {
            return;
        }

        if (!this.reachabilityStateMap.containsKey(this.targetIDCurrent)) {
            this.reachabilityStateMap.put(
                    this.targetIDCurrent,
                    ReachabilityState.defaultState().getByteValue()
            );
        }

        if (!this.reachabilityConfidenceMap.containsKey(this.targetIDCurrent)) {
            this.reachabilityConfidenceMap.put(
                    this.targetIDCurrent,
                    confidence_default
            );
        }
    }

    private boolean isSameTarget() {
//        if (this.attackTarget == null) {
//            return false;
//        }
//        if (this.targetIDPrevious == INVALID_TARGET_ID) {
//            return false;
//        }
//
//        return this.attackTarget.getEntityId() == this.targetIDPrevious;

//        return this.targetIDCurrent == this.targetIDPrevious;
        if (this.targetIDCurrent != INVALID_TARGET_ID && this.targetIDPrevious == INVALID_TARGET_ID) {
            return true;
        }
        return this.targetIDCurrent == this.targetIDPrevious;
    }

    private void onTargetChange() {
//       resetReachabilityConfidence(this.targetIDPrevious);
//       resetReachabilityState(this.targetIDPrevious);

        markUnreliable(this.targetIDPrevious);
    }

    private void markUnreliable(final int entityID) {
        if (entityID == INVALID_TARGET_ID) {
            return;
        }
        this.unreliableEntities.add(entityID);
    }

    private void notUnreliable(final int entityID) {
        this.unreliableEntities.remove(entityID);
    }

    private boolean isTargetUnreliable(final int entityID) {
        return this.unreliableEntities.contains(entityID);
    }

    private float getUnreliablePenalty() {
        return confidence_decrease;
    }


    private boolean isReachingAlreadyProcessed() {
        return this.entitiesWithReachingAlreadyProcessed.contains(this.targetIDCurrent);
    }

    private void markReachingAlreadyProcessed() {
        if (this.targetIDCurrent == INVALID_TARGET_ID) {
            return;
        }
        this.entitiesWithReachingAlreadyProcessed.add(this.targetIDCurrent);
    }

    private void setUnreachableTag() {
        setUnreachableTag(this.targetIDCurrent);
    }

    private void setUnreachableTag(final int entityID) {
        setReachableStateToTag(entityID, ReachabilityState.UNREACHABLE);
    }

    private void setReachableStateToTag(final int entityID, final ReachabilityState state) {
        final NBTTagCompound tag = getTargetsReachingStateTag();
        tag.setByte(
                nbtKeyFromEntityID(entityID),
                state.getByteValue()
        );
    }

    private NBTTagCompound getTargetsReachingStateTag() {
        if (this.entity.getEntityData().hasKey(TARGETS_REACHING_STATE)) {
            return this.entity.getEntityData().getCompoundTag(TARGETS_REACHING_STATE);

        } else {
            NBTTagCompound tag = new NBTTagCompound();
            this.entity.getEntityData().setTag(TARGETS_REACHING_STATE, tag);
            return tag;
        }
    }

    private boolean unreachableStateTagForEntityAlreadyExist() {
        return unreachableStateTagForEntityAlreadyExist(this.targetIDCurrent);
    }

    private boolean unreachableStateTagForEntityAlreadyExist(final int entityID) {
        return stateTagForEntityAlreadyExist(entityID, ReachabilityState.UNREACHABLE);
    }

    private boolean stateTagForEntityAlreadyExist(final int entityID, final ReachabilityState state) {
        final NBTTagCompound tag = getTargetsReachingStateTag();
        if (hasEntity(tag, entityID)) {
            if (tag.getByte(nbtKeyFromEntityID(entityID)) == state.getByteValue()) {
                return true;
            }
        }

        return false;
    }

    private boolean hasEntity(final NBTTagCompound tag, final int entityID) { // TODO NBT utility class
        for (final String key : tag.getKeySet()) {
            if (key.equals(nbtKeyFromEntityID(entityID))) {
                return true;
            }
        }

        return false;
    }

    private static String nbtKeyFromEntityID(final int entityID) { // TODO NBT utility class
        return String.valueOf(entityID);
    }


    private void targetStillUnavailable() {
        // TODO
        // TODO Моб выбирает другого моба поблизости как цель для атаки
    }


    private void tryToFindNormalPath() {
//        // TODO remove debug
//        System.out.println("tryToFindNormalPath...");
        if (this.customNavigator != null) {
            this.customNavigator.callPathToEntity_ReachingNormal(
                    this.attackTarget,
                    this::tryToFindNormalPath,
                    null
            );

        } else {
            @Nullable Path normalPathToTarget = this.navigator.getPathToEntityLiving(this.attackTarget);
            tryToFindNormalPath(normalPathToTarget);
        }
    }

    private void tryToFindNormalPath(Path path) {
//        // TODO remove debug
//        printDebug(path);

        tryToFindNormalPath(
                pathIsInvalid(this.navigator, path, this.attackTarget),
                path
        );
    }

    // TODO remove debug
    public void printDebug(Path path) {
        if (path != null) {
            System.out.println("Path: " + path
                    + "Index/Length: " + path.getCurrentPathIndex() + "/" + path.getCurrentPathLength()
                    + " Final PathPoint: " + path.getFinalPathPoint()
                    + " Distance from finish to the attack target: " + this.attackTarget.getDistance(
                            path.getFinalPathPoint().x,path.getFinalPathPoint().y, path.getFinalPathPoint().z
                    )
                    + " Occupied nodes: " + printOccupiedNodes(path)
            );
        } else {
            System.out.println("Path is null!");
        }
    }

    // TODO remove debug
    private static String printOccupiedNodes(Path path) {
        StringBuilder string = new StringBuilder();

        if (!(path instanceof ExtendedPath)) {
            Crash.crashGame();
            return null;

        } else {
            ExtendedPath extendedPath = (ExtendedPath) path;
            IBlockAccess blockAccess = WorldLoadEventHandler.getWorldImitation(
                    DimensionManager.getWorld(0)
            );

            for (ExtendedPathPoint point : extendedPath.getPathPoints()) {
                IBlockState blockState = blockAccess.getBlockState(new BlockPos(point.x, point.y, point.z));
//                if (blockState.getMaterial().blocksMovement()) {
                if (!blockState.getBlock().isPassable(
                        DimensionManager.getWorld(0),
                        new BlockPos(point.x, point.y, point.z))
                ) {
                    string.append(new BlockPos(point.x, point.y, point.z))
                            .append(" = ")
                            .append(blockState.getBlock().getRegistryName().toString())
                            .append(",,,   ");
                }
            }
        }

        return string.toString();
    }

    private void tryToFindNormalPath(boolean pathIsInvalid, Path path) {
//        // TODO remove debug
//        System.out.println("tryToFindNormalPath. Path is invalid? " + pathIsInvalid);

        if (pathIsInvalid) {
            // Ничего не делать

        } else {
            // Убрать продвинутые способы достижения
            disableAdvancedReachingForAllMethods();
//            // TODO remove debug
//            System.out.println("Path was: " + this.navigator.getPath());
            // Установить уже построенный путь в навигатор моба, чтобы не пересчитывать лишний раз
            this.navigator.setPath(path, this.entity.getAIMoveSpeed());
//            // TODO remove debug
//            System.out.println("Path now: " + this.navigator.getPath());
//            System.out.println("Attack target: " + this.entity.getAttackTarget());
//            if (lawfulEntityAsTarget(this.attackTarget)) {
//                this.entity.setAttackTarget(this.attackTarget);
//            }
        }
    }

    private void disableAdvancedReachingForAllMethods() {
//        // TODO remove debug
//        System.out.println("disableAdvancedReachingForAllMethods");

        for (final IReachingMethod method : this.reachingAIs) {
//            // TODO remove debug
//            System.out.println("Method: " + method + " turned off");
            method.stopAdvancedReaching();
        }

//        this.resetOnNextTick_ServerSync();
        this.entity.getNavigator().clearPath();
        this.server.addScheduledTask(() -> {
            TaskReseter.resetThisTasks(
                    this.entity,
//                    new Class[]{this.getClass(), EntityAIZombieAttack.class},
                    new Class[]{this.getClass()},
                    true,
                    true
            );
        });
    }

    public void markMethodAsTurnedOff(final IReachingMethod method) {
//        // TODO remove debug
//        System.out.println("Turned off - " + method);
        markMethodAsTurnedOff(method.getVariant());
    }

    public void markMethodAsTurnedOff(final EnumReachTargetAI method) {
        this.turnedOffMethods.add(method);
    }

    private void turnOnMethod(final EnumReachTargetAI method) {
        this.turnedOffMethods.remove(method);
    }


    private void clearAllStructuresForEntity(final int entityID) {
        this.reachabilityConfidenceMap.remove(entityID);
        this.pathToEntitiesHash.remove(entityID);
        this.reachabilityStateMap.remove(entityID);
        this.unreliableEntities.remove(entityID);
        this.entitiesWithReachingAlreadyProcessed.remove(entityID);
    }

    private void resetTargetIDs() {
        this.targetIDCurrent = INVALID_TARGET_ID;
        this.targetIDPrevious = INVALID_TARGET_ID;
    }
}