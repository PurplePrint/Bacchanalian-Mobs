package com.purplerupter.bacchanalianmobs.reaching.ai;

import com.purplerupter.bacchanalianmobs.BacchanalianMobs;
import com.purplerupter.bacchanalianmobs.aaalib.blockpos.AsyncBlockPosPool;
import com.purplerupter.bacchanalianmobs.aiutils.target.LawfulTarget;
import com.purplerupter.bacchanalianmobs.etc.datastorage.CustomMobBreaking;
import com.purplerupter.bacchanalianmobs.etc.datastorage.CustomMobPillarBreaking;
import com.purplerupter.bacchanalianmobs.etc.datastorage.CustomMobPillaring;
import com.purplerupter.bacchanalianmobs.etc.datastorage.features.CustomJumpOverPit;
import com.purplerupter.bacchanalianmobs.pathfinding.ExtendedPath;
import com.purplerupter.bacchanalianmobs.pathfinding.ExtendedPathPoint;
import com.purplerupter.bacchanalianmobs.pathfinding.ICustomNavigator;
import com.purplerupter.bacchanalianmobs.pathfinding.main.CustomNavigatorCheck;
import com.purplerupter.bacchanalianmobs.pathfinding.newattempt.PurpleNavigateGround;
import com.purplerupter.bacchanalianmobs.transport.config.TransportConfig;
import com.purplerupter.bacchanalianmobs.reaching.main.EnumReachTargetAI;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.pathfinding.Path;
import net.minecraft.pathfinding.PathNavigate;
import net.minecraft.pathfinding.PathPoint;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.text.TextComponentString;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import java.util.Set;

import static com.purplerupter.bacchanalianmobs.reaching.ReachingTaskSelectionLogic.selectReachingAI;

public class AdvancedReachingAI extends EntityAIBase {

    public static final int TASK_PRIORITY = 1;

    public static final String REACHING_ALREADY_PROCESSED_TAG = BacchanalianMobs.NBT_PREFIX + "ReachingAlreadyProcessed";
//    private boolean reachingAlreadyProcessed_cached = false;
//    private boolean reachingAlreadyProcessedCacheExist = false;

    protected final EntityLiving mob;
    protected final Set<EnumReachTargetAI> availableAIs;

    public final @Nullable CustomMobBreaking breaking;
    public final @Nullable CustomMobPillaring pillaring;
    public final @Nullable TransportConfig transport;
    public final @Nullable CustomJumpOverPit jumpOverPit;
    public final @Nullable CustomMobPillarBreaking pillarBreaking;

    protected boolean hasTarget;
    protected boolean targetUnreachable;
    // Блокировать выполнение этой задачи с возможным лишним поведением, если моб уже получил новые задачи и находится на пути к цели
    protected boolean unreachableTargetInProcess;

//    private int failedPathFindsCount = 0;
//    // Если проверки будут происходить каждую секунду (interval == 20), то этот параметр - количество секунд, в течении которого цель атаки недоступна
//    private final int failedPathFindsToUnreachableState;
////    private static final int failedPathFindsToUnreachableState_default = 10;
//    private static final int failedPathFindsToUnreachableState_default = 4;

//    private int successfulPathFindsCount = 0;
//    private final int successfulPathFindsToReduceUnreachableCount;
////    private static final int sucessfulPathFindsToReduceUnreachableCount_default = 5;
//    private static final int sucessfulPathFindsToReduceUnreachableCount_default = 3;

    /*
    Более гибкий способ нелинейного начисления успешных/неудавшихся попыток поиска пути.
     */
    protected float reachabilityConfidence = 0.0F; // от -1.0 (недостижимо) до +1.0 (достижимо)
    public static final float confidence_min = -1.0F;
    public static final float confidence_max = 1.0F;
    public static final float confidence_increase = 0.1F;
    public static final float confidence_decrease = -0.2F;
    public static final float confidence_to_fail = -0.8F;

    private int timer = 0;
    private final int interval;
    private static final int intervalDefault = 20;

    private int oldTargetID = Integer.MIN_VALUE;
    private int waitForCheckTimer = 0;
    private int waitForCheck = 20; // TODO config
    private long mobTicksPrevious = 0;

    public AdvancedReachingAI(
            final EntityLiving mob, final Set<EnumReachTargetAI> availableAIs,
            final @Nullable CustomMobBreaking breaking, final @Nullable CustomMobPillaring pillaring, final @Nullable TransportConfig transport,
            final @Nullable CustomJumpOverPit jumpOverPit, final @Nullable CustomMobPillarBreaking pillarBreaking
    ) {
        this.mob = mob;
        this.availableAIs = availableAIs;

        this.breaking = breaking;
        this.pillaring = pillaring;
        this.transport = transport;
        this.jumpOverPit = jumpOverPit;
        this.pillarBreaking = pillarBreaking;

        this.hasTarget = false;
        this.targetUnreachable = false;
        this.unreachableTargetInProcess = false;

        this.interval = intervalDefault; // TODO config

//        this.failedPathFindsToUnreachableState = failedPathFindsToUnreachableState_default; // TODO config
//        this.successfulPathFindsToReduceUnreachableCount = sucessfulPathFindsToReduceUnreachableCount_default; // TODO config

//        this.setMutexBits(MutexConstants.REACHING_AND_RELATED);
    }

    // TODO оптимизация, выглядит работоспособной в теории, но никто не застрахован от ошибок. Обратить внимание, если возникнут проблемы
    @Override
    public boolean shouldExecute() {
        if (this.unreachableTargetInProcess) {
//            // TODO remove debug
//            System.out.println("01");
//            return false;
            /*
            Другая логика - не блокировать выполнение задачи полностью, а выполнять минимальный набор кода,
            который позволит разблокировать ИИ задачу, если цель на этот раз оказалась достижимой
            (жизненный цикл не прекращается)
             */
            return true;
        }
        if (this.targetUnreachable) {
//            // TODO remove debug
//            System.out.println("02");
            return true;
        }

        if (this.waitForCheckTimer > 0) {
            try {
                this.waitForCheckTimer -= (int) (this.mob.ticksExisted - this.mobTicksPrevious);
            } catch (Exception e) { // hmmm...
                resetWaitForNextCheck();
            }

//            // TODO remove debug
//            System.out.println("03");

            return false;
        }

        /*
        Оптимизация состоит в том, чтобы выполнять проверку валидности сущности, только если ранее
        целью для атаки моба была другая сущность.
         */
        if (this.oldTargetID == Integer.MIN_VALUE) { // Первый запуск, или когда у моба сменилась цель для атаки
            boolean should = isLawfulTarget();
            if (should) {
//                // TODO remove debug
//                System.out.println("04");
                this.oldTargetID = this.mob.getAttackTarget().getEntityId();
            } else {
//                // TODO remove debug
//                System.out.println("05");
                setWaitForNextCheck();
            }
            return should;

        } else {
//            // TODO remove debug
//            System.out.println("06");
            return isSameTarget();
        }
    }

    private boolean isLawfulTarget() {
        return LawfulTarget.lawfulTarget(this.mob.getAttackTarget());
    }

    // Оптимизация
    private boolean isSameTarget() {
        if (this.mob.getAttackTarget() != null) {
            if (this.mob.getAttackTarget().getEntityId() == this.oldTargetID) {
                return true;
            } else {
                resetOldTargetID();
            }
        }

        resetAlreadyProcessedTag(); // Так как это новая цель - достижение пути к ней тоже может быть новым
        return false;
    }

    private void resetOldTargetID() {
        this.oldTargetID = Integer.MIN_VALUE;
    }

    private void setWaitForNextCheck() {
        this.waitForCheckTimer = this.waitForCheck;
        this.mobTicksPrevious = this.mob.ticksExisted;
    }

    private void resetWaitForNextCheck() {
//        this.waitForCheck = 0; // BRUH
        this.waitForCheckTimer = 0;
        this.mobTicksPrevious = 0;
    }

    @Override
    public void startExecuting() {
        resetAlreadyProcessedTag();
        initNormalPathCallUpdateInterval();
    }

    private void resetAlreadyProcessedTag() {
//        if (this.mob.getEntityData().hasKey(REACHING_ALREADY_PROCESSED_TAG)) {
//            this.mob.getEntityData().setBoolean(REACHING_ALREADY_PROCESSED_TAG, false);
//        }
        /*
        Можно заменить if hasKey() -> setBoolean на removeTag - результат тот же
         */
        this.mob.getEntityData().removeTag(REACHING_ALREADY_PROCESSED_TAG);

//        this.reachingAlreadyProcessed_cached = false;
//        this.reachingAlreadyProcessedCacheExist = false; // TODO ???
    }

    private void setAlreadyProcessed() {
//        this.mob.getEntityData().setBoolean(REACHING_ALREADY_PROCESSED_TAG, true);
        setAlreadyProcessedTag();
//        this.reachingAlreadyProcessed_cached = true;
        this.unreachableTargetInProcess = true;
    }

    private void setAlreadyProcessedTag() {
        this.mob.getEntityData().setBoolean(REACHING_ALREADY_PROCESSED_TAG, true);
    }

    public void resetUnreachableTargetFlag() {
        this.unreachableTargetInProcess = false;
    }

    @Override
    public boolean shouldContinueExecuting() {
////        return this.mob.getAttackTarget() != null;
//        if (this.mob.ticksExisted % 10 == 0) {
//            return this.mob.getAttackTarget() != null;
//        }
//        return true;
        return !this.unreachableTargetInProcess && this.mob.getAttackTarget() != null;
    }

    private int normalPathCallUpdateInterval;
//    private int normalPathCallUpdateInterval_Default = 40;
//    private static final int normalPathCall_RandomShift = 20;
    // TODO
    private int normalPathCallUpdateInterval_Default = 20;
    private static final int normalPathCall_RandomShift = 10;

    private void initNormalPathCallUpdateInterval() {
        this.normalPathCallUpdateInterval = normalPathCallUpdateInterval_Default
                + this.mob.getRNG().nextInt(normalPathCall_RandomShift);
    }

    private void tryToCallNormalPathCheck() {
        if (true) {
            // TODO это тупое дерьмо все равно не работает
            return;
        }

        /*
        Выполнить проверку, является ли цель всё ещё недостижимой, или уже нет
         */
        if (this.mob.ticksExisted % this.normalPathCallUpdateInterval == 0) {
            initNormalPathCallUpdateInterval();

            // TODO remove debug
            System.out.println("Yeaaaaaa!");

            final EntityLivingBase attackTarget = this.mob.getAttackTarget();
            if (attackTarget != null && attackTarget.isEntityAlive()) {

                // TODO remove debug
                System.out.println("callNormalPathToEntityCheck...");
                for (EntityPlayer player : this.mob.world.playerEntities) {
                    player.sendMessage(new TextComponentString("callNormalPathToEntityCheck..."));
                }

                callNormalPathToEntityCheck(attackTarget);
            }
        }
    }

    @Override
    public void updateTask() {
//        // TODO remove debug
//        if (this.mob.ticksExisted % 20 == 0) {
//            System.out.println("update...");
//        }

        if (this.unreachableTargetInProcess) {
            /*
            Облегчённая версия кода вместо полного предотвращения в shouldExecute():
            Проверяет, достижима ли цель, и если да, то сбрасывает состояние задачи, возобновляя жизненный цикл
             */
            tryToCallNormalPathCheck();
            return;
        }

        if (this.targetUnreachable) {

            // TODO remove debug
            System.out.println("Unreachable");

//            tryToCallNormalPathCheck();

            boolean reachingAlreadyProcessed = false;
//            if (!this.reachingAlreadyProcessedCacheExist || this.mob.ticksExisted % 20 == 0) {
//                if (this.mob.getEntityData().hasKey(REACHING_ALREADY_PROCESSED_TAG)) {
//                    reachingAlreadyProcessed = this.mob.getEntityData().getBoolean(REACHING_ALREADY_PROCESSED_TAG);
//                }
//                this.reachingAlreadyProcessed_cached = reachingAlreadyProcessed;
//            }
//            reachingAlreadyProcessed = this.reachingAlreadyProcessed_cached;

            if (this.mob.getEntityData().hasKey(REACHING_ALREADY_PROCESSED_TAG)) {
                reachingAlreadyProcessed = this.mob.getEntityData().getBoolean(REACHING_ALREADY_PROCESSED_TAG);
            }

//            this.reachingAlreadyProcessedCacheExist = true;

            if (!reachingAlreadyProcessed) {
//                // TODO remove debug
//                System.out.println("bbb");
                // Основной код здесь
                final boolean success = selectReachingAI(
                        this.mob, this.availableAIs, this.breaking, this.pillaring, this.transport,
                        this.jumpOverPit, this.pillarBreaking
                );
                if (success) {
                    // Т.к. это 'updateTask', не нужно выполнять выбор ИИ достижения цели каждый тик.
                    // Достаточно выполнить выбор один раз, после чего ждать подходящего момента...
                    setAlreadyProcessed();

                } else {
                    // Либо аварийный случай (цель или моб это null), не предусмотренный логикой этой задачи. Невозможен при нормальных условиях.
                    // Либо цель атаки моба - это не игрок. Своего рода оптимизация, чтобы не выполнять сложные ИИ для мобов, сражающихся между собой где-то на фоне.
                    resetTargetState();
                }
            }

            return;
        }

        this.timer++;
        if (this.timer % this.interval == 0) {
            resetTimer();
            if (!isLawfulTarget()) {
//                // TODO remove debug
//                System.out.println("Target is not lawful");
                return;
            }

            checkPathToTarget();

//            if (this.failedPathFindsCount >= this.failedPathFindsToUnreachableState) {
            if (isConfidenceFailed()) {
//                giveUpPathFinding();
                unreachableAction();
//                // TODO remove debug
//                System.out.println("Unreachable target!");
            }
        }
    }

//    // TODO проверить, как это работает в связке с моим кастомным асинхронным навигатором
//    private void checkPathToTarget() {
////        final Path newPathToTarget = this.mob.getNavigator().getPathToEntityLiving(this.mob.getAttackTarget());
//        final Path newPathToTarget = this.getPathToTarget();
////        Path currentMobPath = this.mob.getNavigator().currentPath;
//        final boolean noPath = this.mob.getNavigator().noPath();
//        final EntityLivingBase attackTarget = this.mob.getAttackTarget();
//
//        final boolean pathIsInvalid = pathIsInvalid(newPathToTarget, attackTarget);
//
//        // Цель недоступна
////        if (newPathToTarget == null && currentMobPath == null) {
////        if (newPathToTarget == null && noPath) {
//        if ((newPathToTarget == null && noPath)
//                || (noPath && pathIsInvalid)
//        ) {
//            this.failedPathFindsCount += 1;
//            this.successfulPathFindsCount -= 1; // Кастомная логика подсчёта удачных и неудачных путей. Фантазии автора включены.
//
//            // TODO remove debug
//            System.out.println("No path to target!");
//
//        // Только что построенный путь до цели это null, но навигатор всё ещё имеет путь. Это значит:
//            // Цель всё ещё доступна, но, например, прыгает, отчего единоразовый поиск пути не сработал
//            // TODO использование асинхронного навигатора в "ленивом" режиме
//            //  (в теории, по логике) должно исключать такие сценарии
////        } else if (newPathToTarget == null) {
////        } else if (newPathToTarget == null || pathIsInvalid) {
//        } else if ((newPathToTarget == null || pathIsInvalid) && !noPath) {
//            // TODO remove debug
//            System.out.println("Old path to target valid, but new path to target is null");
//
//        } else {
//            // TODO remove debug
//            System.out.println("Process reachable state!");
//            processReachableState();
//        }
//    }

    private void checkPathToTarget() {
        final @Nonnull EntityLivingBase attackTarget = this.mob.getAttackTarget();

        final PathNavigate navigator = this.mob.getNavigator();
//        final @Nullable Path currentPath = navigator.getPath();
        final boolean noPath = navigator.noPath();

        final Path newPathToTarget = this.getPathToTarget();
        final boolean pathIsInvalid = pathIsInvalid(navigator, newPathToTarget, attackTarget);

//        /*
//        Текущий путь для навигатора недействителен (null или маршрут завершён), и новый путь тоже недействителен.
//        Ну... Мне кажется, дополнительная проверка instanceof здесь необходима.
//         */
////        if (noPath && pathIsInvalid) {
//        if ((noPath && pathIsInvalid) || (pathIsInvalid && (navigator instanceof PurpleNavigateGround))) {
//            this.failedPathFindsCount += 1;
//            this.successfulPathFindsCount -= 1; // Кастомная логика подсчёта удачных и неудачных путей. Фантазии автора включены.
//
//            // TODO remove debug
//            System.out.println("No path to target!");
//
////        } else if (pathIsInvalid) {
//        } else if (pathIsInvalid && !(navigator instanceof PurpleNavigateGround)) {
//            /*
//            Новый путь до цели недействителен, но в навигаторе активен действительный путь.
//            Это гипотетическая ситуация, способная возникнуть, например, в момент когда цель подпрыгнула.
//            (Однако, пример прыжка не годится в случае с асинхронным навигатором, где используется кэш,
//            и 'newPathToTarget' берётся в ленивом режиме из кэша)
//             */
//            // TODO remove debug
//            System.out.println("Old path to target valid, but new path to target is null");
//
//        } else {
//            /*
//            Цель доступна обычными способами, без ухищрений.
//             */
//            // TODO remove debug
//            System.out.println("Process reachable state!");
//            processReachableState();
//        }

        if (pathIsInvalid) {
            /*
            Новый путь до цели недействительный - значит, цель недоступна.
            Сочетание с проверкой 'noPath' даёт ненадёжные результаты. Видимо, когда моб стоит вплотную к крайней доступной точке,
            но не может пройти дальше к цели из-за препятствия, это вся ещё не считается как 'noPath'.
            Либо, я что-то не совсем так сделал в своём кастомном навигаторе.
             */
//            this.failedPathFindsCount += 1;
//            this.successfulPathFindsCount -= 1; // Кастомная логика подсчёта удачных и неудачных путей. Фантазии автора включены.
            updateReachabilityConfidence(false);

//            // TODO remove debug
//            System.out.println("No path to target!");

        } else {
            /*
            Цель доступна обычными способами, без ухищрений.
             */
//            // TODO remove debug
//            System.out.println("Process reachable state!");
            processReachableState();
        }
    }

//    private static final float PATH_FINAL_POINT_THRESHOLD = 5.0F;
//    private static final float PATH_FINAL_POINT_THRESHOLD = 3.0F;
    private static final int PATH_FINAL_POINT_THRESHOLD = 4;

    private static boolean pathIsInvalid(final PathNavigate navigator, final Path path, final Entity attackTarget) {
        if (path == null || path.points == null || path.points.length == 0) {
            return true;
        }

        final PathPoint finalPoint = path.getFinalPathPoint();
        if (finalPoint == null) {
            return true;
        }

//        return !isCloseEnough(finalPoint.x, attackTarget.posX)
//                || !isCloseEnough(finalPoint.z, attackTarget.posZ)
//                || !isCloseEnough(finalPoint.y, attackTarget.posY);
        /*
        Если конечная точка пути моба слишком далеко от реального положения целевого Entity
         - значит путь недействителеен
         */
        if (!isCloseEnough(finalPoint.x, attackTarget.posX)
                || !isCloseEnough(finalPoint.z, attackTarget.posZ)
                || !isCloseEnough(finalPoint.y, attackTarget.posY)
        ) {
            return true;
        }

        // TODO копипаста ИИ копания и кастомный навигатор
//        // TODO В будущем, удалить отладку и сделать аналогичный код для стандартного навигатора, через миксин
//        if (!(navigator instanceof PurpleNavigateGround)) {
//            Crash.crashGame();
//            return true;
//        }

        /*
        Проверка удалённости конечной точки от целевого Entity - недостаточно хороший способ.
        Он не работает в ситуациях, когда, например, между игроком и мобом пропасть, но размером всего 1 блок.
        В таком случае, поможет только бесконечно понижать порог срабатывания - но это костыль,
        и некоторые валидные пути могут попасть под эту проверку.
        Наилучшим способом будет использовать проверку, взятую из кода навигатора,
        "Есть ли прямой путь между двумя точками"
         */
//        return ((PurpleNavigateGround) navigator).isDirectPathToEntity(attackTarget);
//        return !(((PurpleNavigateGround) navigator).isDirectPathToEntity(attackTarget));
        // TODO копипаста ИИ копания и кастомный навигатор
        return false;
    }

    private static boolean isCloseEnough(final int a, final double b) {
        return isCloseEnough(a, MathHelper.floor(b));
    }

    private static boolean isCloseEnough(final int a, final int b) {
        return Math.abs(a - b) <= PATH_FINAL_POINT_THRESHOLD;
    }

    /*
    Особый подход к работе с моим кастомным навигатором
     */
    private Path getPathToTarget() {
        final PathNavigate nav = this.mob.getNavigator();
        final @Nullable Path pathToTarget;
        final @Nonnull EntityLivingBase attackTarget = this.mob.getAttackTarget();

        if (isCustomNavigator(nav)) {
            pathToTarget = ((PurpleNavigateGround) nav).getPathToEntityLiving_Lazy(attackTarget);

        } else {
            pathToTarget = nav.getPathToEntityLiving(attackTarget);
        }

        return pathToTarget;
    }

    private static boolean isCustomNavigator(final PathNavigate nav) {
        return nav instanceof PurpleNavigateGround;
    }

    private void unreachableAction() {
        targetIsUnreachable();
        // TODO другие действия, например - переключить цель для атаки на другого моба,
        //  выполнить какие-нибудь особые ИИ задачи
        giveUpPathFinding();
    }

    private void giveUpPathFinding() {
        /*
        Обращение к навигатору выполняется в ReachTaskSelectionLogic
         */
//        targetIsUnreachable();
        resetAllCounters();
    }

    private void processReachableState() {
//        this.successfulPathFindsCount += 1;
//        if (this.successfulPathFindsCount >= this.successfulPathFindsToReduceUnreachableCount) {
//            resetSuccessfulPathFindsCount();
//            if (this.failedPathFindsCount > 0) {
//                this.failedPathFindsCount -= 1;
//            }
//        }
        updateReachabilityConfidence(true);
    }

    private void targetIsUnreachable() {
        this.targetUnreachable = true;
        resetSuccessfulPathFindsCount();
    }

    private void targetIsReachable() {
        // TODO remove debug
        System.out.println("Target is reachable");
        this.targetUnreachable = false;
    }

    private void resetAllCounters() {
        resetSuccessfulPathFindsCount();
//        this.failedPathFindsCount = 0;
    }

    @Deprecated
    private void resetSuccessfulPathFindsCount() {
//        this.successfulPathFindsCount = 0;
    }

    private void resetTimer() {
        this.timer = 0;
    }

    private void resetTargetState() {
        targetIsReachable();
        resetAllCounters();
        resetTimer();
        resetReachabilityConfidence();
    }

    public boolean isUnreachable() {
        return this.targetUnreachable;
    }

    protected void updateReachabilityConfidence(final boolean success) {
        if (success) {
            updateReachabilityConfidence(confidence_increase);
        } else {
            updateReachabilityConfidence(confidence_decrease);
        }
    }

    protected void updateReachabilityConfidence(final float amount) {
        this.reachabilityConfidence += amount;
        this.reachabilityConfidence = MathHelper.clamp(
                this.reachabilityConfidence,
                confidence_min, confidence_max
        );
    }

    protected void resetReachabilityConfidence() {
        this.reachabilityConfidence = 0.0F;
    }

    public boolean isConfidenceFailed() {
        return this.reachabilityConfidence <= confidence_to_fail;
    }

    protected void callNormalPathToEntityCheck(EntityLivingBase target) {
        final PathNavigate navigator = this.mob.getNavigator();

        if (CustomNavigatorCheck.isCustomNavigator(navigator)) {
            /*
            Особый метод для особого навигатора - чтобы исключить логику копания на этот раз
             */
            ((ICustomNavigator) navigator).callPathToEntity_ReachingNormal(
                    target,
                    path -> processNormalPath(target, path), // Callback, т.к. асинхронная работа возможна
                    path -> {}
            );

        } else {
            /*
            Обычный навигатор - логика копания недоступна, значит - обычный метод
             */
            Path normalPath = navigator.getPathToEntityLiving(target);
            processNormalPath(target, normalPath); // Обычный вызов, т.к. обычный навигатор работает в основном потоке
        }
    }

    private void processNormalPath(EntityLivingBase target, Path p) {
        // TODO remove debug
        System.out.println("processNormalPath...");
        final ExtendedPath path = (ExtendedPath) p;
        if (path != null && path.getPathPoints() != null && path.getPathPoints().length > 0) {

            ExtendedPathPoint lastPoint = path.getFinalPathPoint_Extended();
            if (lastPoint != null) {

                // TODO remove debug
                System.out.println("hmmm...");

                AsyncBlockPosPool.AnotherPooledMutableBlockPos pos = AsyncBlockPosPool.retain(
                        lastPoint.x, lastPoint.y, lastPoint.z
                );
                if (target.getDistanceSq(pos) <= 4) {

                    // TODO remove debug
                    System.out.println("Normal path (not advanced) is valid!");

                    targetIsReachable();
                    resetUnreachableTargetFlag();
                    disableAdvancedReaching();

                    this.mob.getNavigator().setPath(path, this.mob.getAIMoveSpeed());

                }
                // TODO remove debug
                else {
                    System.out.println("Nope! Distance from final PathPoint to the target entity: " + target.getDistanceSq(pos));
                    target.world.getMinecraftServer().addScheduledTask(() -> {
                        target.attemptTeleport(pos.getX(), pos.getY(), pos.getZ());
                    });
                }
                AsyncBlockPosPool.release(pos);
            }
        }
    }

    private void disableAdvancedReaching() {
        /*
        Отключить продвинутое достижение пути, как только проверка убедится, что обычный путь к цели валидный.
        Не все продвинутые способы достижения подойдут сюда. Например - езда верхом на попугае должна остаться (иначе моб упадёт),
        а вот копание нужно отключить.
         */
        PathNavigate nav = this.mob.getNavigator();
        if (CustomNavigatorCheck.isCustomNavigator(nav)) {
            ICustomNavigator custom = (ICustomNavigator) nav;
            custom.disableDiggingMode();
            custom.updatePathAfterDiggingPermission();
        }
        // TODO ещё способы достижения
    }
}