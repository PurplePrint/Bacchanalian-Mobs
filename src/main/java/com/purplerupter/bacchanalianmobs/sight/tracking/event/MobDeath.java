package com.purplerupter.bacchanalianmobs.sight.tracking.event;

import com.purplerupter.bacchanalianmobs.sight.XRayEntityAI;
import com.purplerupter.bacchanalianmobs.sight.XRayExactEntityAI;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.ai.EntityAITasks;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import java.util.Set;

public class MobDeath {
    // TODO перенести все подписки на это событие в один класс
    @SubscribeEvent(priority = EventPriority.LOW) // TODO priority
    public void onLivingDeath(LivingDeathEvent event) {
        if (event.getEntity() == null) return;
        if (event.getEntity().world.isRemote) return;
        if (!(event.getEntity() instanceof EntityLiving)) return;

        EntityLiving entity = (EntityLiving) event.getEntity();

        final boolean all = processXRay(entity.targetTasks.taskEntries);
        if (!all) {
            processXRay(entity.tasks.taskEntries);
        }

//        if (entity.getEntityData().hasKey(SightTags.TARGET_NAME_TAG)) {
//            try {
//                String playerName = entity.getEntityData().getString(SightTags.TARGET_NAME_TAG);
//                EntityPlayer player = FMLCommonHandler.instance().getMinecraftServerInstance().getPlayerList()
//                        .getPlayerByUsername(playerName);
//
//                EnumXRayMode xRayMode = EnumXRayMode.NONE;
//                for (EntityAITasks.EntityAITaskEntry taskEntry : entity.targetTasks.taskEntries) {
//                    if (taskEntry.action instanceof XRayExactEntityAI) {
//                        xRayMode = EnumXRayMode.EXACT;
//                        break;
//                    }
//                    if (taskEntry.action instanceof XRayEntityAI) {
//                        xRayMode = EnumXRayMode.CACHED;
//                        break;
//                    }
//                }
//
//                NBTTagCompound tagList = null;
//                if (xRayMode == EnumXRayMode.EXACT) {
//                    tagList = SightTags.getExactAttackersList(
//                            getPersistent(player)
//                    );
//                } else if (xRayMode == EnumXRayMode.CACHED) {
//                    tagList = SightTags.getCachedAttackersList(
//                            getPersistent(player)
//                    );
//                } else {
//                    return;
//                }
//
//                tagList.removeTag( String.valueOf(entity.getEntityId()) );
//                checkAttackersForPlayer(player, tagList, xRayMode);
//
//            } catch (Exception e) {
//                System.err.println("Something went wrong while trying to remove a dead mob from the player's list of attack mobs:");
//                e.printStackTrace();
//            }
//
//        } else {
//
//        }
    }

    private static boolean processXRay(final Set<EntityAITasks.EntityAITaskEntry> entries) {
        boolean cached = false;
        boolean exact = false;

        for (final EntityAITasks.EntityAITaskEntry entry : entries) {

            if (cached && exact) {
                return true;
            }

            if (entry.action instanceof XRayEntityAI) {
                ((XRayEntityAI) entry.action).tryResetHUDState();
                cached = true;
                continue;
            }
            if (entry.action instanceof XRayExactEntityAI) {
                ((XRayExactEntityAI) entry.action).tryResetHUDState();
                exact = true;
                continue;
            }
        }

        return false;
    }
}
