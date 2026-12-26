package com.moddycraft.moddyopti.shader;

import com.moddycraft.moddyopti.ModdyOpti;
import com.moddycraft.moddyopti.config.ModdyOptiConfig;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL30;

/**
 * Lightweight OpenGL post-processing pipeline for ModdyOpti.
 * Executes safely on the render thread and restores GL state to prevent conflicts with vanilla rendering.
 */
public final class PostProcessPipeline {
    private ShaderProgram finalProgram;
    private int dummyVao = 0;

    /**
     * Compiles the active shaderpack's final pass.
     *
     * @return null on success, or the GLSL error message on failure.
     */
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

    /**
     * Applies the active post-process shader pass without breaking OpenGL state.
     */
    public void applyPostProcess(int width, int height, float timeSeconds) {
        if (!isActive() || width <= 0 || height <= 0) {
            return;
        }

        int prevProgram = GL11.glGetInteger(GL20.GL_CURRENT_PROGRAM);
        int prevVao = GL11.glGetInteger(GL30.GL_VERTEX_ARRAY_BINDING);
        boolean depthWasEnabled = GL11.glIsEnabled(GL11.GL_DEPTH_TEST);

        try {
            GL11.glDisable(GL11.GL_DEPTH_TEST);
            finalProgram.bind();
            finalProgram.setUniform1i("colortex0", 0);
            finalProgram.setUniform2f("viewResolution", (float) width, (float) height);
            finalProgram.setUniform1f("frameTimeCounter", timeSeconds);
            finalProgram.setUniform1f("uExposure", ModdyOptiConfig.get().shaderExposure);
            finalProgram.setUniform1f("uSaturation", ModdyOptiConfig.get().shaderSaturation);

            GL30.glBindVertexArray(dummyVao);
            GL11.glDrawArrays(GL11.GL_TRIANGLES, 0, 3);
        } catch (Throwable t) {
            ModdyOpti.LOGGER.error("[ModdyOpti] Runtime shader error, disabling post-process: {}", t.getMessage());
            disable();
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
}
