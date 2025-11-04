package com.purplerupter.bacchanalianmobs.lords.network;

import com.purplerupter.bacchanalianmobs.lords.LordsMain;
import com.purplerupter.bacchanalianmobs.lords.ability.main.AbilityBase;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.purplerupter.bacchanalianmobs.BacchanalianMobs.NETWORK;
import static com.purplerupter.bacchanalianmobs.lords.Lord.*;
import static com.purplerupter.bacchanalianmobs.lords.LordsMain.*;

public class RequestLordDataPacket implements IMessage {

    private int entityId;

    public RequestLordDataPacket() {
    }

    public RequestLordDataPacket(int entityId) {
        this.entityId = entityId;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        entityId = buf.readInt();
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeInt(entityId);
    }

    public static class Handler implements IMessageHandler<RequestLordDataPacket, IMessage> {

        @Override
        public IMessage onMessage(RequestLordDataPacket message, MessageContext ctx) {
            EntityPlayerMP serverPlayer = ctx.getServerHandler().player;
            serverPlayer.getServerWorld().addScheduledTask(() -> {
                Entity entity = serverPlayer.world.getEntityByID(message.entityId);
                if (entity instanceof EntityLiving) {
                    EntityLiving livingEntity = (EntityLiving) entity;

                    if (!isLord(livingEntity)) {
//                        ClientLordDataPacket failResponse = new ClientLordDataPacket(
//                                message.entityId,
//                                -99,
//                                new ArrayList<>(),
//                                new HashMap<>()
//                        );
                        NETWORK.sendTo(failResponse(message.entityId), serverPlayer);
                        return;
                    }

//                    final NBTTagCompound lordNBT = livingEntity.getEntityData().getCompoundTag(LORD_DATA_NBT_TAG); // Получение данных NBT
                    final NBTTagCompound lordNBT = livingEntity.getEntityData().getCompoundTag(LORD_DATA_NBT_TAG);

                    int level = lordNBT.getInteger(LORD_LEVEL_NBT_TAG);

                    if (isLordDataHiddenForClients(livingEntity)) {
                        if (showOnlyParticlesForClients(livingEntity)) {
                            NETWORK.sendTo(ClientLordDataPacket.SHOW_ONLY_PARTICLES(message.entityId, level), serverPlayer);
                        } else {
                            NETWORK.sendTo(failResponse(message.entityId), serverPlayer);
                        }

                        return;
                    }

//                    NBTTagCompound lordNBT = livingEntity.getEntityData().getCompoundTag(LORD_DATA_NBT_TAG); // Получение данных NBT
//
//                    // Пример заполнения данных для ответа
//                    int level = lordNBT.getInteger(LORD_LEVEL_NBT_TAG);

                    List<String> abilities = new ArrayList<>();
                    for (String key : lordNBT.getCompoundTag(LORD_ABILITIES_NBT_TAG).getKeySet()) {
                        NBTTagCompound abilityTag = lordNBT.getCompoundTag(LORD_ABILITIES_NBT_TAG).getCompoundTag(key);
                        abilities.add(AbilityBase.fromNBT(abilityTag));
                    }

                    Map<Byte, Byte> buffs = new HashMap<>();
                    for (String key : lordNBT.getCompoundTag(LORD_BUFFS_NBT_TAG).getKeySet()) {
                        NBTTagCompound buffTag = lordNBT.getCompoundTag(LORD_BUFFS_NBT_TAG).getCompoundTag(key);
                        byte buffType = buffTag.getByte("Type");
                        byte buffLevel = buffTag.getByte("Level");
                        buffs.put(buffType, buffLevel);
                    }

                    // Отправка ответа клиенту
                    ClientLordDataPacket response = new ClientLordDataPacket(
                            message.entityId,
                            level,
                            abilities,
                            buffs
                    );
                    NETWORK.sendTo(response, serverPlayer);
                }
            });
            return null;
        }
    }

    public static ClientLordDataPacket failResponse(final Entity entity) {
        return failResponse(entity.getEntityId());
    }

    public static ClientLordDataPacket failResponse(final int entityId) {
        return new ClientLordDataPacket(
                entityId,
                -99,
                new ArrayList<>(),
                new HashMap<>()
        );
    }
}
