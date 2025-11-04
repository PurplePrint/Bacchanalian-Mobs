package com.purplerupter.bacchanalianmobs.lords.debug;

import com.purplerupter.bacchanalianmobs.aaalib.debug.Crash;
import com.purplerupter.bacchanalianmobs.etc.CommonConfig;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.EnumHand;
import net.minecraftforge.common.util.Constants;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import static com.purplerupter.bacchanalianmobs.BacchanalianMobs.debug;
import static com.purplerupter.bacchanalianmobs.lords.LordsMain.makeRandomLordRandomLevel;
import static com.purplerupter.bacchanalianmobs.lords.LordsMain.makeSpecificLord;

public class DebugEvent {
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void onLivingAttack(LivingAttackEvent event) {
        if (event.getEntity() instanceof EntityLiving
                && event.getSource().getTrueSource() instanceof EntityPlayer) {

//            if (event.getEntity().world.isRemote || event.getSource().getTrueSource().world.isRemote) {
            if (event.getEntity().world.isRemote) {
                return;
            }

            if ( ((EntityPlayer) event.getSource().getTrueSource())
                    .getHeldItem(EnumHand.MAIN_HAND).getItem()
                    instanceof DebugItemLord ) {

                final ItemStack heldItem = ((EntityPlayer) event.getSource().getTrueSource()).getHeldItem(EnumHand.MAIN_HAND);

                final NBTTagCompound tag = heldItem.getTagCompound();
                if (tag == null)
                    return;

                boolean specificSpawn = false;
                if (tag.hasKey(CommandMakeSpecificLord.SPECIFIC_SPAWN_TAG)) {
                    specificSpawn = tag.getBoolean(CommandMakeSpecificLord.SPECIFIC_SPAWN_TAG);
                }

                final String[] abilities;
                if (tag.hasKey(CommandMakeSpecificLord.ABILITIES_TAG, Constants.NBT.TAG_LIST)) {
                    final NBTTagList abilityList = tag.getTagList(CommandMakeSpecificLord.ABILITIES_TAG, Constants.NBT.TAG_STRING);
                    abilities = new String[abilityList.tagCount()];
                    for (int i = 0; i < abilityList.tagCount(); i++) {
                        abilities[i] = abilityList.getStringTagAt(i);
                    }
                } else {
                    abilities = new String[0];
                }

                if (debug) { System.out.println("Debug lord making..."); }
                try {
                    if (!specificSpawn) {
                        makeRandomLordRandomLevel(
                                ((EntityLiving) event.getEntity()),
                                ((EntityPlayer) event.getSource().getTrueSource())
                        );

                    } else {
                        makeSpecificLord(
                                (EntityLiving) event.getEntity(),
                                (EntityPlayer) event.getSource().getTrueSource(),
                                abilities
                        );
                    }

                } catch (Exception e) {
                    if (debug) {
                        System.err.println("Unable to make this mob a lord! See below:");
                        e.printStackTrace();
                    }
                    if (CommonConfig.debugCrashGame) {
                        Crash.crashGame();
                    }
                }

                event.setCanceled(true);
            }
        }
    }
}
