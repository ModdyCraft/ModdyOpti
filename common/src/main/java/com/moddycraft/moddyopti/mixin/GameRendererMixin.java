package com.moddycraft.moddyopti.mixin;

import com.moddycraft.moddyopti.engine.AutoRenderDistanceController;
import com.moddycraft.moddyopti.engine.CullingEngine;
import com.moddycraft.moddyopti.engine.DynamicResolutionController;
import com.moddycraft.moddyopti.engine.FrameMetricsTracker;
import com.moddycraft.moddyopti.engine.HardwareDetector;
import com.moddycraft.moddyopti.shaders.ShaderBridge;
import com.moddycraft.moddyopti.utilities.DynamicLightsEngine;
import com.moddycraft.moddyopti.utilities.ModdyKeybinds;
import com.moddycraft.moddyopti.utilities.ZoomEngine;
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
 * Central render/tick hook for hardware probing, Performance Engine ticks,
 * Dynamic Resolution 3D viewport scaling, Zoom anti-bob, ShaderBridge, and frame metrics.
 */
@Mixin(GameRenderer.class)
public abstract class GameRendererMixin {

    @Shadow
    @Final
    private Minecraft minecraft;

    @Inject(method = "tick", at = @At("TAIL"))
    private void moddyopti$onClientTick(CallbackInfo ci) {
        ModdyKeybinds.onClientTick(this.minecraft);
        CullingEngine.onTick();
        DynamicLightsEngine.tick(this.minecraft);
        DynamicResolutionController.tick();
        AutoRenderDistanceController.tick(this.minecraft);
    }

    @Inject(method = "bobView", at = @At("HEAD"), cancellable = true)
    private void moddyopti$suppressBobOnZoom(CameraRenderState cameraState, PoseStack poseStack, CallbackInfo ci) {
        if (ZoomEngine.isZooming()) {
            ci.cancel();
        }
    }

    @Inject(method = "renderLevel", at = @At("HEAD"))
    private void moddyopti$beforeRenderLevel(DeltaTracker deltaTracker, CallbackInfo ci) {
        HardwareDetector.probeGpuOnRenderThread();
        if (this.minecraft.getWindow() != null) {
            DynamicResolutionController.applyWorldViewport(
                    this.minecraft.getWindow().getWidth(),
                    this.minecraft.getWindow().getHeight()
            );
        }
    }

    @Inject(method = "renderLevel", at = @At("TAIL"))
    private void moddyopti$afterRenderLevel(DeltaTracker deltaTracker, CallbackInfo ci) {
        if (this.minecraft.getWindow() != null) {
            int w = this.minecraft.getWindow().getWidth();
            int h = this.minecraft.getWindow().getHeight();
            DynamicResolutionController.restoreFullViewport(w, h);
            ShaderBridge.getInstance().onRenderFrame(this.minecraft, w, h);
        }
        FrameMetricsTracker.onFrameEnd();
    }
}
