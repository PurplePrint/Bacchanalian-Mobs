package com.purplerupter.bacchanalianmobs.pathfinding.v3;

import com.purplerupter.bacchanalianmobs.aaalib.exec.AsyncCallIsPossible;
import com.purplerupter.bacchanalianmobs.aaalib.provider.entity.EntityLivingBaseDataProvider;
import com.purplerupter.bacchanalianmobs.aaalib.provider.entity.EntityLivingDataProvider;
import com.purplerupter.bacchanalianmobs.breakblocks.ai.EntityAIDigging;
import com.purplerupter.bacchanalianmobs.pathfinding.*;
import net.minecraft.entity.EntityLiving;
import net.minecraft.pathfinding.PathFinder;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.IBlockAccess;

import javax.annotation.Nullable;
import java.util.Arrays;
import java.util.Objects;
import java.util.stream.Collectors;

public class PathFinderV3 extends PathFinder implements ICustomPathFinder {

    /*
    Fields
     */

    public final ExtendedPathPoint[] pathOptions = new ExtendedPathPoint[32];
    public final CustomPathHeap path = new CustomPathHeap();

    private final NodeProcessorV3 customNodeProcessor;

    private boolean diggingEnabled;

    private final EntityLiving mob;
    public final EntityLiving getMob() {
        return this.mob;
    }

    private final short hashIndex;


    /*
    Constructor
     */

    public PathFinderV3(NavigateGroundV3 navigator, NodeProcessorV3 processor, EntityLiving mob) {
        super(processor);
        this.customNodeProcessor = processor;
        this.mob = mob;

        this.hashIndex = navigator.getPathFinderIndex();
    }


    /*
    Overrides - Java
     */

    @Override
    public int hashCode() {
        return this.hashIndex;
    }

    @Override
    public boolean equals(final Object obj) {
        if (this == obj)
            return true;
        if (!(obj instanceof PathFinderV3))
            return false;

        final PathFinderV3 that = (PathFinderV3) obj;
        return this.getMob().getEntityId() == that.getMob().getEntityId();
    }


    /*
    Overrides - My interface
     */

    @Override
    public ICustomNodeProcessor getActualNodeProcessor() {
        return this.customNodeProcessor;
    }

    @Override
    public void changeDiggingState(final boolean state) {
        this.diggingEnabled = state;
        this.getActualNodeProcessor().changeDiggingState(state);
    }

    @Override
    public boolean isDigging() {
//        if (true) {
//            // TODO temporary
//            return false;
//        }

        return this.diggingEnabled;
    }

    @Nullable
    @Override
    @AsyncCallIsPossible
    public ExtendedPath findPath(
            IBlockAccess worldIn, EntityLivingDataProvider entitylivingIn,
            double x, double y, double z,
            float maxDistance, ExtendedPath currentPath
    ) {
        if (useCurrentPathCondition(currentPath, entitylivingIn, entitylivingIn.getAttackTarget())) {
            // TODO remove debug
            System.out.println("Use current path condition!");
            return currentPath;
        }

        this.path.clearPath();
        this.getActualNodeProcessor().init(worldIn);
        final ExtendedPathPoint startPoint = this.getActualNodeProcessor().getStartPoint();
        final ExtendedPathPoint finishPoint = this.getActualNodeProcessor().getPathPointToCoords_Actual(x, y, z);
        final ExtendedPath path = this.findPathAAA(startPoint, finishPoint, maxDistance, currentPath);
        this.getActualNodeProcessor().postProcess_Actual();

//        // TODO remove debug
//        System.out.println(
//                "Start: " + (startPoint != null ? startPoint.x + ", " + startPoint.y + ", " + startPoint.z : null)
//                + " || Finish: " + (finishPoint != null ? finishPoint.x + ", " + finishPoint.y + ", " + finishPoint.z : null)
//                + " || Path: " + path
//                + (path != null ? " || Index/Length: " + path.getCurrentPathIndex() + "/" + path.getCurrentPathLength() : "")
//        );

        if (path != null) {
            // TODO pointless action?
            path.setEntityStartXYZ(new Vec3d(
                    entitylivingIn.getPosXExact(), entitylivingIn.getPosYExact(), entitylivingIn.getPosZExact()
            ));
        }

        return path;
    }

    private static final float useCurrentPathCondition_Threshold = 3.0F; // TODO from config

    private static boolean conditionByAxis(final int a, final int b) {
        return Math.abs(a - b) <= useCurrentPathCondition_Threshold;
    }

    @Override
    public boolean useCurrentPathCondition(ExtendedPath currentPath, EntityLivingDataProvider entity, EntityLivingBaseDataProvider target) {
//        if (true) {
//            // TODO Эта проверка срабатывает 'true' очень часто в обычных случаях, в результате чего -
//            //  моб стоит на месте, имеет уже завершенный путь и не строит новый.
//            // На самом деле, описанная проблема возникает даже без этого. Но комментарий на всякий случай оставлю.
//            return false;
//        }

        if (entity == null || target == null
                || currentPath == null || currentPath.getPathPoints() == null
                || currentPath.getPathPoints()[0] == null || currentPath.getFinalPathPoint_Extended() == null
        ) {
            // TODO remove debug
            System.out.println("problem-01");
            System.out.println(
                    "Entity: " + entity + " || Target: " + target
                            + " || Current path: " + currentPath
            );
            if (currentPath != null) {
                System.out.println("First point: " + currentPath.getPathPoints()[0]
                        + " || Finish point: " + currentPath.getFinalPathPoint_Extended()
                );
            }
            return false;
        }

        /*
        Если уже имеющийся путь содержит узлы для копания, вероятно - моб уже выкопал некоторые из них.
        Не нужно перестраивать путь и копать заново - это дорого.
        И даже если не выкопал - в толще блоков появляется "шум", одинаковые по сути пути пролегают через разные блоки,
        нужно по возможности сохранять намеченную траекторию и не дрыгаться из стороны в сторону.
         */
        // Это решение показало свою эффективность, но я сохраню пометку "TODO test".
//        if (false) { // TODO remove temporary
        if (true) {
            for (ExtendedPathPoint point : currentPath.getPathPoints()) {
                if (point == null)
                    continue;
                if (point.nodeType.isAnyDigging()) {
                    // TODO remove debug
                System.out.println("Gatcha!");
                    return true;
                }
            }
        }

        final ExtendedPathPoint startPoint = currentPath.getPathPoints()[0];
        if (!conditionByAxis(startPoint.x, entity.getPosX())
                || !conditionByAxis(startPoint.y, entity.getPosY())
                || !conditionByAxis(startPoint.z, entity.getPosZ())
        ) {
            // TODO remove debug
            System.out.println("problem-02");
            return false;
        }

        final ExtendedPathPoint finishPoint = currentPath.getFinalPathPoint_Extended();
        if (!conditionByAxis(finishPoint.x, target.getPosX())
                || !conditionByAxis(finishPoint.y, target.getPosY())
                || !conditionByAxis(finishPoint.z, target.getPosZ())
        ) {
            // TODO remove debug
            System.out.println("problem-03");
            System.out.println("Target: " + target.toString() + " || Finish point: " + finishPoint.toString());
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

//    public static final float DESTROYED_BLOCK_BONUS = 50F; // TODO from config
    public static final float DESTROYED_BLOCK_BONUS = 222_000F; // TODO from config

    @Nullable
    @AsyncCallIsPossible
    public ExtendedPath findPathAAA(
            final ExtendedPathPoint startPoint, final ExtendedPathPoint goalPoint, final float maxDistance,
            ExtendedPath previousPath
    ) {
        // TODO remove debug
        boolean localDebug = false;
//        boolean localDebug = this.getMob().getNavigator().noPath(); // TODO temporary

        // TODO remove debug
        if (localDebug) {
            System.out.println("Max distance: " + maxDistance);
        }

        startPoint.totalPathDistance = 0.0F;
        startPoint.distanceToNext = startPoint.distanceManhattan(goalPoint);
        startPoint.distanceToTarget = startPoint.distanceToNext;
        this.path.clearPath();
        this.closedSet.clear(); // бесполезное поле
        this.path.addPoint(startPoint);
        ExtendedPathPoint closestSoFar = startPoint;
        int iterations = 0;

        final EntityAIDigging breakingTask;
        if (this.isDigging()) {
            breakingTask = EntityAIDigging.getTask(this.mob);
        } else {
            breakingTask = null;
        }

        while (!this.path.isPathEmpty())
        {
            ++iterations;

            if (iterations >= 200) {
//            if (iterations >= 600) {
//            if (iterations >= 10_000) { // TODO temporary
                break;
            }

            final ExtendedPathPoint current = this.path.dequeue();

            if (current.equals(goalPoint)) {
                closestSoFar = goalPoint;
                break;
            }

//            if (current.distanceManhattan(goalPoint) < closestSoFar.distanceManhattan(goalPoint)) {
            if (current.distanceManhattan(goalPoint, this.isDigging()) < closestSoFar.distanceManhattan(goalPoint, this.isDigging())) {
                closestSoFar = current;
            }

            current.visited = true;
            final int optionsCount = this.getActualNodeProcessor().findPathOptions(this.pathOptions, current, goalPoint, maxDistance);

            if (localDebug) {
                System.out.println("Options count: " + optionsCount + " || Options: "
                        + Arrays.stream(this.pathOptions)
                        .filter(Objects::nonNull)
                        .collect(Collectors.toList()).toString()
                );
            }

            for (int index = 0; index < optionsCount; ++index) {
                final ExtendedPathPoint possibleStep = this.pathOptions[index];

                // TODO remove debug
                if (localDebug) {
                    if (possibleStep != null) {
                        System.out.println("Possible step: " + possibleStep);
                    }
                }

//                final float stepCost = current.distanceManhattan(possibleStep);
                final float stepCost = current.distanceManhattan(possibleStep, this.isDigging());
                possibleStep.distanceFromOrigin = current.distanceFromOrigin + stepCost;
                possibleStep.cost = stepCost + possibleStep.costMalus;
                final float tentativeG = current.totalPathDistance + possibleStep.cost;

                final float diggingBonus;
                /*
                Если разрешено копать И Если на этой 3D позиции был блок, выкопанный ИИ задачей
                И Если направление выкопанного блока совпадает с общим направлением пути
                (то есть - не учитываем блоки, выкопанные ранее по пути)
                 */
                if (isDigging() && breakingTask != null
                        && breakingTask.isSelectedOrDestroyedBlock(possibleStep)
//                        && !isPoint180Back(startPoint, goalPoint, possibleStep)
                ) {
//                    // TODO remove debug
//                    System.out.println("Apply bonus");
                    diggingBonus = DESTROYED_BLOCK_BONUS;
                } else {
                    diggingBonus = 0F;
                }

                if (localDebug) {
                    if (diggingBonus != 0) {
                        System.out.println("Digging bonus: " + diggingBonus);
                    }
                }

                if (possibleStep.distanceFromOrigin < maxDistance
                        && (!possibleStep.isAssigned() || tentativeG < possibleStep.totalPathDistance)) {

                    // TODO remove debug
                    if (localDebug) {
                        System.out.println("PASSED");
                    }

                    possibleStep.setPreviousPoint(current);
                    possibleStep.totalPathDistance = tentativeG;
//                    possibleStep.distanceToNext = possibleStep.distanceManhattan(goalPoint)
                    possibleStep.distanceToNext = possibleStep.distanceManhattan(goalPoint, this.isDigging())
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
//                // TODO remove debug
//                else {
//                    if (localDebug) {
//                        System.out.println("NOT PASSED");
//                    }
//                }
            }

        }

        if (closestSoFar == startPoint) {
            // TODO remove debug
            if (localDebug) {
                System.out.println("closestSoFar == startPoint");
            }
            return null;

        } else {
            return this.createPath(startPoint, closestSoFar);
        }
    }

    @Override
    public ExtendedPath createPath(ExtendedPathPoint start, ExtendedPathPoint end) {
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
}