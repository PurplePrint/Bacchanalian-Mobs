package com.purplerupter.bacchanalianmobs.lords;

import com.purplerupter.bacchanalianmobs.lords.ability.main.AbilityBase;
import com.purplerupter.bacchanalianmobs.lords.buff.main.LordBuff;
import com.purplerupter.bacchanalianmobs.lords.spawn.data.LordLevelMode;
import com.purplerupter.bacchanalianmobs.lords.spawn.data.LordSpawnType;
import com.purplerupter.bacchanalianmobs.raid.config.object.modifiers.utils.SaveToNBT;
import net.minecraft.nbt.NBTTagCompound;

import java.util.List;

import static com.purplerupter.bacchanalianmobs.lords.LordsMain.LORD_NBT_PREFIX;

/**
 * Этот класс хранит в себе окончательные данные лорда, которые и передаются при становлении моба лордом.
 * Без ненужных подробностей, выполняющих промежуточную роль, без данных для дополнительных функций.
 */
public class Lord implements SaveToNBT {

    public static final String LORD_LEVEL_NBT_TAG = LORD_NBT_PREFIX + "LordLevel";
    public static final String LORD_SPAWN_TYPE_NBT_TAG = LORD_NBT_PREFIX + "LordSpawnType";
    public static final String LORD_LEVEL_MODE_NBT_TAG = LORD_NBT_PREFIX + "LordLevelMode";
    public static final String LORD_TARGET_PLAYER_NBT_TAG = LORD_NBT_PREFIX + "LordTargetPlayer";
    public static final String LORD_ABILITIES_NBT_TAG = LORD_NBT_PREFIX + "LordAbilities";
    public static final String LORD_BUFFS_NBT_TAG = LORD_NBT_PREFIX + "LordBuffs";

//    public final EntityLiving mob;
    public final int level;
    public final List<AbilityBase> abilities;
    public final List<LordBuff> buffs;
//    public final EntityPlayer targetPlayer;
    public final String targetPlayer;
    public final LordSpawnType spawnType;
    public final LordLevelMode levelMode;

    public boolean hideLordData;
    public boolean showParticlesWhenHidden;

//    public Lord(EntityLiving mob, int level, List<AbilityBase> abilities, List<LordBuff> buffs, EntityPlayer targetPlayer, LordSpawnType spawnType, LordLevelMode levelMode) {
    public Lord(
            int level, List<AbilityBase> abilities, List<LordBuff> buffs, String targetPlayer,
            LordSpawnType spawnType, LordLevelMode levelMode,
            final boolean hideLordData, final boolean showParticlesWhenHidden
    ) {
//        this.mob = mob;
        this.level = level;
        this.abilities = abilities;
        this.buffs = buffs;
        this.targetPlayer = targetPlayer;
        this.spawnType = spawnType;
        this.levelMode = levelMode;
        this.hideLordData = hideLordData;
        this.showParticlesWhenHidden = showParticlesWhenHidden;
    }

    @Override
    public NBTTagCompound toNBT() {
        NBTTagCompound tag = new NBTTagCompound();

        tag.setInteger(LORD_LEVEL_NBT_TAG, this.level);
        tag.setByte(LORD_SPAWN_TYPE_NBT_TAG, this.spawnType.getByteValue());
        tag.setByte(LORD_LEVEL_MODE_NBT_TAG, this.levelMode.getByteValue());
        tag.setString(LORD_TARGET_PLAYER_NBT_TAG, this.targetPlayer);

        NBTTagCompound abilitiesTag = new NBTTagCompound();
        String defaultNameAbility = "AbilityEntry_n";
        int index = 0;
        for (AbilityBase ability : this.abilities) {
            index++;
            abilitiesTag.setTag(defaultNameAbility + index, ability.toNBT()); // TODO реализовать метод toNBT() для каждой способности отдельно! Или использовать конфиг в абстрактном классе
        }
        tag.setTag(LORD_ABILITIES_NBT_TAG, abilitiesTag);

        NBTTagCompound buffsTag = new NBTTagCompound();
        String defaultNameBuff = "BuffEntry_n";
        int index_buff = 0;
        for (LordBuff buff : this.buffs) {
            index_buff++;
            buffsTag.setTag(defaultNameBuff + index_buff, buff.toNBT());
        }
        tag.setTag(LORD_BUFFS_NBT_TAG, buffsTag);

        return tag;
    }

}
