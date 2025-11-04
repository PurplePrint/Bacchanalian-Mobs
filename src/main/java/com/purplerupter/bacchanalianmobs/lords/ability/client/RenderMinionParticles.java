package com.purplerupter.bacchanalianmobs.lords.ability.client;

import net.minecraft.client.particle.Particle;
import net.minecraft.world.World;

public class RenderMinionParticles extends Particle {
    public RenderMinionParticles(World world, double x, double y, double z, int color) {
        super(world, x, y, z);

        this.motionX = (rand.nextDouble() - 0.5) * 0.1;
        this.motionY = (rand.nextDouble() - 0.5) * 0.1;
        this.motionZ = (rand.nextDouble() - 0.5) * 0.1;
        this.particleMaxAge = 40;
        this.particleScale = 1.5f;
        this.setRBGColorF(((color >> 16) & 0xFF) / 255f,
                ((color >> 8) & 0xFF) / 255f,
                (color & 0xFF) / 255f);
        this.setParticleTextureIndex(144); // или свой индекс
    }

    @Override
    public int getFXLayer() {
        return 0; // 0 — обычная частица, 1 — частица с полупрозрачностью
    }
}
