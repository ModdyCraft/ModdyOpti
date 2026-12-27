package com.moddycraft.moddyopti.mixin;

import com.moddycraft.moddyopti.input.ModdyOptiKeybinds;
import com.moddycraft.moddyopti.optimization.DynamicLightsManager;
import com.moddycraft.moddyopti.shader.ShaderPackManager;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Polls ModdyOpti keybinds, ticks Dynamic Lights, and executes safe OpenGL shader compilation / post-processing.
 */
@Mixin(GameRenderer.class)
public abstract class GameRendererMixin {

    @Shadow
    @Final
    private Minecraft minecraft;

    @Inject(method = "tick", at = @At("TAIL"))
    private void moddyopti$onTick(CallbackInfo ci) {
        ModdyOptiKeybinds.onClientTick(this.minecraft);
        DynamicLightsManager.tick(this.minecraft);
    }

    @Inject(method = "renderLevel", at = @At("TAIL"))
    private void moddyopti$afterRenderLevel(DeltaTracker deltaTracker, CallbackInfo ci) {
        ShaderPackManager mgr = ShaderPackManager.getInstance();
        mgr.compilePendingOnRenderThread(this.minecraft);
        if (mgr.getPipeline().isActive() && this.minecraft.getWindow() != null) {
            int w = this.minecraft.getWindow().getWidth();
            int h = this.minecraft.getWindow().getHeight();
            float timeSec = (System.nanoTime() / 1_000_000_000.0f);
            mgr.getPipeline().applyPostProcess(w, h, timeSec);
        }
    }
}
