package com.moddycraft.moddyopti.mixin;

import com.moddycraft.moddyopti.compat.CompatDetector;
import com.moddycraft.moddyopti.ui.ModdySettingsScreen;
import com.moddycraft.moddyopti.ui.ModdyWidgets;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Adds a direct ModdyOpti button in OptionsScreen when Sodium replaces VideoSettingsScreen.
 */
@Mixin(OptionsScreen.class)
public abstract class OptionsScreenMixin extends Screen {

    protected OptionsScreenMixin(Component title) {
        super(title);
    }

    @Inject(method = "init", at = @At("TAIL"))
    private void moddyopti$addOptionsShortcut(CallbackInfo ci) {
        if (!CompatDetector.isSodiumLoaded()) {
            return;
        }
        this.addRenderableWidget(new ModdyWidgets.ActionButton(
                this.width - 104, 6, 96, 20, "ModdyOpti", true,
                () -> Minecraft.getInstance().setScreen(new ModdySettingsScreen(this))
        ));
    }
}
