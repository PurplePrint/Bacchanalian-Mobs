package com.purplerupter.bacchanalianmobs.breakblocks.ai;

import com.purplerupter.bacchanalianmobs.breakblocks.util.DiggingHelperMethods;
import com.purplerupter.bacchanalianmobs.etc.datastorage.CustomMobBreaking;
import com.purplerupter.bacchanalianmobs.reaching.ai.AdvancedReachingAI;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumHand;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;

public class EntityAIBlockBreaking extends EntityAIBase {

    private final EntityLiving living;

    private EntityLivingBase target;
    private int scanIndex;
    private BlockPos markedLoc;
    private BlockPos entityPos;
    private int digTimer;

    private boolean diggingInProcess = false;

    private final AdvancedReachingAI reachingLauncher;

    private final CustomMobBreaking config;

    public EntityAIBlockBreaking(final EntityLiving living, final AdvancedReachingAI reachingLauncher, final CustomMobBreaking config) {
        this.living = living;
        this.reachingLauncher = reachingLauncher;
        this.config = config;
    }

    public boolean isDiggingRightNow() {
        return this.diggingInProcess;
    }

    private void diggingStarted() {
        this.diggingInProcess = true;
    }

    private void diggingEnded() {
        this.diggingInProcess = false;
    }

    @Override
    public boolean shouldExecute() {
        // TODO не будет работать, пока NodeProcessor сразу же возвращает путь для копания
        if (!reachingLauncher.isUnreachable()) { // TODO отдельные проверки для каждого вида досягаемости, вместо общего 'unreachable'
            diggingEnded();
            return false;
        }

        this.target = this.living.getAttackTarget();

        if (this.living.ticksExisted % 10 == 0
                && this.target != null && this.living.getDistanceSq(this.target) > 1D && this.living.onGround
        ) {

            BlockPos blockPos = this.getBlock(this.living);

            if (blockPos == null) {
                diggingEnded();
                return false;
            }

            ItemStack item = this.living.getHeldItemMainhand();
            ItemStack itemOffhand = this.living.getHeldItemOffhand();
            IBlockState block = this.living.world.getBlockState(blockPos);

            if (DiggingHelperMethods.canHarvest(block, item) || DiggingHelperMethods.canHarvest(block, itemOffhand)) {
                this.markedLoc = blockPos;
                this.entityPos = this.living.getPosition();
                diggingStarted();
                return true;

            } else {
                diggingEnded();
                return false;
            }
        }

        diggingEnded();
        return false;
    }

    @Override
    public boolean shouldContinueExecuting() {
        return this.target != null && this.living != null && this.target.isEntityAlive() && this.living.isEntityAlive()
                && this.markedLoc != null && this.entityPos != null && this.entityPos.equals(this.living.getPosition())
                && this.living.getDistanceSq(this.target) > 1D
                && (this.target.onGround || !this.living.canEntityBeSeen(this.target));
    }

    @Override
    public void resetTask() {
        this.digTimer = 0;
        if (this.markedLoc != null) {
            this.living.world.sendBlockBreakProgress(this.living.getEntityId(), this.markedLoc, -1);
        }
        this.markedLoc = null;
        diggingEnded();
    }

    @Override
    public void updateTask() {
        diggingStarted();
        if (this.markedLoc == null || this.living.world.getBlockState(this.markedLoc).getMaterial() == Material.AIR) {
            this.digTimer = 0;
            return;
        }
        IBlockState state = this.living.world.getBlockState(this.markedLoc);
        this.digTimer++;

        float blockStrength = DiggingHelperMethods.getBlockStrength(this.living, state, this.living.world, this.markedLoc) * (this.digTimer + 1);
        if (blockStrength >= 1F) {
            this.digTimer = 0;
            ItemStack item = this.living.getHeldItemMainhand();
            ItemStack itemOff = this.living.getHeldItemOffhand();
            boolean canHarvest = DiggingHelperMethods.canHarvest(state, item) || DiggingHelperMethods.canHarvest(state, itemOff);
////            if(ConfigHandler.useCoroUtil)
//            if(false)
////                TileEntityRepairingBlock.replaceBlockAndBackup(this.living.world, this.markedLoc, ConfigHandler.repairTick);
//                System.out.println();
//            else
//                this.living.world.destroyBlock(this.markedLoc, canHarvest);
            this.living.world.destroyBlock(this.markedLoc, canHarvest);
            this.markedLoc = null;
            this.living.getNavigator().setPath(this.living.getNavigator().getPathToEntityLiving(this.target), 1D);

        } else {
            if (this.digTimer % 5 == 0) {
                SoundType sound = state.getBlock().getSoundType(state, this.living.world, this.markedLoc, this.living);
                this.living.getNavigator().setPath(
                        this.living.getNavigator().getPathToPos(this.markedLoc),
//                        1D // TODO speed source?
                        this.living.getAIMoveSpeed()
                );
//                this.living.world.playSound(null, this.markedLoc, ConfigHandler.useBlockBreakSound ? sound.getBreakSound() : SoundEvents.BLOCK_NOTE_BASS, SoundCategory.BLOCKS, 2F, 0.5F);
                this.living.world.playSound(null, this.markedLoc, false ? sound.getBreakSound() : SoundEvents.BLOCK_NOTE_BASS, SoundCategory.BLOCKS, 2F, 0.5F);
                this.living.swingArm(EnumHand.MAIN_HAND);
                this.living.getLookHelper().setLookPosition(
                        this.markedLoc.getX(),
                        this.markedLoc.getY(),
                        this.markedLoc.getZ(),
                        0.0F, 0.0F
                );
                this.living.world.sendBlockBreakProgress(this.living.getEntityId(), this.markedLoc, (int) (blockStrength) * this.digTimer * 10);
            }
        }
    }

    public BlockPos getBlock(EntityLiving entityLiving) {
        BlockPos partBlockCheck = entityLiving.getPosition();
        BlockPos frontCheck = entityLiving.getPosition().offset(entityLiving.getHorizontalFacing());

        int digWidth = Math.max(1, MathHelper.ceil(entityLiving.width));
        int digHeight = Math.max(1,MathHelper.ceil(entityLiving.height));
        int passMax = digWidth * digWidth * digHeight;
        int x = this.scanIndex % digWidth - (digWidth / 2);
        int y = this.scanIndex / (digWidth * digWidth);
        int z = (this.scanIndex % (digWidth * digWidth)) / digWidth - (digWidth / 2);

        IBlockState notFull = entityLiving.world.getBlockState(partBlockCheck.add(x, y, z));
        IBlockState block = entityLiving.world.getBlockState(frontCheck.add(x, y, z));
        ItemStack item = entityLiving.getHeldItemMainhand();
        ItemStack itemOff = entityLiving.getHeldItemOffhand();

//        if(ConfigHandler.breakableBlocks.canBreak(notFull) && (GeneralHelperMethods.canHarvest(notFull, item) || GeneralHelperMethods.canHarvest(notFull, itemOff))){
        if (canBreak(notFull) && (DiggingHelperMethods.canHarvest(notFull, item) || DiggingHelperMethods.canHarvest(notFull, itemOff))) {
            this.scanIndex = 0;
            return new BlockPos(partBlockCheck.getX() + x, partBlockCheck.getY() + y, frontCheck.getZ() + z);

//        }else if(ConfigHandler.breakableBlocks.canBreak(block) && (GeneralHelperMethods.canHarvest(block, item) || GeneralHelperMethods.canHarvest(block, itemOff))){
        } else if (canBreak(block) && (DiggingHelperMethods.canHarvest(block, item) || DiggingHelperMethods.canHarvest(block, itemOff))){
            this.scanIndex = 0;
            return new BlockPos(frontCheck.getX() + x, frontCheck.getY() + y, frontCheck.getZ() + z);
        }

        this.scanIndex = (this.scanIndex + 1) % passMax;
        return null;
    }

    public boolean canBreak(IBlockState state) {
        if (state.getMaterial() == Material.AIR || false) {
            return false;
        }

        if (!this.config.breakTileEntities && state.getBlock().hasTileEntity(state)) {
            return false;
        }

        return true;
    }
}