package com.purplerupter.bacchanalianmobs.dynamicdifficulty.commands;

import com.purplerupter.bacchanalianmobs.dynamicdifficulty.changers.PassiveDifficultyChanger;
import net.minecraft.command.CommandBase;
import net.minecraft.command.ICommandSender;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.text.TextComponentString;

import static com.purplerupter.bacchanalianmobs.aaalib.util.nbt.PlayerTag.getPersistent;

public class CommandShowPassiveBonuses extends CommandBase {
    @Override
    public String getName() {
        return "showpassivebonuses";
    }

    @Override
    public String getUsage(ICommandSender sender) {
        return "/" + this.getName() + " <player>";
    }

    @Override
    public void execute(MinecraftServer server, ICommandSender sender, String[] args) {
        if (args.length != 1) {
            sender.sendMessage(new TextComponentString("Invalid arguments. Usage: " + getUsage(sender)));
            return;
        }

        String playerName = args[0];
        EntityPlayerMP player = server.getPlayerList().getPlayerByUsername(playerName);
        if (player == null) {
            sender.sendMessage(new TextComponentString("Player not found."));
            return;
        }

        NBTTagCompound persistent = getPersistent(player);
        if (!persistent.hasKey(PassiveDifficultyChanger.PASSIVE_BONUSES_NBT_TAG)) {
            sender.sendMessage(new TextComponentString("No any passive bonuses for this player."));
            return;
        }

        StringBuilder result = new StringBuilder("List of passive bonuses for player " + playerName + ": ");
        int size = persistent.getCompoundTag(PassiveDifficultyChanger.PASSIVE_BONUSES_NBT_TAG).getKeySet().size();
        int index = 0;
        for (String key : persistent.getCompoundTag(PassiveDifficultyChanger.PASSIVE_BONUSES_NBT_TAG).getKeySet()) {
            double amount = persistent.getCompoundTag(PassiveDifficultyChanger.PASSIVE_BONUSES_NBT_TAG).getDouble(key);
            String bonus = "[" + key + ":" + amount + "]";
            index++;
            if (index < size) {
                bonus = bonus + ", ";
            }
            result.append(bonus);
        }
        sender.sendMessage(new TextComponentString( result.toString() ));
    }
}
