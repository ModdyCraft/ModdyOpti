package com.moddycraft.moddyopti.mixin;

import com.moddycraft.moddyopti.branding.ModdyBrandingRenderer;
import com.moddycraft.moddyopti.config.ModdyOptiConfig;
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
 * Replaces the default Mojang loading splash with the ModdyLauncher orange "M" (#FF7719)
 * on pure black (#000000) when customBranding is enabled in config/moddyopti.json.
 */
@Mixin(LoadingOverlay.class)
public abstract class LoadingOverlayMixin {

    @Shadow
    @Final
    private ReloadInstance reload;

    @Inject(method = "extractRenderState", at = @At("TAIL"))
    private void moddyopti$renderCustomSplash(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
        if (!ModdyOptiConfig.get().customBranding) {
            return;
        }
        int width = graphics.guiWidth();
        int height = graphics.guiHeight();
        float progress = this.reload != null ? this.reload.getActualProgress() : 1.0f;
        ModdyBrandingRenderer.renderSplash(graphics, width, height, progress, 1.0f);
    }
}
