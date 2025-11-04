package com.purplerupter.bacchanalianmobs.etc.datastorage;

import com.purplerupter.bacchanalianmobs.raid.config.object.modifiers.utils.SaveToNBT;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;

import java.util.ArrayList;
import java.util.List;

public class CustomMobEffect implements SaveToNBT {
//    public final ResourceLocation effectID;
    public final String effectID;
    public final short amplifier;
    public final int duration;
    public final boolean particles;

    public CustomMobEffect(String effectID, short level, int duration, boolean particles) {
        this.effectID = effectID;
        this.amplifier = level;
        this.duration = duration;
        this.particles = particles;
    }

    @Override
    public String toString() {
        return " {" + this.effectID + " with amplifier: " + this.amplifier + ", duration: " + this.duration +
                ", particles " + (this.particles ? "enabled" : "disabled") + ".} ";
    }

    @Override
    public NBTTagCompound toNBT() {
        NBTTagCompound rule = new NBTTagCompound();
        rule.setString("EffectID", this.effectID);
//        rule.setInteger("Amplifier", this.amplifier);
        rule.setShort("Amplifier", this.amplifier);
        rule.setInteger("Duration", this.duration);
        rule.setBoolean("Particles", this.particles);
        return rule;
    }

    public static List<CustomMobEffect> readFromNBT(NBTTagCompound tag) {

        if (!tag.hasKey("Rules")) {
            return null;
        }

        NBTTagCompound list = tag.getCompoundTag("Rules");

        List<CustomMobEffect> returnList = new ArrayList<>();

        for (String ruleIndex : list.getKeySet()) {
            NBTTagCompound rule = list.getCompoundTag(ruleIndex);
            try {
                returnList.add(new CustomMobEffect(
                        rule.getString("EffectID"),
                        rule.getShort("Amplifier"),
                        rule.getInteger("Duration"),
                        rule.getBoolean("Particles")
                ));

            } catch (Exception e) {
                System.out.println("Unable to get CustomMobEffect entry from the NBT");
                e.printStackTrace();
            }
        }

        return returnList;
    }

//    public static List<CustomMobEffect> getPrefer(
//            final List<CustomMobEffect> raidList,
//            final List<CustomMobEffect> naturalList,
//            final boolean preferRaid
//    ) {
//        List<CustomMobEffect> returnList = new ArrayList<>();
//        returnList.addAll(raidList);
//
//        for (CustomMobEffect newEffect : naturalList) {
//            boolean pass = false;
//            for (CustomMobEffect oldEffect : returnList) {
//                if (oldEffect.effectID.equals(newEffect.effectID)) {
//
//                    if (preferRaid) {
//                        pass = true;
//                    } else {
//                        returnList.remove(oldEffect);
//                        returnList.add(newEffect);
//                    }
//
//                    break;
//                }
//            }
//            if (pass)
//                continue;
//        }
//
//        return returnList;
//    }

    public static List<CustomMobEffect> getPrefer(final List<CustomMobEffect> alpha, final List<CustomMobEffect> beta) {

        for (CustomMobEffect newEffect : beta) {
            boolean skip = false;

            for (CustomMobEffect oldEffect : alpha) {
                if (oldEffect.effectID.equals(newEffect.effectID)) {
                    alpha.remove(oldEffect);
                    alpha.add(new CustomMobEffect(
                            oldEffect.effectID,
                            (short) Math.max(oldEffect.amplifier, newEffect.amplifier),
                            Math.max(oldEffect.duration, newEffect.duration),
                            oldEffect.particles
                    ));
                    skip = true;
                    break;
                }
            }

            if (!skip) {
                alpha.add(newEffect);
            }

        }

        return alpha;
    }
}
