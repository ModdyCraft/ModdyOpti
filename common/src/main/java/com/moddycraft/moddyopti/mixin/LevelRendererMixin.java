package com.moddycraft.moddyopti.mixin;

import com.moddycraft.moddyopti.profile.ProfileManager;
import com.moddycraft.moddyopti.utilities.DynamicLightsEngine;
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

@Mixin(LevelRenderer.class)
public abstract class LevelRendererMixin {

    @Inject(
            method = "getLightCoords(Lnet/minecraft/client/renderer/LevelRenderer$BrightnessGetter;Lnet/minecraft/world/level/BlockAndLightGetter;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/BlockPos;)I",
            at = @At("RETURN"),
            cancellable = true
    )
    private static void moddyopti$dynamicLightsBlocks(
            LevelRenderer.BrightnessGetter brightnessGetter,
            BlockAndLightGetter level,
            BlockState state,
            BlockPos pos,
            CallbackInfoReturnable<Integer> cir) {
        int dyn = DynamicLightsEngine.getLightAt(pos);
        if (dyn <= 0) return;
        int orig = cir.getReturnValue();
        if (dyn > LightCoordsUtil.block(orig)) {
            cir.setReturnValue(LightCoordsUtil.withBlock(orig, dyn));
        }
    }

    @Inject(method = "addCloudsPass", at = @At("HEAD"), cancellable = true)
    private void moddyopti$cloudsToggle(
            FrameGraphBuilder frameGraphBuilder, CloudStatus cloudStatus, Vec3 cameraPos,
            long gameTime, float partialTick, int cloudColor, float cloudHeight, int cloudRange,
            CallbackInfo ci) {
        if (ProfileManager.get().quality.clouds == 0) {
            ci.cancel();
        }
    }

    @Inject(method = "addSkyPass", at = @At("HEAD"), cancellable = true)
    private void moddyopti$customSkiesToggle(
            FrameGraphBuilder frameGraphBuilder, CameraRenderState cameraRenderState, GpuBufferSlice fogBuffer,
            CallbackInfo ci) {
        if (!ProfileManager.get().quality.customSkies) {
            ci.cancel();
        }
    }
}
