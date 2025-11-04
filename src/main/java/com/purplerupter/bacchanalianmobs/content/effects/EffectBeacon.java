package com.purplerupter.bacchanalianmobs.content.effects;

import com.purplerupter.bacchanalianmobs.Tags;
import com.purplerupter.bacchanalianmobs.sight.main.EnumXRayMode;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.attributes.AbstractAttributeMap;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.potion.Potion;
import net.minecraft.util.ResourceLocation;

import static com.purplerupter.bacchanalianmobs.sight.XRayFromPlayer.addPlayerToBeacons;
import static com.purplerupter.bacchanalianmobs.sight.XRayFromPlayer.removePlayerFromBeacons;
import static com.purplerupter.bacchanalianmobs.sight.tracking.TrackXRayAttackers.checkAttackersForPlayer;

public class EffectBeacon extends Potion {

    public static final String name = "beacon";
//    public static final String beaconID = "effect_beacon";

    public EffectBeacon() {
        super(true, 0xD8CE2E); // TODO цвет
        super.setPotionName("effect." + name);
        super.setRegistryName(new ResourceLocation(Tags.MOD_ID + ":" + name));
    }

    @Override
    public Potion setPotionName(String p_76390_1_) {
//        this.setRegistryName(Tags.MOD_ID + p_76390_1_);
        return super.setPotionName(name);
    }

    @Override
    public void applyAttributesModifiersToEntity(EntityLivingBase entity, AbstractAttributeMap attributeMap, int amplifier) {
        super.applyAttributesModifiersToEntity(entity, attributeMap, amplifier);

        if (entity instanceof EntityPlayer) {
//            addPlayerToBeacons((EntityPlayer)entity, (short)(amplifier*2)); // TODO amplifier эффекта на 1 меньше чем фактический уровень эффекта
            addPlayerToBeacons((EntityPlayer)entity, (short) ((amplifier + 1) * 2) );
        }
    }

    @Override
    public void removeAttributesModifiersFromEntity(EntityLivingBase entity, AbstractAttributeMap attributeMap, int amplifier) {
        super.removeAttributesModifiersFromEntity(entity, attributeMap, amplifier);
        if (entity instanceof EntityPlayer) {
            removePlayerFromBeacons((EntityPlayer)entity);
            checkAttackersForPlayer((EntityPlayer) entity, EnumXRayMode.CACHED);
        }
    }
}
