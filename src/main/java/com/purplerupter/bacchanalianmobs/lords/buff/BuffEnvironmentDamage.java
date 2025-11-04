package com.purplerupter.bacchanalianmobs.lords.buff;

import com.purplerupter.bacchanalianmobs.lords.buff.main.EnumBuffType;
import com.purplerupter.bacchanalianmobs.lords.buff.main.LordBuff;
import com.purplerupter.bacchanalianmobs.lords.config.LordsConfigHandler_NEW;

public class BuffEnvironmentDamage extends LordBuff {

    public BuffEnvironmentDamage(int level) {
        super(EnumBuffType.ENVIRONMENT_DAMAGE, level);
    }

    public float getNewAmount(float amount) {
        return amount * LordsConfigHandler_NEW.getBuffAmount(this.type, this.buffLevel);
    }

}
