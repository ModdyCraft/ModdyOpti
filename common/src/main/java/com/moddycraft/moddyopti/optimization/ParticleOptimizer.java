package com.moddycraft.moddyopti.optimization;

import com.moddycraft.moddyopti.config.ModdyOptiConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;

/**
 * Adaptive FPS-aware particle limiter and distance culler.
 * Automatically tightens particle budgets when FPS dips below 45 to keep frame times smooth.
 */
public final class ParticleOptimizer {
    private static int estimatedActiveParticles = 0;

    private ParticleOptimizer() {
    }

    public static void onTickReset() {
        estimatedActiveParticles = Math.max(0, (int) (estimatedActiveParticles * 0.82f));
    }

    public static boolean shouldSkipParticle(double x, double y, double z) {
        ModdyOptiConfig cfg = ModdyOptiConfig.get();
        if (!cfg.particleOptimization) {
            return false;
        }

        Minecraft mc = Minecraft.getInstance();
        int fps = mc != null ? mc.getFps() : 60;
        boolean lowFps = fps > 0 && fps < 45;

        int effectiveMax = lowFps ? Math.max(250, cfg.maxParticles / 2) : cfg.maxParticles;
        if (estimatedActiveParticles >= effectiveMax) {
            return true;
        }

        if (mc != null && mc.gameRenderer != null && mc.gameRenderer.getMainCamera() != null) {
            Vec3 cam = mc.gameRenderer.getMainCamera().position();
            double dx = x - cam.x;
            double dy = y - cam.y;
            double dz = z - cam.z;
            double maxDist = lowFps ? (cfg.particleMaxDistance * 0.65) : cfg.particleMaxDistance;
            if ((dx * dx + dy * dy + dz * dz) > (maxDist * maxDist)) {
                return true;
            }
        }

        estimatedActiveParticles++;
        return false;
    }
}
