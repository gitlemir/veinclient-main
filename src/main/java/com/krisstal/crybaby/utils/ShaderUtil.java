package com.krisstal.crybaby.utils;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.shader.Framebuffer;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.ARBShaderObjects;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL20;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import static org.lwjgl.opengl.ARBShaderObjects.*;
import static org.lwjgl.opengl.GL20.*;

public class ShaderUtil {

    private final int programID;
    private static final Minecraft mc = Minecraft.getInstance();
    public static ShaderUtil GRADIENT_ROUND_SHADER;
    private static boolean initialized = false;
    public ShaderUtil(String fragmentShaderLoc) {
        if (!RenderSystem.isOnRenderThread()) {
            throw new IllegalStateException("Shader must be created on render thread");
        }

        programID = ARBShaderObjects.glCreateProgramObjectARB();

        try {
            int fragmentShaderID;
            if ("gradientRoundRect".equals(fragmentShaderLoc)) {
                fragmentShaderID = createShader(new ByteArrayInputStream(gradientRoundRect.getBytes()), GL_FRAGMENT_SHADER);
            } else {
                fragmentShaderID = createShader(mc.getResourceManager().getResource(new ResourceLocation("expensive/shader/" + fragmentShaderLoc)).getInputStream(), GL_FRAGMENT_SHADER);
            }
            ARBShaderObjects.glAttachObjectARB(programID, fragmentShaderID);
            ARBShaderObjects.glAttachObjectARB(programID, createShader(new ByteArrayInputStream(vertex.getBytes()), GL_VERTEX_SHADER));
            ARBShaderObjects.glLinkProgramARB(programID);
        } catch (IOException exception) {
            exception.printStackTrace();
            System.out.println("Ошибка при загрузке: " + fragmentShaderLoc);
        }
    }

    public static void init() {
        if (!initialized && RenderSystem.isOnRenderThread()) {
            try {
                GRADIENT_ROUND_SHADER = new ShaderUtil("gradientRoundRect");
                initialized = true;
                System.out.println("Shaders initialized successfully");
            } catch (Exception e) {
                System.err.println("Failed to initialize shaders: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }
    public static boolean isInitialized() {
        return initialized;
    }
    public static void setupRoundedRectUniforms(float x, float y, float width, float height, float radius, ShaderUtil shader) {
        int guiScaledWidth = Minecraft.getInstance().getWindow().getGuiScaledWidth();
        int guiScaledHeight = Minecraft.getInstance().getWindow().getGuiScaledHeight();

        float locationX = x * 2;
        float locationY = (guiScaledHeight - height * 2) - y * 2;

        shader.setUniform("location", locationX, locationY);
        shader.setUniform("rectSize", width * 2, height * 2);
        shader.setUniform("radius", radius * 2);
    }

    public int getUniform(String name) {
        return ARBShaderObjects.glGetUniformLocationARB(programID, name);
    }

    public void attach() {
        ARBShaderObjects.glUseProgramObjectARB(programID);
    }

    public void detach() {
        glUseProgram(0);
    }

    public void setUniform(String name, float... args) {
        int loc = ARBShaderObjects.glGetUniformLocationARB(programID, name);
        if (loc == -1) return;

        switch (args.length) {
            case 1:
                ARBShaderObjects.glUniform1fARB(loc, args[0]);
                break;
            case 2:
                ARBShaderObjects.glUniform2fARB(loc, args[0], args[1]);
                break;
            case 3:
                ARBShaderObjects.glUniform3fARB(loc, args[0], args[1], args[2]);
                break;
            case 4:
                ARBShaderObjects.glUniform4fARB(loc, args[0], args[1], args[2], args[3]);
                break;
            default:
                throw new IllegalArgumentException("Недопустимое количество аргументов для uniform '" + name + "'");
        }
    }

    public void setUniform(String name, int... args) {
        int loc = ARBShaderObjects.glGetUniformLocationARB(programID, name);
        if (loc == -1) return;

        switch (args.length) {
            case 1:
                glUniform1iARB(loc, args[0]);
                break;
            case 2:
                glUniform2iARB(loc, args[0], args[1]);
                break;
            case 3:
                glUniform3iARB(loc, args[0], args[1], args[2]);
                break;
            case 4:
                glUniform4iARB(loc, args[0], args[1], args[2], args[3]);
                break;
            default:
                throw new IllegalArgumentException("Недопустимое количество аргументов для uniform '" + name + "'");
        }
    }

    public void setUniformf(String var1, float... var2) {
        int var3 = ARBShaderObjects.glGetUniformLocationARB(this.programID, var1);
        if (var3 == -1) return;

        switch (var2.length) {
            case 1:
                ARBShaderObjects.glUniform1fARB(var3, var2[0]);
                break;
            case 2:
                ARBShaderObjects.glUniform2fARB(var3, var2[0], var2[1]);
                break;
            case 3:
                ARBShaderObjects.glUniform3fARB(var3, var2[0], var2[1], var2[2]);
                break;
            case 4:
                ARBShaderObjects.glUniform4fARB(var3, var2[0], var2[1], var2[2], var2[3]);
                break;
        }
    }

    public static Framebuffer createFrameBuffer(Framebuffer framebuffer) {
        if (framebuffer == null || framebuffer.width != mc.getWindow().getWidth() || framebuffer.height != mc.getWindow().getHeight()) {
            if (framebuffer != null) {
                framebuffer.destroyBuffers();
            }
            return new Framebuffer(
                    Math.max(mc.getWindow().getWidth(), 1),
                    Math.max(mc.getWindow().getHeight(), 1),
                    true,
                    false
            );
        }
        return framebuffer;
    }

    public void drawQuads(float x, float y, float width, float height) {
        GL11.glBegin(GL11.GL_QUADS);
        GL11.glTexCoord2f(0, 0);
        GL11.glVertex2f(x, y);
        GL11.glTexCoord2f(0, 1);
        GL11.glVertex2f(x, y + height);
        GL11.glTexCoord2f(1, 1);
        GL11.glVertex2f(x + width, y + height);
        GL11.glTexCoord2f(1, 0);
        GL11.glVertex2f(x + width, y);
        GL11.glEnd();
    }

    private int createShader(InputStream inputStream, int shaderType) {
        int shader = ARBShaderObjects.glCreateShaderObjectARB(shaderType);
        try {
            // Совместимое с Java 8 чтение InputStream
            ByteArrayOutputStream result = new ByteArrayOutputStream();
            byte[] buffer = new byte[1024];
            int length;
            while ((length = inputStream.read(buffer)) != -1) {
                result.write(buffer, 0, length);
            }
            String source = result.toString(StandardCharsets.UTF_8.name());

            ARBShaderObjects.glShaderSourceARB(shader, source);
            ARBShaderObjects.glCompileShaderARB(shader);

            if (GL20.glGetShaderi(shader, GL20.GL_COMPILE_STATUS) == GL11.GL_FALSE) {
                System.out.println(GL20.glGetShaderInfoLog(shader, 4096));
                throw new IllegalStateException("Shader compilation failed!");
            }
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            try {
                inputStream.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        return shader;
    }

    private final String vertex = "#version 120\n" +
            "void main() {\n" +
            "    gl_TexCoord[0] = gl_MultiTexCoord0;\n" +
            "    gl_Position = gl_ModelViewProjectionMatrix * gl_Vertex;\n" +
            "}";

    private final String gradientRoundRect = "#version 120\n" +
            "uniform vec2 location, rectSize;\n" +
            "uniform vec4 color1, color2, color3, color4;\n" +
            "uniform float radius;\n" +
            "#define NOISE .5/255.0\n" +
            "float roundSDF(vec2 p, vec2 b, float r) {\n" +
            "    return length(max(abs(p) - b , 0.0)) - r;\n" +
            "}\n" +
            "vec3 createGradient(vec2 coords, vec3 color1, vec3 color2, vec3 color3, vec3 color4) {\n" +
            "    vec3 color = mix(mix(color1.rgb, color2.rgb, coords.y), mix(color3.rgb, color4.rgb, coords.y), coords.x);\n" +
            "    color += mix(NOISE, -NOISE, fract(sin(dot(coords.xy, vec2(12.9898, 78.233))) * 43758.5453);\n" +
            "    return color;\n" +
            "}\n" +
            "void main() {\n" +
            "    vec2 st = gl_TexCoord[0].st;\n" +
            "    vec2 halfSize = rectSize * .5;\n" +
            "    float smoothedAlpha = (1.0 - smoothstep(0.0, 2.0, roundSDF(halfSize - (st * rectSize), halfSize - radius - 1.0, radius))) * color1.a;\n" +
            "    gl_FragColor = vec4(createGradient(st, color1.rgb, color2.rgb, color3.rgb, color4.rgb), smoothedAlpha);\n" +
            "}";
}