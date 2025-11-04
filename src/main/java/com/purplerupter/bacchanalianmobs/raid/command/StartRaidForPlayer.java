package com.purplerupter.bacchanalianmobs.raid.command;

import com.purplerupter.bacchanalianmobs.raid.config.object.RaidProfile;
import net.minecraft.command.CommandBase;
import net.minecraft.command.ICommandSender;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentString;

import java.util.Collections;
import java.util.List;

import static com.purplerupter.bacchanalianmobs.BacchanalianMobs.debug;

import static com.purplerupter.bacchanalianmobs.raid.config.RaidConfig.getRaidProfileByName;
import static com.purplerupter.bacchanalianmobs.raid.config.RaidConfigHandler.profileNames;
import static com.purplerupter.bacchanalianmobs.raid.scheduler.RaidScheduler.startRaidForPlayer;

public class StartRaidForPlayer extends CommandBase {
    @Override
    public String getName() {
        return "startraid";
    }

    @Override
    public String getUsage(ICommandSender sender) {
        return "/startraid <player> <profile>";
    }

    @Override
    public void execute(MinecraftServer server, ICommandSender sender, String[] args) {
        if (args.length < 2) {
            sender.sendMessage(new TextComponentString("Invalid arguments. Usage: " + getUsage(sender)));
            if (debug) { System.out.println("Arguments count: " + args.length); }
            return;
        }

        String profileName = "";
        for (int i = 1; i < args.length; i++) {
            if (i > 1) {
                profileName = profileName + " ";
            }
            profileName = profileName + args[i];
        }

        EntityPlayerMP player;
        try {
            player = server.getPlayerList().getPlayerByUsername(args[0]);
            if (player == null) {
                sender.sendMessage(new TextComponentString("Error! Player with name " + args[0] + " does not exist or not online!"));
                return;
            }
        } catch (NullPointerException e) {
            sender.sendMessage(new TextComponentString("Error! Player with name " + args[0] + " does not exist or not online!"));
            return;
        }

        RaidProfile profile = null;
        try {
//            profile = getRaidProfileByName(args[1], player, player.world);
            profile = getRaidProfileByName(profileName, player, player.world);
        } catch (Exception e) {
            sender.sendMessage(new TextComponentString("Something went wrong with getting profile named \"" + profile + "\""));
        }
        if (profile != null) {
            startRaidForPlayer(player, profile, false, true);
        }
    }

    @Override
    public List<String> getTabCompletions(MinecraftServer server, ICommandSender sender, String[] args, BlockPos pos) {
        if (args.length == 1) {
            return getListOfStringsMatchingLastWord(args, server.getOnlinePlayerNames());
        } else if (args.length == 2) {
            return getListOfStringsMatchingLastWord(args, profileNames);
        }
        return Collections.emptyList();
    }

    @Override
    public boolean checkPermission(MinecraftServer server, ICommandSender sender) {
        return true; // Можно сделать проверку на админов, если нужно
    }
}
