package com.purplerupter.bacchanalianmobs.aiutils.positionfinder.special;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class ChorusNearby {
    public static void teleportEntityNearbyAsChorus(EntityLivingBase entityLiving, World world, int maxDistance, boolean playSound) {
        if (world.isRemote) return;

        double oldX = entityLiving.posX;
        double oldY = entityLiving.posY;
        double oldZ = entityLiving.posZ;

        for (int i = 0; i < 16; ++i) {

            double newX = entityLiving.posX + (entityLiving.getRNG().nextDouble() - 0.5D) * (double)(maxDistance * 2);
            double newY = MathHelper.clamp(
                    entityLiving.posY + (double)(entityLiving.getRNG().nextInt(maxDistance * 2) - 8), 0.0D,
                    (double)(world.getActualHeight() - 1)
            );
            double newZ = entityLiving.posZ + (entityLiving.getRNG().nextDouble() - 0.5D) * (double)(maxDistance * 2);

            if (entityLiving.isRiding()) {
                entityLiving.dismountRidingEntity();
            }

            if (entityLiving.attemptTeleport(newX, newY, newZ)) {
                if (playSound) {
                    world.playSound(
                            (EntityPlayer)null, oldX, oldY, oldZ,
                            SoundEvents.ITEM_CHORUS_FRUIT_TELEPORT, SoundCategory.PLAYERS,
                            1.0F, 1.0F
                    );
                    world.playSound(
                            null, newX, newY, newZ,
                            SoundEvents.ITEM_CHORUS_FRUIT_TELEPORT, SoundCategory.PLAYERS,
                            1.0F, 1.0F
                    );
                }
                break;
            }

        }

    }
}
