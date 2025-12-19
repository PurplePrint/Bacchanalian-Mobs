package com.purplerupter.bacchanalianmobs.reaching.check;

import com.purplerupter.bacchanalianmobs.aaalib.blockpos.AsyncBlockPosPool;
import com.purplerupter.bacchanalianmobs.aaalib.debug.Crash;
import com.purplerupter.bacchanalianmobs.aaalib.util.async.PathResultCallback;
import com.purplerupter.bacchanalianmobs.aiutils.main.AIConstants;
import com.purplerupter.bacchanalianmobs.aiutils.passability.ComplexFreeSpaceChecker;
import com.purplerupter.bacchanalianmobs.aiutils.passability.RoofChecker;
import com.purplerupter.bacchanalianmobs.aiutils.target.LawfulTarget;
import com.purplerupter.bacchanalianmobs.etc.datastorage.features.CustomJumpOverPit;
import com.purplerupter.bacchanalianmobs.etc.datastorage.features.CustomLongLeap;
import com.purplerupter.bacchanalianmobs.etc.debug.DebugMessages;
import com.purplerupter.bacchanalianmobs.features.general.longleap.LeapVector;
import com.purplerupter.bacchanalianmobs.features.general.longleap.LongLeapAI;
import com.purplerupter.bacchanalianmobs.pathfinding.newattempt.PurpleNavigateGround;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.pathfinding.Path;
import net.minecraft.pathfinding.PathFinder;
import net.minecraft.pathfinding.PathNavigateGround;
import net.minecraft.pathfinding.WalkNodeProcessor;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static com.purplerupter.bacchanalianmobs.BacchanalianMobs.debug;

public class JumpOverPitCheck {
    public static boolean jumpOverPitCheck(final EntityLiving mob, final CustomJumpOverPit jumpOverPit, final PathResultCallback callback) {
        if (jumpOverPit == null || jumpOverPit.leapConfig == null) {
            // Это непредвиденное поведение, т.к., если вызван этот метод, то CustomJumpOverPit должен существовать
            if (debug) { System.out.println("NULL!"); }
            DebugMessages.dataObjectIsNull(mob, jumpOverPit, CustomJumpOverPit.class.getSimpleName());
            return false;
//            return;
        }

        if (!LawfulTarget.lawfulTarget(mob.getAttackTarget())) {
            if (debug) { System.out.println("Target is not lawful!"); }
            // TODO Скорее всего, это излишняя проверка, так как она уже была выполнена ранее в коде AdvancedReachingAITask
            return false;
//            return;
        }

        final @Nullable EntityLivingBase target = mob.getAttackTarget();

        @Nullable Path newPathToTarget = mob.getNavigator().getPathToEntityLiving(target); // TODO оптимизировать и этот вызов
//        boolean anyPathUnavailable = newPathToTarget == null;
        boolean noPathCurrently = mob.getNavigator().noPath();
        boolean anyPathUnavailable = ((newPathToTarget == null || newPathToTarget.isFinished()) && noPathCurrently);

        // Оптимизация - преждевременное завершение
//        if (!anyPathUnavailable && !pathIsTooLong) {
        if (!anyPathUnavailable) {
            if (debug) { System.out.println("False!"); }
            return false;
//            return;
        }

        // Проверка, не находится ли цель на столбе
        if (target.posY - mob.posY >= mob.height) {
            if (LongLeapAI.tooCloseAndTooHigh(mob, target)) {
                // TODO дополнительные проверки
                if (debug) { System.out.println("Target is probably on a pillar. Using 'Jump Over Pit' is not advisable."); }
                return false;
//                return;
            }
        }

//        return ballisticCheck(mob, target, jumpOverPit);
//        ballisticCheck(mob, target, jumpOverPit, callback);
        return ballisticCheck(mob, target, jumpOverPit, callback);
    }

//    public static void ballisticCheck(
    public static boolean ballisticCheck(
            final EntityLiving mob, final EntityLivingBase target, final CustomJumpOverPit jumpOverPit,
            final PathResultCallback callback
    ) {
//        return ballisticCheck(mob, target, jumpOverPit, callback, false);
        if (!ballisticPreCheck(mob)) {
//            return;
            return false;
        }

//        ballisticCheck(mob, target, jumpOverPit, callback, false);
        return ballisticCheck(mob, target, jumpOverPit, callback, false);
    }

    public static boolean ballisticPreCheck(final EntityLiving mob) {
        // Если потолок слишком близко к мобу, то прыжок невозможен
        boolean roofIsTooClose = false;
//        if (RoofChecker.isRoofTooClose(mob, (int) Math.floor(mob.height))) {
        if (RoofChecker.isRoofTooClose(mob, RoofChecker.HeightSelectionMode.MOB_HEIGHT_TWICE)) {
            roofIsTooClose = true;
        }
        if (roofIsTooClose) {
            if (debug) { System.out.println("Roof is too close!"); }
            return false;
        }

        return true;
    }

    public static boolean ballisticCheck(
            final EntityLiving mob, final EntityLivingBase target, final CustomJumpOverPit jumpOverPit,
            final PathResultCallback callback, final boolean shorteningMode
    ) {
        // TODO Проверка, находится ли игрок на возвышении и за стеной (за баррикадой, или в корзине), а моб стоит вплотную снаружи
//        if (mob.getDistanceSq(target) <=
//                (mob.width * 2) * (mob.width * 2)
//        ) {
//            return false;
//        }

        // Проверка траектории полёта - безопасно ли прыгать, или моб упадёт в другую яму.
        // Актуально, если игрок стоит на небольшом пяточке земли между двумя оврагами, на столбе посреди бездны, и т.д..
        return !isPitOrWall(mob, target, jumpOverPit, callback, shorteningMode);
    }

    private static boolean isPitOrWall(
            final EntityLiving mob, final EntityLivingBase targetEntity, final CustomJumpOverPit jumpOverPit,
            final PathResultCallback callback,
            final boolean shorteningMode
    ) {
        final Vec3d velocity = calculateJumpVelocity(mob, targetEntity, jumpOverPit.leapConfig); // оригинальное поведение LongLeapAI
//        return !isSafeJump(mob.world, mob, targetEntity, velocity, mob.width, mob.height, jumpOverPit.leapConfig, callback, shorteningMode);
//        isSafeJump(mob.world, mob, targetEntity, velocity, mob.width, mob.height, jumpOverPit.leapConfig, callback, shorteningMode);
        return !isSafeJump(mob.world, mob, targetEntity, velocity, mob.width, mob.height, jumpOverPit.leapConfig, callback, shorteningMode);
    }

//    public static void isSafeJump(
    public static boolean isSafeJump(
            final World world, final EntityLiving mob, final EntityLivingBase targetEntity, Vec3d velocity,
            final double mobWidth, final double mobHeight, final CustomLongLeap leapConfig,
            final PathResultCallback callback, final boolean shorteningMode
    ) {
//        // TODO remove debug
//        for (StackTraceElement element : Thread.currentThread().getStackTrace()) {
//            System.out.println(element);
//        }

        try {
            Vec3d mobJumpImitation = mob.getPositionVector();

            double originDistance = mob.getPositionVector().squareDistanceTo(targetEntity.getPositionVector());
            double distanceThreshold = 3;
            distanceThreshold *= distanceThreshold;

            double modifyGravityFactor = 1.5; // Великий и могучий МЕТОД ТЫКА, блять!
            double actualGravity = AIConstants.MINECRAFT_GRAVITY_DOUBLE * modifyGravityFactor;

//            final int maxTicks = (int) Math.floor(leapConfig.flightTime * 20);
            final int maxTicks;
            if (shorteningMode) {
                maxTicks = 1_200;
            } else {
                maxTicks = (int) Math.floor(leapConfig.flightTime * 20);
            }
            for (int tick = 0; tick < maxTicks; tick++) {

                // применяем сопротивление и гравитацию
                velocity = velocity.add(0, -actualGravity, 0);
                velocity = new Vec3d(velocity.x * 0.98, velocity.y * 0.98, velocity.z * 0.98);
                // двигаем как в Minecraft
//                mobJumpImitation.move(MoverType.SELF, velocity.x, velocity.y, velocity.z);
                mobJumpImitation = mobJumpImitation.add(velocity);
//                Vec3d pos = mobJumpImitation.getPositionVector();

                if (!shorteningMode) {
                    double currentDistance = mobJumpImitation.squareDistanceTo(targetEntity.getPositionVector());
                    if (currentDistance / originDistance >= distanceThreshold) {
                        if (debug) { System.out.println("Too far from target!"); }
                        return false;
//                        return;
                    }
                }

                final AxisAlignedBB mobAABB = new AxisAlignedBB(
                        mobJumpImitation.x - mobWidth / 2, mobJumpImitation.y, mobJumpImitation.z - mobWidth / 2,
                        mobJumpImitation.x + mobWidth / 2, mobJumpImitation.y + mobHeight, mobJumpImitation.z + mobWidth / 2
                );

                final List<BlockPos> positions = getBlockPositionsInAABB(mobAABB);
//                Set<Integer> yValues = new HashSet<>();
                final IntOpenHashSet yValues = new IntOpenHashSet();
                for (final BlockPos blockPos : positions) {
                    yValues.add(blockPos.getY());
                }
                for (final BlockPos blockPos : positions) {

                    if (blockPos.getY() <= Collections.min(yValues)) { // Только для нижних блоков, так как уровень земли всегда снизу для летящих существ
                        boolean safetyBlock = !ComplexFreeSpaceChecker.isEmptyBlock(world,
                                blockPos.down(),
                                world.getBlockState(blockPos.down()),
//                                false,
                                false, // TODO спорный момент - считать ли жидкости безопасным для приземления блоком. Вероятнее всего - считать их таковыми будет правильно.
                                true,
                                false
                        );
                        if (safetyBlock) {

                            // Провести путь от точки приземления до цели, используя навигатор моба
//                            mobJumpImitation.setPosition(pos.x, pos.y, pos.z);
                            Path newPathToTarget;

                            if (debug) { System.out.println(mob.getNavigator().getClass().getSimpleName() + " navigator used"); }

//                            if (mob.getNavigator() instanceof CURSED_DOGHSIT_NAVIGATOR || mob.getNavigator() instanceof PurpleNavigateGround) {
                            if (mob.getNavigator() instanceof PurpleNavigateGround) {
                                newPathToTarget = null;
                                final PurpleNavigateGround navigator = (PurpleNavigateGround) mob.getNavigator();
                                final AsyncBlockPosPool.AnotherPooledMutableBlockPos pos = AsyncBlockPosPool.retain(mob);
                                navigator.getPathToPos_AsyncCallBack(
//                                        new BlockPos(mob),
                                        pos,
                                        callback,
                                        path -> {}
                                );

                                AsyncBlockPosPool.release(pos);

                            // Если у моба CustomNavigateGround - значит, асинхронный режим включен
                            } else if (mob.getNavigator() instanceof PathNavigateGround) { // Синхронное выполнение кода
//                                PathNavigateGround newNavigator = new PathNavigateGround(mobJumpImitation, world);
//                                PathNavigateGround newNavigator = new PathNavigateGround(mobJumpImitation, world);
//                                newPathToTarget = newNavigator.getPathToEntityLiving(targetEntity);
                                final PathFinder pathFinder = new PathFinder(new WalkNodeProcessor());
                                newPathToTarget = pathFinder.findPath(mob.world, mob, targetEntity, 32F); // TODO какую 'maxDistance' использовать???

                            } else {
                                newPathToTarget = null;
                                if (debug) { System.out.println("Navigator of mob " + mob + " is not instance of " + PathNavigateGround.class.getSimpleName()
                                        + "! It is: " + mob.getNavigator().getClass().getSimpleName()); }
                                Crash.crashGameIfAllowed();
                            }

                            if (newPathToTarget != null) {
                                if (debug) { System.out.println("Landing! At pos: " + blockPos); }
//                            world.setBlockState(blockPos.down(), Blocks.DIAMOND_BLOCK.getDefaultState()); // TODO remove debug
//                                return true;
                                final MinecraftServer server = mob.getEntityWorld().getMinecraftServer();
                                if (server != null) {
                                    server.addScheduledTask(() -> callback.onPathReady(newPathToTarget));
                                }
//                                return;
                                return true;

                            } else {
                                if (debug) { System.out.println("Position after leap (" + blockPos + ") cannot provide a accessible path to the target!"); }
                                continue;
                            }

                        }
                    }

                }

                // если провалился слишком глубоко
                if (mobJumpImitation.y <= 0 || mobJumpImitation.y >= world.getHeight()) {
                    if (debug) { System.out.println("Out of world!"); }
                    return false;
//                    return;
                }
            }

        } catch (Exception e) {
            if (debug) {
                System.err.println(e.getClass().getSimpleName() + ":");
                e.printStackTrace();
            }
            Crash.crashGameIfAllowed();
        }

        if (debug) { System.out.println("Return false"); }
        return false;
//        return;
    }

    private static List<BlockPos> getBlockPositionsInAABB(AxisAlignedBB box) {
        List<BlockPos> list = new ArrayList<>();
        int minX = MathHelper.floor(box.minX);
        int maxX = MathHelper.floor(box.maxX);
        int minY = MathHelper.floor(box.minY);
        int maxY = MathHelper.floor(box.maxY);
        int minZ = MathHelper.floor(box.minZ);
        int maxZ = MathHelper.floor(box.maxZ);

        for (int x = minX; x <= maxX; x++) {
            for (int y = minY; y <= maxY; y++) {
                for (int z = minZ; z <= maxZ; z++) {
                    list.add(new BlockPos(x, y, z));
                }
            }
        }

        return list;
    }

    private static boolean collidesWithBlock(World world, AxisAlignedBB box) {
        return !world.getCollisionBoxes(null, box).isEmpty();
    }

    public static Vec3d calculateJumpVelocity(final EntityLiving mob, final EntityLivingBase target, final CustomLongLeap leapConfig) {
        // original LongLeapAI behavior
        return LeapVector.getLeapVector(mob, target, leapConfig.flightTime, leapConfig.minDistanceToLeap);
    }
}
