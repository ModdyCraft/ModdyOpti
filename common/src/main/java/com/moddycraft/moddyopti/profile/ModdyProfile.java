package com.moddycraft.moddyopti.profile;

import org.lwjgl.glfw.GLFW;

/**
 * Versioned, human-readable sync profile stored at config/moddyopti-profile.json.
 * Designed for direct reading and writing by ModdyLauncher per instance.
 */
public final class ModdyProfile {
    public int schemaVersion = 1;
    public ProfilePreset preset = ProfilePreset.BALANCED;

    public GeneralSettings general = new GeneralSettings();
    public QualitySettings quality = new QualitySettings();
    public UtilitySettings utilities = new UtilitySettings();
    public PerformanceSettings performance = new PerformanceSettings();
    public ShaderSettings shaders = new ShaderSettings();
    public KeybindSettings keybinds = new KeybindSettings();
    public HardwareInfo hardware = new HardwareInfo();

    public static final class GeneralSettings {
        public boolean fullscreen = false;
        public int fpsLimit = 120;
        public boolean vsync = false;
        public int renderDistance = 12;
        public int simulationDistance = 8;
    }

    public static final class QualitySettings {
        // 0 = OFF, 1 = FAST, 2 = FANCY
        public int clouds = 2;
        // 0 = MINIMAL, 1 = DECREASED, 2 = ALL
        public int particles = 2;
        public boolean entityShadows = true;
        public boolean waterLavaAnimations = true;
        public boolean smoothLighting = true;
        public boolean fogEnabled = true;
        public boolean customSkies = true;
        public boolean customLoadingScreen = true;
    }

    public static final class UtilitySettings {
        public boolean smoothZoom = true;
        public boolean zoomSmoothCamera = true;
        public float zoomDivisor = 4.0f;
        // 0 = OFF, 1 = FAST, 2 = FANCY
        public int dynamicLights = 2;
        public boolean connectedTextures = true;
        public boolean emissiveTextures = true;
        public boolean minimalistHud = true;
        public boolean hudShowFps = true;
        public boolean hudShowOnePercentLow = true;
        public boolean hudShowRam = true;
        public boolean hudShowCoords = true;
    }

    public static final class PerformanceSettings {
        public boolean entityCulling = true;
        public int entityCullingDistance = 64;
        public boolean blockEntityCulling = true;
        public boolean caveOcclusionCulling = true;
        public int maxParticles = 1500;
        public int chunkBuildThreads = Math.max(1, Runtime.getRuntime().availableProcessors() / 2);
        public int chunkQueueBudget = 128;
        public boolean dynamicResolution = false;
        public int dynamicResolutionTargetFps = 60;
        public float dynamicResolutionMinScale = 0.65f;
        public boolean autoRenderDistance = false;
        public int autoRenderDistanceMin = 6;
    }

    public static final class ShaderSettings {
        public boolean enabled = false;
        public String activePack = "";
        public float exposure = 1.0f;
        public float saturation = 1.0f;
    }

    public static final class KeybindSettings {
        public int zoomKey = GLFW.GLFW_KEY_C;
        public int menuKey = GLFW.GLFW_KEY_O;
        public int reloadShadersKey = GLFW.GLFW_KEY_R;
    }

    public static final class HardwareInfo {
        public boolean autoDetected = false;
        public String detectedTier = "UNSET";
        public int cpuThreads = Runtime.getRuntime().availableProcessors();
        public long maxRamMb = Runtime.getRuntime().maxMemory() / (1024L * 1024L);
        public String gpuVendor = "UNKNOWN";
        public String gpuRenderer = "UNKNOWN";
    }
}
