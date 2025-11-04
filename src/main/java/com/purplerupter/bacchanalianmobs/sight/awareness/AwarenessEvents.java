package com.purplerupter.bacchanalianmobs.sight.awareness;

import net.minecraft.util.text.TextComponentString;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.world.BlockEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class AwarenessEvents {

    @SubscribeEvent
    public void onItemUse(PlayerInteractEvent.RightClickItem event) {
        // Обработка использования предмета
        event.getEntity().sendMessage(new TextComponentString("PlayerInteractEvent.RightClickItem: " + event.getItemStack() + ", " + event.getHand() + ", " + event.getFace() + ", " + event.getPos()));
    }

    @SubscribeEvent
    public void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        // Обработка клика ПКМ по блоку
//        event.getEntity().sendMessage(new TextComponentString("PlayerInteractEvent.RightClickBlock: " + event.getItemStack() + ", " + event.getHand() + ", " + event.getPos() + ", " + event.getHitVec() + ", " + event.getFace()));
        event.getEntityPlayer().sendMessage(new TextComponentString("Tick in this event: " + event.getEntityPlayer().ticksExisted));
    }

    @SubscribeEvent
    public void onBlockBreak(BlockEvent.BreakEvent event) {
        // Обработка разрушения блока
        event.getPlayer().sendMessage(new TextComponentString("BlockEvent.BreakEvent: " + event.getPos() + ", " + event.getState()));
    }

    @SubscribeEvent
    public void onBlockPlace(PlayerInteractEvent.LeftClickBlock event) {
        // Обработка установки блока
        event.getEntityPlayer().sendMessage(new TextComponentString("PlayerInteractEvent.LeftClickBlock: " + event.getUseItem() + ", " + event.getHand() + ", " + event.getHitVec() + ", " + event.getFace() + ", " + event.getPos()));
    }

//    @SubscribeEvent
//    public void onRedstoneChange(BlockEvent.RedstoneChange event) {
//        // Обработка изменения состояния красного камня
//    }

//    @SubscribeEvent
//    public void onBlockInteract(BlockEvent event) {
//
//    }


}
