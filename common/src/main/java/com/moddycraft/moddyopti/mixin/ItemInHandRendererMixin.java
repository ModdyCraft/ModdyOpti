package com.moddycraft.moddyopti.mixin;

import com.moddycraft.moddyopti.render.Luminous3DItemRenderer;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Renders luminous 2D block items as 3D block models in first-person hand,
 * positioned comfortably away from the camera.
 */
@Mixin(ItemInHandRenderer.class)
public abstract class ItemInHandRendererMixin {

    @Inject(method = "renderItem", at = @At("HEAD"), cancellable = true)
    private void moddyopti$renderLuminousItemAs3DBlock(
            LivingEntity entity, ItemStack stack, ItemDisplayContext displayContext,
            PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int packedLight,
            CallbackInfo ci) {
        if (Luminous3DItemRenderer.renderFirstPerson(stack, poseStack, submitNodeCollector)) {
            ci.cancel();
        }
    }
}
