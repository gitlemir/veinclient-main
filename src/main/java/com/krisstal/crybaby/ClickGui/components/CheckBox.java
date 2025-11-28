package com.krisstal.crybaby.ClickGui.components;


import com.krisstal.crybaby.ClickGui.Button;
import com.krisstal.crybaby.ClickGui.settings.BooleanSetting;
import com.krisstal.crybaby.ClickGui.settings.Setting;
import com.krisstal.crybaby.ExampleMod;
import com.krisstal.crybaby.utils.styled.StyledFontRenderer;
import com.mojang.blaze3d.matrix.MatrixStack;

import java.awt.*;

import static com.krisstal.crybaby.ExampleMod.mc;

public class CheckBox extends Component {
    String symb;
    private final BooleanSetting booleanSetting;

    public CheckBox(Setting<Number> setting, Button parent, int shifting) {
        super(setting, parent, shifting);
        this.booleanSetting = (BooleanSetting) setting;
    }

    @Override
    public void draw(MatrixStack m, int mouseX, int mouseY) {
        int textShifting = parent.parent.height / 2 - mc.font.lineHeight + 4;

        if (booleanSetting.isEnabled()) {
            symb = "on";
        } else {
            symb = "off";
        }
        StyledFontRenderer.draws(m, ExampleMod.nebig, booleanSetting.getName() + ": " + symb, parent.parent.x + textShifting + 6, parent.parent.y + parent.shifting + shifting + textShifting + 6, Color.WHITE);
        super.draw(m, mouseX, mouseY);
    }

    @Override
    public void mouseClicked(int mx, int my, int mb) {
        if (isHovered(mx, my)) {
            booleanSetting.toggle();
        }
        super.mouseClicked(mx, my, mb);
    }
}
