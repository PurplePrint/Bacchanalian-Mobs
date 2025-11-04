package com.purplerupter.bacchanalianmobs.sight.client;

import com.purplerupter.bacchanalianmobs.Tags;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public class SightHUD {

    private static final ResourceLocation ICON_MODE_CACHED = new ResourceLocation(Tags.MOD_ID, "textures/gui/xray_mode_cached.png");
//    private static final int IMAGE_CACHED_SIZE_X = 128;
//    private static final int IMAGE_CACHED_SIZE_Y = 72;
    private static final ResourceLocation ICON_MODE_EXACT = new ResourceLocation(Tags.MOD_ID, "textures/gui/xray_mode_exact.png");
//    private static final int IMAGE_EXACT_SIZE_X = 128;
//    private static final int IMAGE_EXACT_SIZE_Y = 72;

    private static final int ICON_SIXE_X_RAW = 128;
    private static final int ICON_SIXE_Y_RAW = 72;

    public static boolean showIconModeCached;
    public static boolean showIconModeExact;

//    private static int cachedSizeX;
//    private static int cachedSizeY;
//    private static int exactSizeX;
//    private static int exactSizeY;
//
    private static int cachedPosX;
    private static int cachedPosY;
    private static int exactPosX;
    private static int exactPosY;

    private static int eachIconSizeX;
    private static int eachIconSizeY;
//    private static int iconPairPosX;
//    private static int iconPairPosY;
//    private static int iconsXOffsetInPair;

    public SightHUD() {
//        showIconModeCached = SightHUDConfig.ICON_CACHED_VISIBILITY;
//        showIconModeExact = SightHUDConfig.ICON_EXACT_VISIBILITY;
        showIconModeCached = false;
        showIconModeExact = false;

        eachIconSizeX = scaleGUIIcon(ICON_SIXE_X_RAW, SightHUDConfig.CUSTOM_ICONS_SCALE);
        eachIconSizeY = scaleGUIIcon(ICON_SIXE_Y_RAW, SightHUDConfig.CUSTOM_ICONS_SCALE);

        cachedPosY = SightHUDConfig.ICONS_PAIR_POS_Y;
        exactPosY = SightHUDConfig.ICONS_PAIR_POS_Y;

        if (SightHUDConfig.ICON_SEQUENCE == 2) {
            // icon for 'mode exact' first
            exactPosX = SightHUDConfig.ICONS_PAIR_POS_X;
            cachedPosX = exactPosX + eachIconSizeX + SightHUDConfig.ICONS_X_OFFSET_IN_PAIR;

        } else {
            // icon for 'mode cached' first
            // or fallback (default)
            cachedPosX = SightHUDConfig.ICONS_PAIR_POS_X;
            exactPosX = cachedPosX + eachIconSizeX + SightHUDConfig.ICONS_X_OFFSET_IN_PAIR;
        }
    }

    @SubscribeEvent
    public void onRenderHUD(RenderGameOverlayEvent.Post event) {
        if (event.getType() != RenderGameOverlayEvent.ElementType.ALL) return;

        Minecraft mc = Minecraft.getMinecraft();

        GlStateManager.enableBlend();

        if (showIconModeCached) {
            mc.getTextureManager().bindTexture(ICON_MODE_CACHED);
            Gui.drawModalRectWithCustomSizedTexture(cachedPosX, cachedPosY, 0, 0, eachIconSizeX, eachIconSizeY, eachIconSizeX, eachIconSizeY);
        }

        if (showIconModeExact) {
            mc.getTextureManager().bindTexture(ICON_MODE_EXACT);
            Gui.drawModalRectWithCustomSizedTexture(exactPosX, exactPosY, 0, 0, eachIconSizeX, eachIconSizeY, eachIconSizeX, eachIconSizeY);
        }

        GlStateManager.disableBlend();
    }

    // TODO отдельный метод для всего мода
    private static int scaleGUIIcon(int input, float customScale) {
        return (int) (input * customScale / 8F);
    }

    public static void changeIconCachedVisibility(final boolean visibility) {
        if (SightHUDConfig.ICON_CACHED_VISIBILITY) {
            showIconModeCached = visibility;
        } else {
            showIconModeCached = false;
        }
    }

    public static void changeIconExactVisibility(final boolean visibility) {
        if (SightHUDConfig.ICON_EXACT_VISIBILITY) {
            showIconModeExact = visibility;
        } else {
            showIconModeExact = false;
        }
    }
}
