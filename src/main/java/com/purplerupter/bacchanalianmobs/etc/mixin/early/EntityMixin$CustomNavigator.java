package com.purplerupter.bacchanalianmobs.etc.mixin.early;

import com.purplerupter.bacchanalianmobs.innovationai.pathfinding.util.INavSerializerGetter;
import com.purplerupter.bacchanalianmobs.innovationai.pathfinding.util.INavigatorSerializer;
import net.minecraft.entity.Entity;
import net.minecraft.nbt.NBTTagCompound;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = Entity.class, priority = 2000)
public class EntityMixin$CustomNavigator {
    /**
     * Чтение сущности из NBT выполняется после того, как конструктор Entity-объекта будет завершён
     */
    @Inject(
            method = "func_70020_e", // Entity#readFromNBT()
            at = @At(
                    value = "FIELD",
                    // Использую рандомное поле, потому что не могу просто зацепиться за начало/конец метода -
                    // там блок 'try {}'
                    target = "field_70179_y", // motionZ
                    shift = At.Shift.AFTER
            )
            , remap = false
    )
    private void readNavigatorFromNBT(NBTTagCompound compound, CallbackInfo ci) {
        Object self = this;

        if (self instanceof INavSerializerGetter) {
            INavigatorSerializer serializer = ((INavSerializerGetter) self).getSerializer();

            if (serializer != null) {
                serializer.deserializeNBT(compound.getCompoundTag("NAVIGATOR")); // TODO change tag name
            }
        }
    }
}