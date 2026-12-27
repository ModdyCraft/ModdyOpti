package com.moddycraft.moddyopti.shaders;

import com.moddycraft.moddyopti.ModdyOpti;
import com.moddycraft.moddyopti.compat.CompatDetector;
import com.moddycraft.moddyopti.profile.ModdyProfile;
import com.moddycraft.moddyopti.profile.ProfileManager;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL30;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

/**
 * Shader pack bridge: scans shaderpacks/ (.zip & folders), loads OptiFine/Iris stages
 * (gbuffers_terrain, gbuffers_entities, gbuffers_water, composite, final), hot-reloads safely,
 * and falls back to vanilla on GLSL error. Yields cleanly to Iris if Iris is installed.
 */
public final class ShaderBridge {
    public static final String BUILTIN_PACK = "ModdyOpti Built-in";
    private static final String[] STAGES = {
            "gbuffers_terrain", "gbuffers_entities", "gbuffers_water", "composite", "final"
    };
    private static final ShaderBridge INSTANCE = new ShaderBridge();

    private Path shaderPacksDir = Path.of("shaderpacks");
    private final List<ShaderPackEntry> packs = new ArrayList<>();
    private final Map<String, String> stageSources = new LinkedHashMap<>();

    private ShaderProgram finalProgram;
    private int dummyVao = 0;
    private volatile boolean pendingCompile = false;
    private String statusText = "Vanilla";

    private ShaderBridge() {
    }

    public static ShaderBridge getInstance() {
        return INSTANCE;
    }

    public void init(Path dir) {
        this.shaderPacksDir = dir;
        try {
            Files.createDirectories(shaderPacksDir);
        } catch (IOException e) {
            ModdyOpti.LOGGER.warn("[ModdyOpti] Could not create shaderpacks dir: {}", e.getMessage());
        }
        scan();
        ModdyProfile.ShaderSettings cfg = ProfileManager.get().shaders;
        if (cfg.enabled && cfg.activePack != null && !cfg.activePack.isEmpty()) {
            loadSources(cfg.activePack);
        }
    }

    public Path getShaderPacksDir() {
        return shaderPacksDir;
    }

    public List<ShaderPackEntry> getPacks() {
        return Collections.unmodifiableList(packs);
    }

    public String getStatusText() {
        return CompatDetector.isIrisLoaded() ? "Managed by Iris" : statusText;
    }

    public void scan() {
        packs.clear();
        if (!Files.isDirectory(shaderPacksDir)) return;
        try (DirectoryStream<Path> stream = Files.newDirectoryStream(shaderPacksDir)) {
            for (Path entry : stream) {
                String name = entry.getFileName().toString();
                if (Files.isDirectory(entry)) {
                    packs.add(new ShaderPackEntry(name, entry, false));
                } else if (name.toLowerCase().endsWith(".zip")) {
                    packs.add(new ShaderPackEntry(name, entry, true));
                }
            }
        } catch (IOException e) {
            ModdyOpti.LOGGER.warn("[ModdyOpti] Failed to scan shaderpacks/: {}", e.getMessage());
        }
    }

    public void reload(Minecraft mc) {
        if (CompatDetector.isIrisLoaded()) {
            notifyPlayer(mc, Component.literal("[ModdyOpti] Shaders managed by Iris."));
            return;
        }
        ModdyProfile.ShaderSettings cfg = ProfileManager.get().shaders;
        if (!cfg.enabled || cfg.activePack == null || cfg.activePack.isEmpty()) {
            disableProgram();
            stageSources.clear();
            pendingCompile = false;
            statusText = "Vanilla";
            notifyPlayer(mc, Component.literal("[ModdyOpti] Shaders disabled (Vanilla)."));
            return;
        }
        scan();
        if (!loadSources(cfg.activePack)) {
            fallback(mc, "Failed to read pack: " + cfg.activePack);
            return;
        }
        pendingCompile = true;
        notifyPlayer(mc, Component.literal("[ModdyOpti] Reloading shader: " + cfg.activePack));
    }

    public void onRenderFrame(Minecraft mc, int width, int height) {
        if (CompatDetector.isIrisLoaded()) {
            return;
        }
        if (pendingCompile) {
            pendingCompile = false;
            compilePending(mc);
        }
        if (!ProfileManager.get().shaders.enabled || finalProgram == null || !finalProgram.isValid()) {
            return;
        }
        if (width <= 0 || height <= 0) return;

        int prevProg = GL11.glGetInteger(GL20.GL_CURRENT_PROGRAM);
        int prevVao = GL11.glGetInteger(GL30.GL_VERTEX_ARRAY_BINDING);
        boolean depth = GL11.glIsEnabled(GL11.GL_DEPTH_TEST);
        try {
            GL11.glDisable(GL11.GL_DEPTH_TEST);
            finalProgram.bind();
            finalProgram.set1i("colortex0", 0);
            finalProgram.set2f("viewResolution", (float) width, (float) height);
            finalProgram.set1f("frameTimeCounter", System.nanoTime() / 1_000_000_000.0f);
            finalProgram.set1f("uExposure", ProfileManager.get().shaders.exposure);
            finalProgram.set1f("uSaturation", ProfileManager.get().shaders.saturation);
            GL30.glBindVertexArray(dummyVao);
            GL11.glDrawArrays(GL11.GL_TRIANGLES, 0, 3);
        } catch (Throwable t) {
            ModdyOpti.LOGGER.error("[ModdyOpti] Runtime shader error: {}", t.getMessage());
            disableProgram();
        } finally {
            GL30.glBindVertexArray(prevVao);
            GL20.glUseProgram(prevProg);
            if (depth) GL11.glEnable(GL11.GL_DEPTH_TEST);
        }
    }

    private void compilePending(Minecraft mc) {
        String vsh = stageSources.get("final.vsh");
        String fsh = stageSources.get("final.fsh");
        if (vsh == null || fsh == null) {
            vsh = readBuiltin("assets/moddyopti/shaders/builtin/final.vsh");
            fsh = readBuiltin("assets/moddyopti/shaders/builtin/final.fsh");
        }
        if (vsh == null || fsh == null) {
            fallback(mc, "Missing final.vsh/final.fsh");
            return;
        }
        disableProgram();
        ShaderProgram compiled = ShaderProgram.compile(ProfileManager.get().shaders.activePack, vsh, fsh);
        if (!compiled.isValid()) {
            fallback(mc, compiled.getLastError());
            return;
        }
        finalProgram = compiled;
        if (dummyVao == 0) dummyVao = GL30.glGenVertexArrays();
        statusText = ProfileManager.get().shaders.activePack;
    }

    private boolean loadSources(String packName) {
        stageSources.clear();
        if (BUILTIN_PACK.equals(packName)) {
            String vsh = readBuiltin("assets/moddyopti/shaders/builtin/final.vsh");
            String fsh = readBuiltin("assets/moddyopti/shaders/builtin/final.fsh");
            if (vsh != null && fsh != null) {
                stageSources.put("final.vsh", vsh);
                stageSources.put("final.fsh", fsh);
                pendingCompile = true;
                return true;
            }
            return false;
        }
        ShaderPackEntry target = packs.stream().filter(p -> p.name().equals(packName)).findFirst().orElse(null);
        if (target == null) return false;
        try {
            if (target.isZip()) {
                try (ZipFile zip = new ZipFile(target.path().toFile())) {
                    for (String stage : STAGES) {
                        for (String ext : new String[]{".vsh", ".fsh"}) {
                            String fn = stage + ext;
                            ZipEntry e = zip.getEntry("shaders/" + fn);
                            if (e == null) e = zip.getEntry(fn);
                            if (e != null) {
                                try (InputStream in = zip.getInputStream(e)) {
                                    stageSources.put(fn, new String(in.readAllBytes(), StandardCharsets.UTF_8));
                                }
                            }
                        }
                    }
                }
            } else {
                Path sub = Files.isDirectory(target.path().resolve("shaders")) ? target.path().resolve("shaders") : target.path();
                for (String stage : STAGES) {
                    for (String ext : new String[]{".vsh", ".fsh"}) {
                        Path p = sub.resolve(stage + ext);
                        if (Files.isRegularFile(p)) {
                            stageSources.put(stage + ext, Files.readString(p, StandardCharsets.UTF_8));
                        }
                    }
                }
            }
            pendingCompile = true;
            return !stageSources.isEmpty();
        } catch (IOException e) {
            ModdyOpti.LOGGER.error("[ModdyOpti] Error loading shaderpack '{}': {}", packName, e.getMessage());
            return false;
        }
    }

    private void fallback(Minecraft mc, String reason) {
        disableProgram();
        statusText = "Vanilla (Error)";
        ProfileManager.get().shaders.enabled = false;
        ProfileManager.save();
        ModdyOpti.LOGGER.warn("[ModdyOpti] Shader fallback to Vanilla: {}", reason);
        notifyPlayer(mc, Component.literal("[ModdyOpti] Shader error -> reverted to Vanilla"));
    }

    private void disableProgram() {
        if (finalProgram != null) {
            finalProgram.close();
            finalProgram = null;
        }
    }

    private static void notifyPlayer(Minecraft mc, Component msg) {
        if (mc != null && mc.gui != null) {
            mc.execute(() -> {
                if (mc.gui != null) mc.gui.setOverlayMessage(msg, false);
            });
        }
    }

    private static String readBuiltin(String path) {
        try (InputStream in = ShaderBridge.class.getClassLoader().getResourceAsStream(path)) {
            return in != null ? new String(in.readAllBytes(), StandardCharsets.UTF_8) : null;
        } catch (IOException e) {
            return null;
        }
    }
}
