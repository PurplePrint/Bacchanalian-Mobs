package com.purplerupter.bacchanalianmobs.pathfinding.old2;

import com.purplerupter.bacchanalianmobs.aaa.DebugEntityID;
import com.purplerupter.bacchanalianmobs.aaa.NewWalkNodeProcessor;
import com.purplerupter.bacchanalianmobs.aaalib.exec.AsyncCallIsPossible;
import com.purplerupter.bacchanalianmobs.aaalib.provider.entity.EntityLivingBaseDataProvider;
import com.purplerupter.bacchanalianmobs.aaalib.provider.entity.EntityLivingDataProvider;
import com.purplerupter.bacchanalianmobs.breakblocks.ai.EntityAIDigging;
import com.purplerupter.bacchanalianmobs.pathfinding.CustomPathHeap;
import com.purplerupter.bacchanalianmobs.pathfinding.ExtendedPath;
import com.purplerupter.bacchanalianmobs.pathfinding.ExtendedPathPoint;
import com.purplerupter.bacchanalianmobs.pathfinding.newattempt.PurpleNavigateGround;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.pathfinding.Path;
import net.minecraft.pathfinding.PathFinder;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.IBlockAccess;

import javax.annotation.Nullable;

import static com.purplerupter.bacchanalianmobs.BacchanalianMobs.debug;

public class CustomPathFinder extends PathFinder {

    private boolean diggingEnabled;

    public boolean isDiggingEnabled() {
        return this.diggingEnabled;
    }

    public final ExtendedPathPoint[] pathOptions = new ExtendedPathPoint[32];
    public final CustomPathHeap path = new CustomPathHeap();

//    private final CustomWalkNodeProcessor customWalkNodeProcessor;
    private final NewWalkNodeProcessor newWalkNodeProcessor;
    private final EntityLiving mob;

    private final short hashIndex;

    public EntityLiving getMob() {
        return this.mob;
    }

    public void disableDigging() {
        if (debug) { System.out.println("Disable digging for: " + this + " || " + DebugEntityID.debugEntityID(this.mob)); }
        this.diggingEnabled = false;
        this.newWalkNodeProcessor.disableDigging();
    }

    public void enableDigging() {
        if (debug) { System.out.println("Enable digging for: " + this + " || " + DebugEntityID.debugEntityID(this.mob)); }
        this.diggingEnabled = true;
        this.newWalkNodeProcessor.enableDigging();
//        // TODO remove debug
//        System.out.println("Enable digging for PathFinder");
    }

//    public CustomPathFinder(final PurpleNavigateGround navigateGround, final CustomWalkNodeProcessor nodeProcessor, final EntityLiving mob) {
    public CustomPathFinder(final PurpleNavigateGround navigateGround, final NewWalkNodeProcessor nodeProcessor, final EntityLiving mob) {
        super(nodeProcessor);

        this.newWalkNodeProcessor = nodeProcessor;
        this.mob = mob;

        this.hashIndex = navigateGround.getPathFinderIndex();
    }

//    public final CustomWalkNodeProcessor getActualNodeProcessor() {
    public final NewWalkNodeProcessor getActualNodeProcessor() {
        return this.newWalkNodeProcessor;
    }

    /**
     * Родительский метод
     */
    @Override
    @Nullable
//    @Deprecated
    public Path findPath(final IBlockAccess worldIn, final EntityLiving entitylivingIn, final Entity targetEntity, final float maxDistance)
    {
        return this.findPath(worldIn, entitylivingIn, targetEntity.posX, targetEntity.getEntityBoundingBox().minY, targetEntity.posZ, maxDistance);
    }

    /**
     * Родительский метод
     */
    @Override
    @Nullable
//    @Deprecated
    public Path findPath(final IBlockAccess worldIn, final EntityLiving entitylivingIn, final BlockPos targetPos, final float maxDistance)
    {
        return this.findPath(worldIn, entitylivingIn, (targetPos.getX() + 0.5F), (targetPos.getY() + 0.5F), (targetPos.getZ() + 0.5F), maxDistance);
    }

    /**
     * Родительский метод
     */
    @Override
    @Nullable
//    @Deprecated
    public Path findPath(
            final IBlockAccess worldIn, final EntityLiving entitylivingIn,
            final double x, final double y, final double z, final float maxDistance
    ) {
        this.path.clearPath();
//        this.getActualNodeProcessor().init(worldIn, entitylivingIn);
        this.getActualNodeProcessor().init(worldIn, EntityLivingDataProvider.getProvider(entitylivingIn));
        final ExtendedPathPoint pathpoint = this.getActualNodeProcessor().getStart();
        final ExtendedPathPoint pathpoint1 = this.getActualNodeProcessor().getPathPointToCoords(x, y, z);
        final Path path = this.findPathAAA(pathpoint, pathpoint1, maxDistance);
        this.getActualNodeProcessor().postProcess();
        return path;
    }

    @Nullable
    public ExtendedPath findPath_Actual(
//            final IBlockAccess worldIn, final EntityLivingDataProvider entitylivingIn, final Entity targetEntity, final float maxDistance,
            final IBlockAccess worldIn, final EntityLivingDataProvider entitylivingIn, final @Nullable Entity targetEntity, final float maxDistance,
            final ExtendedPath currentPath
    ) {
        if (targetEntity == null || entitylivingIn == null)
            return null;
        return this.findPath_Actual(worldIn, entitylivingIn, targetEntity.posX, targetEntity.getEntityBoundingBox().minY, targetEntity.posZ, maxDistance, currentPath);
    }

    @Nullable
    @AsyncCallIsPossible
    public ExtendedPath findPath_Actual(
            final IBlockAccess worldIn, final EntityLivingDataProvider entitylivingIn, final BlockPos targetPos, final float maxDistance,
            final ExtendedPath currentPath
    ) {
        return this.findPath_Actual(worldIn, entitylivingIn, (targetPos.getX() + 0.5F), (targetPos.getY() + 0.5F), (targetPos.getZ() + 0.5F), maxDistance, currentPath);
    }

    @Nullable
    @AsyncCallIsPossible
    public ExtendedPath findPath_Actual(
            final IBlockAccess worldIn, final EntityLivingDataProvider entitylivingIn,
            final double x, final double y, final double z, final float maxDistance,
            ExtendedPath currentPath
    ) {
        if (useCurrentPathCondition(currentPath, entitylivingIn, entitylivingIn.getAttackTarget())) {
//            // TODO remove debug
//            System.out.println("Use current path: " + currentPath);
            return currentPath;
        }

        this.path.clearPath();
        this.getActualNodeProcessor().init(worldIn, entitylivingIn);
        final ExtendedPathPoint startPoint = this.getActualNodeProcessor().getStart();
        final ExtendedPathPoint finishPoint = this.getActualNodeProcessor().getPathPointToCoords(x, y, z);
        final ExtendedPath path = this.findPathAAA(startPoint, finishPoint, maxDistance, currentPath);
        this.getActualNodeProcessor().postProcess();

        if (path != null) {
            path.setEntityStartXYZ(new Vec3d(
                    entitylivingIn.getPosXExact(), entitylivingIn.getPosYExact(), entitylivingIn.getPosZExact()
            ));
        }

        return path;
    }

    private static final float useCurrentPathCondition_Threshold = 3.0F; // TODO from config

    private static boolean conditionByAxis(final int a, final int b) {
//        // TODO remove debug
//        System.out.println("A: " + a + " || B: " + b);
        return Math.abs(a - b) <= useCurrentPathCondition_Threshold;
    }

    private boolean useCurrentPathCondition(
            ExtendedPath currentPath, EntityLivingDataProvider entity, EntityLivingBaseDataProvider target
    ) {
        if (entity == null || target == null
                || currentPath == null || currentPath.getPathPoints() == null
                || currentPath.getPathPoints()[0] == null || currentPath.getFinalPathPoint_Extended() == null
        ) {
//            // TODO remove debug
//            System.out.println("problem-01");
//            System.out.println(
//                    "Entity: " + entity + " || Target: " + target
//                            + " || Current path: " + currentPath
//            );
//            if (currentPath != null) {
//                System.out.println("First point: " + currentPath.getPathPoints()[0]
//                        + " || Finish point: " + currentPath.getFinalPathPoint_Extended()
//                );
//            }
            return false;
        }

        /*
        Если уже имеющийся путь содержит узлы для копания, вероятно - моб уже выкопал некоторые из них.
        Не нужно перестраивать путь и копать заново - это дорого.
        И даже если не выкопал - в толще блоков появляется "шум", одинаковые по сути пути пролегают через разные блоки,
        нужно по возможности сохранять намеченную траекторию и не дрыгаться из стороны в сторону.
         */
        // Это решение показало свою эффективность, но я сохраню пометку "TODO test".
        for (ExtendedPathPoint point : currentPath.getPathPoints()) {
            if (point == null)
                continue;
            if (point.nodeType.isAnyDigging()) {
//                System.out.println("Gatcha!");
                return true;
            }
        }

        final ExtendedPathPoint startPoint = currentPath.getPathPoints()[0];
        if (!conditionByAxis(startPoint.x, entity.getPosX())
                || !conditionByAxis(startPoint.y, entity.getPosY())
                || !conditionByAxis(startPoint.z, entity.getPosZ())
        ) {
//            // TODO remove debug
//            System.out.println("problem-02");
            return false;
        }

        final ExtendedPathPoint finishPoint = currentPath.getFinalPathPoint_Extended();
        if (!conditionByAxis(finishPoint.x, target.getPosX())
                || !conditionByAxis(finishPoint.y, target.getPosY())
                || !conditionByAxis(finishPoint.z, target.getPosZ())
        ) {
//            // TODO remove debug
//            System.out.println("problem-03");
//            System.out.println("Target: " + target.toString() + " || Finish point: " + finishPoint.toString());
            return false;
        }

        /*
        TODO Проверить каждый узел пути, включая небольшую область вокруг, на предмет - не изменился ли мир
         */
        if (false) {
            return false;
        }

        return true;
    }

    @Nullable
    public ExtendedPath findPathAAA(final ExtendedPathPoint startPoint, final ExtendedPathPoint goalPoint, final float maxDistance)
    {
        return findPathAAA(startPoint, goalPoint, maxDistance, null);
    }

    private static final double SAME_POS_THRESHOLD = 0.6D;

    private static boolean sameEntityPos(Vec3d a, Vec3d b) {
        return sameEntityPos_Axis(a.x, b.x)
                && sameEntityPos_Axis(a.y, b.y)
                && sameEntityPos_Axis(a.z, b.z);
    }

    private static boolean sameEntityPos_Axis(double a, double b) {
        return Math.abs(a - b) <= SAME_POS_THRESHOLD;
    }

//    public static final float DESTROYED_BLOCK_BONUS = 50F; // TODO from config
    public static final float DESTROYED_BLOCK_BONUS = 222_000F; // TODO from config

    @Nullable
    @AsyncCallIsPossible
    public ExtendedPath findPathAAA(
            final ExtendedPathPoint startPoint, final ExtendedPathPoint goalPoint, final float maxDistance,
            ExtendedPath previousPath
    ) {
        startPoint.totalPathDistance = 0.0F;
        startPoint.distanceToNext = startPoint.distanceManhattan(goalPoint);
        startPoint.distanceToTarget = startPoint.distanceToNext;
        this.path.clearPath();
        this.closedSet.clear(); // бесполезное поле
        this.path.addPoint(startPoint);
        ExtendedPathPoint closestSoFar = startPoint;
        int iterations = 0;

//        final boolean sameEntityPosOnStart;
//        if (this.isDiggingEnabled()) {
//            sameEntityPosOnStart = sameEntityPos(previousPath.getEntityXYZOnStart(), );
//        } else {
//            sameEntityPosOnStart = false;
//        }
//        boolean skipSameEntityPosCheck = false;

        EntityAIDigging breakingTask;
        if (this.isDiggingEnabled()) {
            breakingTask = EntityAIDigging.getTask(this.mob);
        } else {
            breakingTask = null;
        }

        while (!this.path.isPathEmpty())
        {
            ++iterations;

//            if (iterations >= 200) {
            if (iterations >= 600) {
                break;
            }

            final ExtendedPathPoint current = this.path.dequeue();

            if (current.equals(goalPoint)) {
                closestSoFar = goalPoint;
                break;
            }

            if (current.distanceManhattan(goalPoint) < closestSoFar.distanceManhattan(goalPoint)) {
                closestSoFar = current;
            }

            current.visited = true;
            final int optionsCount = this.getActualNodeProcessor().findPathOptions(this.pathOptions, current, goalPoint, maxDistance);

            for (int index = 0; index < optionsCount; ++index) {
                final ExtendedPathPoint possibleStep = this.pathOptions[index];

//                if (!skipSameEntityPosCheck
//                        && sameEntityPosOnStart && this.isDiggingEnabled()
//                        && possibleStep.nodeType.isWalkable(false)
//                ) {
//                    continue;
//                }

                final float stepCost = current.distanceManhattan(possibleStep);
                possibleStep.distanceFromOrigin = current.distanceFromOrigin + stepCost;
                possibleStep.cost = stepCost + possibleStep.costMalus;
                final float tentativeG = current.totalPathDistance + possibleStep.cost;

                final float diggingBonus;
                /*
                Если разрешено копать И Если на этой 3D позиции был блок, выкопанный ИИ задачей
                И Если направление выкопанного блока совпадает с общим направлением пути
                (то есть - не учитываем блоки, выкопанные ранее по пути)
                 */
                if (isDiggingEnabled() && breakingTask != null
                        && breakingTask.isSelectedOrDestroyedBlock(possibleStep)
//                        && !isPoint180Back(startPoint, goalPoint, possibleStep)
                ) {
//                    // TODO remove debug
//                    System.out.println("Apply bonus");
                    diggingBonus = DESTROYED_BLOCK_BONUS;
                } else {
                    diggingBonus = 0F;
                }

                if (possibleStep.distanceFromOrigin < maxDistance
                        && (!possibleStep.isAssigned() || tentativeG < possibleStep.totalPathDistance)) {

                    possibleStep.setPreviousPoint(current);
                    possibleStep.totalPathDistance = tentativeG;
                    possibleStep.distanceToNext = possibleStep.distanceManhattan(goalPoint)
                            + possibleStep.costMalus
                            /*
                            Сделать эту точку привлекательной на 'diggingBonus' очков. Это заставит алгоритм
                            предпочитать блоки, недавно выкопанные ИИ задачей.
                            "Если уже начал копать в этом месте - там же и продолжай, не уходи"
                             */
                            - diggingBonus;

                    if (possibleStep.isAssigned()) {
                        this.path.changeDistance(possibleStep, possibleStep.totalPathDistance + possibleStep.distanceToNext);

                    } else {
                        possibleStep.distanceToTarget = possibleStep.totalPathDistance + possibleStep.distanceToNext;
                        this.path.addPoint(possibleStep);
                    }
                }
            }

        }

        if (closestSoFar == startPoint) {
            return null;

        } else {
            return this.createPath(startPoint, closestSoFar);
        }
    }

    private boolean isPoint180Back(
            final ExtendedPathPoint startPoint, final ExtendedPathPoint goalPoint,
            final ExtendedPathPoint point
    ) {
        int normalDirX = goalPoint.x - startPoint.x;
        int normalDirZ = goalPoint.z - startPoint.z;

        int newDirX = goalPoint.x - point.x;
        int newDirZ = goalPoint.z - point.z;

        return (normalDirX - newDirX < 0) || (normalDirZ - newDirZ < 0);
    }

//    private ExtendedPath previousPath;

    public ExtendedPath createPath(final ExtendedPathPoint start, final ExtendedPathPoint end) {
        int i = 1;

        for (ExtendedPathPoint pathpoint = end; pathpoint.getPrevious() != null; pathpoint = pathpoint.getPrevious())
        {
            ++i;
        }

        ExtendedPathPoint[] apathpoint = new ExtendedPathPoint[i];
        ExtendedPathPoint pathpoint1 = end;
        --i;

        for (apathpoint[i] = end; pathpoint1.getPrevious() != null; apathpoint[i] = pathpoint1)
        {
            pathpoint1 = pathpoint1.getPrevious();
            --i;
        }

        return new ExtendedPath(apathpoint);
    }


    @Override
    public int hashCode() {
        return this.hashIndex;
    }

    @Override
    public boolean equals(final Object obj) {
        if (this == obj)
            return true;
        if (!(obj instanceof CustomPathFinder))
            return false;

        final CustomPathFinder that = (CustomPathFinder) obj;
        return this.getMob().getEntityId() == that.getMob().getEntityId(); // TODO костыль (но этот метод и не будет никогда вызван)
    }

}