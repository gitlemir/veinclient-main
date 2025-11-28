package com.krisstal.crybaby.ClickGui.components;


import com.krisstal.crybaby.ClickGui.Button;
import com.krisstal.crybaby.ClickGui.settings.NumberSetting;
import com.krisstal.crybaby.ClickGui.settings.Setting;
import com.krisstal.crybaby.ExampleMod;
import com.krisstal.crybaby.utils.render.DrawHelper;
import com.krisstal.crybaby.utils.styled.StyledFontRenderer;
import com.mojang.blaze3d.matrix.MatrixStack;


import java.awt.*;
import java.math.BigDecimal;
import java.math.RoundingMode;

import static com.krisstal.crybaby.Modules.Module.mc;


public class SimpleSlider extends Component {
    public boolean sliding;
    public NumberSetting numberSetting = (NumberSetting) setting;

    public SimpleSlider(Setting<Number> setting, Button parent, int shifting, double defaultvalue) {
        super(setting, parent, shifting);
        this.numberSetting = (NumberSetting) setting;
        numberSetting.setValDouble(defaultvalue);
    }

    @Override
    public void draw(MatrixStack m, int mouseX, int mouseY) {
        double min = numberSetting.getMin();
        double max = numberSetting.getMax();
        double value = numberSetting.getValue();
        double percent = (value - min) / (max - min);
        int sliderWidth = (int) (percent * (parent.parent.width - 10));

        // Draw background track (thin line)
        DrawHelper.ClientGlowTheme(
                parent.parent.x + 5,
                parent.parent.y + parent.shifting + shifting + 12,
                parent.parent.width - 10,
                2,
                new Color(0x373737)
        );

        // Draw filled track (progress portion)
        DrawHelper.ClientGlowTheme(
                parent.parent.x + 5,
                parent.parent.y + parent.shifting + shifting + 12,
                sliderWidth,
                2,
                new Color(0x7B7B7B)
        );

        // Draw thumb (slider handle)
        DrawHelper.ClientGlowTheme(
                parent.parent.x + 5 + sliderWidth - 2,
                parent.parent.y + parent.shifting + shifting + 10,
                4,
                5,
                new Color(0x999999)
        );

        // Draw setting name and value
        String text = numberSetting.getName() + ": " + String.format("%.2f", value);
        StyledFontRenderer.draws(
                m,
                ExampleMod.small,
                text,
                parent.parent.x + 6,
                parent.parent.y + parent.shifting + shifting + 4,
                Color.WHITE
        );
    }

    @Override
    public void mouseClicked(int mouseX, int mouseY, int button) {
        if (isHovered(mouseX, mouseY) && button == 0) {
            sliding = true;
            updateSlider(mouseX);
        }
        super.mouseClicked(mouseX, mouseY, button);
    }



    @Override
    public void mouseReleased(double mouseX, double mouseY, int button) {
        sliding = false;
        super.mouseReleased(mouseX, mouseY, button);
    }

    private void updateSlider(int mouseX) {
        double min = numberSetting.getMin();
        double max = numberSetting.getMax();
        double diff = Math.min(parent.parent.width - 10, Math.max(0, mouseX - (parent.parent.x + 5)));
        double value = min + (diff / (parent.parent.width - 10)) * (max - min);
        numberSetting.setValDouble(roundToPlace(value, 2));
    }

    @Override
    public boolean isHovered(double mouseX, double mouseY) {
        int componentY = parent.parent.y + parent.shifting + shifting;
        return mouseX > parent.parent.x &&
                mouseX < parent.parent.x + parent.parent.width &&
                mouseY > componentY &&
                mouseY < componentY + parent.parent.height;
    }

    private static double roundToPlace(double value, int places) {
        if (places < 0) throw new IllegalArgumentException();
        BigDecimal bd = new BigDecimal(value);
        bd = bd.setScale(places, RoundingMode.HALF_UP);
        return bd.doubleValue();
    }
}