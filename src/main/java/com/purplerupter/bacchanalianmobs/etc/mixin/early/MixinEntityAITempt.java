package com.purplerupter.bacchanalianmobs.etc.mixin.early;

import com.purplerupter.bacchanalianmobs.aaalib.debug.Crash;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.ai.EntityAITempt;
import net.minecraft.pathfinding.PathNavigate;
import net.minecraft.pathfinding.PathNavigateGround;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(EntityAITempt.class)
public abstract class MixinEntityAITempt {

    @Shadow
    private EntityCreature temptedEntity;

    @Redirect(
            method = "<init>(Lnet/minecraft/entity/EntityCreature;DZLjava/util/Set;)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/entity/EntityCreature;func_70661_as()Lnet/minecraft/pathfinding/PathNavigate;" // getNavigator()
            ),
            remap = false
    )
    private PathNavigate redirectNavigator(EntityCreature entity) {
        /**
         * Как же я тебя обожаю, MOJANG. Спасибо нахуй огромное, хуесосы. Создали проблем на мою голову.
         *
         * Подменяет вызов 'EntityLiving#getNavigator()', возвращая нигде неиспользуемый новый объект-пустышку,
         * чтобы обойти блядское, хуеговнопидорское решение - выкинуть исключение, если навигатор не PathNavigateGround
         */
        return new PathNavigateGround(this.temptedEntity, this.temptedEntity.world);
    }
}