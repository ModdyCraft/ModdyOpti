package com.moddycraft.moddyopti.mixin;

import com.moddycraft.moddyopti.optimization.BreakingBlockPreRenderManager;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.ModelBlockRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Predictive pre-rendering: exposes hidden block faces adjacent to the block currently being mined.
 */
@Mixin(ModelBlockRenderer.class)
public abstract class ModelBlockRendererMixin {

    @Inject(method = "shouldRenderFace", at = @At("HEAD"), cancellable = true)
    private void moddyopti$preRenderBreakingNeighborFace(
            BlockAndTintGetter level, BlockState state, Direction direction, BlockPos neighborPos,
            CallbackInfoReturnable<Boolean> cir) {
        if (BreakingBlockPreRenderManager.isBreakingBlock(neighborPos)) {
            cir.setReturnValue(true);
        }
    }
}
