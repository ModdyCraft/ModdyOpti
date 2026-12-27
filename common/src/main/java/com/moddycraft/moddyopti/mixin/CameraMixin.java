package com.moddycraft.moddyopti.mixin;

import com.moddycraft.moddyopti.input.ZoomController;
import net.minecraft.client.Camera;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Applies smooth OptiFine-style zoom FOV scaling in Minecraft 26.1.2's Camera.
 */
@Mixin(Camera.class)
public abstract class CameraMixin {

    @Inject(method = "calculateFov", at = @At("RETURN"), cancellable = true)
    private void moddyopti$applyZoomFov(float partialTick, CallbackInfoReturnable<Float> cir) {
        if (ZoomController.isZooming()) {
            cir.setReturnValue(ZoomController.applyZoomToFov(cir.getReturnValue()));
        }
    }
}
