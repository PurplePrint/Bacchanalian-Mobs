package com.purplerupter.bacchanalianmobs.raid.executing.spawn;

import com.purplerupter.bacchanalianmobs.raid.config.object.RaidMobSpawn;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;

import static com.purplerupter.bacchanalianmobs.etc.MobList.getRandomMobFromList;
import static com.purplerupter.bacchanalianmobs.raid.RaidMain.RAID_MOB;

public class SpawnRaidMob {
    public static boolean spawnRaidMob(World world, EntityPlayer targetPlayer, RaidMobSpawn config,
                                    float posX, float posY, float posZ) {

        String mobString = getRandomMobFromList(config.mobList);
        if (mobString == null) {
            return false;
        }
        Entity mob = EntityList.createEntityByIDFromName(new ResourceLocation(mobString), world);
        if (mob == null) {
            return false;
        }

        mob.getEntityData().setBoolean(RAID_MOB, true);

        mob.setPosition(posX, posY, posZ);
        world.spawnEntity(mob);

        return true;
    }
}
