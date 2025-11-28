package com.krisstal.crybaby.Modules.Hud;

import com.krisstal.crybaby.ClickGui.settings.BooleanSetting;
import com.krisstal.crybaby.ExampleMod;
import com.krisstal.crybaby.Modules.Category;
import com.krisstal.crybaby.Modules.Module;
import com.krisstal.crybaby.utils.render.DrawHelper;
import com.krisstal.crybaby.utils.styled.StyledFontRenderer;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.awt.*;
import java.time.LocalTime;

public class hud extends Module {
    int x = 10;
    boolean ex = false;
    BooleanSetting times = new BooleanSetting("Time", true);
    BooleanSetting names = new BooleanSetting("Name", false);
    BooleanSetting fpss = new BooleanSetting("Fps", true);
    BooleanSetting roles = new BooleanSetting("Role", true);

    int y = 10;

    public hud() {
        super("Watermark", Category.Hud, 0);
        addSetting(times);
        addSetting(names);
        addSetting(fpss);
        addSetting(roles);
    }

    @SubscribeEvent
    public void render(RenderGameOverlayEvent e) {
        if (e.getType() == RenderGameOverlayEvent.ElementType.TEXT) {
            String fps = "FPS:" + mc.fpsString.split("fps")[0];
            String name = mc.player.getScoreboardName();
            String ch = "Vein";
            String ava = "f";
            String sssss = "/";
            String roleText = com.krisstal.crybaby.Other.roleclass.isOwner ? "role: owner" : "role: player"; // Определяем роль

            LocalTime currentTime = LocalTime.now();
            String time = String.format("%02d:%02d", currentTime.getHour(), currentTime.getMinute());
            int slesh = (int) StyledFontRenderer.getWidth(ExampleMod.nebig,sssss);
            int fpsWi = (int) StyledFontRenderer.getWidth(ExampleMod.nebig, fps);
            int nameWi = (int) StyledFontRenderer.getWidth(ExampleMod.nebig, name);
            int chWi = (int) StyledFontRenderer.getWidth(ExampleMod.nebig, ch);
            int timeWi = (int) StyledFontRenderer.getWidth(ExampleMod.nebig, time);
            int avaWi = (int) StyledFontRenderer.getWidth(ExampleMod.iccc, ava);
            int roleWidth = (int) StyledFontRenderer.getWidth(ExampleMod.iccc, roleText); // Ширина текста роли
            int totalWidth = avaWi + chWi - 3; // 10 - дополнительный отступ

            int xOffset = avaWi + chWi - 3; // Начальное смещение для дополнительных элементов
            if (times.isEnabled()) {
                totalWidth += timeWi + 5;
            }
            if (names.isEnabled()) {
                totalWidth += nameWi + 5;
            }
            if (fpss.isEnabled()) {
                totalWidth += fpsWi;
            }

            // Удаляем последний лишний пробел, если есть элементы
            if (times.isEnabled() || names.isEnabled() || fpss.isEnabled()) {
                totalWidth -= 5;
            }

            // Сдвигаем весь блок ниже (y = 30 вместо 10)
            int blockY = 10;
            int padding = 2;

            // Рисуем основной прямоугольник для всего блока
            DrawHelper.ClientRect3(
                    x - padding,
                    blockY - padding,
                    totalWidth + 2 * padding,
                    14 + 2 * padding,
                    new Color(0x76000000, true)
            );

            if (roles.isEnabled()) {
                // Рисуем прямоугольник для роли с динамической шириной
                DrawHelper.ClientRect3(
                        x - padding,
                        blockY - padding + 20,
                        roleWidth - 43 * padding, // Ширина по размеру текста + отступы
                        14 + 2 * padding,
                        new Color(0x76000000, true)
                );

                // Отображаем текст роли
                StyledFontRenderer.draws(
                        e.getMatrixStack(),
                        ExampleMod.nebig,
                        roleText,
                        x+avaWi-10, // Позиция X (с учетом padding)
                        blockY + 20 + 5, // Позиция Y (ниже основного блока)
                        Color.white
                );
            }

            // Рисуем элементы
            StyledFontRenderer.draws(e.getMatrixStack(), ExampleMod.nebig, "Vein", x + avaWi - 10, blockY + 5, Color.white);

            if (times.isEnabled()) {
                StyledFontRenderer.draws(e.getMatrixStack(), ExampleMod.nebig, sssss, x + xOffset - 6, blockY + 5, new Color(0x69FFFFFF, true));
                StyledFontRenderer.draws(e.getMatrixStack(), ExampleMod.nebig, time, x + xOffset, blockY + 5, Color.white);
                xOffset += timeWi + 5;
            }

            if (names.isEnabled()) {
                StyledFontRenderer.draws(e.getMatrixStack(), ExampleMod.nebig, sssss, x + xOffset - 6, blockY + 5, new Color(0x69FFFFFF, true));
                StyledFontRenderer.draws(e.getMatrixStack(), ExampleMod.nebig, name, x + xOffset, blockY + 5, Color.white);
                xOffset += nameWi + 5;
            }
            if (fpss.isEnabled()) {
                StyledFontRenderer.draws(e.getMatrixStack(), ExampleMod.nebig, sssss, x + xOffset - 6, blockY + 5, new Color(0x69FFFFFF, true));
                StyledFontRenderer.draws(e.getMatrixStack(), ExampleMod.nebig, fps, x + xOffset, blockY + 5, Color.white);
            }
        }
    }
}