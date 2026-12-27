package com.moddycraft.moddyopti.mixin;

import com.moddycraft.moddyopti.engine.ChunkScheduler;
import net.minecraft.client.renderer.chunk.SectionRenderDispatcher;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SectionRenderDispatcher.class)
public abstract class SectionRenderDispatcherMixin {

    @Shadow
    public abstract int getCompileQueueSize();

    @Inject(method = "schedule", at = @At("HEAD"), cancellable = true)
    private void moddyopti$budgetChunkQueue(SectionRenderDispatcher.RenderSection.CompileTask task, CallbackInfo ci) {
        if (ChunkScheduler.shouldThrottleQueue(this.getCompileQueueSize())) {
            ci.cancel();
        }
    }
}
