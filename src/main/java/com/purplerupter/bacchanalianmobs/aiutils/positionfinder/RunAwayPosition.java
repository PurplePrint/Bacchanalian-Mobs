package com.purplerupter.bacchanalianmobs.aiutils.positionfinder;

import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.monster.EntitySlime;
import net.minecraft.pathfinding.Path;
import net.minecraft.pathfinding.PathNavigate;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import java.util.Random;

public class RunAwayPosition {
//    public static Vec3d getRunAwayPosition(EntityLiving entity, Vec3d avoidPos, int minDistanceXZ, int minDistanceY) {
// TODO убегать по Y не нужно, т.к. основная масса существ - сухопутные. Двух осей (как поверхность) достаточно
public static Vec3d getRunAwayPosition(EntityLiving entity, Vec3d avoidPos, int minDistanceXZ) {
    World world = entity.getEntityWorld();
    PathNavigate navigator = entity.getNavigator();
    Random rand = world.rand;

    // сколько радиуса дополнительно искать вокруг minDistanceXZ
    final int radiusExtra = Math.max(8, minDistanceXZ); // можно настроить
    final int attempts = 30;

    double avoidX = avoidPos.x;
    double avoidZ = avoidPos.z;

    double originX = entity.posX;
    double originY = entity.posY;
    double originZ = entity.posZ;

    for (int i = 0; i < attempts; i++) {
        // выберем случайную дистанцию в кольце [minDistanceXZ, minDistanceXZ + radiusExtra]
        double dist = minDistanceXZ + rand.nextDouble() * radiusExtra;
        double angle = rand.nextDouble() * Math.PI * 2.0;

        double candidateX = originX + Math.cos(angle) * dist;
        double candidateZ = originZ + Math.sin(angle) * dist;

        // проверим XZ-расстояние до avoidPos (на всякий случай)
        double dx = candidateX - avoidX;
        double dz = candidateZ - avoidZ;
        if ((dx*dx + dz*dz) < (minDistanceXZ * (double)minDistanceXZ)) {
            continue; // слишком близко — попробуем снова
        }

        // попытка подобрать Y: ищем точку в окрестности высоты сущности
        int baseY = MathHelper.floor(originY);
        int ySearchRange = 3; // сверху/снизу
        boolean foundValid = false;
        BlockPos validPos = null;

        for (int dy = -ySearchRange; dy <= ySearchRange; dy++) {
            int candY = baseY + dy;
            BlockPos pos = new BlockPos(MathHelper.floor(candidateX), candY, MathHelper.floor(candidateZ));

            // проверим: под ногами твёрдая поверхность, на позиции и над ней — воздух (достаточно места для сущности)
            BlockPos below = pos.down();
            IBlockState bsBelow = world.getBlockState(below);
            boolean solidBelow = bsBelow.getMaterial().isSolid();

            boolean spaceHere = world.isAirBlock(pos);
            boolean spaceAbove = world.isAirBlock(pos.up());

            if (solidBelow && spaceHere && spaceAbove) {
                foundValid = true;
                validPos = pos;
                break;
            }
        }

        if (!foundValid)
            continue;

        if (!(entity instanceof EntitySlime)) { // Slimes are broken asf
            // проверяем, можно ли проложить путь навигатором
            Path path = navigator.getPathToPos(validPos); // TODO use my INavigator interface here
            if (path == null)
                continue;

            // дополнительно: убедимся, что путь ведёт достаточно далеко (чтобы не считать "в ту же точку")
            if (path.getCurrentPathLength() <= 0)
                continue;
        }

        // вернём центр блока (y оставим как целое, можно добавить 0.5 для точного центра)
        return new Vec3d(validPos.getX() + 0.5d, validPos.getY(), validPos.getZ() + 0.5d);
    }

    // ничего не найдено
    return null;
}

}