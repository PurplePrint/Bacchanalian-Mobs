package com.purplerupter.bacchanalianmobs.lords.ability;

import com.purplerupter.bacchanalianmobs.BacchanalianMobs;
import com.purplerupter.bacchanalianmobs.lords.ability.main.AbilityBase;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.SoundEvents;
import net.minecraft.util.EntityDamageSource;
import net.minecraft.util.SoundCategory;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import techguns.damagesystem.TGDamageSource;

import static com.purplerupter.bacchanalianmobs.Compat.notRangedWeapon;

public class AbilityBooster extends AbilityBase {

    public static final float BOOST_MULTIPLIER = 0.0916F; // bruh
    public static final float ADDITIONAL_BOOST = 0.42F; // As a standard player jump

    public byte blocksUpMelee;
    public byte blocksUpGuns;

    public AbilityBooster() {
        super(AbilityBooster.class);
    }

    public boolean applyAbility(EntityLiving mob, String targetPlayer) {
        if (!super.applyAbility(mob, targetPlayer)) {
            return false;
        }

        this.blocksUpMelee = this.abilityConfig.get("Boost up (Melee)").getAsByte();
        this.blocksUpGuns = this.abilityConfig.get("Boost up (Guns)").getAsByte();

        return true;
    }

    @Override
    public void onUpdate() {

    }

    @Override
    public void onAttackVictim(LivingAttackEvent event) {
        EntityPlayer attacker = (EntityPlayer) event.getSource().getTrueSource();
        if (attacker == null) return;
        if (attacker.world.isRemote) return;

        // For guns
        // TODO other gun mods integrations too
        if (BacchanalianMobs.techgunsIntegration && event.getSource() instanceof TGDamageSource) {
            if (notRangedWeapon.contains(
                    ((EntityDamageSource) event.getSource()).damageType
            )) {
//                return;
//                attacker.setVelocity(attacker.motionX, 0.42 + this.blocksUpMelee * 0.15, attacker.motionZ);
                attacker.setVelocity(attacker.motionX, ADDITIONAL_BOOST + this.blocksUpMelee * BOOST_MULTIPLIER, attacker.motionZ);
            } else {

//            attacker.motionY += this.blocksUpMelee;
                attacker.setVelocity(attacker.motionX, ADDITIONAL_BOOST + this.blocksUpGuns * BOOST_MULTIPLIER, attacker.motionZ);

            }
        }

        // For melee
        else {
//            attacker.motionY += this.blocksUpGuns;
            attacker.setVelocity(attacker.motionX, ADDITIONAL_BOOST + this.blocksUpMelee * BOOST_MULTIPLIER, attacker.motionZ);
        }

        attacker.velocityChanged = true;

        attacker.world.playSound(
                null, attacker.posX, attacker.posY, attacker.posZ,
                SoundEvents.ENTITY_FIREWORK_BLAST, SoundCategory.HOSTILE,
                1.0F, 1.0F
        );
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
