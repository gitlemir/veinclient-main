package com.krisstal.crybaby.ClickGui.settings;

import java.awt.Color;
import java.util.function.Supplier;

public class ColorSetting extends Setting<Integer> {
    private int color;

    public ColorSetting(String name, int defaultColor) {
        super(name);
        this.color = defaultColor;
    }

    public int getColor() {
        return color;
    }

    public Color getColorObject() {
        return new Color(color);
    }

    public void setColor(int color) {
        this.color = color;
    }

    public void setColor(Color color) {
        this.color = color.getRGB();
    }

    public ColorSetting setVisible(Supplier<Boolean> bool) {
        this.isVisible = bool.get();
        return this;
    }
}