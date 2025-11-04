package com.purplerupter.bacchanalianmobs.aaalib.util.nbt;

import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.text.TextComponentString;

import java.util.ArrayList;
import java.util.List;

import static com.purplerupter.bacchanalianmobs.aaalib.util.nbt.PlayerTag.getPersistent;

public class CommandShowPlayerPersistentNBT extends CommandBase {

    @Override
    public String getName() {
        return "shownbt";
    }

    @Override
    public String getUsage(ICommandSender sender) {
        return "/shownbt — show persistent NBT tag of the current player";
    }

    @Override
    public void execute(MinecraftServer server, ICommandSender sender, String[] args) throws CommandException {
        if (!(sender instanceof EntityPlayerMP)) {
            sender.sendMessage(new TextComponentString("Only for players!"));
            return;
        }

        EntityPlayerMP player = (EntityPlayerMP) sender;
        NBTTagCompound tag = getPersistent(player);
//        player.writeToNBT(tag); // Получаем все NBT-данные игрока

//        String json = tag.toString(); // Преобразуем в строку
//
//        // Разбиваем на части, если слишком длинное сообщение
//        int maxLength = 256;
//        for (int i = 0; i < json.length(); i += maxLength) {
//            int end = Math.min(i + maxLength, json.length());
//            sender.sendMessage(new TextComponentString(json.substring(i, end)));
//        }

        final List<String> result = new ArrayList<>();
        for (String key : tag.getKeySet()) {
            String entry = "Tag '" + key + "' with value: " + tag.getTag(key);
            result.add(entry);
        }
        sender.sendMessage(new TextComponentString("Total number of tags: " + result.size()));
        for (String entry : result) {
            sender.sendMessage(new TextComponentString(entry));
        }
    }

//    @Override
//    public int getRequiredPermissionLevel() {
//        return 0; // Разрешить всем игрокам
//    }
}
