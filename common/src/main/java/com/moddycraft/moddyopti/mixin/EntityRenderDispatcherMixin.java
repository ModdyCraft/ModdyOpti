package com.moddycraft.moddyopti.mixin;

import com.moddycraft.moddyopti.config.ModdyOptiConfig;
import com.moddycraft.moddyopti.optimization.DynamicLightsManager;
import com.moddycraft.moddyopti.optimization.EntityCullingManager;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Smart Entity Culling and real-time Dynamic Lights for all rendered entities
 * (mobs, animals, players, dropped items, and the player in 3rd-person).
 */
@Mixin(EntityRenderDispatcher.class)
public abstract class EntityRenderDispatcherMixin {

    @Inject(method = "shouldRender", at = @At("HEAD"), cancellable = true)
    private <E extends Entity> void moddyopti$cullOccludedEntity(
            E entity, Frustum frustum, double camX, double camY, double camZ,
            CallbackInfoReturnable<Boolean> cir) {
        if (EntityCullingManager.shouldCullEntity(entity, camX, camY, camZ)) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "getPackedLightCoords", at = @At("RETURN"), cancellable = true)
    private <E extends Entity> void moddyopti$applyDynamicEntityLight(
            E entity, float partialTick, CallbackInfoReturnable<Integer> cir) {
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
