package com.purplerupter.bacchanalianmobs.lords.client.visualshield;

import com.purplerupter.bacchanalianmobs.Tags;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.RenderLivingBase;
import net.minecraft.client.renderer.entity.layers.LayerRenderer;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.ResourceLocation;

public class ShieldOverlay<T extends EntityLivingBase> implements LayerRenderer<T> {
    private static final ResourceLocation TEXTURE = new ResourceLocation(Tags.MOD_ID, "textures/misc/visual_shield.png");
    private final RenderLivingBase<T> renderer;

    public ShieldOverlay(RenderLivingBase<T> renderer) {
        this.renderer = renderer;
    }

    @Override
    public void doRenderLayer(T entity, float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch, float scale) {
        if (entity.isInvisible()) return;

        GlStateManager.pushMatrix();
        this.renderer.bindTexture(TEXTURE);

        // Включаем прозрачность и отключаем освещение
        GlStateManager.enableBlend();
        GlStateManager.disableLighting();
        GlStateManager.depthMask(false);
        GlStateManager.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);

        // **Настраиваем цвет и прозрачность**
        GlStateManager.color(0.5F, 0.8F, 1.0F, 0.6F); // (R, G, B, Alpha)

        // **Отключаем движение текстуры**
        GlStateManager.matrixMode(5890); // TEXTURE
        GlStateManager.loadIdentity();
        GlStateManager.matrixMode(5888); // MODELVIEW

        // Отрисовка текстуры поверх модели
        this.renderer.getMainModel().render(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, scale);

        // Восстанавливаем параметры OpenGL
        GlStateManager.matrixMode(5890);
        GlStateManager.loadIdentity();
        GlStateManager.matrixMode(5888);

        GlStateManager.enableLighting();
        GlStateManager.disableBlend();
        GlStateManager.depthMask(true);
        GlStateManager.popMatrix();
    }

    @Override
    public boolean shouldCombineTextures() {
        return false;
    }
}
