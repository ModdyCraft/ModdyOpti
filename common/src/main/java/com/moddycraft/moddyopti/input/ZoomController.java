package com.moddycraft.moddyopti.input;

import com.moddycraft.moddyopti.config.ModdyOptiConfig;

/**
 * Smooth OptiFine-style zoom controller with dynamic mouse wheel adjustment.
 */
public final class ZoomController {
    private static final float MIN_DIVISOR = 1.5f;
    private static final float MAX_DIVISOR = 16.0f;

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
            currentDivisor += (targetDivisor - currentDivisor) * 0.35f;
            if (Math.abs(targetDivisor - currentDivisor) < 0.01f) {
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
     * Adjusts zoom magnification when scrolling the mouse wheel while holding the zoom key.
     *
     * @return true if the scroll event was consumed by the zoom controller.
     */
    public static boolean onMouseScroll(double verticalDelta) {
        if (!zooming || verticalDelta == 0.0) {
            return false;
        }
        float factor = verticalDelta > 0 ? 1.15f : (1.0f / 1.15f);
        userZoomLevel = clamp(userZoomLevel * factor, MIN_DIVISOR, MAX_DIVISOR);
        return true;
    }

    public static float applyZoomToFov(float baseFov) {
        if (currentDivisor <= 1.001f) {
            return baseFov;
        }
        return Math.max(5.0f, baseFov / currentDivisor);
    }

    private static float clamp(float v, float min, float max) {
        return Math.max(min, Math.min(max, v));
    }
}
