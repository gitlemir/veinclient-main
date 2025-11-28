package com.krisstal.crybaby.Modules.visual;

import com.krisstal.crybaby.ClickGui.settings.BooleanSetting;
import com.krisstal.crybaby.Modules.Category;
import com.krisstal.crybaby.Modules.Module;
import com.krisstal.crybaby.utils.MathUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.AbstractGui;
import net.minecraft.client.settings.PointOfView;
import net.minecraft.util.math.RayTraceResult;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.awt.*;

public class Crosshair extends Module {

    public final BooleanSetting staticCrosshair = new BooleanSetting("Statu4eskuu", false);
    public final BooleanSetting dynamicColor = new BooleanSetting("Dunam Color", true);

    private float animationSize;
    private final Minecraft mc = Minecraft.getInstance();
    private final int outlineColor = Color.BLACK.getRGB();
    private final int entityColor = Color.RED.getRGB();
    private final int defaultColor = Color.WHITE.getRGB();

    public Crosshair() {
        super("Crosshair", Category.Visual, 0);
        addSetting(staticCrosshair);
        addSetting(dynamicColor);
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public void onRenderGameOverlay(RenderGameOverlayEvent.Pre event) {
        if (event.getType() != RenderGameOverlayEvent.ElementType.CROSSHAIRS) return;
        if (!shouldRender()) return;

        event.setCanceled(true);
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public void onRenderOverlayPost(RenderGameOverlayEvent.Post event) {
        if (event.getType() != RenderGameOverlayEvent.ElementType.ALL) return;
        if (!shouldRender()) return;

        renderCustomCrosshair(event.getMatrixStack());
    }

    private void renderCustomCrosshair(com.mojang.blaze3d.matrix.MatrixStack matrixStack) {
        int screenWidth = mc.getWindow().getGuiScaledWidth();
        int screenHeight = mc.getWindow().getGuiScaledHeight();
        float centerX = screenWidth / 2f;
        float centerY = screenHeight / 2f;

        if (!staticCrosshair.isEnabled()) {
            animationSize = MathUtils.lerp(animationSize, 1 - mc.player.getAttackStrengthScale(0), 0.2f);
        } else {
            animationSize = 0;
        }

        // Уменьшенные размеры прицела
        final float LINE_LENGTH = 3.0f;  // Длина линии
        final float LINE_THICKNESS = 1.0f; // Толщина линии (одинаковая для всех)
        final float GAP = 2.0f + 4 * animationSize; // Базовый зазор + анимация

        int color = defaultColor;
        if (dynamicColor.isEnabled() &&
                mc.hitResult != null &&
                mc.hitResult.getType() == RayTraceResult.Type.ENTITY) {
            color = entityColor;
        }

        // Отрисовка всех линий с одинаковыми параметрами
        drawCrosshairLine(matrixStack,
                centerX,
                centerY - GAP - LINE_LENGTH/2,
                LINE_THICKNESS,
                LINE_LENGTH,
                color,
                false);

        drawCrosshairLine(matrixStack,
                centerX,
                centerY + GAP + LINE_LENGTH/2,
                LINE_THICKNESS,
                LINE_LENGTH,
                color,
                false);

        drawCrosshairLine(matrixStack,
                centerX - GAP - LINE_LENGTH/2,
                centerY,
                LINE_LENGTH,
                LINE_THICKNESS,
                color,
                true);

        drawCrosshairLine(matrixStack,
                centerX + GAP + LINE_LENGTH/2,
                centerY,
                LINE_LENGTH,
                LINE_THICKNESS,
                color,
                true);
    }

    private boolean shouldRender() {
        return isEnable() &&
                mc.player != null &&
                mc.level != null &&
                mc.options.getCameraType() == PointOfView.FIRST_PERSON &&
                !mc.options.hideGui &&
                mc.screen == null;
    }

    private void drawCrosshairLine(com.mojang.blaze3d.matrix.MatrixStack matrixStack,
                                   float x, float y,
                                   float width, float height,
                                   int color, boolean isHorizontal) {

        // Центрирование линии
        float renderX = x - width/2;
        float renderY = y - height/2;

        // Тонкий контур (0.5 пикселя)
        final float OUTLINE_SIZE = 0.5f;

        AbstractGui.fill(matrixStack,
                (int)(renderX - OUTLINE_SIZE),
                (int)(renderY - OUTLINE_SIZE),
                (int)(renderX + width + OUTLINE_SIZE),
                (int)(renderY + height + OUTLINE_SIZE),
                outlineColor);

        AbstractGui.fill(matrixStack,
                (int)renderX,
                (int)renderY,
                (int)(renderX + width),
                (int)(renderY + height),
                color);
    }
}