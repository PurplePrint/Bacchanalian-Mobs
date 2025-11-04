package com.purplerupter.bacchanalianmobs.lords.buff;

import com.purplerupter.bacchanalianmobs.etc.utils.object.EntityKey;
import com.purplerupter.bacchanalianmobs.lords.buff.main.EnumBuffType;
import com.purplerupter.bacchanalianmobs.lords.buff.main.LordBuff;
import com.purplerupter.bacchanalianmobs.lords.config.LordsConfigHandler_NEW;
import net.minecraft.entity.EntityLiving;

import static com.purplerupter.bacchanalianmobs.lords.LordsMain.LORD_LAST_TIMESTAMP_DAMAGE_TOOK;

public class BuffRegeneration extends LordBuff {

    public BuffRegeneration(int level) {
        super(EnumBuffType.REGENERATION, level);
    }

    public void onUpdate(EntityLiving mob, EntityKey key) {

        if (mob.ticksExisted % 20 == 0 && mob.getHealth() < mob.getMaxHealth()) {
//            if (mob.ticksExisted - LORD_LAST_TIMESTAMP_DAMAGE_TOOK.get(key) >= getRegenerationTimeout()) {
            if ((mob.ticksExisted / 20) - LORD_LAST_TIMESTAMP_DAMAGE_TOOK.computeIfAbsent(key, k -> 0L) >= LordsConfigHandler_NEW.getRegenerationTimeout()) {
//                LORDS_WITH_REGENERATION.put(key,
//                        getBuffAmount(this.type, this.buffLevel)
//                );
                mob.heal(Math.min(
                        LordsConfigHandler_NEW.getBuffAmount(this.type, this.buffLevel),
                        mob.getMaxHealth() - mob.getHealth()
                ));
            }
        }
    }

}
