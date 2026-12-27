package com.moddycraft.moddyopti.mixin;

import com.moddycraft.moddyopti.compat.ModdyOptiCompat;
import com.moddycraft.moddyopti.input.ModdyOptiKeybinds;
import com.moddycraft.moddyopti.input.ZoomController;
import com.moddycraft.moddyopti.optimization.DynamicLightsManager;
import com.moddycraft.moddyopti.shader.ShaderPackManager;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Polls ModdyOpti keybinds, ticks Dynamic Lights, suppresses view bobbing during zoom,
 * and executes safe OpenGL shader / texture-filter post-processing (deferring to Iris if present).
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

    @Inject(method = "bobView", at = @At("HEAD"), cancellable = true)
    private void moddyopti$suppressBobWhileZooming(CameraRenderState cameraState, PoseStack poseStack, CallbackInfo ci) {
        if (ZoomController.isZooming()) {
            ci.cancel();
        }
    }

    @Inject(method = "renderLevel", at = @At("TAIL"))
    private void moddyopti$afterRenderLevel(DeltaTracker deltaTracker, CallbackInfo ci) {
        if (ModdyOptiCompat.isIrisLoaded()) {
            return;
        }
        ShaderPackManager mgr = ShaderPackManager.getInstance();
        mgr.compilePendingOnRenderThread(this.minecraft);
        if (this.minecraft.getWindow() == null) {
            return;
        }
        int w = this.minecraft.getWindow().getWidth();
        int h = this.minecraft.getWindow().getHeight();
        float timeSec = (System.nanoTime() / 1_000_000_000.0f);

        if (mgr.getPipeline().isActive()) {
            mgr.getPipeline().applyPostProcess(w, h, timeSec);
        } else if (mgr.getPipeline().isTextureFilterActive()) {
            mgr.getPipeline().applyTextureFilter(w, h, timeSec);
        }
    }
}
