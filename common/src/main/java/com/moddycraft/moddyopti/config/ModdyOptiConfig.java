package com.moddycraft.moddyopti.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.moddycraft.moddyopti.ModdyOpti;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Persistent JSON configuration stored at config/moddyopti.json.
 * Easily readable and pre-configurable by ModdyLauncher.
 */
public final class ModdyOptiConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static ModdyOptiConfig instance = new ModdyOptiConfig();
    private static Path configPath = Path.of("config", "moddyopti.json");

    // Branding & UI (ModdyLauncher orange M + dark buttons)
    public boolean customBranding = true;
    // Automatically yield button/logo overrides when an active Texture Pack customizes them
    public boolean respectResourcePackGui = true;

    // Performance optimizations
    public boolean entityCulling = true;
    public int entityCullingMaxDistance = 64;
    public boolean blockEntityCulling = true;
    public boolean particleOptimization = true;
    public int maxParticles = 1500;
    public int particleMaxDistance = 48;
    public boolean optimizeChunkStateChanges = true;
    // Chunk loading mode: 0 = Vanilla, 1 = Fluida (prioritized), 2 = Agresiva (throttled distant builds)
    public int chunkLoadingMode = 1;
    // Block transparency (leaves/glass fancy cutout vs fast opaque culling)
    public boolean allowBlockTransparency = true;

    // Shaders & Screen Texture Filter (0 = OFF, 1 = Sutil, 2 = Vívido)
    public boolean shadersEnabled = false;
    public String activeShaderPack = "";
    public float shaderExposure = 1.0f;
    public float shaderSaturation = 1.0f;
    public int textureFilterMode = 0;

    // Brightness boost (0.0 to 1.20 -> up to +20% above vanilla max 1.0)
    public float brightness = 1.0f;

    // Dynamic Lights (0 = OFF, 1 = FAST, 2 = FANCY) & 3D Luminous Held Items
    public boolean dynamicLights = true;
    public int dynamicLightsMode = 2;
    public int dynamicLightsRange = 15;
    public boolean render3DLuminousItems = true;

    // OptiFine-style extras & details
    public boolean smoothZoom = true;
    public float zoomFovDivisor = 4.0f;
    public boolean dynamicFov = true;
    public boolean showFps = true;
    public boolean showCoords = false;
    public boolean fogEnabled = true;
    public boolean renderWeather = true;
    public boolean renderClouds = true;
    public boolean renderSky = true;
    public boolean renderVignette = true;
    public boolean connectedTextures = true;
    public boolean customCapesAndSkins = true;

    public static ModdyOptiConfig get() {
        return instance;
    }

    public static void load(Path path) {
        configPath = path;
        if (Files.exists(path)) {
            try (Reader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
                ModdyOptiConfig loaded = GSON.fromJson(reader, ModdyOptiConfig.class);
                if (loaded != null) {
                    instance = loaded;
                }
            } catch (Exception e) {
                ModdyOpti.LOGGER.warn("[ModdyOpti] Failed to read {}, using defaults: {}", path, e.getMessage());
                instance = new ModdyOptiConfig();
            }
        }
        save();
    }

    public static void save() {
        try {
            Path parent = configPath.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            try (Writer writer = Files.newBufferedWriter(configPath, StandardCharsets.UTF_8)) {
                GSON.toJson(instance, writer);
            }
        } catch (IOException e) {
            ModdyOpti.LOGGER.error("[ModdyOpti] Failed to save config to {}", configPath, e);
        }
    }
}
