// Отличается от XRayEntityAI тем, что не использует fake player, а использует реального игрока с его актуальными координатами как цель
package com.purplerupter.bacchanalianmobs.sight;

import com.purplerupter.bacchanalianmobs.aiutils.attribute.followrange.FollowRangeUtils;
import com.purplerupter.bacchanalianmobs.sight.main.EnumXRayMode;
import com.purplerupter.bacchanalianmobs.sight.main.SightTags;
import com.purplerupter.bacchanalianmobs.sight.tracking.TrackXRayAttackers;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;
import net.minecraftforge.common.DimensionManager;
import net.minecraftforge.fml.common.FMLCommonHandler;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static com.purplerupter.bacchanalianmobs.BacchanalianMobs.debug;

import static com.purplerupter.bacchanalianmobs.aiutils.target.LawfulTarget.lawfulTarget;
import static com.purplerupter.bacchanalianmobs.sight.tracking.SetTargetAndProcessIconsNBT.setTargetAndProcessNBT;

// TODO нужно устанавливать атрибут follow range внутри ИИ!
public class XRayExactEntityAI extends EntityAIBase {

    // Объекты
    private EntityLiving mob;
    private World world;
    private short dimension;
    private String targetName;
    private EntityPlayer target;
    // Если цель моба это null в течении этого кол-ва секунд - моб попытается найти другую цель
//    private int findTargetFailedAttempts = 15;
    private int findTargetFailedAttempts = 0;
    public static final int findTargetFailedAttemptsMAX = 15; // TODO advanced config
    private boolean findTargetAttempt = false;

    // Поиск
    private short distance = -1;
    private int difX = 0;
    private int difZ = 0;
    private boolean fail = false;
    private boolean failComplete = false;
    private boolean waitToSetTarget = false;

    // Таймеры
    private int timer = 0;
    private int interval = 20;
    private boolean sContinue = true;

    private int timer2 = 0;
    private int interval2 = 40 + (short)(this.interval * (short)10 / (short)100);

    public boolean stop = false;

    // Поиск других игроков, если цель не удалось найти (null)
    private Map<Integer, EntityPlayer> nearbyPlayers = new HashMap<>();

    public XRayExactEntityAI(EntityLiving mob, World world, short distance, String targetName) {
        this.mob = mob;
        this.world = world;
        this.distance = distance;
        this.dimension = (short) mob.dimension;
        this.targetName = targetName;
        this.target = null;
    }

    public XRayExactEntityAI(EntityLiving mob, World world, short distance, EntityPlayer target) {
        this.mob = mob;
        this.world = world;
        this.distance = distance;
        this.dimension = (short) mob.dimension;
        this.target = target;
    }

    @Override
    public boolean shouldExecute() {
        boolean shouldExecute;

        if (this.target == null && (this.targetName != null && !this.targetName.isEmpty())) {
            getTargetByName();
        }

        if (this.target == null) {
            if (this.findTargetFailedAttempts <= 0) {
//                return findTargetNearby() && lawfulTarget(this.target, this.dimension);
//                shouldExecute = findTargetNearby() && lawfulTarget(this.target, this.dimension);
                shouldExecute = findTargetNearby(); // Проверка lawfulTarget() уже выполнена в этом методе
                if (!shouldExecute) {
                    resetFollowRange();
                }
                return shouldExecute;
            }

            if (this.mob.ticksExisted % 20 == 0) {
                getTargetByName();
                this.findTargetAttempt = true;
            }

            if (this.findTargetAttempt && this.target == null) {
                this.findTargetFailedAttempts -= 1;
                this.findTargetAttempt = false;
            }
            return false;

        } else {
//            return lawfulTarget(this.target, this.dimension);
            shouldExecute = lawfulTarget(this.target, this.dimension);
            if (!shouldExecute) {
                resetFollowRange();
            }
            return shouldExecute;
        }
    }

    private void getTargetByName() {
        try {
            this.target = FMLCommonHandler.instance().getMinecraftServerInstance().getPlayerList().getPlayerByUsername(this.targetName);
        } catch (Exception e) {
            if (debug) { System.out.println("Unable to find target player by name!"); }
            if (debug) { e.printStackTrace(); } // В теории, это очень вероятно может быть спам.
        }
    }

    @Override
    public void startExecuting() {
        this.findTargetFailedAttempts = findTargetFailedAttemptsMAX;

        FollowRangeUtils.getAndSaveNormalFollowRange(this.mob);
        FollowRangeUtils.changeFollowRange(this.mob, this.distance);

        /**
         * Dynamic Stealth compat
         */
        String name = null;
        if ( (this.targetName == null || this.targetName.isEmpty()) && this.target != null ) {
            name = this.target.getName();
        } else if (this.targetName != null && !this.targetName.isEmpty()) {
            name = this.targetName;
        } else {
            // TODO add debug
        }
        this.mob.getEntityData().setString(SightTags.TARGET_NAME_TAG, name);
    }

    @Override
    public boolean shouldContinueExecuting() {
        if (this.mob.isDead) {
            tryResetHUDState();
            return false;
        }

//        if (this.target == null) {
        if (this.target == null || !this.target.isEntityAlive() || this.target.isCreative() || this.target.isSpectator()) {
            return false;
        }

        if (this.stop) {
//            tryResetHUDState();
            return false;
        }

        this.timer++;
        if (this.timer >= this.interval) {
            this.timer = 0;
            this.dimension = (short) this.mob.dimension;
            if (lawfulTarget(this.target, this.dimension)) {
                this.sContinue = true;
                return true;
            } else {
                this.sContinue = false;
                return false;
            }
        }

        return this.sContinue;
    }

    public void tryResetHUDState() {
        if (this.target != null) {
            TrackXRayAttackers.removeAttackerFromPlayerList(this.target, this.mob, EnumXRayMode.EXACT);
        }
    }

    @Override
    public void resetTask() {
        tryResetHUDState();
        resetFollowRange();
    }

    @Override
    public void updateTask() {

        // Если у моба уже есть другая цель для атаки - ждать, пока моб потеряет цель, и тогда назначить игрока-маяка целью
        if (this.waitToSetTarget) {
            if (this.mob.getAttackTarget() == null) {
//                this.mob.setAttackTarget(this.target);
                setTargetAndProcessNBT(this.mob, this.target, this.target, EnumXRayMode.EXACT);
                this.waitToSetTarget = false;
            }
        }

        // Проводить проверку не каждый тик для экономии ресурсов. Излишняя точность в данном случае не нужна.
        this.timer2++;
        if (this.timer2 >= this.interval2) {
            this.timer2 = 0;

            // Если проверка расстояния выдала ложь - моб перестаёт атаковать игрока-маяка
            if (this.fail && !this.failComplete) {
//                this.mob.setAttackTarget(null);
                setTargetAndProcessNBT(this.mob, null, this.target, EnumXRayMode.EXACT);
                // Дополнительный флаг, чтобы цель атаки (то есть - игрок-маяк) сбросился только один раз, а последующие цели не сбрасывались
                this.failComplete = true;
            }

            // Проверить - находится ли игрок-маяк достаточно близко к мобу, и доступен ли он
            if (lawfulTarget(this.target, (short) this.mob.dimension)) {
                this.difX = Math.abs(this.mob.chunkCoordX - this.target.chunkCoordX);
                if (this.difX <= this.distance) {
                    this.difZ = Math.abs(this.mob.chunkCoordZ - this.target.chunkCoordZ);
                    if (this.difZ <= this.distance) {

                        this.fail = false;
                        this.failComplete = false;
                        // Если у моба нет цели - задать игрока-маяка как цель
                        if (this.mob.getAttackTarget() == null) {
//                            this.mob.setAttackTarget(this.target);
                            setTargetAndProcessNBT(this.mob, this.target, this.target, EnumXRayMode.EXACT);
                        } else { // Иначе - ждать, пока моб не останется без цели
                            this.waitToSetTarget = true;
                        }

                    } else { this.fail = true; }
                } else { this.fail = true; }

            } else { this.fail = true; }
        }
    }

    // TODO это копипаста из XRayEntityAI! Нужно сделать один общий метод на два класса!
    private boolean findTargetNearby() {
        this.dimension = (short) this.mob.dimension;
        try { // Null если на сервере нет игроков?
//            for (EntityPlayerMP player : FMLCommonHandler.instance().getMinecraftServerInstance().getPlayerList().getPlayers()) {
//                if (player.dimension == this.dimension) {
            for (EntityPlayer player : DimensionManager.getWorld(dimension).playerEntities) {

                int pCX = player.chunkCoordX;
                int mCX = this.mob.chunkCoordX;
                if (Math.abs(pCX - mCX) <= this.distance) {

                    int pCZ = player.chunkCoordZ;
                    int mCZ = this.mob.chunkCoordZ;
                    if (Math.abs(pCZ - mCZ) <= this.distance) {

//                                if (player.isCreative() || player.isSpectator()) {
////                                System.out.println("Error! Player " + player.getName() + " is in creative or spectrator mode.");
//                                    continue;
//                                }
                        if (!lawfulTarget(player)) {
                            continue;
                        }

//                        System.out.println("Player " + player.getName() + " is close enough to the mob.");
//                        this.pCX = pCX;
//                        this.pCZ = pCZ;
                        this.nearbyPlayers.put((int) this.mob.getDistanceSq(player), player);

//                        } else { return false; }
                    } else { continue; }
//                    } else { return false; }
                } else { continue; }
            }

            // А ведь можно просто использовать world.getClosestPlayerToEntity, но я этого не сделал
            int minimum = Integer.MIN_VALUE;
            if (!this.nearbyPlayers.isEmpty()) {
                minimum = Collections.min( this.nearbyPlayers.keySet() );

            }
//            else { System.out.println("Error! The nearby players map is empty."); }

            if (minimum != Integer.MIN_VALUE) {
                this.target = this.nearbyPlayers.get(minimum);
//                this.setTarget = true; // TODO нужно ли?
                return true;

            }
//            else { System.out.println("Error! The minimum value not set."); }

        } catch (Exception e) { e.printStackTrace(); }
        return false;
    }

    private void resetFollowRange() {
        FollowRangeUtils.setNormalFollowRangeForEntity(this.mob);
    }

}
