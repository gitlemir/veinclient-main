package com.krisstal.crybaby.Modules.player;

import com.krisstal.crybaby.ClickGui.settings.ModeSetting;
import com.krisstal.crybaby.Modules.Category;
import com.krisstal.crybaby.Modules.Module;

import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class WorldTweaks extends Module {

    private final ModeSetting timeMode = new ModeSetting("Time", "Day", "Day", "Night");
    private long lastAppliedTime = -1;

    public WorldTweaks() {
        super("WorldTweaks", Category.Player, 0);
        this.addSetting(timeMode);
    }

    @Override
    public void onEnable() {
        super.onEnable();
        lastAppliedTime = -1; // Сброс при включении
        applyTime();
    }

    @Override
    public void onDisable() {
        super.onDisable();
        // Восстановление нормального хода времени
        if (mc.level != null) {
            mc.level.setDayTime(mc.level.getDayTime());
        }
    }

    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.player == mc.player && isEnable()) {
            applyTime();
        }
    }

    private void applyTime() {
        if (mc.level == null) return;

        long currentTime = mc.level.getDayTime();
        long targetTime = getTargetTime();


        if (lastAppliedTime != targetTime || currentTime != targetTime) {
            mc.level.setDayTime(targetTime);
            lastAppliedTime = targetTime;
        }
    }

    private long getTargetTime() {
        switch (timeMode.getMode()) {
            case "Day": return 1000;   // 7:00 AM
            case "Night": return 13000; // 1:00 AM
            default: return 6000;       // Fallback (полдень)
        }
    }
}