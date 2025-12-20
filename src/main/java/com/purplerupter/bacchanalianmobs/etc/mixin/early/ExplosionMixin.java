package com.purplerupter.bacchanalianmobs.etc.mixin.early;

import com.purplerupter.bacchanalianmobs.lords.ability.utils.sapper.ICustomExplosion;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.monster.IMob;
import net.minecraft.util.DamageSource;
import net.minecraft.world.Explosion;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(Explosion.class)
public class ExplosionMixin implements ICustomExplosion {

    @Unique
    private Class<? extends EntityLiving> nonDestructive$sapperClass;
    @Unique
    private boolean nonDestructive$noDamageToMonsters = false;

    @Override
    public void setSapperClass(Class<? extends EntityLiving> clazz) {
        this.nonDestructive$sapperClass = clazz;
    }

    @Override
    public Class<? extends EntityLiving> getSapperClass() {
        return this.nonDestructive$sapperClass;
    }

    @Override
    public void setNoDamageToMonsters(boolean flag) {
        this.nonDestructive$noDamageToMonsters = flag;
    }

    @Override
    public boolean isNoDamageToMonsters() {
        return this.nonDestructive$noDamageToMonsters;
    }


    @Redirect(
            method = "func_77278_a", // doExplosionA
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/entity/Entity;func_70097_a(Lnet/minecraft/util/DamageSource;F)Z"
            )
    )
    private boolean onAttackEntityFrom(Entity entity, DamageSource source, float amount) {
        if (skipDamageFor(entity)) {
            return false;
        } else {
            return entity.attackEntityFrom(source, amount);
        }
    }

    private boolean skipDamageFor(Entity entity) {
        if (this.isNoDamageToMonsters() && (entity instanceof IMob)) { // TODO другие классы монстров
            return true;
        }
        if (this.getSapperClass() != null && this.getSapperClass().isAssignableFrom(entity.getClass())) {
            return true;
        }
        return false;
    }
}