package com.purplerupter.bacchanalianmobs.dynamicdifficulty.hud;

import com.purplerupter.bacchanalianmobs.Tags;
import com.purplerupter.bacchanalianmobs.dynamicdifficulty.DifficultyConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public class DifficultyHud extends Gui {
    private static final ResourceLocation TEXTURE = new ResourceLocation(Tags.MOD_ID, "textures/gui/frame.png");
    private static final ResourceLocation FILLER_TEXTURE = new ResourceLocation(Tags.MOD_ID, "textures/gui/filler.png");
    public static final DifficultyHud INSTANCE = new DifficultyHud();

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

//    public void setDifficultyPoints(double points, boolean passive, float actionAmount) {
//        this.previousPoints = passive ? this.difficultyPoints : (points - (this.difficultyPoints - this.previousPoints));
//        this.difficultyPoints = points;
//        if (actionAmount != 0) {
//            renderActionPoints(actionAmount);
//        }
//    }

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

        // Подготовка OpenGL
        GlStateManager.pushMatrix();
        GlStateManager.enableBlend();
        GlStateManager.disableAlpha();
        GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);  // Сброс цвета для предотвращения желтизны

        // Координаты и размеры
        int posX = HUDConfig.customPosX;
        int posY = event.getResolution().getScaledHeight() - HUDConfig.customPosY;
        short boxWidth = 90, boxHeight = 18, padding = 1;

        // Фон
        mc.getTextureManager().bindTexture(TEXTURE);
        drawModalRectWithCustomSizedTexture(posX, posY - 8, 0, 0, boxWidth, boxHeight + 8, boxWidth, boxHeight + 8);

        // Индикатор заполнения
        int fillerMaxWidth = boxWidth - (padding * 2);
//        int fillerWidth = (int) (fillerMaxWidth * (difficultyPoints / 1000.0));
        int fillerWidth = (int) (fillerMaxWidth * (difficultyPoints / DifficultyConfig.difficultyPointsMaximum));
        mc.getTextureManager().bindTexture(FILLER_TEXTURE);
        drawModalRectWithCustomSizedTexture(posX + padding, posY + padding, 0, 0, fillerWidth, boxHeight - (padding * 2), fillerMaxWidth, boxHeight - (padding * 2));

        // Текст
        GlStateManager.pushMatrix();
        GlStateManager.scale(1f, 1f, 1f);

        if (shouldShowTotalPoints()) {
            String textDifficulty = String.format(totalPointsFormat, difficultyPoints);
            mc.fontRenderer.drawString(textDifficulty, posX + padding, posY - 8, difficultyTextColor);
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
            mc.fontRenderer.drawString(textDiff, posX + boxWidth - diffWidth - padding * 2, posY - 8, diffColor);
        }

        // Очки действий
//        if (shouldRenderActionPoints) {
        if (shouldShowActionPoints()) {
            int actionColor = actionPointsRecentSum == 0 ? actionTextColorNeutral :
                    (actionPointsRecentSum > 0 ? actionTextColorPositive : actionTextColorNegative);
            String textAction = String.format(actionPointsFormat, actionPointsRecentSum);
            int textActionWidth = mc.fontRenderer.getStringWidth(textAction);
            mc.fontRenderer.drawString(textAction, posX + (boxWidth / 2) - (textActionWidth / 2), posY - 8, actionColor);

            if (System.currentTimeMillis() - lastActionTime > actionPointsTimeout * 1000L) {
                shouldRenderActionPoints = false;
                actionPointsRecentSum = 0D;
            }
        }

        // Завершение отрисовки
        GlStateManager.popMatrix();
        GlStateManager.enableAlpha();
        GlStateManager.disableBlend();
        GlStateManager.popMatrix();
    }

    private void saveRecentActionPoints() {

    }
}

