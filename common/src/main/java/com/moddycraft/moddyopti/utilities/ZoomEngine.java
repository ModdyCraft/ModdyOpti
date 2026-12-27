package com.moddycraft.moddyopti.utilities;

import com.moddycraft.moddyopti.profile.ModdyProfile;
import com.moddycraft.moddyopti.profile.ProfileManager;

/**
 * Smooth progressive Zoom engine with mouse-wheel level adjustment
 * and proportional sensitivity / smooth-camera damping.
 */
public final class ZoomEngine {
    private static final float MIN_DIVISOR = 1.5f;
    private static final float MAX_DIVISOR = 12.0f;

    private static boolean zooming = false;
    private static float targetDivisor = 1.0f;
    private static float currentDivisor = 1.0f;
    private static float activeUserDivisor = 4.0f;

    private ZoomEngine() {
    }

    public static void tick(boolean keyHeld) {
        ModdyProfile.UtilitySettings util = ProfileManager.get().utilities;
        if (keyHeld && !zooming) {
            activeUserDivisor = clamp(util.zoomDivisor, MIN_DIVISOR, MAX_DIVISOR);
        }
        zooming = keyHeld;
        targetDivisor = zooming ? activeUserDivisor : 1.0f;

        if (util.smoothZoom) {
            currentDivisor += (targetDivisor - currentDivisor) * 0.22f;
            if (Math.abs(targetDivisor - currentDivisor) < 0.015f) {
                currentDivisor = targetDivisor;
            }
        } else {
            currentDivisor = targetDivisor;
        }
    }

    public static boolean isZooming() {
        return zooming || currentDivisor > 1.02f;
    }

    public static boolean onMouseScroll(double verticalDelta) {
        if (!zooming || verticalDelta == 0.0) {
            return false;
        }
        float factor = verticalDelta > 0 ? 1.12f : (1.0f / 1.12f);
        activeUserDivisor = clamp(activeUserDivisor * factor, MIN_DIVISOR, MAX_DIVISOR);
        return true;
    }

    public static double getSensitivityMultiplier() {
        if (!isZooming()) {
            return 1.0;
        }
        double base = 1.0 / Math.max(1.0, currentDivisor);
        return ProfileManager.get().utilities.zoomSmoothCamera ? base * 0.85 : base;
    }

    public static float applyToFov(float baseFov) {
        if (currentDivisor <= 1.001f) {
            return baseFov;
        }
        return Math.max(8.0f, baseFov / currentDivisor);
    }

    private static float clamp(float v, float min, float max) {
        return Math.max(min, Math.min(max, v));
    }
}
