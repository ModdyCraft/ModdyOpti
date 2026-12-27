package com.moddycraft.moddyopti.shaders;

import com.moddycraft.moddyopti.ModdyOpti;
import org.lwjgl.opengl.GL20;

/**
 * Safe OpenGL GLSL shader program wrapper. Logs compilation/link errors without crashing Minecraft.
 */
public final class ShaderProgram implements AutoCloseable {
    private final String name;
    private int programId;
    private boolean valid;
    private String lastError;

    private ShaderProgram(String name, int programId, boolean valid, String lastError) {
        this.name = name;
        this.programId = programId;
        this.valid = valid;
        this.lastError = lastError;
    }

    public static ShaderProgram compile(String name, String vshSrc, String fshSrc) {
        int vsh = 0, fsh = 0, prog = 0;
        try {
            vsh = compileStage(GL20.GL_VERTEX_SHADER, vshSrc, name + ".vsh");
            fsh = compileStage(GL20.GL_FRAGMENT_SHADER, fshSrc, name + ".fsh");
            prog = GL20.glCreateProgram();
            GL20.glAttachShader(prog, vsh);
            GL20.glAttachShader(prog, fsh);
            GL20.glLinkProgram(prog);

            if (GL20.glGetProgrami(prog, GL20.GL_LINK_STATUS) == GL20.GL_FALSE) {
                throw new IllegalStateException("Link error: " + GL20.glGetProgramInfoLog(prog, 4096));
            }
            GL20.glDetachShader(prog, vsh);
            GL20.glDetachShader(prog, fsh);
            GL20.glDeleteShader(vsh);
            GL20.glDeleteShader(fsh);
            return new ShaderProgram(name, prog, true, "");
        } catch (Throwable t) {
            if (vsh != 0) GL20.glDeleteShader(vsh);
            if (fsh != 0) GL20.glDeleteShader(fsh);
            if (prog != 0) GL20.glDeleteProgram(prog);
            String msg = t.getMessage() != null ? t.getMessage() : t.getClass().getSimpleName();
            ModdyOpti.LOGGER.error("[ModdyOpti] Shader '{}' failed: {}", name, msg);
            return new ShaderProgram(name, 0, false, msg);
        }
    }

    private static int compileStage(int type, String src, String label) {
        int id = GL20.glCreateShader(type);
        GL20.glShaderSource(id, src);
        GL20.glCompileShader(id);
        if (GL20.glGetShaderi(id, GL20.GL_COMPILE_STATUS) == GL20.GL_FALSE) {
            String log = GL20.glGetShaderInfoLog(id, 4096);
            GL20.glDeleteShader(id);
            throw new IllegalStateException("Compile error in " + label + ": " + log);
        }
        return id;
    }

    public boolean isValid() {
        return valid && programId != 0;
    }

    public String getLastError() {
        return lastError;
    }

    public void bind() {
        if (isValid()) GL20.glUseProgram(programId);
    }

    public void set1i(String name, int v) {
        int loc = GL20.glGetUniformLocation(programId, name);
        if (loc >= 0) GL20.glUniform1i(loc, v);
    }

    public void set1f(String name, float v) {
        int loc = GL20.glGetUniformLocation(programId, name);
        if (loc >= 0) GL20.glUniform1f(loc, v);
    }

    public void set2f(String name, float x, float y) {
        int loc = GL20.glGetUniformLocation(programId, name);
        if (loc >= 0) GL20.glUniform2f(loc, x, y);
    }

    @Override
    public void close() {
        if (programId != 0) {
            GL20.glDeleteProgram(programId);
            programId = 0;
        }
        valid = false;
    }
}
