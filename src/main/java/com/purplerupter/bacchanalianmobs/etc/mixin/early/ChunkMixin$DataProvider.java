package com.purplerupter.bacchanalianmobs.etc.mixin.early;

import com.purplerupter.bacchanalianmobs.aaalib.provider.world.ChunkDataProvider;
import com.purplerupter.bacchanalianmobs.aaalib.provider.world.EBSDataProvider;
import net.minecraft.world.chunk.Chunk;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(value = Chunk.class, priority = 2000)
public abstract class ChunkMixin$DataProvider implements ChunkDataProvider {
    private Chunk getChunkObj() {
        return ((Chunk) this.getObj());
    }

    private Object getObj() {
        return ((Object) this);
    }

    @Override
    public EBSDataProvider[] getBlockStorageArray_Actual() {
        return (EBSDataProvider[]) this.getChunkObj().getBlockStorageArray();
    }
}