package com.purplerupter.bacchanalianmobs.aaa;

import com.purplerupter.bacchanalianmobs.pathfinding.ICustomNavigator;
import net.minecraft.entity.Entity;
import net.minecraft.pathfinding.Path;
import net.minecraft.pathfinding.PathNavigate;
import net.minecraft.pathfinding.PathPoint;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public class ValidPath {
    public static boolean pathIsInvalid(final PathNavigate navigator, final Path path, final Entity attackTarget) {
        if (attackTarget == null || navigator == null) {
            return true;
        }

//        if (path == null || path.points == null || path.points.length == 0) {
        if (path == null || path.getCurrentPathLength() <= 0) {
//            // TODO remove debug
//            System.out.println("01");
            return true;
        }

        final PathPoint finalPoint = path.getFinalPathPoint();
        if (finalPoint == null) {
//            // TODO remove debug
//            System.out.println("02");
            return true;
        }

//        return !isCloseEnough(finalPoint.x, attackTarget.posX)
//                || !isCloseEnough(finalPoint.z, attackTarget.posZ)
//                || !isCloseEnough(finalPoint.y, attackTarget.posY);
        /*
        Если конечная точка пути моба слишком далеко от реального положения целевого Entity - значит путь недействителен
         */
        if (!isCloseEnough(finalPoint.x, attackTarget.posX)
                || !isCloseEnough(finalPoint.z, attackTarget.posZ)
                || !isCloseEnough(finalPoint.y, attackTarget.posY)
        ) {
//            // TODO remove debug
//            System.out.println("03");
            return true;
        }

        // TODO В будущем, удалить отладку и сделать аналогичный код для стандартного навигатора, через миксин
        if (!(navigator instanceof ICustomNavigator)) {
//            Crash.crashGame();
            return true;
        }

        /*
        Проверка удалённости конечной точки от целевого Entity - недостаточно хороший способ.
        Он не работает в ситуациях, когда, например, между игроком и мобом пропасть, но размером всего 1 блок.
        В таком случае, поможет только бесконечно понижать порог срабатывания - но это костыль,
        и некоторые валидные пути могут попасть под эту проверку.
        Наилучшим способом будет использовать проверку, взятую из кода навигатора,
        "Есть ли прямой путь между двумя точками"
         */
//        return ((PurpleNavigateGround) navigator).isDirectPathToEntity(attackTarget);
        PathPoint finishPoint = path.getFinalPathPoint();
        return !(((ICustomNavigator) navigator).isValidPathFromPointToEntity(
                attackTarget,
                new Vec3d(finishPoint.x, finishPoint.y, finishPoint.z)
        ));
    }

    private static boolean isCloseEnough(final int a, final double b) {
//        // TODO remove debug
//        System.out.println("A: " + a + " B: " + b);
        return isCloseEnough(a, MathHelper.floor(b));
    }

    private static final int PATH_FINAL_POINT_THRESHOLD = 4; // TODO from config

    private static boolean isCloseEnough(final int a, final int b) {
        return isCloseEnough(a, b, PATH_FINAL_POINT_THRESHOLD);
    }

    private static boolean isCloseEnough(final int a, final int b, final int threshold) {
//        // TODO remove debug
//        System.out.println("A: " + a + " B: " + b + " Threshold: " + threshold);
        return Math.abs(a - b) <= threshold;
    }
}