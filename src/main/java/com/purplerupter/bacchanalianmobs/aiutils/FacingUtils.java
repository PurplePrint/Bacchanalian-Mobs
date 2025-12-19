package com.purplerupter.bacchanalianmobs.aiutils;

import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;

public class FacingUtils {
    public static EnumFacing getFacing(BlockPos from, BlockPos to) {
        int dx = to.getX() - from.getX();
        int dy = to.getY() - from.getY();
        int dz = to.getZ() - from.getZ();

        // вертикаль в приоритете
        if (Math.abs(dy) >= Math.abs(dx) && Math.abs(dy) >= Math.abs(dz)) {
            return dy > 0 ? EnumFacing.UP : EnumFacing.DOWN;
        }

        // горизонталь
        if (Math.abs(dx) >= Math.abs(dz)) {
            return dx > 0 ? EnumFacing.EAST : EnumFacing.WEST;
        } else {
            return dz > 0 ? EnumFacing.SOUTH : EnumFacing.NORTH;
        }
    }
}