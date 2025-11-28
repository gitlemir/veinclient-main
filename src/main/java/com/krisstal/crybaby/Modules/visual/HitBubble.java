package com.krisstal.crybaby.Modules.visual;

import com.krisstal.crybaby.Modules.Category;
import com.krisstal.crybaby.Modules.Hud.Theme;
import com.krisstal.crybaby.Modules.Module;
import com.krisstal.crybaby.utils.MathUtils;
import com.krisstal.crybaby.utils.TimerUtil;
import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.platform.GlStateManager;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.vector.Quaternion;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.math.vector.Vector3f;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import org.lwjgl.opengl.GL11;

import java.util.concurrent.CopyOnWriteArrayList;

public class HitBubble extends Module {
    boolean rotationOwn = false;
    boolean rotationC = false;
    int duration = 1000;

    public HitBubble() {
        super("HitBubble", Category.Visual, 0);
    }

    private final CopyOnWriteArrayList<Bubble> bubbles = new CopyOnWriteArrayList<>();
    private final TimerUtil cooldown = new TimerUtil();
    private ResourceLocation bubbleTexture;

    @SubscribeEvent
    public void onAttack(AttackEntityEvent event) {
        if (cooldown.hasReached(15)) {
            cooldown.reset();
        } else {
            return;
        }

        if (mc.player != null && event.getPlayer() == mc.player) {
            Vector3d targetPos = new Vector3d(
                    event.getTarget().getX(),
                    event.getTarget().getY() + event.getTarget().getBbHeight() / 2.0,
                    event.getTarget().getZ()
            );

            bubbles.add(new Bubble(
                    targetPos,
                    (float) event.getTarget().getBbHeight(),
                    mc.gameRenderer.getMainCamera().rotation().copy(),
                    Theme.RectColor(0)
            ));
        }
    }

    @SubscribeEvent
    public void on3DRender(RenderWorldLastEvent event) {
        MatrixStack matrixStack = event.getMatrixStack();
        bubbles.removeIf(Bubble::needToRemove);

        for (Bubble bubbleObj : bubbles) {
            if (bubbleObj == null) continue;

            final Vector3d renderPos = mc.gameRenderer.getMainCamera().getPosition();
            final double x = bubbleObj.pos.x() - renderPos.x();
            final double y = bubbleObj.pos.y() - renderPos.y();
            final double z = bubbleObj.pos.z() - renderPos.z();

            matrixStack.pushPose();
            matrixStack.translate(x, y, z);

            // Билибординг - всегда смотрим на камеру
            matrixStack.mulPose(mc.gameRenderer.getMainCamera().rotation());

            if (rotationC) {
                matrixStack.mulPose(bubbleObj.quaternion);
            }

            // Анимация появления/исчезновения
            float lifeProgress = bubbleObj.getLifeProgers();
            float scale = 0.3f; // Увеличена начальная шкала
            float alpha;

            if (lifeProgress <= 0.3f) {
                // Появление
                scale = MathUtils.lerp(0.03f, 0.2f, lifeProgress / 0.3f);
                alpha = MathUtils.lerp(0.0f, 3.0f, lifeProgress / 0.3f);
            } else if (lifeProgress <= 0.7f) {
                // Стабильное состояние
                scale = 0.3f;
                alpha = 5.0f;
            } else {

                scale = MathUtils.lerp(0.2f, 0.02f, (lifeProgress - 0.7f) / 0.3f);
                alpha = MathUtils.lerp(1.0f, 0.0f, (lifeProgress - 0.7f) / 0.3f);
            }

            // Вращение
            if (rotationOwn) {
                matrixStack.mulPose(Vector3f.ZP.rotationDegrees(lifeProgress * 360 * 2));
            }

            matrixStack.scale(scale, scale, scale);

            // Настройки рендера для устранения черного фона
            GlStateManager._enableBlend();
            GlStateManager._blendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
            GlStateManager._disableDepthTest();
            GlStateManager._disableCull();

            // Привязка текстуры
            mc.getTextureManager().bind(getBubbleTexture());

            // Рендер квадрата
            BufferBuilder buffer = Tessellator.getInstance().getBuilder();
            buffer.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_TEX_COLOR);

            int color = Theme.RectColor(0);
            float red = ((color >> 16) & 0xFF) / 255.0f;
            float green = ((color >> 8) & 0xFF) / 255.0f;
            float blue = (color & 0xFF) / 255.0f;
            float size = 2.0f; // Увеличен размер пузырька
            // Усиление цвета для большей яркости
            red = Math.min(1.0f, red * 1.8f);
            green = Math.min(1.0f, green * 1.8f);
            blue = Math.min(1.0f, blue * 1.8f);
            // Установка цвета с альфа-каналом
            // Убедитесь, что порядок вызовов: vertex -> uv -> color
            buffer.vertex(matrixStack.last().pose(), -size, -size, 0)
                    .uv(0, 0) // Сначала текстурные координаты
                    .color(red, green, blue, alpha) // Затем цвет
                    .endVertex();

            buffer.vertex(matrixStack.last().pose(), -size, size, 0)
                    .uv(0, 1)
                    .color(red, green, blue, alpha)
                    .endVertex();

            buffer.vertex(matrixStack.last().pose(), size, size, 0)
                    .uv(1, 1)
                    .color(red, green, blue, alpha)
                    .endVertex();

            buffer.vertex(matrixStack.last().pose(), size, -size, 0)
                    .uv(1, 0)
                    .color(red, green, blue, alpha)
                    .endVertex();

            Tessellator.getInstance().end();

            // Восстановление состояний
            GlStateManager._enableDepthTest();
            GlStateManager._enableCull();
            GlStateManager._enableTexture();
            GlStateManager._disableBlend();

            matrixStack.popPose();
        }
    }

    private ResourceLocation getBubbleTexture() {
        if (bubbleTexture == null) {
            bubbleTexture = new ResourceLocation("images/bubbles1.png");
        }
        return bubbleTexture;
    }

    private float getMaxLifeTime() {
        return duration;
    }

    private class Bubble {
        final Vector3d pos;
        final float BbHeight;
        final int color;
        final long bornTime;
        final Quaternion quaternion;

        public Bubble(Vector3d pos, float BbHeight, Quaternion quaternion, int color) {
            this.pos = pos;
            this.BbHeight = BbHeight;
            this.quaternion = quaternion;
            this.color = color;
            this.bornTime = System.currentTimeMillis();
        }

        public float getLifeProgers() {
            return Math.min(1.0f, (System.currentTimeMillis() - bornTime) / getMaxLifeTime());
        }

        public boolean needToRemove() {
            return getLifeProgers() >= 1.0f;
        }
    }
}