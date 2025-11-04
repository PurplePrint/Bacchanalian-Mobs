package com.purplerupter.bacchanalianmobs.features.spider.web.etc.content;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.play.server.SPacketUpdateTileEntity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ITickable;

public class TileEntityTimedWeb extends TileEntity implements ITickable {

    public static final String registryName = "tile_" + BlockTimedWeb.registryName;
    public static final String WEB_LIFE_TIME_NBT_TAG = "LavaLifeTime";

    public int lifeTime;

    public TileEntityTimedWeb() {
//        this.lifetime = lifetime;
        this.lifeTime = BlockTimedWeb.DEFAULT_LIFE_TIME;
    }

    public void setLifeTime(int lifeTime) {
        this.lifeTime = lifeTime;
    }

    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound compound) {
        compound.setInteger(WEB_LIFE_TIME_NBT_TAG, lifeTime);
        return super.writeToNBT(compound);
    }

    @Override
    public void readFromNBT(NBTTagCompound compound) {
        super.readFromNBT(compound);
        lifeTime = compound.getInteger(WEB_LIFE_TIME_NBT_TAG);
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
        if (!world.isRemote && world.getTotalWorldTime() % 20 == 0) {
            lifeTime -= 20;

            if (lifeTime <= 0) {
                world.setBlockToAir(pos);
            } else {
                markDirty();
                world.notifyBlockUpdate(pos, world.getBlockState(pos), world.getBlockState(pos), 2);
            }
        }
    }
}
