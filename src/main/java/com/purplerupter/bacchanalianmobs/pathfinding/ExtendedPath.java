package com.purplerupter.bacchanalianmobs.pathfinding;

import com.purplerupter.bacchanalianmobs.aaalib.util.math.Square;
import net.minecraft.entity.Entity;
import net.minecraft.pathfinding.Path;
import net.minecraft.pathfinding.PathPoint;
import net.minecraft.util.math.Vec3d;

import javax.annotation.Nullable;

public class ExtendedPath extends Path {

    public static ExtendedPath from(final Path vanillaPath) {
        final ExtendedPathPoint[] points = new ExtendedPathPoint[vanillaPath.points.length];
        int i = 0;
        for (final PathPoint vanillaPoint : vanillaPath.points) {
            points[i] = ExtendedPathPoint.convert(vanillaPoint);
            i++;
        }

        final ExtendedPath path = new ExtendedPath(points);

        return path;
    }

    private final ExtendedPathPoint[] points;

    private volatile int currentPathIndex;
    public volatile int pathLength; // Field hiding ради volatite. А надо ли оно?

    public ExtendedPath(final ExtendedPathPoint[] pathPoints) {
        super(pathPoints);
//        super(ExtendedPathPoint.convertToVanilla(pathPoints));
        this.points = pathPoints;
        this.pathLength = pathPoints.length;
        languageSmell();
    }

    private void languageSmell() {
        super.pathLength = this.pathLength;
    }

    protected void changePathLength(final int value) {
        super.pathLength = this.pathLength = value;
    }

//    private static PathPoint[] pathPointsVanillaFallback(final CustomPathPoint[] actualPathPoints) {
//        return (PathPoint[]) actualPathPoints;
//    }

    /**
     * Геттер лучше прямого доступа к полю: Нельзя перепутать с оригинальным классом Path,
     * и можно реализовать логику для асинхронного доступа
     */
    public final ExtendedPathPoint[] getPathPoints() {
        return this.points;
    }

    @Override
    public Vec3d getPosition(final Entity entityIn) {
        return this.getVectorFromIndex(entityIn, this.currentPathIndex);

//        try {
//            return this.getVectorFromIndex(entityIn, this.currentPathIndex);
//
//        } catch (ArrayIndexOutOfBoundsException e) {
//            // BRUH
//            try {
//                return super.getVectorFromIndex(entityIn, this.currentPathIndex);
//
//            } catch (ArrayIndexOutOfBoundsException e2) {
//                // BRUH x2
//                return this.getVectorFromIndex(entityIn, 0);
//            }
//        }
    }

    @Override
    public Vec3d getVectorFromIndex(final Entity entityIn, final int index) {
        double d0 = (double)this.points[index].x + (double)((int)(entityIn.width + 1.0F)) * 0.5D;
        double d1 = (double)this.points[index].y;
        double d2 = (double)this.points[index].z + (double)((int)(entityIn.width + 1.0F)) * 0.5D;
        return new Vec3d(d0, d1, d2);
    }

    @Override
    public Vec3d getCurrentPos() {
//        PathPoint pathpoint = this.points[this.currentPathIndex];
        final ExtendedPathPoint pathpoint = this.points[this.currentPathIndex];
        return new Vec3d((double)pathpoint.x, (double)pathpoint.y, (double)pathpoint.z);
    }


    /**
     * Весь код ниже целиком и полностью посвящён такой забавной штуке "field hiding"
     * :D
     */

    @Override
    public void incrementPathIndex() {
//        ++this.currentPathIndex; // Non-atomic operation on volatile field 'currentPathIndex'
        // Intellij, почему ты жалуешься 'Local variable is redundant', если альтернатива - тоже жалоба (на атомарность)?
        final int increment = this.currentPathIndex + 1;
        this.currentPathIndex = increment;
    }

    @Override
    public boolean isFinished() {
        return this.currentPathIndex >= this.pathLength;
    }

    @Nullable
    public PathPoint getFinalPathPoint() {
        return this.pathLength > 0 ? this.points[this.pathLength - 1] : null;
    }

    @Nullable
    public ExtendedPathPoint getFinalPathPoint_Extended() {
        return this.pathLength > 0 ? this.points[this.pathLength - 1] : null;
    }

    @Override
    public PathPoint getPathPointFromIndex(final int index) {
        return this.points[index];
    }

    @Override
    public void setPoint(final int index, final PathPoint point) {
        final ExtendedPathPoint extendedPathPoint = ExtendedPathPoint.convert(point);
        this.points[index] = extendedPathPoint;
    }

    @Override
    public int getCurrentPathLength() {
        return this.pathLength;
    }

    @Override
    public void setCurrentPathLength(int length) {
        this.pathLength = length;
    }

    @Override
    public int getCurrentPathIndex() {
        return this.currentPathIndex;
    }

    @Override
    public void setCurrentPathIndex(final int currentPathIndexIn) {
        this.currentPathIndex = currentPathIndexIn;
    }

    @Override
    public boolean isSamePath(final Path pathentityIn) {
        if (pathentityIn == null) {
            return false;

        } else if (!(pathentityIn instanceof ExtendedPath)) {
            return false;

        }
//        else if (pathentityIn.points.length != this.points.length) {
//            return false;
//
//        } else {
//            for (int i = 0; i < this.points.length; ++i)
//            {
//                if (this.points[i].x != pathentityIn.points[i].x || this.points[i].y != pathentityIn.points[i].y || this.points[i].z != pathentityIn.points[i].z)
//                {
//                    return false;
//                }
//            }
//
//            return true;
//        }
        else {
            final ExtendedPath that = (ExtendedPath) pathentityIn;

            if (that.points.length != this.points.length) {
                return false;
            }

            for (int i = 0; i < this.points.length; ++i) {
                if (this.points[i].x != that.points[i].x || this.points[i].y != that.points[i].y || this.points[i].z != that.points[i].z) {
                    return false;
                }
            }

            return true;
        }
    }

    public boolean validByLastPoint(final Vec3d targetPos, final float permissibleDeviation) {
        return validByLastPoint(targetPos, permissibleDeviation, true);
    }

    public boolean validByLastPoint(final Vec3d targetPos, final float permissibleDeviation, final boolean ignoreYAxis) {
        if (this.points == null || this.points.length <= 0) {
            return false;
        }

        final ExtendedPathPoint lastPoint = this.getFinalPathPoint_Extended();
        if (lastPoint == null) {
            return false;
        }

        final double distanceSq = targetPos.squareDistanceTo(
                lastPoint.x,
                (ignoreYAxis ? targetPos.y : lastPoint.y),
                lastPoint.z
        );

        return distanceSq <= Square.square(permissibleDeviation);
    }
}