package com.purplerupter.bacchanalianmobs.aiutils.pathfinding;

import com.purplerupter.bacchanalianmobs.aaalib.provider.entity.EntityLivingBaseDataProvider;
import com.purplerupter.bacchanalianmobs.pathfinding.ICustomNavigator;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.pathfinding.Path;
import net.minecraft.pathfinding.PathPoint;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class EfficientPathIndex {
//    public static int getEffectivePathIndex(EntityLivingBase entity, Path path) {
//        return getEffectivePathIndex(EntityLivingBaseDataProvider.getProvider(entity), path);
//    }

//    public static int getEffectivePathIndex(EntityLivingBaseDataProvider entity, Path path) {
//        float posX = (float) entity.getPosXExact();
//        float posY = (float) entity.getPosYExact();
//        float posZ = (float) entity.getPosZExact();
//
//        // TODO придумать реализацию по-умнее, без перебора вообще всех индексов
//
//        float[] distances = new float[path.getCurrentPathLength()];
//        for (int i = 0; i < path.getCurrentPathLength(); i++) {
//            PathPoint point = path.getPathPointFromIndex(i);
//            distances[i] = getDistance(point, posX, posY, posZ);
//        }
//
//        float best = 1_000_000F;
//        for (float value : distances) {
//            if (value < best) {
//                best = value;
//            }
//        }
//
//        for (int index = 0; index < path.getCurrentPathLength(); index++) {
//            if (distances[index] <= best) {
//                return index;
//            }
//        }
//
//        return path.getCurrentPathIndex();
//    }

    public static int getEffectivePathIndex(EntityLiving entity, Path path) {
        int len = path.getCurrentPathLength();
        if (len == 0)
            return 0;

        float px = (float) entity.posX;
        float py = (float) entity.posY;
        float pz = (float) entity.posZ;

        int base = path.getCurrentPathIndex();
//        // NEW: сначала пропускаем точки, где один воздух
//        int base = skipAirPoints(entity, path);
        int bestIndex = base;
        float bestDist = Float.MAX_VALUE;

        // окно проверки
        int radius = 6;
        int start = Math.max(0, base - radius);
        int end   = Math.min(len - 1, base + radius);

        for (int i = start; i <= end; i++) {
            PathPoint point = path.getPathPointFromIndex(i);
            float dx = point.x + 0.5F - px;
            float dy = point.y + 0.5F - py;
//            float dy = point.y - py;
            float dz = point.z + 0.5F - pz;
            float d = dx*dx + dy*dy + dz*dz;

//            if (!(entity.getNavigator() instanceof ICustomNavigator) || (!((ICustomNavigator) entity.getNavigator())
//                    .isDirectPathBetweenPoints(
//                            entity.getPositionVector(),
//                            new Vec3d(point.x + 0.5, point.y, point.z + 0.5)
//                    ))
//            ) {
//                continue;
//            }

            if (d < bestDist) {
                bestDist = d;
                bestIndex = i;
            }
        }

        return bestIndex;
    }

//    public static final float MAX_DIFFERENCE = 2.0F;

//    protected static boolean isPathIndexSuitable(PathPoint point, double posX, double posY, double posZ) {
//
//    }

//    private static float getDistance(PathPoint point, float posX, float posY, float posZ) {
//        float diffX = point.x - posX;
//        float diffY = point.y - posY;
//        float diffZ = point.z - posZ;
//        return diffX * diffX + diffY * diffY + diffZ * diffZ;
//    }

    /**
     * Продвигает индекс вперёд, если на текущем PathPoint стоят воздух/проходимые блоки.
     * Идеально подходит для копающих мобов.
     */
    public static int skipAirPoints(EntityLivingBase entity, Path path) {
        int idx = path.getCurrentPathIndex();
        int len = path.getCurrentPathLength();

        World world = entity.world;

        while (idx < len) {
            PathPoint p = path.getPathPointFromIndex(idx);

            BlockPos pos = new BlockPos(p.x, p.y, p.z);

            // проверяем блок ног
            if (!world.isAirBlock(pos)) break;

            // проверяем блок головы (для мобов >1 блока высотой)
            double eye = entity.height;
            if (!world.isAirBlock(pos.up((int) eye))) break;

            // если оба воздуха — продвигаемся вперёд
            idx++;
        }

        // clamp
        if (idx >= len) idx = len - 1;

        return idx;
    }

}