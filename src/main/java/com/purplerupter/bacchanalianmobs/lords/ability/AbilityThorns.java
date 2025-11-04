package com.purplerupter.bacchanalianmobs.lords.ability;

import com.purplerupter.bacchanalianmobs.lords.ability.main.AbilityBase;
import com.purplerupter.bacchanalianmobs.lords.ability.utils.thorns.EnumThornsMode;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.SoundEvents;
import net.minecraft.util.EntityDamageSource;
import net.minecraft.util.SoundCategory;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;

import java.util.Arrays;
import java.util.List;

//import static com.purplerupter.bacchanalianmobs.lords.ability.main.event.AttackEvent.thornsMap;

public class AbilityThorns extends AbilityBase {

//    public final EnumThornsMode thornsMode;
//    private final float amountForGuns;
//    private final float amountForMeleeAndOther;

    public EnumThornsMode mode;
    public float amountForGuns;
    public float amountForMeleeAndOther;

    // TODO cringe
    private static final List<String> listOfGuns = Arrays.asList(
            "handcannon", "sawedoff", "revolver", "ak47", "m4", "thompson",
            "pistol", "lmg", "boltaction", "flamethrower", "biogun", "rocketlauncher",
            "minigun", "combatshotgun", "grimreaper", "pdw", "as50", "teslagun",
            "m4_infiltrator", "goldenrevolver", "pulserifle", "lasergun", "netherblaster", "blasterrifle",
            "powerhammer", "grenadelauncher", "aug", "sonicshotgun", "chainsaw", "scatterbeamrifle",
            "nucleardeathray", "mac10", "mibgun", "scar", "vector", "gaussrifle", "guidedmissilelauncher",
            "miningdrill", "tfg", "laserpistol", "stielgranate", "fraggrenade"
    ); // TODO перенести в общий класс

    public AbilityThorns() {
        super(AbilityThorns.class);

        if (this.abilityConfig == null) {
            System.out.println("The ability specific config is null!");
        }

//        this.thornsMode = EnumThornsMode.fromString(
//                this.abilityConfig.get("Mode").getAsString()
//        );
//
//        if (this.thornsMode == null) {
//            System.out.println("Thorns mode is null"); // TODO delete
//        }
//
//        this.amountForGuns = this.abilityConfig.get("Amount for guns").getAsFloat();
//        this.amountForMeleeAndOther = this.abilityConfig.get("Amount for melee and other").getAsFloat();
    }

    public boolean applyAbility(EntityLiving mob, String targetPlayer) {
        if (!super.applyAbility(mob, targetPlayer)) {
            return false;
        }

//        thornsMap.put(EntityKey.getKey(mob),
//                ThornsConfig.getUniversalConfig(this.abilityConfig)
//        );

        this.mode = EnumThornsMode.fromString(
                this.abilityConfig.get("Mode").getAsString()
        );
        this.amountForGuns = this.abilityConfig.get("Amount for guns").getAsFloat();
        this.amountForMeleeAndOther = this.abilityConfig.get("Amount for melee and other").getAsFloat();

        return true;
    }

    public void onUpdate() {

    }

    @Override
    public void onAttackVictim(LivingAttackEvent event) {
        EntityPlayer attacker;
        EntityDamageSource source;

        try {
            attacker = (EntityPlayer) event.getSource().getTrueSource();
            source = (EntityDamageSource) event.getSource();

        } catch (Exception e) {
            return;
        }
        if (attacker == null || source == null) {
            return;
        }

//        EntityKey key = EntityKey.getKey(this.entity);
//            String weaponName = source.damageType;
        float amount = 1F;
        boolean finished = false;

        // If entity attacked by gun
        if (!finished && listOfGuns.contains(source.damageType)) {
            amount = this.amountForGuns;
            finished = true;
        }

        // If entity attacked by melee or by other way
        if (!finished) {
            amount = this.amountForMeleeAndOther;
//            finished = true;
        }

        if (this.mode == EnumThornsMode.HP_PERCENT) {
            amount = ( attacker.getMaxHealth() / 100F * amount );
        }

        attacker.attackEntityFrom(EntityDamageSource.MAGIC, amount);
        attacker.world.playSound(
                null, // Если null, то звук будет слышен всем игрокам вокруг
                attacker.posX,
                attacker.posY,
                attacker.posZ,
                SoundEvents.ENCHANT_THORNS_HIT,
                SoundCategory.PLAYERS,
                1.0F,
                1.0F
        );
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

    @Override
    public void onDeath(LivingDeathEvent event) {

    }

    @Override
    public void onProjectileHit(LivingHurtEvent event) {

    }

}
