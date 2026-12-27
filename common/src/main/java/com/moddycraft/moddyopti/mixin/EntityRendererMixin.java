package com.moddycraft.moddyopti.mixin;

import com.moddycraft.moddyopti.config.ModdyOptiConfig;
import com.moddycraft.moddyopti.optimization.DynamicLightsManager;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Hooks EntityRenderer.getPackedLightCoords (final method used by all entities during render state extraction)
 * so mobs, animals, players, dropped items, and the 3rd-person player receive real-time Dynamic Lights.
 */
@Mixin(EntityRenderer.class)
public abstract class EntityRendererMixin<T extends Entity> {

    @Inject(method = "getPackedLightCoords", at = @At("RETURN"), cancellable = true)
    private void moddyopti$applyDynamicEntityLight(T entity, float partialTick, CallbackInfoReturnable<Integer> cir) {
        ModdyOptiConfig cfg = ModdyOptiConfig.get();
        if (!cfg.dynamicLights || cfg.dynamicLightsMode <= 0 || entity == null) {
            return;
        }
        int dynLight = DynamicLightsManager.getDynamicLightLevel(
                entity.getX(),
                entity.getY() + entity.getBbHeight() * 0.5,
                entity.getZ()
        );
        int selfLight = DynamicLightsManager.getEntityLightLevel(entity, cfg.dynamicLightsMode >= 2);
        int combined = Math.max(dynLight, selfLight);
        if (combined <= 0) {
            return;
        }
        int original = cir.getReturnValue();
        int currentBlock = LightCoordsUtil.block(original);
        if (combined > currentBlock) {
            cir.setReturnValue(LightCoordsUtil.withBlock(original, combined));
        }
    }
}
