package com.purplerupter.bacchanalianmobs.aaalib.incapsulation;

import net.minecraft.entity.Entity;

import java.util.UUID;

public class EntityContainer {
    private Entity storedEntity;

    public void setEntity(final Entity entity) {
        this.storedEntity = entity;
    }

    @Override
    public int hashCode() {
        return storedEntity.getEntityId();
    }

    @Override
    public boolean equals(final Object obj) {
        if (obj == null)
            return false;
        if (obj == this || obj == this.storedEntity)
            return true;

        if (obj instanceof EntityContainer) {
            final EntityContainer that = (EntityContainer) obj;
            return equalsById(that.storedEntity.getUniqueID());
        }

        if (obj instanceof Entity) {
            final Entity that = (Entity) obj;
            return equalsById(that.getUniqueID());
        }

        return false;
    }

    private boolean equalsById(final UUID that) {
        return this.storedEntity.getUniqueID().equals(that);
    }
}