package com.purplerupter.bacchanalianmobs.content.effects;

import com.purplerupter.bacchanalianmobs.Tags;
import com.purplerupter.bacchanalianmobs.content.EffectsAll;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.attributes.AbstractAttributeMap;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.SoundEvents;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundCategory;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

public class EffectApogee extends Potion {
    public static final String name = "apogee";
    //    public static final String apogeeID = "apogee";
    public static final ResourceLocation apogeeIcon = new ResourceLocation(Tags.MOD_ID, "textures/potions/apogee_icon.png");

    public static final int DURATION_DEFAULT = 1200; // TODO from config!

    public EffectApogee() {
        super(true, 0xFF6CA1);
        super.setPotionName("effect." + name);
        super.setRegistryName(new ResourceLocation(Tags.MOD_ID + ":" + name));
    }

//    @Override
//    public Potion setPotionName(String p_76390_1_) {
//        return super.setPotionName(name);
//    }

    @Override
    public void applyAttributesModifiersToEntity(EntityLivingBase entity, AbstractAttributeMap attributeMap, int amplifier) {
        super.applyAttributesModifiersToEntity(entity, attributeMap, amplifier);

        // TODO звук
//        if (entity instanceof EntityPlayer) {
//
//            PotionEffect current = entity.getActivePotionEffect(EffectsAll.effectApogee);
//            if (current != null && current.getDuration() > 0) {
//                return;
//            }
//
//            entity.world.playSound(null, entity.posX, entity.posY, entity.posZ,
//                    SoundEvents.ENTITY_WITHER_SPAWN, SoundCategory.PLAYERS, 1.0F, 1.0F);
//        }
    }

    @Override
    public void removeAttributesModifiersFromEntity(EntityLivingBase entity, AbstractAttributeMap attributeMap, int amplifier) {
        super.removeAttributesModifiersFromEntity(entity, attributeMap, amplifier);

        // TODO звук
//        if (entity instanceof EntityPlayer) {
//
//            PotionEffect current = entity.getActivePotionEffect(EffectsAll.effectApogee);
//            if (current != null && current.getDuration() > 10) {
//                return;
//            }
//
////            entity.playSound(SoundEvents.ENTITY_WITHER_DEATH, 1.0F, 1.0F);
//            entity.world.playSound(null, entity.posX, entity.posY, entity.posZ,
//                    SoundEvents.ENTITY_WITHER_DEATH, SoundCategory.PLAYERS, 1.0F, 1.0F);
//        }
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void renderHUDEffect(PotionEffect effect, Gui gui, int x, int y, float z, float alpha) {
        Minecraft.getMinecraft().getTextureManager().bindTexture(apogeeIcon);
        Gui.drawModalRectWithCustomSizedTexture(x + 3, y + 3, 0, 0, 18, 18, 18, 18);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void renderInventoryEffect(PotionEffect effect, Gui gui, int x, int y, float z) {
//        Minecraft mc = Minecraft.getMinecraft();
//        if (mc.currentScreen != null) {
//            mc.getTextureManager().bindTexture(apogeeIcon);
//            Gui.drawModalRectWithCustomSizedTexture(x + 6, y + 7, 0, 0, 18, 18, 18, 18);
//        }
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.currentScreen != null) {
            mc.getTextureManager().bindTexture(apogeeIcon);

            GlStateManager.enableBlend();
            GlStateManager.tryBlendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA, GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO);
            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);

            Gui.drawModalRectWithCustomSizedTexture(x + 6, y + 7, 0, 0, 18, 18, 18, 18);

            GlStateManager.disableBlend();
        }
    }
}
