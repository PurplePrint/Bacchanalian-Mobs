//package com.purplerupter.bacchanalianmobs.lords.ability.utils.thorns;
//
//import com.google.gson.JsonObject;
//
//import java.util.Objects;
//
//public class ThornsConfig {
//    public final EnumThornsMode mode;
//    public final float amountForGuns;
//    public final float amountForMeleeAndOther;
//
//    public ThornsConfig(EnumThornsMode mode, float amountForGuns, float amountForMeleeAndOther) {
//        this.mode = mode;
//        this.amountForGuns = amountForGuns;
//        this.amountForMeleeAndOther = amountForMeleeAndOther;
//    }
//
//    public static ThornsConfig getUniversalConfig(JsonObject config) {
//        EnumThornsMode thornsMode = EnumThornsMode.fromString(
//                config.get("Mode").getAsString()
//        );
//
//        if (thornsMode == null) {
//            System.out.println("Thorns mode is null"); // TODO delete
//        }
//
//        float amountForGuns = config.get("Amount for guns").getAsFloat();
//        float amountForMeleeAndOther = config.get("Amount for melee and other").getAsFloat();
//
//        return new ThornsConfig(thornsMode, amountForGuns, amountForMeleeAndOther);
//    }
//
//    @Override
//    public boolean equals(Object obj) {
//        if (this == obj) return true;
//        if (obj == null || getClass() != obj.getClass()) return false;
//        ThornsConfig that = (ThornsConfig) obj;
//        return mode == that.mode && amountForGuns == that.amountForGuns && amountForMeleeAndOther == that.amountForMeleeAndOther;
//    }
//
//    @Override
//    public int hashCode() {
//        return Objects.hash(mode, amountForGuns, amountForMeleeAndOther);
//    }
//
//    @Override
//    public String toString() {
//        return "Mode: " + this.mode.toString()
//                + " with amount " + this.amountForGuns
//                + " for guns, and amount " + this.amountForMeleeAndOther + " for melee and other.";
//    }
//}
