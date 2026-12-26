package com.moddycraft.moddyopti.optimization;

import com.moddycraft.moddyopti.config.ModdyOptiConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;

/**
 * Dynamic particle limiter and distance culler to prevent FPS drops in heavy scenes.
 */
public final class ParticleOptimizer {
    private static int estimatedActiveParticles = 0;

    private ParticleOptimizer() {
    }

    public static void onTickReset() {
        // Decay counter gently each tick as particles expire
        estimatedActiveParticles = Math.max(0, (int) (estimatedActiveParticles * 0.85f));
    }

    public static boolean shouldSkipParticle(double x, double y, double z) {
        ModdyOptiConfig cfg = ModdyOptiConfig.get();
        if (!cfg.particleOptimization) {
            return false;
        }

        if (estimatedActiveParticles >= cfg.maxParticles) {
            return true;
        }

        Minecraft mc = Minecraft.getInstance();
        if (mc.gameRenderer != null && mc.gameRenderer.getMainCamera() != null) {
            Vec3 cam = mc.gameRenderer.getMainCamera().position();
            double dx = x - cam.x;
            double dy = y - cam.y;
            double dz = z - cam.z;
            double maxDist = cfg.particleMaxDistance;
            if ((dx * dx + dy * dy + dz * dz) > (maxDist * maxDist)) {
                return true;
            }
        }

        estimatedActiveParticles++;
        return false;
    }
}
