package com.krisstal.crybaby.Modules.visual;

import com.krisstal.crybaby.Modules.Category;
import com.krisstal.crybaby.Modules.Hud.Theme;
import com.krisstal.crybaby.Modules.Module;
import com.krisstal.crybaby.utils.ColorUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.util.math.MathHelper;
import net.minecraftforge.client.event.EntityViewRenderEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class GradientFog extends Module {
    private final Minecraft mc = Minecraft.getInstance();

    public GradientFog() {
        super("GradientFog", Category.Visual, 0);
    }

    @SubscribeEvent
    public void onFogColors(EntityViewRenderEvent.FogColors event) {
        if (mc.level == null || mc.player == null) return;

        // Получаем цвета из темы (предполагается, что Theme класс существует)
        int rectColor = Theme.RectColor(0);
        int mainColor = Theme.MainColor(0);

        // Вычисляем высоту игрока относительно мировых координат
        float playerHeight = (float) mc.player.getY();
        // Нормализуем высоту в диапазоне [0, 1] (0 = нижняя точка, 1 = верхняя)
        float heightFactor = MathHelper.clamp(playerHeight / 256.0f, 0.0f, 1.0f);

        int blendedColor = ColorUtil.interpolateColor(rectColor, mainColor, heightFactor);

        // Конвертируем цвет в компоненты [0-1]
        float red = (float) (blendedColor >> 16 & 255) / 255.0f;
        float green = (float) (blendedColor >> 8 & 255) / 255.0f;
        float blue = (float) (blendedColor & 255) / 255.0f;

        // Устанавливаем цвет тумана
        event.setRed(red);
        event.setGreen(green);
        event.setBlue(blue);
    }
}