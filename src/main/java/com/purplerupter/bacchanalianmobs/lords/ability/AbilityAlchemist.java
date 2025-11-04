package com.purplerupter.bacchanalianmobs.lords.ability;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.purplerupter.bacchanalianmobs.lords.ability.main.AbilityBase;
import com.purplerupter.bacchanalianmobs.lords.ability.utils.PotionEntry;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityPotion;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.PotionEffect;
import net.minecraft.potion.PotionUtils;
import net.minecraft.util.math.MathHelper;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static com.purplerupter.bacchanalianmobs.etc.utils.srp.GetEvolutionPhase.getCurrentPhase;
import static com.purplerupter.bacchanalianmobs.aaalib.config.util.ProcessArray.getNumberByIndexOrAsIs;
import static com.purplerupter.bacchanalianmobs.lords.ability.utils.AbilityExecutionUtils.mobSeeTheirTarget;

public class AbilityAlchemist extends AbilityBase {

    public final short shootRangeMinimum;
    public final short shootRangeMaximum;
    public final int shootTimeout;

    public final List<PotionEntry> potions = new ArrayList<>();

    private int timerAlchemist = 0;
    private int chanceToAnotherPotion = 0;

    public AbilityAlchemist() {
        super(AbilityAlchemist.class);

//        JsonObject config = getAbilitySpecificConfig(AbilityAlchemist.class);
        if (this.abilityConfig == null) {
            System.out.println("The ability specific config is null!");
        }

        this.shootRangeMinimum = this.abilityConfig.get("Shoot Range minimum").getAsShort();
        this.shootRangeMaximum = this.abilityConfig.get("Shoot Range maximum").getAsShort();
        this.shootTimeout = this.abilityConfig.get("Shoot Timeout").getAsInt();
    }

    public boolean applyAbility(EntityLiving mob, String targetPlayer) {
        if (!super.applyAbility(mob, targetPlayer)) {
            return false;
        }

//        JsonObject config = getAbilitySpecificConfig(AbilityAlchemist.class);
        for (JsonElement entry : this.abilityConfig.get("Potions list").getAsJsonArray()) {

            try {
                PotionEntry potionEntry = processPotionsInConfig(mob, entry.getAsJsonArray());
                if (potionEntry == null) {
                    continue;
                }
                this.potions.add(
                        potionEntry
                );

            } catch (Exception e) {
                System.out.println("Unable to process JsonEntry " + entry + " from the \"Potions list\" config as PotionEntry: ");
                e.printStackTrace();
                continue;
            }
        }

        if (this.potions.isEmpty()) {
            System.out.println("Potions list for this ability is empty. Unable to apply ability.");
            return false;
        }

        // Применить способность
//        lordsWithAlchemist.put(
//                EntityKey.getKey(mob),
//                this
//        );

        return true;
    }

    public void onUpdate() {

        this.timerAlchemist++;
        if (this.timerAlchemist >= this.shootTimeout) {
            this.timerAlchemist = 0;

            if (!mobSeeTheirTarget(this.entity)) return;

            float distanceSq = (float) this.entity.getDistanceSq(this.entity.getAttackTarget());
            if ( (distanceSq >= this.shootRangeMinimum * this.shootRangeMinimum)
                    && (distanceSq <= this.shootRangeMaximum * this.shootRangeMaximum) ) {

                EntityPlayer target = (EntityPlayer) this.entity.getAttackTarget();
                double diffX = target.posX + target.motionX - this.entity.posX;
                double diffY = target.posY + (double) target.getEyeHeight() - 1.100000023841858D - this.entity.posY;
                double diffZ = target.posZ + target.motionZ - this.entity.posZ;
                float distance = MathHelper.sqrt(diffX * diffX + diffZ * diffZ);

                Collections.shuffle(this.potions, random);
                PotionEntry selectedPotion = this.potions.get(0);
//                        PotionEntry selectedPotion = this.alchemist.potions.get(
//                                random.nextInt(this.alchemist.potions.size())
//                        );
//                        for (PotionEntry potionEntry : this.alchemist.potions) {
//                            System.out.println(potionEntry.toString());
//                        }

                EntityPotion potion = new EntityPotion(
                        this.entity.world,
                        this.entity,
                        PotionUtils.appendEffects(
                                new ItemStack(Items.SPLASH_POTION),
                                Collections.singletonList(new PotionEffect(
                                        selectedPotion.potion, selectedPotion.duration, selectedPotion.level - 1 // level = amplifier + 1
                                ))
                        )
                );

                potion.rotationPitch -= -20.0F;
                potion.shoot(diffX, diffY + (double) (distance * 0.2F), diffZ, 0.75F, 8.0F);
                this.entity.world.spawnEntity(potion);

                }
            }

    }

    public void onAttackVictim(LivingAttackEvent event) {

    }

    @Override
    public void onAttackAttacker(LivingAttackEvent event) {

    }

    @Override
    public void onHurtVictim(LivingHurtEvent event) {

    }

    @Override
    public void onHurtAttacker(LivingHurtEvent event) {

    }

    public void onDeath(LivingDeathEvent event) {

    }

    @Override
    public void onProjectileHit(LivingHurtEvent event) {

    }

    private static PotionEntry processPotionsInConfig(EntityLiving mob, JsonArray configEntry) {
        PotionEntry entry = null;

        try {
            byte evolutionPhase = getCurrentPhase(mob);

            String potionId = configEntry.get(0).getAsString();
            short level = configEntry.get(1).getAsShort();
            int duration = getNumberByIndexOrAsIs(configEntry.get(2), evolutionPhase);

            entry = new PotionEntry(potionId, level, duration);
        } catch (Exception e) {
            System.out.println("Something went wrong when try to get potion entry. Mob: " + mob + " // config: " + (configEntry != null ? configEntry.toString() : "NULL"));
            e.printStackTrace();
        }

//        System.out.println("Potion Entry: " + entry.toString()); // TODO delete

        return entry;
    }

}
