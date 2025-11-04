package com.purplerupter.bacchanalianmobs.pathfinding;

import net.minecraft.pathfinding.PathNodeType;
import net.minecraft.pathfinding.PathPoint;

public class ExtendedPathPoint extends PathPoint {

    public static ExtendedPathPoint convert(final PathPoint vanilla) {
        final ExtendedPathPoint point = new ExtendedPathPoint(vanilla.x, vanilla.y, vanilla.z);

        point.index = vanilla.index;
        point.totalPathDistance = vanilla.totalPathDistance;
        point.distanceToNext = vanilla.distanceToNext;
        point.distanceToTarget = vanilla.distanceToTarget;

        final PathPoint prev = vanilla.previous;
        point.previous = prev;
        point.updatePointPrevious(convert(prev));

        point.visited = vanilla.visited;
        point.distanceFromOrigin = vanilla.distanceFromOrigin;
        point.cost = vanilla.cost;
        point.costMalus = vanilla.costMalus;

        final PathNodeType vanillaNodeType = vanilla.nodeType;
        point.nodeType = ExtendedPathNodeType.getFromVanilla(vanillaNodeType);

        return point;
    }

    /**
     * Использовать кастомный класс PathNodeType - причина существования ExtendedPathPoint
     */
    public ExtendedPathNodeType nodeType = ExtendedPathNodeType.BLOCKED;
//    public ExtendedPathNodeType normalNodeType = ExtendedPathNodeType.BLOCKED; // Хитрая махинация...

    private ExtendedPathPoint customPrevious;

    public int index = -1;

    public void updatePointPrevious(final ExtendedPathPoint point) {
        this.customPrevious = point;
    }

    public void increaseCostMalusForDigging() {
        // TODO это стандартная логика, нужно ли её менять?
        this.costMalus++;
    }

    public ExtendedPathPoint(int x, int y, int z) {
        super(x, y, z);
    }

//    public ExtendedPathNodeType getEfficientNodeType() {
//        if (this.normalNodeType != null) {
//            return this.normalNodeType;
//
//        } else {
//            return this.nodeType;
//        }
//    }

    @Override
    public PathPoint cloneMove(int x, int y, int z)
    {
        PathPoint pathpoint = new PathPoint(x, y, z);
        pathpoint.index = this.index;
        pathpoint.totalPathDistance = this.totalPathDistance;
        pathpoint.distanceToNext = this.distanceToNext;
        pathpoint.distanceToTarget = this.distanceToTarget;
        pathpoint.previous = this.previous;
        pathpoint.visited = this.visited;
        pathpoint.distanceFromOrigin = this.distanceFromOrigin;
        pathpoint.cost = this.cost;
        pathpoint.costMalus = this.costMalus;
//        pathpoint.nodeType = this.nodeType;
        pathpoint.nodeType = ExtendedPathNodeType.getVanilla(this.nodeType);
        return pathpoint;
    }

    @Override
    public boolean isAssigned()
    {
        return this.index >= 0;
    }

    public final void setPreviousPoint(final ExtendedPathPoint point) {
        this.previous = point;
        this.customPrevious = point;
    }

    public static PathPoint[] convertToVanilla(final ExtendedPathPoint[] source) {
        final PathPoint[] array = new PathPoint[source.length];
        System.arraycopy(source, 0, array, 0, source.length);
        return array;
    }

    public final ExtendedPathPoint getPrevious() {
        return this.customPrevious;
    }

    public boolean equals(final Object obj) {
        if (obj instanceof ExtendedPathPoint) {
            final ExtendedPathPoint pathpoint = (ExtendedPathPoint) obj;
            return this.hash == pathpoint.hash && this.x == pathpoint.x && this.y == pathpoint.y && this.z == pathpoint.z;

        } else if (obj instanceof PathPoint) {
            final PathPoint pathpoint = (PathPoint) obj;
            return this.hash == pathpoint.hash && this.x == pathpoint.x && this.y == pathpoint.y && this.z == pathpoint.z;

        } else {
            return false;
        }
    }

    public int hashCode() {
        return this.hash;
    }
}