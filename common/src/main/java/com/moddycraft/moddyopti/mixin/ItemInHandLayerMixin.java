package com.moddycraft.moddyopti.mixin;

import com.moddycraft.moddyopti.render.Luminous3DItemRenderer;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.ArmedModel;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.ArmedEntityRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Renders luminous items (torches, lanterns, campfires, etc.) as 3D block models
 * in third-person hand view for players and humanoid mobs.
 */
@Mixin(ItemInHandLayer.class)
public abstract class ItemInHandLayerMixin<S extends ArmedEntityRenderState, M extends EntityModel<S> & ArmedModel<S>>
        extends RenderLayer<S, M> {

    protected ItemInHandLayerMixin(RenderLayerParent<S, M> renderer) {
        super(renderer);
    }

    @Inject(method = "submitArmWithItem", at = @At("HEAD"), cancellable = true)
    private void moddyopti$renderThirdPerson3DLuminousItem(
            S state, ItemStackRenderState itemState, ItemStack stack, HumanoidArm arm,
            PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int packedLight,
            CallbackInfo ci) {
        if (!Luminous3DItemRenderer.isEligible(stack)) {
            return;
        }

        poseStack.pushPose();
        this.getParentModel().translateToHand(state, arm, poseStack);
        poseStack.mulPose(Axis.XP.rotationDegrees(-90.0f));
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0f));
        boolean isLeft = arm == HumanoidArm.LEFT;
        poseStack.translate((isLeft ? -1 : 1) / 16.0f, 0.125f, -0.625f);

        boolean rendered = Luminous3DItemRenderer.renderThirdPerson(stack, poseStack, submitNodeCollector);
        poseStack.popPose();
        if (rendered) {
            ci.cancel();
        }
    }
}
