package com.purplerupter.bacchanalianmobs.etc.mixin.early;

import com.purplerupter.bacchanalianmobs.aaalib.provider.world.EBSDataProvider;
import net.minecraft.block.state.IBlockState;
import net.minecraft.world.chunk.BlockStateContainer;
import net.minecraft.world.chunk.storage.ExtendedBlockStorage;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(value = ExtendedBlockStorage.class, priority = 2000)
public class EBSMixin$DataProvider implements EBSDataProvider {
    private ExtendedBlockStorage getEBSObj() {
        return ((ExtendedBlockStorage) this.getObj());
    }

    private Object getObj() {
        return ((Object) this);
    }

    @Override
    public BlockStateContainer getData_Actual() {
        return this.getEBSObj().getData();
    }

    @Override
    public IBlockState get_Actual(int x, int y, int z) {
        return this.getEBSObj().get(x, y, z);
    }
}