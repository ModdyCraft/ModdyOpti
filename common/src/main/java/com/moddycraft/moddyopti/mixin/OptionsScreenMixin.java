package com.moddycraft.moddyopti.mixin;

import com.moddycraft.moddyopti.compat.ModdyOptiCompat;
import com.moddycraft.moddyopti.ui.ModdyOptiScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Adds a direct "ModdyOpti..." button in OptionsScreen when Sodium is installed
 * (since Sodium replaces the vanilla VideoSettingsScreen with SodiumOptionsGUI).
 */
@Mixin(OptionsScreen.class)
public abstract class OptionsScreenMixin extends Screen {

    protected OptionsScreenMixin(Component title) {
        super(title);
    }

    @Inject(method = "init", at = @At("TAIL"))
    private void moddyopti$addSodiumSafeOptionsButton(CallbackInfo ci) {
        if (!ModdyOptiCompat.isSodiumLoaded()) {
            return;
        }
        this.addRenderableWidget(Button.builder(
                Component.translatable("moddyopti.button.moddyopti"),
                btn -> Minecraft.getInstance().setScreen(new ModdyOptiScreen(this))
        ).bounds(this.width - 108, 6, 100, 20).build());
    }
}
