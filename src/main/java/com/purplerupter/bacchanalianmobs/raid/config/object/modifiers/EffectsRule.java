//package com.purplerupter.bacchanalianmobs.raid.config.object.modifiers;
//
//import com.purplerupter.bacchanalianmobs.raid.config.object.modifiers.utils.SaveToNBT;
//import net.minecraft.nbt.NBTTagCompound;
//
//public class EffectsRule implements SaveToNBT {
//    public String ruleName;
//    public String effectName;
//    public int duration;
//    public int level;
//    public EffectsRule(String ruleName, String effectName, int duration, int level) {
//        this.ruleName = ruleName;
//        this.effectName = effectName;
//        this.duration = duration;
//        this.level = level;
//    }
//
//    @Override
//    public String toString() {
//        return " {" + this.ruleName + ": " + this.effectName + ", level: " + this.level + ", duration: " + this.duration + ".} ";
//    }
//
//    @Override
//    public NBTTagCompound toNBT() {
//        NBTTagCompound rule = new NBTTagCompound();
//        rule.setString("EffectName", this.effectName);
//        rule.setInteger("Duration", this.duration);
//        rule.setInteger("Level", this.level);
//        return rule;
//    }
//}
