package com.purplerupter.bacchanalianmobs.features.general.longleap;

import com.purplerupter.bacchanalianmobs.MutexConstants;
import com.purplerupter.bacchanalianmobs.aaalib.debug.Crash;
import com.purplerupter.bacchanalianmobs.ai.RotateBodyAndHeadAI;
import com.purplerupter.bacchanalianmobs.aiutils.passability.RoofChecker;
import com.purplerupter.bacchanalianmobs.aiutils.target.LawfulTarget;
import com.purplerupter.bacchanalianmobs.etc.CommonConfig;
import com.purplerupter.bacchanalianmobs.etc.datastorage.features.CustomLongLeap;
import com.purplerupter.bacchanalianmobs.etc.events.MobSpawnEventHandler;
import com.purplerupter.bacchanalianmobs.features.general.jumpoverpit.JumpOverPitAI;
import com.purplerupter.bacchanalianmobs.reaching.main.IReachingMethod;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.ai.EntityAITasks;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.WorldServer;

import javax.annotation.Nullable;

import static com.purplerupter.bacchanalianmobs.BacchanalianMobs.debug;

public abstract class LongLeapAI extends EntityAIBase implements IReachingMethod {
//    public static final int TASK_PRIORITY = 3;
//    public static final int TASK_PRIORITY = 2;
//    public static final int TASK_PRIORITY = 0;
    public static final int TASK_PRIORITY = 1;

    public static final int SHARED_MUTEX_BIT = 0x40;

    // Leap modes
//    private final Set<EnumLongLeapMode> leapModes = new HashSet<>();
    private boolean isJumpOverMode;
    private boolean isFeaturesNormalMode;
    private boolean isAbilityFriskyMode;
    private boolean isPathShorteningMode;

    // Objects
    protected final EntityLiving entity;
    private EntityPlayer target = null;

    // Focus
    public final int timeToFocus;
    private static final int defaultTimeToFocus = 100;
    private int focusTimer = 0;
    private final short sightAngleToFocus;
    private static final short defaultSightAngleToFocus = 2;
    private final short torsoAngleToFocus;
    private static final short defaultTorsoAngleToFocus = 2;

    // Conditions to perform leap
    private boolean readyToLeap = false;
    private boolean pause = false;
    public final short minDistanceToLeap;
    public static final short minDistanceToLeapDEFAULT = 16;
    public static final double tooHigh = 5.3;
    public static final double defaultLeapHeight = 3;

    // perform leap
    public boolean performLeap = false;
    private final double flightTime;
    private static final double defaultFlightTime = 3.0;
    private short normalDistance = Short.MIN_VALUE;
    private final int timerDefault;
    private static final int timerDefaultSetting = 100;
    private static final int timeToPause = 40;
    private int timer;

    // FIX: disable fall damage
    public boolean preventFallDamge = false;
    private static final int fallDamageTimerDefault = 10;
    private int fallDamageTimer = fallDamageTimerDefault;

    // Jump over pit reaching method
//    public boolean jumpOverPitMode = false;
    public boolean jumpOverPitFlag = false;

    // FIX:
    private boolean forcedRotationStart_already = false;
    private boolean forcedRotationStop_already = false;

    // Linked tasks
    private @Nullable JumpOverPitAI jumpOverPit;

    // bruh fix
    private boolean rEsEt = false;

    // bruh fix n2?
    private boolean reachingDisabledOnTargetChange_JumpOverPit = false;

//    public LongLeapAI(EntityLiving entity) {
//        this.entity = entity;
//
//        this.minDistanceToLeap = minDistanceToLeapDEFAULT;
//        this.flightTime = defaultFlightTime;
//        this.timer = timerDefaultSetting;
//        this.timerDefault = timerDefaultSetting;
//
//        this.timeToFocus = defaultTimeToFocus;
//        this.sightAngleToFocus = defaultSightAngleToFocus;
//        this.torsoAngleToFocus = defaultTorsoAngleToFocus;
//    }

    public LongLeapAI(
            final EntityLiving entity, final int mutex,
            final short minDistanceToLeap,
            final double flightTime, final short timeToFocus, final short sightAngleToFocus, final short torsoAngleToFocus
    ) {
        this.entity = entity;

        this.minDistanceToLeap = minDistanceToLeap;
        this.flightTime = flightTime;

        this.timer = timerDefaultSetting;
        this.timerDefault = timerDefaultSetting;

        this.timeToFocus = timeToFocus * 20;
        this.sightAngleToFocus = sightAngleToFocus;
        this.torsoAngleToFocus = torsoAngleToFocus;

//        this.setMutexBits(1 | 2 | 3 | 4 | 5); // TODO нормальный mutex bits, а не все числа сразу!
        final int actualMutex;
        if (mutex == Integer.MIN_VALUE) {
//            actualMutex = (SHARED_MUTEX_BIT);
            actualMutex = (SHARED_MUTEX_BIT | MutexConstants.LEAP_ANY_TYPE);
        } else {
//            actualMutex = (SHARED_MUTEX_BIT | mutex);
            actualMutex = (SHARED_MUTEX_BIT | MutexConstants.LEAP_ANY_TYPE | mutex);
        }
        this.setMutexBits(actualMutex);
    }

    @Override
    public boolean shouldExecute() {
        if (this.reachingDisabledOnTargetChange_JumpOverPit) {
            return false;
        }

        if (this.rEsEt) {
            return false;
        }

//        if (this.jumpOverPitMode && !this.jumpOverPitFlag) {
        boolean restrictOnlyToJumpOver = isRestrictOnlyToJumpOver();
        if (restrictOnlyToJumpOver && !this.jumpOverPitFlag) {
            return false;
        } else if (restrictOnlyToJumpOver && this.jumpOverPitFlag) {
            return condition(false);
        }

        if (condition(isCheckDistanceRequired())) {
            if (!tooCloseAndTooHigh()) {
                return true;
            }
        }

        return false;
    }

    @Override
    public void startExecuting() {
        if (!LawfulTarget.lawfulTarget(this.target)) {
            this.target = (EntityPlayer) this.entity.getAttackTarget();
        }
        if (this.normalDistance == Short.MIN_VALUE) {
            this.normalDistance = this.minDistanceToLeap;
        }

        if (!this.forcedRotationStart_already) {
            RotateBodyAndHeadAI.enableRotationForMob(this.entity);
            this.forcedRotationStart_already = true;
        }

        // bruh
        stopReset();
    }

    @Override
    public boolean shouldContinueExecuting() {
        if (this.reachingDisabledOnTargetChange_JumpOverPit) {
            return false;
        }

        // bruh
        if (this.rEsEt) {
            return false;
        }

        if (this.performLeap) {
            return true;
        }

        if (this.entity.ticksExisted % 20 == 0) {
//            return this.entity.getAttackTarget() != null && (this.entity.getAttackTarget() instanceof EntityPlayer);
            return LawfulTarget.lawfulTarget(this.entity.getAttackTarget(), true);
        }

        return true;
    }

    @Override
    public void updateTask() {
        if ( (this.preventFallDamge || this.performLeap) && this.entity.ticksExisted % 5 == 0 ) {
            tryToReset();
        }

        if (this.performLeap) {
            return;
        }

        if (!this.forcedRotationStart_already) {
            RotateBodyAndHeadAI.enableRotationForMob(this.entity);
            this.forcedRotationStart_already = true;
        }

////        if (this.entity.ticksExisted % 5 == 0) {
//        if (true) {
//            boolean cached1 = true;
//            if (this.entity.ticksExisted % 10 == 0 || this.focusWhileNoPathCachedFirstTime) {
//                if (this.entity.getAttackTarget() instanceof EntityPlayer) {
//                    this.target = (EntityPlayer) this.entity.getAttackTarget();
////                    cached1 = (this.entity.getNavigator().noPath() && this.target != null);
//                    cached1 = (this.entity.getNavigator().noPath() && LawfulTarget.lawfulTarget(this.target));
//                } else {
//                    cached1 = false;
//                }
//                if (this.focusWhileNoPathCachedFirstTime) {
//                    this.focusWhileNoPathCachedFirstTime = false;
//                }
//            }
//
//            if (cached1) {
//                // Смотреть в сторону цели чтобы можно было произвести фокус.
//                // Моб и так будет смотреть на цель, если идёт атаковать. Но в случае, если нужно перепрыгнуть яму (то есть - нет "нормального" пути), моб не будет смотреть на цель.
//                rotateBodyAndHead(this.entity, this.target);
//            }
//        }

        if (this.entity.ticksExisted % 20 == 0) {

            if (condition(isCheckDistanceRequired())) { // TODO моб не будет прыгать через яму,
                // если расстояние слишком маленькое. Исправить! // TODO Проверил - моб прыгает через небольшие ямы, так что это ложь
//                this.timer -= 20;
                if (processFocus()) {
                    this.focusTimer += 20;
                } else {
                    resetTimer();
                }
            } else {
                resetTimer();
            }

            if (this.pause) {
                this.timer -= 20;
                if (this.timer <= 0) {
                    this.readyToLeap = true;
                    this.pause = false;
                } else {
                    return;
                }
            }

            if (this.focusTimer >= this.timeToFocus && !this.readyToLeap) {
                this.readyToLeap = true;
            }

//            if (this.timer <= 0) {
            if (this.readyToLeap) {
                resetTimer();

                // already checked at this moment
//                if (!condition()) {
//                    resetTask();
//                    return;
//                }
                if (tooCloseAndTooHigh()) {
                    resetTask();
                    return;
                }

                int leapHeight = (int) defaultLeapHeight;
                if (RoofChecker.isRoofTooClose(this.entity, leapHeight)) {
                    shortPause();
                    return;
                }

                final Vec3d leapVector = LeapVector.getLeapVector(this.entity, this.target, this.flightTime, this.normalDistance);

                startLeap();

                /**
                 * visuals
                 */
                spawnParticles();

                this.entity.motionX = leapVector.x;
                this.entity.motionY = leapVector.y;
                this.entity.motionZ = leapVector.z;
                this.entity.velocityChanged = true;

                finishLeap();

//                // TODO remove debug
//                for (EntityPlayer player : this.entity.world.playerEntities) {
//                    player.sendMessage(new TextComponentString(this.getClass().getSimpleName()));
//                }
            }

        }
    }

    private void spawnParticles() {
        if (this.entity.world instanceof WorldServer) {
            ((WorldServer)this.entity.world).spawnParticle(
                    EnumParticleTypes.CLOUD,
                    this.entity.posX,
                    this.entity.posY,
                    this.entity.posZ,
                    25,    // count
                    0.1,   // offsetX
                    0.1,   // offsetY
                    0.1,   // offsetZ
                    0.01   // speed
            );
        }
    }

    @Override
    public void resetTask() {
        reset();
        markReset();
    }

    private void markReset() {
        this.rEsEt = true;
    }

    private void stopReset() {
        this.rEsEt = false;
    }

    private boolean processFocus() {
        // Вектор взгляда моба
//        final Vec3d mobLookVec = entity.getLook(1.0F).normalize();
        final Vec3d mobLookVec = new Vec3d(
                -Math.sin(Math.toRadians(entity.rotationYawHead)),
                0,
                Math.cos(Math.toRadians(entity.rotationYawHead))
        ).normalize();
        // Вектор направления движения моба, рассчитанный на основе поворота туловища (rotationYaw)
        final Vec3d mobMoveVec = new Vec3d(
                -Math.sin(Math.toRadians(entity.rotationYaw)),
                0,
                Math.cos(Math.toRadians(entity.rotationYaw))
        ).normalize();

        // Вектор от моба к игроку
        final Vec3d directionToPlayer = this.target.getPositionVector().subtract(entity.getPositionVector()).normalize();

        // Вектор направления к игроку в плоскости XZ (обнуляем Y)
        final Vec3d directionToPlayerXZ = new Vec3d(directionToPlayer.x, 0, directionToPlayer.z).normalize();

        // Рассчитываем угол между направлением взгляда моба и направлением к игроку
//        double lookAngle = Math.toDegrees(Math.acos(mobLookVec.dotProduct(directionToPlayer)));
        final double clamped = MathHelper.clamp(mobLookVec.dotProduct(directionToPlayer), -1.0, 1.0);
        final double lookAngle = Math.toDegrees(Math.acos(clamped));
        // Рассчитываем угол между направлением туловища моба и направлением к игроку
        final double moveAngle = Math.toDegrees(Math.acos(mobMoveVec.dotProduct(directionToPlayerXZ)));

        // Проверяем, находится ли угол взгляда и направления туловища в пределах допустимого отклонения
        final boolean isLookingAtPlayer = lookAngle <= this.sightAngleToFocus;
        final boolean isMovingTowardsPlayer = moveAngle <= this.torsoAngleToFocus;

        // TODO remove debug
        if (debug) { System.out.println("Look angle: " + lookAngle + " >> CONDITION: " + isLookingAtPlayer); }
        if (debug) { System.out.println("Moving angle: " + moveAngle + " >> CONDITION: " + isMovingTowardsPlayer); }

        return isLookingAtPlayer && isMovingTowardsPlayer;
    }

    private boolean condition() {
        return condition(true);
    }

    private boolean condition(boolean checkDistance) {
        if (!correctState()) {
            return false;
        }

//        if (this.entity.getAttackTarget() == null) {
//            return false;
//        }
//        if (!(this.entity.getAttackTarget() instanceof EntityPlayer)) {
//            return false;
//        }
//        if (!this.entity.getAttackTarget().isEntityAlive()) {
//            return false;
//        }
        if (!lawfulTarget()) {
            return false;
        }

        if (!this.entity.canEntityBeSeen(this.entity.getAttackTarget())) {
            return false;
        }

        // TODO что делать если цель летает?
        if (this.entity.getAttackTarget().isAirBorne) {
            return false;
        }
        if (this.entity.getAttackTarget().isElytraFlying()) {
            return false;
        }

        this.target = (EntityPlayer) this.entity.getAttackTarget();

        if (checkDistance) {
            if ( (new BlockPos(this.entity))
                    .getDistance( (int) this.target.posX, (int) this.entity.posY, (int) this.target.posZ )
                    < this.minDistanceToLeap ) {
//                System.out.println("checkDistance");
                return false;
            }
        }

        return true;
    }

    private boolean lawfulTarget() {
        return LawfulTarget.lawfulTarget(this.entity.getAttackTarget(), true);
    }

    // TODO один метод на весь мод!
    private boolean correctState() {
        if (!this.entity.isEntityAlive()) {
            return false;
        }
        if (this.entity.isRiding()) {
            return false;
        }
        if (this.entity.isInLava()) {
            return false;
        }
        if (this.entity.isInWater()) {
            return false;
        }

        if (this.entity.isOnLadder()) {
            return false;
        }

        if (!this.entity.onGround) {
            return false;
        }

        return true;
    }

    private boolean tooCloseAndTooHigh() {
        if (this.performLeap) {
            return false;
        }

//        double distanceXZ = this.entity.getDistanceSq(
//                this.entity.getAttackTarget().posX,
//                this.entity.posY,
//                this.entity.getAttackTarget().posZ
//        );
//        double distanceY = this.entity.getAttackTarget().posY - this.entity.posY;
//
//        if (distanceXZ < this.minDistanceToLeap && distanceY >= tooHigh) {
//            return true;
//        }
//
//        return false;

        return tooCloseAndTooHigh(this.entity, this.entity.getAttackTarget(), this.minDistanceToLeap);
    }

    public static boolean tooCloseAndTooHigh(EntityLiving entity, EntityLivingBase target, double minDistanceToLeap) {
        final double distanceXZ = entity.getDistanceSq(
                target.posX,
                entity.posY,
                target.posZ
        );
        final double distanceY = target.posY - entity.posY;

        if (distanceXZ < minDistanceToLeap && distanceY >= tooHigh) {
            return true;
        }

        return false;
    }

    public static boolean tooCloseAndTooHigh(final EntityLiving entity, final EntityLivingBase target) {
        return tooCloseAndTooHigh(entity, target,
                getMinDistanceToLeap(entity)
        );
    }

    public static double getMinDistanceToLeap(final EntityLiving mob) {
        for (EntityAITasks.EntityAITaskEntry taskEntry : mob.tasks.taskEntries) {
//            if (taskEntry.action instanceof LongLeapAI) {
            if (taskEntry.action instanceof LongLeapAIMutex) {
//                return ((LongLeapAI) taskEntry.action).minDistanceToLeap;
                return ((LongLeapAIMutex) taskEntry.action).minDistanceToLeap;
            }
        }

        return Double.MIN_VALUE;
    }

    private void startLeap() {
        this.performLeap = true;
        this.preventFallDamge = true;

        if (!this.forcedRotationStop_already) {
            RotateBodyAndHeadAI.disableRotationForMob(this.entity);
            this.forcedRotationStop_already = true;
        }
    }

    /**
     * Этот метод сбрасывает все поля в то состояние, при котором прыжок не будет выполнен снова.
     * Это работает по принципу: Прыжок, запущенный до этого, выполнится, но следующие прыжки после него - нет.
     */
    private void finishLeap() {
        resetTask();
        resetLinkedTasks();
    }

    private void resetLinkedTasks() {
        resetJumpOverPitTask();
    }

    private void resetJumpOverPitTask() {
        if (this.jumpOverPit != null) {
            this.jumpOverPit.resetJumpOverPit();

        } else {
            JumpOverPitAI.resetJumpOverPitForMob(this.entity);
        }
    }

    private void resetTimer() {
        this.timer = timerDefault;
        this.focusTimer = 0;
    }

    private void shortPause() {
        if (!this.performLeap) {
            this.timer = timeToPause;
            this.readyToLeap = false;
            this.pause = true;
        }
    }

    private void tryToReset() {
        if (this.entity.onGround || this.entity.isInWater() || this.entity.isInLava() || this.entity.isOnLadder()) {
            this.fallDamageTimer--;
            if (this.fallDamageTimer <= 0) {

                reset();

            }
        }
    }

    public void reset() {
        this.fallDamageTimer = fallDamageTimerDefault;
        this.preventFallDamge = false;
        this.performLeap = false;
        this.focusTimer = 0;
        this.readyToLeap = false;
        resetForcedRotation();
    }

    private void resetForcedRotation() {
        this.forcedRotationStart_already = false;
        this.forcedRotationStop_already = false;
    }

//    public void setAsJumpOverPitMode() {
//        this.jumpOverPitMode = true;
//    }

    public void startJumpOverPit() {
        this.jumpOverPitFlag = true;

        this.reachingDisabledOnTargetChange_JumpOverPit = false;

        // bruh
        stopReset();
    }
    public void stopJumpOverPit() {
        this.jumpOverPitFlag = false;
    }

    public void addModeToTask(final EnumLongLeapMode mode) {
        switch (mode) {
            case FEATURES_JUMP_OVER:
                this.isJumpOverMode = true;
                break;
            case ABILITY_FRISKY:
                this.isAbilityFriskyMode = true;
                break;
            case FEATURES_NORMAL:
                this.isFeaturesNormalMode = true;
                break;
            case PATH_SHORTENING:
                this.isPathShorteningMode = true;
                break;
        }
    }

    private boolean isRestrictOnlyToJumpOver() {
        return (this.isJumpOverMode) && (!this.isFeaturesNormalMode && !this.isAbilityFriskyMode);
    }

    private boolean isCheckDistanceRequired() {
        if (this.isJumpOverMode && this.jumpOverPitFlag) {
            return false;
        }

        return true;
    }


    // Normal LongLeap
    public static void setLongLeapAIToMob_NORMAL(final EntityLiving mob, final EnumLongLeapMode mode, final CustomLongLeap leapConfig) {
        setLongLeapAIToMob(mob, mode, leapConfig, null);
    }

    // Normal LongLeap and also JumpOverPit
    public static void setLongLeapAIToMob(
            final EntityLiving mob, final EnumLongLeapMode mode, final CustomLongLeap leapConfig,
            final @Nullable JumpOverPitAI jumpOverPit
    ) {
        setLongLeapAIToMob(mob, mode, jumpOverPit,
                leapConfig.minDistanceToLeap, leapConfig.flightTime,
                leapConfig.focusTimer, leapConfig.sightAngleToFocus, leapConfig.torsoAngleToFocus
        );
    }

    // Ability 'Frisky'
    public static void setLongLeapAIToMob_FRISKY(
            final EntityLiving mob, final EnumLongLeapMode mode,
            final short minDistanceToLeap, final double flightTime, final short timeToFocus,
            final short sightAngleToFocus, final short torsoAngleToFocus
    ) {
        setLongLeapAIToMob(
                mob, mode, null,
                minDistanceToLeap, flightTime, timeToFocus, sightAngleToFocus, torsoAngleToFocus
        );
    }

    // Main
    public static void setLongLeapAIToMob(
            final EntityLiving mob, final EnumLongLeapMode mode,
            final @Nullable JumpOverPitAI jumpOverPit,
            final short minDistanceToLeap, final double flightTime, final short timeToFocus,
            final short sightAngleToFocus, final short torsoAngleToFocus
    ) {
//        if (mode == EnumLongLeapMode.FEATURES_JUMP_OVER || mode == EnumLongLeapMode.PATH_SHORTENING) {
        if (mode == EnumLongLeapMode.FEATURES_JUMP_OVER) {

            LongLeapAIMutex leap = null;
            boolean needToApply = true;

            for (final EntityAITasks.EntityAITaskEntry entry : mob.tasks.taskEntries) {
                if (entry.action instanceof LongLeapAIMutex) {
                    leap = (LongLeapAIMutex) entry.action;
                    needToApply = false;
                    break;
                }
            }

            if (leap == null) {
                leap = new LongLeapAIMutex(mob, minDistanceToLeap, flightTime, timeToFocus, sightAngleToFocus, torsoAngleToFocus);
            }

            addMode(leap, mode);

            if (needToApply) {
                mob.tasks.addTask(LongLeapAI.TASK_PRIORITY, leap); // TODO source of priority!
                MobSpawnEventHandler.enableForcedRotationAI(mob); // TODO перенести в другой класс!
            }

            if (jumpOverPit != null) {
                leap.linkJumpOverPitTask(jumpOverPit);
            }

        } else if (mode == EnumLongLeapMode.FEATURES_NORMAL || mode == EnumLongLeapMode.ABILITY_FRISKY) {

            LongLeapAINormal leap = null;
            boolean needToApply = true;

            for (final EntityAITasks.EntityAITaskEntry entry : mob.tasks.taskEntries) {
                if (entry.action instanceof LongLeapAINormal) {
                    leap = (LongLeapAINormal) entry.action;
                    needToApply = false;
                    break;
                }
            }

            if (leap == null) {
                leap = new LongLeapAINormal(mob, minDistanceToLeap, flightTime, timeToFocus, sightAngleToFocus, torsoAngleToFocus);
            }

            addMode(leap, mode);

            if (needToApply) {
                mob.tasks.addTask(LongLeapAI.TASK_PRIORITY, leap); // TODO source of priority!
                MobSpawnEventHandler.enableForcedRotationAI(mob); // TODO перенести в другой класс!
            }

        } else {

            System.err.println("Invalid " + mode.getClass().getSimpleName() + " value: " + mode);
            if (CommonConfig.debugCrashGame) {
                Crash.crashGame();
            }
        }
    }

    public static void addMode(final EntityLiving mob, final EnumLongLeapMode mode) {
        for (final EntityAITasks.EntityAITaskEntry entry : mob.tasks.taskEntries) {
            if (entry.action instanceof LongLeapAIMutex) {
                LongLeapAI.addMode(((LongLeapAI) entry.action), mode);
                return;
            }
        }
    }

    public static void addMode(final LongLeapAI task, final EnumLongLeapMode mode) {
        task.addModeToTask(mode);
    }

    public void linkJumpOverPitTask(final JumpOverPitAI jumpOverPit) {
        if (this.jumpOverPit == null) {
            this.jumpOverPit = jumpOverPit;
        }
    }


    public enum EnumLongLeapMode {
        DEFAULT,
        ABILITY_FRISKY,
        FEATURES_NORMAL,
        FEATURES_JUMP_OVER,
        PATH_SHORTENING,
        ;
    }

    @Override
    public void stopAdvancedReaching() {
        this.reachingDisabledOnTargetChange_JumpOverPit = true;
    }

}