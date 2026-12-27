package com.moddycraft.moddyopti.mixin;

import com.moddycraft.moddyopti.compat.CompatDetector;
import com.moddycraft.moddyopti.ui.ModdySettingsScreen;
import com.moddycraft.moddyopti.utilities.ConnectedTexturesEngine;
import com.moddycraft.moddyopti.utilities.DynamicLightsEngine;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.VideoSettingsScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.concurrent.CompletableFuture;

/**
 * Replaces the default VideoSettingsScreen access with ModdySettingsScreen (when Sodium is absent)
 * and refreshes CTM/DynamicLights caches on resource pack reload.
 */
@Mixin(Minecraft.class)
public abstract class MinecraftMixin {

    @Shadow
    public Screen screen;

    @Inject(method = "setScreen", at = @At("HEAD"), cancellable = true)
    private void moddyopti$replaceVideoSettings(Screen targetScreen, CallbackInfo ci) {
        if (targetScreen instanceof VideoSettingsScreen && !CompatDetector.isSodiumLoaded()) {
            Minecraft self = (Minecraft) (Object) this;
            self.setScreen(new ModdySettingsScreen(this.screen));
            ci.cancel();
        }
    }

    @Inject(method = "reloadResourcePacks()Ljava/util/concurrent/CompletableFuture;", at = @At("RETURN"))
    private void moddyopti$onReloadPacks(CallbackInfoReturnable<CompletableFuture<Void>> cir) {
        CompletableFuture<Void> future = cir.getReturnValue();
        if (future != null) {
            Minecraft self = (Minecraft) (Object) this;
            future.thenRun(() -> {
                ConnectedTexturesEngine.onResourceReload(self.getResourceManager());
                DynamicLightsEngine.clear();
            });
        }
    }
}
