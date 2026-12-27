package com.moddycraft.moddyopti.profile;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.moddycraft.moddyopti.ModdyOpti;
import net.minecraft.client.CloudStatus;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.server.level.ParticleStatus;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

/**
 * Manages loading, saving, preset application, and live Minecraft Options sync
 * for config/moddyopti-profile.json.
 */
public final class ProfileManager {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static ModdyProfile profile = new ModdyProfile();
    private static Path profilePath = Path.of("config", "moddyopti-profile.json");

    private ProfileManager() {
    }

    public static ModdyProfile get() {
        return profile;
    }

    public static Path getProfilePath() {
        return profilePath;
    }

    public static void load(Path configDir) {
        profilePath = configDir.resolve("moddyopti-profile.json");
        if (Files.exists(profilePath)) {
            try (Reader reader = Files.newBufferedReader(profilePath, StandardCharsets.UTF_8)) {
                ModdyProfile loaded = GSON.fromJson(reader, ModdyProfile.class);
                if (loaded != null) {
                    profile = sanitize(loaded);
                }
            } catch (Exception e) {
                ModdyOpti.LOGGER.warn("[ModdyOpti] Failed to parse {}, restoring defaults: {}", profilePath, e.getMessage());
                profile = new ModdyProfile();
            }
        }
        save();
    }

    public static synchronized void save() {
        try {
            Path parent = profilePath.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            Path tmp = profilePath.resolveSibling("moddyopti-profile.json.tmp");
            try (Writer writer = Files.newBufferedWriter(tmp, StandardCharsets.UTF_8)) {
                GSON.toJson(profile, writer);
            }
            Files.move(tmp, profilePath, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (IOException e) {
            try (Writer writer = Files.newBufferedWriter(profilePath, StandardCharsets.UTF_8)) {
                GSON.toJson(profile, writer);
            } catch (IOException ex) {
                ModdyOpti.LOGGER.error("[ModdyOpti] Failed to write {}", profilePath, ex);
            }
        }
    }

    /**
     * Marks profile as CUSTOM when a user tweaks an individual option manually, then saves immediately.
     */
    public static void markCustomAndSave() {
        profile.preset = ProfilePreset.CUSTOM;
        save();
    }

    /**
     * Applies one of the ModdyLauncher presets, syncs to Minecraft Options, and persists immediately.
     */
    public static void applyPreset(ProfilePreset preset) {
        profile.preset = preset;
        switch (preset) {
            case MAX_FPS -> {
                profile.general.renderDistance = 8;
                profile.general.simulationDistance = 6;
                profile.general.vsync = false;
                profile.general.fpsLimit = 260;
                profile.quality.clouds = 0;
                profile.quality.particles = 0;
                profile.quality.entityShadows = false;
                profile.quality.waterLavaAnimations = false;
                profile.quality.smoothLighting = false;
                profile.quality.fogEnabled = false;
                profile.quality.customSkies = false;
                profile.utilities.dynamicLights = 0;
                profile.performance.entityCulling = true;
                profile.performance.entityCullingDistance = 48;
                profile.performance.blockEntityCulling = true;
                profile.performance.caveOcclusionCulling = true;
                profile.performance.maxParticles = 500;
                profile.performance.chunkQueueBudget = 64;
                profile.performance.dynamicResolution = true;
                profile.performance.autoRenderDistance = true;
                profile.shaders.enabled = false;
            }
            case BALANCED -> {
                profile.general.renderDistance = 12;
                profile.general.simulationDistance = 8;
                profile.general.vsync = false;
                profile.general.fpsLimit = 144;
                profile.quality.clouds = 1;
                profile.quality.particles = 1;
                profile.quality.entityShadows = true;
                profile.quality.waterLavaAnimations = true;
                profile.quality.smoothLighting = true;
                profile.quality.fogEnabled = true;
                profile.quality.customSkies = true;
                profile.utilities.dynamicLights = 1;
                profile.performance.entityCulling = true;
                profile.performance.entityCullingDistance = 64;
                profile.performance.blockEntityCulling = true;
                profile.performance.caveOcclusionCulling = true;
                profile.performance.maxParticles = 1500;
                profile.performance.chunkQueueBudget = 128;
                profile.performance.dynamicResolution = false;
                profile.performance.autoRenderDistance = false;
                profile.shaders.enabled = false;
            }
            case QUALITY -> {
                profile.general.renderDistance = 18;
                profile.general.simulationDistance = 12;
                profile.general.vsync = false;
                profile.general.fpsLimit = 144;
                profile.quality.clouds = 2;
                profile.quality.particles = 2;
                profile.quality.entityShadows = true;
                profile.quality.waterLavaAnimations = true;
                profile.quality.smoothLighting = true;
                profile.quality.fogEnabled = true;
                profile.quality.customSkies = true;
                profile.utilities.dynamicLights = 2;
                profile.performance.entityCulling = true;
                profile.performance.entityCullingDistance = 96;
                profile.performance.blockEntityCulling = true;
                profile.performance.caveOcclusionCulling = true;
                profile.performance.maxParticles = 3000;
                profile.performance.chunkQueueBudget = 256;
                profile.performance.dynamicResolution = false;
                profile.performance.autoRenderDistance = false;
            }
            case PVP -> {
                profile.general.renderDistance = 10;
                profile.general.simulationDistance = 8;
                profile.general.vsync = false;
                profile.general.fpsLimit = 260;
                profile.quality.clouds = 0;
                profile.quality.particles = 1;
                profile.quality.entityShadows = true;
                profile.quality.waterLavaAnimations = false;
                profile.quality.smoothLighting = false;
                profile.quality.fogEnabled = false;
                profile.quality.customSkies = true;
                profile.utilities.dynamicLights = 1;
                profile.utilities.minimalistHud = true;
                profile.performance.entityCulling = true;
                profile.performance.entityCullingDistance = 64;
                profile.performance.blockEntityCulling = true;
                profile.performance.dynamicResolution = false;
                profile.shaders.enabled = false;
            }
            case SURVIVAL -> {
                profile.general.renderDistance = 14;
                profile.general.simulationDistance = 10;
                profile.quality.clouds = 2;
                profile.quality.particles = 2;
                profile.quality.entityShadows = true;
                profile.quality.waterLavaAnimations = true;
                profile.quality.smoothLighting = true;
                profile.quality.fogEnabled = true;
                profile.quality.customSkies = true;
                profile.utilities.dynamicLights = 2;
                profile.utilities.connectedTextures = true;
                profile.utilities.emissiveTextures = true;
                profile.performance.entityCulling = true;
                profile.performance.blockEntityCulling = true;
                profile.performance.autoRenderDistance = true;
            }
            case SHADERS -> {
                profile.general.renderDistance = 12;
                profile.general.simulationDistance = 8;
                profile.quality.clouds = 2;
                profile.quality.particles = 2;
                profile.quality.entityShadows = true;
                profile.quality.waterLavaAnimations = true;
                profile.quality.smoothLighting = true;
                profile.quality.fogEnabled = true;
                profile.quality.customSkies = true;
                profile.utilities.dynamicLights = 2;
                profile.shaders.enabled = true;
                profile.performance.entityCulling = true;
                profile.performance.blockEntityCulling = true;
            }
            case CUSTOM -> {
                // Keep user's custom settings intact
            }
        }
        syncToMinecraftOptions();
        save();
    }

    /**
     * Pushes profile settings into Minecraft's live Options instance when available.
     */
    public static void syncToMinecraftOptions() {
        Minecraft mc = Minecraft.getInstance();
        if (mc == null || mc.options == null) {
            return;
        }
        Options opt = mc.options;
        opt.renderDistance().set(clamp(profile.general.renderDistance, 2, 32));
        opt.simulationDistance().set(clamp(profile.general.simulationDistance, 5, 32));
        opt.framerateLimit().set(clamp(profile.general.fpsLimit, 10, 260));
        opt.enableVsync().set(profile.general.vsync);
        opt.fullscreen().set(profile.general.fullscreen);
        opt.entityShadows().set(profile.quality.entityShadows);
        opt.ambientOcclusion().set(profile.quality.smoothLighting);

        CloudStatus cloudStatus = switch (profile.quality.clouds) {
            case 0 -> CloudStatus.OFF;
            case 1 -> CloudStatus.FAST;
            default -> CloudStatus.FANCY;
        };
        opt.cloudStatus().set(cloudStatus);

        ParticleStatus particleStatus = switch (profile.quality.particles) {
            case 0 -> ParticleStatus.MINIMAL;
            case 1 -> ParticleStatus.DECREASED;
            default -> ParticleStatus.ALL;
        };
        opt.particles().set(particleStatus);
    }

    private static ModdyProfile sanitize(ModdyProfile p) {
        if (p.preset == null) p.preset = ProfilePreset.BALANCED;
        if (p.general == null) p.general = new ModdyProfile.GeneralSettings();
        if (p.quality == null) p.quality = new ModdyProfile.QualitySettings();
        if (p.utilities == null) p.utilities = new ModdyProfile.UtilitySettings();
        if (p.performance == null) p.performance = new ModdyProfile.PerformanceSettings();
        if (p.shaders == null) p.shaders = new ModdyProfile.ShaderSettings();
        if (p.keybinds == null) p.keybinds = new ModdyProfile.KeybindSettings();
        if (p.hardware == null) p.hardware = new ModdyProfile.HardwareInfo();
        p.schemaVersion = 1;
        return p;
    }

    private static int clamp(int v, int min, int max) {
        return Math.max(min, Math.min(max, v));
    }
}
