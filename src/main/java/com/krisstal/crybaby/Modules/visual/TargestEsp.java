package com.krisstal.crybaby.Modules.visual;

import com.krisstal.crybaby.ClickGui.settings.ModeSetting;
import com.krisstal.crybaby.Modules.Category;
import com.krisstal.crybaby.Modules.Hud.Theme;
import com.krisstal.crybaby.Modules.Module;
import com.krisstal.crybaby.utils.MathUtils;
import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.EntityRayTraceResult;
import net.minecraft.util.math.vector.Quaternion;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.math.vector.Vector3f;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import org.lwjgl.opengl.GL11;

public class TargestEsp extends Module {
    private final ResourceLocation GHOST_TEXTURE = new ResourceLocation("images/glow.png");
    private final Minecraft mc = Minecraft.getInstance();

    // Настройки для типа "Призраки"
   int speedrotation =  5;
   int glowing =  1;
   int distance1 = (int) 0.55;
   int dlina =  1;

    // Основные переменные
    private LivingEntity target;
    private float rotationAngle = 0.0f;
    private float rotationSpeed = 0.5f;
    private long lastTime = System.currentTimeMillis();

    public TargestEsp() {
        super("TargestEsp", Category.Visual, 0);
        addSetting(tip);
    }

    public ModeSetting tip = new ModeSetting("Tup", "Pruzraku","Nursulltan", "Pruzraku");

    @SubscribeEvent
    public void onTick(TickEvent tickEvent) {
        if (mc.player != null && mc.level != null) {
            try {
                if (mc.hitResult instanceof EntityRayTraceResult) {
                    Entity entity = ((EntityRayTraceResult) mc.hitResult).getEntity();
                    if (entity instanceof LivingEntity) {
                        target = (LivingEntity) entity;
                    }
                }
            } catch (Exception ignored) {
            }
        }
    }

    @SubscribeEvent
    public void onRender3D(RenderWorldLastEvent event) {
        if (target == null || !tip.isMode("Pruzraku")) {
            renderDefaultTargetEsp(event);
            return;
        }

        if (target.isInvisible() || !mc.player.canSee(target) ||
                mc.player.distanceTo(target) > 10 || target.getHealth() <= 0 || target.isDeadOrDying()) {
            return;
        }

        MatrixStack matrixStack = event.getMatrixStack();
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder buffer = tessellator.getBuilder();

        matrixStack.pushPose();
        Vector3d view = mc.gameRenderer.getMainCamera().getPosition();

        double x = MathUtils.interpolate(target.xOld, target.getX(), event.getPartialTicks());
        double y = MathUtils.interpolate(target.yOld, target.getY(), event.getPartialTicks());
        double z = MathUtils.interpolate(target.zOld, target.getZ(), event.getPartialTicks());
        Vector3d interpolated = new Vector3d(x, y, z);

        // Настройки эффекта
        float spid = 45f;
        float glow = 10f;
        float dist = 0.55f;
        float dlin =  35f;
        double radius = dist;
        double speed = spid;
        double size = 0.55f;
        double distance = dlin;
        double length = glow;
        double alphaFactor = 20;
        int maxAlpha = 255;

        // Начало рендеринга
        RenderSystem.pushMatrix();
        RenderSystem.disableLighting();
        RenderSystem.depthMask(false);
        RenderSystem.enableBlend();
        RenderSystem.shadeModel(7425);
        RenderSystem.disableCull();
        RenderSystem.disableAlphaTest();
        RenderSystem.blendFuncSeparate(770, 1, 0, 1);

        matrixStack.translate(
                interpolated.x +0.3f- view.x,
                interpolated.y + 1.3f - view.y,
                interpolated.z - view.z
        );

        mc.getTextureManager().bind(GHOST_TEXTURE);

        // 1 часть эффекта
        for (int i = 0; i < length; i++) {
            Quaternion r = mc.gameRenderer.getMainCamera().rotation().copy();
            buffer.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_COLOR_TEX);

            double angle = 0.15f * (System.currentTimeMillis() - lastTime - (i * distance)) / speed;
            double s = Math.sin(angle) * radius;
            double c = Math.cos(angle) * radius;

            matrixStack.translate(s, c, -c);
            matrixStack.translate(-size / 2f, -size / 2f, 0);
            matrixStack.mulPose(r);
            matrixStack.translate(size / 2f, size / 2f, 0);

            int color = Theme.RectColor(0); // Белый цвет по умолчанию
            int alpha = (int) Math.min(maxAlpha - (i * alphaFactor), maxAlpha);
            int rgbaColor = applyAlpha(color, alpha);

            // Преобразуем int в компоненты RGBA
            float red = ((rgbaColor >> 16) & 0xFF) / 255.0f;
            float green = ((rgbaColor >> 8) & 0xFF) / 255.0f;
            float blue = (rgbaColor & 0xFF) / 255.0f;
            float alphaF = ((rgbaColor >> 24) & 0xFF) / 255.0f;

            buffer.vertex(matrixStack.last().pose(), 0, (float) -size, 0)
                    .color(red, green, blue, alphaF)
                    .uv(0, 0)
                    .endVertex();

            buffer.vertex(matrixStack.last().pose(), (float) -size, (float) -size, 0)
                    .color(red, green, blue, alphaF)
                    .uv(0, 1)
                    .endVertex();

            buffer.vertex(matrixStack.last().pose(), (float) -size, 0, 0)
                    .color(red, green, blue, alphaF)
                    .uv(1, 1)
                    .endVertex();

            buffer.vertex(matrixStack.last().pose(), 0, 0, 0)
                    .color(red, green, blue, alphaF)
                    .uv(1, 0)
                    .endVertex();

            tessellator.end();

            // Возврат матрицы
            matrixStack.translate(-size / 2f, -size / 2f, 0);
            r.conj();
            matrixStack.mulPose(r);
            matrixStack.translate(size / 2f, size / 2f, 0);
            matrixStack.translate(-s, -c, c);
        }

        // 2 часть эффекта
        for (int i = 0; i < length; i++) {
            Quaternion r = mc.gameRenderer.getMainCamera().rotation().copy();
            buffer.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_COLOR_TEX);

            double angle = 0.15f * (System.currentTimeMillis() - lastTime - (i * distance)) / speed;
            double s = Math.sin(angle) * radius;
            double c = Math.cos(angle) * radius;

            matrixStack.translate(-s, s, -c);
            matrixStack.translate(-size / 2f, -size / 2f, 0);
            matrixStack.mulPose(r);
            matrixStack.translate(size / 2f, size / 2f, 0);

            int color = Theme.RectColor(0); // Белый цвет по умолчанию
            int alpha = (int) Math.min(maxAlpha - (i * alphaFactor), maxAlpha);
            int rgbaColor = applyAlpha(color, alpha);

            // Преобразуем int в компоненты RGBA
            float red = ((rgbaColor >> 16) & 0xFF) / 255.0f;
            float green = ((rgbaColor >> 8) & 0xFF) / 255.0f;
            float blue = (rgbaColor & 0xFF) / 255.0f;
            float alphaF = ((rgbaColor >> 24) & 0xFF) / 255.0f;

            buffer.vertex(matrixStack.last().pose(), 0, (float) -size, 0)
                    .color(red, green, blue, alphaF)
                    .uv(0, 0)
                    .endVertex();

            buffer.vertex(matrixStack.last().pose(), (float) -size, (float) -size, 0)
                    .color(red, green, blue, alphaF)
                    .uv(0, 1)
                    .endVertex();

            buffer.vertex(matrixStack.last().pose(), (float) -size, 0, 0)
                    .color(red, green, blue, alphaF)
                    .uv(1, 1)
                    .endVertex();

            buffer.vertex(matrixStack.last().pose(), 0, 0, 0)
                    .color(red, green, blue, alphaF)
                    .uv(1, 0)
                    .endVertex();

            tessellator.end();

            // Возврат матрицы
            matrixStack.translate(-size / 2f, -size / 2f, 0);
            r.conj();
            matrixStack.mulPose(r);
            matrixStack.translate(size / 2f, size / 2f, 0);
            matrixStack.translate(s, -s, c);
        }

        // 3 часть эффекта
        for (int i = 0; i < length; i++) {
            Quaternion r = mc.gameRenderer.getMainCamera().rotation().copy();
            buffer.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_COLOR_TEX);

            double angle = 0.15f * (System.currentTimeMillis() - lastTime - (i * distance)) / speed;
            double s = Math.sin(angle) * radius;
            double c = Math.cos(angle) * radius;

            matrixStack.translate(-s, -s, c);
            matrixStack.translate(-size / 2f, -size / 2f, 0);
            matrixStack.mulPose(r);
            matrixStack.translate(size / 2f, size / 2f, 0);

            int color = Theme.RectColor(0); // Белый цвет по умолчанию
            int alpha = (int) Math.min(maxAlpha - (i * alphaFactor), maxAlpha);
            int rgbaColor = applyAlpha(color, alpha);

            // Преобразуем int в компоненты RGBA
            float red = ((rgbaColor >> 16) & 0xFF) / 255.0f;
            float green = ((rgbaColor >> 8) & 0xFF) / 255.0f;
            float blue = (rgbaColor & 0xFF) / 255.0f;
            float alphaF = ((rgbaColor >> 24) & 0xFF) / 255.0f;

            buffer.vertex(matrixStack.last().pose(), 0, (float) -size, 0)
                    .color(red, green, blue, alphaF)
                    .uv(0, 0)
                    .endVertex();

            buffer.vertex(matrixStack.last().pose(), (float) -size, (float) -size, 0)
                    .color(red, green, blue, alphaF)
                    .uv(0, 1)
                    .endVertex();

            buffer.vertex(matrixStack.last().pose(), (float) -size, 0, 0)
                    .color(red, green, blue, alphaF)
                    .uv(1, 1)
                    .endVertex();

            buffer.vertex(matrixStack.last().pose(), 0, 0, 0)
                    .color(red, green, blue, alphaF)
                    .uv(1, 0)
                    .endVertex();

            tessellator.end();

            // Возврат матрицы
            matrixStack.translate(-size / 2f, -size / 2f, 0);
            r.conj();
            matrixStack.mulPose(r);
            matrixStack.translate(size / 2f, size / 2f, 0);
            matrixStack.translate(s, s, -c);
        }

        // Восстановление состояния рендерера
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableBlend();
        RenderSystem.enableCull();
        RenderSystem.enableAlphaTest();
        RenderSystem.depthMask(true);
        RenderSystem.popMatrix();
        matrixStack.popPose();
    }

    private void renderDefaultTargetEsp(RenderWorldLastEvent event) {
        if (target == null ||
                target.isInvisible() ||
                !mc.player.canSee(target) ||
                mc.player.distanceTo(target) > 10 ||
                target.getHealth() <= 0 ||
                target.isDeadOrDying()) {
            return;
        }

        MatrixStack matrixStack = event.getMatrixStack();
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder bufferBuilder = tessellator.getBuilder();

        matrixStack.pushPose();
        Vector3d vector3d = mc.gameRenderer.getMainCamera().getPosition();

        matrixStack.translate(
                target.xOld + (target.getX() - target.xOld) * event.getPartialTicks() - vector3d.x,
                (target.yOld + (target.getY() - target.yOld) * event.getPartialTicks() - vector3d.y + target.getBbHeight() - 0.9f),
                target.zOld + (target.getZ() - target.zOld) * event.getPartialTicks() - vector3d.z
        );

        matrixStack.mulPose(mc.gameRenderer.getMainCamera().rotation());
        matrixStack.scale(-0.10f, -0.10f, -0.10f);

        RenderSystem.disableDepthTest();
        RenderSystem.enableBlend();
        RenderSystem.blendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE);
        RenderSystem.color4f(1.0F, 1.0F, 1.0F, 1.0F);

        if (tip.isMode("Nursulltan")) {
            mc.getTextureManager().bind(new ResourceLocation("images/target.png"));
        }

        updateRotation();
        int color = Theme.RectColor(0); // Белый цвет по умолчанию
        float red = ((color >> 16) & 0xFF) / 255.0f;
        float green = ((color >> 8) & 0xFF) / 255.0f;
        float blue = (color & 0xFF) / 255.0f;
        float alphaF = ((color >> 24) & 0xFF) / 255.0f;

        matrixStack.mulPose(Vector3f.ZP.rotationDegrees(rotationAngle));

        bufferBuilder.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_COLOR_TEX);
        bufferBuilder.vertex(matrixStack.last().pose(), 5, 5, 0)
                .color(red, green, blue, alphaF)
                .uv(0, 0)
                .endVertex();

        bufferBuilder.vertex(matrixStack.last().pose(), 5, -5, 0)
                .color(red, green, blue, alphaF)
                .uv(0, 1)
                .endVertex();

        bufferBuilder.vertex(matrixStack.last().pose(), -5, -5, 0)
                .color(red, green, blue, alphaF)
                .uv(1, 1)
                .endVertex();

        bufferBuilder.vertex(matrixStack.last().pose(), -5, 5, 0)
                .color(red, green, blue, alphaF)
                .uv(1, 0)
                .endVertex();

        tessellator.end();

        RenderSystem.enableDepthTest();
        RenderSystem.disableBlend();
        matrixStack.popPose();
    }

    public void updateRotation() {
        rotationAngle += rotationSpeed;
        rotationAngle = (rotationAngle + 360) % 360;
    }

    private int applyAlpha(int color, int alpha) {
        return (alpha << 24) | (color & 0x00FFFFFF);
    }
}