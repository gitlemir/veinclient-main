package com.krisstal.crybaby.Modules.visual;

import com.krisstal.crybaby.ClickGui.settings.ModeSetting;
import com.krisstal.crybaby.Modules.Category;
import com.krisstal.crybaby.Modules.Hud.Theme;
import com.krisstal.crybaby.Modules.Module;
import com.krisstal.crybaby.utils.ColorUtil;
import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screen.IngameMenuScreen;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.vector.Matrix4f;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.gen.settings.SlideSettings;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import org.lwjgl.opengl.GL11;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class StarSpawner extends Module {
    private final Minecraft mc = Minecraft.getInstance();
    private final ModeSetting fallModeSetting = new ModeSetting("Tup", "Def", "Def");
    private final ModeSetting particleType = new ModeSetting("Vud", "<3", "<3", "Snejunku", "Snejunku2");
    private final List<ParticleBase> particles = new ArrayList<>();
    private final Random random = new Random();
    private final int maxParticles = 750;

    public StarSpawner() {
        super("Snow", Category.Visual, 0);
        addSetting(particleType);
        addSetting(fallModeSetting);
    }

    @SubscribeEvent
    public void onRenderWorld(RenderWorldLastEvent event) {
        if (mc.player == null || mc.level == null) return;
        if (mc.screen instanceof IngameMenuScreen) return;

        particles.removeIf(particle -> particle.getAge() >= 5000 || particle.isOnGround());

        if (particles.size() < maxParticles) {
            spawnParticles();
        }

        for (ParticleBase particle : particles) {
            particle.tick();
        }

        renderParticles(event.getMatrixStack());
    }

    private void spawnParticles() {
        PlayerEntity player = mc.player;
        for (int i = 0; i < 5; i++) {
            double x = player.getX() + randomDouble(-48.0, 48.0);
            double y = player.getY() + randomDouble(-20.0, 48.0);
            double z = player.getZ() + randomDouble(-48.0, 48.0);

            double motionX = randomDouble(-0.4, 0.4);
            double motionY = randomDouble(-0.1, 0.1);
            double motionZ = randomDouble(-0.4, 0.4);

            particles.add(new ParticleBase(x, y, z, motionX, motionY, motionZ));
        }
    }

    private double randomDouble(double min, double max) {
        return min + (max - min) * random.nextDouble();
    }

    private void renderParticles(MatrixStack matrixStack) {
        matrixStack.pushPose();
        RenderSystem.enableBlend();
        RenderSystem.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE);
        RenderSystem.disableCull();
        RenderSystem.depthMask(false);

        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder buffer = tessellator.getBuilder();
        buffer.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_COLOR_TEX);

        for (ParticleBase particle : particles) {
            if (!particle.isOnGround()) {
                particle.render(buffer, matrixStack);
            }
        }

        tessellator.end();
        RenderSystem.enableCull();
        RenderSystem.depthMask(true);
        RenderSystem.disableBlend();
        matrixStack.popPose();
    }

    private class ParticleBase {
        private double posX, posY, posZ;
        private double prevX, prevY, prevZ;
        private double motionX, motionY, motionZ;
        private final long spawnTime;
        private float alpha = 1.0f;
        private boolean onGround = false;

        public ParticleBase(double x, double y, double z, double motionX, double motionY, double motionZ) {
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
        }

        public long getAge() {
            return System.currentTimeMillis() - spawnTime;
        }

        public boolean isOnGround() {
            return onGround;
        }

        public void tick() {
            checkGroundCollision();
            if (onGround) return;

            prevX = posX;
            prevY = posY;
            prevZ = posZ;

            posX += motionX;
            posY += motionY;
            posZ += motionZ;

            // Только физика для режима Def
            motionX *= 0.9;
            motionY *= 0.9;
            motionZ *= 0.9;
            motionY -= 0.001;

            long age = getAge();
            if (age > 4500) {
                alpha = 1.0f - (age - 4500) / 500f;
            }
        }

        private void checkGroundCollision() {
            BlockPos pos = new BlockPos(posX, posY - 0.2, posZ);
            Block block = mc.level.getBlockState(pos).getBlock();

            if (block != Blocks.AIR && block != Blocks.WATER && block != Blocks.LAVA) {
                onGround = true;
            }
        }

        public void render(BufferBuilder buffer, MatrixStack matrixStack) {
            if (onGround) return;
            long age = getAge();
            if (age > 5000) return;

            float partialTicks = mc.getFrameTime();
            double x = interpolate(prevX, posX, partialTicks);
            double y = interpolate(prevY, posY, partialTicks);
            double z = interpolate(prevZ, posZ, partialTicks);

            float size = 0.8f;
            float scale = 1.0f - (age / 5000f);

            int baseColor = Theme.RectColor(0);
            int color = ColorUtil.setAlpha(baseColor, (int) (alpha * 255 * scale));
            float r = (float) ((color >> 16) & 0xFF) / 255.0F;
            float g = (float) ((color >> 8) & 0xFF) / 255.0F;
            float b = (float) (color & 0xFF) / 255.0F;
            float a = (float) ((color >> 24) & 0xFF) / 255.0F;

            ResourceLocation texture = getTextureForType();
            if (texture != null) {
                mc.getTextureManager().bind(texture);
            }

            matrixStack.pushPose();
            Vector3d view = mc.gameRenderer.getMainCamera().getPosition();
            matrixStack.translate(x - view.x, y - view.y, z - view.z);
            matrixStack.mulPose(mc.getEntityRenderDispatcher().cameraOrientation());
            matrixStack.scale(size * scale, size * scale, size * scale);

            Matrix4f matrix = matrixStack.last().pose();

            buffer.vertex(matrix, -0.5f, -0.5f, 0)
                    .color(r, g, b, a)
                    .uv(0, 1)
                    .endVertex();

            buffer.vertex(matrix, 0.5f, -0.5f, 0)
                    .color(r, g, b, a)
                    .uv(1, 1)
                    .endVertex();

            buffer.vertex(matrix, 0.5f, 0.5f, 0)
                    .color(r, g, b, a)
                    .uv(1, 0)
                    .endVertex();

            buffer.vertex(matrix, -0.5f, 0.5f, 0)
                    .color(r, g, b, a)
                    .uv(0, 0)
                    .endVertex();

            matrixStack.popPose();
        }

        private ResourceLocation getTextureForType() {
            String mode = particleType.getMode();
            if ("<3".equals(mode)) return new ResourceLocation("images/heart.png");
            if ("Snejunku".equals(mode)) return new ResourceLocation("images/snowflake.png");
            if ("Snejunku2".equals(mode)) return new ResourceLocation("images/firefly.png");
            return null;
        }
    }

    private double interpolate(double prev, double current, float partialTicks) {
        return prev + (current - prev) * partialTicks;
    }
}