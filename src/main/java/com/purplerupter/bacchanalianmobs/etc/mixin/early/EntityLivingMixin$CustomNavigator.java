package com.purplerupter.bacchanalianmobs.etc.mixin.early;

import com.purplerupter.bacchanalianmobs.aaalib.provider.entity.EntityLivingDataProvider;
import com.purplerupter.bacchanalianmobs.aaalib.provider.world.WorldDataProvider;
import com.purplerupter.bacchanalianmobs.innovationai.pathfinding.prototype.PrototypeNavigator;
import com.purplerupter.bacchanalianmobs.innovationai.pathfinding.util.IAdvancedNavigator;
import com.purplerupter.bacchanalianmobs.innovationai.pathfinding.util.INavigatorSerializer;
import com.purplerupter.bacchanalianmobs.innovationai.pathfinding.util.INavSerializerGetter;
import com.purplerupter.bacchanalianmobs.innovationai.pathfinding.util.NavigatorSerializerImpl;
import net.minecraft.entity.EntityLiving;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.pathfinding.PathNavigate;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

@Mixin(value = EntityLiving.class, priority = 2000)
public abstract class EntityLivingMixin$CustomNavigator implements INavSerializerGetter {
    /*
    PathNavigate создаётся после того, как моб десериализуется из NBT, и в другом методе.
    Выход из этой ситуации - хранить сериализуемые данные навигатора в отдельном объекте,
    который будет сохранять данные в промежутке между этими двумя методами.
     */
    @Nonnull
    @Unique
    private INavigatorSerializer navigatorSerializer;

    @Nullable // null если Bacchanalian Mobs не выдаёт мобу продвинутый навигатор
    private IAdvancedNavigator advNavigator;

    @Inject(
            method = "<init>",
            at = @At(
                    // Цепляюсь к рандомному коду до инициализации навигатора.
                    value = "FIELD",
                    target = "field_70714_bg", // EntityLiving#tasks
                    shift = At.Shift.AFTER
            ),
            remap = false
    )
    private void onConstruct(CallbackInfo ci) {
        this.navigatorSerializer = new NavigatorSerializerImpl();
    }

    @Shadow
    private PathNavigate navigator; // Entity#navigator

    /**
     * Этот код выполняется в конструкторе.
     * Десериализация сущности из NBT будет выполнена позже.
     */
    @Inject(
            method = "func_175447_b", // EntityLiving#createNavigator()
            at = @At("RETURN"),
            cancellable = true,
            remap = false
    )
    protected void replaceDefaultNavigator(
            World worldIn,
            CallbackInfoReturnable<PathNavigate> cir
    ) {
        EntityLiving entity = ((EntityLiving) ((Object) this));
        if (entity == null)
            return;

        if (cir == null)
            return;

        PathNavigate navigator = cir.getReturnValue();

        if (navigator == null) {
            // TODO убрать или оставить отладку?
            System.err.println(
                    "[Bacchanalian Mobs " + this.getClass().getSimpleName() + " mixin] The default "
                            + PathNavigate.class.getSimpleName() + " for this entity " + entity
                            + " is null! This is unexpected"
            );
            return;
        }

        // Не нужно создавать кастомный навигатор, если он уже создан.
        // В таком случае, ситуация - это переход между измерениями. Нужно обновить данные в навигаторе
        if (navigator instanceof IAdvancedNavigator) {
            ((IAdvancedNavigator) navigator).onDimensionChange(entity.world);
            this.navigatorSerializer.setNavigator((IAdvancedNavigator) navigator);

        } else {
            PrototypeNavigator newNavigator = new PrototypeNavigator(
                    EntityLivingDataProvider.getProvider(entity),
                    WorldDataProvider.getProvider(entity.world),
                    navigator.getClass()
            );

            this.navigatorSerializer.setNavigator(newNavigator);

            // Заменяю навигатор
            cir.setReturnValue(newNavigator);
        }
    }

    @Inject(
            method = "<init>(Lnet/minecraft/world/World;)V",
            at = @At(
                    value = "FIELD",
                    target = "field_70699_by", // EntityLiving#navigator
                    shift = At.Shift.AFTER
            ),
            remap = false
    )
    private void afterNavigatorInit(World worldIn, CallbackInfo ci) {
        // Этот код выполнится сразу после:
        // this.navigator = this.createNavigator(worldIn);
        if (this.navigator instanceof IAdvancedNavigator) {
            this.advNavigator = (IAdvancedNavigator) this.navigator;
        }
    }

    @Override
    public INavigatorSerializer getSerializer() {
        return this.navigatorSerializer;
    }

    /*
    Невозможно использовать 'readFromNBT()' здесь, поскольку EntityLiving не переопределяет этот метод.
    Нужен отдельный миксин в Entity.class
     */

    // Метод 'writeEntityToNBT()' переопределён в EntityLiving - могу использовать здесь.
    @Inject(
            method = "func_70014_b", // Entity#writeEntityToNBT()
            at = @At("RETURN")
    )
    private void afterLivingWrite(NBTTagCompound compound, CallbackInfo ci) {
        // Читаем данные непосредственно из навигатора -
        // на этапе сохранения, инициализация моба уже завершена, и навигатор уже готов.
        if (this.advNavigator != null) { // TODO change tag name
            compound.setTag("NAVIGATOR", this.advNavigator.serializeNBT());
        }
    }
}