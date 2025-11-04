package com.purplerupter.bacchanalianmobs.aiutils.positionfinder.special;

import com.purplerupter.bacchanalianmobs.aiutils.BlockAboveAbyss;
import com.purplerupter.bacchanalianmobs.aiutils.positionfinder.utils.BlockPosFinderUtils;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class AbilityOverheatLavaSpreading {
    public static BlockPos getNearbyPosForLava(final World world, final BlockPos center, final int radius) {
        BlockPos tryPos;

        int verticalTries = Math.max(3, radius / 2); // Ограничение по высоте
        int verticalShift = 0; // Начинаем с 0 (без смещения)

        int tryX = BlockPosFinderUtils.getNearbyPos(center.getX(), radius, 1, world.rand, false);
        int tryZ = BlockPosFinderUtils.getNearbyPos(center.getZ(), radius, 1, world.rand, false);

        for (int tries = 0; tries < 160; tries++) {
            int tryY = center.getY();

            // Если уже пробовали этот XZ, начинаем вертикальный поиск
            if (verticalShift > 0) {
                tryY += (verticalShift / 2) * (verticalShift % 2 == 0 ? 1 : -1);
                verticalShift++;

                // Если Y выходит за границы, сбрасываем и меняем XZ
                if (verticalShift > verticalTries * 2) {
                    verticalShift = 0;
                    tryX = BlockPosFinderUtils.getNearbyPos(center.getX(), radius, 1, world.rand, false);
                    tryZ = BlockPosFinderUtils.getNearbyPos(center.getZ(), radius, 1, world.rand, false);
                }
            } else {
                verticalShift = 1; // Начать вертикальный поиск на следующей итерации
            }

            tryPos = new BlockPos(tryX, tryY, tryZ); // TODO слишком частый вызов 'new Object()', нагрузка на GC

            if (!world.getEntitiesWithinAABB(
                    EntityPlayer.class,
                    new AxisAlignedBB(tryPos).grow(1.0D)
            ).isEmpty()) {
                // A player is too close to this pos
                continue;
            }
            if (!BlockPosFinderUtils.isValidSpotForLava(world, tryPos)) {
                // This pos is occupied
                continue;
            }

            if (BlockAboveAbyss.isBlockAboveAbyss(world, tryPos, (short) 2)) {
                // Block above abyss: unable to spread lava in the air
                continue;
            }

            return tryPos;
        }

        return null;
    }


}
