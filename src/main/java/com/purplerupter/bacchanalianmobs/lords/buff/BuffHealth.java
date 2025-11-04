package com.purplerupter.bacchanalianmobs.lords.buff;

import com.purplerupter.bacchanalianmobs.lords.buff.main.EnumBuffType;
import com.purplerupter.bacchanalianmobs.lords.buff.main.LordBuff;

public class BuffHealth extends LordBuff {

    public BuffHealth(int level) {
        super(EnumBuffType.HEALTH, level);
    }

}
