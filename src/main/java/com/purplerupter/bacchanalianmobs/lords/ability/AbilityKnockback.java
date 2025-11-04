package com.purplerupter.bacchanalianmobs.lords.ability;

import com.purplerupter.bacchanalianmobs.BacchanalianMobs;
import com.purplerupter.bacchanalianmobs.lords.ability.main.AbilityBase;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.EntityDamageSource;
import net.minecraft.util.math.Vec3d;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import techguns.damagesystem.TGDamageSource;

import static com.purplerupter.bacchanalianmobs.Compat.notRangedWeapon;

public class AbilityKnockback extends AbilityBase {

    public float strengthMelee;
    public float strengthGuns;

    public AbilityKnockback() {
        super(AbilityKnockback.class);
    }

    @Override
    public boolean applyAbility(EntityLiving mob, String targetPlayer) {
        if (!(super.applyAbility(mob, targetPlayer))) {
            return false;
        }

        this.strengthMelee = this.abilityConfig.get("Strength for melee").getAsFloat();
        this.strengthGuns = this.abilityConfig.get("Strength for guns").getAsFloat();

        return true;
    }

    public void onUpdate() {

    }

    @Override
    public void onAttackVictim(LivingAttackEvent event) {
        float knockback = Float.MIN_VALUE;

        // For guns
        // TODO other gun mods integrations too
        if (BacchanalianMobs.techgunsIntegration && event.getSource() instanceof TGDamageSource) {
            final EntityDamageSource source = (EntityDamageSource) event.getSource();
            final String weaponName = source.damageType;
            if (notRangedWeapon.contains(weaponName)) {
                knockback = this.strengthMelee;
            } else {
                knockback = this.strengthGuns;
            }
        }

        // For melee
        if (knockback == Float.MIN_VALUE) {
            knockback = this.strengthMelee;
        }

        EntityPlayer attacker = (EntityPlayer) event.getSource().getTrueSource();
        Vec3d lookVec = attacker.getLookVec();
        attacker.motionX -= lookVec.x * knockback;
        attacker.motionZ -= lookVec.z * knockback;
    }

    @Override
    public void onAttackAttacker(LivingAttackEvent event) {

    }

    @Override
    public void onHurtVictim(LivingHurtEvent event) {

    }

    @Override
    public void onHurtAttacker(LivingHurtEvent event) {

    }

    @Override
    public void onDeath(LivingDeathEvent event) {

    }

    @Override
    public void onProjectileHit(LivingHurtEvent event) {

    }
}
