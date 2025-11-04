package com.purplerupter.bacchanalianmobs.lords.loot;

import com.purplerupter.bacchanalianmobs.BacchanalianMobs;
import com.purplerupter.bacchanalianmobs.lords.ability.AbilityHydra;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentData;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemEnchantedBook;
import net.minecraft.item.ItemStack;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import static com.purplerupter.bacchanalianmobs.lords.LordsMain.getLordLevel;
import static com.purplerupter.bacchanalianmobs.lords.LordsMain.isLord;

public class LootEventHandler {
    @SubscribeEvent
    public void onMobDrops(LivingDropsEvent event) {
        EntityLivingBase entity = event.getEntityLiving();

        if (!(event.getSource().getTrueSource() instanceof EntityPlayer)) {
            return;
        }
        if (!(entity instanceof EntityLiving)) {
            return;
        }
        if (AbilityHydra.isClone(entity)) {
            return;
        }
        if (!isLord((EntityLiving) entity)) {
            return;
        }

        byte level = getLordLevel((EntityLiving) entity);
        if (level <= 0) {
            return;
        }

        for (byte i = 0; i < level; i++) {
            ItemStack enchantedBook = getRandomEnchantedBook();
            event.getDrops().add(new EntityItem(entity.world, entity.posX, entity.posY, entity.posZ, enchantedBook));
        }
    }

    private static ItemStack getRandomEnchantedBook() {
        // TODO cursed enchants too???
        ItemStack book = new ItemStack(Items.ENCHANTED_BOOK);
        Enchantment enchantment = Enchantment.REGISTRY.getRandomObject(BacchanalianMobs.random);
        if (enchantment != null) {
            ItemEnchantedBook.addEnchantment(book, new EnchantmentData(enchantment, BacchanalianMobs.random.nextInt(enchantment.getMaxLevel()) + 1));
        }
        return book;
    }
}
