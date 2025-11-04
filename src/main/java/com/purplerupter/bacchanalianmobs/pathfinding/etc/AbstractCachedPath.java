package com.purplerupter.bacchanalianmobs.pathfinding.etc;

import com.purplerupter.bacchanalianmobs.pathfinding.ExtendedPath;
import net.minecraft.pathfinding.Path;

import javax.annotation.Nullable;

public abstract class AbstractCachedPath {
    protected static final int CACHE_LIFESPAN = 10_000; // 10 секунд
    protected static final int CACHE_LIFESPAN_EXPANDED = 20_000; // 30 секунд

    protected @Nullable ExtendedPath path = null;
    protected final Object pathMonitor = new Object();
    protected long timeStamp;
    protected final Object timeStampMonitor = new Object();

    public AbstractCachedPath() {
        updateTimeStamp();
    }

    @Nullable
    public final ExtendedPath getPath() {
        synchronized (this.pathMonitor) {
            return this.path;
        }
    }

    public final void updatePath(final ExtendedPath newPath) {
        synchronized (this.pathMonitor) {
            this.path = newPath;
        }
        updateTimeStamp();
    }

    private void updateTimeStamp() {
        final long currentTime = System.currentTimeMillis();
        synchronized (this.timeStampMonitor) {
            this.timeStamp = currentTime;
        }
    }

    private long getTimeStamp() {
        synchronized (this.timeStampMonitor) {
            return this.timeStamp;
        }
    }

    public boolean isOutdatedCache() {
        return System.currentTimeMillis() - getTimeStamp() >= CACHE_LIFESPAN;
    }

    public boolean isOutdatedCache_Expanded() {
        return System.currentTimeMillis() - getTimeStamp() >= CACHE_LIFESPAN_EXPANDED;
    }

    protected static boolean equalPath(final Path path1, final Path path2) {
        if (path1 != null && path2 != null) {
            return path1.isSamePath(path2);
        }

        if (path1 == null && path2 == null) {
            return true;
        }

        return false;
    }
}