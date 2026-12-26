package com.moddycraft.moddyopti.mixin;

import com.moddycraft.moddyopti.branding.ModdyBrandingRenderer;
import com.moddycraft.moddyopti.config.ModdyOptiConfig;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.LogoRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Optionally replaces the title screen logo with the ModdyLauncher minimalist orange "M" emblem.
 */
@Mixin(LogoRenderer.class)
public abstract class LogoRendererMixin {

    @Inject(method = "extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;IFI)V", at = @At("HEAD"), cancellable = true)
    private void moddyopti$renderTitleLogo(GuiGraphicsExtractor graphics, int screenWidth, float transparency, int yOffset, CallbackInfo ci) {
        if (!ModdyOptiConfig.get().customBranding) {
            return;
        }
        ModdyBrandingRenderer.renderTitleEmblem(graphics, screenWidth, yOffset, transparency);
        ci.cancel();
    }
}
