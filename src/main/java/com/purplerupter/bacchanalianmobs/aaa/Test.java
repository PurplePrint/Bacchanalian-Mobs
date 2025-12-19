package com.purplerupter.bacchanalianmobs.aaa;

import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraftforge.client.event.RenderLivingEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class Test {
    @SubscribeEvent
    public void onRenderLiving(RenderLivingEvent.Pre<EntityLiving> event) {
        EntityLivingBase entity = event.getEntity();
    }
}