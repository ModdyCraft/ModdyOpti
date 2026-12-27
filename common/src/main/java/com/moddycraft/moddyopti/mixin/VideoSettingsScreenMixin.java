package com.moddycraft.moddyopti.mixin;

import com.moddycraft.moddyopti.ui.ModdyOptiOptionsHelper;
import com.moddycraft.moddyopti.ui.ShadersScreen;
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

import java.util.List;

/**
 * Merges all ModdyOpti options directly into Minecraft's vanilla Video Settings screen,
 * keeping only Shaders in its own dedicated screen ("Shaders...").
 */
@Mixin(VideoSettingsScreen.class)
public abstract class VideoSettingsScreenMixin extends OptionsSubScreen {

    protected VideoSettingsScreenMixin(Screen lastScreen, net.minecraft.client.Options options, Component title) {
        super(lastScreen, options, title);
    }

    @Inject(method = "addOptions", at = @At("HEAD"))
    private void moddyopti$addShadersSectionButton(CallbackInfo ci) {
        if (this.list != null) {
            Button shadersBtn = Button.builder(
                    Component.translatable("moddyopti.button.shaders"),
                    btn -> Minecraft.getInstance().setScreen(new ShadersScreen(this))
            ).width(310).build();
            this.list.addSmall(List.of(shadersBtn));
        }
    }

    @Inject(method = "addOptions", at = @At("TAIL"))
    private void moddyopti$mergeOptionsIntoVanillaVideo(CallbackInfo ci) {
        ModdyOptiOptionsHelper.addModdyOptions(this.list, this, false);
    }
}
