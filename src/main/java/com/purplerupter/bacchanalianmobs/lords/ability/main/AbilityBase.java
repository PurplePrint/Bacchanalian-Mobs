package com.purplerupter.bacchanalianmobs.lords.ability.main;

import com.google.gson.JsonObject;
import com.purplerupter.bacchanalianmobs.etc.utils.object.EntityKey;
import com.purplerupter.bacchanalianmobs.lords.config.LordsConfigHandler_NEW;
import com.purplerupter.bacchanalianmobs.raid.config.object.modifiers.utils.SaveToNBT;
import net.minecraft.entity.EntityLiving;
import net.minecraft.nbt.NBTTagCompound;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import static com.purplerupter.bacchanalianmobs.BacchanalianMobs.debug;
import static com.purplerupter.bacchanalianmobs.aaalib.util.other.ProcessClassNameAndPrefix.processName;
import static com.purplerupter.bacchanalianmobs.lords.ability.main.AbilityManager.abilityPriorities;
import static com.purplerupter.bacchanalianmobs.lords.ability.main.AbilityManager.getCategoriesForAbility;
import static com.purplerupter.bacchanalianmobs.lords.event.LordEvents.targetPlayerForLords;

//public abstract class AbilityBase implements IAbility {
public abstract class AbilityBase implements SaveToNBT, IAbility {

    protected static final Random random = new Random();

    public static final String ABILITY_NAME_PREFIX = "Ability";

    private static String getFullClassName(String shortName) {
        return ABILITY_NAME_PREFIX + (shortName.substring(0, 1).length());
    }

    public final String abilityName;
    public final byte priority;
    public final List<AbilityCategory> categories;
    public boolean visibility = true;

    public final JsonObject abilityConfig;

    public EntityLiving entity;
    public EntityKey key;
    public String targetPlayer;

    public AbilityBase(Class<? extends AbilityBase> abilityClass) {
        String name = processAbilityName(abilityClass);
        if (debug) { System.out.println("AbilityBase called for ability: " + name); }
        this.abilityName = name;
        this.priority = abilityPriorities.get(abilityClass);
        this.categories = getCategoriesForAbility(abilityClass);
//        this.abilityConfig = getAbilitySpecificConfig(abilityClass);
        this.abilityConfig = LordsConfigHandler_NEW.getAbilitySpecificConfig(abilityClass);
    }

    @Override
    public boolean applyAbility(EntityLiving mob, String targetPlayer) {
        if (this.abilityConfig == null) {
            System.err.println("Ability config for this ability is null. Unable to apply ability.");
            return false;
        }

        // TODO нужно ли???
        // Логичнее расположить в другом классе
//        abilitiesForLord.computeIfAbsent(
//                EntityKey.getKey(mob)
//                , k -> new ArrayList<>()
//        ).add(this);

        this.entity = mob;
        this.key = EntityKey.getKey(mob);
        this.targetPlayer = targetPlayer;
        if (targetPlayer != null) {
            targetPlayerForLords.computeIfAbsent(
                    targetPlayer
                    , k -> new ArrayList<>()
            ).add(EntityKey.getKey(mob));
        }

        return true;
    }

    @Override
    public String toString() {
        return "Ability: " + this.abilityName + ", with these categories: " + this.categories.toString();
    }

    @Override
    public NBTTagCompound toNBT() {
        NBTTagCompound tag = new NBTTagCompound();
        tag.setString("Name", this.abilityName);

//        NBTTagCompound categoriesTag = new NBTTagCompound();
//        String defaultNameCategories = "C_n";
//        int index = 0;
//        for (AbilityCategory category : this.categories) {
//            index++;
//            categoriesTag.setByte(defaultNameCategories + index, category.getByteValue());
//        }
//        tag.setTag("Categories", categoriesTag);

        return tag;
    }

    public static String processAbilityName(Class<? extends AbilityBase> abilityClass) {
        return processName(abilityClass, ABILITY_NAME_PREFIX);
    }

    public static String fromNBT(NBTTagCompound tag) {
//        String ability = tag.getString("Name");
        return tag.getString("Name");
    }

}