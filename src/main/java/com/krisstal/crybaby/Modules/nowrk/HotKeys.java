package com.krisstal.crybaby.Modules.nowrk;

import com.krisstal.crybaby.ExampleMod;
import com.krisstal.crybaby.Modules.Category;
import com.krisstal.crybaby.Modules.Module;
import com.krisstal.crybaby.Modules.ModuleManager;
import com.krisstal.crybaby.utils.render.DrawHelper;
import com.krisstal.crybaby.utils.styled.StyledFontRenderer;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraftforge.client.event.GuiScreenEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import org.lwjgl.glfw.GLFW;

import java.awt.*;

public class HotKeys extends Module {
    int x = 50;
    int y = 70;
    int hh = 24;
    int h;
    int ytext = 78;

    public HotKeys(){
        super("Hot-Keys",  Category.Visual, 0);

    }

    @SubscribeEvent
    public void render(RenderGameOverlayEvent e){
        h = hh;
        if (e.getType() == RenderGameOverlayEvent.ElementType.TEXT) {
            DrawHelper.drawRoundedRect(x + 8, y, StyledFontRenderer.getWidth(ExampleMod.font2, "Hot-Keys") + 75, 20, 2, new Color(0x79000000, true));
            StyledFontRenderer.drawString(e.getMatrixStack(), ExampleMod.ic, "w", x + 10, y - 3, Color.WHITE);
            StyledFontRenderer.drawString(e.getMatrixStack(), ExampleMod.font2, "Hot-Keys", x + 13 + StyledFontRenderer.getWidth(ExampleMod.ic, "w"), y - 3, Color.WHITE);
            java.util.ArrayList<Module> enabledMods = new java.util.ArrayList<>();
            float distance = 16f;

            for (Module module : ModuleManager.modules) {
                if (module.isEnable()) {
                    if (module.getBinding() != 0) {
                        enabledMods.add(module);
                    }
                } else {

                }
            }

            enabledMods.sort((module1, module2) -> mc.font.width(module2.getName()) - mc.font.width(module1.getName()));

            int ypos = y + 17;
            for (Module m : enabledMods) {
                int finalYpos = ypos;
                DrawHelper.drawRoundedRect(x + 8, finalYpos, StyledFontRenderer.getWidth(ExampleMod.font2, "Hot-Keys") + 75, 15, 2, new Color(0x79000000, true));int xpos = ((int) (x - mc.font.width(m.getName())));
                StyledFontRenderer.drawString(e.getMatrixStack(), ExampleMod.font2, m.getName() + " > " + GLFW.glfwGetKeyName(m.getBinding(), 1), x + 10, ypos - 1, Color.WHITE);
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
