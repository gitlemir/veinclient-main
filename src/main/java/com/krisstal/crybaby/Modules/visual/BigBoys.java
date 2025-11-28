package com.krisstal.crybaby.Modules.visual;

import com.krisstal.crybaby.Modules.Category;
import com.krisstal.crybaby.Modules.Module;
import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class BigBoys extends Module {
    public BigBoys() {
        super("BigBoys", Category.Visual, 0);
    }

    private static float scale_x = 1.5F;
    private static float scale_y = 1.5F;
    private static float scale_z = 0.5F;

    @SubscribeEvent
    public void onRenderPlayerPre(RenderPlayerEvent.Pre event) {
        MatrixStack matrixStack = event.getMatrixStack();
        matrixStack.pushPose();
        matrixStack.scale(scale_x, scale_y, scale_z);
        matrixStack.translate(0.0D, 0.0D, 0.0D);
    }

    @SubscribeEvent
    public void onRenderPlayerPost(RenderPlayerEvent.Post event) {
        event.getMatrixStack().popPose();
    }



}
