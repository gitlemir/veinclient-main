package com.krisstal.crybaby.ClickGui;

import com.krisstal.crybaby.ExampleMod;
import com.krisstal.crybaby.Modules.Category;
import com.krisstal.crybaby.utils.render.DrawHelper;
import com.krisstal.crybaby.utils.styled.StyledFontRenderer;
import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.StringTextComponent;

import java.awt.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ClickGUIScreen extends Screen {
    public static List<Frame> categoryFrames = new ArrayList<>();
    private static final ResourceLocation MISC_ICON = new ResourceLocation(ExampleMod.MOD_ID, "images/misc.png");
    private static final ResourceLocation RENDER_ICON = new ResourceLocation("images/gui/render.png");
    private static final ResourceLocation PLAYER_ICON = new ResourceLocation("images/gui/player.png");
    private Category selectedCategory = null;
    private Map<Category, Frame> frameMap = new HashMap<>();
    private int backgroundWidth = 300;
    private int backgroundHeight = 250;
    private int topPanelHeight = 40;
    private int iconSize = 12;
    private int iconSpacing = 20;
    private int scrollOffset;
    private int topPanelX, topPanelY, mainPanelX, mainPanelY;
    private int mainPanelWidth;
    private int mainPanelHeight;
    private int maxPanelHeight;

    public ClickGUIScreen() {
        super(new StringTextComponent("ClickGUI"));
        initFrames();
        maxPanelHeight = Minecraft.getInstance().getWindow().getHeight() - 40;
    }

    private int calculateMainPanelHeight() {
        if (selectedCategory == null) {
            return backgroundHeight - topPanelHeight - 10;
        }

        Frame frame = frameMap.get(selectedCategory);
        int contentHeight = frame.getContentHeight() + 20;
        int maxHeight = maxPanelHeight - topPanelHeight - 10;

        return Math.min(contentHeight, maxHeight);
    }

    private void initFrames() {
        for (Category category : Category.values()) {
            Frame frame = new Frame(0, 0, 200, 20, category);
            categoryFrames.add(frame);
            frameMap.put(category, frame);
        }
    }

    @Override
    public void render(MatrixStack m, int mouseX, int mouseY, float partialTicks) {
        this.renderBackground(m);

        // Уменьшаем ширину в 2 раза
        int scaledBackgroundWidth = backgroundWidth / 2;
        int scaledTopPanelHeight = topPanelHeight / 2;

        // Рассчитываем позиции панелей с уменьшенной шириной
        topPanelX = (width - scaledBackgroundWidth) / 2;
        topPanelY = (height - backgroundHeight) / 2;

        mainPanelX = topPanelX;
        mainPanelY = topPanelY + scaledTopPanelHeight + 5; // Уменьшенный отступ
        mainPanelWidth = scaledBackgroundWidth;
        mainPanelHeight = calculateMainPanelHeight();

        // Рисуем верхнюю панель с уменьшенной шириной
        DrawHelper.ClientRect3(topPanelX, topPanelY, scaledBackgroundWidth, scaledTopPanelHeight, new Color(0xBF262525, true));

        // Рендерим иконки категорий в верхней панели
        renderCategoryIcons(m, mouseX, mouseY, scaledBackgroundWidth, scaledTopPanelHeight);

        // Рендерим модули в основной панели
        if (selectedCategory != null) {
            Frame frame = frameMap.get(selectedCategory);
            frame.x = mainPanelX + 5; // Уменьшенный отступ
            frame.y = mainPanelY + 5 + scrollOffset; // Уменьшенный отступ

            // Уменьшаем ширину фрейма
            frame.width = scaledBackgroundWidth - 10; // Ширина минус отступы

            frame.render(m, mouseX, mouseY, partialTicks);
        } else {
            String message = "vein client";
            StyledFontRenderer.draws(m, ExampleMod.font2, message,
                    mainPanelX + mainPanelWidth / 2 - StyledFontRenderer.getWidth(ExampleMod.font2, message) / 2,
                    mainPanelY + mainPanelHeight / 2,
                    new Color(0xFFFFFFFF));
        }
        super.render(m, mouseX, mouseY, partialTicks);
    }

    private void renderCategoryIcons(MatrixStack m, int mouseX, int mouseY, int panelWidth, int panelHeight) {
        // Рассчитываем общую ширину всех иконок с отступами
        int totalIconsWidth = (iconSize * 3) + (iconSpacing * 2);
        // Стартовая позиция по X для центрирования
        int startX = topPanelX + (panelWidth - totalIconsWidth) / 2;
        // Центрирование по Y внутри верхней панели
        int centerY = topPanelY + (panelHeight - iconSize) / 2;

        renderIcon(m, PLAYER_ICON, startX, centerY, mouseX, mouseY, Category.Player);
        renderIcon(m, RENDER_ICON, startX + iconSize + iconSpacing, centerY, mouseX, mouseY, Category.Visual);
        renderIcon(m, MISC_ICON, startX + (iconSize + iconSpacing) * 2, centerY, mouseX, mouseY, Category.Hud);
    }

    private void renderIcon(MatrixStack m, ResourceLocation icon, int x, int y, int mouseX, int mouseY, Category category) {
        boolean hovered = isHovered(x, y, mouseX, mouseY);
        Minecraft minecraft = Minecraft.getInstance();

        // Включаем поддержку прозрачности
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();

        try {
            minecraft.getTextureManager().bind(icon);
            // Рисуем текстуру с прозрачностью
            blit(m, x, y, 0, 0, iconSize, iconSize, iconSize, iconSize);
        } catch (Exception e) {
            // Оставляем красный квадрат для ошибок, но тоже с прозрачностью
            fill(m, x, y, x + iconSize, y + iconSize, 0x80FF0000);
        }

        // Отключаем смешивание после отрисовки
        RenderSystem.disableBlend();

        if (hovered) {
            // Для эффекта наведения используем полупрозрачный белый
            fill(m, x, y, x + iconSize, y + iconSize, 0x60FFFFFF);
        }
    }

    private boolean isHovered(int iconX, int iconY, int mouseX, int mouseY) {
        return mouseX >= iconX && mouseX <= iconX + iconSize &&
                mouseY >= iconY && mouseY <= iconY + iconSize;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int mouseButton) {
        // Рассчитываем размеры панели для позиционирования иконок
        int scaledBackgroundWidth = backgroundWidth / 2;
        int scaledTopPanelHeight = topPanelHeight / 2;

        // Повторяем расчеты из renderCategoryIcons
        int totalIconsWidth = (iconSize * 3) + (iconSpacing * 2);
        int startX = topPanelX + (scaledBackgroundWidth - totalIconsWidth) / 2;
        int centerY = topPanelY + (scaledTopPanelHeight - iconSize) / 2;

        // Обработка кликов по иконкам
        if (checkIconClick(mouseX, mouseY, startX, centerY, Category.Player) ||
                checkIconClick(mouseX, mouseY, startX + iconSize + iconSpacing, centerY, Category.Visual) ||
                checkIconClick(mouseX, mouseY, startX + (iconSize + iconSpacing) * 2, centerY, Category.Hud)) {
            return true;
        }

        // Обработка кликов в основной панели
        if (selectedCategory != null &&
                mouseX >= mainPanelX && mouseX <= mainPanelX + mainPanelWidth &&
                mouseY >= mainPanelY && mouseY <= mainPanelY + mainPanelHeight) {

            Frame frame = frameMap.get(selectedCategory);
            frame.mouseClicked(mouseX, mouseY, mouseButton);
            mainPanelHeight = calculateMainPanelHeight();
        }
        return super.mouseClicked(mouseX, mouseY, mouseButton);
    }

    private boolean checkIconClick(double mouseX, double mouseY, int iconX, int iconY, Category category) {
        if (mouseX >= iconX && mouseX <= iconX + iconSize &&
                mouseY >= iconY && mouseY <= iconY + iconSize) {
            selectedCategory = category;
            scrollOffset = 0;
            return true;
        }
        return false;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
        if (selectedCategory != null &&
                mouseX >= mainPanelX && mouseX <= mainPanelX + mainPanelWidth &&
                mouseY >= mainPanelY && mouseY <= mainPanelY + mainPanelHeight) {

            Frame frame = frameMap.get(selectedCategory);
            int maxScroll = Math.max(0, frame.getContentHeight() - (mainPanelHeight - 20));
            scrollOffset = (int) Math.max(-maxScroll, Math.min(0, scrollOffset - delta * 10));
            return true;
        }
        return false;
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        for (Frame f : categoryFrames) {
            f.mouseReleased(mouseX, mouseY, button);
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        for (Frame f : categoryFrames) {
            f.keyPressed(keyCode);
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }
}