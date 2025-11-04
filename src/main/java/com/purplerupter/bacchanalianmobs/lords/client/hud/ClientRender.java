package com.purplerupter.bacchanalianmobs.lords.client.hud;

import com.purplerupter.bacchanalianmobs.Tags;
import com.purplerupter.bacchanalianmobs.aaalib.util.i18n.TranslationType;
import com.purplerupter.bacchanalianmobs.lords.client.config.ClientConfig;
import com.purplerupter.bacchanalianmobs.lords.client.data.ClientLordData;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.EntityLiving;
import net.minecraft.util.ResourceLocation;

import static com.purplerupter.bacchanalianmobs.etc.proxy.ClientProxy.client;
import static com.purplerupter.bacchanalianmobs.aaalib.util.i18n.NormalFallback.getI18nOrFallback;
import static com.purplerupter.bacchanalianmobs.lords.LordsMain.MAX_LORD_LEVEL;
import static com.purplerupter.bacchanalianmobs.lords.buff.main.BuffManager.MAX_BUFF_LEVEL;
import static com.purplerupter.bacchanalianmobs.lords.client.utils.ArabicToRoman.arabicToRoman;
import static com.purplerupter.bacchanalianmobs.lords.client.utils.HealthBarUtils.getColorByLevel;
import static com.purplerupter.bacchanalianmobs.lords.client.utils.TextMaxWidth.getMaxTextWidth;

public class ClientRender {

    final static int halfBarSize = 91;
    final static int barSize = halfBarSize * 2;

    static int levelIndicationMaxSize;
    static int symmetricalSideSize;
    static int buffTextMaxSize;
    static int buffIconWidth;
    static int buffInternalGap;
    static int buffExternalGap;
    static int widthOfBuff;

    static int abilitiesInternalGap;
    static int abilitiesExternalGap;

    public static void init() {
        levelIndicationMaxSize = getMaxTextWidth(MAX_LORD_LEVEL, (byte) 1);
//        symmetricalSideSize = (halfBarSize / 2) - (levelIndicationMaxSize / 2);
        symmetricalSideSize = halfBarSize - (levelIndicationMaxSize / 2);
        System.out.println("Symetrical side size: " + symmetricalSideSize);

        buffTextMaxSize = getMaxTextWidth(MAX_BUFF_LEVEL, (byte) 2);
        buffIconWidth = 9;
        buffInternalGap = 2;
        buffExternalGap = 3;

        widthOfBuff = buffIconWidth + buffInternalGap + buffTextMaxSize + buffExternalGap;
        System.out.println("width of buff: " + widthOfBuff);

        abilitiesInternalGap = buffInternalGap;
        abilitiesExternalGap = buffExternalGap;
    }

    public static void renderHealthBar(EntityLiving lord, ClientLordData lordData) {
        final ScaledResolution scaledresolution = new ScaledResolution(client);
        final int width = scaledresolution.getScaledWidth();
        final int widthCentredForBar = (width / 2) - halfBarSize;
        final int yShift1 = 21;
        int xOffset = ClientConfig.xOffset;
        int yOffset = ClientConfig.yOffset;

        int color = getColorByLevel(lordData.level);
        float r = (float) ((color >> 16) & 0xFF) / 255f;
        float g = (float) ((color >> 8) & 0xFF) / 255f;
        float b = (float) ((color) & 0xFF) / 255f;

        GlStateManager.color(r, g, b, 1.0F);
        GlStateManager.tryBlendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA,
                GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA, GlStateManager.SourceFactor.ONE,
                GlStateManager.DestFactor.ZERO);
        GlStateManager.enableBlend();

        // bar
        client.getTextureManager().bindTexture(new ResourceLocation("textures/gui/bars.png"));
        renderBarPercent(xOffset + widthCentredForBar, yOffset + yShift1, lord.getHealth() / lord.getMaxHealth());

        int yLevelTop = yOffset + yShift1 - 8;

        // level indication
        String levelIndication = arabicToRoman(lordData.level);
        client.fontRenderer.drawStringWithShadow(
                levelIndication,
                (width / 2) - (client.fontRenderer.getStringWidth(levelIndication) / 2),
                yLevelTop,
                color
        );

        // buffs
        // 3 specific buffs on each side of the level indication
        final int buffsPerSide = 3;
        int freeSpaceLeft = symmetricalSideSize - (widthOfBuff * buffsPerSide);
//        System.out.println("Free space left: " + freeSpaceLeft);
        int buffStartPosX = widthCentredForBar;
        if (freeSpaceLeft < 0) {
            buffStartPosX -= freeSpaceLeft;
        }
//        System.out.println("buffStartPosX: " + buffStartPosX);

        // left side
        int buffPosX_1 = buffStartPosX;
        int buffPosX_2 = getNextBuff(buffPosX_1);
        int buffPosX_3 = getNextBuff(buffPosX_2);

        // right side
//        int buffPosX_4 = getNextBuff(buffPosX_3) + levelIndicationMaxSize;
        int buffPosX_4 = (width / 2) + (levelIndicationMaxSize / 2)
                + Math.max(freeSpaceLeft, 0);
//        System.out.println("buffPosX4: " + buffPosX_4 + " // width: " + width + " // levelIndicationMaxSize: " + levelIndication + " // free space left: " + freeSpaceLeft); // TODO починило?
        int buffPosX_5 = getNextBuff(buffPosX_4);
        int buffPosX_6 = getNextBuff(buffPosX_5);

        // render buff icons and text
        if (lordData.buffs.containsKey((byte)0)) {
            ResourceLocation ICON_HEALTH = new ResourceLocation(Tags.MOD_ID, "textures/gui/health.png");
            client.getTextureManager().bindTexture(ICON_HEALTH);
            Gui.drawModalRectWithCustomSizedTexture(buffPosX_1, yLevelTop, 0,0, 9, 9, 9, 9);
            client.fontRenderer.drawStringWithShadow(
                    lordData.buffs.get((byte)0).toString(),
                    buffPosX_1 + buffIconWidth + buffInternalGap,
                    yLevelTop,
                    color
            );
        }
        if (lordData.buffs.containsKey((byte)1)) {
            ResourceLocation ICON_REGENERATION = new ResourceLocation(Tags.MOD_ID, "textures/gui/regeneration.png");
            client.getTextureManager().bindTexture(ICON_REGENERATION);
            Gui.drawModalRectWithCustomSizedTexture(buffPosX_2, yLevelTop, 0,0, 9, 9, 9, 9);
            client.fontRenderer.drawStringWithShadow(
                    lordData.buffs.get((byte)1).toString(),
                    buffPosX_2 + buffIconWidth + buffInternalGap,
                    yLevelTop,
                    color
            );
        }
        if (lordData.buffs.containsKey((byte)2)) {
            ResourceLocation ICON_ENVIRONMENT = new ResourceLocation(Tags.MOD_ID, "textures/gui/environment.png");
            client.getTextureManager().bindTexture(ICON_ENVIRONMENT);
            Gui.drawModalRectWithCustomSizedTexture(buffPosX_3, yLevelTop, 0,0, 9, 9, 9, 9);
            client.fontRenderer.drawStringWithShadow(
                    lordData.buffs.get((byte)2).toString(),
                    buffPosX_3 + buffIconWidth + buffInternalGap,
                    yLevelTop,
                    color
            );
        }

        if (lordData.buffs.containsKey((byte)3)) {
            ResourceLocation ICON_DAMAGE = new ResourceLocation(Tags.MOD_ID, "textures/gui/damage.png");
            client.getTextureManager().bindTexture(ICON_DAMAGE);
            Gui.drawModalRectWithCustomSizedTexture(buffPosX_4, yLevelTop, 0,0, 9, 9, 9, 9);
            client.fontRenderer.drawStringWithShadow(
                    lordData.buffs.get((byte)3).toString(),
                    buffPosX_4 + buffIconWidth + buffInternalGap,
                    yLevelTop,
                    color
            );
        }
        if (lordData.buffs.containsKey((byte)4)) {
            ResourceLocation ICON_SPEED = new ResourceLocation(Tags.MOD_ID, "textures/gui/speed.png");
            client.getTextureManager().bindTexture(ICON_SPEED);
            Gui.drawModalRectWithCustomSizedTexture(buffPosX_5, yLevelTop, 0,0, 9, 9, 9, 9);
            client.fontRenderer.drawStringWithShadow(
                    lordData.buffs.get((byte)4).toString(),
                    buffPosX_5 + buffIconWidth + buffInternalGap,
                    yLevelTop,
                    color
            );
        }
        if (lordData.buffs.containsKey((byte)5)) {
            ResourceLocation ICON_SIGHT = new ResourceLocation(Tags.MOD_ID, "textures/gui/sight.png");
            client.getTextureManager().bindTexture(ICON_SIGHT);
            Gui.drawModalRectWithCustomSizedTexture(buffPosX_6, yLevelTop, 0,0, 9, 9, 9, 9);
            client.fontRenderer.drawStringWithShadow(
                    lordData.buffs.get((byte)5).toString(),
                    buffPosX_6 + buffIconWidth + buffInternalGap,
                    yLevelTop,
                    color
            );
        }

//        // abilities
//        int abilitiesStartPosX = widthCentredForBar + abilitiesExternalGap;
//        int abilitiesTotalWidth = abilitiesExternalGap + abilitiesExternalGap;
//        for (String ability : lordData.abilities) {
//            abilitiesTotalWidth += client.fontRenderer.getStringWidth(getReadabilityName(ability)) + abilitiesInternalGap;
//        }
//        abilitiesTotalWidth -= abilitiesInternalGap;
//        int freeSpaceInRow = barSize - abilitiesExternalGap - abilitiesExternalGap;
//
//        int heightOfLevelY = 9;
//        int yLevelBottom = yOffset + yShift1 + 8 + heightOfLevelY;
////        int rowsForAbilities = (barSize / abilitiesTotalWidth) + (barSize % abilitiesTotalWidth > 0 ? 1 : 0);
//
//        int currentY = yLevelBottom;
//        int currentX = abilitiesStartPosX;
//
//        for (String ability : lordData.abilities) {
//            int abilityTextWidth = client.fontRenderer.getStringWidth(getReadabilityName(ability));
//            if (freeSpaceInRow < abilityTextWidth) {
////                rowsForAbilities += 1;
////                if (client.player.world.getTotalWorldTime() % 40 == 0)
////                    client.player.sendMessage(new TextComponentString("Free space left in this row!"));
//                currentY -= heightOfLevelY;
//                currentX = abilitiesStartPosX;
//                freeSpaceInRow = barSize - abilitiesExternalGap - abilitiesExternalGap;
//            }
//            client.fontRenderer.drawStringWithShadow(
//                    getReadabilityName(ability),
//                    currentX,
//                    currentY,
//                    color
//            );
//            currentX += abilityTextWidth + abilitiesInternalGap;
//            freeSpaceInRow -= (currentX - abilitiesStartPosX);
//            if (freeSpaceInRow < abilitiesExternalGap) {
////                rowsForAbilities += 1;
//                currentY -= heightOfLevelY;
//                currentX = abilitiesStartPosX;
//                freeSpaceInRow = barSize - abilitiesExternalGap - abilitiesExternalGap;
//            }
//        }

        int abilitiesStartPosX = widthCentredForBar + abilitiesExternalGap;
        int freeSpaceInRow = barSize - abilitiesExternalGap - abilitiesExternalGap;

        int heightOfLevelY = 9; // Высота строки
        int yLevelBottom = yOffset + yShift1 + heightOfLevelY; // Начальная Y координата

        int currentY = yLevelBottom;
        int currentX = abilitiesStartPosX;

        // TODO уменьшить количество вызывов 'fontRenderer.drawStringWithShadow', объединив несколько имён в одно
        for (String ability : lordData.abilities) {
            String readableName = getReadabilityName(ability);
            int abilityTextWidth = client.fontRenderer.getStringWidth(readableName);

            // Проверяем, поместится ли текст на текущей строке
            if (freeSpaceInRow < abilityTextWidth) {
                // Переносим на новую строку
                currentY += heightOfLevelY;
                currentX = abilitiesStartPosX;
                freeSpaceInRow = barSize - abilitiesExternalGap - abilitiesExternalGap;
            }

            // Рисуем текст
            client.fontRenderer.drawStringWithShadow(
                    readableName,
                    currentX,
                    currentY,
                    color
            );

            // Обновляем текущие координаты и оставшееся место в строке
            currentX += abilityTextWidth + abilitiesInternalGap;
            freeSpaceInRow -= abilityTextWidth + abilitiesInternalGap;
        }

        GlStateManager.disableBlend();

    }

    private static int getNextBuff(int prevPos) {
        return prevPos + buffIconWidth + buffInternalGap + buffTextMaxSize + buffExternalGap;
    }

    private static void renderBarPercent(int x, int y, float percentHealth) {
        drawTexturedModalRect(x, y, 0, 60, 182, 5);
        int i = (int) (percentHealth * 183.0F);

        if (i > 0) {
            drawTexturedModalRect(x, y, 0, 65, i, 5);
        }
    }

    private static String getReadabilityName(String ability) {
//        return I18n.format("abilities." + ability);
//        return ability;
        return getI18nOrFallback(TranslationType.ABILITIES, ability);
    }

    private static void drawTexturedModalRect(int x, int y, int textureX, int textureY, int width,
                                              int height) {
        float u = 0.00390625F;
        float v = 0.00390625F;
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder bufferbuilder = tessellator.getBuffer();
        bufferbuilder.begin(7, DefaultVertexFormats.POSITION_TEX);
        bufferbuilder.pos((x), (y + height), 0)
                .tex(((textureX) * u), ((textureY + height) * v))
                .endVertex();
        bufferbuilder.pos((x + width), (y + height), 0)
                .tex(((textureX + width) * u), ((textureY + height) * v))
                .endVertex();
        bufferbuilder.pos((x + width), (y), 0)
                .tex(((textureX + width) * u), ((textureY) * v))
                .endVertex();
        bufferbuilder.pos((x), (y), 0)
                .tex(((textureX) * u), ((textureY) * v)).endVertex();
        tessellator.draw();
    }
}
