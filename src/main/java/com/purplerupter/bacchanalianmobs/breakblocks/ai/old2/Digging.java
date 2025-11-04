package com.purplerupter.bacchanalianmobs.breakblocks.ai.old2;

import com.purplerupter.bacchanalianmobs.aaalib.debug.Crash;
import com.purplerupter.bacchanalianmobs.aiutils.BlockAboveAbyss;
import com.purplerupter.bacchanalianmobs.aiutils.target.LawfulTarget;
import com.purplerupter.bacchanalianmobs.breakblocks.util.CanHarvest;
import com.purplerupter.bacchanalianmobs.etc.CommonConfig;
import com.purplerupter.bacchanalianmobs.etc.datastorage.CustomMobBreaking;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.ai.EntityAITasks;
import net.minecraft.pathfinding.Path;
import net.minecraft.pathfinding.PathPoint;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.common.util.FakePlayerFactory;

import javax.annotation.Nullable;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static com.purplerupter.bacchanalianmobs.BacchanalianMobs.debug;

public class Digging extends EntityAIBase {
    public static final int TASK_PRIORITY = 5; // Если моб увидит цель для атаки в процессе копания - задача будет сброшена

    private final EntityLiving digger;
    private final World world;
    private final CustomMobBreaking breakingConfig;

    private boolean diggingEnabled = false;
    private boolean firstLaunch = true;

    private @Nullable EntityLivingBase target = null;
    private @Nullable BlockPos targetPos = null;
    private @Nullable FakePlayer cachedTarget = null;
    private @Nullable Path cachedPath = null; // TODO нужно ли?

    private Vec3d lookPos; // TODO нужно ли, или использовать другую механику направления взгляда?

    private int realTargetCounter = 0;
    private int fakeTargetToDigCounter = 0;

    private @Nullable BlockPos curBlock = null;
    private int scanTick = 0;
    private int digTick = 0;

    private BlockPos stuckPos = null;
    private final float stuckDistance = 2F; // TODO from config
    private int stuckTick = 0;
    public static final int normalWaitTimeBeforeStart = 20;

    private boolean shouldContinueCached = true;
    private final short shouldContinueInterval = 20;

    public Digging(final EntityLiving digger, final CustomMobBreaking breakingConfig) {
        this.digger = digger;
        this.world = digger.world;
        this.breakingConfig = breakingConfig;
    }

    @Override
    public boolean shouldExecute() {
        /*
        Задача включается на стороне - централизованной логикой достижения цели
         */
        if (!this.diggingEnabled) {
            return false;
        }

        if (invalidTarget()) {
            return false;
        }

        if (this.firstLaunch) {
            this.firstLaunch = false;
            initDigging(); // Нужно инициировать объекты именно здесь - они дают данные для вычислений (какой блок копать следующим).
            // Проваленные вычисления - 'shouldExecute() == false'
        }

        // TODO
        final boolean should = shouldExecuteCondition();
        if (!should) {
            resetAllStates(); // Были инициированы в 'initDigging()'
        }
        return should;
    }

    private boolean invalidTarget() {
        return !LawfulTarget.lawfulTarget(this.digger.getAttackTarget());
    }

    private boolean shouldExecuteCondition() {
        return validBlockForStart();
    }

    private boolean validBlockForStart() {
        this.processCurBlock();
//        System.out.println("Valid block for start? " + this.curBlock != null); // TODO remove debug
        return this.curBlock != null;
    }

    private void processCurBlock() {
        this.curBlock = (
                this.useCurBlockCondition() ? this.curBlock : this.getNextBlock()
        );
    }

    private boolean useCurBlockCondition() {
        return (this.curBlock != null
//                && this.digger.world.getBlockState(this.curBlock).getMaterial().blocksMovement() // TODO это правильная проверка? Может, нужна другая?
//                && this.digger.world.isAirBlock(this.curBlock) // Что за чушь, как оно здесь оказалось?
                && this.digger.getDistanceSq(this.curBlock) <= 16.0
                && this.canHarvest(this.digger, this.curBlock)
        );
    }

    @Override
    public void startExecuting() {
//        this.firstLaunch = false;
//        initDigging();
    }

    private void initDigging() {
        updateTarget();
        cacheTarget();
    }

    private void updateTarget() {
        this.target = this.digger.getAttackTarget();
        this.targetPos = new BlockPos(this.target); // Защита от NPE в shouldExecute()
    }

    private void cacheTarget() {
        this.cachedTarget = createFakeTarget();
    }

    private FakePlayer createFakeTarget() {
        final FakePlayer fake = FakePlayerFactory.getMinecraft((WorldServer) this.world);
        fake.setPosition(this.target.posX, this.target.posY, this.target.posZ);
        return fake;
    }

    @Override
    public boolean shouldContinueExecuting() {
        if (this.digger.ticksExisted % this.shouldContinueInterval == 0) {
            this.shouldContinueCached = shouldContinueCondition();
        }

        return this.shouldContinueCached;
    }

    private boolean shouldContinueCondition() {
        if (this.targetPos != null) {
            if (this.cachedTarget != null) {
                if (this.digger.getAttackTarget() != null) {
                    return isCachedTargetCounter();
                }
            }
        }

        return false;
    }

    private boolean isCachedTargetCounter() {
        final boolean isCachedTarget = isCachedTarget();

        if (isCachedTarget) {
            increaseFakeTargetCounter();
            decreaseRealTargetCounter();
        } else {
            increaseRealTargetCounter();
            decreaseFakeTargetCounter();
        }

        if (isCachedTarget) {
            return true;
        } else {
            return fakeTargetInertCondition();
        }
    }

    private boolean fakeTargetInertCondition() {
        decreaseFakeTargetCounter(); // Повторное уменьшение - как штраф
        return this.fakeTargetToDigCounter > 5; // TODO from config
    }

    private void decreaseRealTargetCounter() {
        this.realTargetCounter -= 1;
        this.realTargetCounter = Math.max(this.realTargetCounter, 0);
    }

    private void increaseRealTargetCounter() {
        if (this.realTargetCounter == Integer.MAX_VALUE) {
            return;
        }
        this.realTargetCounter += 1;
    }

    private void decreaseFakeTargetCounter() {
        this.fakeTargetToDigCounter -= 1;
        this.fakeTargetToDigCounter = Math.max(this.fakeTargetToDigCounter, 0);
    }

    private void increaseFakeTargetCounter() {
        if (this.fakeTargetToDigCounter == Integer.MAX_VALUE) {
            return;
        }
        this.fakeTargetToDigCounter += 1;
    }

    private boolean isCachedTarget() {
        // Во время копания, моб должен быть заагрен на фейковую цель, кэширующую положение реальной цели.
        // Так - моб будет ожидать, что цель осталась на том же месте, потому что во время копания,
        // моб не может знать о передвижениях цели (нет прямой видимости из-за толщи блоков).
        return this.digger.getAttackTarget() instanceof FakePlayer;
    }

    @Override
    public void resetTask() {
        resetDiggingPermission(); // TODO нужно ли?
        resetAllStates();
    }

    private void resetDiggingPermission() {
        this.diggingEnabled = false;
    }

    private void resetAllStates() {
        if (this.target != null)
            this.target = null;
        if (this.cachedTarget != null)
            this.cachedTarget = null;
        if (this.targetPos != null)
            this.targetPos = null;
        if (this.cachedPath != null)
            this.cachedPath = null;

//        this.diggingEnabled = false;
        this.firstLaunch = true;

        // TODO нужно ли их сбрасывать?
        this.realTargetCounter = 0;
        this.fakeTargetToDigCounter = 0;

        if (this.curBlock != null)
            this.curBlock = null;
        this.scanTick = 0;
        this.digTick = 0;
        if (this.stuckPos != null)
            this.stuckPos = null;
        this.stuckTick = 0;

        this.shouldContinueCached = true;
    }


    @Override
    public void updateTask() {
        // TODO
    }


    private BlockPos getNextBlock() {
        return this.getNextBlock(this.digger, this.target, 5.0);
    }

    private BlockPos getNextBlock(final EntityLiving entityLiving, final EntityLivingBase target, final double dist) {
        final BlockPos result = getPosFromPath(entityLiving, target, dist);
        if (result != null) {
            return result;

        } else {
            // TODO нужно ли?
            return getPosFallbackRough(entityLiving);
        }
    }

    private BlockPos getPosFallbackRough(final EntityLiving entityLiving) {
        // TODO слишком частые проверки законности цели
//        if (!LawfulTarget.lawfulTarget(target)) {
//            System.err.println("Unexpected error: target is not lawful!");
//            if (CommonConfig.debugCrashGame) {
//                Crash.crashGame();
//            }
//            return null;
//        }

        final Vec3d targetVec = new Vec3d(
                target.posX,
//                target.posY + 1.5,
                target.posY + 1.1,
                target.posZ
        );

        double dx = Math.abs(target.posX - entityLiving.posX);
        double dz = Math.abs(target.posZ - entityLiving.posZ);
        boolean useXAsPrimary = dx > dz;

        // Центр по второстепенной координате
        double fixedCoord = useXAsPrimary ? entityLiving.posZ : entityLiving.posX;

        // Основная ось: X или Z
        List<Double> rayPointsPrimary = new ArrayList<>();
        double offsetStart = useXAsPrimary ? entityLiving.posX : entityLiving.posZ;
        offsetStart -= (entityLiving.width / 2.0);
        double firstPoint = entityLiving.width - 0.5;
        rayPointsPrimary.add(firstPoint + offsetStart);
        if (firstPoint >= 1.0) {
            short limit = (short) firstPoint;
            for (short i = 0; i < limit; i++) {
                double next = i + 0.5 + offsetStart;
                rayPointsPrimary.add(next);
            }
        }

        // Высота
        final List<Double> rayPointsY = new ArrayList<>();
        final double firstPointY = entityLiving.height - 0.5;
        rayPointsY.add(firstPointY + entityLiving.posY);
        if (firstPointY >= 1.0) {
            short limit = (short) (firstPointY);
            for (short i = 0; i < limit; i++) {
                double nextPointY = i + 0.5 + entityLiving.posY;
                rayPointsY.add(nextPointY);
            }
        }

        final Set<Short> processedPrimary = new HashSet<>();
        final Set<Short> processedY = new HashSet<>();

        short iPrimary = (short) entityLiving.world.rand.nextInt(rayPointsPrimary.size());
        while (!processedPrimary.contains(iPrimary)) {
            processedPrimary.add(iPrimary);
            processedY.clear();
            final double pointPrimary = rayPointsPrimary.get(iPrimary);

            short iY = (short) entityLiving.world.rand.nextInt(rayPointsY.size());
            while (!processedY.contains(iY)) {
                processedY.add(iY);
                double pointY = rayPointsY.get(iY);

                final Vec3d diggerPos = useXAsPrimary
                        ? new Vec3d(pointPrimary, pointY, fixedCoord)
                        : new Vec3d(fixedCoord, pointY, pointPrimary);

                final RayTraceResult ray = entityLiving.world.rayTraceBlocks(
                        diggerPos, targetVec,
                        false, true, false
                );
                if (ray != null && ray.typeOfHit == RayTraceResult.Type.BLOCK) {
                    final BlockPos rayPos = ray.getBlockPos();

                    final RayTraceResult secondRay = entityLiving.world.rayTraceBlocks(
                            diggerPos, new Vec3d(rayPos),
                            false, true, false
                    );
                    if (secondRay == null) {
                        continue;
                    }

                    if (secondRay.typeOfHit == RayTraceResult.Type.BLOCK && !secondRay.getBlockPos().equals(rayPos)) {
                        // TODO в теории выглядит здорово, но один тест (игрок на вершине дерева, моб ломает листву и делает ступеньки) показал, что под конец моб застопоривается.
//                        continue;
                        return secondRay.getBlockPos();
                    }

                    return rayPos;
                }
            }
        }

        return null;
    }

    private BlockPos getPosFromPath(final EntityLiving entityLiving, final EntityLivingBase target, final double dist) {
        /*
        Чем больше моб - тем просторнее нужен выкапываемый туннель
         */
        final int diggerWidth = MathHelper.ceil(entityLiving.width);
        final int diggerHeight = MathHelper.ceil(entityLiving.height);
        final int passMax = diggerWidth * diggerWidth * diggerHeight;
        if (passMax <= 0) {
            if (CommonConfig.debugCrashGame) {
                Crash.crashGame();
            }
            return null;
        }

        /*
        Следующий (или первый) блок на очереди для копания.
        Определяет, какой блок на пути нужно ломать, на основании размера хитбокса моба.
        Учитывается приоритет осей (сначала - высота, X и Z - потом).
         */
        final int y = this.scanTick % diggerHeight;
//        final int x = this.scanTick % (diggerWidth * diggerHeight) / diggerHeight;
        final int x = (this.scanTick % (diggerWidth * diggerHeight)) / diggerHeight; // Совет ChatGPT - явно выделить приоритеты операций
        final int z = this.scanTick / (diggerWidth * diggerHeight);
        final double rayX = x + Math.floor(entityLiving.posX) + 0.5 - diggerWidth / 2.0F;
        final double rayY = y + Math.floor(entityLiving.posY) + 0.5;
        final double rayZ = z + Math.floor(entityLiving.posZ) + 0.5 - diggerWidth / 2.0F;

        /*
        Точка в пределах хитбокса моба, откуда будет запущен луч
         */
        final Vec3d rayOrigin = new Vec3d(rayX, rayY, rayZ);
//        if (debug) { System.out.println("Ray origin: " + rayOrigin); } // TODO remove debug

        /*
        Точка, куда моб хочет пойти - следующий узел пути из навигатора, с учётом положения глаз моба
         */
        Vec3d rayGoal = getRealGoal(entityLiving);
        if (rayGoal == null) {
            return null;
        }

        /*
        Корректировка точки с учётом перебора блоков по размеру хитбокса
         */
//        // TODO broken (не применяется)
//        rayGoal.add(new Vec3d(x - diggerWidth / 2.0, y, z - diggerWidth / 2.0));
        rayGoal = rayGoal.add(new Vec3d(x - diggerWidth / 2.0, y, z - diggerWidth / 2.0));

        /*
        Направление из текущей точки к цели
         */
        final Vec3d direction = rayGoal.subtract(rayOrigin);
        final double absX = Math.abs(direction.x);
        final double absY = Math.abs(direction.y);
        final double absZ = Math.abs(direction.z);

        final Vec3d norm;
        if (absY >= absX && absY >= absZ) {
            // лестница вверх/вниз
            norm = new Vec3d(
                    Math.signum(direction.x) * 0.5,
                    Math.signum(direction.y),
                    Math.signum(direction.z) * 0.5
            ).normalize();
        } else {
            // вперёд по XZ
            norm = new Vec3d(
                    Math.signum(direction.x),
                    Math.signum(direction.y) * 0.5,
                    Math.signum(direction.z)
            ).normalize();
        }
        rayGoal = rayOrigin.add(norm.scale(dist));

        // Правильное направление взгляда
//        this.lookPos = new BlockPosExact(rayGoal);
        this.lookPos = rayGoal;

        final RayTraceResult ray = entityLiving.world.rayTraceBlocks(
                rayOrigin, rayGoal, false, true, false
        );
        this.scanTick = (this.scanTick + 1) % passMax; // Увеличивать счетчик только при удачном результате! Или нет...

        if (ray != null && ray.typeOfHit == RayTraceResult.Type.BLOCK) {
//            this.scanTick = (this.scanTick + 1) % passMax; // ChatGPT сначала посоветовал добавить внутрь 'if', а потом посоветовал убрать...

            final BlockPos pos = ray.getBlockPos();

            if (BlockAboveAbyss.isBlockAboveAbyss( this.digger.world, pos, (short) Math.ceil(entityLiving.height) )) {
                // Не нужно копать под себя, если внизу - пропасть
                return null;
            }

            if (this.canHarvest(entityLiving, pos)) {
                return pos;
            }
        }

        return null;
    }

    private Vec3d getRealGoal(final EntityLiving entityLiving) {
        final Path currentPath = this.digger.getNavigator().getPath();
        final boolean validCurrentPath = validPath(currentPath);
        final boolean validCachedPath = validPath(this.cachedPath);

        // TODO remove debug
        if (!validCurrentPath) {
            System.out.println("Current path is null!");
            Crash.crashGame();
        }

        if (validCurrentPath || validCachedPath) {

            if (validCurrentPath && !validCachedPath) {
                this.updateCachedPath(currentPath);
            } else if (validCurrentPath && !this.cachedPath.isSamePath(currentPath)) {
                this.updateCachedPath(currentPath);
            }

            return getRealGoal(entityLiving, validCurrentPath ? currentPath : this.cachedPath);

        } else {
            // TODO серьёзная проблема: по какой-то причине, иногда, во время копания, текущий путь моба становится null.
            //  Это заставляет сбрасывать задачу, что со стороны игрока выглядит как неуместная пауза, во время которой моб ведёт себя странно.
            if (debug) {
                if (currentPath == null) {
                    System.out.println("Path is null!");
                } else if (currentPath.isFinished()) {
                    System.out.println("Path is finished!");
                }
            }
            return null;
        }
    }

    private Vec3d getRealGoal(final EntityLiving entityLiving, final Path path) {
        int currentIndex = path.getCurrentPathIndex();

        final PathPoint next1 = path.getCurrentPathLength() > currentIndex + 1
                ? path.getPathPointFromIndex(currentIndex + 1) : null;
        if (next1 == null) {
            return null;
        }
        if (this.digger.getDistance(next1.x, next1.y, next1.z) < 1.0D) {
            return null;
        }

//            rayGoal = new Vec3d(next1.x + 0.5, next1.y + 0.5, next1.z + 0.5);
        return new Vec3d(next1.x + 0.5, next1.y + 0.45 + entityLiving.height / 2.0, next1.z + 0.5);
    }

    private static boolean validPath(final Path path) { // TODO перенести в отдельный класс
        return path != null && !path.isFinished();
    }

    private void updateCachedPath(final Path newPath) {
        this.cachedPath = newPath;
    }

    private boolean canHarvest(final EntityLiving entity, final BlockPos pos) {
        return CanHarvest.canHarvest(entity, pos, this.breakingConfig);
    }


    public void enableDigging() {
        this.diggingEnabled = true;
    }

    public void disableDigging() {
        this.diggingEnabled = false;
    }

    public static void enableDiggingForMob(final EntityLiving mob) {
        changeDiggingStateForMob(mob, true);
    }

    public static void disableDiggingForMob(final EntityLiving mob) {
        changeDiggingStateForMob(mob, false);
    }

    private static void changeDiggingStateForMob(final EntityLiving mob, final boolean state) {
        for (final EntityAITasks.EntityAITaskEntry entry : mob.tasks.taskEntries) {
            if (entry.action instanceof Digging) {
                if (state) {
                    ((Digging) entry.action).enableDigging();
                } else {
                    ((Digging) entry.action).disableDigging();
                }
                return;
            }
        }
    }

}