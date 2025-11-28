package com.krisstal.crybaby.Modules.Hud;

import com.krisstal.crybaby.ClickGui.settings.ModeSetting;
import com.krisstal.crybaby.Modules.Category;
import com.krisstal.crybaby.Modules.Module;
import com.krisstal.crybaby.utils.render.DrawHelper;
import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.AbstractGui;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.potion.Effect;
import net.minecraft.potion.EffectInstance;
import net.minecraftforge.client.event.GuiScreenEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.awt.*;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

public class BuffHUD extends Module {
    ModeSetting storona = new ModeSetting("Storona","Sprava","Sleva","Sprava","SpravaSverxy","SpravaSverxy2");
    public BuffHUD() {
        super("BuffHUD", Category.Hud, 0);
        addSetting(storona);
    }

    private int x = 0;
    private int y = 0;
    private final int slotSize = 24;
    private final int padding = 4;
    private final int slotSpacing = 2;
    private boolean initialized = false;
    private int totalWidth;
    private int totalHeight;
    private String lastMode = ""; // Для отслеживания изменения настройки

    @SubscribeEvent
    public void render(RenderGameOverlayEvent e) {
        if (e.getType() == RenderGameOverlayEvent.ElementType.TEXT && mc.player != null) {
            initialize();
            clampToScreenBounds();

            Collection<EffectInstance> effects = mc.player.getActiveEffects();
            if (effects.isEmpty()) return;

            // Рассчитываем общую высоту
            totalHeight = (slotSize + slotSpacing) * effects.size() - slotSpacing + padding * 2;

            // Рассчитываем позицию Y в зависимости от режима
            int screenHeight = mc.getWindow().getGuiScaledHeight();
            if (storona.isMode("SpravaSverxy") || storona.isMode("SpravaSverxy2")) {
                // Для SpravaSverxy и SpravaSverxy2 оставляем текущую позицию Y (сверху)
                y = Math.max(y, 10); // Минимальный отступ сверху
            } else {
                // Для других режимов центрируем по вертикали
                y = (screenHeight - totalHeight) / 2;
            }

            int startY = y;

            // Для SpravaSverxy2 эффекты идут в обратном порядке и влево
            List<EffectInstance> orderedEffects = new LinkedList<>(effects);
            if (storona.isMode("SpravaSverxy2")) {
                Collections.reverse(orderedEffects);
            }

            // Draw background for all effects
            DrawHelper.ClientRect3(
                    x - padding,
                    y - padding,
                    slotSize + padding * 2,
                    totalHeight,
                    new Color(0x76000000, true)
            );

            for (EffectInstance effect : orderedEffects) {
                renderEffectSlot(e.getMatrixStack(), effect, x, startY);
                startY += slotSize + slotSpacing;
            }
        }
    }

    @SubscribeEvent
    public void onRenderOverlayPre(RenderGameOverlayEvent.Pre e) {
        if (e.getType() == RenderGameOverlayEvent.ElementType.POTION_ICONS) {
            e.setCanceled(true);
        }
    }

    private void renderEffectSlot(MatrixStack matrixStack, EffectInstance effect, int xPos, int yPos) {
        // Calculate progress (0.0 - 1.0)
        float progress = 1.0f;
        int duration = effect.getDuration();
        if (duration > 0 && duration != 32767) {
            progress = Math.min(1.0f, (float) duration / (20 * 60 * 3));
        }

        // 1. Draw background rectangle for the entire slot
        DrawHelper.ClientRect2(
                xPos,
                yPos,
                slotSize,
                slotSize,
                new Color(0x55000000, true)
        );

        // 2. Draw progress bar (filled from bottom to top)
        Color barColor = getProgressColor(progress);
        int barHeight = (int) (slotSize * progress);

        DrawHelper.ClientRect2(
                xPos,
                yPos + (slotSize - barHeight),
                slotSize,
                barHeight,
                new Color(barColor.getRed(), barColor.getGreen(), barColor.getBlue(), 100)
        );

        // 3. Draw effect icon
        Effect effectType = effect.getEffect();
        if (effectType != null) {
            TextureAtlasSprite sprite = Minecraft.getInstance().getMobEffectTextures().get(effectType);
            if (sprite != null) {
                mc.getTextureManager().bind(sprite.atlas().location());
                AbstractGui.blit(
                        matrixStack,
                        xPos + 3,
                        yPos + 3,
                        0,
                        18,
                        18,
                        sprite
                );
            }
        }

        // 4. Draw amplifier level
        if (effect.getAmplifier() > 0) {
            String levelText = String.valueOf(effect.getAmplifier() + 1);
            int textWidth = mc.font.width(levelText);
            int textX = xPos + slotSize - textWidth - 2;
            int textY = yPos + slotSize - 9;

            DrawHelper.ClientRect(
                    textX - 1,
                    textY - 1,
                    textWidth + 2,
                    10,
                    new Color(0x77000000, true)
            );

            mc.font.drawShadow(
                    matrixStack,
                    levelText,
                    textX,
                    textY,
                    Color.WHITE.getRGB()
            );
        }
    }

    private Color getProgressColor(float progress) {
        if (progress < 0.25f) return Color.RED;
        if (progress < 0.5f) return Color.ORANGE;
        if (progress < 0.75f) return Color.YELLOW;
        return Color.GREEN;
    }

    private void initialize() {
        if (!initialized || !lastMode.equals(storona.getMode())) {
            totalWidth = slotSize + padding * 2;
            totalHeight = 100;

            int screenWidth = mc.getWindow().getGuiScaledWidth();
            int screenHeight = mc.getWindow().getGuiScaledHeight();

            if (storona.isMode("Sleva")) {
                // Слева с отступом
                x = 10;
                y = (screenHeight - totalHeight) / 2;
            }
            else if (storona.isMode("Sprava")) {
                // Справа с отступом
                x = screenWidth - totalWidth - 10;
                y = (screenHeight - totalHeight) / 2;
            }
            else if (storona.isMode("SpravaSverxy")) {
                // Справа сверху (эффекты вниз)
                x = screenWidth - totalWidth - 10;
                y = 10;
            }
            else if (storona.isMode("SpravaSverxy2")) {
                // Справа сверху (эффекты вверх)
                x = screenWidth - totalWidth - 10;
                y = 10;
            }

            lastMode = storona.getMode();
            initialized = true;
        }
    }

    @SubscribeEvent
    public void onMouseDrag(GuiScreenEvent.MouseDragEvent e) {
        if (mc.screen instanceof ChatScreen) {
            initialize();

            int mouseX = (int) (e.getMouseX() * mc.getWindow().getGuiScale());
            int mouseY = (int) (e.getMouseY() * mc.getWindow().getGuiScale());

            if (mouseX >= x - padding &&
                    mouseX <= x + slotSize + padding &&
                    mouseY >= y - padding &&
                    mouseY <= y + totalHeight + padding) {

                if (storona.isMode("SpravaSverxy") || storona.isMode("SpravaSverxy2")) {
                    // Для SpravaSverxy двигаем по обеим осям
                    x = mouseX - slotSize / 2;
                    y = mouseY - padding;
                } else {
                    // Для других режимов только по горизонтали
                    x = mouseX - slotSize / 2;
                }
                clampToScreenBounds();
            }
        }
    }

    private void clampToScreenBounds() {
        if (mc.getWindow() == null || mc.player == null) return;

        int screenWidth = mc.getWindow().getGuiScaledWidth();
        int screenHeight = mc.getWindow().getGuiScaledHeight();

        Collection<EffectInstance> effects = mc.player.getActiveEffects();
        if (!effects.isEmpty()) {
            totalHeight = (slotSize + slotSpacing) * effects.size() - slotSpacing + padding * 2;
        }

        // Горизонтальные ограничения для всех режимов
        if (x + totalWidth > screenWidth) {
            x = screenWidth - totalWidth;
        }
        if (x < 0) {
            x = 0;
        }

        // Вертикальные ограничения для SpravaSverxy и SpravaSverxy2
        if (storona.isMode("SpravaSverxy") || storona.isMode("SpravaSverxy2")) {
            if (y < 0) {
                y = 0;
            }
            if (y + totalHeight > screenHeight) {
                y = screenHeight - totalHeight;
            }
        }
        else {
            // Вертикальное центрирование для других режимов
            y = (screenHeight - totalHeight) / 2;
        }
    }
}