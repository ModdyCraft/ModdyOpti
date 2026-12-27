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
 * Keeps the full Minecraft title logo intact and replaces only the leading "M"
 * with a custom 3D blocky orange "M" matching the Minecraft logo font style.
 */
@Mixin(LogoRenderer.class)
public abstract class LogoRendererMixin {

    @Inject(method = "extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;IFI)V", at = @At("TAIL"))
    private void moddyopti$replaceLogoLetterM(GuiGraphicsExtractor graphics, int screenWidth, float transparency, int yOffset, CallbackInfo ci) {
        if (!ModdyOptiConfig.get().customBranding) {
            return;
        }
        ModdyBrandingRenderer.renderMinecraftLogoOrangeM(graphics, screenWidth, yOffset, transparency);
    }
}
