package com.moddycraft.moddyopti.shader;

import com.moddycraft.moddyopti.ModdyOpti;
import com.moddycraft.moddyopti.config.ModdyOptiConfig;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL30;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

/**
 * Lightweight OpenGL post-processing pipeline for ModdyOpti.
 * Supports active shaderpacks and the built-in Texture Enhancement Filter (Sutil / Vívido).
 */
public final class PostProcessPipeline {
    private ShaderProgram finalProgram;
    private ShaderProgram textureFilterProgram;
    private boolean textureFilterCompileFailed = false;
    private int dummyVao = 0;

    public String compileFinalProgram(String packName, String vertexSrc, String fragmentSrc) {
        disable();
        ShaderProgram compiled = ShaderProgram.compile(packName + ":final", vertexSrc, fragmentSrc);
        if (!compiled.isValid()) {
            return compiled.getLastError();
        }
        this.finalProgram = compiled;
        ensureVao();
        return null;
    }

    public boolean isActive() {
        return ModdyOptiConfig.get().shadersEnabled && finalProgram != null && finalProgram.isValid();
    }

    public boolean isTextureFilterActive() {
        return ModdyOptiConfig.get().textureFilterMode > 0 && !textureFilterCompileFailed;
    }

    public void applyPostProcess(int width, int height, float timeSeconds) {
        if (!isActive() || width <= 0 || height <= 0) {
            return;
        }
        runFullscreenPass(finalProgram, width, height, timeSeconds, 0.0f);
    }

    /**
     * Applies the built-in texture crispness/vibrance filter when enabled in ModdyOpti settings.
     */
    public void applyTextureFilter(int width, int height, float timeSeconds) {
        int mode = ModdyOptiConfig.get().textureFilterMode;
        if (mode <= 0 || textureFilterCompileFailed || width <= 0 || height <= 0) {
            return;
        }
        if (textureFilterProgram == null) {
            String vsh = readResource("assets/moddyopti/shaders/builtin/final.vsh");
            String fsh = readResource("assets/moddyopti/shaders/builtin/texture_enhance.fsh");
            if (vsh == null || fsh == null) {
                textureFilterCompileFailed = true;
                return;
            }
            ShaderProgram compiled = ShaderProgram.compile("moddyopti:texture_enhance", vsh, fsh);
            if (!compiled.isValid()) {
                textureFilterCompileFailed = true;
                return;
            }
            textureFilterProgram = compiled;
            ensureVao();
        }
        float strength = (mode == 2) ? 1.0f : 0.55f;
        runFullscreenPass(textureFilterProgram, width, height, timeSeconds, strength);
    }

    private void runFullscreenPass(ShaderProgram program, int width, int height, float timeSeconds, float filterStrength) {
        if (program == null || !program.isValid()) {
            return;
        }
        int prevProgram = GL11.glGetInteger(GL20.GL_CURRENT_PROGRAM);
        int prevVao = GL11.glGetInteger(GL30.GL_VERTEX_ARRAY_BINDING);
        boolean depthWasEnabled = GL11.glIsEnabled(GL11.GL_DEPTH_TEST);

        try {
            GL11.glDisable(GL11.GL_DEPTH_TEST);
            program.bind();
            program.setUniform1i("colortex0", 0);
            program.setUniform2f("viewResolution", (float) width, (float) height);
            program.setUniform1f("frameTimeCounter", timeSeconds);
            program.setUniform1f("uExposure", ModdyOptiConfig.get().shaderExposure);
            program.setUniform1f("uSaturation", ModdyOptiConfig.get().shaderSaturation);
            if (filterStrength > 0.0f) {
                program.setUniform1f("uFilterStrength", filterStrength);
            }

            GL30.glBindVertexArray(dummyVao);
            GL11.glDrawArrays(GL11.GL_TRIANGLES, 0, 3);
        } catch (Throwable t) {
            ModdyOpti.LOGGER.error("[ModdyOpti] Runtime post-process error, disabling pass: {}", t.getMessage());
            if (program == finalProgram) {
                disable();
            } else {
                textureFilterCompileFailed = true;
            }
        } finally {
            GL30.glBindVertexArray(prevVao);
            GL20.glUseProgram(prevProgram);
            if (depthWasEnabled) {
                GL11.glEnable(GL11.GL_DEPTH_TEST);
            }
        }
    }

    private void ensureVao() {
        if (dummyVao == 0) {
            dummyVao = GL30.glGenVertexArrays();
        }
    }

    public void disable() {
        if (finalProgram != null) {
            finalProgram.close();
            finalProgram = null;
        }
    }

    private static String readResource(String path) {
        try (InputStream in = PostProcessPipeline.class.getClassLoader().getResourceAsStream(path)) {
            return in != null ? new String(in.readAllBytes(), StandardCharsets.UTF_8) : null;
        } catch (IOException e) {
            return null;
        }
    }
}
