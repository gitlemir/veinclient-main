package com.krisstal.crybaby.Modules.nowrk;

import com.krisstal.crybaby.ClickGui.settings.BooleanSetting;
import com.krisstal.crybaby.ExampleMod;
import com.krisstal.crybaby.Modules.Category;
import com.krisstal.crybaby.Modules.Module;
import com.krisstal.crybaby.Other.Friends.StaffSystem;
import com.krisstal.crybaby.utils.render.DrawHelper;
import com.krisstal.crybaby.utils.styled.StyledFontRenderer;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.network.play.NetworkPlayerInfo;
import net.minecraftforge.client.event.GuiScreenEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.awt.*;

public class StaffList extends Module {
    int x = 150;
    int y = 70;
    int hh = 24;
    int h;
    int ytext = 78;

    public BooleanSetting blur = new BooleanSetting("\u0420\u0430\u0437\u043C\u044B\u0442\u0438\u0435", true);
    public StaffList(){
        super("StaffList",  Category.Visual, 0);
    }

    @SubscribeEvent
    public void render(RenderGameOverlayEvent e){
        h = hh;
        if (e.getType() == RenderGameOverlayEvent.ElementType.TEXT) {
            // бинды тпио
                DrawHelper.drawRoundedRect(x + 8, y, StyledFontRenderer.getWidth(ExampleMod.font2, "StaffList") + 75, 20, 2, new Color(0x79000000, true));
         StyledFontRenderer.drawString(e.getMatrixStack(), ExampleMod.ic, "g", x + 10, y - 3, Color.WHITE);
            StyledFontRenderer.drawString(e.getMatrixStack(), ExampleMod.font2, "StaffList", x + 13 + StyledFontRenderer.getWidth(ExampleMod.ic, "g"), y - 3, Color.WHITE);
            java.util.ArrayList<String> staffPlayers = new java.util.ArrayList<>();
            float distance = 16f;

            for (NetworkPlayerInfo player : mc.getConnection().getOnlinePlayers()) {
                if (StaffSystem.isStaff(player.getProfile().getName())) {
                    staffPlayers.add(player.getProfile().getName());
                }
            }

            staffPlayers.sort((player1, player2) -> mc.font.width(player2) - mc.font.width(player1));

            int ypos = y + 17;
            for (String player : staffPlayers) {
                int finalYpos = ypos;
                    DrawHelper.drawRoundedRect(x + 8, finalYpos, StyledFontRenderer.getWidth(ExampleMod.font2, "StaffList") + 75, 15, 2,new Color(0x79000000, true));int xpos = ((int) (x - mc.font.width(player)));
                StyledFontRenderer.drawString(e.getMatrixStack(), ExampleMod.font2, player, x + 10, ypos - 1, Color.WHITE);
                ypos += distance;
                h += distance;
            }
        }
    }


    @SubscribeEvent
    public void onMouseDrag(GuiScreenEvent.MouseDragEvent e) {
        if (mc.screen instanceof ChatScreen) {
            assert mc.player != null;
            try {
                if (e.getMouseX() > x - 1 && e.getMouseX() < x + StyledFontRenderer.getWidth(ExampleMod.font2, "Hot-Keys") + 40 && e.getMouseY() > y - 3 - 20 && e.getMouseY() < y + 15 + 20) {
                    x = (int) ((int) e.getMouseX() - StyledFontRenderer.getWidth(ExampleMod.font2, "Hot-Keys") / 2 + 1);
                    y = (int) e.getMouseY() - 5;
                    ytext = (int) e.getMouseY() - 5;
                }
            } catch (Exception exception) {
                if (e.getMouseX() > x - 1 && e.getMouseX() < x + StyledFontRenderer.getWidth(ExampleMod.font2, "Hot-Keys") +40  && e.getMouseY() > y - 3 - 20 && e.getMouseY() < y + 15 + 20) {
                    x = (int) ((int) e.getMouseX() - StyledFontRenderer.getWidth(ExampleMod.font2, "Hot-Keys") / 2 + 1);
                    y = (int) e.getMouseY() - 5;
                    ytext = (int) e.getMouseY() - 5;
                }
            }
        }
    }

}
