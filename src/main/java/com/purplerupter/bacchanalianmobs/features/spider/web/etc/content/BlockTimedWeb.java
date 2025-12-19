package com.purplerupter.bacchanalianmobs.features.spider.web.etc.content;

import com.purplerupter.bacchanalianmobs.BacchanalianMobs;
import com.purplerupter.bacchanalianmobs.Tags;
import net.minecraft.block.BlockWeb;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemShears;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.stats.StatList;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import javax.annotation.Nullable;
import java.util.List;

public class BlockTimedWeb extends BlockWeb {

    public static final String registryName = "timed_web";

    public static final int DEFAULT_LIFE_TIME = 400; // in ticks

    // Константы для точного соответствия ванильным значениям
    private static final float HARDNESS = 4.0F;
    private static final float SLOW_DIG_SPEED = 1.0F;   // Как у меча/ножниц в ваниле (медленно)
    private static final float FAST_DIG_SPEED = 15.0F;  // Как у руки в ваниле (быстро/мгновенно)
    private static final int HARVEST_DIVIDER = 30;      // i из ForgeHooks.canHarvestBlock (true для паутины)

    public BlockTimedWeb() {
        super();
        setRegistryName(new ResourceLocation(Tags.MOD_ID, registryName));
        setTranslationKey(Tags.MOD_ID + ":" + registryName);
        setCreativeTab(BacchanalianMobs.CREATIVE_TAB);

        this.setHardness(HARDNESS);
    }


    @Override
    public float getPlayerRelativeBlockHardness(IBlockState state, EntityPlayer player, World worldIn, BlockPos pos) {
        ItemStack held = player.getHeldItemMainhand();
        boolean hasCorrectTool = !held.isEmpty() &&
                (held.getItem() instanceof ItemSword || held.getItem() instanceof ItemShears);

        // Реверс ванильного поведения:
        // Меч/ножницы → БЫСТРО (как рука на обычной паутине: ~8 тиков, мгновенно)
        // Рука/другое → МЕДЛЕННО (как меч на обычной паутине: ~120 тиков, 6 секунд)
        if (hasCorrectTool) {
            return FAST_DIG_SPEED / HARDNESS / HARVEST_DIVIDER;  // 15/4/30 ≈ 0.125 → быстро
        } else {
            return SLOW_DIG_SPEED / HARDNESS / HARVEST_DIVIDER;  // 1/4/30 ≈ 0.0083 → медленно
        }
    }


    @Override
    public void harvestBlock(
            World worldIn, EntityPlayer player, BlockPos pos,
            IBlockState state, @Nullable TileEntity te, ItemStack stack
    ) {
        if (!worldIn.isRemote && stack.getItem() == Items.SHEARS) {
            player.addStat(StatList.getBlockStats(this));
            // Вот сюда пишем ванильную паутину, а не себя
            spawnAsEntity(worldIn, pos, new ItemStack(Blocks.WEB));
        } else {
            // Ручкой или без шёлкового касания — нитки (как в оригинале)
            super.harvestBlock(worldIn, player, pos, state, te, stack);
        }
    }

    // 2. Для совместимости с IShearable (когда другие моды/команды используют ножницы)
    @Override
    public boolean isShearable(ItemStack item, IBlockAccess world, BlockPos pos) {
        return true;
    }

    @Override
    public List<ItemStack> onSheared(ItemStack item, IBlockAccess world, BlockPos pos, int fortune) {
        // Возвращаем именно ванильную паутину
        return com.google.common.collect.Lists.newArrayList(new ItemStack(Blocks.WEB));
    }


    @Override
    public boolean hasTileEntity(IBlockState state) {
        return true;
    }

    @Override
    public TileEntity createTileEntity(World world, IBlockState state) {
        return new TileEntityTimedWeb();
    }

}