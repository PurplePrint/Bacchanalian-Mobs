package com.purplerupter.bacchanalianmobs.content.loot;

import com.purplerupter.bacchanalianmobs.BacchanalianMobs;
import com.purplerupter.bacchanalianmobs.content.effects.EffectApogee;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.EntityDamageSource;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import techguns.damagesystem.TGDamageSource;

import java.util.Collection;

import static com.purplerupter.bacchanalianmobs.content.ItemsAll.LIVING_SHARD;
import static com.purplerupter.bacchanalianmobs.content.loot.LootConfigHandler.getLivingShardRuleForMob;
import static com.purplerupter.bacchanalianmobs.Compat.notRangedWeapon;
import static com.purplerupter.bacchanalianmobs.lords.LordsMain.getLordLevel;
import static com.purplerupter.bacchanalianmobs.lords.LordsMain.isLord;

public class LootDrop {
    @SubscribeEvent(priority = EventPriority.HIGH)
    public void onLivingDrops(LivingDropsEvent event) {

        if (event.getEntity().world.isRemote) {
            return;
        }

        if ( !(event.getEntity() instanceof EntityLiving) ) {
            return;
        }

        /**
         * Живой Осколок может выпасть только при убийстве моба игроком
         */
        if ( event.getSource() == null ||
                event.getSource().getTrueSource() == null ||
                !(event.getSource().getTrueSource() instanceof EntityPlayer) ) {

            return;
        }

        String entityID = EntityList.getKey(event.getEntity()).toString();
        LootRule shardRule = getLivingShardRuleForMob( (EntityLiving) event.getEntity(), entityID );

        if (shardRule == null) {
            return;
        }

        float chance = shardRule.chance;
        float stackSize = (int) ((Math.random() * (shardRule.stackSizeMax - shardRule.stackSizeMin)) + shardRule.stackSizeMin);

        if (BacchanalianMobs.techgunsIntegration) { // TODO other gun mods integrations too
            if (event.getSource() instanceof TGDamageSource) {
                final EntityDamageSource source = (EntityDamageSource) event.getSource();
                final String weaponName = source.damageType;
                if (!notRangedWeapon.contains(weaponName)) {
                    chance /= shardRule.multiplierForGuns;
                }
            }
        }

        final Collection<PotionEffect> killerEffects = ((EntityPlayer) event.getSource().getTrueSource()).getActivePotionEffects();
        for (final PotionEffect effect : killerEffects) {
            if (effect.getEffectName().equals(EffectApogee.name)) {
                chance /= shardRule.multiplierForApogee;
                break;
            }
        }

        if (isLord( (EntityLiving) event.getEntity() )) {
            chance /= shardRule.multiplierForLord;

            final byte lordLevel = getLordLevel( (EntityLiving) event.getEntity() );
            if (lordLevel > 1) {
                for (byte i = 1; i < lordLevel; i++) {
                    chance /= shardRule.multiplierForEachLordLevel;
                }
            }
        }

        boolean allowLoot = false;

        int stackSizeFinal;
        if (chance < 1F) {
            stackSize *= (1F / chance);
//            chance = 1F;
            allowLoot = true;
        } else {
            chance = (int) chance;
        }
        stackSizeFinal = (int) stackSize; // TODO округлить до ближайшего
        if (chance == 1) {
            allowLoot = true;
        }

        if (!allowLoot) {
            allowLoot = event.getEntity().world.rand.nextInt((int) chance) == 0;
        }
        if (allowLoot) {

            float posX;
            float posY;
            float posZ;
            if (event.getDrops().isEmpty()) {
                posX = (float) event.getEntity().posX;
                posY = (float) event.getEntity().posY;
                posZ = (float) event.getEntity().posZ;
            } else {
                posX = (float) event.getDrops().get(0).posX;
                posY = (float) event.getDrops().get(0).posY;
                posZ = (float) event.getDrops().get(0).posZ;
            }

            event.getDrops().add(new EntityItem(
                    event.getEntity().world,
                    posX, posY, posZ,
                    new ItemStack(
                            LIVING_SHARD,
                            stackSizeFinal
                    )
            ));

        }
    }
}
