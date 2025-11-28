package com.krisstal.crybaby.Modules.player;

import com.krisstal.crybaby.ClickGui.settings.NumberSetting;
import com.krisstal.crybaby.Modules.Category;
import com.krisstal.crybaby.Modules.Module;
import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.IRenderTypeBuffer;
import net.minecraft.util.Hand;
import net.minecraft.util.HandSide;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class ViewModel extends Module {

    private final NumberSetting rightX = new NumberSetting("Right X", 5.0f, -5.0f, 10.0f, 0.05f);
    private final NumberSetting rightY = new NumberSetting("Right Y", 5.0f, -5.0f, 10.0f, 0.05f);
    private final NumberSetting rightZ = new NumberSetting("Right Z", 5.0f, -5.0f, 10.0f, 0.05f);

    private final NumberSetting leftX = new NumberSetting("Left X", 5.0f, -5.0f, 10.0f, 0.05f);
    private final NumberSetting leftY = new NumberSetting("Left Y", 5.0f, -5.0f, 10.0f, 0.05f);
    private final NumberSetting leftZ = new NumberSetting("Left Z", 5.0f, -5.0f, 10.0f, 0.05f);

    public ViewModel() {
        super("ViewModel", Category.Player, 0);
        addSetting(rightX);
        addSetting(rightY);
        addSetting(rightZ);
        addSetting(leftX);
        addSetting(leftY);
        addSetting(leftZ);
    }

    @SubscribeEvent
    public void onRenderHand(RenderHandEvent event) {
        if (!isEnable() || Minecraft.getInstance().player == null) return;

        MatrixStack matrix = event.getMatrixStack();
        Hand hand = event.getHand();
        HandSide mainHand = Minecraft.getInstance().player.getMainArm();

        boolean isMainHand = (hand == Hand.MAIN_HAND);
        boolean isRightHand = (mainHand == HandSide.RIGHT);

        // Определяем смещения для текущей руки
        float x, y, z;
        if (isMainHand) {
            x = (float) (isRightHand ? rightX.getValue() : leftX.getValue());
            y = (float) (isRightHand ? rightY.getValue() : leftY.getValue());
            z = (float) (isRightHand ? rightZ.getValue() : leftZ.getValue());
        } else {
            x = (float) (isRightHand ? leftX.getValue() : rightX.getValue());
            y = (float) (isRightHand ? leftY.getValue() : rightY.getValue());
            z = (float) (isRightHand ? leftZ.getValue() : rightZ.getValue());
        }

        // Применяем трансформации до рендера
        matrix.pushPose();
        matrix.translate(x, y, z);
    }

    @SubscribeEvent
    public void afterRenderHand(RenderHandEvent event) {
        if (isEnable()) {
            event.getMatrixStack().popPose();
        }
    }
}