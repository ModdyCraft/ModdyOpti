package com.moddycraft.moddyopti.mixin;

import com.moddycraft.moddyopti.profile.ProfileManager;
import com.moddycraft.moddyopti.utilities.BrandingSplashRenderer;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.LoadingOverlay;
import net.minecraft.server.packs.resources.ReloadInstance;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Replaces the default loading screen with a clean orange M (#FF7719) on pure black (#000000).
 */
@Mixin(LoadingOverlay.class)
public abstract class LoadingOverlayMixin {

    @Shadow
    @Final
    private ReloadInstance reload;

    @Inject(method = "extractRenderState", at = @At("TAIL"))
    private void moddyopti$renderCustomLoadingScreen(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
        if (!ProfileManager.get().quality.customLoadingScreen) {
            return;
        }
        float progress = this.reload != null ? this.reload.getActualProgress() : 1.0f;
        BrandingSplashRenderer.renderSplash(g, g.guiWidth(), g.guiHeight(), progress);
    }
}
