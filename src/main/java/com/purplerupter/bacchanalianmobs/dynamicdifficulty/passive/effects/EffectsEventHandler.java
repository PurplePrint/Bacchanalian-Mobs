package com.purplerupter.bacchanalianmobs.dynamicdifficulty.passive.effects;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.potion.Potion;
import net.minecraftforge.event.entity.living.PotionEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import static com.purplerupter.bacchanalianmobs.etc.utils.srp.GetEvolutionPhase.getCurrentPhase;

public class EffectsEventHandler {
    @SubscribeEvent
    public void onPotionApplicable(PotionEvent.PotionApplicableEvent event) {
        if (event.getEntityLiving() == null || event.getEntityLiving().getEntityWorld().isRemote) {
            return;
        }
        if (!(event.getEntityLiving() instanceof EntityPlayer)) {
            return;
        }
//        if (event.getPotionEffect() == null || event.getPotionEffect().getPotion() == null) {
//            return;
//        }

        final EntityPlayer player = (EntityPlayer) event.getEntityLiving();
        final long timeStamp = player.world.getTotalWorldTime();

        final String effectId = Potion.REGISTRY.getNameForObject(event.getPotionEffect().getPotion()).toString();
        final short level = (short) (event.getPotionEffect().getAmplifier() + 1);
        final int duration = event.getPotionEffect().getDuration();

        final short dimensionId = (short) player.dimension;
        final String biomeId = player.world.getBiome(player.getPosition()).getRegistryName().toString();
        final byte currentPhase = getCurrentPhase(player);

        updateEffectData(player, effectId, level, duration, timeStamp, dimensionId, biomeId, currentPhase);
    }

    private void updateEffectData(
            final EntityPlayer player, final String effectId, final short level, final int duration, final long timeStamp,
            final short dimensionId, final String biomeId, final byte currentPhase
    ) {
        final NBTTagList effectList = EffectsDifficulty.getEffectList(player);

        boolean effectFound = false;

        for (int i = 0; i < effectList.tagCount(); i++) {
            final NBTTagCompound effectCompound = effectList.getCompoundTagAt(i);

            if (effectCompound.getString(EffectsDifficulty.EFFECT_ID).equals(effectId)
                    && effectCompound.getShort(EffectsDifficulty.LEVEL) == level
            ) {
                // Если тот же самый эффект с тем же самым уровнем был добавлен ранее - обновить его запись вместо того чтобы создавать новую

//                long previousTimeStamp = effectCompound.getLong(EffectsDifficulty.TIME_STAMP);
//                int previousDuration = effectCompound.getInteger(EffectsDifficulty.DURATION);
//
//                if (previousTimeStamp + previousDuration >= timeStamp) {
//                    // Если на текущий момент времени, действие этого эффекта ещё не закончилось
//                    int remainingDuration = (int) (previousTimeStamp + previousDuration - timeStamp);
//                    effectCompound.setInteger(EffectsDifficulty.DURATION, duration + remainingDuration);
//                } else {
//                    effectCompound.setInteger(EffectsDifficulty.DURATION, duration);
//                }
                effectCompound.setInteger(EffectsDifficulty.DURATION, duration);

//                effectCompound.setLong(EffectsDifficulty.TIME_STAMP, timeStamp); // redundant
                effectFound = true;
                break;
            }
        }

        if (!effectFound) {
            NBTTagCompound newEffectCompound = new NBTTagCompound();
            // TODO нужно ли записывать эти данные?
//            newEffectCompound.setShort(EffectsDifficulty.DIMENSION_ID, dimensionId);
//            newEffectCompound.setString(EffectsDifficulty.BIOME_ID, biomeId);
            newEffectCompound.setString(EffectsDifficulty.EFFECT_ID, effectId);
            newEffectCompound.setShort(EffectsDifficulty.LEVEL, level);
            newEffectCompound.setInteger(EffectsDifficulty.DURATION, duration);
//            newEffectCompound.setLong(EffectsDifficulty.TIME_STAMP, timeStamp); // redundant

            effectList.appendTag(newEffectCompound);
        }

//        playerData.setTag(EFFECTS_NBT_TAG, effectList);
        EffectsDifficulty.updateEffectList(player, effectList);
    }
}