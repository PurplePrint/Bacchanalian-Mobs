package com.purplerupter.bacchanalianmobs.etc.utils.object;

import com.purplerupter.bacchanalianmobs.aaalib.provider.entity.EntityDataProvider;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.server.MinecraftServer;

import java.util.Objects;

import static com.purplerupter.bacchanalianmobs.BacchanalianMobs.debug;

@Deprecated
public class EntityKey {
    public short dimensionId;
    public int entityId;

    public EntityKey(short dimensionId, int entityId) {
        this.dimensionId = dimensionId;
        this.entityId = entityId;
    }

    public static EntityKey getKey(EntityDataProvider entity) {
        if (entity instanceof EntityPlayer) return null;
        if (entity == null) {
            if (debug) { System.out.println("The entity is null!!!"); }
            return null;
        }

        return new EntityKey(
//                (short) entity.world.provider.getDimension(),
                (short) entity.getDimensionID(),
                entity.getEntityID()
        );
    }

    public static EntityKey getKey(EntityLivingBase entity) { return getKey((Entity) entity); }
    public static EntityKey getKey(EntityLiving entity) { return getKey((Entity) entity);}

    public static EntityKey getKey(Entity entity) {
        if (entity instanceof EntityPlayer) return null;
        if (entity == null) {
            if (debug) { System.out.println("The entity is null!!!"); }
            return null;
        }

        return new EntityKey(
//                (short) entity.world.provider.getDimension(),
                (short) entity.dimension,
                entity.getEntityId()
        );
    }

    public static EntityLiving getEntityLivingFromKey(EntityKey keyIn, MinecraftServer server) {
        try {
            return (EntityLiving) getEntityFromKey(keyIn, server);
        } catch (NullPointerException npe) {
            return null;
        }
    }

    public static Entity getEntityFromKey(EntityKey keyIn, MinecraftServer server) {
        return server.getWorld(keyIn.dimensionId).getEntityByID(keyIn.entityId);
    }

    public static EntityKey getKeyFromString(String string) {
        try {

            String[] split = string.split(":");
            return new EntityKey(Short.parseShort(split[0]), Integer.parseInt(split[1]));

        } catch (Exception e) {
            return null;
        }
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        EntityKey that = (EntityKey) obj;
        return entityId == that.entityId && dimensionId == that.dimensionId;
    }

    @Override
    public int hashCode() {
        return Objects.hash(entityId, dimensionId);
    }

    @Override
    public String toString() {
        return "{" + this.dimensionId + ":" + this.entityId + "}";
    }
}