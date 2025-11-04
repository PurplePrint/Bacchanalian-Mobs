package com.purplerupter.bacchanalianmobs.aiutils.blockstructures;

import com.purplerupter.bacchanalianmobs.etc.CommonConfig;
import com.purplerupter.bacchanalianmobs.etc.datastorage.CustomMobPillarBreaking;
import com.purplerupter.bacchanalianmobs.aaalib.debug.Crash;
import it.unimi.dsi.fastutil.bytes.Byte2ShortOpenHashMap;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import javax.annotation.Nullable;
import java.util.*;

import static com.purplerupter.bacchanalianmobs.BacchanalianMobs.debug;

public class PlayerPillaringStructure {

    public static @Nullable Set<BlockPos> getBlocksInPillarStructure(
            final List<BlockPos> startBlocks, final EntityLiving mob, final EntityLivingBase target, final CustomMobPillarBreaking config
    ) {
        return getBlocksInPillarStructure(
                startBlocks, target.world,
                (int) Math.floor(mob.posY),
                ((int) Math.floor(target.posY)) + ((int) Math.floor(target.height * 3)),
                config
        );
    }

    public static @Nullable Set<BlockPos> getBlocksInPillarStructure(
            final List<BlockPos> startBlocks, World world, final int groundLevel, final int maxHeight, final CustomMobPillarBreaking config
    ) {
        if (startBlocks == null || config == null) {
            if (debug) { System.err.println("'NULL' where it shouldn't be"); }
            if (CommonConfig.debugCrashGame) {
                Crash.crashGame();
            }
            return null;
        }
        if (startBlocks.isEmpty()) {
            if (debug) { System.err.println("The list of initial blocks is empty!"); }
            if (CommonConfig.debugCrashGame) {
                Crash.crashGame();
            }
            return null;
        }
        if (config.maximumBlocksInPillarConstruction < startBlocks.size()) {
            if (debug) { System.err.println("The maximum number of blocks in construction is invalid!"); }
            if (CommonConfig.debugCrashGame) {
                Crash.crashGame();
            }
            return null;
        }

        final Set<BlockPos> result = new HashSet<>();
        final Queue<BlockPos> queue = new ArrayDeque<>(startBlocks);
        final Set<BlockPos> visited = new HashSet<>(startBlocks);

        for (BlockPos pos : startBlocks) {
            if (!world.isAirBlock(pos) && !world.getBlockState(pos).getMaterial().isReplaceable()) {
                result.add(pos);
            }
        }

        if (result.isEmpty()) {
            if (debug) { System.err.println("Return null!"); }
            return null;
        }

        final BlockPos[] directions = generateDirections();

        while (!queue.isEmpty()) {
            BlockPos current = queue.poll();
            for (BlockPos offset : directions) {
                BlockPos neighbor = current.add(offset);

                if (visited.contains(neighbor))
                    continue;
                if (neighbor.getY() < groundLevel || neighbor.getY() > maxHeight)
                    continue;

                if (world.isAirBlock(neighbor) || world.getBlockState(neighbor).getMaterial().isReplaceable())
                    continue;

                visited.add(neighbor);
                result.add(neighbor);
                queue.add(neighbor);

                if (result.size() > config.maximumBlocksInPillarConstruction)
                    return null;
            }
        }

        // Проверка устойчивости основания
//        final int baseThicknessLimit = config.baseThicknessThreshold; // например, 2 или 3
        final int baseThicknessLimit = 3; // TODO from config
//        Map<Integer, Integer> baseLayerCount = new HashMap<>(); // Уровень Y -> количество блоков
        Byte2ShortOpenHashMap baseLayerCount = new Byte2ShortOpenHashMap(); // Уровень Y -> количество блоков

        for (final BlockPos pos : result) {
            if (pos.getY() <= groundLevel + 2) { // допустим, 2 уровня основания // TODO from config
//                baseLayerCount.merge(pos.getY(), 1, Short::sum);
                baseLayerCount.put(
                        (byte) pos.getY(),
                        (short) (baseLayerCount.get((byte) pos.getY()) + (short) 1)
                );
            }
        }

        // Пример: если на любом основании слишком много блоков, структура считается устойчивой и НЕ столб
        for (final int count : baseLayerCount.values()) {
//            if (count > config.maximumBaseBlocksPerLayer) {
            if (count > 3 * 3) { // TODO from config
                if (debug) System.err.println("Structure is too wide at base - not a pillar");
                return null;
            }
        }

        return result;
    }

    // Генерация всех смещений (26 направлений)
    private static BlockPos[] generateDirections() {
        List<BlockPos> list = new ArrayList<>(26);
        for (int dx = -1; dx <= 1; dx++) {
            for (int dy = -1; dy <= 1; dy++) {
                for (int dz = -1; dz <= 1; dz++) {
                    if (dx == 0 && dy == 0 && dz == 0) continue;
                    list.add(new BlockPos(dx, dy, dz));
                }
            }
        }
        return list.toArray(new BlockPos[0]);
    }
}