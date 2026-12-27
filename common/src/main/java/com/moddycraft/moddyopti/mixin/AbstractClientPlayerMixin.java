package com.moddycraft.moddyopti.mixin;

import com.moddycraft.moddyopti.config.ModdyOptiConfig;
import net.minecraft.client.player.AbstractClientPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * OptiFine-style Dynamic FOV toggle (disables sprint/speed/bow FOV warping when turned off).
 */
@Mixin(AbstractClientPlayer.class)
public abstract class AbstractClientPlayerMixin {

    @Inject(method = "getFieldOfViewModifier", at = @At("HEAD"), cancellable = true)
    private void moddyopti$toggleDynamicFov(boolean isFirstPerson, float fovEffectScale, CallbackInfoReturnable<Float> cir) {
        if (!ModdyOptiConfig.get().dynamicFov) {
            cir.setReturnValue(1.0f);
        }
    }
}
