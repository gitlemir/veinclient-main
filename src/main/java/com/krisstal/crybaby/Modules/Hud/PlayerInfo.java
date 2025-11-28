package com.krisstal.crybaby.Modules.Hud;

import com.krisstal.crybaby.ExampleMod;
import com.krisstal.crybaby.Modules.Category;
import com.krisstal.crybaby.Modules.Module;
import com.krisstal.crybaby.utils.render.DrawHelper;
import com.krisstal.crybaby.utils.styled.StyledFontRenderer;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraftforge.client.event.GuiScreenEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.awt.*;


public class PlayerInfo extends Module {
    int x = 5;
    int y = mc.getWindow().getGuiScaledHeight() * 2 - 7;
    private String lastText = ""; // Для хранения последнего отрендеренного текста
    private int lastTextWidth = 0; // Для хранения последней ширины текста

    public PlayerInfo() {
        super("PlayerInfo", Category.Hud, 0);
    }

    @SubscribeEvent
    public void render(RenderGameOverlayEvent e) {
        if (e.getType() == RenderGameOverlayEvent.ElementType.TEXT) {
            // Убрана проверка на ChatScreen - теперь отображается всегда
            int xCoord = (int) mc.player.getX();
            int yCoord = (int) mc.player.getY();
            int zCoord = (int) mc.player.getZ();

            lastText = " X: " + xCoord + " Y: " + yCoord + " Z: " + zCoord;
            lastTextWidth = (int) StyledFontRenderer.getWidth(ExampleMod.nebig, lastText);

            DrawHelper.ClientRect3(x, y, lastTextWidth + 4, 18, new Color(0x76000000, true));
            StyledFontRenderer.drawString(e.getMatrixStack(), ExampleMod.nebig, lastText, x + 2, y + 16, Color.WHITE);
        }
    }

    @SubscribeEvent
    public void onMouseDrag(GuiScreenEvent.MouseDragEvent e) {
        if (mc.screen instanceof ChatScreen) {
            assert mc.player != null;
            int screenWidth = mc.getWindow().getGuiScaledWidth();
            int screenHeight = mc.getWindow().getGuiScaledHeight();
            int elementWidth = lastTextWidth + 4;
            int elementHeight = 18;

            // Проверка попадания в область элемента
            if (e.getMouseX() > x && e.getMouseX() < x + elementWidth &&
                    e.getMouseY() > y && e.getMouseY() < y + elementHeight) {

                // Новые координаты с центрированием
                int newX = (int) (e.getMouseX() - elementWidth / 2);
                int newY = (int) (e.getMouseY() - elementHeight / 2);

                // Ограничение по горизонтали
                newX = Math.max(0, Math.min(newX, screenWidth - elementWidth));

                // Ограничение по вертикали
                newY = Math.max(0, Math.min(newY, screenHeight - elementHeight));

                x = newX;
                y = newY;
            }
        }
    }
}