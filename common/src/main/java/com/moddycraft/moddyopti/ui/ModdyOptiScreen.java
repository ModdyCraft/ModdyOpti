package com.moddycraft.moddyopti.ui;

import com.moddycraft.moddyopti.config.ModdyOptiConfig;
import com.moddycraft.moddyopti.shader.ShaderPackInfo;
import com.moddycraft.moddyopti.shader.ShaderPackManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.OptionsSubScreen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Util;

import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

/**
 * Native Minecraft-style options screen for ModdyOpti.
 * Uses Minecraft's OptionsSubScreen + scrollable OptionsList with clean section headers
 * and instant in-place button updates (styled by AbstractButtonMixin).
 */
public class ModdyOptiScreen extends OptionsSubScreen {

    public ModdyOptiScreen(Screen parent) {
        super(parent, Minecraft.getInstance().options, Component.literal("Opciones de ModdyOpti"));
    }

    @Override
    protected void addOptions() {
        if (this.list == null) {
            return;
        }
        ModdyOptiConfig cfg = ModdyOptiConfig.get();

        // === RENDIMIENTO ===
        this.list.addHeader(Component.literal("Rendimiento"));
        this.list.addSmall(
                toggleButton("Entity Culling", () -> cfg.entityCulling, v -> cfg.entityCulling = v),
                toggleButton("Block Entity Culling", () -> cfg.blockEntityCulling, v -> cfg.blockEntityCulling = v)
        );
        this.list.addSmall(
                toggleButton("Opt. Partículas", () -> cfg.particleOptimization, v -> cfg.particleOptimization = v),
                Button.builder(Component.literal("Máx. Partículas: " + cfg.maxParticles), btn -> {
                    cfg.maxParticles = switch (cfg.maxParticles) {
                        case 500 -> 1000;
                        case 1000 -> 1500;
                        case 1500 -> 3000;
                        default -> 500;
                    };
                    ModdyOptiConfig.save();
                    btn.setMessage(Component.literal("Máx. Partículas: " + cfg.maxParticles));
                }).width(150).build()
        );
        this.list.addSmall(
                toggleButton("Opt. Chunks OpenGL", () -> cfg.optimizeChunkStateChanges, v -> cfg.optimizeChunkStateChanges = v),
                toggleButton("Mostrar FPS", () -> cfg.showFps, v -> cfg.showFps = v)
        );

        // === ILUMINACIÓN DINÁMICA Y DETALLES (OPTIFINE) ===
        this.list.addHeader(Component.literal("Iluminación y Detalles (OptiFine)"));
        this.list.addSmall(
                Button.builder(Component.literal("Luz Dinámica: " + dynamicLightsLabel(cfg)), btn -> {
                    cfg.dynamicLightsMode = (cfg.dynamicLightsMode + 1) % 3;
                    cfg.dynamicLights = cfg.dynamicLightsMode > 0;
                    ModdyOptiConfig.save();
                    btn.setMessage(Component.literal("Luz Dinámica: " + dynamicLightsLabel(cfg)));
                }).width(150).build(),
                toggleButton("Niebla (Fog)", () -> cfg.fogEnabled, v -> cfg.fogEnabled = v)
        );
        this.list.addSmall(
                toggleButton("Lluvia y Nieve", () -> cfg.renderWeather, v -> cfg.renderWeather = v),
                toggleButton("Nubes", () -> cfg.renderClouds, v -> cfg.renderClouds = v)
        );
        this.list.addSmall(
                toggleButton("Cielo", () -> cfg.renderSky, v -> cfg.renderSky = v),
                toggleButton("Viñeta (Vignette)", () -> cfg.renderVignette, v -> cfg.renderVignette = v)
        );
        this.list.addSmall(
                toggleButton("FOV Dinámico", () -> cfg.dynamicFov, v -> cfg.dynamicFov = v),
                toggleButton("Coordenadas HUD", () -> cfg.showCoords, v -> cfg.showCoords = v)
        );

        // === UTILIDADES Y ESTÉTICA ===
        this.list.addHeader(Component.literal("Utilidades y Estética"));
        this.list.addSmall(
                toggleButton("Zoom Suave (C)", () -> cfg.smoothZoom, v -> cfg.smoothZoom = v),
                toggleButton("Texturas Conectadas", () -> cfg.connectedTextures, v -> cfg.connectedTextures = v)
        );
        this.list.addSmall(
                toggleButton("Capas ModdyLauncher", () -> cfg.customCapesAndSkins, v -> cfg.customCapesAndSkins = v),
                toggleButton("Estilo ModdyLauncher", () -> cfg.customBranding, v -> cfg.customBranding = v)
        );

        // === SHADERS ===
        ShaderPackManager mgr = ShaderPackManager.getInstance();
        mgr.scanShaderPacks();

        this.list.addHeader(Component.literal("Shaders (" + mgr.getLastStatusMessage() + ")"));
        this.list.addSmall(
                Button.builder(Component.literal("Shaders: " + (cfg.shadersEnabled ? "ON" : "OFF")), btn -> {
                    cfg.shadersEnabled = !cfg.shadersEnabled;
                    ModdyOptiConfig.save();
                    mgr.reloadActiveShader(Minecraft.getInstance());
                    btn.setMessage(Component.literal("Shaders: " + (cfg.shadersEnabled ? "ON" : "OFF")));
                }).width(150).build(),
                Button.builder(Component.literal("Recargar Shaders (R)"), btn -> {
                    mgr.reloadActiveShader(Minecraft.getInstance());
                }).width(150).build()
        );

        List<ShaderPackInfo> packs = mgr.getAvailablePacks();
        if (packs.isEmpty()) {
            Button builtinBtn = Button.builder(
                    Component.literal("Usar Shader Built-in (ModdyOpti)"),
                    btn -> {
                        cfg.shadersEnabled = true;
                        cfg.activeShaderPack = ShaderPackManager.BUILTIN_PACK_NAME;
                        ModdyOptiConfig.save();
                        mgr.reloadActiveShader(Minecraft.getInstance());
                        Minecraft.getInstance().setScreen(new ModdyOptiScreen(this.lastScreen));
                    }).width(310).build();
            this.list.addSmall(List.of(builtinBtn));
        } else {
            for (ShaderPackInfo pack : packs) {
                boolean selected = pack.name().equals(cfg.activeShaderPack) && cfg.shadersEnabled;
                String label = (selected ? "[ACTIVO] " : "") + pack.name() + (pack.isZip() ? " (.zip)" : "");
                Button packBtn = Button.builder(Component.literal(label), btn -> {
                    cfg.shadersEnabled = true;
                    cfg.activeShaderPack = pack.name();
                    ModdyOptiConfig.save();
                    mgr.reloadActiveShader(Minecraft.getInstance());
                    Minecraft.getInstance().setScreen(new ModdyOptiScreen(this.lastScreen));
                }).width(310).build();
                this.list.addSmall(List.of(packBtn));
            }
        }
    }

    @Override
    protected void addFooter() {
        LinearLayout footer = this.layout.addToFooter(LinearLayout.horizontal().spacing(8));
        footer.addChild(Button.builder(Component.literal("Carpeta shaderpacks/"), btn -> {
            Util.getPlatform().openPath(ShaderPackManager.getInstance().getShaderPacksDir());
        }).width(150).build());
        footer.addChild(Button.builder(CommonComponents.GUI_DONE, btn -> this.onClose()).width(150).build());
    }

    @Override
    public void onClose() {
        ModdyOptiConfig.save();
        super.onClose();
    }

    private static Button toggleButton(String label, BooleanSupplier getter, Consumer<Boolean> setter) {
        return Button.builder(Component.literal(label + ": " + (getter.getAsBoolean() ? "ON" : "OFF")), btn -> {
            boolean next = !getter.getAsBoolean();
            setter.accept(next);
            ModdyOptiConfig.save();
            btn.setMessage(Component.literal(label + ": " + (next ? "ON" : "OFF")));
        }).width(150).build();
    }

    private static String dynamicLightsLabel(ModdyOptiConfig cfg) {
        if (!cfg.dynamicLights || cfg.dynamicLightsMode <= 0) {
            return "OFF";
        }
        return cfg.dynamicLightsMode == 1 ? "Rápido" : "Detallado";
    }
}
