package com.purplerupter.bacchanalianmobs.lords.ability;

import com.purplerupter.bacchanalianmobs.content.BlocksAll;
import com.purplerupter.bacchanalianmobs.aiutils.positionfinder.special.AbilityOverheatLavaSpreading;
import com.purplerupter.bacchanalianmobs.aiutils.positionfinder.utils.BlockPosFinderUtils;
import com.purplerupter.bacchanalianmobs.etc.satellite.SatelliteMob;
import com.purplerupter.bacchanalianmobs.etc.satellite.SatelliteType;
import com.purplerupter.bacchanalianmobs.lords.LordsMain;
import com.purplerupter.bacchanalianmobs.lords.ability.main.AbilityBase;
import net.minecraft.block.Block;
import net.minecraft.block.BlockSnow;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.EntityMagmaCube;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EntityDamageSource;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;

import java.util.Arrays;
import java.util.List;

import static com.purplerupter.bacchanalianmobs.lords.ability.utils.overheat.MagmaCubeNameI18n.getMagmaCubeName;

public class AbilityOverheat extends AbilityBase {

    public static final List<DamageSource> IMMUNE_DAMAGE_SOURCES = Arrays.asList(
            DamageSource.ON_FIRE, DamageSource.IN_FIRE, DamageSource.HOT_FLOOR, DamageSource.LAVA
    );

    public boolean burnAfterAttackVictimEnabled = true;
    public boolean burnAfterAttackAttackerEnabled = true;
    public int burnTimeAfterAttack = 8;

    public boolean regenerationInLavaEnabled = true;
    public int regenerationInLavaInterval = 20;
    public float regenerationInLavaPercent = 10.0F;

    public boolean lavaSpreadEnabled = true;
    public int radiusForLavaSpread = 8;
    public int lavaSpreadInterval = 14;
    public int lavaSpreadIntervalOffset = 10;

    public static final String MAGMA_CUBE_SATELLITE_NBT_TAG = LordsMain.LORD_NBT_PREFIX + "MagmaCubeSatellite";
    public boolean projectilesToMagmaCubeConvertingEnabled = true;
    public int convertedMagmaCubesMaxCount = 15;

    public boolean meltNearbyBlocks = true;
    public boolean igniteNearbyBlocks = true;
    public boolean igniteBlockUnderTheFeet = true;

    private static final byte heatAreaSizeXZ = 6;
    private static final byte heatAreaSizeY = 2;

    private static final byte igniteAreaSizeXZ = 4;
    private static final byte igniteAreaSizeY = 2;
//    private static final float igniteChance = 0.1F;
    private static final float igniteChance = 0.2F;

    private int lavaSwimTickCounter = 0;

    private int lavaSpreadTimer = 0;
    private int lavaSpreadRandomInterval = this.lavaSpreadInterval * 20;

    public AbilityOverheat() {
        super(AbilityOverheat.class);
    }

    @Override
    public boolean applyAbility(EntityLiving mob, String targetPlayer) {
        if (!super.applyAbility(mob, targetPlayer)) {
            return false;
        }

        this.entity.isImmuneToFire = true;

        this.burnAfterAttackAttackerEnabled = this.abilityConfig.get("Burn after attack - attacker").getAsBoolean();
        this.burnAfterAttackVictimEnabled = this.abilityConfig.get("Burn after attack - victim").getAsBoolean();
        this.burnTimeAfterAttack = this.abilityConfig.get("Burn time after attack").getAsInt();

        this.regenerationInLavaEnabled = this.abilityConfig.get("HP regeneration in lava").getAsBoolean();
        this.regenerationInLavaPercent = this.abilityConfig.get("Percentage of HP restored per one regeneration in lava").getAsFloat();
        this.regenerationInLavaInterval = this.abilityConfig.get("Interval between regeneration in lava").getAsInt();
        this.regenerationInLavaInterval *= 20;

        this.lavaSpreadEnabled = this.abilityConfig.get("Lava spread").getAsBoolean();
        this.radiusForLavaSpread = this.abilityConfig.get("Radius for lava spread").getAsInt();
        this.lavaSpreadInterval = this.abilityConfig.get("Lava spread interval").getAsInt();
        this.lavaSpreadInterval *= 20;
        this.lavaSpreadIntervalOffset = this.abilityConfig.get("Lava spread interval offset").getAsInt() ;
        this.lavaSpreadIntervalOffset *= 20;

        this.lavaSpreadRandomInterval *= 20;

        this.projectilesToMagmaCubeConvertingEnabled = this.abilityConfig.get("Convert projectiles to magma cube").getAsBoolean();
        this.convertedMagmaCubesMaxCount = this.abilityConfig.get("Max count of converted magma cubes").getAsInt();

        this.meltNearbyBlocks = this.abilityConfig.get("Melt nearby blocks (snow and ice)").getAsBoolean();
        this.igniteNearbyBlocks = this.abilityConfig.get("Ignite nearby flammable blocks").getAsBoolean();
        this.igniteBlockUnderTheFeet = this.abilityConfig.get("Ignite block under the feet").getAsBoolean();

        return true;
    }

    @Override
    public void onUpdate() {
        if (this.lavaSpreadEnabled) {
            this.lavaSpreadTimer++;

            if (this.entity.ticksExisted % 20 == 0) {
                this.lavaSpreadRandomInterval =
                        this.lavaSpreadInterval +
                        (int) (Math.random() * this.lavaSpreadIntervalOffset *
                                (this.entity.getRNG().nextBoolean() ? 1 : -1)
                        );
            }
            if (this.lavaSpreadTimer >= this.lavaSpreadRandomInterval) {
                this.lavaSpreadTimer = 0;

                spreadLavaNearby();

            }
        }

        if (this.igniteBlockUnderTheFeet) {
            if (this.entity.ticksExisted % 10 == 0) {
                igniteBlockUnderFeet(new BlockPos(this.entity));
            }
        }

        if (this.entity.ticksExisted % 20 == 0) {

            BlockPos entityPos = new BlockPos(this.entity);

            if (this.regenerationInLavaEnabled) {
                if (this.entity.world.getBlockState(entityPos).getMaterial() == Material.LAVA) {
                    this.lavaSwimTickCounter += 20;
                } else {
                    this.lavaSwimTickCounter = 0;
                }

                if (this.lavaSwimTickCounter >= this.regenerationInLavaInterval) {
                    regenHealthByLavaSwim();
                }
            }

            if (this.meltNearbyBlocks)
                meltNearbyBlocks(this.entity.world, entityPos);
            if (this.igniteNearbyBlocks)
                igniteNearbyFlammable(this.entity.world, entityPos);

            //

        }
    }

    @Override
    public void onAttackVictim(LivingAttackEvent event) {

    }

    @Override
    public void onAttackAttacker(LivingAttackEvent event) {

    }

    @Override
    public void onHurtVictim(LivingHurtEvent event) {
        if (!(event.getSource() instanceof EntityDamageSource)) { // TODO нужно ли?
            if (IMMUNE_DAMAGE_SOURCES.contains(event.getSource())) {
                event.setCanceled(true);
                return;
            }
        }

        Entity source = event.getSource().getTrueSource();
        if (this.burnAfterAttackVictimEnabled) {
            if (source instanceof EntityLivingBase) {
                if (source instanceof EntityPlayer) {
                    if (((EntityPlayer) source).isCreative() || ((EntityPlayer) source).isSpectator()) {
                        return;
                    }
                }
                source.setFire(this.burnTimeAfterAttack);
            }
        }
    }

    @Override
    public void onHurtAttacker(LivingHurtEvent event) {
        if (this.burnAfterAttackAttackerEnabled) {
            if (event.getEntity() instanceof EntityLivingBase) {
                if (event.getEntity() instanceof EntityPlayer) {
                    if (((EntityPlayer) event.getEntity()).isCreative() || ((EntityPlayer) event.getEntity()).isSpectator()) {
                        return;
                    }
                }
                event.getEntity().setFire(this.burnTimeAfterAttack);
            }
        }
    }

    @Override
    public void onDeath(LivingDeathEvent event) {

    }

    @Override
    public void onProjectileHit(LivingHurtEvent event) {
        if (event.getAmount() <= 0.01) {
            // fake event
            return;
        }

        Entity projectile = event.getSource().getImmediateSource();
        if (projectile == null) {
            return;
        }

//        double victimX = event.getEntity().posX;
//        double victimY = event.getEntity().posY;
//        double victimZ = event.getEntity().posZ;

//        double hitX = projectile.posX;
//        double hitY = projectile.posY;
//        double hitZ = projectile.posZ;

        EntityMagmaCube convertedMagmaCube = new EntityMagmaCube(this.entity.world);
        convertedMagmaCube.setPosition(projectile.posX, projectile.posY, projectile.posZ);
        convertedMagmaCube.setCustomNameTag(
                getMagmaCubeName() + " " +
                convertedMagmaCube.getName()
        );

        // Рассчитываем угол поворота
        double deltaX = event.getEntity().posX - projectile.posX;
        double deltaZ = event.getEntity().posZ - projectile.posZ;
        float angle = (float) Math.atan2(deltaZ, deltaX);

        // Поворачиваем моба
        convertedMagmaCube.rotationYaw = angle * (180F / (float) Math.PI);
        // TODO разворот взгляда по направлению к стрелку не работает - моб смотрит в другую сторону

        // Отметить как моба-спутника
        convertedMagmaCube.getEntityData().setByte(
                SatelliteMob.SATELLITE_ENUM_TYPE_NBT_TAG,
//                SatelliteMob.SatelliteTypeHUYHUYHUY.OVERHEAT_CONVERTED_MAGMACUBE.getByteValue()
                SatelliteType.OVERHEAT_CONVERTED_MAGMACUBE.getByteValue()
        );

        this.entity.world.spawnEntity(convertedMagmaCube);
    }

    private void spreadLavaNearby() {

        if (this.entity.getAttackTarget() == null) {
            return;
        }

        final BlockPos posToLava = AbilityOverheatLavaSpreading.getNearbyPosForLava(
                this.entity.world,
                new BlockPos(this.entity),
                this.radiusForLavaSpread
        );
        if (posToLava == null) {
            return;
        }

        this.entity.world.setBlockState(
                posToLava,
                BlocksAll.TIMED_LAVA.getDefaultState()
        );

    }

    private void igniteBlockUnderFeet(BlockPos pos) {
        if (!BlockPosFinderUtils.isValidSpotForFire(this.entity.world, pos)) {
            return;
        }

        this.entity.world.setBlockState(pos, Blocks.FIRE.getDefaultState());
    }

    private void meltNearbyBlocks(World world, BlockPos pos) {
        for (BlockPos targetPos : BlockPos.getAllInBox(
                pos.add(-(heatAreaSizeXZ), -(heatAreaSizeY), -(heatAreaSizeXZ)),
                pos.add(heatAreaSizeXZ, heatAreaSizeY, heatAreaSizeXZ)
        )) {
            IBlockState targetState = world.getBlockState(targetPos);
            Block targetBlock = targetState.getBlock();

            // Лёд и уплотнённый лёд -> тают в воду
            if (targetBlock == Blocks.ICE || targetBlock == Blocks.PACKED_ICE) {
                world.setBlockState(targetPos, Blocks.WATER.getDefaultState());

                // Замёрзшая вода -> превращается в обычную воду
            } else if (targetBlock == Blocks.FROSTED_ICE) {
                world.setBlockState(targetPos, Blocks.WATER.getDefaultState());

                // Снег: убираем слой за слоем
            } else if (targetBlock == Blocks.SNOW_LAYER) {
                int layers = targetState.getValue(BlockSnow.LAYERS);
                if (layers > 1) {
                    world.setBlockState(targetPos, targetState.withProperty(BlockSnow.LAYERS, layers - 1)); // Уменьшаем на 1 слой
                } else {
                    world.setBlockToAir(targetPos); // Если остался 1 слой, убираем полностью
                }
            }
        }
    }

    private void igniteNearbyFlammable(World world, BlockPos pos) {
        for (BlockPos targetPos : BlockPos.getAllInBox(
                pos.add(-(igniteAreaSizeXZ), -(igniteAreaSizeY), -(igniteAreaSizeXZ)),
                pos.add(igniteAreaSizeXZ, igniteAreaSizeY, igniteAreaSizeXZ)
        )) {
            IBlockState targetState = world.getBlockState(targetPos);
            Block targetBlock = targetState.getBlock();

            // Проверка на горючие блоки
            if (targetBlock.isFlammable(world, targetPos, EnumFacing.UP) && world.rand.nextFloat() < igniteChance) {
                world.setBlockState(targetPos.up(), Blocks.FIRE.getDefaultState()); // Поджигаем с небольшим шансом
            }
        }
    }

    private void regenHealthByLavaSwim() {
        if (this.entity.getHealth() < this.entity.getMaxHealth()) {
            float result = this.entity.getMaxHealth() / 100F * this.regenerationInLavaPercent;
            this.entity.heal(Math.min(
                    result,
                    this.entity.getMaxHealth() - this.entity.getHealth()
            ));
        }
    }
}
