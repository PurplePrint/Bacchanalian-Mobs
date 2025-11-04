package com.purplerupter.bacchanalianmobs.etc.proxy;

import com.purplerupter.bacchanalianmobs.etc.CommonConfig;
import com.purplerupter.bacchanalianmobs.etc.network.NetworkHandler;
import com.purplerupter.bacchanalianmobs.lords.ability.utils.shoot.EntityBlazeSpark;
import com.purplerupter.bacchanalianmobs.lords.ability.utils.shoot.EntityFrozenSpark;
import com.purplerupter.bacchanalianmobs.lords.client.ClientRequestEvent;
import com.purplerupter.bacchanalianmobs.lords.client.config.ClientConfig;
import com.purplerupter.bacchanalianmobs.lords.client.data.CleanUpUnloadedEntitiesData;
import com.purplerupter.bacchanalianmobs.lords.client.hud.ClientRender;
import com.purplerupter.bacchanalianmobs.lords.client.hud.ShowLordHealth;
import com.purplerupter.bacchanalianmobs.lords.client.render.RenderBlazeSpark;
import com.purplerupter.bacchanalianmobs.lords.client.render.RenderFrozenSpark;
import com.purplerupter.bacchanalianmobs.lords.client.visualshield.RenderShield;
import com.purplerupter.bacchanalianmobs.sight.client.SightHUD;
import com.purplerupter.bacchanalianmobs.sight.client.SightHUDConfig;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.item.Item;
import net.minecraft.util.math.MathHelper;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.client.FMLClientHandler;
import net.minecraftforge.fml.client.registry.RenderingRegistry;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPostInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import org.lwjgl.opengl.GL11;

import static com.purplerupter.bacchanalianmobs.BacchanalianMobs.configDir;
import static com.purplerupter.bacchanalianmobs.content.BlocksAll.ALL_BLOCKS;
import static com.purplerupter.bacchanalianmobs.content.ItemsAll.ALL_ITEMS;

@Mod.EventBusSubscriber(Side.CLIENT)
public class ClientProxy extends CommonProxy {

    public static final Minecraft client = FMLClientHandler.instance().getClient();
    public static final Minecraft clientN2 = Minecraft.getMinecraft();

    private int airOverrideValue = -999;
    private long airDisplayTimeout;

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        super.preInit(event);
        if (CommonConfig.enableLordsModule) {
            System.out.println("preInit the 'Lords' module on the client side");
//            NetworkHandler.registerLords();
            MinecraftForge.EVENT_BUS.register(new ShowLordHealth());
            MinecraftForge.EVENT_BUS.register(new CleanUpUnloadedEntitiesData());
            MinecraftForge.EVENT_BUS.register(new ClientConfig(configDir));

            NetworkHandler.registerLordsClient();

            RenderingRegistry.registerEntityRenderingHandler(EntityBlazeSpark.class, RenderBlazeSpark.FACTORY);
            RenderingRegistry.registerEntityRenderingHandler(EntityFrozenSpark.class, RenderFrozenSpark.FACTORY);
        }

        if (CommonConfig.enableSightModule) {
            System.out.println("preInit the 'Sight' module on the client side");
            SightHUDConfig.init(configDir);
            MinecraftForge.EVENT_BUS.register(new SightHUD());

            NetworkHandler.registerSightClient();
        }

        if (CommonConfig.enableDifficultyModule) {
            System.out.println("preInit the 'Dynamic Difficulty' module on the client side");
            NetworkHandler.registerDynamicDifficultyClient();
        }
    }

    @Override
    public void init(FMLInitializationEvent event) {
        super.init(event);

//        addMapping(EntityBatSmart.class, new RenderBatSmart(Minecraft.getMinecraft().getRenderManager()));

        if (CommonConfig.enableLordsModule) {
            System.out.println("init the 'Lords' module on the client side");
            MinecraftForge.EVENT_BUS.register(new RenderShield());

            MinecraftForge.EVENT_BUS.register(new ClientRequestEvent());

            MinecraftForge.EVENT_BUS.register(this); // TODO поменять
        }
    }

    @Override
    public void postInit(FMLPostInitializationEvent event) {
        ClientRender.init();
//        MinecraftForge.EVENT_BUS.register(new ActionPointsConfigHandler(configDir));
    }

    @SubscribeEvent
    public static void registerModels(ModelRegistryEvent event) {
        System.out.println("Register started!");

        for (Block block : ALL_BLOCKS) {
//            if (block instanceof BlockTimedWeb) {
//                // Устанавливаем модель для блока BlockTimedWeb
//                ModelLoader.setCustomModelResourceLocation(
//                        Item.getItemFromBlock(block),  // Используем переменную block для получения Item
//                        0,
//                        new ModelResourceLocation("minecraft:cobweb", "inventory")  // Указываем стандартную модель паутины
//                );
//                continue;  // Переходим к следующему блоку
//            }

            // Для других блоков
            Item item = Item.getItemFromBlock(block);
            if (item != null) {
                ModelLoader.setCustomModelResourceLocation(
                        item, 0,
                        new ModelResourceLocation(item.getRegistryName(), "inventory")
                );
            } else {
                System.out.println("Item is null for block: " + block.getRegistryName());
            }
        }

        // Регистрация моделей для предметов
        for (Item item : ALL_ITEMS) {
            ModelLoader.setCustomModelResourceLocation(
                    item,
                    0,
                    new ModelResourceLocation(item.getRegistryName(), "inventory")
            );
        }

        System.out.println("Register finished!");
    }


    @Override
    public void onAirPacket(int air)
    {
//        System.out.println("onAirPacket received: " + air); // TODO remove debug
        airOverrideValue = air;
        airDisplayTimeout = System.currentTimeMillis() + 3000L;
//        if (System.currentTimeMillis() % 1000 == 0) {
//        System.out.println("airDisplayTimeout: " + airDisplayTimeout); // TODO remove debug
//        }
    }

    @SubscribeEvent
    public void onTick(RenderGameOverlayEvent.Pre event)
    {

        if (System.currentTimeMillis() > airDisplayTimeout) {
            airOverrideValue = -999;
        }

        if (event.getType() == RenderGameOverlayEvent.ElementType.AIR)
        {

            if (!client.player.isInsideOfMaterial(Material.WATER) && airOverrideValue != -999) {

                final ScaledResolution res = new ScaledResolution(client);
                GL11.glEnable(GL11.GL_BLEND);

                int right_height = 49;

                final int left = res.getScaledWidth() / 2 + 91;
                final int top = res.getScaledHeight() - right_height;
                final int full = MathHelper.ceil((double) (airOverrideValue - 2) * 10.0D / 300.0D);
                final int partial = MathHelper.ceil((double) airOverrideValue * 10.0D / 300.0D) - full;

                for (int i = 0; i < full + partial; ++i) {
                    client.ingameGUI.drawTexturedModalRect(left - i * 8 - 9, top, (i < full ? 16 : 25), 18, 9, 9);
                }
                GL11.glDisable(GL11.GL_BLEND);

            }
        }
    }

//    private static void addMapping(Class<? extends Entity> entityClass, Render render) {
//        RenderingRegistry.registerEntityRenderingHandler(entityClass, render);
//    }

}