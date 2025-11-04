package com.purplerupter.bacchanalianmobs.dynamicdifficulty.hud;

import com.purplerupter.bacchanalianmobs.dynamicdifficulty.DifficultyConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/**
 * Альтернативный HUD Динамической Сложности - простой режим
 */
// TODO значительная часть кода - копипаста из обычного DifficultyHud
@SideOnly(Side.CLIENT)
public class DifficultyHudSimple extends Gui {
    public static final DifficultyHudSimple INSTANCE = new DifficultyHudSimple();

    private double difficultyPoints = 0.0;
    private double previousPoints = 0.0;
    private double cachedDifference = 0D;
    private boolean previousPointsChanged = false;

    private static boolean shouldRenderActionPoints;
    private static double actionPointsRecentSum = 0D;
    private static long lastActionTime;
    private static short actionPointsTimeout;

    //    private static final String normalPointsFormat = "%.2f";
    private static final String totalPointsFormat = "%.2f";
    private static final String passivePointsFormat = "%.2f";
    private static final String actionPointsFormat = "%.3f";

    private static int difficultyTextColor;
    private static int differenceTextColorIncrease;
    private static int differenceTextColorLowering;
    private static int differenceTextColorZero;
    private static int actionTextColorNeutral;
    private static int actionTextColorPositive;
    private static int actionTextColorNegative;

    private static boolean check = false;

    public boolean shouldShowTotalPoints() {
        return HUDConfig.showTotalPoints;
    }

    public boolean shouldShowActionPoints() {
        return HUDConfig.showActionPoints && shouldRenderActionPoints;
    }

    public boolean shouldShowPassivePoints() {
        return HUDConfig.showPassivePoints;
    }

    public void updateConfig() {
        difficultyTextColor = DifficultyConfig.difficultyTextColor;
        differenceTextColorIncrease = DifficultyConfig.differenceTextColorIncrease;
        differenceTextColorLowering = DifficultyConfig.differenceTextColorLowering;
        differenceTextColorZero = DifficultyConfig.differenceTextColorZero;
        actionTextColorNeutral = DifficultyConfig.actionTextColorNeutral;
        actionTextColorPositive = DifficultyConfig.actionTextColorPositive;
        actionTextColorNegative = DifficultyConfig.actionTextColorNegative;
        actionPointsTimeout = DifficultyConfig.actionPointsTimeout;
    }

    public void updateActionPoints(double amount) {
        this.difficultyPoints += amount;
        renderActionPoints(amount);
//        ActionPointsStorage storage = new ActionPointsStorage(
//                amount,
//                System.currentTimeMillis()
//        );
    }

    public void updateButNotRenderAction(double amount) {
        this.difficultyPoints += amount;
    }

    public void updatePassivePoints(double newPointsAmount, double oldPointsAmount) {
//        this.previousPoints = oldPointsAmount != 0D ? oldPointsAmount : newPointsAmount;
        this.difficultyPoints = newPointsAmount;
        this.previousPoints = oldPointsAmount;
        this.previousPointsChanged = true;
    }

    public static void renderActionPoints(double amount) {
        shouldRenderActionPoints = true;
        actionPointsRecentSum += amount;
        lastActionTime = System.currentTimeMillis();
    }

    @SubscribeEvent
    public void onRenderOverlay(RenderGameOverlayEvent.Post event) {
        if (event.getType() != RenderGameOverlayEvent.ElementType.TEXT || !HUDConfig.visibility) return;

        if (!check) {
            updateConfig();
            check = true;
        }

        final Minecraft mc = Minecraft.getMinecraft();

//        // Подготовка OpenGL
////        GlStateManager.pushMatrix();
//        GlStateManager.enableBlend();
//        GlStateManager.disableAlpha();
//        GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);  // Сброс цвета для предотвращения желтизны

        // Координаты и размеры
        int posX = HUDConfig.customPosX;
        int posY = event.getResolution().getScaledHeight() - HUDConfig.customPosY;
//        short boxWidth = 90, boxHeight = 18, padding = 1;
        short boxWidth = 90, padding = 1;

//        // Текст
//        GlStateManager.pushMatrix();
//        GlStateManager.scale(1f, 1f, 1f);

        if (shouldShowTotalPoints()) {
            String textDifficulty = String.format(totalPointsFormat, difficultyPoints);
//            mc.fontRenderer.drawString(textDifficulty, posX + padding, posY - 8, difficultyTextColor);
            drawScaledText(mc, textDifficulty, posX + padding, posY - 8, difficultyTextColor);
        }

        // Разница очков
//        double diff = difficultyPoints - previousPoints;
        if (this.previousPointsChanged) {
            this.cachedDifference = difficultyPoints - previousPoints;
            this.previousPointsChanged = false;
        }
        if (shouldShowPassivePoints()) {
            int diffColor = this.cachedDifference > 0 ? differenceTextColorIncrease : (this.cachedDifference < 0 ? differenceTextColorLowering : differenceTextColorZero);
            String textDiff = String.format(passivePointsFormat, this.cachedDifference);
            int diffWidth = mc.fontRenderer.getStringWidth(textDiff);
//            mc.fontRenderer.drawString(textDiff, posX + boxWidth - diffWidth - padding * 2, posY - 8, diffColor);
            drawScaledText(mc, textDiff, posX + boxWidth - diffWidth - padding * 2, posY - 8, diffColor);
        }

        // Очки действий
//        if (shouldRenderActionPoints) {
        if (shouldShowActionPoints()) {
            int actionColor = actionPointsRecentSum == 0 ? actionTextColorNeutral :
                    (actionPointsRecentSum > 0 ? actionTextColorPositive : actionTextColorNegative);
            String textAction = String.format(actionPointsFormat, actionPointsRecentSum);
            int textActionWidth = mc.fontRenderer.getStringWidth(textAction);
//            mc.fontRenderer.drawString(textAction, posX + (boxWidth / 2) - (textActionWidth / 2), posY - 8, actionColor);
            drawScaledText(mc, textAction, posX + (boxWidth / 2) - (textActionWidth / 2), posY - 8, actionColor);

            if (System.currentTimeMillis() - lastActionTime > actionPointsTimeout * 1000L) {
                shouldRenderActionPoints = false;
                actionPointsRecentSum = 0D;
            }
        }

//        // Завершение отрисовки
//        GlStateManager.popMatrix();
//        GlStateManager.enableAlpha();
//        GlStateManager.disableBlend();
//        GlStateManager.popMatrix();
    }

    public void drawScaledText(final Minecraft mc, final String text, final int x, final int y, final int color) {
        drawScaledText(mc, text, x, y, 1.0F, color);
    }

    public void drawScaledText(final Minecraft mc, final String text, final int x, final int y, final float scale, final int color) {
        GlStateManager.pushMatrix();
        GlStateManager.scale(scale, scale, scale);
        mc.fontRenderer.drawString(text, x / scale, y / scale, color, false);
        GlStateManager.popMatrix();
    }
}