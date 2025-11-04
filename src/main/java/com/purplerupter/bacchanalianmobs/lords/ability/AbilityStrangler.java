package com.purplerupter.bacchanalianmobs.lords.ability;

import com.purplerupter.bacchanalianmobs.BacchanalianMobs;
import com.purplerupter.bacchanalianmobs.etc.utils.object.EntityKey;
import com.purplerupter.bacchanalianmobs.lords.ability.main.AbilityBase;
import com.purplerupter.bacchanalianmobs.lords.network.AirPacket;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EntityDamageSource;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import techguns.damagesystem.TGDamageSource;

import static com.purplerupter.bacchanalianmobs.BacchanalianMobs.NETWORK;
import static com.purplerupter.bacchanalianmobs.Compat.notRangedWeapon;
import static com.purplerupter.bacchanalianmobs.lords.ability.main.data.AbilityDynamicData.getAirFromPlayerNBT;
import static com.purplerupter.bacchanalianmobs.lords.ability.main.data.AbilityDynamicData.writeAirToPlayerNBT;
import static com.purplerupter.bacchanalianmobs.lords.ability.utils.AbilityExecutionUtils.*;

public class AbilityStrangler extends AbilityBase {

    private EntityLiving entity;
//    private EntityKey key; // already did in the AbilityBase

    private int airLossRate;

    private boolean start = false;
    private int lastAir = Integer.MIN_VALUE;
    private static final int startAirAmount = 300;
    private EntityPlayer target;

    public AbilityStrangler() {
        super(AbilityStrangler.class);
    }

    public boolean applyAbility(EntityLiving mob, String targetPlayer) {
        if (!super.applyAbility(mob, targetPlayer)) {
            return false;
        }

        this.airLossRate = this.abilityConfig.get("Air loss rate").getAsInt();

        this.entity = mob;
        this.key = EntityKey.getKey(mob);

        return true;
    }

    public void onUpdate() {

        if (!hasTarget(this.entity)) {
            return;
        }

        if (mobSeeTheirTarget(this.entity)) {
            this.start = true;
            this.target = (EntityPlayer) this.entity.getAttackTarget();
        }

        if (this.start) {
            if (this.entity.world.getTotalWorldTime() % 20 == 0) {
                if (hasTheSameTarget(this.entity, this.target)) {

                    if (this.lastAir == Integer.MIN_VALUE) {
                        this.lastAir = getAirFromPlayerNBT(
                                (EntityPlayerMP) this.target,
                                startAirAmount
                        );
                    }

                    if (this.lastAir < 0) {
                        this.target.attackEntityFrom(DamageSource.DROWN, 2.0F);
                    } else {
                        this.lastAir -= this.airLossRate;
                    }

                    writeAirToPlayerNBT((EntityPlayerMP) this.target, this.lastAir);
                    NETWORK.sendTo(new AirPacket(this.lastAir), (EntityPlayerMP) this.target);

                } else {

                    if (!hasTarget(this.entity)) {
                        return;
                    }

                    EntityPlayer oldTarget = this.target;
                    this.target = (EntityPlayer) this.entity.getAttackTarget();

                    this.lastAir = startAirAmount;
                    writeAirToPlayerNBT((EntityPlayerMP) oldTarget, this.lastAir);
                    NETWORK.sendTo(new AirPacket(startAirAmount), (EntityPlayerMP) oldTarget);
                }
            }
        }

    }

    public void onAttackVictim(LivingAttackEvent event) {
        if (this.key.equals(
                EntityKey.getKey(event.getEntity())
        )) {

            if (event.getSource().getTrueSource() != null
                    && event.getSource().getTrueSource() instanceof EntityPlayer) {
                // TODO other gun mods integrations too
                if (BacchanalianMobs.techgunsIntegration && event.getSource() instanceof TGDamageSource) {
                    if (!notRangedWeapon.contains(
                            ((EntityDamageSource) event.getSource()).damageType)) {
                        return;
                    }
                }
                if (this.target != null) {

                    if (this.target.getName().equals(
                            ((EntityPlayer) event.getSource().getTrueSource()).getName()
                    )) {

                        this.lastAir = startAirAmount;
                        writeAirToPlayerNBT((EntityPlayerMP) this.target, this.lastAir);
                        NETWORK.sendTo(new AirPacket(startAirAmount), (EntityPlayerMP) this.target);

                    }

                }
            }

        }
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

    public void onDeath(LivingDeathEvent event) {

        // Смерть игрока
        if (event.getEntity() instanceof EntityPlayer) {
            if (this.target != null) {
                if ( ((EntityPlayer) event.getEntity()).getName().equals(
                        this.target.getName()
                )) {
                    this.lastAir = startAirAmount;
                }
            }
            writeAirToPlayerNBT( ((EntityPlayerMP) event.getEntity()), startAirAmount );
            NETWORK.sendTo(new AirPacket(startAirAmount), (EntityPlayerMP) event.getEntity());
            return;
        }

        // Смерть лорда-амфибии
        if (this.key.equals( EntityKey.getKey(event.getEntity()) )) {
            if (this.target != null) {

                this.lastAir = startAirAmount;
                writeAirToPlayerNBT((EntityPlayerMP) this.target, this.lastAir);
                NETWORK.sendTo(new AirPacket(startAirAmount), (EntityPlayerMP) this.target);

            }
        }
    }

    @Override
    public void onProjectileHit(LivingHurtEvent event) {

    }
}
