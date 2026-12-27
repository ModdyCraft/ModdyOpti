package com.moddycraft.moddyopti.input;

import com.moddycraft.moddyopti.config.ModdyOptiConfig;

/**
 * Smooth, anti-motion-sickness OptiFine-style zoom controller.
 * Scales mouse sensitivity proportionally to zoom level and uses gentle damping.
 */
public final class ZoomController {
    private static final float MIN_DIVISOR = 1.5f;
    private static final float MAX_DIVISOR = 12.0f;

    private static boolean zooming = false;
    private static float targetDivisor = 1.0f;
    private static float currentDivisor = 1.0f;
    private static float userZoomLevel = 4.0f;

    private ZoomController() {
    }

    public static void tick(boolean keyDown) {
        if (keyDown && !zooming) {
            userZoomLevel = clamp(ModdyOptiConfig.get().zoomFovDivisor, MIN_DIVISOR, MAX_DIVISOR);
        }
        zooming = keyDown;
        targetDivisor = zooming ? userZoomLevel : 1.0f;

        if (ModdyOptiConfig.get().smoothZoom) {
            // Gentle critically-damped lerp to avoid sudden snapping or nausea
            currentDivisor += (targetDivisor - currentDivisor) * 0.20f;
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

    /**
     * Scales mouse sensitivity inversely with zoom magnification so camera turning stays steady.
     */
    public static double getSensitivityMultiplier() {
        if (!isZooming()) {
            return 1.0;
        }
        return 1.0 / Math.max(1.0, currentDivisor);
    }

    public static boolean onMouseScroll(double verticalDelta) {
        if (!zooming || verticalDelta == 0.0) {
            return false;
        }
        float factor = verticalDelta > 0 ? 1.12f : (1.0f / 1.12f);
        userZoomLevel = clamp(userZoomLevel * factor, MIN_DIVISOR, MAX_DIVISOR);
        return true;
    }

    public static float applyZoomToFov(float baseFov) {
        if (currentDivisor <= 1.001f) {
            return baseFov;
        }
        return Math.max(8.0f, baseFov / currentDivisor);
    }

    private static float clamp(float v, float min, float max) {
        return Math.max(min, Math.min(max, v));
    }
}
