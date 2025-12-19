package com.purplerupter.bacchanalianmobs.innovationai.pathfinding.navdata.debug;

import com.purplerupter.bacchanalianmobs.BacchanalianMobs;
import com.purplerupter.bacchanalianmobs.content.items.constructor.BacchanalianItemTemplate;
import com.purplerupter.bacchanalianmobs.innovationai.pathfinding.navdata.newimpl.storage.NavDataChunk;
import com.purplerupter.bacchanalianmobs.innovationai.pathfinding.navdata.newimpl.storage.NavDataStorage;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemBook;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityChest;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.world.World;

//public class ItemDebugFeather extends Item {
//public class ItemDebugFeather extends BacchanalianItemTemplate {
public class ItemDebugFeather extends ItemBook {

    public ItemDebugFeather() {
////        setRegistryName("debug_feather");
//        super("debug_feather");
////        setUnlocalizedName("debug_feather");
////        setCreativeTab(BacchanalianMobs.CREATIVE_TAB);
//        setMaxStackSize(1);
        this.setRegistryName("debug_feather");
        this.setTranslationKey(this.getRegistryName().toString());
        this.setMaxStackSize(1);
        this.setCreativeTab(BacchanalianMobs.CREATIVE_TAB);
    }

    @Override
    public EnumActionResult onItemUse(
            EntityPlayer player,
            World world,
            BlockPos pos,
            EnumHand hand,
            EnumFacing facing,
            float hitX,
            float hitY,
            float hitZ
    ) {
        // ⛔ Клиент сразу отсекаем
        if (world.isRemote) {
            return EnumActionResult.SUCCESS;
        }

        // === СЕРВЕР ===

        String message = "";

        NavDataChunk navChunk = NavDataStorage.getNavDataChunk(world, pos);
        if (navChunk == null) {
            message = "NavChunk is null";
            player.sendMessage(new TextComponentString(message));
            return EnumActionResult.SUCCESS;
        }

        int chunkRelativeX = pos.getX() & 15;
        int chunkRelativeZ = pos.getZ() & 15;

        boolean walkable = navChunk.isWalkable(chunkRelativeX, pos.getY(), chunkRelativeZ);
        boolean occupied = navChunk.isOccupied(chunkRelativeX, pos.getY(), chunkRelativeZ);

        if (walkable) {
            message = message + " walkable ";
        }
        if (occupied) {
            message = message + " occupied ";
        }

        player.sendMessage(new TextComponentString(message));

        return EnumActionResult.SUCCESS;
    }

    private void debugTileEntity(EntityPlayer player, TileEntity te) {

        if (true) {
            return;
        }

        // Пример: NBT
        NBTTagCompound nbt = new NBTTagCompound();
        te.writeToNBT(nbt);

        player.sendMessage(new TextComponentString(
                "NBT keys: " + nbt.getKeySet()
        ));

        // Пример: кастомная логика
        if (te instanceof TileEntityChest) {
            TileEntityChest chest = (TileEntityChest) te;
            int items = 0;

//            for (ItemStack stack : chest.getItems()) {
//                if (!stack.isEmpty()) items++;
//            }

            player.sendMessage(new TextComponentString(
                    "Chest slots used: " + items
            ));
        }
    }
}