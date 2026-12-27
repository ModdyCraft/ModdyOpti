package com.moddycraft.moddyopti.mixin;

import com.moddycraft.moddyopti.profile.ProfileManager;
import com.moddycraft.moddyopti.utilities.DynamicLightsEngine;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Applies real-time Dynamic Lights to every rendered entity via the final EntityRenderer.getPackedLightCoords method.
 */
@Mixin(EntityRenderer.class)
public abstract class EntityRendererMixin<T extends Entity> {

    @Inject(method = "getPackedLightCoords", at = @At("RETURN"), cancellable = true)
    private void moddyopti$dynamicLightsEntities(T entity, float partialTick, CallbackInfoReturnable<Integer> cir) {
        int mode = ProfileManager.get().utilities.dynamicLights;
        if (mode <= 0 || entity == null) return;
        int dyn = DynamicLightsEngine.getLightAt(entity.getX(), entity.getY() + entity.getBbHeight() * 0.5, entity.getZ());
        int self = DynamicLightsEngine.getEntityLightLevel(entity, mode >= 2);
        int combined = Math.max(dyn, self);
        if (combined <= 0) return;
        int orig = cir.getReturnValue();
        if (combined > LightCoordsUtil.block(orig)) {
            cir.setReturnValue(LightCoordsUtil.withBlock(orig, combined));
        }
    }
}
