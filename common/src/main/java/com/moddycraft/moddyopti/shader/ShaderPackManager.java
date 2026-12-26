package com.moddycraft.moddyopti.shader;

import com.moddycraft.moddyopti.ModdyOpti;
import com.moddycraft.moddyopti.config.ModdyOptiConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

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
 * Manages discovery, loading, hot-reloading, and safe fallback of OptiFine/Iris-style shaderpacks
 * located in the game's shaderpacks/ directory (.zip archives and unpacked folders).
 */
public final class ShaderPackManager {
    public static final String BUILTIN_PACK_NAME = "ModdyOpti Built-in";
    private static final String[] STANDARD_STAGES = {
            "gbuffers_terrain",
            "gbuffers_entities",
            "gbuffers_water",
            "composite",
            "final"
    };

    private static final ShaderPackManager INSTANCE = new ShaderPackManager();

    private Path shaderPacksDir = Path.of("shaderpacks");
    private final List<ShaderPackInfo> availablePacks = new ArrayList<>();
    private final Map<String, String> loadedStageSources = new LinkedHashMap<>();
    private final PostProcessPipeline pipeline = new PostProcessPipeline();

    private volatile boolean pendingCompile = false;
    private String lastStatusMessage = "Vanilla (Shaders desactivados)";
    private boolean hasError = false;

    private ShaderPackManager() {
    }

    public static ShaderPackManager getInstance() {
        return INSTANCE;
    }

    public void init(Path shaderPacksDirectory) {
        this.shaderPacksDir = shaderPacksDirectory;
        try {
            Files.createDirectories(shaderPacksDir);
        } catch (IOException e) {
            ModdyOpti.LOGGER.warn("[ModdyOpti] Could not create shaderpacks directory: {}", e.getMessage());
        }
        scanShaderPacks();
        if (ModdyOptiConfig.get().shadersEnabled && !ModdyOptiConfig.get().activeShaderPack.isEmpty()) {
            loadPackSources(ModdyOptiConfig.get().activeShaderPack);
        }
    }

    public Path getShaderPacksDir() {
        return shaderPacksDir;
    }

    public List<ShaderPackInfo> getAvailablePacks() {
        return Collections.unmodifiableList(availablePacks);
    }

    public PostProcessPipeline getPipeline() {
        return pipeline;
    }

    public String getLastStatusMessage() {
        return lastStatusMessage;
    }

    public boolean hasError() {
        return hasError;
    }

    public void scanShaderPacks() {
        availablePacks.clear();
        if (!Files.isDirectory(shaderPacksDir)) {
            return;
        }
        try (DirectoryStream<Path> stream = Files.newDirectoryStream(shaderPacksDir)) {
            for (Path entry : stream) {
                String name = entry.getFileName().toString();
                if (Files.isDirectory(entry)) {
                    availablePacks.add(new ShaderPackInfo(name, entry, false));
                } else if (name.toLowerCase().endsWith(".zip")) {
                    availablePacks.add(new ShaderPackInfo(name, entry, true));
                }
            }
        } catch (IOException e) {
            ModdyOpti.LOGGER.warn("[ModdyOpti] Failed to scan shaderpacks/: {}", e.getMessage());
        }
    }

    public void reloadActiveShader(Minecraft mc) {
        ModdyOptiConfig cfg = ModdyOptiConfig.get();
        if (!cfg.shadersEnabled || cfg.activeShaderPack == null || cfg.activeShaderPack.isEmpty()) {
            pipeline.disable();
            loadedStageSources.clear();
            pendingCompile = false;
            hasError = false;
            lastStatusMessage = "Vanilla (Shaders desactivados)";
            notifyPlayer(mc, "[ModdyOpti] Shaders desactivados (Vanilla).");
            return;
        }

        scanShaderPacks();
        boolean loaded = loadPackSources(cfg.activeShaderPack);
        if (!loaded) {
            fallbackToVanilla(mc, "No se pudo leer el shaderpack: " + cfg.activeShaderPack);
            return;
        }
        pendingCompile = true;
        notifyPlayer(mc, "[ModdyOpti] Recargando shaderpack: " + cfg.activeShaderPack);
    }

    /**
     * Called on the render thread (with active OpenGL context) to compile pending shaders safely.
     */
    public void compilePendingOnRenderThread(Minecraft mc) {
        if (!pendingCompile) {
            return;
        }
        pendingCompile = false;

        String finalVsh = loadedStageSources.get("final.vsh");
        String finalFsh = loadedStageSources.get("final.fsh");
        if (finalVsh == null || finalFsh == null) {
            // Fall back to built-in pass-through post-process if pack only defines gbuffers
            finalVsh = readBuiltinResource("assets/moddyopti/shaders/builtin/final.vsh");
            finalFsh = readBuiltinResource("assets/moddyopti/shaders/builtin/final.fsh");
        }

        if (finalVsh == null || finalFsh == null) {
            fallbackToVanilla(mc, "Faltan shaders final.vsh / final.fsh");
            return;
        }

        String error = pipeline.compileFinalProgram(ModdyOptiConfig.get().activeShaderPack, finalVsh, finalFsh);
        if (error != null) {
            fallbackToVanilla(mc, "Error GLSL: " + truncate(error, 96));
        } else {
            hasError = false;
            lastStatusMessage = "Activo: " + ModdyOptiConfig.get().activeShaderPack
                    + " (" + (loadedStageSources.size() / 2) + " etapas)";
        }
    }

    private boolean loadPackSources(String packName) {
        loadedStageSources.clear();

        if (BUILTIN_PACK_NAME.equals(packName)) {
            String vsh = readBuiltinResource("assets/moddyopti/shaders/builtin/final.vsh");
            String fsh = readBuiltinResource("assets/moddyopti/shaders/builtin/final.fsh");
            if (vsh != null && fsh != null) {
                loadedStageSources.put("final.vsh", vsh);
                loadedStageSources.put("final.fsh", fsh);
                pendingCompile = true;
                return true;
            }
            return false;
        }

        ShaderPackInfo target = availablePacks.stream()
                .filter(p -> p.name().equals(packName))
                .findFirst()
                .orElse(null);
        if (target == null) {
            return false;
        }

        try {
            if (target.isZip()) {
                readFromZip(target.path());
            } else {
                readFromDirectory(target.path());
            }
            pendingCompile = true;
            return !loadedStageSources.isEmpty();
        } catch (IOException e) {
            ModdyOpti.LOGGER.error("[ModdyOpti] Error reading shaderpack '{}': {}", packName, e.getMessage());
            return false;
        }
    }

    private void readFromDirectory(Path dir) throws IOException {
        Path shadersSub = Files.isDirectory(dir.resolve("shaders")) ? dir.resolve("shaders") : dir;
        for (String stage : STANDARD_STAGES) {
            Path vsh = shadersSub.resolve(stage + ".vsh");
            Path fsh = shadersSub.resolve(stage + ".fsh");
            if (Files.isRegularFile(vsh)) {
                loadedStageSources.put(stage + ".vsh", Files.readString(vsh, StandardCharsets.UTF_8));
            }
            if (Files.isRegularFile(fsh)) {
                loadedStageSources.put(stage + ".fsh", Files.readString(fsh, StandardCharsets.UTF_8));
            }
        }
    }

    private void readFromZip(Path zipPath) throws IOException {
        try (ZipFile zip = new ZipFile(zipPath.toFile())) {
            for (String stage : STANDARD_STAGES) {
                for (String ext : new String[]{".vsh", ".fsh"}) {
                    String fileName = stage + ext;
                    ZipEntry entry = zip.getEntry("shaders/" + fileName);
                    if (entry == null) {
                        entry = zip.getEntry(fileName);
                    }
                    if (entry != null) {
                        try (InputStream in = zip.getInputStream(entry)) {
                            loadedStageSources.put(fileName, new String(in.readAllBytes(), StandardCharsets.UTF_8));
                        }
                    }
                }
            }
        }
    }

    private void fallbackToVanilla(Minecraft mc, String reason) {
        pipeline.disable();
        hasError = true;
        lastStatusMessage = "Fallback Vanilla: " + reason;
        ModdyOptiConfig.get().shadersEnabled = false;
        ModdyOptiConfig.save();
        ModdyOpti.LOGGER.warn("[ModdyOpti] Reverting to vanilla rendering: {}", reason);
        notifyPlayer(mc, "[ModdyOpti] " + reason + " -> Volviendo a Vanilla.");
    }

    private static void notifyPlayer(Minecraft mc, String message) {
        if (mc != null && mc.gui != null) {
            mc.execute(() -> {
                if (mc.gui != null) {
                    mc.gui.setOverlayMessage(Component.literal(message), false);
                }
            });
        }
    }

    private static String readBuiltinResource(String path) {
        try (InputStream in = ShaderPackManager.class.getClassLoader().getResourceAsStream(path)) {
            if (in == null) return null;
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            return null;
        }
    }

    private static String truncate(String s, int max) {
        return s.length() <= max ? s : s.substring(0, max) + "...";
    }
}
