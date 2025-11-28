package com.krisstal.crybaby.ClickGui;

import com.krisstal.crybaby.ClickGui.components.Component;
import com.krisstal.crybaby.ExampleMod;
import com.krisstal.crybaby.Modules.Category;
import com.krisstal.crybaby.Modules.Module;
import com.krisstal.crybaby.Modules.ModuleManager;
import com.krisstal.crybaby.Modules.Hud.Theme;
import com.krisstal.crybaby.utils.render.DrawHelper;
import com.krisstal.crybaby.utils.styled.StyledFontRenderer;
import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.Minecraft;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class Frame {
    public List<Button> buttonList = new ArrayList<>();
    public int x, y, width, height;
    public boolean extended = true;
    public Category category;
    public int contentHeight;

    public Frame(int x, int y, int width, int height, Category category) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.category = category;

        int y1 = y + height;
        int shifting = height;

        for (Module m : ModuleManager.modules) {
            if (m.getCategory() == category) {
                // Центрируем кнопки по оси X относительно фрейма
                int buttonX = x + (width - this.width) / 2;
                buttonList.add(new Button(m, buttonX, y1, this.width, height, this, shifting));
                y1 += height;
                shifting += height;
            }
        }
        calculateContentHeight();
    }

    public void calculateContentHeight() {
        contentHeight = height; // Заголовок
        for (Button button : buttonList) {
            contentHeight += button.height; // Базовая высота кнопки
            if (button.extended) {
                for (Component component : button.components) {
                    if (component.setting.isVisible()) {
                        contentHeight += height; // Высота компонента
                    }
                }
            }
        }
    }

    public int getContentHeight() {
        int totalHeight = 0;

        for (Button b : buttonList) {
            totalHeight += b.height; // Высота кнопки модуля

            if (b.extended) {
                for (Component c : b.components) {
                    if (c.setting.isVisible()) {
                        totalHeight += height; // Высота компонента
                    }
                }
            }
        }

        return totalHeight;
    }

    public void render(MatrixStack m, int mouseX, int mouseY, float partialTicks) {
        // Вычисляем общую высоту фрейма
        int totalHeight = height;
        for (Button button : buttonList) {
            totalHeight += height;
            if (button.extended) {
                for (Component component : button.components) {
                    if (component.setting.isVisible()) {
                        totalHeight += height;
                    }
                }
            }
        }

        // Рассчитываем центр экрана по оси X
        int screenWidth = Minecraft.getInstance().getWindow().getGuiScaledWidth();
        int centerX = (screenWidth - width) / 2;

        DrawHelper.ClientRect3(centerX, y - 6, width, totalHeight + 20, new Color(0xBF262525, true));
        StyledFontRenderer.draws(m, ExampleMod.nebig, category.name(),
                centerX + width / 2 - StyledFontRenderer.getWidth(ExampleMod.nebig, category.name()) / 2,
                y + 3 + 3, new Color(Theme.Text(0)));

        if (extended) {
            int y1 = y + height;
            for (Button b : buttonList) {
                b.x = centerX;
                b.y = y1;
                y1 += height;
                b.render(m, mouseX, mouseY, partialTicks);
            }
        }
    }

    public void mouseClicked(double mouseX, double mouseY, int mouseButton) {
        if (extended) {
            for (Button b : buttonList) {
                b.mouseClicked(mouseX, mouseY, mouseButton);
            }
        }
    }

    public void keyPressed(int keyCode) {
        for (Button b : buttonList) {
            b.keyPressed(keyCode);
        }
    }

    public void mouseReleased(double p_231044_1_, double p_231044_3_, int p_231044_5_) {
        for (Button b : buttonList) {
            b.mouseReleased(p_231044_1_, p_231044_3_, p_231044_5_);
        }
    }

    public void updateButtons() {
        int shifting = height;
        for (Button b : buttonList) {
            b.shifting = shifting;
            shifting += height;
            if (b.extended) {
                for (Component c : b.components) {
                    if (c.setting.isVisible()) {
                        shifting += height;
                    }
                }
            }
        }
    }
}