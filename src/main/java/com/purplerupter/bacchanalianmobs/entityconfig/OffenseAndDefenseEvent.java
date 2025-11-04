package com.purplerupter.bacchanalianmobs.entityconfig;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import javax.annotation.Nullable;

public class OffenseAndDefenseEvent {
    @SubscribeEvent(priority = EventPriority.HIGHEST) // https://github.com/pWn3d1337/Techguns2/blob/master/src/main/java/techguns/events/TGEventHandler.java#L344
    public void onLivingAttack(final LivingAttackEvent event) {
        if (event.getEntity().world.isRemote)
            return;

        final EntityLivingBase victim = event.getEntityLiving();
        final @Nullable Entity attacker = event.getSource().getTrueSource();

//        boolean modeDefense = false;
//        boolean modeOffense = false;

        if (attacker == null || !attacker.isEntityAlive()) {
            return;
        }

        // TODO не баг, а фича:
        //  должны ли применяться правила защиты, если моб-жертва умер? Вопрос сугубо гуманитарный.
        //  С одной стороны - моб умер и не может повлиять на нападающего,
        //  с другой - атака произошла, и последствия должны быть как и всегда.
        if (victim == null || !victim.isEntityAlive()) {
            return;
        }

//        if (attacker instanceof EntityPlayer) {
//
//        }

//        if (modeDefense && !modeOffense) {
//
//
//        } else if (modeOffense && !modeDefense) {
//
//
//        } else {
//            System.err.println("Unexpected behavior: A " + event.getClass().getSimpleName() + " event has occurred," +
//                    " but neither defense mode nor offense mode can be applied." +
//                    " Entity victim: " + victim + " Damage source: " + event.getSource() + " || Entity attacker: " + attacker);
//            if (CommonConfig.debugCrashGame) {
//                Crash.crashGame();
//            }
//        }


    }
}