package com.moddycraft.moddyopti.engine;

import com.moddycraft.moddyopti.ModdyOpti;
import com.moddycraft.moddyopti.profile.ModdyProfile;
import com.moddycraft.moddyopti.profile.ProfileManager;
import com.moddycraft.moddyopti.profile.ProfilePreset;
import org.lwjgl.opengl.GL11;

import java.util.Locale;

/**
 * Hardware auto-detection on first launch (CPU threads, JVM RAM, OpenGL GPU vendor/renderer).
 * Automatically selects Ultra-Light (MAX_FPS), Balanced (BALANCED), or Quality (QUALITY) baseline.
 */
public final class HardwareDetector {
    private static volatile boolean gpuProbed = false;

    private HardwareDetector() {
    }

    /**
     * Called once on the render thread when an OpenGL context is active.
     */
    public static void probeGpuOnRenderThread() {
        if (gpuProbed) {
            return;
        }
        gpuProbed = true;

        ModdyProfile profile = ProfileManager.get();
        ModdyProfile.HardwareInfo hw = profile.hardware;

        hw.cpuThreads = Math.max(1, Runtime.getRuntime().availableProcessors());
        hw.maxRamMb = Runtime.getRuntime().maxMemory() / (1024L * 1024L);

        try {
            String vendor = GL11.glGetString(GL11.GL_VENDOR);
            String renderer = GL11.glGetString(GL11.GL_RENDERER);
            hw.gpuVendor = vendor != null ? vendor : "UNKNOWN";
            hw.gpuRenderer = renderer != null ? renderer : "UNKNOWN";
        } catch (Throwable t) {
            hw.gpuVendor = "UNKNOWN";
            hw.gpuRenderer = "UNKNOWN";
        }

        String tier = classifyTier(hw.cpuThreads, hw.maxRamMb, hw.gpuVendor, hw.gpuRenderer);
        hw.detectedTier = tier;

        if (!hw.autoDetected) {
            hw.autoDetected = true;
            profile.performance.chunkBuildThreads = Math.max(1, Math.min(8, hw.cpuThreads / 2));
            ProfilePreset baseline = switch (tier) {
                case "ULTRA_LIGHT" -> ProfilePreset.MAX_FPS;
                case "QUALITY" -> ProfilePreset.QUALITY;
                default -> ProfilePreset.BALANCED;
            };
            ModdyOpti.LOGGER.info(
                    "[ModdyOpti] First-launch hardware detection: CPU={} threads, RAM={}MB, GPU='{}' ({}) -> Tier={}, Preset={}",
                    hw.cpuThreads, hw.maxRamMb, hw.gpuRenderer, hw.gpuVendor, tier, baseline);
            ProfileManager.applyPreset(baseline);
        } else {
            ProfileManager.save();
        }
    }

    private static String classifyTier(int cpuThreads, long maxRamMb, String vendor, String renderer) {
        String gpu = (vendor + " " + renderer).toLowerCase(Locale.ROOT);

        boolean integratedOrLowEnd = gpu.contains("intel")
                || gpu.contains("uhd")
                || gpu.contains("iris xe")
                || gpu.contains("vega")
                || gpu.contains("llvmpipe")
                || gpu.contains("swiftshader")
                || gpu.contains("radeon graphics")
                || cpuThreads <= 4
                || maxRamMb < 2500;

        if (integratedOrLowEnd) {
            return "ULTRA_LIGHT";
        }

        boolean highEndGpu = gpu.contains("rtx 30")
                || gpu.contains("rtx 40")
                || gpu.contains("rtx 50")
                || gpu.contains("rx 68")
                || gpu.contains("rx 69")
                || gpu.contains("rx 7")
                || gpu.contains("rx 8")
                || gpu.contains("rx 9")
                || gpu.contains("apple m3")
                || gpu.contains("apple m4");

        if (highEndGpu && cpuThreads >= 8 && maxRamMb >= 4096) {
            return "QUALITY";
        }

        return "BALANCED";
    }
}
