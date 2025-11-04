package com.purplerupter.bacchanalianmobs.etc.events;

import com.purplerupter.bacchanalianmobs.BacchanalianMobs;
import com.purplerupter.bacchanalianmobs.Compat;
import com.purplerupter.bacchanalianmobs.etc.CommonConfig;
import com.purplerupter.bacchanalianmobs.etc.utils.entity.ValidEntityClass;
import com.purplerupter.bacchanalianmobs.aaalib.util.reflection.ReflectionUtils;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.monster.EntityEnderman;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.SoundEvents;
import net.minecraft.network.play.server.SPacketSoundEffect;
import net.minecraft.util.SoundCategory;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import techguns.damagesystem.TGDamageSource;

public class EndermanHit {

//    public EndermanHit(@Nullable Set<String> additionalWeapon) {
//        Compat.initNotRangedWeapon(additionalWeapon);
//    }


    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void onLivingAttack(LivingAttackEvent event) {
        if (!BacchanalianMobs.techgunsIntegration) {
            // TODO other gun mods integrations too
            return;
        }

        if (event.getEntity().world.isRemote) return;
        if (event.getSource().getTrueSource() == null || event.getSource().getTrueSource().world.isRemote)
//        if (event.getSource().getTrueSource() == null && event.getSource().getTrueSource().world.isRemote)
            return;

        if (!(event.getSource() instanceof TGDamageSource)) {
            return;
        }

        if (!(event.getEntity() instanceof EntityLiving)) {
            return;
        }
        EntityLiving entityLiving = (EntityLiving) event.getEntity();

        ValidEntityClass.EndermanType endermanType = ValidEntityClass.isEntityAEnderman(entityLiving);
        boolean isEnderman = endermanType.isEnderman();
        if (!isEnderman) {
            return;
        }

        boolean dodge = CommonConfig.endermanBulletDodge;
        if (!dodge) {
            return;
        }
        int random = entityLiving.world.rand.nextInt(100) + 1;
        if (random > CommonConfig.chanceToDodge) {
            return;
        }

//        EntityDamageSource source = (EntityDamageSource) event.getSource();
        TGDamageSource source = (TGDamageSource) event.getSource();
        String weaponName = source.damageType;
        if (!isRangedAttack(weaponName)) {
            return;
        }

        event.setCanceled(true);

        EntityPlayer attackingPlayer = null;
        if (source.getTrueSource() instanceof EntityPlayer) {
            attackingPlayer = (EntityPlayer) source.getTrueSource();
        }

        for (int i = 0; i < 64; ++i) {
            if (teleportRandomlyForAnyEnderman(entityLiving, endermanType)) {

                // По умолчанию, звук воспроизводится у игрока громко вне зависимости от расстояния между ендерменом и игроком.
                // Поэтому нужно вручную отрегулировать звуки.
                if (attackingPlayer == null)
                    return;
                for (EntityPlayer player : entityLiving.world.playerEntities) {
                    if (!player.getName().equals(attackingPlayer.getName())) {
                        ((EntityPlayerMP) player).connection.sendPacket(
                                new SPacketSoundEffect(
                                        SoundEvents.ENTITY_ENDERMEN_TELEPORT,
                                        SoundCategory.HOSTILE,
                                        entityLiving.posX, entityLiving.posY, entityLiving.posZ,
                                        1.0F, 1.0F
                                )
                        );
                    }
                }

                break;
            }
        }
    }

    private static boolean isRangedAttack(String weaponName) {
        return !Compat.notRangedWeapon.contains(weaponName);
    }

    private static boolean teleportRandomlyForAnyEnderman(EntityLiving unknownEnderman, ValidEntityClass.EndermanType endermanType) {
        boolean teleportRandomly = false;
        boolean stop = false;
        while (!stop) {
            if (endermanType == ValidEntityClass.EndermanType.VANILLA) {
                teleportRandomly = ((EntityEnderman) unknownEnderman).teleportRandomly();
                break;
            }

            if (BacchanalianMobs.srParasitesIntegration) {
                if (endermanType == ValidEntityClass.EndermanType.SRP_ASSIM) {
//                    teleportRandomly = ((EntityInfEnderman) unknownEnderman).teleportRandomly;
                    teleportRandomly = invokePrivateEndermanMethod(unknownEnderman);
                    break;
                }
                if (endermanType == ValidEntityClass.EndermanType.SRP_FER) {
//                    teleportRandomly = ((EntityFerEnderman) unknownEnderman).teleportRandomly;
                    teleportRandomly = invokePrivateEndermanMethod(unknownEnderman);
                    break;
                }
            }

            if (BacchanalianMobs.mutantBeastsIntegration) {
                if (endermanType == ValidEntityClass.EndermanType.MUTANT_BEASTS) {
//                    teleportRandomly = ((MutantEndermanEntity) unknownEnderman).teleportRandomly;
                    teleportRandomly = invokePrivateEndermanMethod(unknownEnderman);
                    break;
                }
            }

            stop = true;
        }

        return teleportRandomly;
    }

    private static boolean invokePrivateEndermanMethod(EntityLiving unknownEnderman) {
        return ReflectionUtils.invokeBooleanMethod(unknownEnderman, "teleportRandomly");
    }

}