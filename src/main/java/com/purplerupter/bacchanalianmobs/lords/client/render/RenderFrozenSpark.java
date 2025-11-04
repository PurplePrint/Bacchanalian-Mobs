package com.purplerupter.bacchanalianmobs.lords.client.render;

import com.purplerupter.bacchanalianmobs.Tags;
import com.purplerupter.bacchanalianmobs.lords.ability.utils.shoot.EntityFrozenSpark;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.client.registry.IRenderFactory;

import javax.annotation.Nonnull;

public class RenderFrozenSpark extends AbstractRenderSpark<EntityFrozenSpark> {

    public static final Factory FACTORY = new Factory();

    private static final ResourceLocation SPARK_TEXTURE = new ResourceLocation(Tags.MOD_ID,
            "textures/entity/frozenspark.png");

    public RenderFrozenSpark(RenderManager manager)
    {
        super(manager);
    }

    @Override
    protected ResourceLocation getEntityTexture(@Nonnull EntityFrozenSpark entity) {
        return SPARK_TEXTURE;
    }

    public static class Factory implements IRenderFactory<EntityFrozenSpark> {

        @Override
        public Render<? super EntityFrozenSpark> createRenderFor(RenderManager manager) {
            return new RenderFrozenSpark(manager);
        }
    }
}