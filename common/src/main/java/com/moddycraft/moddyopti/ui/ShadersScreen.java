package com.moddycraft.moddyopti.ui;

import com.moddycraft.moddyopti.compat.ModdyOptiCompat;
import com.moddycraft.moddyopti.config.ModdyOptiConfig;
import com.moddycraft.moddyopti.shader.ShaderPackInfo;
import com.moddycraft.moddyopti.shader.ShaderPackManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.OptionsSubScreen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Util;

import java.util.List;

/**
 * Dedicated Minecraft-style screen exclusively for Shaders & Post-Processing, localized via lang keys.
 */
public class ShadersScreen extends OptionsSubScreen {

    public ShadersScreen(Screen parent) {
        super(parent, Minecraft.getInstance().options, Component.translatable("moddyopti.screen.shaders"));
    }

    @Override
    protected void addOptions() {
        if (this.list == null) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        ModdyOptiConfig cfg = ModdyOptiConfig.get();
        ShaderPackManager mgr = ShaderPackManager.getInstance();
        mgr.scanShaderPacks();

        Component header = ModdyOptiCompat.isIrisLoaded()
                ? Component.translatable("moddyopti.header.shaders_iris")
                : Component.translatable("moddyopti.header.shaders_status", mgr.getLastStatusMessage());
        this.list.addHeader(header);

        this.list.addSmall(
                Button.builder(shadersToggleText(cfg.shadersEnabled), btn -> {
                    cfg.shadersEnabled = !cfg.shadersEnabled;
                    ModdyOptiConfig.save();
                    mgr.reloadActiveShader(mc);
                    btn.setMessage(shadersToggleText(cfg.shadersEnabled));
                }).width(150).build(),
                Button.builder(Component.translatable("moddyopti.button.reload_shaders"), btn -> {
                    mgr.reloadActiveShader(mc);
                    mc.setScreen(new ShadersScreen(this.lastScreen));
                }).width(150).build()
        );

        double expNorm = Math.max(0.0, Math.min(1.0, (cfg.shaderExposure - 0.5) / 1.5));
        AbstractSliderButton exposureSlider = new AbstractSliderButton(0, 0, 150, 20,
                Component.translatable("moddyopti.option.shader_exposure", String.format("%.2f", cfg.shaderExposure)), expNorm) {
            @Override
            protected void updateMessage() {
                float val = 0.5f + (float) (this.value * 1.5);
                this.setMessage(Component.translatable("moddyopti.option.shader_exposure", String.format("%.2f", val)));
            }

            @Override
            protected void applyValue() {
                cfg.shaderExposure = 0.5f + (float) (this.value * 1.5);
                ModdyOptiConfig.save();
            }
        };

        double satNorm = Math.max(0.0, Math.min(1.0, cfg.shaderSaturation / 2.0));
        AbstractSliderButton saturationSlider = new AbstractSliderButton(0, 0, 150, 20,
                Component.translatable("moddyopti.option.shader_saturation", String.format("%.2f", cfg.shaderSaturation)), satNorm) {
            @Override
            protected void updateMessage() {
                float val = (float) (this.value * 2.0);
                this.setMessage(Component.translatable("moddyopti.option.shader_saturation", String.format("%.2f", val)));
            }

            @Override
            protected void applyValue() {
                cfg.shaderSaturation = (float) (this.value * 2.0);
                ModdyOptiConfig.save();
            }
        };
        this.list.addSmall(exposureSlider, saturationSlider);

        this.list.addHeader(Component.translatable("moddyopti.header.shaderpacks"));
        boolean builtinActive = ShaderPackManager.BUILTIN_PACK_NAME.equals(cfg.activeShaderPack) && cfg.shadersEnabled;
        Component builtinLabel = builtinActive
                ? Component.translatable("moddyopti.shader.active_prefix", ShaderPackManager.BUILTIN_PACK_NAME)
                : Component.literal(ShaderPackManager.BUILTIN_PACK_NAME);
        Button builtinBtn = Button.builder(builtinLabel, btn -> {
            cfg.shadersEnabled = true;
            cfg.activeShaderPack = ShaderPackManager.BUILTIN_PACK_NAME;
            ModdyOptiConfig.save();
            mgr.reloadActiveShader(mc);
            mc.setScreen(new ShadersScreen(this.lastScreen));
        }).width(310).build();
        this.list.addSmall(List.of(builtinBtn));

        List<ShaderPackInfo> packs = mgr.getAvailablePacks();
        for (ShaderPackInfo pack : packs) {
            boolean selected = pack.name().equals(cfg.activeShaderPack) && cfg.shadersEnabled;
            String display = pack.name() + (pack.isZip() ? " (.zip)" : "");
            Component label = selected
                    ? Component.translatable("moddyopti.shader.active_prefix", display)
                    : Component.literal(display);
            Button packBtn = Button.builder(label, btn -> {
                cfg.shadersEnabled = true;
                cfg.activeShaderPack = pack.name();
                ModdyOptiConfig.save();
                mgr.reloadActiveShader(mc);
                mc.setScreen(new ShadersScreen(this.lastScreen));
            }).width(310).build();
            this.list.addSmall(List.of(packBtn));
        }
    }

    @Override
    protected void addFooter() {
        LinearLayout footer = this.layout.addToFooter(LinearLayout.horizontal().spacing(8));
        footer.addChild(Button.builder(Component.translatable("moddyopti.button.open_shaderpacks"), btn -> {
            Util.getPlatform().openPath(ShaderPackManager.getInstance().getShaderPacksDir());
        }).width(150).build());
        footer.addChild(Button.builder(CommonComponents.GUI_DONE, btn -> this.onClose()).width(150).build());
    }

    @Override
    public void onClose() {
        ModdyOptiConfig.save();
        super.onClose();
    }

    private static Component shadersToggleText(boolean enabled) {
        return Component.translatable("moddyopti.option.toggle",
                Component.translatable("moddyopti.option.shaders"),
                Component.translatable(enabled ? "moddyopti.option.on" : "moddyopti.option.off"));
    }
}
