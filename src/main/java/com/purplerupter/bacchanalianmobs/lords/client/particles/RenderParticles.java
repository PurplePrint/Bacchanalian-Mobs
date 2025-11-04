package com.purplerupter.bacchanalianmobs.lords.client.particles;

import net.minecraft.client.Minecraft;
import net.minecraft.entity.EntityLiving;

public class RenderParticles {
    public static void makeParticlesForLord(EntityLiving mob, int color) {
        Minecraft.getMinecraft().effectRenderer.addEffect(new LordParticles(mob.world,
                mob.posX + (mob.getRNG().nextDouble() - 0.5D) * (double) mob.width,
                mob.posY + mob.getRNG().nextDouble() * (double) mob.height,
                mob.posZ + (mob.getRNG().nextDouble() - 0.5D) * (double) mob.width, 0, 0, 0,
                color));
    }
}
