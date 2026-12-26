package com.moddycraft.moddyopti.mixin;

import com.moddycraft.moddyopti.input.ZoomController;
import net.minecraft.client.MouseHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Intercepts mouse wheel scrolling while zooming to dynamically adjust zoom magnification.
 */
@Mixin(MouseHandler.class)
public abstract class MouseHandlerMixin {

    @Inject(method = "onScroll", at = @At("HEAD"), cancellable = true)
    private void moddyopti$handleZoomScroll(long window, double horizontal, double vertical, CallbackInfo ci) {
        if (ZoomController.onMouseScroll(vertical)) {
            ci.cancel();
        }
    }
}
