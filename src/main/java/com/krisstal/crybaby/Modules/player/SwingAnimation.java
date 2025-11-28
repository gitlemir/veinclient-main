package com.krisstal.crybaby.Modules.player;

import com.krisstal.crybaby.ClickGui.settings.ModeSetting;
import com.krisstal.crybaby.ClickGui.settings.NumberSetting;
import com.krisstal.crybaby.Modules.Category;
import com.krisstal.crybaby.Modules.Module;
import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.IRenderTypeBuffer;
import net.minecraft.client.renderer.ItemRenderer;
import net.minecraft.client.renderer.model.ItemCameraTransforms;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;
import net.minecraft.util.HandSide;
import net.minecraft.util.math.vector.Vector3f;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class SwingAnimation extends Module {

    private final ModeSetting animationMode = new ModeSetting("Mode", "Style1",
            "Style1", "Style2", "Style3", "Style4", "Style5", "Style6");

    private final NumberSetting swingPower = new NumberSetting("Power", 10.0f, 1.0f, 10.0f, 0.05f);
    private final NumberSetting swingSpeed = new NumberSetting("Speed", 10.0f, 3.0f, 10.0f, 1.0f);
    private final NumberSetting scale = new NumberSetting("Scale", 1.5f, 0.5f, 1.5f, 0.05f);

    private float spinAngle = 0.0f;
    private long lastUpdateTime = 0;

    public SwingAnimation() {
        super("SwingAnimation", Category.Player, 0);
        addSetting(animationMode);
        addSetting(swingPower);
        addSetting(swingSpeed);
        addSetting(scale);
    }

    @SubscribeEvent(priority = EventPriority.NORMAL)
    public void onRenderHand(RenderHandEvent event) {
        if (!isEnable() || event.getHand() != Hand.MAIN_HAND) return;
        event.setCanceled(true);
        renderCustomHand(event);
    }

    private void renderCustomHand(RenderHandEvent event) {
        Minecraft mc = Minecraft.getInstance();
        PlayerEntity player = mc.player;
        if (player == null) return;

        MatrixStack stack = event.getMatrixStack();
        IRenderTypeBuffer buffer = mc.renderBuffers().bufferSource();
        ItemRenderer itemRenderer = mc.getItemRenderer();
        ItemStack itemStack = event.getItemStack();
        int light = event.getLight();

        stack.pushPose();
        try {
            // Base positioning adjustments
            HandSide mainHand = player.getMainArm();
            boolean rightHand = mainHand == HandSide.RIGHT;
            float sideFactor = rightHand ? 1.0F : -1.0F;

            // Reset default transformations
            stack.translate(sideFactor * 0.56F, -0.52F, -0.72F);

            // Apply custom animation
            animationProcess(stack, itemStack, event.getSwingProgress());

            // Render item with proper transform type
            itemRenderer.renderStatic(
                    itemStack,
                    rightHand ? ItemCameraTransforms.TransformType.FIRST_PERSON_RIGHT_HAND :
                            ItemCameraTransforms.TransformType.FIRST_PERSON_LEFT_HAND,
                    light,
                    OverlayTexture.NO_OVERLAY,
                    stack,
                    buffer
            );
        } catch (Exception e) {
            System.err.println("SwingAnimation error: " + e.getMessage());
            e.printStackTrace();
        } finally {
            stack.popPose();
        }
    }

    private void animationProcess(MatrixStack stack, ItemStack itemStack, float swingProgress) {
        final float anim = (float) Math.sin(swingProgress * Math.PI);
        final float power = (float) swingPower.getValue();
        final float speed = (float) swingSpeed.getValue();
        final float scaleVal = (float) scale.getValue();

        // Reset time for Style6 when switching modes
        if (animationMode.getIndex() != 5) {
            lastUpdateTime = 0;
        }

        switch (animationMode.getIndex()) {
            case 0: // Style1
                stack.scale(scaleVal, scaleVal, scaleVal);
                stack.translate(0.05, 0.10, -0.15);
                stack.mulPose(Vector3f.YP.rotationDegrees(45f));
                stack.mulPose(Vector3f.ZP.rotationDegrees(-30f));
                stack.mulPose(Vector3f.XP.rotationDegrees(-60f - (power * 8f) * anim));
                break;

            case 1: // Style2
                stack.scale(scaleVal, scaleVal, scaleVal);
                stack.mulPose(Vector3f.YP.rotationDegrees(10f * anim));
                stack.mulPose(Vector3f.XP.rotationDegrees(-(power * 8f) * anim));
                break;

            case 2: // Style3
                stack.scale(scaleVal, scaleVal, scaleVal);
                stack.translate(0.10, 0, -0.25);
                stack.mulPose(Vector3f.YP.rotationDegrees(60f));
                stack.mulPose(Vector3f.ZP.rotationDegrees(-20f));
                stack.mulPose(Vector3f.XP.rotationDegrees(-70f - (power * 8f) * anim));
                break;

            case 3: // Style4
                stack.scale(scaleVal, scaleVal, scaleVal);
                stack.translate(0.10, 0.05, -0.25);
                stack.mulPose(Vector3f.YP.rotationDegrees(50f));
                stack.mulPose(Vector3f.ZP.rotationDegrees(-40f));
                stack.mulPose(Vector3f.XP.rotationDegrees(-80f));
                stack.mulPose(Vector3f.ZP.rotationDegrees(300f - (power * 8f) * anim));
                break;

            case 4: // Style5
                stack.scale(scaleVal, scaleVal, scaleVal);
                stack.translate(0.1 * anim, 0, -0.2);
                stack.mulPose(Vector3f.YP.rotationDegrees(60f * anim));
                stack.mulPose(Vector3f.XP.rotationDegrees(-100f * anim));
                break;

            case 5: // Style6
                stack.scale(scaleVal, scaleVal, scaleVal);
                final long currentTime = System.currentTimeMillis();
                if (lastUpdateTime == 0) lastUpdateTime = currentTime;
                final float delta = (currentTime - lastUpdateTime) / 1000f;
                lastUpdateTime = currentTime;

                spinAngle += (speed * 75f) * delta;
                spinAngle %= 360.0f;
                stack.mulPose(Vector3f.XP.rotationDegrees(-spinAngle));
                break;
        }
    }
}