package com.moddycraft.moddyopti.ui;

import com.moddycraft.moddyopti.compat.ModdyOptiCompat;
import com.moddycraft.moddyopti.config.ModdyOptiConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.OptionsList;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

/**
 * Shared builder that injects ModdyOpti's options directly into Minecraft's vanilla VideoSettingsScreen
 * (and into ModdyOptiScreen fallback when Sodium is active).
 */
public final class ModdyOptiOptionsHelper {

    private ModdyOptiOptionsHelper() {
    }

    public static void addModdyOptions(OptionsList list, Screen parent, boolean includeChunksSlider) {
        if (list == null) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        ModdyOptiConfig cfg = ModdyOptiConfig.get();
        boolean sodium = ModdyOptiCompat.isSodiumLoaded();

        // === RENDIMIENTO Y CHUNKS ===
        list.addHeader(Component.literal(sodium ? "ModdyOpti (Compatible con Sodium)" : "Rendimiento y Chunks (ModdyOpti)"));

        double brightNorm = Math.max(0.0, Math.min(1.0, cfg.brightness / 1.20));
        AbstractSliderButton brightnessSlider = new AbstractSliderButton(0, 0, 150, 20,
                Component.literal("Brillo+: " + Math.round(cfg.brightness * 100.0f) + "%"), brightNorm) {
            @Override
            protected void updateMessage() {
                int pct = (int) Math.round(this.value * 120.0);
                this.setMessage(Component.literal("Brillo+: " + pct + "%"));
            }

            @Override
            protected void applyValue() {
                float b = (float) (this.value * 1.20);
                cfg.brightness = b;
                mc.options.gamma().set(Math.min(1.0, (double) b));
                ModdyOptiConfig.save();
            }
        };

        if (includeChunksSlider) {
            int currentDist = mc.options.renderDistance().get();
            double distNorm = Math.max(0.0, Math.min(1.0, (currentDist - 2) / 30.0));
            AbstractSliderButton chunksSlider = new AbstractSliderButton(0, 0, 150, 20,
                    Component.literal("Chunks visibles: " + currentDist), distNorm) {
                @Override
                protected void updateMessage() {
                    int chunks = 2 + (int) Math.round(this.value * 30.0);
                    this.setMessage(Component.literal("Chunks visibles: " + chunks));
                }

                @Override
                protected void applyValue() {
                    int chunks = 2 + (int) Math.round(this.value * 30.0);
                    mc.options.renderDistance().set(chunks);
                }
            };
            list.addSmall(chunksSlider, brightnessSlider);
        } else {
            Button shadersBtn = Button.builder(
                    Component.literal("Shaders..."),
                    btn -> mc.setScreen(new ShadersScreen(parent))
            ).width(150).build();
            list.addSmall(shadersBtn, brightnessSlider);
        }

        Button chunkLoadBtn = Button.builder(
                Component.literal(sodium ? "Carga Chunks: Sodium" : "Carga Chunks: " + chunkLoadLabel(cfg.chunkLoadingMode)),
                btn -> {
                    cfg.chunkLoadingMode = (cfg.chunkLoadingMode + 1) % 3;
                    ModdyOptiConfig.save();
                    btn.setMessage(Component.literal("Carga Chunks: " + chunkLoadLabel(cfg.chunkLoadingMode)));
                }).width(150).build();
        chunkLoadBtn.active = !sodium;

        Button transBtn = Button.builder(Component.literal("Transparencias: " + (cfg.allowBlockTransparency ? "ON" : "OFF")), btn -> {
            cfg.allowBlockTransparency = !cfg.allowBlockTransparency;
            ModdyOptiConfig.save();
            btn.setMessage(Component.literal("Transparencias: " + (cfg.allowBlockTransparency ? "ON" : "OFF")));
            if (mc.levelRenderer != null) {
                mc.levelRenderer.allChanged();
            }
        }).width(150).build();
        list.addSmall(chunkLoadBtn, transBtn);

        list.addSmall(
                toggleButton("Entity Culling", () -> cfg.entityCulling, v -> cfg.entityCulling = v),
                toggleButton("Block Entity Culling", () -> cfg.blockEntityCulling, v -> cfg.blockEntityCulling = v)
        );
        list.addSmall(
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

        // === ILUMINACIÓN, 3D Y DETALLES ===
        list.addHeader(Component.literal("Iluminación, 3D y Detalles"));
        list.addSmall(
                Button.builder(Component.literal("Luz Dinámica: " + dynamicLightsLabel(cfg)), btn -> {
                    cfg.dynamicLightsMode = (cfg.dynamicLightsMode + 1) % 3;
                    cfg.dynamicLights = cfg.dynamicLightsMode > 0;
                    ModdyOptiConfig.save();
                    btn.setMessage(Component.literal("Luz Dinámica: " + dynamicLightsLabel(cfg)));
                }).width(150).build(),
                toggleButton("Ítems Luz en 3D", () -> cfg.render3DLuminousItems, v -> cfg.render3DLuminousItems = v)
        );
        list.addSmall(
                Button.builder(Component.literal("Filtro Texturas: " + textureFilterLabel(cfg.textureFilterMode)), btn -> {
                    cfg.textureFilterMode = (cfg.textureFilterMode + 1) % 3;
                    ModdyOptiConfig.save();
                    btn.setMessage(Component.literal("Filtro Texturas: " + textureFilterLabel(cfg.textureFilterMode)));
                }).width(150).build(),
                toggleButton("Niebla (Fog)", () -> cfg.fogEnabled, v -> cfg.fogEnabled = v)
        );
        list.addSmall(
                toggleButton("Lluvia y Nieve", () -> cfg.renderWeather, v -> cfg.renderWeather = v),
                toggleButton("Nubes", () -> cfg.renderClouds, v -> cfg.renderClouds = v)
        );
        list.addSmall(
                toggleButton("Cielo", () -> cfg.renderSky, v -> cfg.renderSky = v),
                toggleButton("Viñeta (Vignette)", () -> cfg.renderVignette, v -> cfg.renderVignette = v)
        );
        list.addSmall(
                toggleButton("Mostrar FPS", () -> cfg.showFps, v -> cfg.showFps = v),
                toggleButton("Coordenadas HUD", () -> cfg.showCoords, v -> cfg.showCoords = v)
        );

        // === UTILIDADES Y TEXTURE PACKS ===
        list.addHeader(Component.literal("Utilidades y Texture Packs"));
        list.addSmall(
                toggleButton("Zoom Suave (C)", () -> cfg.smoothZoom, v -> cfg.smoothZoom = v),
                toggleButton("FOV Dinámico", () -> cfg.dynamicFov, v -> cfg.dynamicFov = v)
        );
        list.addSmall(
                toggleButton("Texturas Conectadas", () -> cfg.connectedTextures, v -> cfg.connectedTextures = v),
                toggleButton("Respetar Pack GUI", () -> cfg.respectResourcePackGui, v -> cfg.respectResourcePackGui = v)
        );
        list.addSmall(
                toggleButton("Capas ModdyLauncher", () -> cfg.customCapesAndSkins, v -> cfg.customCapesAndSkins = v),
                toggleButton("Estilo ModdyLauncher", () -> cfg.customBranding, v -> cfg.customBranding = v)
        );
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

    private static String chunkLoadLabel(int mode) {
        return switch (mode) {
            case 1 -> "Fluida";
            case 2 -> "Agresiva";
            default -> "Vanilla";
        };
    }

    private static String textureFilterLabel(int mode) {
        return switch (mode) {
            case 1 -> "Sutil";
            case 2 -> "Vívido";
            default -> "OFF";
        };
    }
}
