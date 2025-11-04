package com.purplerupter.bacchanalianmobs.etc.network;

import com.purplerupter.bacchanalianmobs.dynamicdifficulty.utils.access.message.PacketDifficultyAction;
import com.purplerupter.bacchanalianmobs.dynamicdifficulty.utils.access.message.PacketDifficultyPassive;
import com.purplerupter.bacchanalianmobs.lords.network.AirPacket;
import com.purplerupter.bacchanalianmobs.lords.network.ClientLordDataPacket;
import com.purplerupter.bacchanalianmobs.lords.network.RequestLordDataPacket;
import com.purplerupter.bacchanalianmobs.lords.network.shield.DeleteEntityPackage;
import com.purplerupter.bacchanalianmobs.lords.network.shield.RequestShieldState;
import com.purplerupter.bacchanalianmobs.lords.network.shield.ResponseShieldState;
import com.purplerupter.bacchanalianmobs.sight.tracking.network.ChangeHUDVisibilityPacket;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import static com.purplerupter.bacchanalianmobs.BacchanalianMobs.NETWORK;
import static com.purplerupter.bacchanalianmobs.BacchanalianMobs.networkIndex;

public class NetworkHandler {
    // common = server
    public static void registerLordsCommon() {
        System.out.println("Initializing packets for the 'Lords' module");
        NETWORK.registerMessage(RequestLordDataPacket.Handler.class, RequestLordDataPacket.class, networkIndex++, Side.SERVER);
//        NETWORK.registerMessage(ClientLordDataPacket.Handler.class, ClientLordDataPacket.class, networkIndex++, Side.CLIENT);
////        NETWORK.registerMessage(AirPacket.Handler.class, AirPacket.class, 0, Side.CLIENT);
//
//        NETWORK.registerMessage(AirPacket.Handler.class, AirPacket.class, networkIndex++, Side.CLIENT);

        NETWORK.registerMessage(RequestShieldState.Handler.class, RequestShieldState.class, networkIndex++, Side.SERVER);
//        NETWORK.registerMessage(ResponseShieldState.Handler.class, ResponseShieldState.class, networkIndex++, Side.CLIENT);
//        NETWORK.registerMessage(DeleteEntityPackage.Handler.class, DeleteEntityPackage.class, networkIndex++, Side.CLIENT);
    }

    @SideOnly(Side.CLIENT)
    public static void registerLordsClient() {
        NETWORK.registerMessage(ClientLordDataPacket.Handler.class, ClientLordDataPacket.class, networkIndex++, Side.CLIENT);
//        NETWORK.registerMessage(AirPacket.Handler.class, AirPacket.class, 0, Side.CLIENT);

        NETWORK.registerMessage(AirPacket.Handler.class, AirPacket.class, networkIndex++, Side.CLIENT);

        NETWORK.registerMessage(ResponseShieldState.Handler.class, ResponseShieldState.class, networkIndex++, Side.CLIENT);
        NETWORK.registerMessage(DeleteEntityPackage.Handler.class, DeleteEntityPackage.class, networkIndex++, Side.CLIENT);
    }

    @SideOnly(Side.CLIENT)
    public static void registerSightClient() {
        NETWORK.registerMessage(ChangeHUDVisibilityPacket.Handler.class, ChangeHUDVisibilityPacket.class, networkIndex++, Side.CLIENT);
    }

    @SideOnly(Side.CLIENT)
    public static void registerDynamicDifficultyClient() {
        NETWORK.registerMessage(PacketDifficultyPassive.Handler.class, PacketDifficultyPassive.class, networkIndex++, Side.CLIENT);
        NETWORK.registerMessage(PacketDifficultyAction.Handler.class, PacketDifficultyAction.class, networkIndex++, Side.CLIENT);
    }
}