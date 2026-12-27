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

    // Performance optimizations
    public boolean entityCulling = true;
    public int entityCullingMaxDistance = 64;
    public boolean blockEntityCulling = true;
    public boolean particleOptimization = true;
    public int maxParticles = 1500;
    public int particleMaxDistance = 48;
    public boolean optimizeChunkStateChanges = true;

    // Shaders
    public boolean shadersEnabled = false;
    public String activeShaderPack = "";
    public float shaderExposure = 1.0f;
    public float shaderSaturation = 1.0f;

    // Dynamic Lights (0 = OFF, 1 = FAST, 2 = FANCY)
    public boolean dynamicLights = true;
    public int dynamicLightsMode = 2;
    public int dynamicLightsRange = 15;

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
