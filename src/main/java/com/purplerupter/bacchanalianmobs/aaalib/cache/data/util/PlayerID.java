package com.purplerupter.bacchanalianmobs.aaalib.cache.data.util;

import net.minecraft.entity.Entity;

import java.util.UUID;

public class PlayerID {
    public final String playerName;
    public final UUID uuid;
    public int entityId;

//    public @Nullable PlayerPos playerPos;
    public int x;
    public int z;

    public PlayerID(final String playerName, final UUID uuid, final int entityId) {
        this.playerName = playerName;
        this.uuid = uuid;
        this.entityId = entityId;
        this.x = 0;
        this.z = 0;
    }

    public PlayerID(final String playerName, final UUID uuid, final int entityId, final int x, final int z) {
        this.playerName = playerName;
        this.uuid = uuid;
        this.entityId = entityId;
        this.x = x;
        this.z = z;
    }

    public void updateEntityId(final int newEntityId) {
        this.entityId = newEntityId;
    }

    public void updateEntityId(final Entity playerEntity) {
        this.entityId = playerEntity.getEntityId();
    }

    @Override
    public boolean equals(final Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        return uuid.equals( ((PlayerID) obj).uuid );
    }

    @Override
    public int hashCode() {
        return uuid.hashCode();
    }

    @Override
    public String toString() {
        return "Player: " + playerName + ", " + uuid + ". Current entity: " + entityId;
    }

//    public static class PlayerPos {
//        private final int x;
//        private final int z;
//
//        public PlayerPos(final int x, final int z) {
//            this.x = x;
//            this.z = z;
//        }
//
//        public int getX() {
//            return this.x;
//        }
//
//        public int getZ() {
//            return this.z;
//        }
//
//        @Override
//        public String toString() {
//            return String.format("{ X: {}, Z:{} }" + this.getX(), this.getZ());
//        }
//    }

}