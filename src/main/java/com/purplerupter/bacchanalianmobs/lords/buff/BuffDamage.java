package com.purplerupter.bacchanalianmobs.lords.buff;

import com.purplerupter.bacchanalianmobs.lords.buff.main.EnumBuffType;
import com.purplerupter.bacchanalianmobs.lords.buff.main.LordBuff;
import com.purplerupter.bacchanalianmobs.lords.config.LordsConfigHandler_NEW;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;

public class BuffDamage extends LordBuff {

    public BuffDamage(int level) {
        super(EnumBuffType.ATTACK_DAMAGE, level);
    }

    public void onAttack(EntityLiving attacker, Entity target, float defaultAmount) {

    }

    public float getNewAmount(float oldAmount) {
        return oldAmount * LordsConfigHandler_NEW.getBuffAmount(this.type, this.buffLevel);
    }

}
