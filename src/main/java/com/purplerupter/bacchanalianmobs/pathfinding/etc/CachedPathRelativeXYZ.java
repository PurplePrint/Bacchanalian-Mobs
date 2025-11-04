package com.purplerupter.bacchanalianmobs.pathfinding.etc;

import net.minecraft.util.math.BlockPos;

/**
 * Это - CachedPath, предназначенный для хранения пути к XYZ-координатам блока.
 * Принцип работы такой: Координаты XYZ, до которых строится Path, записаны как относительная разница
 * от XYZ координат "центра" (предполагается, что в центре находится агент (Entity), вычисляющий Path).
 * Так как мобы передвигаются - XYZ центра тоже может передвинуться. Поэтому его нужно обновлять
 */
public class CachedPathRelativeXYZ extends AbstractCachedPath {

    protected BlockPos center;
    private final Object centerMonitor = new Object();
    protected long relativeXYZ;
    private final Object relativeXYZMonitor = new Object();

    public CachedPathRelativeXYZ(final BlockPos center, final long relativeXYZ) {
        super();
        updateCenter(center);
        updateRelativeXYZ(relativeXYZ);
    }

    public void updateCenter(final BlockPos newCenter) {
        synchronized (this.centerMonitor) {
            this.center = newCenter;
        }
    }

    public BlockPos getCenter() {
        synchronized (this.centerMonitor) {
            return this.center;
        }
    }

    public void updateRelativeXYZ(final long newRelativeXYZ) {
        synchronized (this.relativeXYZMonitor) {
            this.relativeXYZ = newRelativeXYZ;
        }
    }

    public long getRelativeXYZ() {
        synchronized (this.relativeXYZMonitor) {
            return this.relativeXYZ;
        }
    }
}