package com.purplerupter.bacchanalianmobs.lords.ability;

import com.google.gson.JsonElement;
import com.purplerupter.bacchanalianmobs.BacchanalianMobs;
import com.purplerupter.bacchanalianmobs.aaalib.debug.Crash;
import com.purplerupter.bacchanalianmobs.etc.utils.entity.ChildEntities;
import com.purplerupter.bacchanalianmobs.etc.utils.object.EntityKeyLong;
import com.purplerupter.bacchanalianmobs.lords.ability.main.AbilityBase;
import com.purplerupter.bacchanalianmobs.lords.ability.utils.minions.MinionEntityAITask;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;

import java.util.Map;

import static com.purplerupter.bacchanalianmobs.etc.MobList.isMobInList;
import static com.purplerupter.bacchanalianmobs.lords.LordsMain.LORD_NBT_PREFIX;

public class AbilityMinions extends AbilityBase {

    public static final String MINION_NBT_TAG = LORD_NBT_PREFIX + "Minion";
    public static final String MINION_ALIVE_DISTANCE_NBT_TAG = LORD_NBT_PREFIX + "MaxDistance";

    public static final String MINIONS_COUNT_NBT_TAG = LORD_NBT_PREFIX + "MinionsCount";
    public static final String LIST_OF_MINIONS_NBT_TAG = LORD_NBT_PREFIX + "ListOfMinions";
//    public short minionsCount = Short.MIN_VALUE;
    public short minionsCount;

//    private static final List<? extends EntityLiving> childClasses = new ArrayList<>(Arrays.asList(
//            EntityZombie.class,
//            EntityZombieVillager.class,
//            EntityHusk.class,
//            EntityPigZombie.class
//    ));

//    public static final Map<EntityKey, List<EntityLiving>> MINION_MOBS_FOR_LORDS = new HashMap<>();
    public EntityKeyLong keyLong = null; // TODO заменить на TBUK

    public short minCount;
    public short maxCount;
    public short maximumDistance;
    public short cooldown;
    public short maximumDistanceToStayAlive = Short.MIN_VALUE;

    private boolean timerActive = false;
    private int timer = 0;

    private Class<? extends Entity> minionGround;
    private boolean minionGroundIsChild;
    private Class<? extends Entity> minionAir;
    private boolean minionAirIsChild;

    public static final String SAME_MOB_STRING = "SAME_MOB";
    private boolean failure = false;

    public AbilityMinions() {
        super(AbilityMinions.class);
    }

    public boolean applyAbility(EntityLiving mob, String targetPlayer) {
        if (!super.applyAbility(mob, targetPlayer)) {
            return false;
        }

        if ( !this.abilityConfig.has("Count min") || !this.abilityConfig.has("Count max") ||
                !this.abilityConfig.has("Maximum distance to target") || !this.abilityConfig.has("Cooldown seconds") ) {
            return false;
        }

        this.minCount = this.abilityConfig.get("Count min").getAsShort();
        this.maxCount = this.abilityConfig.get("Count max").getAsShort();
        this.maximumDistance = this.abilityConfig.get("Maximum distance to target").getAsShort();
        this.cooldown = (short) (this.abilityConfig.get("Cooldown seconds").getAsShort() * 20);

        if (this.abilityConfig.has("Maximum distance to stay alive")) {
            this.maximumDistanceToStayAlive = this.abilityConfig.get("Maximum distance to stay alive").getAsShort();
        }

        this.keyLong = EntityKeyLong.getKeyFromEntity(mob);

        for (Map.Entry<String, JsonElement> entry : this.abilityConfig.get("Mob types").getAsJsonObject().entrySet()) {
            if (!entry.getValue().getAsJsonObject().has("Mob list")) {
                continue;
            }
            if (!isMobInList(
                    EntityList.getKey(this.entity).toString(),
                    entry.getValue().getAsJsonObject().get("Mob list").getAsString()
            )) {
                continue;
            }

            /**
             * 1 = ground
             * 2 = air
             */
            String minionGroundString = entry.getValue().getAsJsonObject().get("Minion default").getAsString();
            if (minionGroundString.equals(SAME_MOB_STRING)) {
                try {
                    minionGroundString = EntityList.getKey(this.entity).toString();
                } catch (NullPointerException e) {
                    failure = true;
                }
            }

            if (!failure) {

                processMinionMob(minionGroundString, (byte) 1);

                if (entry.getValue().getAsJsonObject().has("Minion air")) {
                    String minionAirString = entry.getValue().getAsJsonObject().get("Minion air").getAsString();

                    if (minionAirString.equals(SAME_MOB_STRING)) {
                        try {
                            minionAirString = EntityList.getKey(this.entity).toString();
                        } catch (NullPointerException e) {
                            failure = true;
                        }
                    }

                    processMinionMob(minionAirString, (byte) 2);
                }
            }
            break;
        }

        return true;
    }

    private void processMinionMob(String minionString, byte type) {

        boolean child = false;
        String[] split = minionString.split(":");
        if (split.length > 2) {
            for (int i = 2; i < split.length; i++) {

                /**
                 * TODO
                 * дополнительный контент, дополнительные варианты
                 */

                if (split[i].equals("child")) {
                    child = true;
                    continue;
                }

            }

            minionString = split[0] + ":" + split[1];
        }

        Class<? extends Entity> entityClass = EntityList.getClass(new ResourceLocation(minionString));

        if (entityClass == null) {
            System.err.println("Entity class is null!");
            Crash.crashGame();
        }

        switch (type) {
            case 1:
                this.minionGround = entityClass;
                this.minionGroundIsChild = child;
                break;

            case 2:
                this.minionAir = entityClass;
                this.minionAirIsChild = child;
                break;

            default:
                System.err.println("Invalid minion type! It must be '1' or '2', but it is " + type);
                Crash.crashGame();
                break;
        }
    }

    @Override
    public void onUpdate() {

        if (this.failure) {
            return;
        }

        if (this.timerActive) {
            this.timer++;
        }

        if (this.entity.ticksExisted % 40 == 0) {
            if (this.entity.getAttackTarget() != null && (this.entity.getAttackTarget() instanceof EntityPlayer)) {

                if (this.entity.canEntityBeSeen(this.entity.getAttackTarget()) &&
                        this.entity.getDistanceSq(this.entity.getAttackTarget()) <= this.maximumDistance * this.maximumDistance) {

                    this.timerActive = true;

//                    short minionsCount;
//                    if (this.minionsCount == Short.MIN_VALUE) {
//                        if (this.entity.getEntityData().hasKey(MINIONS_COUNT_NBT_TAG)) {
//                            minionsCount = this.entity.getEntityData().getShort(MINIONS_COUNT_NBT_TAG);
//                        } else {
//                            minionsCount = 0;
//                        }
//                    } else {
//                        minionsCount = this.minionsCount;
//                    }
                    if (this.entity.getEntityData().hasKey(MINIONS_COUNT_NBT_TAG)) {
                        this.minionsCount = this.entity.getEntityData().getShort(MINIONS_COUNT_NBT_TAG);
                    } else {
                        this.minionsCount = 0;
                    }

                    if (this.minionsCount < this.maxCount &&
                            (this.minionsCount == 0 || this.timer >= this.cooldown) ) {
                        this.timer = 0;
                        NBTTagCompound minionsList;
                        if (this.entity.getEntityData().hasKey(LIST_OF_MINIONS_NBT_TAG)) {
                            minionsList = this.entity.getEntityData().getCompoundTag(LIST_OF_MINIONS_NBT_TAG);
                        } else {
                            minionsList = new NBTTagCompound();
                        }
                        for (short i = 1; i <= this.minCount; i++) {

                            try {
                                Entity minion;

                                // flying minion for flying target (and owners too)
//                                if (this.entity.getAttackTarget().isAirBorne) {
                                if (this.entity.getAttackTarget().isAirBorne || this.entity.isAirBorne) {
//                                    minion = this.minionAir.getConstructor(new Class[]{World.class}).newInstance(this.entity.world);
                                    minion = this.minionAir.getConstructor(World.class).newInstance(this.entity.world);
//                                    minion.setPosition(this.entity.posX, this.entity.posY + this.entity.getEyeHeight(), this.entity.posZ);
                                    minion.setPosition(this.entity.posX, this.entity.posY + this.entity.height, this.entity.posZ);
                                }
                                else {
//                                    minion = this.minionGround.getConstructor(new Class[]{World.class}).newInstance(this.entity.world);
                                    minion = this.minionGround.getConstructor(World.class).newInstance(this.entity.world);
                                    minion.setPosition(this.entity.posX, this.entity.posY, this.entity.posZ);

                                    if (this.minionGroundIsChild) {
//                                        try {
//                                            Method setChildMethod = entity.getClass().getMethod("setChild", boolean.class);
//                                            setChildMethod.invoke(entity, true);
//                                        } catch (NoSuchMethodException ignored) { }
                                        ChildEntities.makeEntityChild((EntityLiving) minion);
                                    }
                                }

//                                minion.getEntityData().setString(MINION_NBT_TAG, this.key.toString());
                                minion.getEntityData().setString(MINION_NBT_TAG, this.keyLong.toString());
                                minion.getEntityData().setShort(MINION_ALIVE_DISTANCE_NBT_TAG, this.maximumDistanceToStayAlive);
                                minion.setCustomNameTag("Minion " + minion.getName());
                                this.entity.world.spawnEntity(minion);
                                ((EntityLiving) minion).setAttackTarget(this.entity.getAttackTarget());
                                ((EntityLiving) minion).tasks.addTask(MinionEntityAITask.PRIORITY, new MinionEntityAITask(
                                        (EntityLiving) minion, this.entity, this.maximumDistanceToStayAlive
                                ));

                                int randomNumber;
                                while (true) {
                                    randomNumber = BacchanalianMobs.random.nextInt(10_000);
                                    boolean exists = false;
                                    for (String key : minionsList.getKeySet()) {
                                        if (Integer.parseInt(key) == randomNumber) {
                                            exists = true;
                                            break; // нашли совпадение — выходим и генерируем новое число
                                        }
                                    }
                                    if (!exists) break; // если совпадений нет — выходим из while
                                }

                                minionsList.setString(String.valueOf(randomNumber),
                                        EntityKeyLong.getKeyFromEntity(minion).toString()
                                );
                                // TODO внутри цикла или после него
                                this.entity.getEntityData().setTag(LIST_OF_MINIONS_NBT_TAG, minionsList);

                                this.minionsCount += 1;
//                                this.entity.getEntityData().setShort(MINIONS_COUNT_NBT_TAG, i);
                                this.entity.getEntityData().setShort(MINIONS_COUNT_NBT_TAG, this.minionsCount);

                            } catch (Exception e) {
                                System.err.println("Entity: " + this.entity);
                                System.err.println("Minion (Air): " + this.minionAir);
                                System.err.println("Minion (Ground): " + this.minionGround);
                                e.printStackTrace();
                                Crash.crashGame();
                            }

                        }
                        // TODO внутри цикла или после него
//                        this.entity.getEntityData().setTag(LIST_OF_MINIONS_NBT_TAG, minionsList);
                    }

                } else {
                    this.timerActive = false;
                }

            }
        }

//        if (this.entity.ticksExisted % 20 == 0) {
////            System.out.println("Minions! Test...");
//
//            if (!this.entity.world.isRemote && this.entity.world instanceof WorldServer) {
//                WorldServer worldServer = (WorldServer) this.entity.world;
//
////                worldServer.spawnParticle(
////                        EnumParticleTypes.EXPLOSION_NORMAL,
////                        this.entity.posX, this.entity.posY, this.entity.posZ,
////                        1, (double) 0, (double) 0, (double) 0, 0
////                );
//
//                worldServer.spawnParticle(
//                        EnumParticleTypes.SMOKE_NORMAL,
//                        this.entity.posX, this.entity.posY, this.entity.posZ,
//                        5, 0.5, 0.5, 0.5, 0.01
//                );
//            }
//        }
    }

    @Override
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

    @Override
    public void onDeath(LivingDeathEvent event) {

    }

    @Override
    public void onProjectileHit(LivingHurtEvent event) {

    }
}
