package com.purplerupter.bacchanalianmobs.lords.client.visualshield;

import com.purplerupter.bacchanalianmobs.etc.utils.object.EntityKey;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.RenderLivingBase;
import net.minecraft.client.renderer.entity.layers.LayerRenderer;
import net.minecraft.entity.EntityLiving;
import net.minecraftforge.client.event.RenderLivingEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import java.util.HashMap;
import java.util.Map;

public class RenderShield {

//    public static final List<Integer> SHIELD_ENTITIES = new ArrayList<>();
//    public static final Map<Integer, Boolean> SHIELD_ENTITIES = new HashMap<>();
    public static final Map<EntityKey, Boolean> SHIELD_ENTITIES = new HashMap<>();

    @SubscribeEvent
    public void onRenderLiving(RenderLivingEvent.Pre<EntityLiving> event) {
        EntityKey key = new EntityKey(
                (short) Minecraft.getMinecraft().player.dimension,
                event.getEntity().getEntityId()
        );

        boolean shouldRenderShield = SHIELD_ENTITIES.getOrDefault(key, false);

        RenderLivingBase<?> renderer = event.getRenderer();

        // Проверяем, есть ли у этого рендерера уже наш слой
        ShieldOverlay<?> existingLayer = null;
        for (LayerRenderer<?> layer : renderer.layerRenderers) {
            if (layer instanceof ShieldOverlay) {
                existingLayer = (ShieldOverlay<?>) layer;
                break;
            }
        }

        if (shouldRenderShield) {
            // Если слоя нет — добавляем его
            if (existingLayer == null) {
                renderer.addLayer(new ShieldOverlay<>(renderer));
            }
        } else {
            // Если слой есть, но аура не должна рендериться — отключаем
            if (existingLayer != null) {
                renderer.layerRenderers.remove(existingLayer);
            }
        }
    }

}
