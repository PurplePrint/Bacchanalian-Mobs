package com.purplerupter.bacchanalianmobs.lords.client.hud;

import com.purplerupter.bacchanalianmobs.lords.client.data.ClientLordData;
import com.purplerupter.bacchanalianmobs.lords.client.utils.MouseAndView;
import net.minecraft.entity.EntityLiving;
import net.minecraft.util.math.RayTraceResult;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import static com.purplerupter.bacchanalianmobs.lords.client.hud.ClientRender.renderHealthBar;
import static com.purplerupter.bacchanalianmobs.lords.client.data.ClientDataStorage.getClientLordData;

public class ShowLordHealth {

    public ShowLordHealth() {
//        System.out.println("RenderLordOverlay called");
    }

    public static final float visibilityDistance = 50F;

    @SubscribeEvent
    public void showLordHealth(RenderGameOverlayEvent.Pre evt) {
        if (evt.getType() == RenderGameOverlayEvent.ElementType.BOSSHEALTH) {
            RayTraceResult mouseOver = MouseAndView.getMouseOver(evt.getPartialTicks(), visibilityDistance);

            if (mouseOver != null && mouseOver.typeOfHit == RayTraceResult.Type.ENTITY) {
                if (!(mouseOver.entityHit instanceof EntityLiving)) {
                    return;
                }

                final EntityLiving livingEntity = (EntityLiving) mouseOver.entityHit;
                final ClientLordData lordData = getClientLordData(livingEntity);
                if (lordData == null) {

                } else {
                    if (lordData.level == -99) {
                        // Not a lord
                        return;
                    }
                    if (lordData.isOnlyParticles()) {
                        // Skip health bar render for particles-only mobs
                        return;
                    }
                    renderHealthBar(livingEntity, lordData);
                }
            }
        }
    }

//    private static String buffsToString(Map<Byte, Byte> map) {
//        String returnString = "";
//        int index = 0;
//
//        for (byte buffKey : map.keySet()) {
//            index++;
//            EnumBuffType buff = ByteSerializableEnum.fromByte(EnumBuffType.class, buffKey);
//            returnString = returnString + buff.toString() + " with level " + map.get(buffKey);
//            if (!(index == map.size())) {
//                returnString = returnString + ", ";
//            }
//        }
//
//        returnString = returnString + "]";
//        return returnString;
//    }

}
