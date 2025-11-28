package com.krisstal.crybaby.Modules.visual;

import com.krisstal.crybaby.ClickGui.settings.ModeSetting;
import com.krisstal.crybaby.Modules.Category;
import com.krisstal.crybaby.Modules.Hud.Theme;
import com.krisstal.crybaby.Modules.Module;
import com.krisstal.crybaby.utils.ColorUtil;
import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.vector.Matrix4f;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import org.lwjgl.opengl.GL11;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class HitParticles extends Module {
    private final Minecraft mc = Minecraft.getInstance();
    private final List<HitParticle> particles = new ArrayList<>();
    private final Random random = new Random();
    private final ModeSetting fallModeSetting = new ModeSetting("Fall Mode", "Def", "Def", "New");
    private final ModeSetting particleType = new ModeSetting("Type", "<3", "<3", "Snejunku", "Snejunku2", "Star");

    public HitParticles() {
        super("Hit Particles", Category.Visual, 0);
        addSetting(fallModeSetting);
        addSetting(particleType);
    }

    @SubscribeEvent
    public void onAttack(AttackEntityEvent event) {
        if (mc.player == null || mc.level == null) return;
        if (!(event.getTarget() instanceof LivingEntity)) return;

        LivingEntity target = (LivingEntity) event.getTarget();
        Vector3d pos = target.getBoundingBox().getCenter();
        String currentFallMode = fallModeSetting.getMode();

        // Создаем 10 частиц
        for (int i = 0; i < 10; i++) {
            double offsetX = (random.nextDouble() - 0.5) * 1.0;
            double offsetZ = (random.nextDouble() - 0.5) * 1.0;

            double motionX = (random.nextDouble() - 0.5) * 0.01; // Очень медленная горизонтальная скорость
            double motionY;
            double motionZ = (random.nextDouble() - 0.5) * 0.01; // Очень медленная горизонтальная скорость

            double spawnY;

            // Особое поведение для нового режима падения
            if ("New".equals(currentFallMode)) {
                // Спавн в нижней части хитбокса (у ног)
                spawnY = pos.y - target.getBbHeight() / 2 + 0.1;
                // Очень медленный толчок вверх
                motionY = 0.03 + random.nextDouble() * 0.02; // Значительно снижена скорость
            } else {
                // Стандартное поведение (Def)
                spawnY = pos.y;
                // Очень медленное движение вверх/вниз
                motionY = (random.nextDouble() - 0.5) * 0.002; // Значительно снижена скорость
            }

            particles.add(new HitParticle(
                    pos.x + offsetX,
                    spawnY,
                    pos.z + offsetZ,
                    motionX,
                    motionY,
                    motionZ,
                    particleType.getMode(),
                    currentFallMode
            ));
        }
    }

    @SubscribeEvent
    public void onRenderWorld(RenderWorldLastEvent event) {
        if (mc.player == null || mc.level == null) return;

        // Удаляем старые частицы (2 секунды = 2000 мс)
        particles.removeIf(particle -> particle.getAge() > 2000);

        // Обновляем частицы
        for (HitParticle particle : particles) {
            particle.tick();
        }

        // Рендерим частицы
        renderParticles(event.getMatrixStack());
    }

    private void renderParticles(MatrixStack matrixStack) {
        matrixStack.pushPose();
        RenderSystem.enableBlend();
        RenderSystem.blendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE);
        RenderSystem.disableCull();
        RenderSystem.depthMask(false);

        String mode = particleType.getMode();
        ResourceLocation texture = getTextureForType(mode);

        if (texture != null) {
            mc.getTextureManager().bind(texture);
        } else {
            RenderSystem.disableTexture();
        }

        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder buffer = tessellator.getBuilder();
        buffer.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_COLOR_TEX);

        for (HitParticle particle : particles) {
            particle.render(buffer, matrixStack);
        }

        tessellator.end();

        if (texture == null) {
            RenderSystem.enableTexture();
        }

        RenderSystem.enableCull();
        RenderSystem.depthMask(true);
        RenderSystem.disableBlend();
        matrixStack.popPose();
    }

    private ResourceLocation getTextureForType(String mode) {
        if ("<3".equals(mode)) return new ResourceLocation("images/heart.png");
        if ("Snejunku".equals(mode)) return new ResourceLocation("images/snowflake.png");
        if ("Snejunku2".equals(mode)) return new ResourceLocation("images/firefly.png");
        if ("Star".equals(mode)) return new ResourceLocation("images/star.png");
        return null;
    }

    private class HitParticle {
        private double posX, posY, posZ;
        private double prevX, prevY, prevZ;
        private double motionX, motionY, motionZ;
        private final long spawnTime;
        private final float size = 0.2f;
        private boolean onGround = false;
        private int bounceCount = 0;
        private final String particleType;
        private final String fallMode;

        public HitParticle(double x, double y, double z, double motionX, double motionY, double motionZ,
                           String particleType, String fallMode) {
            this.posX = x;
            this.posY = y;
            this.posZ = z;
            this.prevX = x;
            this.prevY = y;
            this.prevZ = z;
            this.motionX = motionX;
            this.motionY = motionY;
            this.motionZ = motionZ;
            this.spawnTime = System.currentTimeMillis();
            this.particleType = particleType;
            this.fallMode = fallMode;
        }

        public long getAge() {
            return System.currentTimeMillis() - spawnTime;
        }

        public void tick() {
            prevX = posX;
            prevY = posY;
            prevZ = posZ;

            // Проверка столкновения с землей
            if (!onGround) {
                checkGroundCollision();
            }

            // Физика частицы
            if (!onGround) {
                posX += motionX;
                posY += motionY;
                posZ += motionZ;

                // Гравитация зависит от режима падения
                if ("New".equals(fallMode)) {
                    motionY -= 0.0001; // Значительно снижена гравитация
                } else {
                    motionY -= 0.0001; // Очень слабая гравитация
                }

                // Сопротивление воздуха
                motionX *= 0.99;
                motionY *= 0.99;
                motionZ *= 0.99;
            }
        }

        private void checkGroundCollision() {
            // Проверяем только если частица движется вниз
            if (motionY >= 0) return;

            // Рассчитываем позицию на следующем шаге
            double nextY = posY + motionY;
            BlockPos pos = new BlockPos(posX, nextY, posZ);
            Block block = mc.level.getBlockState(pos).getBlock();

            if (block != Blocks.AIR && block != Blocks.WATER && block != Blocks.LAVA) {
                double blockTop = pos.getY() + 1;

                // Если частица опускается ниже верха блока
                if (nextY < blockTop) {
                    // Отскок от земли
                    int maxBounces = "New".equals(fallMode) ? 3 : 1;
                    if (bounceCount < maxBounces) {
                        // Для нового режима - более высокие отскоки
                        double bounceFactor = "New".equals(fallMode) ? 0.7 : 0.3;
                        motionY = -motionY * bounceFactor;

                        // Поднимаем частицу на 2 пикселя (0.125 блока) выше поверхности
                        posY = blockTop + 0.125;
                        bounceCount++;
                    } else {
                        onGround = true;
                        // Фиксируем частицу на 2 пикселя (0.125 блока) выше поверхности
                        posY = blockTop + 0.125;
                    }
                }
            }
        }

        public void render(BufferBuilder buffer, MatrixStack matrixStack) {
            long age = getAge();
            // Плавное исчезновение в течение последних 500 мс
            float alpha = 1.0f;
            if (age > 1500) {
                alpha = 1.0f - (age - 1500) / 500f;
            }
            if (alpha <= 0) return;

            // Выбор цвета в зависимости от типа частиц
            int color;
            switch (particleType) {
                case "Def":
                    color = Theme.MainColor(0); // Красный
                    break;
                case "Star":
                    color = Theme.MainColor(0); // Зелёный
                    break;
                default:
                    color = Theme.RectColor(0); // Белый
            }

            color = ColorUtil.setAlpha(color, (int)(alpha * 255));
            float r = (color >> 16 & 0xFF) / 255.0f;
            float g = (color >> 8 & 0xFF) / 255.0f;
            float b = (color & 0xFF) / 255.0f;

            Vector3d view = mc.gameRenderer.getMainCamera().getPosition();
            double x = prevX + (posX - prevX) * mc.getFrameTime() - view.x;
            double y = prevY + (posY - prevY) * mc.getFrameTime() - view.y;
            double z = prevZ + (posZ - prevZ) * mc.getFrameTime() - view.z;

            matrixStack.pushPose();
            matrixStack.translate(x, y, z);
            matrixStack.mulPose(mc.getEntityRenderDispatcher().cameraOrientation());

            // Разные размеры для разных типов частиц
            float renderSize = size;
            if ("<3".equals(particleType)) renderSize *= 0.8f;
            if ("Snejunku".equals(particleType)) renderSize *= 1.2f;
            if ("Star".equals(particleType)) renderSize *= 1.0f;

            matrixStack.scale(renderSize, renderSize, renderSize);

            Matrix4f matrix = matrixStack.last().pose();

            buffer.vertex(matrix, -0.5f, -0.5f, 0)
                    .color(r, g, b, alpha)
                    .uv(0, 1)
                    .endVertex();

            buffer.vertex(matrix, 0.5f, -0.5f, 0)
                    .color(r, g, b, alpha)
                    .uv(1, 1)
                    .endVertex();

            buffer.vertex(matrix, 0.5f, 0.5f, 0)
                    .color(r, g, b, alpha)
                    .uv(1, 0)
                    .endVertex();

            buffer.vertex(matrix, -0.5f, 0.5f, 0)
                    .color(r, g, b, alpha)
                    .uv(0, 0)
                    .endVertex();

            matrixStack.popPose();
        }
    }
}