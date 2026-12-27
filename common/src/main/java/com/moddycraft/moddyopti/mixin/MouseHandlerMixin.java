package com.moddycraft.moddyopti.mixin;

import com.moddycraft.moddyopti.utilities.ZoomEngine;
import net.minecraft.client.MouseHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MouseHandler.class)
public abstract class MouseHandlerMixin {

    @Shadow
    private double accumulatedDX;

    @Shadow
    private double accumulatedDY;

    @Inject(method = "onScroll", at = @At("HEAD"), cancellable = true)
    private void moddyopti$zoomScroll(long window, double horizontal, double vertical, CallbackInfo ci) {
        if (ZoomEngine.onMouseScroll(vertical)) {
            ci.cancel();
        }
    }

    @Inject(method = "turnPlayer", at = @At("HEAD"))
    private void moddyopti$zoomSensitivity(double movementTime, CallbackInfo ci) {
        if (ZoomEngine.isZooming()) {
            double mult = ZoomEngine.getSensitivityMultiplier();
            this.accumulatedDX *= mult;
            this.accumulatedDY *= mult;
        }
    }
}
