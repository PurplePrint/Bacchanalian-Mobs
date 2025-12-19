package com.purplerupter.bacchanalianmobs.pathfinding;

import net.minecraft.pathfinding.PathNodeType;
import net.minecraft.pathfinding.PathPoint;
import net.minecraft.util.math.MathHelper;

public class ExtendedPathPoint extends PathPoint {

    public static ExtendedPathPoint convert(final PathPoint vanilla) {
        if (vanilla == null) {
            return null;
        }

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


    public static final float MULT_Y = 12.0F;

    @Override
    public float distanceTo(PathPoint pathpointIn) {
        return distanceTo(pathpointIn, false);
    }

    /**
     * Returns the linear distance to another path point
     */
    public float distanceTo(PathPoint pathpointIn, boolean multY)
    {
        float x = (float)(pathpointIn.x - this.x);
        float y = (float)(pathpointIn.y - this.y);
        if (multY)
            y *= MULT_Y;
        float z = (float)(pathpointIn.z - this.z);
        return MathHelper.sqrt(x * x + y * y + z * z);
    }

    public float squareDistanceToo(PathPoint pathPoint) {
        return squareDistanceToo(pathPoint, false);
    }

    public float squareDistanceToo(PathPoint pathPoint, boolean multY) {
        float x = (float)(pathPoint.x - this.x);
        float y = (float)(pathPoint.y - this.y);
        if (multY)
            y *= MULT_Y;
        float z = (float)(pathPoint.z - this.z);
        return x * x + y * y + z * z;
    }

    /**
     * Returns the squared distance to another path point
     */
    @Override
    public float distanceToSquared(PathPoint pathpointIn)
    {
        return distanceToSquared(pathpointIn, false);
    }

    public float distanceToSquared(PathPoint pathpointIn, boolean multiplyY) {
        float x = (float)(pathpointIn.x - this.x);
        float y = (float)(pathpointIn.y - this.y);
        if (multiplyY)
            y *= MULT_Y;
        float z = (float)(pathpointIn.z - this.z);
        return x * x + y * y + z * z;
    }

    @Override
    public float distanceManhattan(PathPoint p_186281_1_)
    {
        return distanceManhattan(p_186281_1_, false);
    }

    public float distanceManhattan(PathPoint p_186281_1_, boolean multiplyY) {
        float x = (float)Math.abs(p_186281_1_.x - this.x);
        float y = (float)Math.abs(p_186281_1_.y - this.y);
        if (multiplyY)
            y *= MULT_Y;
        float z = (float)Math.abs(p_186281_1_.z - this.z);
        return x + y + z;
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