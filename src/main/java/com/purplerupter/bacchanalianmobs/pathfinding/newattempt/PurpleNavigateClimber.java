package com.purplerupter.bacchanalianmobs.pathfinding.newattempt;

import com.purplerupter.bacchanalianmobs.aaalib.blockpos.AsyncBlockPosPool;
import com.purplerupter.bacchanalianmobs.aaalib.cache.data.entity.CachedEntityData;
import com.purplerupter.bacchanalianmobs.aaalib.cache.data.world.WorldImitation;
import com.purplerupter.bacchanalianmobs.aaalib.event.WorldLoadEventHandler;
import com.purplerupter.bacchanalianmobs.aaalib.provider.entity.EntityLivingDataProvider;
import com.purplerupter.bacchanalianmobs.etc.datastorage.CustomMobBreaking;
import com.purplerupter.bacchanalianmobs.pathfinding.ExtendedPath;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.pathfinding.Path;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.world.World;

import javax.annotation.Nullable;

public class PurpleNavigateClimber extends PurpleNavigateGround {

    /*
    Constructor usage
     */

    public static PurpleNavigateClimber createNewNavigator(
            final EntityLiving mob, final World worldIn,
            final @Nullable CustomMobBreaking breaking,
            final boolean asyncMode
    ) {
        final WorldImitation worldImitation = WorldLoadEventHandler.getWorldImitation(worldIn);
        final CachedEntityData cachedEntity = worldImitation.getEntityCacheOrCreate(mob);
        final EntityLivingDataProvider entityData = (EntityLivingDataProvider) cachedEntity;

//        // TODO remove debug
//        System.out.println("Navigator applied!");

        return new PurpleNavigateClimber(
                mob, worldIn,
                breaking,
                worldImitation, entityData, asyncMode
        );
    }


    /*
    Fields
     */

    /** Current path navigation target */
    private BlockPos targetPosition;


    /*
    Constructor
     */

    public PurpleNavigateClimber(
            final EntityLiving entitylivingIn, final World worldIn,
            final @Nullable CustomMobBreaking breaking,
            final WorldImitation worldImitation, final EntityLivingDataProvider entity,
            final boolean asyncMode
    ) {
        super(entitylivingIn, worldIn, breaking, worldImitation, entity, asyncMode);
    }


    /*
    Overrides
     */

    /**
     * Returns path to given BlockPos
     */
    public ExtendedPath getPathToPos(final BlockPos pos) {
        this.targetPosition = pos;
        return super.getPathToPos(pos);
    }

    /**
     * Returns the path to the given EntityLiving. Args : entity
     */
    public Path getPathToEntityLiving(final Entity entityIn) {
        this.targetPosition = new BlockPos(entityIn);
        return super.getPathToEntityLiving(entityIn);
    }

    /**
     * Try to find and set a path to EntityLiving. Returns true if successful. Args : entity, speed
     */
    public boolean tryMoveToEntityLiving(final Entity entityIn, final double speedIn) {
        final Path path = this.getPathToEntityLiving(entityIn);

        if (path != null) {
            return this.setPath(path, speedIn);

        } else {
            this.targetPosition = new BlockPos(entityIn);
            this.speed = speedIn;
            return true;
        }
    }

    public void onUpdateNavigation() {
        if (!this.noPath()) {
            super.onUpdateNavigation();

        } else {
            if (this.targetPosition != null) {
                final double entityWidth = (double) (this.entity.width * this.entity.width);

                if (condition1(entityWidth)) {
                    this.entity.getMoveHelper().setMoveTo(
                            (double) this.targetPosition.getX(),
                            (double) this.targetPosition.getY(),
                            (double) this.targetPosition.getZ(),
                            this.speed
                    );

                } else {
                    this.targetPosition = null;
                }
            }
        }
    }

    private boolean condition1(final double entityWidth) {
        final AsyncBlockPosPool.AnotherPooledMutableBlockPos pos = AsyncBlockPosPool.retain(
                this.targetPosition.getX(),
                MathHelper.floor(this.entity.posY),
                this.targetPosition.getZ()
        );
        final boolean result = this.entity.getDistanceSqToCenter(this.targetPosition) >= entityWidth
                && (this.entity.posY <= (double) this.targetPosition.getY()
                        || this.entity.getDistanceSqToCenter(pos) >= entityWidth
                );
        AsyncBlockPosPool.release(pos);
        return result;
    }

    @Override
    public boolean noPath() {
        return super.noPath();
    }
}