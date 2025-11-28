package com.krisstal.crybaby.ClickGui.components;

import com.krisstal.crybaby.ClickGui.Button;

import com.krisstal.crybaby.ClickGui.settings.Setting;
import com.krisstal.crybaby.Modules.Module;
import com.mojang.blaze3d.matrix.MatrixStack;

public abstract class Component {
    public double x;
    public double y;
    public Button parent;
    public Module module;
    public Setting<Number> setting;
    public int shifting;

    public Component(Setting<Number> setting, Button parent, int shifting) {
        this.shifting = shifting;
        this.setting = setting;
        this.parent = parent;
    }


    public void mouseClicked(int mouseX, int mouseY, int mouseButton) {
    }

    public void mouseReleased(double p_231044_1_, double p_231044_3_, int p_231044_5_) {
    }

    public void draw(MatrixStack m, int mouseX, int mouseY) {
    }




    public boolean isHovered(double mouseX, double mouseY) {
        return mouseX > parent.parent.x && mouseX < parent.parent.x + parent.parent.width && mouseY > parent.parent.y + parent.shifting + shifting && mouseY < parent.parent.y + parent.shifting + shifting + parent.parent.height;
    }
}
