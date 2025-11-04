package com.purplerupter.bacchanalianmobs.aaalib.cache.etc;

import com.purplerupter.bacchanalianmobs.aaalib.cache.data.entity.CachedPlayerData;
import com.purplerupter.bacchanalianmobs.aaalib.cache.data.world.ChunkSnapshot;
import com.purplerupter.bacchanalianmobs.aaalib.event.WorldLoadEventHandler;
import net.minecraft.world.chunk.Chunk;

import javax.annotation.Nullable;

/**
 * Смысл существование этого класса - предоставить 'equals()' и 'hashCode()' для объектов Chunk,
 * а так же предоставить данные о близости чанка к любому игроку.
 */
public class ChunkStorage {
    private final Chunk chunk;
    @Nullable
    private final CachedPlayerData nearestPlayer;

    public ChunkStorage(final Chunk chunk, final CachedPlayerData nearestPlayer) {
        this.chunk = chunk;
        this.nearestPlayer = nearestPlayer;
    }

    public Chunk getChunk() {
        return this.chunk;
    }

    public EnumUrgentMode getUrgentMode() {
        if (this.nearestPlayer != null) {
            final int distanceToPlayer = Math.min(
                    Math.abs(this.getChunk().x) - (Math.abs(this.nearestPlayer.position.getX()) >> 4),
                    Math.abs(this.getChunk().z) - (Math.abs(this.nearestPlayer.position.getZ()) >> 4)
            );

            if (distanceToPlayer <= WorldLoadEventHandler.MIN_DISTANCE_TO_URGENT_CHUNK_UPDATE) {
                return EnumUrgentMode.FIRST;
            } else if (distanceToPlayer <= WorldLoadEventHandler.MIN_DISTANCE_TO_SECOND_URGENT_CHUNK_UPDATE) {
                return EnumUrgentMode.SECOND;
            } else if (distanceToPlayer <= WorldLoadEventHandler.MIN_DISTANCE_TO_THIRD_URGENT_CHUNK_UPDATE) {
                return EnumUrgentMode.THIRD;
            }
        }

        return EnumUrgentMode.NONE;
    }


    @Override
    public boolean equals(Object obj) {
        if (this.getChunk() == obj || this == obj)
            return true;
//        if (!(obj instanceof Chunk || obj instanceof ChunkStorage))
//            return false;

        if (obj instanceof Chunk) {
            return this.getChunk().x == ((Chunk) obj).x && this.getChunk().z == ((Chunk) obj).z;
        }

        if (obj instanceof ChunkStorage) {
            return this.getChunk().x == ((ChunkStorage) obj).getChunk().x && this.getChunk().z == ((ChunkStorage) obj).getChunk().z;
        }

        return false;
    }

    @Override
    public int hashCode() {
        return ChunkSnapshot.uniqueChunkNumber(this.chunk.x, this.chunk.z);
    }

    public enum EnumUrgentMode {
        NONE,
        FIRST,
        SECOND,
        THIRD
        ;
    }
}