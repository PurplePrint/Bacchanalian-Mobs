package com.purplerupter.bacchanalianmobs.etc.mixin.early;

import com.purplerupter.bacchanalianmobs.aaalib.provider.world.WorldDataProvider;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(value = World.class, priority = 2000)
public class WorldMixin$DataProvider implements WorldDataProvider {

    private World getWorldObj() {
        if (this == null) {
            throw new NullPointerException(WorldMixin$DataProvider.class.getSimpleName() + " is null!");
        }
        if (!( getObj() instanceof World )) {
            throw new ClassCastException(getObj().getClass().getSimpleName() + " is not instance of " + World.class.getSimpleName() + "!");
        }
        return ((World) getObj());
    }

    private Object getObj() {
        return ((Object) this);
    }

    @Override
    public boolean collidesWithAnyBlock_Actual(final AxisAlignedBB bbox) {
        return getWorldObj().collidesWithAnyBlock(bbox);
    }
}