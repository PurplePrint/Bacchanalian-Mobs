package com.purplerupter.bacchanalianmobs.lords.ability.utils.overheat;

import com.purplerupter.bacchanalianmobs.Tags;
import net.minecraft.block.Block;
import net.minecraft.block.BlockAir;
import net.minecraft.block.BlockSnow;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import java.util.Random;

public class BlockHeatSource extends BlockAir {

    public static final String registryName = "heat_source";

    public BlockHeatSource() {
        super();
//        setRegistryName("heat_source");
        setRegistryName(new ResourceLocation(Tags.MOD_ID, registryName));
        setLightOpacity(0); // Полностью невидим
        setTickRandomly(true); // Позволяет ему работать с обновлениями
    }

    @Override
    public void updateTick(World world, BlockPos pos, IBlockState state, Random rand) {
        // Симуляция тепла: тает лёд и снег
        meltNearbyBlocks(world, pos);

        // Симуляция огня: редкое возгорание
        igniteNearbyFlammable(world, pos);

        // Блок самоуничтожается через 5 секунд
//        world.setBlockToAir(pos);
    }

    private void meltNearbyBlocks(World world, BlockPos pos) {
        for (BlockPos targetPos : BlockPos.getAllInBox(pos.add(-2, -1, -2), pos.add(2, 1, 2))) {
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
        for (BlockPos targetPos : BlockPos.getAllInBox(pos.add(-1, -1, -1), pos.add(1, 1, 1))) {
            IBlockState targetState = world.getBlockState(targetPos);
            Block targetBlock = targetState.getBlock();

            // Проверка на горючие блоки
            if (targetBlock.isFlammable(world, targetPos, EnumFacing.UP) && world.rand.nextFloat() < 0.1F) {
                world.setBlockState(targetPos.up(), Blocks.FIRE.getDefaultState()); // Поджигаем с небольшим шансом
            }
        }
    }

    @Override
    public boolean isReplaceable(IBlockAccess world, BlockPos pos) {
        return true; // Не мешает другим блокам
    }
}
