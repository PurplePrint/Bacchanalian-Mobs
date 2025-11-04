package com.purplerupter.bacchanalianmobs.aiutils;

import net.minecraft.entity.Entity;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class EntityBlockOccupancy {

//    public static final double defaultThreshold = 0.12;
//    public static final double defaultThreshold = 0.22;
//    public static final double defaultThreshold = 0.01;
    public static final double defaultThreshold = 0;

    public static List<BlockPos> getOccupiedBlocksXZ(Entity entity, int offset) {
        return getOccupiedBlocksXZ(entity, offset, defaultThreshold);
    }

//    public static List<BlockPos> getOccupiedBlocksXZ(Entity entity, int offset, double threshold) {
//        final Set<BlockPos> temporary = new HashSet<>();
//
//        int posY = (int) Math.floor(entity.posY);
//        posY -= offset;
//
//        double x = entity.posX;
//        double z = entity.posZ;
//
//        int blockX = (int) Math.floor(x);
//        int blockZ = (int) Math.floor(z);
//
//        double offsetX = x - blockX;
//        double offsetZ = z - blockZ;
//
//        // Всегда добавляем текущий блок
//        temporary.add(new BlockPos(blockX, posY, blockZ));
//
//        // Проверка соседей по X
//        if (offsetX < threshold) temporary.add(new BlockPos(blockX - 1, posY, blockZ));
//        if (offsetX > 1.0 - threshold) temporary.add(new BlockPos(blockX + 1, posY, blockZ));
//
//        // Проверка соседей по Z
//        if (offsetZ < threshold) temporary.add(new BlockPos(blockX, posY, blockZ - 1));
//        if (offsetZ > 1.0 - threshold) temporary.add(new BlockPos(blockX, posY, blockZ + 1));
//
//        // Углы (диагонали)
//        if (offsetX < threshold && offsetZ < threshold) temporary.add(new BlockPos(blockX - 1, posY, blockZ - 1));
//        if (offsetX < threshold && offsetZ > 1.0 - threshold) temporary.add(new BlockPos(blockX - 1, posY, blockZ + 1));
//        if (offsetX > 1.0 - threshold && offsetZ < threshold) temporary.add(new BlockPos(blockX + 1, posY, blockZ - 1));
//        if (offsetX > 1.0 - threshold && offsetZ > 1.0 - threshold) temporary.add(new BlockPos(blockX + 1, posY, blockZ + 1));
//
//        return new ArrayList<>(temporary);
//    }

    public static List<BlockPos> getOccupiedBlocksXZ(Entity entity, int offsetY, double threshold) {
        final Set<BlockPos> occupiedBlocks = new HashSet<>();

        final AxisAlignedBB aabb = entity.getEntityBoundingBox();
        final int y = (int) Math.floor(aabb.minY) - offsetY;

        // Сканируем блоки по XZ в пределах хитбокса - так надёжнее, чем просто по координатам
        for (int x = (int) Math.floor(aabb.minX + threshold); x <= (int) Math.floor(aabb.maxX - threshold); x++) {
            for (int z = (int) Math.floor(aabb.minZ + threshold); z <= (int) Math.floor(aabb.maxZ - threshold); z++) {
                occupiedBlocks.add(new BlockPos(x, y, z));
            }
        }

        return new ArrayList<>(occupiedBlocks);
    }
}