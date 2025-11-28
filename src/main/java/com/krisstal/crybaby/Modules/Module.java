package com.krisstal.crybaby.Modules;

import com.krisstal.crybaby.ClickGui.settings.Setting;
import net.minecraft.client.Minecraft;
import net.minecraftforge.common.MinecraftForge;

import java.util.ArrayList;
import java.util.List;

public abstract class Module {
    private String name;
    private int binding;
    public boolean enable;
    private final Category category;
    public static final Minecraft mc = Minecraft.getInstance();
    public List<Setting<Number>> settingList = new ArrayList<>();

    public void addSetting(Setting<Number> c) {
        settingList.add(c);
    }
    public Module(String name, Category category, int binding) {
        this.name = name;
        this.category = category;
        this.binding = binding;
    }

    public String getName() {
        return name;
    }

    public int getBinding() {
        return binding;
    }

    public void setBinding(int binding) {
        this.binding = binding;
    }

    public void setName(String name) {
        this.name = name;
    }

    public boolean isEnable() {
        return enable;
    }

    public void setEnable(boolean enable) {
        this.enable = enable;
        if (enable) {
            this.onEnable();
        } else {
            this.onDisable();
        }
    }

    public Category getCategory() {
        return category;
    }

    public void onEnable() {
        MinecraftForge.EVENT_BUS.register(this);
    }

    public void onDisable() {

        MinecraftForge.EVENT_BUS.unregister(this);
    }


    public void toggle() {
        setEnable(! enable);
    }


}