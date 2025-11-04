package com.purplerupter.bacchanalianmobs.lords.network;

import com.purplerupter.bacchanalianmobs.lords.client.data.ClientDataStorage;
import com.purplerupter.bacchanalianmobs.lords.client.data.ClientLordData;
import io.netty.buffer.ByteBuf;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.util.text.TextComponentString;
import net.minecraftforge.fml.common.network.ByteBufUtils;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ClientLordDataPacket implements IMessage {

    private int entityId;
    private int level;
    private List<String> abilities;
    private Map<Byte, Byte> buffs;

    public static ClientLordDataPacket SHOW_ONLY_PARTICLES(final int entityId, final int level) {
        return new ClientLordDataPacket(entityId, level, null, null);
    }

    public ClientLordDataPacket() {

    }

    public ClientLordDataPacket(int entityId, int level, List<String> abilities, Map<Byte, Byte> buffs) {
        this.entityId = entityId;
        this.level = level;
        this.abilities = abilities;
        this.buffs = buffs;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        entityId = buf.readInt();
        level = buf.readInt();

        // abilities
        if (buf.readBoolean()) {
            int abilitiesSize = buf.readInt();
            abilities = new ArrayList<>(abilitiesSize);
            for (int i = 0; i < abilitiesSize; i++) {
                abilities.add(ByteBufUtils.readUTF8String(buf));
            }
        } else {
            abilities = null;
        }

        // buffs
        if (buf.readBoolean()) {
            int buffsSize = buf.readInt();
            buffs = new HashMap<>(buffsSize);
            for (int i = 0; i < buffsSize; i++) {
                byte key = buf.readByte();
                byte value = buf.readByte();
                buffs.put(key, value);
            }
        } else {
            buffs = null;
        }
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeInt(entityId);
        buf.writeInt(level);

        // abilities
        if (abilities == null) {
            buf.writeBoolean(false); // нет списка
        } else {
            buf.writeBoolean(true);
            buf.writeInt(abilities.size());
            for (String ability : abilities) {
                ByteBufUtils.writeUTF8String(buf, ability);
            }
        }

        // buffs
        if (buffs == null) {
            buf.writeBoolean(false); // нет карты
        } else {
            buf.writeBoolean(true);
            buf.writeInt(buffs.size());
            for (Map.Entry<Byte, Byte> entry : buffs.entrySet()) {
                buf.writeByte(entry.getKey());
                buf.writeByte(entry.getValue());
            }
        }
    }

    public static class Handler implements IMessageHandler<ClientLordDataPacket, IMessage> {

        @Override
        public IMessage onMessage(ClientLordDataPacket message, MessageContext ctx) {
            Minecraft.getMinecraft().addScheduledTask(() -> {
                // Используйте данные для обновления клиента
                Entity entity = Minecraft.getMinecraft().world.getEntityByID(message.entityId);
                if (entity instanceof EntityLiving) {

                    final ClientLordData clientData;

                    if (message.buffs == null && message.abilities == null && message.level > 0) {
//                        Minecraft.getMinecraft().player.sendMessage(new TextComponentString("Only particles!"));
                        clientData = ClientLordData.SHOW_ONLY_PARTICLES(message.level);

                    } else {
                        clientData = new ClientLordData(
                                message.level,
                                message.abilities,
                                message.buffs
                        );

                    }

                    // Сохраните данные, чтобы использовать их в отрисовке
                    ClientDataStorage.storeData(message.entityId, clientData);
                    // которые перезаписывают уже существующие, и в результате скрытые данные на клиенте перезаписываются показанными данными
                }
            });
            return null;
        }
    }
}