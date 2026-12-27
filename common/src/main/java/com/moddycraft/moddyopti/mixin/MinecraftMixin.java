package com.moddycraft.moddyopti.mixin;

import com.moddycraft.moddyopti.compat.ResourcePackCompat;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.concurrent.CompletableFuture;

/**
 * Hooks resource pack reloads so ModdyOpti immediately adapts to new Texture Packs
 * (custom GUI sprites, custom logos, 3D block models, and OptiFine CTM properties).
 */
@Mixin(Minecraft.class)
public abstract class MinecraftMixin {

    @Inject(method = "reloadResourcePacks()Ljava/util/concurrent/CompletableFuture;", at = @At("RETURN"))
    private void moddyopti$onReloadResourcePacks(CallbackInfoReturnable<CompletableFuture<Void>> cir) {
        CompletableFuture<Void> future = cir.getReturnValue();
        if (future != null) {
            Minecraft self = (Minecraft) (Object) this;
            future.thenRun(() -> ResourcePackCompat.onResourcesReloaded(self));
        }
    }
}
