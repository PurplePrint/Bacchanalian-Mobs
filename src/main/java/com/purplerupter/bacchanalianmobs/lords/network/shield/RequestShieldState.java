package com.purplerupter.bacchanalianmobs.lords.network.shield;

import com.purplerupter.bacchanalianmobs.BacchanalianMobs;
import com.purplerupter.bacchanalianmobs.etc.utils.object.EntityKey;
import com.purplerupter.bacchanalianmobs.lords.ability.AbilityShield;
import com.purplerupter.bacchanalianmobs.lords.ability.main.AbilityBase;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

import static com.purplerupter.bacchanalianmobs.lords.event.LordEvents.abilitiesForLord;

public class RequestShieldState implements IMessage {
    private short dimension;
    private int entityId;

    public RequestShieldState() { }

    public RequestShieldState(short dimension, int entityId) {
        this.dimension = dimension;
        this.entityId = entityId;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        dimension = buf.readShort();
        entityId = buf.readInt();
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeShort(dimension);
        buf.writeInt(entityId);
    }

    public static class Handler implements IMessageHandler<RequestShieldState, IMessage> {
        @Override
        public IMessage onMessage(RequestShieldState message, MessageContext ctx) {
            EntityPlayerMP serverPlayer = ctx.getServerHandler().player;
            serverPlayer.getServerWorld().addScheduledTask(() -> {

                boolean shieldActive = false;
//                Entity entity = serverPlayer.world.getEntityByID(message.entityId);
//                for (AbilityBase ability : abilitiesForLord.get(EntityKey.getKey(entity))) {
                for (AbilityBase ability : abilitiesForLord.get(new EntityKey(message.dimension, message.entityId))) {
                    if (ability instanceof AbilityShield) {
                        shieldActive = ((AbilityShield) ability).shieldActive;
                        break;
                    }
                }

                ResponseShieldState response = new ResponseShieldState(message.dimension, message.entityId, shieldActive);
                BacchanalianMobs.NETWORK.sendTo(response, serverPlayer);
                return;

            });
            return null;
        }
    }
}
