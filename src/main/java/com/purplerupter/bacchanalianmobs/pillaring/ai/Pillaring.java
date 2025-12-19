package com.purplerupter.bacchanalianmobs.pillaring.ai;

import com.purplerupter.bacchanalianmobs.aiutils.target.LawfulTarget;
import com.purplerupter.bacchanalianmobs.reaching.main.EnumReachTargetAI;
import com.purplerupter.bacchanalianmobs.reaching.main.IReachingMethod;
import com.purplerupter.bacchanalianmobs.targetselection.ITargetAndReaching;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.ai.EntityAITasks;
import net.minecraft.init.Blocks;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;

import static com.purplerupter.bacchanalianmobs.BacchanalianMobs.debug;

public class Pillaring extends EntityAIBase implements IReachingMethod {

//    public static final int TASK_PRIORITY = 3;
    public static final int TASK_PRIORITY = 1;

    public ResourceLocation blockName;
    public int blockMeta;
//    public static boolean updateBlock;
    public boolean updateBlock;
    private IBlockState pillarBlock;
    private static final EnumFacing[] placeSurface;
    private int placeDelay;
    private EntityLiving builder;
    public EntityLivingBase target;
    private BlockPos blockPos;
    private final String blockString;

    private boolean shouldContinueCached = false;

    private boolean pillaringEnabled = false;

    public Pillaring(final EntityLiving entity, final String blockString) {
        this.placeDelay = 15;
        this.builder = entity;
        this.blockString = blockString;
        this.updateBlock = false;

        this.blockName = new ResourceLocation("minecraft:cobblestone");
        this.blockMeta = -1;
//        this.pillarBlock = defaultBlock();

        setMutexBits(TASK_PRIORITY);
    }

    public boolean shouldExecute() {
        if (!this.pillaringEnabled) {
            return false;
        }

        // Закоментированные проверки уже были выполнены ранее

//        this.target = this.builder.getAttackTarget();
//        if (!LawfulTarget.lawfulTarget(this.target)) {
//            return false;
//        }

//        if (!this.builder.getNavigator().noPath() ||
//                ( (this.builder.getDistance(this.target.posX, this.builder.posY, this.target.posZ) >= 4.0 || !this.builder.onGround)
//                        && !this.builder.isInLava() && !this.builder.isInWater()) ) {
//            return false;
//        }

        final BlockPos orgPos;
        BlockPos tmpPos = orgPos = this.builder.getPosition();
        final int xOff = (int) Math.signum((float) (MathHelper.floor(this.target.posX) - orgPos.getX()));
        final int zOff = (int) Math.signum((float) (MathHelper.floor(this.target.posZ) - orgPos.getZ()));
        boolean canPlace = false;
        for (final EnumFacing dir : Pillaring.placeSurface) {
            if (this.builder.world.getBlockState(tmpPos.offset(dir)).isNormalCube()) {
                canPlace = true;
                break;
            }
        }

//        if (this.target.posY - this.builder.posY < 16.0 && this.builder.world.getBlockState(tmpPos.add(0, -2, 0)).isNormalCube() && this.builder.world.getBlockState(tmpPos.add(0, -1, 0)).isNormalCube()) {
        if (this.builder.world.getBlockState(tmpPos.add(0, -2, 0)).isNormalCube()
                && this.builder.world.getBlockState(tmpPos.add(0, -1, 0)).isNormalCube()) {

            if (this.builder.world.getBlockState(tmpPos.add(xOff, -1, 0)).getMaterial().isReplaceable()) {
                tmpPos = tmpPos.add(xOff, -1, 0);
            } else if (this.builder.world.getBlockState(tmpPos.add(0, -1, zOff)).getMaterial().isReplaceable()) {
                tmpPos = tmpPos.add(0, -1, zOff);
            }
//            else if (this.target.posY <= this.builder.posY) {
//                return false;
//            }
        }
//        else if (this.target.posY <= this.builder.posY) {
//            return false;
//        }

        if (!canPlace
                || this.builder.world.getBlockState(orgPos.add(0, 2, 0)).getMaterial().blocksMovement()
                || this.builder.world.getBlockState(tmpPos.add(0, 2, 0)).getMaterial().blocksMovement()
        ) {
            return false;
        }
        this.blockPos = tmpPos;
        return true;
    }

    public void startExecuting() {
        this.placeDelay = 15;
        if (this.updateBlock) {
            this.updatePillarBlock();
            this.updateBlock = false;
        }

        this.shouldContinueCached = true;
    }

    public void resetTask() {
        this.shouldContinueCached = false;
        this.disablePillaring();
    }

    public boolean shouldContinueExecuting() {
//        return this.shouldExecute();

//        if (this.builder.ticksExisted % 20 == 0) {
//            this.shouldContinueCached = this.shouldExecute();
//        }
//
//        return this.shouldContinueCached;

        if (this.builder.ticksExisted % 40 == 0) {
            if (!this.builder.isEntityAlive()
                    || !LawfulTarget.lawfulTarget(this.builder.getAttackTarget())
            ) {
                // Эта проверка нужна для последующих вызовов - когда shouldExecute() был пройден в первый раз, но потом цель стала недоступной,
                // и выполнение этой ИИ задачи стало бесполезным.
                return false;
            }
        }

        return this.pillaringEnabled;
    }

    public void updateTask() {
        if (this.placeDelay > 0 || this.target == null) {
            --this.placeDelay;
        } else if (this.blockPos != null) {
            this.placeDelay = 15;
            this.builder.setPositionAndUpdate(this.blockPos.getX() + 0.5, this.blockPos.getY() + 1.0, this.blockPos.getZ() + 0.5);
            if (this.builder.world.getBlockState(this.blockPos).getMaterial().isReplaceable()) {
                this.builder.world.setBlockState(this.blockPos, this.pillarBlock);
            }
            this.builder.getNavigator().setPath(this.builder.getNavigator().getPathToEntityLiving((Entity)this.target), this.builder.getMoveHelper().getSpeed());
        }
    }

    public boolean isInterruptible() {
        return false;
    }

    private void updatePillarBlock() {
        final String[] cfgSplit = this.blockString.split(":");
        if (cfgSplit.length == 2 || cfgSplit.length == 3) {
            this.blockName = new ResourceLocation(cfgSplit[0], cfgSplit[1]);
            if (cfgSplit.length == 3) {
                try {
                    this.blockMeta = Integer.parseInt(cfgSplit[2]);
                }
                catch (Exception e) {
                    if (debug) { System.err.println("Unable to parse pillar block metadata from: " + blockName); }
                    e.printStackTrace();
                    this.blockMeta = -1;
                }
            }
            else {
                this.blockMeta = -1;
            }
        } else {
            if (debug) { System.err.println("Incorrectly formatted pillar block config: " + blockName); }
            this.blockName = new ResourceLocation("minecraft:cobblestone");
            this.blockMeta = -1;
        }

        try {
            final Block b = Block.REGISTRY.getObject(this.blockName);
            if (b == Blocks.AIR) {
                this.pillarBlock = defaultBlock();
            } else {
                this.pillarBlock = ((this.blockMeta < 0) ? b.getDefaultState() : b.getStateFromMeta(this.blockMeta));
            }
        }
        catch (Exception e) {
            if (debug) { System.out.println("Unable to read pillaring block from config"); }
            e.printStackTrace();
            this.pillarBlock = defaultBlock();
        }
    }

    public static void enablePillaring(final EntityLiving builder) {
        builder.getServer().addScheduledTask(() -> {

            if (!((ITargetAndReaching) builder).getReachingLauncher().isReachingAllowed()) {
                return;
            }
            if (debug) { System.out.println("Pillaring enabled for mob " + builder); }
            for (final EntityAITasks.EntityAITaskEntry entry : builder.tasks.taskEntries) {
                if (entry.action instanceof Pillaring) {
                    ((Pillaring) entry.action).enablePillaring();
                    break;
                }
            }

        });
    }

    public void enablePillaring() {
        this.pillaringEnabled = true;
    }

    public void disablePillaring() {
        this.pillaringEnabled = false;
    }

    private static IBlockState defaultBlock() {
        return Blocks.COBBLESTONE.getDefaultState();
    }

    static {
//        Pillaring.blockName = new ResourceLocation("minecraft:cobblestone");
//        Pillaring.blockMeta = -1;
//        Pillaring.updateBlock = false;
//        Pillaring.pillarBlock = Blocks.COBBLESTONE.getDefaultState();
        placeSurface = new EnumFacing[] { EnumFacing.DOWN, EnumFacing.NORTH, EnumFacing.EAST, EnumFacing.SOUTH, EnumFacing.WEST };
    }

    @Override
    public EnumReachTargetAI getVariant() {
        return EnumReachTargetAI.PILLARING;
    }

    @Override
    public void stopAdvancedReaching() {
        this.pillaringEnabled = false;
    }
}