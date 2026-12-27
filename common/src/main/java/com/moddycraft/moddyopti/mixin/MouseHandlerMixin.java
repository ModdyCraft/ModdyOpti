package com.moddycraft.moddyopti.mixin;

import com.moddycraft.moddyopti.input.ZoomController;
import net.minecraft.client.MouseHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Handles mouse-wheel zoom adjustment and scales mouse turn sensitivity while zoomed
 * to prevent dizziness / motion sickness.
 */
@Mixin(MouseHandler.class)
public abstract class MouseHandlerMixin {

    @Shadow
    private double accumulatedDX;

    @Shadow
    private double accumulatedDY;

    @Inject(method = "onScroll", at = @At("HEAD"), cancellable = true)
    private void moddyopti$handleZoomScroll(long window, double horizontal, double vertical, CallbackInfo ci) {
        if (ZoomController.onMouseScroll(vertical)) {
            ci.cancel();
        }
    }

    @Inject(method = "turnPlayer", at = @At("HEAD"))
    private void moddyopti$scaleZoomSensitivity(double movementTime, CallbackInfo ci) {
        if (ZoomController.isZooming()) {
            double mult = ZoomController.getSensitivityMultiplier();
            this.accumulatedDX *= mult;
            this.accumulatedDY *= mult;
        }
    }
}
