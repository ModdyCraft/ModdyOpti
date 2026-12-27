package com.moddycraft.moddyopti.mixin;

import com.moddycraft.moddyopti.config.ModdyOptiConfig;
import net.minecraft.client.renderer.LightmapRenderStateExtractor;
import net.minecraft.client.renderer.state.LightmapRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Allows brightness (gamma) up to 120% (+20% over vanilla maximum 1.0) without clamping.
 */
@Mixin(LightmapRenderStateExtractor.class)
public abstract class LightmapRenderStateExtractorMixin {

    @Inject(method = "extract", at = @At("TAIL"))
    private void moddyopti$applyExtendedBrightness(LightmapRenderState state, float partialTick, CallbackInfo ci) {
        float target = Math.max(0.0f, Math.min(1.20f, ModdyOptiConfig.get().brightness));
        if (target > 1.0f || Math.abs(state.brightness - target) > 0.001f) {
            state.brightness = target;
            state.needsUpdate = true;
        }
    }
}
