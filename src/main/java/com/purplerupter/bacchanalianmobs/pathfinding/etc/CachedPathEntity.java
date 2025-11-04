package com.purplerupter.bacchanalianmobs.pathfinding.etc;

public class CachedPathEntity extends AbstractCachedPath {
    private final int entityId;

    public CachedPathEntity(final int entityId) {
        super();
        this.entityId = entityId;
    }

    public final int getEntityId() {
        return this.entityId;
    }

    @Override
    public int hashCode() {
        return this.entityId;
    }

    @Override
    public boolean equals(final Object obj) {
        synchronized (this.pathMonitor) {
            if (this == obj)
                return true;
            if (obj == null || this.getClass() != obj.getClass())
                return false;
            final CachedPathEntity that = (CachedPathEntity) obj;
            return this.getEntityId() == that.getEntityId() && equalPath(this.getPath(), that.getPath());
        }
    }
}