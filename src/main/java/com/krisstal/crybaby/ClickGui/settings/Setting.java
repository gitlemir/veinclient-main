package com.krisstal.crybaby.ClickGui.settings;

import java.util.function.Supplier;

public abstract class Setting<I extends Number> {
    public String name;
    public boolean isVisible = true;

    public Setting(String name) {this.name = name;}

    public Setting(String name, Integer defaultVal) {
    }


    public boolean isVisible() {return isVisible;}

    public String getName() {return name;}

    public ColorSetting setVisible(Supplier<Boolean> bool) {
        return null;
    }
}
