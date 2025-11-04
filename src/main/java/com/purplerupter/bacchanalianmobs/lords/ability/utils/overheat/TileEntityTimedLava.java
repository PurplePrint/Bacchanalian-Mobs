package com.purplerupter.bacchanalianmobs.lords.ability.utils.overheat;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.play.server.SPacketUpdateTileEntity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ITickable;

//public class TileEntityTimedLava extends TileEntity {
public class TileEntityTimedLava extends TileEntity implements ITickable {

    public static final String registryName = "tile_" + BlockTimedLava.registryName;
    public static final String LAVA_LIFE_TIME_NBT_TAG = "LavaLifeTime";

    private int lifetime;

//    public TileEntityTimedLava(int lifetime) {
    public TileEntityTimedLava() {
        this.lifetime = BlockTimedLava.LAVA_LIFE_TIME;
    }

    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound compound) {
        compound.setInteger(LAVA_LIFE_TIME_NBT_TAG, lifetime);
        return super.writeToNBT(compound);
    }

    @Override
    public void readFromNBT(NBTTagCompound compound) {
        super.readFromNBT(compound);
        lifetime = compound.getInteger(LAVA_LIFE_TIME_NBT_TAG);
    }

    // Отправка данных клиенту при загрузке чанка
    @Override
    public NBTTagCompound getUpdateTag() {
        return writeToNBT(new NBTTagCompound());
    }

    @Override
    public void handleUpdateTag(NBTTagCompound tag) {
        readFromNBT(tag);
    }

    @Override
    public SPacketUpdateTileEntity getUpdatePacket() {
        return new SPacketUpdateTileEntity(pos, 1, getUpdateTag());
    }

    @Override
    public void onDataPacket(NetworkManager net, SPacketUpdateTileEntity pkt) {
        handleUpdateTag(pkt.getNbtCompound());
    }

    @Override
    public void update() {
        if (!world.isRemote && world.getTotalWorldTime() % 20 == 0) { // Только на сервере
            lifetime -= 20;

            if (lifetime <= 0) {
                world.setBlockToAir(pos);
            } else {
                markDirty();
                world.notifyBlockUpdate(pos, world.getBlockState(pos), world.getBlockState(pos), 2);
            }
        }
    }
}
