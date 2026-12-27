package com.moddycraft.moddyopti.mixin;

import com.moddycraft.moddyopti.utilities.ZoomEngine;
import net.minecraft.client.Camera;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Camera.class)
public abstract class CameraMixin {

    @Inject(method = "calculateFov", at = @At("RETURN"), cancellable = true)
    private void moddyopti$applyZoomFov(float partialTick, CallbackInfoReturnable<Float> cir) {
        if (ZoomEngine.isZooming()) {
            cir.setReturnValue(ZoomEngine.applyToFov(cir.getReturnValue()));
        }
    }
}
