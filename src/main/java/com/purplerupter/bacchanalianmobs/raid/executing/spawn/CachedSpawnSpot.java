package com.purplerupter.bacchanalianmobs.raid.executing.spawn;

import net.minecraft.util.math.BlockPos;

import java.util.Objects;

public class CachedSpawnSpot {
    public final short dimension;
    public final BlockPos pos;
    public final boolean lawfulLightLevel;

    public int countOfUses = 0;

    public CachedSpawnSpot(short dimension, BlockPos pos, boolean lawfulLightLevel) {
        this.dimension = dimension;
        this.pos = pos;
        this.lawfulLightLevel = lawfulLightLevel;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        CachedSpawnSpot that = (CachedSpawnSpot) obj;
        return dimension == that.dimension
                && pos.getX() == that.pos.getX() && pos.getY() == that.pos.getY() && pos.getZ() == that.pos.getZ();
    }

    @Override
    public int hashCode() {
        return Objects.hash(dimension, pos);
    }
}
