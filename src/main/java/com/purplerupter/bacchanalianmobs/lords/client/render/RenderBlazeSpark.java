package com.purplerupter.bacchanalianmobs.lords.client.render;

import com.purplerupter.bacchanalianmobs.Tags;
import com.purplerupter.bacchanalianmobs.lords.ability.utils.shoot.EntityBlazeSpark;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.client.registry.IRenderFactory;

import javax.annotation.Nonnull;

public class RenderBlazeSpark extends AbstractRenderSpark<EntityBlazeSpark> {

    public static final Factory FACTORY = new Factory();

    private static final ResourceLocation SPARK_TEXTURE = new ResourceLocation(Tags.MOD_ID,
            "textures/entity/blazespark.png");

    public RenderBlazeSpark(RenderManager manager)
    {
        super(manager);
    }

    @Override
    protected ResourceLocation getEntityTexture(@Nonnull EntityBlazeSpark entity) {
        return SPARK_TEXTURE;
    }

    public static class Factory implements IRenderFactory<EntityBlazeSpark> {

        @Override
        public Render<? super EntityBlazeSpark> createRenderFor(RenderManager manager) {
            return new RenderBlazeSpark(manager);
        }
    }
}