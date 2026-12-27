package com.moddycraft.moddyopti.mixin;

import com.moddycraft.moddyopti.config.ModdyOptiConfig;
import com.moddycraft.moddyopti.optimization.BreakingBlockPreRenderManager;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Enhances block face culling:
 * 1) Predictive pre-rendering: exposes hidden faces adjacent to the block currently being mined.
 * 2) Block transparency toggle: fast-culls interior leaf faces when block transparency is OFF.
 */
@Mixin(Block.class)
public abstract class BlockOcclusionMixin {

    @Inject(
            method = "shouldRenderFace(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/Direction;)Z",
            at = @At("HEAD"),
            cancellable = true
    )
    private static void moddyopti$predictiveAndTransparencyFaceCull(
            BlockGetter level, BlockPos pos, BlockState state, BlockState neighborState, Direction direction,
            CallbackInfoReturnable<Boolean> cir) {
        if (BreakingBlockPreRenderManager.isNeighborBeingBroken(pos, direction)) {
            cir.setReturnValue(true);
            return;
        }
        if (!ModdyOptiConfig.get().allowBlockTransparency) {
            if (state.getBlock() instanceof LeavesBlock && neighborState.getBlock() instanceof LeavesBlock) {
                cir.setReturnValue(false);
            }
        }
    }
}
