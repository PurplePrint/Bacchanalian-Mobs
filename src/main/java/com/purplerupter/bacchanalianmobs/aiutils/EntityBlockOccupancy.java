package com.purplerupter.bacchanalianmobs.aiutils;

import com.purplerupter.bacchanalianmobs.aaalib.provider.entity.EntityDataProvider;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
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


    public static IntOpenHashSet getEntityOccupiedBlocks_X(EntityDataProvider entity) {
        return getEntityOccupiedBlocks(entity.getHitBox(), MODE_X);
    }

    public static IntOpenHashSet getEntityOccupiedBlocks_Y(EntityDataProvider entity) {
        return getEntityOccupiedBlocks(entity.getHitBox(), MODE_Y);
    }

    public static IntOpenHashSet getEntityOccupiedBlocks_Z(EntityDataProvider entity) {
        return getEntityOccupiedBlocks(entity.getHitBox(), MODE_Z);
    }

    public static final byte MODE_X = 1;
    public static final byte MODE_Y = 2;
    public static final byte MODE_Z = 3;

//    public static final double inaccuracy = 1e-6;
//    public static final double threshold = 3e-3; // 0.003
    public static final double threshold = 0.02;

    private static IntOpenHashSet getEntityOccupiedBlocks(AxisAlignedBB hitbox, byte mode) {
        IntOpenHashSet set = new IntOpenHashSet();
        double minD;
        double maxD;

        switch (mode) {
            default: // Shut up, compiler
            case MODE_X:
                minD = hitbox.minX;
                maxD = hitbox.maxX;
                break;
            case MODE_Y:
                minD = hitbox.minY;
                maxD = hitbox.maxY;
                break;
            case MODE_Z:
                minD = hitbox.minZ;
                maxD = hitbox.maxZ;
                break;
        }

        /*
        ChatGPT советует брать с небольшим запасом, но на практике это приводит к тому что
        хитбокс моба занимает блок, на котором моб стоит, что как бы нелогично
         */
        if (false) {
            minD -= threshold;
            maxD += threshold;
        }

        int minI = (int) Math.floor(minD);
        int maxI = (int) Math.ceil(maxD);
        for (int i = minI; i <= maxI; i++) {
            set.add(i);
        }
        return set;
    }


//    /**
//     * @param direction is +1 or -1
//     */
//    public static IntOpenHashSet getAllBlocksWithinSize(int sizeBySide, int shift, byte direction) {
//        IntOpenHashSet set = new IntOpenHashSet();
//
//        int end = shift + direction * sizeBySide;
//        for (int i = shift; i != end; i += direction) {
//            set.add(i);
//        }
//
//        return set;
//    }

    public static IntOpenHashSet getAllBlocksWithinHitbox(double min, double max, int shift) {
        IntOpenHashSet set = new IntOpenHashSet();

        int blockMin = ((int) Math.floor(min + threshold)) + shift;
//        int blockMax = ((int) Math.ceil(max)) + shift;
        int blockMax = ((int) Math.floor(max - threshold)) + shift;
        for (int i = blockMin; i <= blockMax; i++) {
            set.add(i);
        }

//        // TODO remove debug
//        System.out.println("Pos: " + shift + " || Min: " + min + ", Max: " + max + " || Size: " + set.size());

        return set;
    }
}