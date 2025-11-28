package com.krisstal.crybaby.Modules.visual;

import com.krisstal.crybaby.ClickGui.settings.ModeSetting;
import com.krisstal.crybaby.Modules.Category;
import com.krisstal.crybaby.Modules.Hud.Theme;
import com.krisstal.crybaby.Modules.Module;
import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.vector.Quaternion;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import org.lwjgl.opengl.GL11;

public class ChinaHat extends Module {
    private final ModeSetting type = new ModeSetting("Tup", "Pruzraku", "Pruzraku");
    private final Minecraft mc = Minecraft.getInstance();
    private long lastTime = System.currentTimeMillis();

    // Текстура для призраков из TargetEsp
    private final ResourceLocation GHOST_TEXTURE = new ResourceLocation("images/glow.png");

    public ChinaHat() {
        super("ChinaHat", Category.Visual, 0);
        this.addSetting(type);
    }

    @SubscribeEvent
    public void onRender(RenderWorldLastEvent event) {
        if (mc.player == null || mc.level == null) return;

        PlayerEntity player = mc.player;

        if (type.isMode("ChinaHat")) {
            renderChinaHat(event, player);
        } else if (type.isMode("Pruzraku")) {
            renderGhosts(event, player);
        }
    }

    private void renderChinaHat(RenderWorldLastEvent event, PlayerEntity player) {
        // ... существующий код рендеринга шляпы без изменений ...
    }

    private void renderGhosts(RenderWorldLastEvent event, PlayerEntity player) {
        MatrixStack matrixStack = event.getMatrixStack();
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder buffer = tessellator.getBuilder();

        matrixStack.pushPose();
        Vector3d view = mc.gameRenderer.getMainCamera().getPosition();
        Vector3d interpolated = player.getPosition(event.getPartialTicks());

        float radius = 0.48f;
        float speed = 30f;
        float size = 0.35f;
        double distance = 30;
        int length = 25;
        int maxAlpha = 255;
        int alphaFactor = 14;
        float heightOffset = player.getEyeHeight() + 0.15f;

        if (player.isSwimming() || player.isFallFlying() || player.isVisuallySwimming()) {
            heightOffset = player.getEyeHeight() - 0.2f;
            radius = 0.6f;
        } else if (player.isCrouching()) {
            heightOffset = player.getEyeHeight() - 0.1f;
        }

        RenderSystem.pushMatrix();
        RenderSystem.disableLighting();
        RenderSystem.depthMask(false);
        RenderSystem.enableBlend();
        RenderSystem.shadeModel(GL11.GL_SMOOTH);
        RenderSystem.disableCull();
        RenderSystem.disableAlphaTest();
        RenderSystem.blendFuncSeparate(GL11.GL_SRC_ALPHA, GL11.GL_ONE, GL11.GL_ZERO, GL11.GL_ONE);

        // Позиционируем относительно головы игрока
        matrixStack.translate(
                interpolated.x +0.5- view.x,
                interpolated.y - view.y + heightOffset,
                interpolated.z -0.3- view.z
        );

        long time = System.currentTimeMillis() - lastTime;
        double delta = (time / 1400.0f) % 2.0f;
        double h = (delta < 1.0f) ? (delta * 0.06f - 0.03f) : ((2.0f - delta) * 0.06f - 0.03f);

        // Биндим текстуру призраков из TargetEsp
        mc.getTextureManager().bind(GHOST_TEXTURE);

        // Part 1 (дизайн из TargetEsp)
        for (int i = 0; i < length; i++) {
            Quaternion r = mc.gameRenderer.getMainCamera().rotation().copy();
            buffer.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_COLOR_TEX);

            double angle = 0.15f * (System.currentTimeMillis() - lastTime - (i * distance)) / speed;
            double s = Math.sin(angle) * radius;
            double c = Math.cos(angle) * radius;

            matrixStack.pushPose();
            matrixStack.translate(s, h, -c);
            matrixStack.translate(-size / 2f, -size / 2f, 0);
            matrixStack.mulPose(r);
            matrixStack.translate(size / 2f, size / 2f, 0);

            int alpha = Math.max(maxAlpha - (i * alphaFactor), 0);
            int color = applyAlpha(Theme.RectColor(0), alpha);
            float red = ((color >> 16) & 0xFF) / 255.0f;
            float green = ((color >> 8) & 0xFF) / 255.0f;
            float blue = (color & 0xFF) / 255.0f;
            float alphaF = ((color >> 24) & 0xFF) / 255.0f;

            // Рисуем квадрат с текстурой (как в TargetEsp)
            buffer.vertex(matrixStack.last().pose(), 0, (float) size, 0)
                    .color(red, green, blue, alphaF)
                    .uv(0, 0)
                    .endVertex();

            buffer.vertex(matrixStack.last().pose(), (float) size, (float) size, 0)
                    .color(red, green, blue, alphaF)
                    .uv(0, 1)
                    .endVertex();

            buffer.vertex(matrixStack.last().pose(), (float) size, 0, 0)
                    .color(red, green, blue, alphaF)
                    .uv(1, 1)
                    .endVertex();

            buffer.vertex(matrixStack.last().pose(), 0, 0, 0)
                    .color(red, green, blue, alphaF)
                    .uv(1, 0)
                    .endVertex();

            tessellator.end();

            // Возвращаем матрицу
            matrixStack.translate(-size / 2f, -size / 2f, 0);
            r.conj();
            matrixStack.mulPose(r);
            matrixStack.translate(size / 2f, size / 2f, 0);
            matrixStack.translate(-s, -h, c);
            matrixStack.popPose();
        }

        // Part 2 (дизайн из TargetEsp)
        for (int i = 0; i < length; i++) {
            Quaternion r = mc.gameRenderer.getMainCamera().rotation().copy();
            buffer.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_COLOR_TEX);

            double angle = 0.15f * (System.currentTimeMillis() - lastTime - (i * distance)) / speed;
            double s = Math.sin(angle) * radius;
            double c = Math.cos(angle) * radius;

            matrixStack.pushPose();
            matrixStack.translate(-s, -h, c);
            matrixStack.translate(-size / 2f, -size / 2f, 0);
            matrixStack.mulPose(r);
            matrixStack.translate(size / 2f, size / 2f, 0);

            int alpha = Math.max(maxAlpha - (i * alphaFactor), 0);
            int color = applyAlpha(Theme.RectColor(0), alpha);
            float red = ((color >> 16) & 0xFF) / 255.0f;
            float green = ((color >> 8) & 0xFF) / 255.0f;
            float blue = (color & 0xFF) / 255.0f;
            float alphaF = ((color >> 24) & 0xFF) / 255.0f;

            buffer.vertex(matrixStack.last().pose(), 0, (float) size, 0)
                    .color(red, green, blue, alphaF)
                    .uv(0, 0)
                    .endVertex();

            buffer.vertex(matrixStack.last().pose(), (float) size, (float) size, 0)
                    .color(red, green, blue, alphaF)
                    .uv(0, 1)
                    .endVertex();

            buffer.vertex(matrixStack.last().pose(), (float) size, 0, 0)
                    .color(red, green, blue, alphaF)
                    .uv(1, 1)
                    .endVertex();

            buffer.vertex(matrixStack.last().pose(), 0, 0, 0)
                    .color(red, green, blue, alphaF)
                    .uv(1, 0)
                    .endVertex();

            tessellator.end();

            // Возвращаем матрицу
            matrixStack.translate(-size / 2f, -size / 2f, 0);
            r.conj();
            matrixStack.mulPose(r);
            matrixStack.translate(size / 2f, size / 2f, 0);
            matrixStack.translate(s, h, -c);
            matrixStack.popPose();
        }


        RenderSystem.enableTexture();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableBlend();
        RenderSystem.enableCull();
        RenderSystem.enableAlphaTest();
        RenderSystem.depthMask(true);
        RenderSystem.popMatrix();
        matrixStack.popPose();
    }

    private int applyAlpha(int color, int alpha) {
        return (alpha << 24) | (color & 0x00FFFFFF);
    }
}