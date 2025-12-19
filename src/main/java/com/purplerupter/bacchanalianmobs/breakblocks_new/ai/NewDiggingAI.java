package com.purplerupter.bacchanalianmobs.breakblocks_new.ai;

import com.purplerupter.bacchanalianmobs.MutexConstants;
import com.purplerupter.bacchanalianmobs.aaalib.debug.Crash;
import com.purplerupter.bacchanalianmobs.aitemplate.AsyncDataContainer;
import com.purplerupter.bacchanalianmobs.aitemplate.AsyncEntityAIReaching;
import com.purplerupter.bacchanalianmobs.aitemplate.DataActionGroup;
import com.purplerupter.bacchanalianmobs.aiutils.BlockAboveAbyss;
import com.purplerupter.bacchanalianmobs.breakblocks.util.CanHarvest;
import com.purplerupter.bacchanalianmobs.etc.datastorage.CustomMobBreaking;
import com.purplerupter.bacchanalianmobs.reaching.ai.AdvancedReachingAI;
import it.unimi.dsi.fastutil.doubles.DoubleArrayList;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.shorts.ShortOpenHashSet;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.pathfinding.Path;
import net.minecraft.pathfinding.PathPoint;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.Vec3d;
import net.minecraftforge.common.util.FakePlayer;

import javax.annotation.Nullable;
import java.util.Set;

import static com.purplerupter.bacchanalianmobs.BacchanalianMobs.debug;

@Deprecated
public class NewDiggingAI extends AsyncEntityAIReaching {

    private final CustomMobBreaking breakingConfig;

    private @Nullable EntityLivingBase target = null;
    private @Nullable BlockPos targetPos = null;
    private @Nullable FakePlayer cachedTarget = null;
    private @Nullable Path cachedPath = null; // TODO нужно ли?

    private @Nullable BlockPos curBlock = null;
    private int scanTick = 0;
    private int digTick = 0;

    public NewDiggingAI(
            final EntityLiving entity, final CustomMobBreaking breakingConfig,
            final boolean asyncMode, final AdvancedReachingAI launcher
    ) {
        super(entity, asyncMode, launcher);

        this.breakingConfig = breakingConfig;
    }

    @Override
    public boolean shouldExecuteCustom() {
        if (!super.defaultShouldExecute()) {
            return false;
        }

        return true;
//        return this.reachingLauncher.isUnreachable(); // TODO
    }

//    @Override
//    public int shouldExecuteUpdateInterval() {
//        return super.getDefaultShouldExecuteInterval();
//    }

    @Override
    public int getTaskPriority() {
        return 1;
    }

    @Override
    public int getMutexBit() {
        return MutexConstants.REACHING_AND_RELATED;
    }

    @Override
    public int shouldContinueUpdateInterval() {
        return super.getDefaultShouldContinueInterval(); // TODO изменить
    }

    @Override
    public boolean updateShouldContinue() {
        return this.lawfulAttackTarget();
    }

    @Override
    protected void startExecutingCustom() {

    }

    @Override
    protected void createGroupsAndContainers(
            Int2ObjectOpenHashMap<AsyncDataContainer<?>> containers,
            Int2ObjectOpenHashMap<Runnable> waitingTasks,
            Set<DataActionGroup> groups
    ) {

    }

    @Override
    protected void updateTask_Custom_Child() {

    }

    @Override
    protected void resetTask_Custom_Child() {

    }


    private boolean validBlockForStart() {
        this.processCurBlock();
        return this.curBlock != null;
    }

    private void processCurBlock() {
        this.curBlock = (this.useCurBlockCondition()
                ? this.curBlock
                : this.getNextBlock());
    }

    private boolean useCurBlockCondition() {
        return (this.curBlock != null
//                && this.digger.world.getBlockState(this.curBlock).getMaterial().blocksMovement() // TODO это правильная проверка? Может, нужна другая?
//                && this.digger.world.isAirBlock(this.curBlock) // Что за чушь, как оно здесь оказалось?
                && this.entity.getDistanceSq(this.curBlock) <= 16.0
                && this.canHarvest(this.entity, this.curBlock)
        );
    }

    private BlockPos getNextBlock() {
        return this.getNextBlock(this.entity, this.target, 5.0);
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

    // TODO заменить здесь вызовы 'new Object()' для Vec3d на пул мутабельных объектов
    private BlockPos getPosFromPath(final EntityLiving entityLiving, final EntityLivingBase target, final double dist) {
        /*
        Чем больше моб - тем просторнее нужен выкапываемый туннель
         */
        final int diggerWidth = MathHelper.ceil(entityLiving.width);
        final int diggerHeight = MathHelper.ceil(entityLiving.height);
        final int passMax = diggerWidth * diggerWidth * diggerHeight;
        if (passMax <= 0) {
            System.err.println("Unexpected error in '" + this.getClass().getSimpleName() + "#getPosFromPath()' method:" +
                    " 'passMax' <= 0." +
                    " Entity: " + this.entity);
            Crash.crashGameIfAllowed();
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
//        this.lookPos = rayGoal; // TODO оно не используется, значит, нужно реализовать в другом месте

        // TODO реализовать вызов в WorldImitation
        final RayTraceResult ray = entityLiving.world.rayTraceBlocks(
                rayOrigin, rayGoal, false, true, false
        );
        this.scanTick = (this.scanTick + 1) % passMax; // Увеличивать счетчик только при удачном результате! Или нет...

        if (ray != null && ray.typeOfHit == RayTraceResult.Type.BLOCK) {
//            this.scanTick = (this.scanTick + 1) % passMax; // ChatGPT сначала посоветовал добавить внутрь 'if', а потом посоветовал убрать...

            final BlockPos pos = ray.getBlockPos();

            if (BlockAboveAbyss.isBlockAboveAbyss( this.world, pos, (short) Math.ceil(entityLiving.height) )) {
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
        final Path currentPath = this.entity.getNavigator().getPath();
        final boolean validCurrentPath = validPath(currentPath);
        final boolean validCachedPath = validPath(this.cachedPath);

        // TODO remove debug
        if (!validCurrentPath) {
            System.err.println("Current path is null!");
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
                    System.err.println("Path is null!");
                } else if (currentPath.isFinished()) {
                    System.err.println("Path is finished!");
                }
            }
            return null;
        }
    }

    private Vec3d getRealGoal(final EntityLiving entityLiving, final Path path) {
        int currentIndex = path.getCurrentPathIndex();

        final PathPoint next1 = path.getCurrentPathLength() > currentIndex + 1
                ? path.getPathPointFromIndex(currentIndex + 1)
                : null;

        if (next1 == null) {
            return null;
        }
        if (this.entity.getDistance(next1.x, next1.y, next1.z) < 1.0D) {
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

    // TODO pool and GC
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
//        List<Double> rayPointsPrimary = new ArrayList<>();
        DoubleArrayList rayPointsPrimary = new DoubleArrayList();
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
//        final List<Double> rayPointsY = new ArrayList<>();
        final DoubleArrayList rayPointsY = new DoubleArrayList();
        final double firstPointY = entityLiving.height - 0.5;
        rayPointsY.add(firstPointY + entityLiving.posY);
        if (firstPointY >= 1.0) {
            short limit = (short) (firstPointY);
            for (short i = 0; i < limit; i++) {
                double nextPointY = i + 0.5 + entityLiving.posY;
                rayPointsY.add(nextPointY);
            }
        }

//        final Set<Short> processedPrimary = new HashSet<>();
//        final Set<Short> processedY = new HashSet<>();
        final ShortOpenHashSet processedPrimary = new ShortOpenHashSet();
        final ShortOpenHashSet processedY = new ShortOpenHashSet();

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

    private boolean canHarvest(final EntityLiving entity, final BlockPos pos) {
        return CanHarvest.canHarvest(entity, pos, this.breakingConfig);
    }
}