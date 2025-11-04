//package com.purplerupter.bacchanalianmobs.lords.ability.main.event;
//
//import com.purplerupter.bacchanalianmobs.etc.utils.object.EntityKey;
//import com.purplerupter.bacchanalianmobs.lords.ability.utils.thorns.EnumThornsMode;
//import com.purplerupter.bacchanalianmobs.lords.ability.utils.thorns.ThornsConfig;
//import net.minecraft.entity.player.EntityPlayer;
//import net.minecraft.init.SoundEvents;
//import net.minecraft.util.EntityDamageSource;
//import net.minecraft.util.SoundCategory;
//import net.minecraftforge.event.entity.living.LivingAttackEvent;
//import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
//
//import java.util.Arrays;
//import java.util.HashMap;
//import java.util.List;
//import java.util.Map;
//
//public class AttackEvent {
//
////    public static final Map<EntityKey, ThornsConfig> thornsMap = new HashMap<>();
//
//    private static final List<String> listOfGuns = Arrays.asList(
//            "handcannon", "sawedoff", "revolver", "ak47", "m4", "thompson",
//            "pistol", "lmg", "boltaction", "flamethrower", "biogun", "rocketlauncher",
//            "minigun", "combatshotgun", "grimreaper", "pdw", "as50", "teslagun",
//            "m4_infiltrator", "goldenrevolver", "pulserifle", "lasergun", "netherblaster", "blasterrifle",
//            "powerhammer", "grenadelauncher", "aug", "sonicshotgun", "chainsaw", "scatterbeamrifle",
//            "nucleardeathray", "mac10", "mibgun", "scar", "vector", "gaussrifle", "guidedmissilelauncher",
//            "miningdrill", "tfg", "laserpistol", "shishkebap", "stielgranate", "fraggrenade"
//    );
//
//    @SubscribeEvent
//    public void onLivingAttack(LivingAttackEvent event) {
//        if (event.getEntity().world.isRemote)
//            return;
//
//        if (event.getSource().getTrueSource() instanceof EntityPlayer
//                && thornsMap.containsKey(EntityKey.getKey(event.getEntity()))
//        ) {
//
//            EntityKey key = EntityKey.getKey(event.getEntity());
//            EntityDamageSource source = (EntityDamageSource) event.getSource();
////            String weaponName = source.damageType;
//            float amount = 1F;
//            boolean finished = false;
//            EntityPlayer attacker = ((EntityPlayer) event.getSource().getTrueSource());
//
//            // If entity attacked by gun
//            if (!finished && listOfGuns.contains(source.damageType)) {
//                amount *= thornsMap.get(key).amountForGuns;
//                finished = true;
//            }
//
//            // If entity attacked by melee or by other way
//            if (!finished) {
//                amount *= thornsMap.get(key).amountForMeleeAndOther;
//                finished = true;
//            }
//
//            if (thornsMap.get(key).mode == EnumThornsMode.HP_PERCENT) {
//                amount = ( attacker.getMaxHealth() / 100F * amount );
//            }
//
//            attacker.attackEntityFrom(EntityDamageSource.MAGIC, amount);
//            attacker.world.playSound(
//                    null, // Если null, то звук будет слышен всем игрокам вокруг
//                    attacker.posX,
//                    attacker.posY,
//                    attacker.posZ,
//                    SoundEvents.ENCHANT_THORNS_HIT,
//                    SoundCategory.PLAYERS,
//                    1.0F,
//                    1.0F
//            );
//        }
//    }
//}
