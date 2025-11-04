package com.purplerupter.bacchanalianmobs.etc.datastorage;

import net.minecraft.entity.ai.EntityAITasks;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.PotionEffect;

import java.util.Collection;
import java.util.List;
import java.util.Set;

public class DefaultMobData {
    public float defaultHP;
    public Collection<PotionEffect> defaultPotions;
    public List<ItemStack> defaultArmor;
    public ItemStack defaultMainHand;
    public ItemStack defaultOffHand;
    public Set<EntityAITasks.EntityAITaskEntry> defaultAITasks;

    public DefaultMobData(float defaultHP, Collection<PotionEffect> defaultPotions,
                          List<ItemStack> defaultArmor, ItemStack defaultMainHand, ItemStack defaultOffHand,
                          Set<EntityAITasks.EntityAITaskEntry> defaultAITasks
    ) {
        this.defaultHP = defaultHP;
        this.defaultPotions = defaultPotions;
        this.defaultArmor = defaultArmor;
        this.defaultMainHand = defaultMainHand;
        this.defaultOffHand = defaultOffHand;
        this.defaultAITasks = defaultAITasks;
    }
}
