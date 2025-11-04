package com.purplerupter.bacchanalianmobs.lords.debug;

import com.purplerupter.bacchanalianmobs.content.ItemsAll;
import com.purplerupter.bacchanalianmobs.lords.ability.main.AbilityBase;
import com.purplerupter.bacchanalianmobs.lords.ability.main.AbilityManager;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.WrongUsageException;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagString;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.BlockPos;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

public class CommandMakeSpecificLord extends CommandBase {

    public static final String SPECIFIC_SPAWN_TAG = "SpecificSpawn";
    public static final String ABILITIES_TAG = "AbilityName";

    @Override
    public String getName() {
        return "lord_specific";
    }

    @Override
    public String getUsage(final ICommandSender sender) {
        return "/" + this.getName() + " <ability1> [ability2] [...]";
    }

    @Override
    public void execute(final MinecraftServer server, final ICommandSender sender, final String[] args)
            throws CommandException {
        if (args.length == 0)
            throw new WrongUsageException(getUsage(sender));

        if (!(sender instanceof EntityPlayerMP))
            throw new CommandException("Only players can use this command.");

        final EntityPlayerMP player = (EntityPlayerMP) sender;

        final NBTTagCompound tag = new NBTTagCompound();
        tag.setBoolean(SPECIFIC_SPAWN_TAG, true);

        final NBTTagList abilities = new NBTTagList();

        for (final String arg : args) {
            final String processed = arg.toLowerCase(Locale.ROOT);
            abilities.appendTag(new NBTTagString(processed));
        }

        tag.setTag(ABILITIES_TAG, abilities);

        final NBTTagCompound display = new NBTTagCompound();
        display.setString("Name", "Ability Book");
        tag.setTag("display", display);

        final ItemStack debugItem = new ItemStack(ItemsAll.DEBUG_ITEM_LORD);
        debugItem.setTagCompound(tag);

        player.addItemStackToInventory(debugItem);

        notifyCommandListener(sender, this, "Gave ability debugItem: " + Arrays.toString(args));
    }

    @Override
    public List<String> getTabCompletions(MinecraftServer server, ICommandSender sender, String[] args,
                                          @Nullable BlockPos targetPos) {
        final List<String> list = new ArrayList<>();
        for (final Class<? extends AbilityBase> abilityClass : AbilityManager.getAllClasses()) {
            list.add(AbilityBase.processAbilityName(abilityClass));
        }
        return getListOfStringsMatchingLastWord(args, list);
    }

    @Override
    public boolean checkPermission(MinecraftServer server, ICommandSender sender) {
        return true; // Измени на false, если нужно ограничить
    }
}
