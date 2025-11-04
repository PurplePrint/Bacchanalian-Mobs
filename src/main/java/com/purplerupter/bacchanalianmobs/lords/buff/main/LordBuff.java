package com.purplerupter.bacchanalianmobs.lords.buff.main;

import com.purplerupter.bacchanalianmobs.raid.config.object.modifiers.utils.SaveToNBT;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.nbt.NBTTagCompound;

public abstract class LordBuff implements SaveToNBT {

    public EnumBuffType type;
    public int buffLevel;

    public LordBuff(EnumBuffType type, int buffLevel) {
        this.type = type;
        this.buffLevel = buffLevel;
    }

    public void onUpdate() {

    }

    public void onAttack(EntityLiving attacker, Entity target, float defaultAmount) {

    }

    @Override
    public String toString() {
        return "LordBuff: type is " + this.type.toString() + ", level is " + this.buffLevel ;
    }

    @Override
    public NBTTagCompound toNBT() {
        NBTTagCompound tag = new NBTTagCompound();

        tag.setByte("Type", this.type.getByteValue());
        tag.setInteger("Level", this.buffLevel);

        return tag;
    }
}
