package com.moddycraft.moddyopti.mixin;

import com.moddycraft.moddyopti.config.ModdyOptiConfig;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Universal 3-arg Block.shouldRenderFace mixin (valid on Fabric, Quilt, NeoForge, and Forge).
 * Fast-culls interior leaf faces when block transparency is OFF.
 */
@Mixin(Block.class)
public abstract class BlockOcclusionMixin {

    @Inject(
            method = "shouldRenderFace(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/Direction;)Z",
            at = @At("HEAD"),
            cancellable = true
    )
    private static void moddyopti$transparencyFaceCull(
            BlockState state, BlockState neighborState, Direction direction,
            CallbackInfoReturnable<Boolean> cir) {
        if (!ModdyOptiConfig.get().allowBlockTransparency) {
            if (state.getBlock() instanceof LeavesBlock && neighborState.getBlock() instanceof LeavesBlock) {
                cir.setReturnValue(false);
            }
        }
    }
}
