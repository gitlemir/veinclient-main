package com.krisstal.crybaby.ClickGui;


import com.krisstal.crybaby.ClickGui.components.CheckBox;
import com.krisstal.crybaby.ClickGui.components.Component;
import com.krisstal.crybaby.ClickGui.components.ModeBox;
import com.krisstal.crybaby.ClickGui.components.SimpleSlider;

import com.krisstal.crybaby.ClickGui.settings.BooleanSetting;
import com.krisstal.crybaby.ClickGui.settings.ModeSetting;
import com.krisstal.crybaby.ClickGui.settings.NumberSetting;
import com.krisstal.crybaby.ClickGui.settings.Setting;
import com.krisstal.crybaby.ExampleMod;
import com.krisstal.crybaby.Modules.Module;
import com.krisstal.crybaby.Modules.Hud.Theme;
import com.krisstal.crybaby.utils.render.DrawHelper;
import com.krisstal.crybaby.utils.styled.StyledFontRenderer;
import com.mojang.blaze3d.matrix.MatrixStack;

import org.lwjgl.glfw.GLFW;
;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class Button {
    public Module module;
    public int x, y, width, height;
    public boolean extended;
    public Frame parent;
    public int shifting;
    public boolean binding;
    public List<Component> components = new ArrayList<>();

    public Button(Module module, int x, int y, int width, int height, Frame parent, int shifting) {
        this.module = module;
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.parent = parent;
        this.shifting = shifting;

        int setShifting = parent.height;

        for (Setting<Number> s : module.settingList) {
            if (s instanceof BooleanSetting) {
                components.add(new CheckBox(s, this, setShifting));
            } else if (s instanceof ModeSetting) {
                components.add(new ModeBox(s, this, setShifting));
            } else if (s instanceof NumberSetting) {
                components.add(new SimpleSlider(s, this, setShifting, ((NumberSetting) s).getDefaultvalue()));            }
            setShifting += parent.height;
        }
    }


    public void render(MatrixStack m, int mx, int my, float partialTicks) {
        if (module.isEnable()) {

            DrawHelper.ClientRect(parent.x + 3, parent.y + shifting + 4 + 4+2, parent.width - 6, 17, new Color(Theme.RectColor(0)));
        }  else if(!module.isEnable()) {
            DrawHelper.ClientRect(parent.x + 3, parent.y + shifting + 4 + 4 + 2, parent.width - 6, 17, new Color(0x5C2E2E31, true));
        }
        if(binding) {
            StyledFontRenderer.draws(m, ExampleMod.nebig, "press...", parent.x + 4, parent.y + shifting + 15, new Color(0xFFFFFFFF, true));
        }
        else if(isHovered(mx,my)){
            StyledFontRenderer.draws(m, ExampleMod.bb, module.getName(), parent.x + 7, parent.y + shifting + 16,  new Color(0xFFFFFFFF, true));
        }else{
            StyledFontRenderer.draws(m, ExampleMod.nebig, module.getName(), parent.x + 6, parent.y + shifting + 16, new Color(0xFFFFFFFF, true));
        }
        if (!module.settingList.isEmpty()) {
        }
        if (extended) {
            for (Component c : components) {
                c.draw(m, mx, my);
            }
        }
    }

    public void mouseReleased(double p_231044_1_, double p_231044_3_, int p_231044_5_) {
        for (Component c : components) {
            c.mouseReleased(p_231044_1_, p_231044_3_, p_231044_5_);
        }
    }

    public void mouseClicked(double mouseX, double mouseY, int mouseButton) {
        if (isHovered(mouseX, mouseY)) {
            if (mouseButton == 0) {
                module.toggle();
            } else if (mouseButton == 1) {
                extended = !extended;
                parent.updateButtons();
            } else if (mouseButton == 2) {
                binding = !binding;
            }
        }
        if (extended) {
            for (Component c : components) {
                c.mouseClicked((int) mouseX, (int) mouseY, mouseButton);
            }
        }
    }

    protected void keyPressed(int keyCode) {
        if (binding) {
            if (keyCode != GLFW.GLFW_KEY_ESCAPE) {
                if (keyCode != GLFW.GLFW_KEY_DELETE) {
                    module.setBinding(keyCode);
                } else {
                    module.setBinding(0);
                }
            }
            binding = false;
        }
    }

    public boolean isHovered(double mouseX, double mouseY) {
        return mouseX > parent.x && mouseX < parent.x + parent.width && mouseY > parent.y + shifting +6&& mouseY < parent.y + shifting + parent.height + 6;
    }
}