package com.purplerupter.bacchanalianmobs.reaching.check;

import com.purplerupter.bacchanalianmobs.aiutils.target.LawfulTarget;
import com.purplerupter.bacchanalianmobs.etc.datastorage.CustomMobPillarBreaking;
import com.purplerupter.bacchanalianmobs.etc.debug.DebugMessages;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.math.BlockPos;

import java.util.List;
import java.util.Set;

import static com.purplerupter.bacchanalianmobs.BacchanalianMobs.debug;
import static com.purplerupter.bacchanalianmobs.aiutils.EntityBlockOccupancy.getOccupiedBlocksXZ;
import static com.purplerupter.bacchanalianmobs.aiutils.blockstructures.PlayerPillaringStructure.getBlocksInPillarStructure;

public class PlayerPillarCheck {
    public static Set<BlockPos> playerPillarCheck(final EntityLiving mob, final CustomMobPillarBreaking pillarBreaking) {
        return playerPillarCheck(mob, mob.getAttackTarget(), pillarBreaking, false);
    }

    public static Set<BlockPos> playerPillarCheck(
            final EntityLiving mob, final EntityLivingBase attackTarget,
            final CustomMobPillarBreaking pillarBreaking, final boolean recallMode
    ) {
        if (pillarBreaking == null) {
            // Так быть не должно
            if (debug) { System.err.println("NULL!"); }
            DebugMessages.dataObjectIsNull(mob, pillarBreaking, CustomMobPillarBreaking.class.getSimpleName());
            return null;
        }

        if (!LawfulTarget.lawfulTarget(attackTarget)) {
            // TODO Скорее всего, это излишняя проверка, так как она уже была выполнена ранее в коде AdvancedReachingAITask
            if (debug) { System.out.println("Target is not lawful!"); }
            return null;
        }

        if (!recallMode) {
            double heightDifference = attackTarget.posY - mob.posY;
            boolean byHeightDifference = false;
            if (pillarBreaking.heightDifferenceMode == CustomMobPillarBreaking.HeightDifferenceMode.NORMAL) {
                byHeightDifference = heightDifference >= pillarBreaking.minimumHeightDifference;
            } else if (pillarBreaking.heightDifferenceMode == CustomMobPillarBreaking.HeightDifferenceMode.RELATIVE) {
                byHeightDifference = heightDifference >= mob.height * pillarBreaking.minimumHeightDifference;
            } else {

            }
            if (!byHeightDifference) {
                if (debug) { System.out.println("The height difference check failed: it's not a pillar"); }
                return null;
            }
        }

        List<BlockPos> occupiedBlocks = null;
        boolean success = false;
        int offset = 0;
        int tries = 25;

        while (tries > 0) {
            tries -= 1;

            occupiedBlocks = getOccupiedBlocksXZ(attackTarget, offset);

            boolean levitation = true;
            for (BlockPos pos : occupiedBlocks) {
                if (!attackTarget.world.isAirBlock(pos)) {
                    levitation = false;
                    break;
                }
            }
            if (levitation) {
                // Вероятно - игрок просто подпрыгнул. Тогда в его ногах - блоки воздуха, но он всё ещё находится на столбе
                offset += 1;
                continue;
            } else {
                success = true;
                break;
            }
        }

        if (!success) {
            if (debug) { System.out.println("Retry count expired: target is in the air, blocks below feet level cannot be acquired"); }
            return null;
        }

        final Set<BlockPos> blocksInPillarStructure = getBlocksInPillarStructure(
                occupiedBlocks, mob, attackTarget, pillarBreaking
        );

        if (blocksInPillarStructure == null || blocksInPillarStructure.isEmpty()) {
            if (debug) { System.out.println("Unable to recognize a pillar structure"); }
//            return false;
        } else {
            if (debug) { System.out.println("It is a pillar!"); }
            // TODO remove debug
//            for (EntityPlayer player : target.world.playerEntities) {
//                player.sendMessage(new TextComponentString("Bingo!"));
//            }
//            for (BlockPos pillarBlockPos : blocksInPillarStructure) {
//                target.world.setBlockState(pillarBlockPos, Blocks.DIAMOND_ORE.getDefaultState());
//            }
            if (debug) {
                System.out.println("Pillar structure size: " + blocksInPillarStructure.size());
                System.out.println("All block positions: " + blocksInPillarStructure);
            }
//            return true;
        }
        return blocksInPillarStructure;
    }
}