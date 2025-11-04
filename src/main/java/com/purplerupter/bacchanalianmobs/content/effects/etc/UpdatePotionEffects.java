package com.purplerupter.bacchanalianmobs.content.effects.etc;

import com.purplerupter.bacchanalianmobs.content.EffectsAll;
import net.minecraft.init.SoundEvents;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.SoundCategory;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

import static com.purplerupter.bacchanalianmobs.dynamicdifficulty.DifficultyConfig.difficultyPointsMaximum;
import static com.purplerupter.bacchanalianmobs.dynamicdifficulty.utils.access.GetDifficultyPoints.getDifficultyPoints;

public class UpdatePotionEffects {
    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.player.world.isRemote)
            return;
        if (event.player.world.getTotalWorldTime() % 60 == 0) {

            if (getDifficultyPoints(event.player) >= difficultyPointsMaximum) {

                // TODO эта хуйня не работает

//                PotionEffect current = event.player.getActivePotionEffect(EffectsAll.effectApogee);
//                if (current != null && current.getDuration() > 10) {
//                    addEffect(event);
//                    return;
//                }

                addEffect(event);
//                event.player.world.playSound(null, event.player.posX, event.player.posY, event.player.posZ,
//                        SoundEvents.ENTITY_WITHER_SPAWN, SoundCategory.PLAYERS, 1.0F, 1.0F);

            }

        }
    }

    private static void addEffect(TickEvent.PlayerTickEvent event) {
        event.player.addPotionEffect(new PotionEffect(EffectsAll.effectApogee,
                1200,
                0,
                false, // TODO true или false?
                false
        ));
    }
}
