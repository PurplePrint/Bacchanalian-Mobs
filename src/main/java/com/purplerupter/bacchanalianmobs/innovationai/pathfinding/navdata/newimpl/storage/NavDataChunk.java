package com.purplerupter.bacchanalianmobs.innovationai.pathfinding.navdata.newimpl.storage;

import com.purplerupter.bacchanalianmobs.Compat;
import com.purplerupter.bacchanalianmobs.aaalib.blockpos.AsyncBlockPosPool;
import com.purplerupter.bacchanalianmobs.aaalib.provider.world.ChunkDataProvider;
import com.purplerupter.bacchanalianmobs.aaalib.provider.world.EBSDataProvider;
import com.purplerupter.bacchanalianmobs.aaalib.provider.world.WorldDataProvider;
import net.minecraft.block.state.IBlockState;
import net.minecraft.world.chunk.Chunk;

import javax.annotation.Nullable;

import static com.purplerupter.bacchanalianmobs.innovationai.pathfinding.navdata.newimpl.storage.NavDataSection.pack;

public class NavDataChunk {
    private final WorldDataProvider world;
    private final Chunk realChunk;
    private final int chunkX;
    private final int chunkZ;

    private final NavDataSection[] sections;

    public NavDataChunk(WorldDataProvider world, Chunk realChunk) {
        this.world = world;
        this.realChunk = realChunk;
        this.chunkX = this.realChunk.x;
        this.chunkZ = this.realChunk.z;

        this.sections = new NavDataSection[Compat.getWorldHeight(this.world) / 16];
        fillSectionsWithData();
    }

    private void fillSectionsWithData() {
        for (int idx = 0; idx < this.sections.length; idx++) {
            this.sections[idx] = initSectionData(this.world, this.realChunk, idx);
        }
    }

    @Nullable
    private static NavDataSection initSectionData(WorldDataProvider fromWorld, Chunk chunkSrc, int heightSectionIndex) {
//        ChunkDataProvider realChunk = fromWorld.getChunk_Actual(chunkX, chunkZ);
        ChunkDataProvider chunk = (ChunkDataProvider) chunkSrc;
        // null если в секции только воздух
        @Nullable EBSDataProvider realSection = chunk.getBlockStorageArray_Actual()[heightSectionIndex];
        if (realSection == null) {
            return null;
        }
        return NavDataSection.from(realSection, fromWorld);
    }

    /**
     * Вызывается, когда в процессе обновления данных нужно создать новую секцию
     * там где раньше был только воздух, а уже нет.
     */
    public NavDataSection createAndIncludeNewSection(EBSDataProvider realSection, int sectionIndex, WorldDataProvider world) {
        NavDataSection section = NavDataSection.createNew(realSection, world);
        this.sections[sectionIndex] = section;
        return section;
    }

    /**
     * Обновить часть блоков в одной секции.
     * Если в процессе обновления палитра секции переполнилась -
     * Заменить секцию на другую реализацию.
     */
    public void updateCellInSection(
            NavDataSection section, int sectionIndex, EBSDataProvider realSection,
            AsyncBlockPosPool.AnotherPooledMutableBlockPos mutableBlockPos,
            int localX, int localY, int localZ, int linearIndex
    ) {
        IBlockState newState = realSection.get_Actual(localX, localY, localZ);

        boolean isWalkable = NavDataSection.isWalkable(
                newState, realSection.get_Actual(localX, localY - 1, localZ),
                localX, localY, localZ,
                mutableBlockPos, world
        );
        boolean isOccupied = NavDataSection.isOccupied(newState);

        long detailedData = pack(newState, world, isWalkable, isOccupied);

        /*
        Записать новые данные в секцию.
        Если палитра секции раздулась - заменить реализацию секции с "основанной на палитре" на "допускающую дубликаты".
         */
        if (section instanceof PaletteNavDataSection) {
            PaletteNavDataSection paletteSection = (PaletteNavDataSection) section;
            // Этот метод просто получает разрешение, ничего не записывает.
            boolean ok = paletteSection.tryUpdatePalette(detailedData);

            if (!ok) {
                /*
                Заменить реализацию палитры
                 */
                LargeNavDataSection largeSection = new LargeNavDataSection(paletteSection); // Данные берём из прошлой секции
                this.replaceChunkSection(sectionIndex, largeSection);

                largeSection.updateCellData(linearIndex, isWalkable, isOccupied, detailedData);

            } else {
                /*
                Обновляем данные обычным способом
                 */
                paletteSection.updateCellData(linearIndex, isWalkable, isOccupied, detailedData);
            }

        } else {
            /*
            Обновляем данные обычным способом
             */
            ((LargeNavDataSection) section).updateCellData(linearIndex, isWalkable, isOccupied, detailedData);
        }
    }

    protected void replaceChunkSection(int verticalIndex, NavDataSection newSection) {
        this.sections[verticalIndex] = newSection;
    }

    public int getChunkX() {
        return this.chunkX;
    }

    public int getChunkZ() {
        return this.chunkZ;
    }


    // Правильнее будет обновлять конкретную секцию
//    public void oneBlockUpdate(World world, IBlockState newState, int relativeX, int absoluteY, int relativeZ) {
//
//    }


    // TODO временный код ниже (а может быть, и постоянный)

    public boolean isWalkable(int relativeX, int absoluteY, int relativeZ) {
        NavDataSection section = this.getSection(absoluteY);
        if (section == null) {
            // Полностью воздух
            return false;
        }
        int relativeY = absoluteY & 15;
        return getBit(section.getBitStorageWalkable(), relativeX, relativeY, relativeZ);
    }

    public boolean isOccupied(int relativeX, int absoluteY, int relativeZ) {
        NavDataSection section = this.getSection(absoluteY);
        if (section == null) {
            // Полностью воздух
            return false;
        }
        int relativeY = absoluteY & 15;
        return getBit(section.getBitStorageOccupied(), relativeX, relativeY, relativeZ);
    }

//    public NavDataSection getSection(int absoluteY) {
////        int verticalSectionIndex = absoluteY >> 4;
////        return this.sections[verticalSectionIndex];
//        return this.sections[absoluteY >> 4];
//    }

    public NavDataSection getSection(int y) {
        return this.getSection(y, true);
    }

    public NavDataSection getSection(int y, boolean isAbsoluteY) {
//        return this.sections[y >> 4];
        return this.sections[isAbsoluteY ? y >> 4 : y];
    }

    // TODO перенести этот код в более подходящий класс, или нет?
    /**
     * Возвращает значение бита для секции 16x16x16
     *
     * @param mask long[] из 64 элементов
     * @param x локальный X в секции (0..15)
     * @param y локальный Y в секции (0..15)
     * @param z локальный Z в секции (0..15)
     */
    public static boolean getBit(long[] mask, int x, int y, int z) {
        if (x < 0 || x > 15 || y < 0 || y > 15 || z < 0 || z > 15) {
            throw new IllegalArgumentException("x/y/z out of range 0..15");
        }

        int idx = (y << 8) | (z << 4) | x; // y*256 + z*16 + x
        int arrayIndex = idx >>> 6;        // /64
        int bitIndex   = idx & 63;         // %64

        return (mask[arrayIndex] & (1L << bitIndex)) != 0;
    }
}