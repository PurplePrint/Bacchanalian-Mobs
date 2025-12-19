package com.purplerupter.bacchanalianmobs.innovationai.pathfinding.navdata.newimpl.storage;

import net.minecraft.util.BitArray;

import javax.annotation.Nullable;

public class LargeNavDataSection extends NavDataSection {

    /**
     * Один бит на клетку XYZ, ответы на вопросы "Можно ли тут пройти?" и "Занято ли тут?".
     * Не противоречат друг другу, а дополняют.
     * 4 комбинации значений для одной клетки - достаточно большая вариативность при максимальной лёгкости.
     */
    private final long[] bitStorageWalkable;
    private final long[] bitStorageOccupied;

    /**
     * Палитра подробных состояний (флагов).
     * Содержит дубликаты, всего 4096 значений (Large).
     */
    private final long[] largePalette;

    public LargeNavDataSection(PaletteNavDataSection src) {
        this.bitStorageWalkable = src.getBitStorageWalkable();
        this.bitStorageOccupied = src.getBitStorageOccupied();
        this.largePalette = src.getPalette();
    }

    @Override
    public long[] getPalette() {
        return this.largePalette;
    }

    @Override
    @Nullable
    public BitArray getIndices() {
        return null;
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
    protected void updatePalette(int linearIndex, long newValue) {
        this.largePalette[linearIndex] = newValue;
    }

    @Override
    protected void updateCellData(int linearIndex, boolean walkable, boolean occupied, long detailedData) {
        // TODO code copy-paste, field hiding, language smell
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
}