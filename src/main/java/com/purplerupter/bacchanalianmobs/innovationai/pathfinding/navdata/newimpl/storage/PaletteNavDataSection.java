package com.purplerupter.bacchanalianmobs.innovationai.pathfinding.navdata.newimpl.storage;

import com.purplerupter.bacchanalianmobs.aaalib.blockpos.AsyncBlockPosPool;
import com.purplerupter.bacchanalianmobs.aaalib.provider.world.EBSDataProvider;
import com.purplerupter.bacchanalianmobs.aaalib.provider.world.WorldDataProvider;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.BitArray;

import javax.annotation.Nonnull;
import java.util.Arrays;

public class PaletteNavDataSection extends NavDataSection {

    private static final int MAX_PALETTE = 128;

    /**
     * Один бит на клетку XYZ, ответы на вопросы "Можно ли тут пройти?" и "Занято ли тут?".
     * Не противоречат друг другу, а дополняют.
     * 4 комбинации значений для одной клетки - достаточно большая вариативность при максимальной лёгкости.
     */
    private final long[] bitStorageWalkable;
    private final long[] bitStorageOccupied;

    /**
     * Палитра подробных состояний (флагов).
     * Содержит только уникальные записи.
     */
    private long[] detailedPalette;

    /**
     * Сопоставление конкретной клетки XYZ с индексом применимого к ней состояния.
     */
    private final BitArray indices;

    @Override
    public long[] getPalette() {
        return this.detailedPalette;
    }

    @Override
    public BitArray getIndices() {
        return this.indices;
    }

    @Override
    public long[] getBitStorageWalkable() {
        return this.bitStorageWalkable;
    }

    @Override
    public long[] getBitStorageOccupied() {
        return this.bitStorageOccupied;
    }

    @Override
    protected void updateCellData(
            int linearIndex,
            boolean walkable,
            boolean occupied,
            long detailedData
    ) {
        int word = linearIndex >>> 6;
        long bit  = 1L << (linearIndex & 63);

        // walkable
        if (walkable) bitStorageWalkable[word] |= bit;
        else          bitStorageWalkable[word] &= ~bit;

        // occupied
        if (occupied) bitStorageOccupied[word] |= bit;
        else          bitStorageOccupied[word] &= ~bit;

        // detailed — делегируем
        updatePalette(linearIndex, detailedData);
    }

    public boolean tryUpdatePalette(long newValue) {
        for (long existedValue : this.detailedPalette) {
            if (existedValue == newValue) {
                // Такое значение уже есть в палитре, значит - не нужно добавлять в палитру ничего нового.
                return true;
            }
        }

        int paletteSize = this.detailedPalette.length + 1; // Включая новую запись, 'newValue'
        if (paletteSize >= MAX_PALETTE) {
            return false; // Перебор, палитра теряет свою эффективность - нужно заменить реализацию
        }

        return true;
    }

    @Override
    protected void updatePalette(int linearIndex, long newValue) {
        // Индекс того элемента в палитре, который раньше был актуален для относительных XYZ, закодированных в 'linearIndex'
        int oldIndex = indices.getAt(linearIndex);
        // Значение из палитры, которое раньше было актуально для этих XYZ
        long oldValue = detailedPalette[oldIndex];

        // Ничего не изменилось
        if (oldValue == newValue) {
            return;
        }

        // 1) Пробуем найти новое значение в палитре
        int paletteSize = detailedPalette.length;
        for (int i = 0; i < paletteSize; i++) {
            if (detailedPalette[i] == newValue) {
                indices.setAt(linearIndex, i);
                return;
            }
        }

        // 2) Нет в палитре — пробуем добавить
        if (paletteSize < MAX_PALETTE) {
            int newPaletteIndex = paletteSize;

            detailedPalette = Arrays.copyOf(detailedPalette, newPaletteIndex + 1);
            detailedPalette[newPaletteIndex] = newValue;

            // ❗ важно: BitArray менять не надо
            // bitsPerEntry остаётся тем же, пока не перепрыгнули степень двойки
            indices.setAt(linearIndex, newPaletteIndex);
            return;
        }
    }

    public PaletteNavDataSection(@Nonnull EBSDataProvider realSection, WorldDataProvider world) {
        long[] walkableMask = new long[64];
        long[] solidMask    = new long[64];

        // временный буфер значений (4096 * 2 long)
        long[] tmpDetailed = new long[4096];

        AsyncBlockPosPool.AnotherPooledMutableBlockPos mutableBlockPos = AsyncBlockPosPool.retain();

        for (int y = 0; y < 16; y++) {
            for (int z = 0; z < 16; z++) {
                for (int x = 0; x < 16; x++) {

                    int idx = (y << 8) | (z << 4) | x; // y*256 + z*16 + x
                    IBlockState state = realSection.get_Actual(x, y, z);

                    // --- SOLID ---
                    boolean occupied = isOccupied(state);
                    if (occupied) {
                        solidMask[idx >>> 6] |= 1L << (idx & 63);
                    }

                    // --- WALKABLE ---
//                    boolean walkable = isWalkable(
                    // 'y > 0': Самый нижний слой мира не подходит, т.к. там нет опоры, чтобы стоять.
                    boolean walkable = y > 0 && isWalkable(
                            state,
                            realSection.get_Actual(x, y - 1, z),
                            x, y, z,
                            mutableBlockPos, world
                    );
                    if (walkable) {
                        walkableMask[idx >>> 6] |= 1L << (idx & 63);
                    }

                    // --- PACK ---
                    long detailed = pack(state, world, walkable, occupied);
                    tmpDetailed[idx] = detailed;
                }
            }
        }

        long[] palette = new long[MAX_PALETTE];
        int paletteSize = 0;

        int[] tmpIndices = new int[4096];

        for (int i = 0; i < 4096; i++) {
            long detailed = tmpDetailed[i];

            int found = -1;
            for (int p = 0; p < paletteSize; p++) {
                if (palette[p] == detailed) {
                    found = p;
                    break;
                }
            }

            if (found == -1) {
                if (paletteSize == MAX_PALETTE) {
                    // fallback: без палитры (слишком большой размер, палитра неэффективна)
                    this.bitStorageWalkable = walkableMask;
                    this.bitStorageOccupied = solidMask;
                    this.detailedPalette = tmpDetailed;
                    this.indices = null;
//                    return buildDirectSection(...);
                    return;
                }

                palette[paletteSize] = detailed;
                found = paletteSize++;
            }

            tmpIndices[i] = found;
        }

        int bitsPerEntry = Math.max(1, ceilLog2(paletteSize));
        BitArray indices = new BitArray(bitsPerEntry, 4096);

        for (int i = 0; i < 4096; i++) {
            indices.setAt(i, tmpIndices[i]);
        }

        this.bitStorageWalkable = walkableMask;
        this.bitStorageOccupied = solidMask;
        this.detailedPalette = Arrays.copyOf(palette, paletteSize);
        this.indices = indices;
    }

    public boolean isInvalid() {
        return this.indices == null;
    }
}