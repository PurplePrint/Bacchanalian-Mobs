package com.purplerupter.bacchanalianmobs.pathfinding.old.ladder;

import com.purplerupter.bacchanalianmobs.etc.MobList;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLiving;

import static com.purplerupter.bacchanalianmobs.BacchanalianMobs.debug;

public class SetLadderAI {
    public static void setLadderClimbingAIIfAllowed(EntityLiving mob) {
        if (mob.world.isRemote)
            return;

        String modID = EntityList.getKey(mob).toString().split(":")[0];
        if (MobList.modIDsWithLadderAI.contains(modID)) {
            setLadderClimbingAI(mob);
            return;
        }

        String entity = EntityList.getKey(mob).toString();
        if (MobList.entitiesWithLadderAI.contains(entity)) {
            setLadderClimbingAI(mob);
            return;
        }

        if (debug) { System.out.println("No ladder climbing AI for entity " + EntityList.getKey(mob).toString()); }
    }

    public static void setLadderClimbingAI(EntityLiving mob) {
        if (debug) { System.out.println("Apply ladder climbing AI for entity " + mob); }
        mob.tasks.addTask(
                EntityAIClimbLadder.TASK_PRIORITY,
                new EntityAIClimbLadder(mob)
        );
    }
}
