package com.purplerupter.bacchanalianmobs.etc.mixin.early;

import com.purplerupter.bacchanalianmobs.BMobsConstants;
import com.purplerupter.bacchanalianmobs.aaalib.cache.data.entity.CachedEntityData;
import com.purplerupter.bacchanalianmobs.aaalib.identifier.TimeBasedUniqueKey;
import com.purplerupter.bacchanalianmobs.aaalib.provider.entity.EntityDataProvider;
import com.purplerupter.bacchanalianmobs.aaalib.debug.Crash;
import com.purplerupter.bacchanalianmobs.aaalib.provider.world.WorldDataProvider;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.function.Function;

@Mixin(value = Entity.class, priority = 2000)
public class EntityMixin$DataProvider implements EntityDataProvider {

    private long tbuk;

    @Inject(method = "<init>", at = @At("RETURN"), remap = false)
    private void onConstruct(CallbackInfo ci) {
        this.tbuk = TimeBasedUniqueKey.generate();
    }

    private Entity getEntityObj() {
        if (this == null) {
            throw new NullPointerException(EntityMixin$DataProvider.class.getSimpleName() + " is null!");
        }
        if (!( getObj() instanceof Entity )) {
            throw new ClassCastException(getObj().getClass().getSimpleName() + " is not instance of " + Entity.class.getSimpleName() + "!");
        }
        return ((Entity) getObj());
    }

    private Object getObj() {
        return ((Object) this);
    }


    @Override
    public boolean isCache() {
        return false;
    }

    @Override
    public String getCustomName() {
        return getEntityObj().getName();
    }

    @Override
    public String getRegistryName() {
        final Entity entity = getEntityObj();
        if (entity instanceof EntityPlayer) {
            return BMobsConstants.PLAYER_REGISTRY_NAME;
        } else {
//            return EntityList.getKey(entity).toString();
            final ResourceLocation registry = EntityList.getKey(entity);
            return registry != null ? registry.toString() : BMobsConstants.UNKNOWN_ID;
        }
    }

    @Override
    public Class<? extends Entity> getEntityClass() {
        return getEntityObj().getClass();
    }

    @Override
    public int getEntityID() {
        return getEntityObj().getEntityId();
    }

    @Override
    public UUID getUUID() {
        return getEntityObj().getUniqueID();
    }

    @Override
    public NBTTagCompound getEntityData_Actual() {
        return getEntityObj().getEntityData();
    }

    @Override
    public <T> T readFromEntityNBT(final Function<NBTTagCompound, T> function) {
        return function.apply(this.getEntityData_Actual());
    }

    @Override
    public void writeEntityNBT(Consumer<NBTTagCompound> consumer) {

    }

    @Override
    public void updateEntityData(final NBTTagCompound newEntityData) {
        System.err.println("Calling 'updateEntityData' method on an '" + Entity.class.getSimpleName() + "' object is invalid behavior");
        Crash.crashGame();
        return;
    }

    @Override
    public World getWorld_Actual() {
        return getEntityObj().getEntityWorld();
    }

    @Override
    public WorldDataProvider getWorldDataProvider() {
        return WorldDataProvider.getProvider(this.getWorld_Actual());
    }

    @Override
    public int getDimensionID() {
        return getEntityObj().dimension;
    }

    @Override
    public double getPosXExact() {
        return getEntityObj().posX;
    }

    @Override
    public double getPosYExact() {
        return getEntityObj().posY;
    }

    @Override
    public double getPosZExact() {
        return getEntityObj().posZ;
    }

    @Override
    public boolean positionChanged(final @Nonnull Entity originalEntity) {
        System.err.println("Calling 'positionChanged' method on an '" + Entity.class.getSimpleName() + "' object is invalid behavior");
        Crash.crashGame();
        return false;
    }

    @Override
    public AxisAlignedBB getHitBox() {
        return getEntityObj().getEntityBoundingBox();
    }

    @Override
    public float getHeight() {
        return getEntityObj().height;
    }

    @Override
    public float getWidth() {
        return getEntityObj().width;
    }

    @Override
    public float getEyeHeight_Actual() {
        return getEntityObj().getEyeHeight();
    }

    @Override
    public float getStepHeight() {
        return getEntityObj().stepHeight;
    }

    @Override
    public int getMaxFallHeight() {
        return getEntityObj().getMaxFallHeight();
    }

    @Nullable
    @Override
    public CachedEntityData[] getParts_Actual() {
        return CachedEntityData.from(getEntityObj().getParts());
    }

    @Override
    public boolean isOutsideBorder_Actual() {
        return getEntityObj().isOutsideBorder();
    }

    @Override
    public long getTBUK() {
        return this.tbuk;
    }

    @Override
    public boolean isInWater() {
        return getEntityObj().isInWater();
    }

    @Override
    public boolean onGround() {
        return getEntityObj().onGround;
    }
}