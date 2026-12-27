package com.moddycraft.moddyopti.ui;

import com.moddycraft.moddyopti.config.ModdyOptiConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.OptionsSubScreen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

/**
 * Fallback ModdyOpti options screen (used via keybind O or Options button when Sodium replaces VideoSettingsScreen).
 * Delegates option rows to ModdyOptiOptionsHelper and links Shaders to the dedicated ShadersScreen.
 */
public class ModdyOptiScreen extends OptionsSubScreen {

    public ModdyOptiScreen(Screen parent) {
        super(parent, Minecraft.getInstance().options, Component.literal("Opciones de ModdyOpti"));
    }

    @Override
    protected void addOptions() {
        ModdyOptiOptionsHelper.addModdyOptions(this.list, this, true);
    }

    @Override
    protected void addFooter() {
        LinearLayout footer = this.layout.addToFooter(LinearLayout.horizontal().spacing(8));
        footer.addChild(Button.builder(Component.literal("Shaders..."), btn -> {
            Minecraft.getInstance().setScreen(new ShadersScreen(this));
        }).width(150).build());
        footer.addChild(Button.builder(CommonComponents.GUI_DONE, btn -> this.onClose()).width(150).build());
    }

    @Override
    public void onClose() {
        ModdyOptiConfig.save();
        super.onClose();
    }
}
