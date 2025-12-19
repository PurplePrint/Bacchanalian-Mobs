package com.purplerupter.bacchanalianmobs.features.general.avoidexplosions;

import com.purplerupter.bacchanalianmobs.ai.TaskReseter;
import com.purplerupter.bacchanalianmobs.aiutils.positionfinder.RunAwayPosition;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.ai.EntityAITasks;
import net.minecraft.entity.ai.RandomPositionGenerator;
import net.minecraft.entity.monster.EntitySlime;
import net.minecraft.pathfinding.PathPoint;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

import javax.annotation.Nullable;

import static com.purplerupter.bacchanalianmobs.features.general.avoidexplosions.HandleTNT.AVOID_RADIUS;

public class EntityAIRunAway extends EntityAIBase {
//    public static final int TASK_PRIORITY = 1;
    public static final int TASK_PRIORITY = 0;
//    public static final int MUTEX = TASK_PRIORITY;
    public static final int MUTEX = 1 | 2 | 3 | 5;

    private final EntityLiving entity;
    private @Nullable Entity danger;
    private @Nullable BlockPos dangerPos = null;
    private @Nullable Vec3d target = null;

    private static final int AVOID_LIMIT = 30;

    private int runDuration = 0;
    private int runTicks;

    private boolean taskActive = false;
//    private boolean shouldContinueCached = false;

    // TODO remove debug
    boolean newPathAtFirstRun = true;
    private static final int interval = 10;

    private static final int SAFE_DISTANCE = 9; // TODO from config
    private static final int TIMEOUT_TICKS = 400; // TODO from config
    private int startRunOnTick = -1;

    public EntityAIRunAway(final EntityLiving entity) {
        this.entity = entity;

        this.runTicks = 0;

//        this.setMutexBits(3);
        this.setMutexBits(MUTEX); // Нужно ли?
    }

    @Override
    public boolean shouldExecute() {
        if (!this.isTaskActive()) {
            return false;
        }

        if (this.danger == null) {
            return false;
        }

        if (this.entity instanceof EntitySlime) {
            // bruh
            // TODO иной подход к форсированному движению в сторону от опасности для слизней - у них иная навигация
            return false;
        }

        this.dangerPos = new BlockPos(this.danger);
        return this.entity.getDistanceSq(this.dangerPos) <= AVOID_RADIUS * AVOID_RADIUS;
    }

    @Override
    public void startExecuting() {
//        this.shouldContinueCached = true;

        this.startRunOnTick = this.entity.ticksExisted;

//        Vec3d runTarget = getRandomPosition();

//        int bigCounter = 0;
//        boolean exit = false;

//        while (runTarget == null) {
//
//            while (bigCounter > ( ((int) AVOID_RADIUS) * ((int) AVOID_RADIUS) * ((int) (AVOID_RADIUS / 3)) )) {
//
//                runTarget = getRandomPosition();
//                if (runTarget != null) {
//                    exit = true;
//                    break;
//                }
//                bigCounter++;
//            }
//
//            if (!exit) {
//                for (int y = ((int) AVOID_RADIUS) + 1; y <= AVOID_LIMIT; y++) {
//                    for (int xz = ((int) AVOID_RADIUS) + 1; xz <= AVOID_LIMIT; xz++) {
//
//                        runTarget = getRandomPosition(xz, y);
//                        if (runTarget != null) {
//                            break;
//                        }
//
//                    }
//                }
//            }
//
//        }

        Vec3d runTarget = getRandomPosition();

        if (runTarget != null) {
//            moveToSafe(runTarget);
            this.target = runTarget;
//            System.out.println("Vector is: " + this.target); // TODO remove debug
        }

        if (this.target == null) {
//            System.out.println("Vector is null!"); // TODO remove debug
//            this.resetTask();
            this.resetTaskCorrectly();
        }
    }

    private double processSpeed() {
//        return this.entity.getNavigator().speed * 2;
//        return this.entity.getAIMoveSpeed() * 2;
        return 2;
    }

    @Override
    public boolean shouldContinueExecuting() {
        if (this.entity.ticksExisted % 10 == 0) {

            final boolean condition1 = this.danger != null && this.dangerPos != null && this.target != null;
            if (!condition1) {
                return false;
            }

            final boolean condition2 = this.entity.getDistanceSq(dangerPos) <= AVOID_RADIUS * AVOID_RADIUS;
            if (!condition2) {
                return false;
            }

            final boolean condition3 = this.runTicks < this.runDuration;
            if (!condition3) {
                return false;
            }

            final boolean condition4 = this.danger == null;
            if (condition4) {
                return false;
            }

//            final boolean condition5 = this.entity.getDistanceSq(this.dangerPos) > Square.of(SAFE_DISTANCE);
//            if (condition5) {
//                return false;
//            }

//            final boolean condition6 = this.entity.ticksExisted - this.startRunOnTick > TIMEOUT_TICKS;
//            if (condition6) {
//                return false;
//            }

        }

        return true;
    }

    private void resetTaskCorrectly() {
        TaskReseter.resetThisTasks(this.getClass(), this.entity);
    }

    @Override
    public void updateTask() {
        if (this.target == null) {
            return;
        }

        this.runTicks++;

        if (needNewPath()) {
            this.entity.getNavigator().tryMoveToXYZ(this.target.x, this.target.y, this.target.z, processSpeed());
        }
    }

    private boolean needNewPath() {
        // первый запуск мгновенно, оптимизация не нужна
        if (this.newPathAtFirstRun) {
            this.newPathAtFirstRun = false;
            return true;
        }

        // оптимизация - выполнять проверки не каждый тик, реже
        if (this.entity.ticksExisted % interval == 0) {

            if (this.entity.getNavigator().currentPath != null) {
                if (this.entity.getNavigator().currentPath.isFinished()) {
                    PathPoint finalPathPoint = this.entity.getNavigator().currentPath.getFinalPathPoint();
                    if (finalPathPoint != null) {
                        if ((new BlockPos(finalPathPoint.x, finalPathPoint.y, finalPathPoint.z)).distanceSq(target.x, target.y, target.z) > 1.2 * 1.2) {
                            return true;
                        }
                    }
                }

            } else {
                return true;
            }

        }

        return false;
    }

    @Override
    public void resetTask() {
        resetAllFields();
        resetPath();
        this.deactivateTask();
//        this.shouldContinueCached = false;
    }

    private void resetAllFields() {
        this.runTicks = 0;
        this.runDuration = 0;
        this.danger = null;
        this.dangerPos = null;
        this.target = null;
        this.newPathAtFirstRun = true;
    }

    private void resetPath() {
        this.entity.getNavigator().clearPath();
    }

    private Vec3d getRandomPosition() {
        return getRandomPosition((int)AVOID_RADIUS, (int)AVOID_RADIUS);
    }

    private Vec3d getRandomPosition(final int xz, final int y) {
        if (this.danger != null) {
            final Vec3d dangerPosition = this.danger.getPositionVector();

//            // TODO ненужный каст в EntityCreature, переделать!
//            return RandomPositionGenerator.findRandomTargetBlockAwayFrom((EntityCreature) this.entity, xz, y, dangerPosition);
            return RunAwayPosition.getRunAwayPosition(this.entity, dangerPosition, xz);
        }

        return null;
    }


    public boolean isTaskActive() {
        return this.taskActive;
    }

    public void activateTask() {
        changeActiveState(true);
    }

    public void deactivateTask() {
        changeActiveState(false);
    }

    private void changeActiveState(final boolean state) {
        this.taskActive = state;
    }

    public void setData(final Entity danger, final int runDuration) {
        this.danger = danger;
        this.runDuration = runDuration;
    }

    public static void activateRunAwayForMob(final EntityLiving mob, final Entity danger, final int runDuration) {
        for (final EntityAITasks.EntityAITaskEntry entry : mob.tasks.taskEntries) {
            if (entry.action instanceof EntityAIRunAway) {
                final EntityAIRunAway task = (EntityAIRunAway) entry.action;
                task.setData(danger, runDuration);
                task.activateTask();
                return;
            }
        }
    }

}