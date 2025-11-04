package com.purplerupter.bacchanalianmobs.aaalib.cache.data.world.main;

import com.purplerupter.bacchanalianmobs.aaalib.cache.data.entity.CachedEntityData;

import java.util.HashSet;
import java.util.Set;

public class LocalSnapshotRelatedData extends SnapshotRelatedDataBase {
    // TODO synchronized геттеры и сеттеры для этих структур в любом использовании!
    public final Set<CachedEntityData> entitiesByCollision = new HashSet<>(); // Мобы, чья коллизия заходит в чанк
    public final Set<CachedEntityData> entitiesByPosition = new HashSet<>(); // Мобы, официально (полностью) находящиеся в чанке

    public Set<CachedEntityData> getEntitiesByCollision() {
        synchronized (this.entitiesByCollision) {
            return this.entitiesByCollision;
        }
    }

    public void removeFromCollisionSet(final CachedEntityData entityData) {
        synchronized (this.entitiesByCollision) {
            this.entitiesByCollision.remove(entityData);
        }
    }

    public void removeFromPositionSet(final CachedEntityData entityData) {
        synchronized (this.entitiesByPosition) {
            this.entitiesByPosition.remove(entityData);
        }
    }
}