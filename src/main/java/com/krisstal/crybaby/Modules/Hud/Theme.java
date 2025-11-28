package com.krisstal.crybaby.Modules.Hud;

import com.krisstal.crybaby.ClickGui.settings.ModeSetting;
import com.krisstal.crybaby.Modules.Category;
import com.krisstal.crybaby.Modules.Module;
import com.krisstal.crybaby.utils.ColorUtil;

public class Theme extends Module {
    public Theme() {
        super("Theme", Category.Hud, 0);
        this.toggle();
        this.addSetting(THEME);
    }
    // Доступные темы (все объединены)
    private static final ModeSetting THEME = new ModeSetting("Thema", "Fuoletovuu",
            "Krasnuu", "zelenuu", "Sunuu", "Rozovuu", "Golubouu", "Jeltuu", "Lime");

    // Методы для получения цветов
    public static int MainColor(int index) {
        return getTemkaColors(index)[0];
    }

    public static int RectColor(int index) {
        return getTemkaColors(index)[2];
    }

    public static int Text(int index) {
        return getTemkaColors(index)[1];
    }

    private static int[] getTemkaColors(int index) {
        String theme = THEME.getMode();
        int text, rect, visik;

        switch (theme) {
            case "Fuoletovuu":
                text = ColorUtil.rgb(161, 115, 189);
                rect = ColorUtil.rgb(126, 94, 141);
                visik = ColorUtil.rgb(156, 102, 199);
                break;

            case "Krasnuu":
                text = ColorUtil.rgb(75, 0, 0);
                rect = ColorUtil.rgb(120, 0, 0);
                visik = ColorUtil.rgb(120, 0, 0);
                break;

            case "zelenuu":
                text = ColorUtil.rgb(34, 139, 34);
                rect = ColorUtil.rgb(144, 238, 144);
                visik = ColorUtil.rgb(0, 100, 0);
                break;

            case "Sunuu":
                text = ColorUtil.rgb(93, 133, 253);
                rect = ColorUtil.rgb(55, 55, 144);
                visik = ColorUtil.rgb(75, 75, 255);
                break;

            // Розовая тема
            case "Rozovuu":
                text = ColorUtil.rgb(255, 182, 193); // Светло-розовый
                rect = ColorUtil.rgb(255, 105, 180); // Ярко-розовый
                visik = ColorUtil.rgb(219, 112, 147); // Розовый (умеренный)
                break;

            // Голубая тема
            case "Golubouu":
                text = ColorUtil.rgb(173, 216, 230); // Светло-голубой
                rect = ColorUtil.rgb(70, 130, 180);   // Стальной синий
                visik = ColorUtil.rgb(100, 149, 237); // Голубой (корнишон)
                break;

            // Жёлтая тема
            case "Jeltuu":
                text = ColorUtil.rgb(255, 255, 0);   // Ярко-жёлтый
                rect = ColorUtil.rgb(255, 215, 0);   // Золотой
                visik = ColorUtil.rgb(218, 165, 32);  // Золотисто-коричневый
                break;

            // Смешанная зелёно-жёлтая тема
            case "Lime":
                text = ColorUtil.rgb(154, 205, 50);  // Жёлто-зелёный
                rect = ColorUtil.rgb(124, 252, 0);   // Лаймовый
                visik = ColorUtil.rgb(50, 205, 50);  // Лаймово-зелёный
                break;

            default:
                // Fallback to default
                text = ColorUtil.rgb(161, 115, 189);
                rect = ColorUtil.rgb(126, 94, 141);
                visik = ColorUtil.rgb(156, 102, 199);
        }

        return new int[]{visik, text, rect};
    }
}