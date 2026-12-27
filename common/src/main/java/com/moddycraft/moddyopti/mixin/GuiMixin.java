package com.moddycraft.moddyopti.mixin;

import com.moddycraft.moddyopti.config.ModdyOptiConfig;
import com.moddycraft.moddyopti.ui.ModdyTheme;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * OptiFine-style HUD extras: minimal FPS counter, optional coordinates, and Vignette toggle.
 */
@Mixin(Gui.class)
public abstract class GuiMixin {

    @Shadow
    @Final
    private Minecraft minecraft;

    @Inject(method = "extractVignette", at = @At("HEAD"), cancellable = true)
    private void moddyopti$toggleVignette(GuiGraphicsExtractor graphics, Entity cameraEntity, CallbackInfo ci) {
        if (!ModdyOptiConfig.get().renderVignette) {
            ci.cancel();
        }
    }

    @Inject(method = "extractRenderState", at = @At("TAIL"))
    private void moddyopti$renderFpsHud(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker, CallbackInfo ci) {
        ModdyOptiConfig cfg = ModdyOptiConfig.get();
        if ((!cfg.showFps && !cfg.showCoords) || this.minecraft == null || this.minecraft.options.hideGui) {
            return;
        }
        if (this.minecraft.getDebugOverlay().showDebugScreen()) {
            return;
        }

        int y = 6;
        if (cfg.showFps) {
            String fpsText = this.minecraft.getFps() + " fps";
            int textW = this.minecraft.font.width(fpsText);
            graphics.fill(4, y - 2, 10 + textW, y + 10, 0x80000000);
            graphics.text(this.minecraft.font, fpsText, 7, y, ModdyTheme.TEXT_PRIMARY, true);
            y += 14;
        }

        if (cfg.showCoords && this.minecraft.player != null) {
            String coords = String.format("XYZ: %d, %d, %d",
                    this.minecraft.player.getBlockX(),
                    this.minecraft.player.getBlockY(),
                    this.minecraft.player.getBlockZ());
            int textW = this.minecraft.font.width(coords);
            graphics.fill(4, y - 2, 10 + textW, y + 10, 0x80000000);
            graphics.text(this.minecraft.font, coords, 7, y, ModdyTheme.TEXT_SECONDARY, true);
        }
    }
}
