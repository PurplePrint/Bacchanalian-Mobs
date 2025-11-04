package com.purplerupter.bacchanalianmobs.transport.parrot;

import com.purplerupter.bacchanalianmobs.etc.CommonConfig;
import com.purplerupter.bacchanalianmobs.aaalib.debug.Crash;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.pathfinding.Path;
import net.minecraft.pathfinding.PathNavigateFlying;
import net.minecraft.pathfinding.PathNavigateGround;
import net.minecraft.pathfinding.PathPoint;
import net.minecraft.world.World;

import javax.annotation.Nonnull;

import static com.purplerupter.bacchanalianmobs.BacchanalianMobs.debug;

// Этот класс решает, стоит ли вызвать попугая (если путь по земле невозможен/затруднён) или не стоит (если моб может настигнуть цель на своих двоих)
public class CheckIfAbyss {

    public static final float DISTANCE_TO_TARGET_TOLERANCE = 5 * 5; // Square distance

    private static short timer = 0;

    public static boolean checkIfAbyss(final EntityLiving mob, final @Nonnull EntityLivingBase target) {
        if (mob.getNavigator() instanceof PathNavigateGround) {
            boolean needNewPath = false;

            final Path normalPath = mob.getNavigator().getPathToEntityLiving(target);
            if (normalPath == null) {
                needNewPath = true;
            }

            if (!needNewPath) {
                final PathPoint finishPoint = normalPath.getFinalPathPoint();
                if (finishPoint != null) {
                    if (target.getDistanceSq(finishPoint.x, finishPoint.y, finishPoint.z) > DISTANCE_TO_TARGET_TOLERANCE) {
                        needNewPath = true;
                    }
                }
            }

            if (needNewPath) {
                EntityLiving flyingChecker = createFlyingEntity(mob);
                if (flyingChecker != null) {
                    Path airPath = flyingChecker.getNavigator().getPathToEntityLiving(target);
                    if (airPath != null) {

                        if (debug) { System.out.println("Mob cannot reach the target by ground - only by air"); }
                        return true;
                    }
                }
            }
        }

        return false; // Путь по земле найден или фейковый проверяющий не смог найти воздушный путь
    }

    // Метод для создания фейковой сущности, которая может летать
    private static EntityLiving createFlyingEntity(EntityLiving originalMob) {
        EntityLiving flyingChecker = null;

        try {
            // Создаем копию моба, но с воздушной навигацией
            flyingChecker = new EntityLiving(originalMob.world) {
                @Override
                protected PathNavigateFlying createNavigator(World worldIn) {
                    return new PathNavigateFlying(this, worldIn);
                }
            };

            // Переносим фейковую сущность на координаты оригинального моба
            flyingChecker.setPosition(originalMob.posX, originalMob.posY, originalMob.posZ);
            flyingChecker.setAttackTarget(originalMob.getAttackTarget());

        } catch (Exception e) {
            if (debug) { System.err.println("Unable to create fake flying entity"); }
            e.printStackTrace();
            if (CommonConfig.debugCrashGame) {
                Crash.crashGame();
            }
        }

        return flyingChecker;
    }

}
