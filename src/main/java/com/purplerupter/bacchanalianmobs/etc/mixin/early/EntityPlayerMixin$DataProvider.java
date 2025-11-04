package com.purplerupter.bacchanalianmobs.etc.mixin.early;

import com.purplerupter.bacchanalianmobs.aaalib.provider.entity.EntityPlayerDataProvider;
import com.purplerupter.bacchanalianmobs.aaalib.util.nbt.PlayerTag;
import com.purplerupter.bacchanalianmobs.etc.mixinetc.GameStagesForEarlyMixin;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import org.spongepowered.asm.mixin.Mixin;

import java.util.Collection;
import java.util.function.Consumer;
import java.util.function.Function;

@Mixin(value = EntityPlayer.class, priority = 2000)
public class EntityPlayerMixin$DataProvider extends EntityLivingBaseMixin$DataProvider implements EntityPlayerDataProvider {

    private EntityPlayer getEntityObj() {
        if (this == null) {
            throw new NullPointerException(EntityPlayerMixin$DataProvider.class.getSimpleName() + " is null!");
        }
        if (!( getObj() instanceof EntityPlayer )) {
            throw new ClassCastException(getObj().getClass().getSimpleName() + " is not instance of " + EntityPlayer.class.getSimpleName() + "!");
        }
        return ((EntityPlayer) getObj());
    }

    private Object getObj() {
//        return ((Object) this);
        return this;
    }

    private EntityPlayer getPlayer() {
        return (EntityPlayer) getObj();
    }


    @Override
    public NBTTagCompound getPersistentNBT() {
        return PlayerTag.getPersistent(getEntityObj());
    }

    @Override
    public <T> T readFromPersistentNBT(final Function<NBTTagCompound, T> function) {
        return function.apply(this.getPersistentNBT());
    }

    @Override
    public boolean hasKeyInPersistentNBT(final Function<NBTTagCompound, Boolean> function) {
        return function.apply(this.getPersistentNBT());
    }

    @Override
    public void writePersistentNBT(final Consumer<NBTTagCompound> consumer) {
        consumer.accept(this.getPersistentNBT());
    }

    @Override
    public void updatePersistentData(final NBTTagCompound persistent) {
        return;
    }

    @Override
    public Collection<String> getGameStages() {
        try {
//            return GameStageHelper.getPlayerData(getPlayer()).getStages();
            return GameStagesForEarlyMixin.getPlayerStages(getPlayer());

        } catch (Exception e) {
            return null;
        }
    }

    @Deprecated
    @Override
    public void writeEntityNBT(final Consumer<NBTTagCompound> consumer) {
        // При работе с сущностями игроков, нужно записывать данные в persistent хранилище
        return;
    }
}