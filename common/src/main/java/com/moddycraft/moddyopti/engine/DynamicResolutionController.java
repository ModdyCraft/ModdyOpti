package com.moddycraft.moddyopti.engine;

import com.moddycraft.moddyopti.profile.ModdyProfile;
import com.moddycraft.moddyopti.profile.ProfileManager;
import org.lwjgl.opengl.GL11;

/**
 * Dynamic Resolution Scaling controller.
 * Lowers the 3D world viewport scale when FPS drops below targetFps while keeping HUD and text crisp at native resolution.
 */
public final class DynamicResolutionController {
    private static volatile float currentScale = 1.0f;
    private static int adjustCooldown = 0;

    private DynamicResolutionController() {
    }

    public static void tick() {
        ModdyProfile.PerformanceSettings perf = ProfileManager.get().performance;
        if (!perf.dynamicResolution) {
            currentScale = 1.0f;
            return;
        }
        if (adjustCooldown > 0) {
            adjustCooldown--;
            return;
        }
        adjustCooldown = 10; // evaluate twice per second

        int fps = FrameMetricsTracker.getFps();
        if (fps <= 0) {
            return;
        }

        int target = Math.max(30, perf.dynamicResolutionTargetFps);
        float minScale = Math.max(0.50f, Math.min(0.95f, perf.dynamicResolutionMinScale));

        if (fps < target - 5) {
            currentScale = Math.max(minScale, currentScale - 0.05f);
        } else if (fps > target + 8 && currentScale < 1.0f) {
            currentScale = Math.min(1.0f, currentScale + 0.05f);
        }
    }

    public static float getCurrentScale() {
        return ProfileManager.get().performance.dynamicResolution ? currentScale : 1.0f;
    }

    public static boolean isScaled() {
        return getCurrentScale() < 0.99f;
    }

    /**
     * Applies scaled viewport for 3D world rendering while HUD remains full-res.
     */
    public static void applyWorldViewport(int fullWidth, int fullHeight) {
        if (!isScaled() || fullWidth <= 0 || fullHeight <= 0) {
            return;
        }
        int scaledW = Math.max(64, Math.round(fullWidth * currentScale));
        int scaledH = Math.max(64, Math.round(fullHeight * currentScale));
        GL11.glViewport(0, 0, scaledW, scaledH);
    }

    public static void restoreFullViewport(int fullWidth, int fullHeight) {
        if (fullWidth > 0 && fullHeight > 0) {
            GL11.glViewport(0, 0, fullWidth, fullHeight);
        }
    }
}
