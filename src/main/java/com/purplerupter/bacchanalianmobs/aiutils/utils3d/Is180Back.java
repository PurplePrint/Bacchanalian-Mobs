package com.purplerupter.bacchanalianmobs.aiutils.utils3d;

import com.purplerupter.bacchanalianmobs.pathfinding.ExtendedPathPoint;

public class Is180Back {
    public static boolean isStairs180Back(
            ExtendedPathPoint previousPoint, ExtendedPathPoint currentPoint,
            ExtendedPathPoint nextPoint
    ) {
        // pointless check?
//        if (previousPoint == null || currentPoint == null || nextPoint == null) {
//            return false;
//        }

        int oldDirX = currentPoint.x - previousPoint.x;
//        int oldDirY = currentPoint.y - previousPoint.y;
        int oldDirZ = currentPoint.z - previousPoint.z;

        int newDirX = nextPoint.x - currentPoint.x;
//        int newDirY = nextPoint.y - currentPoint.y;
        int newDirZ = nextPoint.z - currentPoint.z;

//        if (
//                (oldDirX > 0 && newDirX < 0)
//                        || (oldDirX < 0 && newDirX > 0)
//                        || (oldDirZ > 0 && newDirZ < 0)
//                        || (oldDirZ < 0 && newDirZ > 0)
//        ) {
//            return true;
//        }
//
//        return false;
        return is180Back(oldDirX, 0, oldDirZ, newDirX, 0, newDirZ);
    }

    private static boolean is180Back(
            final int shiftX1, final int shiftY1, final int shiftZ1,
            final int shiftX2, final int shiftY2, final int shiftZ2
    ) {
        return ((shiftX1 > 0 && shiftX2 < 0)
                || (shiftX1 < 0 && shiftX2 > 0)
                || (shiftZ1 > 0 && shiftZ2 < 0)
                || (shiftZ1 < 0 && shiftZ2 > 0)
        );
    }
}