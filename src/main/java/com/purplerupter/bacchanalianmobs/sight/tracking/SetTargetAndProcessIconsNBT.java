package com.purplerupter.bacchanalianmobs.sight.tracking;

import com.purplerupter.bacchanalianmobs.sight.main.EnumXRayMode;
import com.purplerupter.bacchanalianmobs.sight.main.SightTags;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;

import static com.purplerupter.bacchanalianmobs.aaalib.util.nbt.PlayerTag.getPersistent;
import static com.purplerupter.bacchanalianmobs.sight.tracking.TrackXRayAttackers.checkAttackersForPlayer;

public class SetTargetAndProcessIconsNBT {
    // for 'exact' mode
    public static void setTargetAndProcessNBT(EntityLiving attacker, EntityPlayer target, EnumXRayMode mode) {
        setTargetAndProcessNBT(attacker, target, target, mode);
    }

    // for 'cached' mode
    public static void setTargetAndProcessNBT(EntityLiving attacker, EntityPlayer playerToAttack, EntityPlayer playerToHUD, EnumXRayMode mode) {
        setTargetAndProcessNBT(attacker, playerToAttack, playerToHUD, mode, false);
    }

    public static void setTargetAndProcessNBT(EntityLiving attacker, EntityPlayer playerToAttack, EntityPlayer playerToHUD, EnumXRayMode mode, boolean resetMode) {
        if (!resetMode) {
            attacker.setAttackTarget(playerToAttack);
        }

        NBTTagCompound persistentData = getPersistent(playerToHUD);

        if (mode == EnumXRayMode.EXACT) {
            NBTTagCompound attackersExact = SightTags.getExactAttackersList(persistentData);
            if (playerToAttack != null) {
                attackersExact.setBoolean(
//                        String.valueOf(attacker.getEntityId()),
                        attacker.getUniqueID().toString(),
                        true
                );

            } else {
                // Цель моба сброшена, моб больше не является угрозой для игрока
                attackersExact.removeTag(
//                        String.valueOf(attacker.getEntityId())
                        attacker.getUniqueID().toString()
                );
            }
            checkAttackersForPlayer(playerToHUD, mode);

        } else if (mode == EnumXRayMode.CACHED) {
            NBTTagCompound attackersCached = SightTags.getCachedAttackersList(persistentData);
            if (playerToAttack != null) {
                attackersCached.setBoolean(
//                        String.valueOf(attacker.getEntityId()),
                        attacker.getUniqueID().toString(),
                        true
                );

            } else {
                // Цель моба сброшена, моб больше не является угрозой для игрока
                attackersCached.removeTag(
//                        String.valueOf(attacker.getEntityId())
                        attacker.getUniqueID().toString()
                );
            }
            checkAttackersForPlayer(playerToHUD, mode);
        }
    }
}
