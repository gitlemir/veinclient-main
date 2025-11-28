package com.krisstal.crybaby.ClickGui.components;

import com.krisstal.crybaby.ClickGui.Button;
;
import com.krisstal.crybaby.ClickGui.settings.ModeSetting;
import com.krisstal.crybaby.ClickGui.settings.Setting;
import com.krisstal.crybaby.ExampleMod;
import com.krisstal.crybaby.utils.styled.StyledFontRenderer;
import com.mojang.blaze3d.matrix.MatrixStack;

import java.awt.*;

import static com.krisstal.crybaby.Modules.Module.mc;

public class ModeBox extends Component {
    private final ModeSetting modeSetting;

    public ModeBox(Setting<Number> setting, Button parent, int shifting) {
        super(setting, parent, shifting);
        this.modeSetting = (ModeSetting) setting;
    }

    @Override
    public void draw(MatrixStack m, int mouseX, int mouseY) {
        int textShifting = ((parent.parent.height / 2) - mc.font.lineHeight / 2 + 4);
        StyledFontRenderer.draws(m, ExampleMod.nebig, modeSetting.getName() + ":" + modeSetting.getMode(), parent.parent.x + textShifting + 6, parent.parent.y + parent.shifting + shifting + textShifting + 6, Color.WHITE);
        super.draw(m, mouseX, mouseY);
    }

    @Override
    public void mouseClicked(int mouseX, int mouseY, int mouseButton) {
        if (isHovered(mouseX, mouseY)) {
            if (mouseButton == 0) {
                modeSetting.cycle();
            }
        }
        super.mouseClicked(mouseX, mouseY, mouseButton);
    }
}
