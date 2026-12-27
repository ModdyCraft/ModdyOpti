package com.moddycraft.moddyopti.mixin;

import com.moddycraft.moddyopti.optimization.BreakingBlockPreRenderManager;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Tracks when the player starts, continues, finishes, or cancels breaking a block
 * to trigger predictive hidden-face pre-rendering.
 */
@Mixin(MultiPlayerGameMode.class)
public abstract class MultiPlayerGameModeMixin {

    @Inject(method = "startDestroyBlock", at = @At("TAIL"))
    private void moddyopti$onStartDestroy(BlockPos pos, Direction face, CallbackInfoReturnable<Boolean> cir) {
        if (cir.getReturnValue()) {
            BreakingBlockPreRenderManager.onBreakingBlock(pos);
        }
    }

    @Inject(method = "continueDestroyBlock", at = @At("HEAD"))
    private void moddyopti$onContinueDestroy(BlockPos pos, Direction face, CallbackInfoReturnable<Boolean> cir) {
        BreakingBlockPreRenderManager.onBreakingBlock(pos);
    }

    @Inject(method = "stopDestroyBlock", at = @At("TAIL"))
    private void moddyopti$onStopDestroy(CallbackInfo ci) {
        BreakingBlockPreRenderManager.onStopBreaking();
    }

    @Inject(method = "destroyBlock", at = @At("TAIL"))
    private void moddyopti$onDestroyBlock(BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
        BreakingBlockPreRenderManager.onStopBreaking();
    }
}
