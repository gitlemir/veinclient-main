package com.krisstal.crybaby.utils.render;


import com.krisstal.crybaby.Modules.Hud.Theme;
import com.krisstal.crybaby.utils.misc.ColorHelper;
import com.krisstal.crybaby.utils.misc.Utils;
import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.vector.Matrix4f;
import net.minecraft.util.math.vector.Vector3d;
import org.lwjgl.opengl.GL11;

import java.awt.*;

import java.awt.image.BufferedImage;
import java.util.HashMap;

import static com.krisstal.crybaby.ExampleMod.mc;
import static com.krisstal.crybaby.Wrapper.MC;
import static com.mojang.blaze3d.platform.GlStateManager.*;
import static org.lwjgl.opengl.GL11.*;

public class DrawHelper {

	public static final HashMap<Integer, Integer> glowCache = new HashMap<Integer, Integer>();
	private static final Shader ROUNDED = new Shader("rounded.frag");
    private static final Shader ROUNDED_GRADIENT = new Shader("rounded_gradient.frag");
    private static final Shader ROUNDED_BLURRED = new Shader("rounded_blurred.frag");
    private static final Shader ROUNDED_BLURRED_GRADIENT = new Shader("rounded_blurred_gradient.frag");
    private static final Shader ROUNDED_OUTLINE = new Shader("rounded_outline.frag");
    private static final Shader ROUNDED_TEXTURE = new Shader("rounded_texture.frag");
	public static final int STEPS = 60;
	public static final double ANGLE =  Math.PI * 2 / STEPS;
	public static final int EX_STEPS = 120;
	public static final double EX_ANGLE =  Math.PI * 2 / EX_STEPS;

	public static void drawRoundedRect(MatrixStack matrixStack, int x, int y, int right, int bottom, int radius, int color) {
		Matrix4f matrix = matrixStack.last().pose();
		RenderSystem.enableBlend();
		RenderSystem.defaultBlendFunc();
		RenderSystem.disableTexture();

		float alpha = (color >> 24 & 255) / 255.0F;
		float red = (color >> 16 & 255) / 255.0F;
		float green = (color >> 8 & 255) / 255.0F;
		float blue = (color & 255) / 255.0F;

		Tessellator tessellator = Tessellator.getInstance();
		BufferBuilder buffer = tessellator.getBuilder();
		buffer.begin(4, DefaultVertexFormats.POSITION_COLOR); // 4 = GL_TRIANGLES

		// Основной прямоугольник
		addQuad(buffer, matrix, x + radius, y, right - radius, y + radius, red, green, blue, alpha);
		addQuad(buffer, matrix, x + radius, bottom - radius, right - radius, bottom, red, green, blue, alpha);
		addQuad(buffer, matrix, x, y + radius, x + radius, bottom - radius, red, green, blue, alpha);
		addQuad(buffer, matrix, right - radius, y + radius, right, bottom - radius, red, green, blue, alpha);
		addQuad(buffer, matrix, x + radius, y + radius, right - radius, bottom - radius, red, green, blue, alpha);

		// Закругленные углы
		drawArc(buffer, matrix, x + radius, y + radius, radius, 180, 270, red, green, blue, alpha);
		drawArc(buffer, matrix, right - radius, y + radius, radius, 270, 360, red, green, blue, alpha);
		drawArc(buffer, matrix, x + radius, bottom - radius, radius, 90, 180, red, green, blue, alpha);
		drawArc(buffer, matrix, right - radius, bottom - radius, radius, 0, 90, red, green, blue, alpha);

		tessellator.end();
		RenderSystem.enableTexture();
		RenderSystem.disableBlend();
	}
	private static void addQuad(BufferBuilder buffer, Matrix4f matrix, int left, int top, int right, int bottom, float r, float g, float b, float a) {
		// Первый треугольник
		buffer.vertex(matrix, left, bottom, 0).color(r, g, b, a).endVertex();
		buffer.vertex(matrix, right, bottom, 0).color(r, g, b, a).endVertex();
		buffer.vertex(matrix, right, top, 0).color(r, g, b, a).endVertex();

		// Второй треугольник
		buffer.vertex(matrix, right, top, 0).color(r, g, b, a).endVertex();
		buffer.vertex(matrix, left, top, 0).color(r, g, b, a).endVertex();
		buffer.vertex(matrix, left, bottom, 0).color(r, g, b, a).endVertex();
	}
	private static void drawArc(BufferBuilder buffer, Matrix4f matrix, int centerX, int centerY, int radius, int startAngle, int endAngle, float r, float g, float b, float a) {
		final int steps = 10;
		final int angleRange = endAngle - startAngle;

		for (int i = 0; i < steps; i++) {
			double angle = Math.toRadians(startAngle + (angleRange * (double) i / steps));
			double nextAngle = Math.toRadians(startAngle + (angleRange * (double) (i + 1) / steps));

			double x1 = centerX + radius * Math.cos(angle);
			double y1 = centerY + radius * Math.sin(angle);
			double x2 = centerX + radius * Math.cos(nextAngle);
			double y2 = centerY + radius * Math.sin(nextAngle);

			// Треугольник для сегмента дуги
			buffer.vertex(matrix, centerX, centerY, 0).color(r, g, b, a).endVertex();
			buffer.vertex(matrix, (float) x1, (float) y1, 0).color(r, g, b, a).endVertex();
			buffer.vertex(matrix, (float) x2, (float) y2, 0).color(r, g, b, a).endVertex();
		}
	}
	public static void drawRoundedTexture(MatrixStack matrixStack, int x, int y, int width, int height, int radius, int zLevel) {
		Matrix4f matrix = matrixStack.last().pose();
		Tessellator tessellator = Tessellator.getInstance();
		BufferBuilder buffer = tessellator.getBuilder();

		buffer.begin(4, DefaultVertexFormats.POSITION_TEX);
		float u1 = 0;
		float v1 = 0;
		float u2 = 1;
		float v2 = 1;

		// Основной прямоугольник
		addTexturedQuad(buffer, matrix, x + radius, y, x + width - radius, y + radius, u1, v1, u2, v2);
		addTexturedQuad(buffer, matrix, x + radius, y + height - radius, x + width - radius, y + height, u1, v1, u2, v2);
		addTexturedQuad(buffer, matrix, x, y + radius, x + radius, y + height - radius, u1, v1, u2, v2);
		addTexturedQuad(buffer, matrix, x + width - radius, y + radius, x + width, y + height - radius, u1, v1, u2, v2);
		addTexturedQuad(buffer, matrix, x + radius, y + radius, x + width - radius, y + height - radius, u1, v1, u2, v2);

		// Закругленные углы
		drawTexturedArc(buffer, matrix, x + radius, y + radius, radius, 180, 270, u1, v1, u2, v2);
		drawTexturedArc(buffer, matrix, x + width - radius, y + radius, radius, 270, 360, u1, v1, u2, v2);
		drawTexturedArc(buffer, matrix, x + radius, y + height - radius, radius, 90, 180, u1, v1, u2, v2);
		drawTexturedArc(buffer, matrix, x + width - radius, y + height - radius, radius, 0, 90, u1, v1, u2, v2);

		tessellator.end();
	}

	private static void addTexturedQuad(BufferBuilder buffer, Matrix4f matrix, int left, int top, int right, int bottom, float u1, float v1, float u2, float v2) {
		buffer.vertex(matrix, left, bottom, 0).uv(u1, v2).endVertex();
		buffer.vertex(matrix, right, bottom, 0).uv(u2, v2).endVertex();
		buffer.vertex(matrix, right, top, 0).uv(u2, v1).endVertex();
		buffer.vertex(matrix, left, top, 0).uv(u1, v1).endVertex();
	}

	private static void drawTexturedArc(BufferBuilder buffer, Matrix4f matrix, int centerX, int centerY, int radius, int startAngle, int endAngle, float u1, float v1, float u2, float v2) {
		final int steps = 10;
		final int angleRange = endAngle - startAngle;
		final float centerU = (u1 + u2) / 2;
		final float centerV = (v1 + v2) / 2;

		for (int i = 0; i < steps; i++) {
			double angle = Math.toRadians(startAngle + (angleRange * (double) i / steps));
			double nextAngle = Math.toRadians(startAngle + (angleRange * (double) (i + 1) / steps));

			double x1 = centerX + radius * Math.cos(angle);
			double y1 = centerY + radius * Math.sin(angle);
			double x2 = centerX + radius * Math.cos(nextAngle);
			double y2 = centerY + radius * Math.sin(nextAngle);

			float ux1 = centerU + (float)(Math.cos(angle) * (u2 - u1) / 2);
			float vy1 = centerV + (float)(Math.sin(angle) * (v2 - v1) / 2);
			float ux2 = centerU + (float)(Math.cos(nextAngle) * (u2 - u1) / 2);
			float vy2 = centerV + (float)(Math.sin(nextAngle) * (v2 - v1) / 2);

			buffer.vertex(matrix, centerX, centerY, 0).uv(centerU, centerV).endVertex();
			buffer.vertex(matrix, (float) x1, (float) y1, 0).uv(ux1, vy1).endVertex();
			buffer.vertex(matrix, (float) x2, (float) y2, 0).uv(ux2, vy2).endVertex();
		}
	}



	public enum Part {
		FIRST_QUARTER(4, Math.PI / 2),
		SECOND_QUARTER(4, Math.PI),
		THIRD_QUARTER(4, 3 * Math.PI / 2),
		FOURTH_QUARTER(4, 0d),
		FIRST_HALF(2, Math.PI / 2),
		SECOND_HALF(2, Math.PI),
		THIRD_HALF(2, 3 * Math.PI / 2),
		FOURTH_HALF(2, 0d);

		private int ratio;
		private double additionalAngle;

		private Part(int ratio, double addAngle) {
			this.ratio = ratio;
			this.additionalAngle = addAngle;
		}
	}
	public static void drawPolygon(int[] xPoints, int[] yPoints, int nPoints, Color color) {
		drawSetup();
		applyColor(color);

		glBegin(GL_TRIANGLE_FAN);
		for (int i = 0; i < nPoints; i++) {
			glVertex2d(xPoints[i], yPoints[i]);
		}
		glEnd();

		drawFinish();
	}
	public static void drawCircle(double x, double y, double radius, Color color) {
		drawSetup();
		applyColor(color);

		glBegin(GL_TRIANGLE_FAN);
	    for(int i = 0; i <= STEPS; i++) {
	    	glVertex2d(x + radius * Math.sin(ANGLE * i),
	    					y + radius * Math.cos(ANGLE * i)
	    	);
	    }
	    glEnd();

		glLineWidth(1.5f);
		glEnable(GL_LINE_SMOOTH);

		glBegin(GL_LINE_LOOP);
		for(int i = 0; i <= STEPS; i++) {
	    	glVertex2d(x + radius * Math.sin(ANGLE * i),
	    					y + radius * Math.cos(ANGLE * i)
	    	);
	    }
		glEnd();

		glDisable(GL_LINE_SMOOTH);
		drawFinish();
	}

	// progress [1;100]
	// direction: 1 - по часовой стрелке; 0 - против часовой стрелки
	public static void drawCircle(double x, double y, double radius, int progress, int direction, Color color) {
		double angle1 = direction == 0 ? ANGLE : -ANGLE;
		float steps = (STEPS / 100f) * progress;

		drawSetup();
		_disableCull();
		applyColor(color);

		glBegin(GL_TRIANGLE_FAN);
		glVertex2d(x, y);
	    for(int i = 0; i <= steps; i++) {
	    	glVertex2d(x + radius * Math.sin(angle1 * i),
	    					y + radius * Math.cos(ANGLE * i)
	    	);
	    }
	    glEnd();

		glLineWidth(1.5f);
		glEnable(GL_LINE_SMOOTH);

		glBegin(GL_LINE_LOOP);
		glVertex2d(x, y);
		for(int i = 0; i <= steps; i++) {
	    	glVertex2d(x + radius * Math.sin(angle1 * i),
	    					y + radius * Math.cos(ANGLE * i)
	    	);
	    }
		glEnd();

		glDisable(GL_LINE_SMOOTH);
		_enableCull();
		drawFinish();
	}

	public static void drawCirclePart(double x, double y, double radius, Part part, Color color) {
		double angle = ANGLE / part.ratio;

		drawSetup();
		applyColor(color);

		glBegin(GL_TRIANGLE_FAN);
		glVertex2d(x, y);
	    for(int i = 0; i <= STEPS; i++) {
	    	glVertex2d(x + radius * Math.sin(part.additionalAngle + angle * i),
	    					y + radius * Math.cos(part.additionalAngle + angle * i)
	    	);
	    }
	    glEnd();

		glLineWidth(1.5f);
		glEnable(GL_LINE_SMOOTH);

		glBegin(GL_LINE_LOOP);
		glVertex2d(x, y);
		for(int i = 0; i <= STEPS; i++) {
	    	glVertex2d(x + radius * Math.sin(part.additionalAngle + angle * i),
	    					y + radius * Math.cos(part.additionalAngle + angle * i)
	    	);
	    }
		glEnd();

		glDisable(GL_LINE_SMOOTH);
		drawFinish();
	}

	public static void drawBox(MatrixStack matrixStack, BlockPos blockPos, Color color) {
		double x = blockPos.getX();
		double y = blockPos.getY();
		double z = blockPos.getZ();

		double minX = x - mc.gameRenderer.getMainCamera().getPosition().x;
		double minY = y - mc.gameRenderer.getMainCamera().getPosition().y;
		double minZ = z - mc.gameRenderer.getMainCamera().getPosition().z;

		Tessellator tessellator = Tessellator.getInstance();
		BufferBuilder bufferBuilder = tessellator.getBuilder();

		matrixStack.pushPose();
		matrixStack.translate(minX, minY, minZ);

		RenderSystem.disableDepthTest();
		RenderSystem.disableTexture();

		bufferBuilder.begin(GL_QUADS, DefaultVertexFormats.POSITION_COLOR);
		bufferBuilder.vertex( 0.0F, 0.0F, 0.0F).color(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha()).endVertex();
		bufferBuilder.vertex( 1.0F, 0.0F, 0.0F).color(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha()).endVertex();
		bufferBuilder.vertex( 1.0F, 1.0F, 0.0F).color(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha()).endVertex();
		bufferBuilder.vertex( 0.0F, 1.0F, 0.0F).color(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha()).endVertex();

		bufferBuilder.vertex( 0.0F, 0.0F, 1.0F).color(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha()).endVertex();
		bufferBuilder.vertex( 1.0F, 0.0F, 1.0F).color(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha()).endVertex();
		bufferBuilder.vertex( 1.0F, 1.0F, 1.0F).color(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha()).endVertex();
		bufferBuilder.vertex( 0.0F, 1.0F, 1.0F).color(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha()).endVertex();

		tessellator.end();

		RenderSystem.enableTexture();
		RenderSystem.enableDepthTest();
		matrixStack.popPose();
	}

	public static void drawBlurredCircle(double x, double y, double radius, double blurRadius, Color color) {
		Color transparent = ColorHelper.injectAlpha(color, 0);

		drawSetup();
		glEnable(GL_ALPHA_TEST);
	    glAlphaFunc(GL_GREATER, 0.0001f);
		glShadeModel(GL_SMOOTH);
		applyColor(color);

		glBegin(GL_TRIANGLE_FAN);
	    for(int i = 0; i <= EX_STEPS; i++) {
	    	glVertex2d(x + radius * Math.sin(EX_ANGLE * i),
	    					y + radius * Math.cos(EX_ANGLE * i)
	    	);
	    }
	    glEnd();

		glBegin(GL_TRIANGLE_STRIP);
		for (int i = 0; i <= EX_STEPS + 1; i++) {
			if(i % 2 == 1) {
				applyColor(transparent);
				glVertex2d(x + (radius + blurRadius) * Math.sin(EX_ANGLE * i),
						y + (radius + blurRadius) * Math.cos(EX_ANGLE * i));
			} else {
				applyColor(color);
				glVertex2d(x + radius * Math.sin(EX_ANGLE * i),
						y + radius * Math.cos(EX_ANGLE * i));
			}
		}
		glEnd();

		glShadeModel(GL_FLAT);
		glDisable(GL_ALPHA_TEST);
		drawFinish();
	}

	public static void drawCircleOutline(double x, double y, double radius, float thikness, Color color) {
		drawSetup();
		glEnable(GL_LINE_SMOOTH);
		glLineWidth(thikness);
		applyColor(color);

		glBegin(GL_LINE_LOOP);
		for(int i = 0; i <= STEPS; i++) {
	    	glVertex2d(x + radius * Math.sin(ANGLE * i),
	    					y + radius * Math.cos(ANGLE * i)
	    	);
	    }
		glEnd();

		glDisable(GL_LINE_SMOOTH);
		drawFinish();
	}

	// progress [1;100]
	// direction: 1 - по часовой стрелке; 0 - против часовой стрелки
	public static void drawCircleOutline(double x, double y, double radius, float thikness, int progress, int direction, Color color) {
		double angle1 = direction == 0 ? ANGLE : -ANGLE;
		float steps = (STEPS / 100f) * progress;

		drawSetup();
		glEnable(GL_LINE_SMOOTH);
		glLineWidth(thikness);
		applyColor(color);

		glBegin(GL_LINE_STRIP);
		for(int i = 0; i <= steps; i++) {
	    	glVertex2d(x + radius * Math.sin(angle1 * i),
	    					y + radius * Math.cos(ANGLE * i)
	    	);
	    }
		glEnd();

		glDisable(GL_LINE_SMOOTH);
		drawFinish();
	}

	public static void drawRainbowCircle(double x, double y, double radius, double blurRadius) {
		drawSetup();
		glEnable(GL_ALPHA_TEST);
	    glAlphaFunc(GL_GREATER, 0.0001f);
		glShadeModel(GL_SMOOTH);
		applyColor(Color.WHITE);

		glBegin(GL_TRIANGLE_FAN);
		glVertex2d(x, y);
	    for(int i = 0; i <= EX_STEPS; i++) {
	    	applyColor(Color.getHSBColor((float)i / EX_STEPS, 1f, 1f));
	    	glVertex2d(x + radius * Math.sin(EX_ANGLE * i),
	    					y + radius * Math.cos(EX_ANGLE * i)
	    	);
	    }
	    glEnd();

	    glBegin(GL_TRIANGLE_STRIP);
	    for(int i = 0; i <= EX_STEPS + 1; i++) {
			if(i % 2 == 1) {
				applyColor(ColorHelper.injectAlpha(Color.getHSBColor((float)i / EX_STEPS, 1f, 1f), 0));
				glVertex2d(x + (radius + blurRadius) * Math.sin(EX_ANGLE * i),
						y + (radius + blurRadius) * Math.cos(EX_ANGLE * i));
			} else {
				applyColor(Color.getHSBColor((float)i / EX_STEPS, 1f, 1f));
				glVertex2d(x + radius * Math.sin(EX_ANGLE * i),
						y + radius * Math.cos(EX_ANGLE * i));
			}
		}
		glEnd();

		glShadeModel(GL_FLAT);
		glDisable(GL_ALPHA_TEST);
		drawFinish();
	}

	public static void drawRect(double x, double y, double width, double height, Color color) {
		drawSetup();
		applyColor(color);

		glBegin(GL_QUADS);
		glVertex2d(x, y);
		glVertex2d(x + width, y);
		glVertex2d(x + width, y - height);
		glVertex2d(x, y - height);
		glEnd();

		drawFinish();
	}

	public static void drawGradientRect(double x, double y, double width, double height, Color... clrs) {
		drawSetup();
		glShadeModel(GL_SMOOTH);

		glBegin(GL_QUADS);
		applyColor(clrs[1]);
		glVertex2d(x, y);
		applyColor(clrs[2]);
		glVertex2d(x + width, y);
		applyColor(clrs[3]);
		glVertex2d(x + width, y - height);
		applyColor(clrs[0]);
		glVertex2d(x, y - height);
		glEnd();

		glShadeModel(GL_FLAT);
		drawFinish();
	}

	public static void trace(Minecraft mc, Entity e, float partialTicks, int mode) {
		GL11.glDisable(GL11.GL_DEPTH_TEST);
		GL11.glDisable(GL11.GL_LIGHTING);
		GL11.glLineWidth(2F);

		GL11.glPushMatrix();
		GL11.glDepthMask(false);
		GL11.glColor4d(0, mode == 1 ? 1 : 0, 0, 1);

		GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
		GL11.glDisable(GL11.GL_TEXTURE_2D);
		GL11.glBegin(GL11.GL_LINES);

		EntityRendererManager r = mc.getEntityRenderDispatcher();

		Vector3d v = new Vector3d(0.0D, 0.0D, 1.0D)
				.xRot(-((float) Math.toRadians((double) mc.player.yRot)))
				.yRot(-((float) Math.toRadians((double) mc.player.xRot)));

		GL11.glVertex3d(v.x, mc.player.getEyeHeight() + v.y, v.z);

		double x = e.position().x + (e.position().x - e.position().x) * partialTicks;
		double y = e.position().y + (e.position().y - e.position().y) * partialTicks;
		double z = e.position().z + (e.position().z - e.position().z) * partialTicks;

		GL11.glVertex3d(x - r.camera.getPosition().x, y - r.camera.getPosition().y, z - r.camera.getPosition().z);

		GL11.glEnd();
		GL11.glDepthMask(true);
		GL11.glEnable(GL11.GL_DEPTH_TEST);
		GL11.glEnable(GL11.GL_TEXTURE_2D);
		GL11.glPopMatrix();
	}

	public static void drawRoundedRect(double x, double y, double width, double height, double radius, Color color) {
		float[] c = ColorHelper.getColorComps(color);

        drawSetup();

        ROUNDED.load();
        ROUNDED.setUniformf("size", (float)width * 2, (float)height * 2);
        ROUNDED.setUniformf("round", (float)radius * 2);
        ROUNDED.setUniformf("color", c[0], c[1], c[2], c[3]);
        Shader.draw(x, y - height, width, height);
        ROUNDED.unload();

		drawFinish();
    }

	public static void enableSmoothLine(float width) {
		GL11.glDisable(GL11.GL_ALPHA_TEST);
		GL11.glEnable(GL11.GL_BLEND);
		GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
		GL11.glDepthMask(false);
		GL11.glEnable(GL11.GL_LINE_SMOOTH);
		GL11.glHint(GL11.GL_LINE_SMOOTH_HINT, GL11.GL_NICEST);
		GL11.glLineWidth(width);
	}

	public static void drawTriangle(float x, float y, float width, float height, Color color) {
		GL11.glPushMatrix();
		GL11.glDisable(GL11.GL_TEXTURE_2D);
		enableSmoothLine(1);
		GL11.glRotatef(180 + 90, 0F, 0F, 1.0F);

		GL11.glColor3f(color.getRed(), color.getGreen(), color.getBlue());

		GL11.glBegin(GL11.GL_QUADS);
		GL11.glVertex2f(x, y - 2);
		GL11.glVertex2f(x + width, y + height);
		GL11.glVertex2f(x + width, y);
		GL11.glVertex2f(x, y - 2);
		GL11.glEnd();

		GL11.glBegin(GL11.GL_QUADS);
		GL11.glVertex2f(x + width, y);
		GL11.glVertex2f(x + width, y + height);
		GL11.glVertex2f(x + width * 2, y - 2);
		GL11.glVertex2f(x + width, y);
		GL11.glEnd();

		GL11.glBegin(GL11.GL_LINE_LOOP);
		GL11.glVertex2f(x, y - 2);
		GL11.glVertex2f(x + width, y + height);
		GL11.glVertex2f(x + width, y);
		GL11.glVertex2f(x, y - 2);
		GL11.glEnd();

		GL11.glBegin(GL11.GL_LINE_LOOP);
		GL11.glVertex2f(x + width, y);
		GL11.glVertex2f(x + width, y + height);
		GL11.glVertex2f(x + width * 2, y - 2);
		GL11.glVertex2f(x + width, y);
		GL11.glEnd();

		disableSmoothLine();
		GL11.glEnable(GL11.GL_TEXTURE_2D);
		GL11.glRotatef(-180 - 90, 0F, 0F, 1.0F);
		GL11.glPopMatrix();
	}

	public static void disableSmoothLine() {
		GL11.glEnable(GL11.GL_ALPHA_TEST);
		GL11.glDepthMask(true);
		GL11.glDisable(GL11.GL_LINE_SMOOTH);
		GL11.glHint(GL11.GL_LINE_SMOOTH_HINT, GL11.GL_NICEST);
	}

	public static void drawRoundedGradientRect(double x, double y, double width, double height, double radius, Color... colors) {
		float[] c = ColorHelper.getColorComps(colors[0]);
        float[] c1 = ColorHelper.getColorComps(colors[1]);
        float[] c2 = ColorHelper.getColorComps(colors[2]);
        float[] c3 = ColorHelper.getColorComps(colors[3]);

        drawSetup();

        ROUNDED_GRADIENT.load();
        ROUNDED_GRADIENT.setUniformf("size", (float)width * 2, (float)height * 2);
		ROUNDED_GRADIENT.setUniformf("round", (float)radius * 2);
		ROUNDED_GRADIENT.setUniformf("color1", c[0], c[1], c[2], c[3]);
		ROUNDED_GRADIENT.setUniformf("color2", c1[0], c1[1], c1[2], c1[3]);
		ROUNDED_GRADIENT.setUniformf("color3", c2[0], c2[1], c2[2], c2[3]);
		ROUNDED_GRADIENT.setUniformf("color4", c3[0], c3[1], c3[2], c3[3]);
		Shader.draw(x, y, width, height);
		ROUNDED_GRADIENT.unload();

		drawFinish();
	}

	public static void drawRoundedBlurredRect(double x, double y, double width, double height, double roundR, float blurR, Color color) {
        float[] c = ColorHelper.getColorComps(color);

        drawSetup();
        glEnable(GL_ALPHA_TEST);
        glAlphaFunc(GL_GREATER, 0.0001f);

        ROUNDED_BLURRED.load();
        ROUNDED_BLURRED.setUniformf("size", (float)(width + 2 * blurR), (float)(height + 2 * blurR));
        ROUNDED_BLURRED.setUniformf("softness", blurR);
        ROUNDED_BLURRED.setUniformf("radius", (float)roundR);
        ROUNDED_BLURRED.setUniformf("color", c[0], c[1], c[2], c[3]);
        Shader.draw(x - blurR, y - height - blurR, width + blurR * 2, height + blurR * 2);
        ROUNDED_BLURRED.unload();

        glDisable(GL_ALPHA_TEST);
        drawFinish();
    }

	public static void drawRoundedGradientBlurredRect(double x, double y, double width, double height, double roundR, float blurR, Color... colors) {
		float[] c = ColorHelper.getColorComps(colors[0]);
        float[] c1 = ColorHelper.getColorComps(colors[1]);
        float[] c2 = ColorHelper.getColorComps(colors[2]);
        float[] c3 = ColorHelper.getColorComps(colors[3]);

        drawSetup();
        glEnable(GL_ALPHA_TEST);
        glAlphaFunc(GL_GREATER, 0.0001f);

        ROUNDED_BLURRED_GRADIENT.load();
        ROUNDED_BLURRED_GRADIENT.setUniformf("size", (float)(width + 2 * blurR), (float)(height + 2 * blurR));
        ROUNDED_BLURRED_GRADIENT.setUniformf("softness", blurR);
        ROUNDED_BLURRED_GRADIENT.setUniformf("radius", (float)roundR);
        ROUNDED_BLURRED_GRADIENT.setUniformf("color1", c[0], c[1], c[2], c[3]);
        ROUNDED_BLURRED_GRADIENT.setUniformf("color2", c1[0], c1[1], c1[2], c1[3]);
        ROUNDED_BLURRED_GRADIENT.setUniformf("color3", c2[0], c2[1], c2[2], c2[3]);
        ROUNDED_BLURRED_GRADIENT.setUniformf("color4", c3[0], c3[1], c3[2], c3[3]);
        Shader.draw(x - blurR, y - height - blurR, width + blurR * 2, height + blurR * 2);
        ROUNDED_BLURRED_GRADIENT.unload();

        glDisable(GL_ALPHA_TEST);
        drawFinish();
    }

	public static void drawSmoothRect(double x, double y, double width, double height, Color color) {
		drawRoundedRect(x, y, width, height, 1.5, color);
	}

	public static void drawRoundedRectOutline(double x, double y, double width, double height, double radius, float thickness, Color color) {
		float[] c = ColorHelper.getColorComps(color);

		drawSetup();

        ROUNDED_OUTLINE.load();
        ROUNDED_OUTLINE.setUniformf("size", (float)width * 2, (float)height * 2);
        ROUNDED_OUTLINE.setUniformf("round", (float)radius * 2);
        ROUNDED_OUTLINE.setUniformf("thickness", thickness);
        ROUNDED_OUTLINE.setUniformf("color", c[0], c[1], c[2], c[3]);
        Shader.draw(x, y - height, width, height);
        ROUNDED_OUTLINE.unload();

        drawFinish();
    }

	public static void ClientRect(double x, double y, double width, double height, Color color) {
		DrawHelper.drawRoundedRect(x , y+ height, width, height, 2, color);
		BlurHelper.registerRenderCall(() -> {
			DrawHelper.drawRoundedRect(x ,y+ height, width, height, 2, color);
		});
		BlurHelper.draw(11);
		DrawHelper.drawRoundedRectOutline(x , y+ height, width, height, 2, 1, new Color(0xFF000000, true));
	}
	public static void ClientRectTheme(double x, double y, double width, double height, Color color) {
		DrawHelper.drawRoundedRect(x , y+ height, width, height, 2, color);
		BlurHelper.registerRenderCall(() -> {
			DrawHelper.drawRoundedRect(x ,y+ height, width, height, 2, color);
		});
		BlurHelper.draw(11);
		DrawHelper.drawRoundedRectOutline(x , y+ height, width, height, 2, 1, new Color(Theme.RectColor(0), true));
	}


	public static void dar(double x, double y, double width, double height, Color color) {
		DrawHelper.drawRoundedRect(x , y+ height, width, height, 2, color);
	}
	public static void ClientRect2(double x, double y, double width, double height, Color color) {
		DrawHelper.drawRoundedRect(x ,y+ height, width, height, 8, color);
	}
	public static void ClientGlowTheme(double x, double y, double width, double height, Color color) {
		double radius = 2.0;
		int glowRadius = 3;

		// Получаем текущее время для анимации
		long time = System.currentTimeMillis();
		float progress = (float) (Math.sin(time * 0.002) + 1) / 2; // Плавное изменение от 0 до 1

		// Преобразуем цвета темы
		int rectColorInt = Theme.RectColor(0);
		int mainColorInt = Theme.MainColor(0);

		// Создаем промежуточный цвет для перелива
		Color outlineColor = interpolateColors(
				new Color(rectColorInt, true),
				new Color(mainColorInt, true),
				progress
		);

		// 1. Свечение фона с анимированным цветом
		Color glowColor = new Color(
				outlineColor.getRed(),
				outlineColor.getGreen(),
				outlineColor.getBlue(),
				100 // 40% прозрачность
		);

		DrawHelper.drawRoundedBlurredRect(
				x - glowRadius,
				y + height + glowRadius,
				width + glowRadius * 2,
				height + glowRadius * 2,
				radius + glowRadius,
				(float) glowRadius,
				glowColor
		);

		DrawHelper.drawRoundedRect(x , y+ height, width, height, 2, color);
		BlurHelper.registerRenderCall(() -> {
			DrawHelper.drawRoundedRect(x ,y+ height, width, height, 2, color);
		});
		BlurHelper.draw(11);
		DrawHelper.drawRoundedRectOutline(x , y+ height, width, height, 2, 1, new Color(0xFF000000, true));

		// 3. Обводка с анимированным цветом
		DrawHelper.drawRoundedRectOutline(
				x,
				y + height,
				width,
				height,
				radius,
				1.5f,
				outlineColor
		);
	}
	public static void ClientRect3(double x, double y, double width, double height, Color color) {
		double radius = 2.0;
		int glowRadius = 3;

		// Получаем текущее время для анимации
		long time = System.currentTimeMillis();
		float progress = (float) (Math.sin(time * 0.002) + 1) / 2; // Плавное изменение от 0 до 1

		// Преобразуем цвета темы
		int rectColorInt = Theme.RectColor(0);
		int mainColorInt = Theme.MainColor(0);

		// Создаем промежуточный цвет для перелива
		Color outlineColor = interpolateColors(
				new Color(rectColorInt, true),
				new Color(mainColorInt, true),
				progress
		);

		// 1. Свечение фона с анимированным цветом
		Color glowColor = new Color(
				outlineColor.getRed(),
				outlineColor.getGreen(),
				outlineColor.getBlue(),
				100 // 40% прозрачность
		);

		DrawHelper.drawRoundedBlurredRect(
				x - glowRadius,
				y + height + glowRadius,
				width + glowRadius * 2,
				height + glowRadius * 2,
				radius + glowRadius,
				(float) glowRadius,
				glowColor
		);

		// 2. Основной прямоугольник с градиентом
		Color innerColor = new Color(0, 0, 0, 240);
		DrawHelper.drawRoundedGradientBlurredRect(
				x,
				y + height,
				width,
				height,
				radius,
				0.5f,
				new Color[] {
						innerColor,     // Нижний правый
						innerColor,    // Нижний левый
						outlineColor,   // Верхний левый
						outlineColor // Верхний правый
				}
		);

		// 3. Обводка с анимированным цветом
		DrawHelper.drawRoundedRectOutline(
				x,
				y + height,
				width,
				height,
				radius,
				1.5f,
				outlineColor
		);
	}
	public static void ClientRect3d(double x, double y, double width, double height, Color color) {
		double radius = 2.0;
		int glowRadius = 3;

		// Получаем текущее время для анимации
		long time = System.currentTimeMillis();
		float progress = (float) (Math.sin(time * 0.002) + 1) / 2; // Плавное изменение от 0 до 1

		// Преобразуем цвета темы
		int rectColorInt = Theme.RectColor(0);
		int mainColorInt = Theme.MainColor(0);

		// Создаем промежуточный цвет для перелива обводки
		Color outlineColor = interpolateColors(
				new Color(rectColorInt, true),
				new Color(mainColorInt, true),
				progress
		);

		// 1. Свечение фона с анимированным цветом
		Color glowColor = new Color(
				outlineColor.getRed(),
				outlineColor.getGreen(),
				outlineColor.getBlue(),
				100 // 40% прозрачность
		);

		DrawHelper.drawRoundedBlurredRect(
				x - glowRadius,
				y + height + glowRadius,
				width + glowRadius * 2,
				height + glowRadius * 2,
				radius + glowRadius,
				(float) glowRadius,
				glowColor
		);

		// 2. Основной прямоугольник с градиентом от черного (внизу) к цвету темы (вверху)
		Color topColor = new Color(rectColorInt, true); // Цвет темы для верха
		Color bottomColor = new Color(0, 0, 0, 255); // Черный цвет для низа

		DrawHelper.drawRoundedGradientBlurredRect(
				x,
				y + height,
				width,
				height,
				radius,
				0.5f,
				new Color[] {
						topColor,       // Верхний левый
						topColor,       // Верхний правый
						bottomColor,    // Нижний правый
						bottomColor     // Нижний левый
				}
		);

		// 3. Обводка с анимированным цветом
		DrawHelper.drawRoundedRectOutline(
				x,
				y + height,
				width,
				height,
				radius,
				1.5f,
				outlineColor
		);
	}
	// Метод для интерполяции между двумя цветами
	private static Color interpolateColors(Color color1, Color color2, float progress) {
		float inverse = 1.0f - progress;
		return new Color(
				(int) (color1.getRed() * inverse + color2.getRed() * progress),
				(int) (color1.getGreen() * inverse + color2.getGreen() * progress),
				(int) (color1.getBlue() * inverse + color2.getBlue() * progress),
				(int) (color1.getAlpha() * inverse + color2.getAlpha() * progress)
		);
	}

	public static void ClientRect3a(double x, double y, double width, double height, Color color) {
		double radius = 2.0;
		int glowRadius = 3;

		// Преобразуем int (ARGB) в Color
		int themeColorInt = Theme.RectColor(0);
		Color themeColor = new Color(
				(themeColorInt >> 16) & 0xFF,  // Красный
				(themeColorInt >> 8) & 0xFF,   // Зеленый
				themeColorInt & 0xFF,          // Синий
				(themeColorInt >> 24) & 0xFF   // Альфа
		);

		// 1. Свечение фона (размытый прямоугольник)
		Color glowColor = new Color(
				themeColor.getRed(),
				themeColor.getGreen(),
				themeColor.getBlue(),
				100 // 40% прозрачность
		);

		DrawHelper.drawRoundedBlurredRect(
				x - glowRadius,
				y + height + glowRadius,
				width + glowRadius * 2,
				height + glowRadius * 2,
				radius + glowRadius,
				(float) glowRadius,
				glowColor
		);

		// 2. Основной прямоугольник с градиентом (95% черного, 5% цвета темы)
		Color innerColor = new Color(0, 0, 0, 240); // Черный с 95% непрозрачности
		DrawHelper.drawRoundedGradientBlurredRect(
				x,
				y + height,
				width,
				height,
				radius,
				0.5f,
				new Color[] {
						themeColor,   // Верхний левый (5%)
						themeColor,   // Верхний правый (5%)
						innerColor,   // Нижний правый (95%)
						innerColor    // Нижний левый (95%)
				}
		);

		// 3. Обводка с эффектом свечения
		DrawHelper.drawRoundedRectOutline(
				x,
				y + height,
				width,
				height,
				radius,
				1.5f,
				themeColor
		);
	}

	// Вспомогательный метод для преобразования цвета в float[]
	private static float[] rgb(int color) {
		return new float[] {
				(color >> 16 & 0xFF) / 255.0f,
				(color >> 8 & 0xFF) / 255.0f,
				(color & 0xFF) / 255.0f
		};
	}

	public static void drawTexture(ResourceLocation identifier, double x, double y, double width, double height, double texX, double texY, double texWidth, double texHeight) {
		drawTexture(Utils.getTextureId(identifier), x, y, width, height, texX, texY, texWidth, texHeight);
	}

	public static void drawTexture(int texId, double x, double y, double width, double height, double texX, double texY, double texWidth, double texHeight) {
		_enableBlend();
		_blendFunc(GL_SRC_ALPHA, GL_ONE_MINUS_SRC_ALPHA);
        resetColor();

		_bindTexture(texId);

		int iWidth = glGetTexLevelParameteri(GL_TEXTURE_2D, 0, GL_TEXTURE_WIDTH);
		int iHeight = glGetTexLevelParameteri(GL_TEXTURE_2D, 0, GL_TEXTURE_HEIGHT);
		y -= height;
		texX = texX / iWidth;
		texY = texY / iHeight;
		texWidth = texWidth / iWidth;
		texHeight = texHeight / iHeight;

        glBegin(GL_QUADS);
		glTexCoord2d(texX, texY);
		glVertex2d(x, y);
		glTexCoord2d(texX, texY + texHeight);
		glVertex2d(x, y + height);
		glTexCoord2d(texX + texWidth, texY + texHeight);
		glVertex2d(x + width, y + height);
		glTexCoord2d(texX + texWidth, texY);
		glVertex2d(x + width, y);
		glEnd();

        _bindTexture(0);
        _disableBlend();
	}

	public static void drawRoundedTexture(ResourceLocation identifier, double x, double y, double width, double height, double texX, double texY, double texWidth, double texHeight, double radius) {
		drawRoundedTexture(Utils.getTextureId(identifier), x, y, width, height, texX, texY, texWidth, texHeight, radius);
	}

	public static void drawRoundedTexture(int texId, double x, double y, double width, double height, double texX, double texY, double texWidth, double texHeight, double radius) {
		_enableBlend();
		_blendFunc(GL_SRC_ALPHA, GL_ONE_MINUS_SRC_ALPHA);

		glEnable(GL_ALPHA_TEST);
		glAlphaFunc(GL_GREATER, 0.3f);

		MC.getMainRenderTarget().bindWrite(false);
		Utils.initStencilReplace();
		drawRoundedRect(x, y, width, height, radius, Color.WHITE);
		Utils.uninitStencilReplace();

        _bindTexture(texId);

        int iWidth = glGetTexLevelParameteri(GL_TEXTURE_2D, 0, GL_TEXTURE_WIDTH);
		int iHeight = glGetTexLevelParameteri(GL_TEXTURE_2D, 0, GL_TEXTURE_HEIGHT);
		y -= height;
		texX = texX / iWidth;
		texY = texY / iHeight;
		texWidth = texWidth / iWidth;
		texHeight = texHeight / iHeight;

        glBegin(GL_QUADS);
 		glTexCoord2d(texX, texY);
 		glVertex2d(x, y);
 		glTexCoord2d(texX, texY + texHeight);
 		glVertex2d(x, y + height);
 		glTexCoord2d(texX + texWidth, texY + texHeight);
 		glVertex2d(x + width, y + height);
 		glTexCoord2d(texX + texWidth, texY);
 		glVertex2d(x + width, y);
 		glEnd();

         _bindTexture(0);
         glDisable(GL_STENCIL_TEST);
        glDisable(GL_ALPHA_TEST);
        _disableBlend();
	}

	public static void drawRoundedTexture(ResourceLocation identifier, double x, double y, double width, double height, double radius) {
		drawRoundedTexture(Utils.getTextureId(identifier), x, y, width, height, radius);
	}

	public static void drawRoundedTexture(int texId, double x, double y, double width, double height, double radius) {
		_enableBlend();
		_blendFunc(GL_SRC_ALPHA, GL_ONE_MINUS_SRC_ALPHA);
        resetColor();

        ROUNDED_TEXTURE.load();
        ROUNDED_TEXTURE.setUniformf("size", (float)width * 2, (float)height * 2);
        ROUNDED_TEXTURE.setUniformf("round", (float)radius * 2);
        _bindTexture(texId);
        Shader.draw(x, y - height, width, height);
        _bindTexture(0);
        ROUNDED_TEXTURE.unload();

        _disableBlend();
	}

	public static void drawGlow(double x, double y, int width, int height, int glowRadius, Color color) {
		_enableBlend();
		_blendFunc(GL_SRC_ALPHA, GL_ONE_MINUS_SRC_ALPHA);

		glEnable(GL_ALPHA_TEST);
        glAlphaFunc(GL_GREATER, 0.0001f);

		_bindTexture(getGlowTexture(width, height, glowRadius));
		width += glowRadius * 2;
		height += glowRadius * 2;
		x -= glowRadius;
		y -= height - glowRadius;

		applyColor(color);
		glBegin(GL_QUADS);
		glTexCoord2d(0, 1);
		glVertex2d(x, y);
		glTexCoord2d(0, 0);
		glVertex2d(x, y + height);
		glTexCoord2d(1, 0);
		glVertex2d(x + width, y + height);
		glTexCoord2d(1, 1);
		glVertex2d(x + width, y);
		glEnd();

		_bindTexture(0);
		glDisable(GL_ALPHA_TEST);
		_disableBlend();
    }

	public static int getGlowTexture(int width, int height, int blurRadius) {
		int identifier = (width * 401 + height) * 407 + blurRadius;
		int texId = glowCache.getOrDefault(identifier, -1);

        if(texId == -1) {
            BufferedImage original = new BufferedImage((int)(width + blurRadius * 2), (int)(height + blurRadius * 2), BufferedImage.TYPE_INT_ARGB_PRE);

            Graphics g = original.getGraphics();
            g.setColor(Color.WHITE);
            g.fillRect(blurRadius, blurRadius, (int)width, (int)height);
            g.dispose();

            GlowFilter glow = new GlowFilter(blurRadius);
            BufferedImage blurred = glow.filter(original, null);
            try {
    			texId = Utils.loadTexture(blurred);
    			glowCache.put(identifier, texId);
    		} catch (Exception e) {
    			e.printStackTrace();
    		}
        }
        return texId;
	}

	// для scaledHeight, scale - юзайте WINDOW.getGuiScaledHeight(), WINDOW.getGuiScale() если сами не меняли их
	public static void scissor(double x, double y, double width, double height, double scale, double scaledHeight) {
		glScissor((int)(x * scale),
				(int)((scaledHeight - y) * scale),
					(int)(width * scale),
						(int)(height * scale));
	}

	public static void applyColor(Color color) {
		glColor4f(color.getRed() / 255.0f, color.getGreen() / 255.0f, color.getBlue() / 255.0f, color.getAlpha() / 255.0f);
	}

	public static void resetColor() {
		glColor4f(1f, 1f, 1f, 1f);
	}

	public static void enableScissor() {
		glEnable(GL_SCISSOR_TEST);
	}

	public static void disableScissor() {
		glDisable(GL_SCISSOR_TEST);
	}

	public static void drawSetup() {
		_disableTexture();
		_enableBlend();
		_blendFunc(GL_SRC_ALPHA, GL_ONE_MINUS_SRC_ALPHA);
	}

	public static void drawFinish() {
		_enableTexture();
		_disableBlend();
		resetColor();
	}

}
