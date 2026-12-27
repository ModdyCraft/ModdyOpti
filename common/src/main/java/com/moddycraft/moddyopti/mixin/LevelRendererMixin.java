package com.moddycraft.moddyopti.mixin;

import com.moddycraft.moddyopti.config.ModdyOptiConfig;
import com.moddycraft.moddyopti.optimization.DynamicLightsManager;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.framegraph.FrameGraphBuilder;
import net.minecraft.client.CloudStatus;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.level.BlockAndLightGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Hooks Dynamic Lights into LevelRenderer.getLightCoords and adds OptiFine toggles
 * for Weather, Clouds, and Sky rendering.
 */
@Mixin(LevelRenderer.class)
public abstract class LevelRendererMixin {

    @Inject(
            method = "getLightCoords(Lnet/minecraft/client/renderer/LevelRenderer$BrightnessGetter;Lnet/minecraft/world/level/BlockAndLightGetter;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/BlockPos;)I",
            at = @At("RETURN"),
            cancellable = true
    )
    private static void moddyopti$applyDynamicLights(
            LevelRenderer.BrightnessGetter brightnessGetter,
            BlockAndLightGetter level,
            BlockState state,
            BlockPos pos,
            CallbackInfoReturnable<Integer> cir) {
        int dynLight = DynamicLightsManager.getDynamicLightLevel(pos);
        if (dynLight <= 0) {
            return;
        }
        int original = cir.getReturnValue();
        int currentBlock = LightCoordsUtil.block(original);
        if (dynLight > currentBlock) {
            cir.setReturnValue(LightCoordsUtil.withBlock(original, dynLight));
        }
    }

    @Inject(method = "addWeatherPass", at = @At("HEAD"), cancellable = true)
    private void moddyopti$toggleWeather(FrameGraphBuilder frameGraphBuilder, GpuBufferSlice fogBuffer, CallbackInfo ci) {
        if (!ModdyOptiConfig.get().renderWeather) {
            ci.cancel();
        }
    }

    @Inject(method = "addCloudsPass", at = @At("HEAD"), cancellable = true)
    private void moddyopti$toggleClouds(
            FrameGraphBuilder frameGraphBuilder, CloudStatus cloudStatus, Vec3 cameraPos,
            long gameTime, float partialTick, int cloudColor, float cloudHeight, int cloudRange,
            CallbackInfo ci) {
        if (!ModdyOptiConfig.get().renderClouds) {
            ci.cancel();
        }
    }

    @Inject(method = "addSkyPass", at = @At("HEAD"), cancellable = true)
    private void moddyopti$toggleSky(
            FrameGraphBuilder frameGraphBuilder, CameraRenderState cameraRenderState, GpuBufferSlice fogBuffer,
            CallbackInfo ci) {
        if (!ModdyOptiConfig.get().renderSky) {
            ci.cancel();
        }
    }
}
