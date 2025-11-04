package com.purplerupter.bacchanalianmobs.etc.utils.object;

import net.minecraft.entity.Entity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.World;

import java.util.Objects;
import java.util.UUID;

public class EntityKeyLong {
    public short dimensionId;
    public UUID uuid;

    public EntityKeyLong(short dimensionId, UUID uuid) {
        this.dimensionId = dimensionId;
        this.uuid = uuid;
    }

    public static Entity getEntityFromKey(EntityKeyLong keyIn, World world) {
        return getEntityFromKey(keyIn, world.getMinecraftServer());
    }

    public static Entity getEntityFromKey(EntityKeyLong keyIn, MinecraftServer server) {
//        return server.getWorld(keyIn.dimensionId).getPlayerEntityByUUID(keyIn.uuid);
        for (Entity entity : server.getWorld(keyIn.dimensionId).loadedEntityList) {
            if (entity.getUniqueID().equals(keyIn.uuid)) {
                return entity;
            }
        }

        for (World world : server.worlds) {
            if (world.provider.getDimension() == keyIn.dimensionId)
                continue;
            for (Entity entity : world.loadedEntityList) {
                if (entity.getUniqueID().equals(keyIn.uuid)) {
                    return entity;
                }
            }
        }

        return null;
    }

    public static EntityKeyLong getKeyFromString(String string) {
        if (string == null) {
            return null;
        }

        try {

            String[] split = string.split(":");
            return new EntityKeyLong(Short.parseShort(split[0]), UUID.fromString(split[1]));

        } catch (Exception e) {
            return null;
        }
    }

    public static EntityKeyLong getKeyFromEntity(Entity entity) {
        return new EntityKeyLong(
                (short) entity.dimension,
                entity.getUniqueID()
        );
    }

    @Override
    public String toString() {
        return this.dimensionId + ":" + this.uuid.toString();
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        EntityKeyLong that = (EntityKeyLong) obj;
        return uuid.equals(that.uuid) && dimensionId == that.dimensionId;
    }

//    @Override
//    public int hashCode() {
//        return Objects.hash(uuid, dimensionId);
//    }
    @Override
    public int hashCode() {
        int result = uuid.hashCode();
        result = 31 * result + Integer.hashCode(dimensionId);
        return result;
    }

}
