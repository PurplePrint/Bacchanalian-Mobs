package com.purplerupter.bacchanalianmobs.reaching.entity;

import com.purplerupter.bacchanalianmobs.etc.CommonConfig;
import com.purplerupter.bacchanalianmobs.aaalib.debug.Crash;
import com.purplerupter.bacchanalianmobs.reaching.ai.BreakPillarAI;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.item.EntityFallingBlock;
import net.minecraft.init.Blocks;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import static com.purplerupter.bacchanalianmobs.BacchanalianMobs.debug;

public class EntityControlledFalling extends EntityFallingBlock {
    public static final String name = "controlled_falling_block";

    public final IBlockState originalBlockState;
    public final int maxFallDistance;
    private final BlockPos startPos;
    private final double startY;

    private final BreakPillarAI task;

    private boolean firstBlock = false;

    public EntityControlledFalling(World worldIn) {
        super(worldIn);
        this.originalBlockState = Blocks.AIR.getDefaultState(); // безопасный дефолт
        this.maxFallDistance = 0;
        this.startY = 0;
        this.startPos = BlockPos.ORIGIN;
        this.task = null;
    }

    public EntityControlledFalling(World worldIn, double x, double y, double z, IBlockState state, int maxFallDistance, BreakPillarAI task) {
        super(worldIn, x, y, z, state);
        this.originalBlockState = state;
        this.maxFallDistance = maxFallDistance;
        this.startY = y;
        this.startPos = new BlockPos(x, y, z);
        this.task = task;
    }

    @Override
    public void onUpdate() {
        if (this.originalBlockState == null || this.fallTile == null || this.startPos == null) {
            this.setDead(); // самопочинка на случай, если невалидно заспавнилось
            return;
        }

        if (this.task == null) {
            if (debug) { System.err.println("WARNING: Falling block spawned without task!"); }
            this.setDead();
            if (CommonConfig.debugCrashGame) {
                Crash.crashGame();
            }
            return;
        }

        super.onUpdate();

        if (!this.world.isRemote) {
//            int fallen = startPos.getY() - this.getPosition().getY();
            int fallen = (int) (startY - this.posY);

            if (fallen >= maxFallDistance) {
                // Принудительно остановить и заменить на обычный блок
                this.setDead();
                BlockPos pos = this.getPosition();
                world.setBlockState(pos, originalBlockState, 2);

                if (this.firstBlock) {
                    this.task.stopWaitToFirstBlockFall();
                }
            }
        }
    }

    public void markAsFirstBlock() {
//        if (debug) { System.out.println("Marked: When this block falls (goes down by 1), it will take the place of the first block."); }
        this.firstBlock = true;
    }

    @Override
    public AxisAlignedBB getCollisionBoundingBox() {
        return null; // нет коллизий — игрок не будет вытолкнут
    }
}