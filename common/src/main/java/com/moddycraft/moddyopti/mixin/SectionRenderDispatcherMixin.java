package com.moddycraft.moddyopti.mixin;

import com.moddycraft.moddyopti.config.ModdyOptiConfig;
import net.minecraft.client.renderer.chunk.SectionRenderDispatcher;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Optimizes chunk section compile queue pressure based on ModdyOpti's chunkLoadingMode:
 * 0 = Vanilla, 1 = Fluida (soft queue cap), 2 = Agresiva (tight queue cap to eliminate frame spikes).
 */
@Mixin(SectionRenderDispatcher.class)
public abstract class SectionRenderDispatcherMixin {

    @Shadow
    public abstract int getCompileQueueSize();

    @Inject(method = "schedule", at = @At("HEAD"), cancellable = true)
    private void moddyopti$throttleChunkCompileQueue(SectionRenderDispatcher.RenderSection.CompileTask task, CallbackInfo ci) {
        int mode = ModdyOptiConfig.get().chunkLoadingMode;
        if (mode <= 0) {
            return;
        }
        int maxQueue = (mode == 2) ? 64 : 160;
        if (this.getCompileQueueSize() > maxQueue) {
            ci.cancel();
        }
    }
}
