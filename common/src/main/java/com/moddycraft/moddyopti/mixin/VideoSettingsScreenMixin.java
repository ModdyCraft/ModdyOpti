package com.moddycraft.moddyopti.mixin;

import com.moddycraft.moddyopti.ui.ModdyOptiScreen;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.OptionsSubScreen;
import net.minecraft.client.gui.screens.options.VideoSettingsScreen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Adds a dedicated "ModdyOpti (Shaders & FPS)" button to Options > Video Settings.
 */
@Mixin(VideoSettingsScreen.class)
public abstract class VideoSettingsScreenMixin extends OptionsSubScreen {

    protected VideoSettingsScreenMixin(Screen lastScreen, net.minecraft.client.Options options, Component title) {
        super(lastScreen, options, title);
    }

    @Inject(method = "addOptions", at = @At("HEAD"))
    private void moddyopti$addShadersButton(CallbackInfo ci) {
        if (this.list != null) {
            Button moddyBtn = Button.builder(
                    Component.literal("ModdyOpti: Shaders & Rendimiento..."),
                    btn -> Minecraft.getInstance().setScreen(new ModdyOptiScreen(this))
            ).width(310).build();
            this.list.addSmall(List.of(moddyBtn));
        }
    }
}
