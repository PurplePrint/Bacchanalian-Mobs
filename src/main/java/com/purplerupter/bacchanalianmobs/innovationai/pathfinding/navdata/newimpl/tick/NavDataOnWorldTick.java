package com.purplerupter.bacchanalianmobs.innovationai.pathfinding.navdata.newimpl.tick;

import com.purplerupter.bacchanalianmobs.aaalib.blockpos.AsyncBlockPosPool;
import com.purplerupter.bacchanalianmobs.aaalib.provider.world.EBSDataProvider;
import com.purplerupter.bacchanalianmobs.aaalib.provider.world.WorldDataProvider;
import com.purplerupter.bacchanalianmobs.innovationai.pathfinding.navdata.newimpl.storage.NavDataChunk;
import com.purplerupter.bacchanalianmobs.innovationai.pathfinding.navdata.newimpl.storage.NavDataSection;
import com.purplerupter.bacchanalianmobs.innovationai.pathfinding.navdata.newimpl.storage.NavDataStorage;
import com.purplerupter.bacchanalianmobs.innovationai.pathfinding.navdata.newimpl.update.NavGridUpdater;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.storage.ExtendedBlockStorage;

import static com.purplerupter.bacchanalianmobs.innovationai.pathfinding.navdata.newimpl.NavDataUtil.*;

public class NavDataOnWorldTick {
    public static void onTick(World world) {

        int dimension = world.provider.getDimension();

        /*
        Обновить данные навигации для блоков, изменившихся за это время
         */
        if (world.getTotalWorldTime() % 20 == 0) {

            LongOpenHashSet dirtyBlocks = NavGridUpdater.dirtyBlocks.get(dimension);
            if (dirtyBlocks == null || dirtyBlocks.isEmpty()) {
                // Во всём измерении нет чанков, в которых произошли изменения

            } else {
                // Чанки, данные в которых нужно обновить.
                // Ключ - координаты чанка XZ, закодированные в long.
                // Ключ №2 - номер секции, из которых чанк состоит по вертикали.
                // Значение - множество локальных координат XYZ внутри чанка, закодированных в int, которые нужно обновить.
                Long2ObjectOpenHashMap<Int2ObjectOpenHashMap<IntArrayList>> dirtyByChunk = new Long2ObjectOpenHashMap<>();

                /*
                Распределяем все изменённые блоки, каждый для своего чанка и для своей секции внутри этого чанка
                 */
                for (long packedPos : dirtyBlocks) {
                    // Получаем 3 отдельные координаты XYZ блока из long в структуре
//                    int blockX = BlockPos.fromLong(packedPos).getX();
//                    int blockY = BlockPos.fromLong(packedPos).getY();
//                    int blockZ = BlockPos.fromLong(packedPos).getZ();
                    // Avoid pointless allocations
                    int blockX = xFromLong(packedPos);
                    int blockY = yFromLong(packedPos);
                    int blockZ = zFromLong(packedPos);

                    long chunkPos = ChunkPos.asLong(blockX >> 4, blockZ >> 4);
                    int sectionY = blockY >> 4;

                    int localX = blockX & 15;
                    int localY = blockY & 15;
                    int localZ = blockZ & 15;

                    // Индекс локального XYZ внутри секции 16x16x16. Одно из 4096 значений.
                    int localIndex = (localY << 8) | (localZ << 4) | localX;

                    dirtyByChunk
                            .computeIfAbsent(chunkPos, k -> new Int2ObjectOpenHashMap<>())
                            .computeIfAbsent(sectionY, k -> new IntArrayList())
                            .add(localIndex);
                }

                AsyncBlockPosPool.AnotherPooledMutableBlockPos mutableBlockPos = AsyncBlockPosPool.retain();

                /*
                Проходимся последовательно по всем чанкам, по всем их секциям, и последовательно обновляем изменённые блоки.
                Минимум лишних вычислений внутри горячего цикла.
                 */
                for (Long2ObjectMap.Entry<Int2ObjectOpenHashMap<IntArrayList>> chunkEntry : dirtyByChunk.long2ObjectEntrySet()) {

                    long chunkPos = chunkEntry.getLongKey();

                    NavDataChunk navChunk = NavDataStorage.getNavDataChunk(world, chunkPos);
                    if (navChunk == null)
                        continue;

                    int chunkX = getChunkX(chunkPos);
                    int chunkZ = getChunkZ(chunkPos);
                    Chunk realChunk = world.getChunkProvider().getLoadedChunk(
                            chunkX, chunkZ
                    );
                    // Этот чанк не загружен - значит он не используется в навигации.
                    // Если навигатору понадобится его загрузить - загруженный с диска, он уже будет актуальным
                    // и без этого обновления.
                    // TODO правильное решение?
                    if (realChunk == null)
                        continue;

                    Int2ObjectOpenHashMap<IntArrayList> allSections = chunkEntry.getValue();

                    for (Int2ObjectMap.Entry<IntArrayList> sectionEntry : allSections.int2ObjectEntrySet()) {

                        int sectionY = sectionEntry.getIntKey();
                        IntArrayList localIndices = sectionEntry.getValue();

                        NavDataSection navSection = navChunk.getSection(sectionY, false);
                        ExtendedBlockStorage ebs = realChunk.getBlockStorageArray()[sectionY];

                        if (ebs == null && navSection == null) {
                            continue; // всё воздух, ничего обновлять
                        }

                        if (navSection == null) {
                            // Нав-секция сплошь из воздуха, но в реальном мире там появился хотя бы один блок,
                            // и это уже не сплошь пустота.
                            // Нужно создать секцию
                            navSection = navChunk.createAndIncludeNewSection(
                                    (EBSDataProvider) ebs,
                                    sectionY,
                                    WorldDataProvider.getProvider(world)
                            );
                        }

                        for (int i = 0; i < localIndices.size(); i++) {
                            int idx = localIndices.getInt(i);

                            int lx = idx & 15;
                            int lz = (idx >> 4) & 15;
                            int ly = idx >> 8;

                            /*
                            Обновить клетку в её чанке/секции
                             */
                            // Код должен выполняться внутри нав-чанка, а не внутри нав-секции,
                            // поскольку нав-секция может быть заменена на другую реализацию,
                            // если её палитра переполнится в процессе обновления.
                            navChunk.updateCellInSection(
                                    navSection, sectionY, (EBSDataProvider) ebs,
                                    mutableBlockPos,
                                    lx, ly, lz, idx
                            );
                        }
                    }
                }

                AsyncBlockPosPool.release(mutableBlockPos);

                dirtyBlocks.clear();
            }
        }

    }
}