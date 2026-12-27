package com.moddycraft.moddyopti.mixin;

import com.moddycraft.moddyopti.compat.ResourcePackCompat;
import com.moddycraft.moddyopti.ui.ModdyTheme;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Restyles Minecraft UI buttons to match ModdyLauncher's dark card + orange (#FF7719) accent aesthetic,
 * automatically yielding when a custom Resource Pack overrides button textures.
 */
@Mixin(AbstractButton.class)
public abstract class AbstractButtonMixin extends AbstractWidget {

    protected AbstractButtonMixin(int x, int y, int width, int height, Component message) {
        super(x, y, width, height, message);
    }

    @Inject(method = "extractDefaultSprite", at = @At("HEAD"), cancellable = true)
    private void moddyopti$renderModdyButton(GuiGraphicsExtractor graphics, CallbackInfo ci) {
        if (!ResourcePackCompat.shouldApplyModdyButtons()) {
            return;
        }

        int x = this.getX();
        int y = this.getY();
        int w = this.getWidth();
        int h = this.getHeight();
        boolean hovered = this.active && this.isHoveredOrFocused();

        int bgColor = !this.active
                ? ModdyTheme.BG_DISABLED
                : (hovered ? ModdyTheme.BG_CARD_HOVER : ModdyTheme.BG_CARD);
        int borderColor = !this.active
                ? ModdyTheme.BORDER_DISABLED
                : (hovered ? ModdyTheme.BORDER_ACTIVE : ModdyTheme.BORDER_SUBTLE);

        // Rounded-corner dark button body (1px corner inset for clean modern radius)
        graphics.fill(x + 1, y + 1, x + w - 1, y + h - 1, bgColor);

        // Crisp 1px perimeter border
        graphics.fill(x + 1, y, x + w - 1, y + 1, borderColor);
        graphics.fill(x + 1, y + h - 1, x + w - 1, y + h, borderColor);
        graphics.fill(x, y + 1, x + 1, y + h - 1, borderColor);
        graphics.fill(x + w - 1, y + 1, x + w, y + h - 1, borderColor);

        // ModdyLauncher active orange left indicator pill on hover/focus
        if (hovered && h >= 10) {
            graphics.fill(x + 2, y + 4, x + 4, y + h - 4, ModdyTheme.ACCENT_ORANGE);
        }

        ci.cancel();
    }
}
