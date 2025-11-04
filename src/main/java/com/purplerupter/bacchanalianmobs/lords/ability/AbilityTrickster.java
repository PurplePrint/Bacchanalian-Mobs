package com.purplerupter.bacchanalianmobs.lords.ability;

import com.purplerupter.bacchanalianmobs.BacchanalianMobs;
import com.purplerupter.bacchanalianmobs.lords.ability.main.AbilityBase;
import com.purplerupter.bacchanalianmobs.lords.ability.utils.AnotherMobTeleportEvent;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.SoundEvents;
import net.minecraft.network.play.server.SPacketSoundEffect;
import net.minecraft.util.EntityDamageSource;
import net.minecraft.util.SoundCategory;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import techguns.damagesystem.TGDamageSource;

import static com.purplerupter.bacchanalianmobs.Compat.notRangedWeapon;

public class AbilityTrickster extends AbilityBase {

    public byte chanceToDodge;

    public AbilityTrickster() {
        super(AbilityTrickster.class);
    }

    public boolean applyAbility(EntityLiving mob, String targetPlayer) {
        if (!super.applyAbility(mob, targetPlayer)) {
            return false;
        }

        this.chanceToDodge = this.abilityConfig.get("Chance to dodge").getAsByte();

        return true;
    }

    @Override
    public void onUpdate() {

    }

    @Override
    public void onAttackVictim(LivingAttackEvent event) {
        // TODO other gun mods integrations too
        if (BacchanalianMobs.techgunsIntegration && event.getSource() instanceof TGDamageSource && event.getEntity() instanceof EntityLiving) {
            if ( ((EntityLiving) event.getEntity()).getRNG().nextInt(100) >= this.chanceToDodge ) {
                return;
            }
            if (notRangedWeapon.contains( ((EntityDamageSource) event.getSource()).damageType )) {
                return;
            }

            event.setCanceled(true);

            EntityLiving victim = (EntityLiving) event.getEntity();
            EntityPlayer attackingPlayer = (EntityPlayer) event.getSource().getTrueSource();

            for (int i = 0; i < 64; ++i) {
                if (teleportRandomly(victim)) {

                    // По умолчанию, звук воспроизводится у игрока громко вне зависимости от расстояния между ендерменом и игроком.
                    // Поэтому нужно вручную отрегулировать звуки.
                    if (attackingPlayer == null)
                        return;
                    for (EntityPlayer player : victim.world.playerEntities) {
                        if (!player.getName().equals(attackingPlayer.getName())) {
                            ((EntityPlayerMP) player).connection.sendPacket(
                                    new SPacketSoundEffect(
                                            SoundEvents.ENTITY_ENDERMEN_TELEPORT,
                                            SoundCategory.HOSTILE,
                                            victim.posX, victim.posY, victim.posZ,
                                            1.0F, 1.0F
                                    )
                            );
                        }
                    }

                    break;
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

    @Override
    public void onDeath(LivingDeathEvent event) {

    }

    @Override
    public void onProjectileHit(LivingHurtEvent event) {

    }

    private static boolean teleportRandomly(EntityLiving mob) {
        double d0 = mob.posX + (mob.getRNG().nextDouble() - 0.5D) * 64.0D;
        double d1 = mob.posY + (double)(mob.getRNG().nextInt(64) - 32);
        double d2 = mob.posZ + (mob.getRNG().nextDouble() - 0.5D) * 64.0D;
        return teleportTo(mob, d0, d1, d2);
    }

    private static boolean teleportTo(EntityLiving mob, double x, double y, double z) {
        AnotherMobTeleportEvent event = new AnotherMobTeleportEvent(mob, x, y, z, 0);
        if (net.minecraftforge.common.MinecraftForge.EVENT_BUS.post(event)) return false;
        boolean flag = mob.attemptTeleport(event.getTargetX(), event.getTargetY(), event.getTargetZ());

        if (flag) {
            mob.world.playSound((EntityPlayer)null, mob.prevPosX, mob.prevPosY, mob.prevPosZ, SoundEvents.ENTITY_ENDERMEN_TELEPORT, mob.getSoundCategory(), 1.0F, 1.0F);
            mob.playSound(SoundEvents.ENTITY_ENDERMEN_TELEPORT, 1.0F, 1.0F);
        }

        return flag;
    }
}
