package com.purplerupter.bacchanalianmobs.aaa;

import com.purplerupter.bacchanalianmobs.aaalib.util.math.Square;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.ai.EntityAITasks;
import net.minecraft.entity.ai.EntityAITasks.EntityAITaskEntry;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.fml.common.ObfuscationReflectionHelper;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

import java.lang.reflect.Field;
import java.util.Set;

public class DebugMutexBits {
    @SuppressWarnings("unchecked")
    public static void dumpMutexBits(EntityCreature entity)
    {
        dumpTaskList("GOALS", entity.tasks);
        dumpTaskList("TARGETS", entity.targetTasks);
    }

//    private static void dumpTaskList(String title, EntityAITasks tasks)
//    {
//        try
//        {
//            Set<EntityAITaskEntry> entries =
//                    ObfuscationReflectionHelper.getPrivateValue(
//                            EntityAITasks.class,
//                            tasks,
//                            "taskEntries",      // MCP
//                            "field_75782_a"     // SRG
//                    );
//
//            System.out.println("==== " + title + " ====");
//
//            for (EntityAITaskEntry entry : entries)
//            {
//                EntityAIBase ai = entry.action;
//
//                int mask = ai.getMutexBits();
//                StringBuilder bits = new StringBuilder();
//
//                for (int i = 0; i < 32; i++)
//                {
//                    if ((mask & (1 << i)) != 0)
//                    {
//                        if (bits.length() > 0) bits.append(", ");
//                        bits.append(i);
//                    }
//                }
//
//                System.out.printf(
//                        "PRIORITY=%d | %-40s | mutex=%d [%s]\n",
//                        entry.priority,
//                        ai.getClass().getSimpleName(),
//                        mask,
//                        bits.length() == 0 ? "-" : bits.toString()
//                );
//            }
//
//            System.out.println("=================\n");
//        }
//        catch (Throwable t)
//        {
//            t.printStackTrace();
//        }
//    }

    private static void dumpTaskList(String title, EntityAITasks tasks)
    {
        try
        {
            Set<EntityAITaskEntry> entries =
                    ObfuscationReflectionHelper.getPrivateValue(
                            EntityAITasks.class,
                            tasks,
                            "taskEntries",
                            "field_75782_a"
                    );

            System.out.println("==== " + title + " ====");

            for (EntityAITaskEntry entry : entries)
            {
                EntityAIBase ai = entry.action;

                int mask = ai.getMutexBits();

                System.out.printf(
                        "PRIORITY=%d | %-40s | mutex=0x%08X\n",
                        entry.priority,
                        ai.getClass().getSimpleName(),
                        mask
                );
            }

            System.out.println("=================");
        }
        catch (Throwable t)
        {
            t.printStackTrace();
        }
    }

    public static class Tick {
//        @SubscribeEvent
//        public void onMobTick(TickEvent.WorldTickEvent e)
//        {
//            if (e.phase != TickEvent.Phase.END)
//                return;
//
//            if (e.world.playerEntities == null || e.world.playerEntities.isEmpty())
//                return;
//
//            EntityPlayer player = e.world.playerEntities.stream().findFirst().orElse(null);
//            if (player == null)
//                return;
//
//            for (Entity entity : e.world.loadedEntityList)
//            {
//                if (entity instanceof EntityCreature && entity.getDistanceSq(player) <= Square.of(16))
//                {
//                    dumpMutexBits((EntityCreature) entity);
//                    break; // достаточно одного
//                }
//            }
//        }

        @SubscribeEvent
        public void onWorldTick(TickEvent.WorldTickEvent e)
        {
            if (e.world == null || e.world.isRemote) return;
            if (e.phase != TickEvent.Phase.END) return;

            if (e.world.playerEntities == null || e.world.playerEntities.isEmpty()) return;

            EntityPlayer player = e.world.playerEntities.stream().findFirst().orElse(null);
            if (player == null) return;

            for (Entity ent : e.world.loadedEntityList)
            {
                if (ent instanceof EntityCreature && ent.getDistanceSq(player) <= Square.of(16))
                {
                    dumpMutexBits((EntityCreature) ent);
                    break;
                }
            }
        }
    }
}