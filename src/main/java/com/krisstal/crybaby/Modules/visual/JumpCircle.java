package com.krisstal.crybaby.Modules.visual;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import com.krisstal.crybaby.ClickGui.settings.ModeSetting;
import com.krisstal.crybaby.Modules.Category;
import com.krisstal.crybaby.Modules.Hud.Theme;
import com.krisstal.crybaby.Modules.Module;
import com.krisstal.crybaby.utils.MathUtils;
import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import org.apache.commons.lang3.time.StopWatch;
import org.lwjgl.opengl.GL11;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class JumpCircle extends Module {
    private final List<CircleEffect> jumpCircles = new ArrayList<>();
    private boolean wasOnGround = true; // Только для игрока
    private final Minecraft mc = Minecraft.getInstance();
    public final ModeSetting circleTextureSetting = new ModeSetting("Circle", "Circle1", "Circle1", "Circle2");

    private static final Map<String, ResourceLocation> CIRCLE_TEXTURE_MAP = new HashMap<>();
    static {
        CIRCLE_TEXTURE_MAP.put("Circle1", new ResourceLocation("images/circle1.png"));
        CIRCLE_TEXTURE_MAP.put("Circle2", new ResourceLocation("images/circle2.png"));
    }

    public JumpCircle() {
        super("JumpCircle", Category.Visual, 0);
        this.addSetting(circleTextureSetting);
    }

    @SubscribeEvent
    public void onRender(RenderWorldLastEvent event) {
        if (mc.level == null) return;
        renderJumpCircles(event.getMatrixStack(), mc.gameRenderer.getMainCamera().getPosition(), event.getPartialTicks());
    }

    @OnlyIn(Dist.CLIENT)
    private void renderJumpCircles(MatrixStack matrixStack, Vector3d projection, float partialTicks) {
        ResourceLocation circleTexture = CIRCLE_TEXTURE_MAP.getOrDefault(
                circleTextureSetting.getValString(),
                CIRCLE_TEXTURE_MAP.get("Circle1")
        );

        RenderSystem.pushMatrix();
        RenderSystem.multMatrix(matrixStack.last().pose());
        RenderSystem.translated(-projection.x(), -projection.y(), -projection.z());

        RenderSystem.enableBlend();
        RenderSystem.disableCull();
        RenderSystem.enableTexture();
        RenderSystem.blendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        RenderSystem.depthMask(false);

        mc.getTextureManager().bind(circleTexture);

        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder buffer = tessellator.getBuilder();
        buffer.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_TEX_COLOR);

        for (CircleEffect circle : jumpCircles) {
            float progress = (float) circle.timer.getTime() / circle.duration;
            if (progress > 1.0f) continue;

            float size = circle.startSize + (circle.maxSize - circle.startSize) * progress;
            float alpha = circle.startAlpha * (1.0f - progress);
            int themeColor = Theme.RectColor(0);
            float r = ((themeColor >> 16) & 0xFF) / 255.0f;
            float g = ((themeColor >> 8) & 0xFF) / 255.0f;
            float b = (themeColor & 0xFF) / 255.0f;

            Vector3d pos = circle.position;
            double minX = pos.x - size;
            double maxX = pos.x + size;
            double minZ = pos.z - size;
            double maxZ = pos.z + size;
            double y = pos.y;

            buffer.vertex(minX, y, minZ).uv(0, 0).color(r, g, b, alpha).endVertex();
            buffer.vertex(minX, y, maxZ).uv(0, 1).color(r, g, b, alpha).endVertex();
            buffer.vertex(maxX, y, maxZ).uv(1, 1).color(r, g, b, alpha).endVertex();
            buffer.vertex(maxX, y, minZ).uv(1, 0).color(r, g, b, alpha).endVertex();
        }

        tessellator.end();

        RenderSystem.depthMask(true);
        RenderSystem.enableCull();
        RenderSystem.disableBlend();
        RenderSystem.popMatrix();
    }

    @SubscribeEvent
    public void onTick(TickEvent.ClientTickEvent event) {
        if (mc.level == null || mc.player == null) return;

        // Только для игрока
        boolean isOnGround = mc.player.isOnGround();

        // Обнаружение прыжка
        if (wasOnGround && !isOnGround) {
            Vector3d pos = new Vector3d(
                    MathUtils.interpolate(mc.player.xo, mc.player.getX(), mc.getFrameTime()),
                    mc.player.getY() - 0.3125,
                    MathUtils.interpolate(mc.player.zo, mc.player.getZ(), mc.getFrameTime())
            );
            jumpCircles.add(new CircleEffect(pos));
        }
        wasOnGround = isOnGround;

        // Удаление старых кругов
        jumpCircles.removeIf(circle -> circle.timer.getTime() > circle.duration);
    }

    @Override
    public void onDisable() {
        super.onDisable();
        jumpCircles.clear();
        wasOnGround = true;
    }

    private static class CircleEffect {
        private final Vector3d position;
        private final StopWatch timer = StopWatch.createStarted();
        private final float startSize = 0.1f;
        private final float maxSize = 1.5f;
        private final float startAlpha = 0.7f;
        private final long duration = 1000;

        public CircleEffect(Vector3d position) {
            this.position = position;
        }
    }
}