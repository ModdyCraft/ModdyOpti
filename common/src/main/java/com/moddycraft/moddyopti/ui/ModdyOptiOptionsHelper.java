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
 * Populates an OptionsList with non-duplicate ModdyOpti options using lang keys.
 * When embedded in vanilla VideoSettingsScreen (includeVanillaDuplicates = false),
 * avoids duplicating vanilla Render Distance, Clouds, or the top Shaders button.
 */
public final class ModdyOptiOptionsHelper {

    private ModdyOptiOptionsHelper() {
    }

    public static void addModdyOptions(OptionsList list, Screen parent, boolean includeVanillaDuplicates) {
        if (list == null) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        ModdyOptiConfig cfg = ModdyOptiConfig.get();
        boolean sodium = ModdyOptiCompat.isSodiumLoaded();

        // === PERFORMANCE & CHUNKS ===
        list.addHeader(Component.translatable(
                sodium ? "moddyopti.header.performance_sodium" : "moddyopti.header.performance"));

        double brightNorm = Math.max(0.0, Math.min(1.0, cfg.brightness / 1.20));
        AbstractSliderButton brightnessSlider = new AbstractSliderButton(0, 0, 150, 20,
                Component.translatable("moddyopti.option.brightness_plus", Math.round(cfg.brightness * 100.0f)), brightNorm) {
            @Override
            protected void updateMessage() {
                int pct = (int) Math.round(this.value * 120.0);
                this.setMessage(Component.translatable("moddyopti.option.brightness_plus", pct));
            }

            @Override
            protected void applyValue() {
                float b = (float) (this.value * 1.20);
                cfg.brightness = b;
                mc.options.gamma().set(Math.min(1.0, (double) b));
                ModdyOptiConfig.save();
            }
        };

        Button chunkLoadBtn = Button.builder(
                chunkLoadText(sodium, cfg.chunkLoadingMode),
                btn -> {
                    cfg.chunkLoadingMode = (cfg.chunkLoadingMode + 1) % 3;
                    ModdyOptiConfig.save();
                    btn.setMessage(chunkLoadText(false, cfg.chunkLoadingMode));
                }).width(150).build();
        chunkLoadBtn.active = !sodium;

        if (includeVanillaDuplicates) {
            int currentDist = mc.options.renderDistance().get();
            double distNorm = Math.max(0.0, Math.min(1.0, (currentDist - 2) / 30.0));
            AbstractSliderButton chunksSlider = new AbstractSliderButton(0, 0, 150, 20,
                    Component.translatable("moddyopti.option.render_distance", currentDist), distNorm) {
                @Override
                protected void updateMessage() {
                    int chunks = 2 + (int) Math.round(this.value * 30.0);
                    this.setMessage(Component.translatable("moddyopti.option.render_distance", chunks));
                }

                @Override
                protected void applyValue() {
                    int chunks = 2 + (int) Math.round(this.value * 30.0);
                    mc.options.renderDistance().set(chunks);
                }
            };
            list.addSmall(chunksSlider, brightnessSlider);
        } else {
            list.addSmall(brightnessSlider, chunkLoadBtn);
        }

        Button transBtn = Button.builder(toggleText("moddyopti.option.block_transparency", cfg.allowBlockTransparency), btn -> {
            cfg.allowBlockTransparency = !cfg.allowBlockTransparency;
            ModdyOptiConfig.save();
            btn.setMessage(toggleText("moddyopti.option.block_transparency", cfg.allowBlockTransparency));
            if (mc.levelRenderer != null) {
                mc.levelRenderer.allChanged();
            }
        }).width(150).build();

        if (includeVanillaDuplicates) {
            list.addSmall(chunkLoadBtn, transBtn);
            list.addSmall(
                    toggleButton("moddyopti.option.entity_culling", () -> cfg.entityCulling, v -> cfg.entityCulling = v),
                    toggleButton("moddyopti.option.block_entity_culling", () -> cfg.blockEntityCulling, v -> cfg.blockEntityCulling = v)
            );
        } else {
            list.addSmall(
                    transBtn,
                    toggleButton("moddyopti.option.entity_culling", () -> cfg.entityCulling, v -> cfg.entityCulling = v)
            );
            list.addSmall(
                    toggleButton("moddyopti.option.block_entity_culling", () -> cfg.blockEntityCulling, v -> cfg.blockEntityCulling = v),
                    toggleButton("moddyopti.option.particle_optimization", () -> cfg.particleOptimization, v -> cfg.particleOptimization = v)
            );
        }

        Button maxParticlesBtn = Button.builder(
                Component.translatable("moddyopti.option.max_particles", cfg.maxParticles), btn -> {
                    cfg.maxParticles = switch (cfg.maxParticles) {
                        case 500 -> 1000;
                        case 1000 -> 1500;
                        case 1500 -> 3000;
                        default -> 500;
                    };
                    ModdyOptiConfig.save();
                    btn.setMessage(Component.translatable("moddyopti.option.max_particles", cfg.maxParticles));
                }).width(150).build();

        if (includeVanillaDuplicates) {
            list.addSmall(
                    toggleButton("moddyopti.option.particle_optimization", () -> cfg.particleOptimization, v -> cfg.particleOptimization = v),
                    maxParticlesBtn
            );
        } else {
            list.addSmall(
                    maxParticlesBtn,
                    toggleButton("moddyopti.option.show_fps", () -> cfg.showFps, v -> cfg.showFps = v)
            );
        }

        // === DYNAMIC LIGHTING, 3D & DETAILS ===
        list.addHeader(Component.translatable("moddyopti.header.lighting_details"));
        list.addSmall(
                Button.builder(dynamicLightsText(cfg), btn -> {
                    cfg.dynamicLightsMode = (cfg.dynamicLightsMode + 1) % 3;
                    cfg.dynamicLights = cfg.dynamicLightsMode > 0;
                    ModdyOptiConfig.save();
                    btn.setMessage(dynamicLightsText(cfg));
                }).width(150).build(),
                toggleButton("moddyopti.option.luminous_3d", () -> cfg.render3DLuminousItems, v -> cfg.render3DLuminousItems = v)
        );
        list.addSmall(
                Button.builder(textureFilterText(cfg.textureFilterMode), btn -> {
                    cfg.textureFilterMode = (cfg.textureFilterMode + 1) % 3;
                    ModdyOptiConfig.save();
                    btn.setMessage(textureFilterText(cfg.textureFilterMode));
                }).width(150).build(),
                toggleButton("moddyopti.option.fog", () -> cfg.fogEnabled, v -> cfg.fogEnabled = v)
        );
        list.addSmall(
                toggleButton("moddyopti.option.weather", () -> cfg.renderWeather, v -> cfg.renderWeather = v),
                toggleButton("moddyopti.option.sky", () -> cfg.renderSky, v -> cfg.renderSky = v)
        );
        list.addSmall(
                toggleButton("moddyopti.option.vignette", () -> cfg.renderVignette, v -> cfg.renderVignette = v),
                toggleButton("moddyopti.option.show_coords", () -> cfg.showCoords, v -> cfg.showCoords = v)
        );

        // === UTILITIES & RESOURCE PACKS ===
        list.addHeader(Component.translatable("moddyopti.header.utilities"));
        list.addSmall(
                toggleButton("moddyopti.option.smooth_zoom", () -> cfg.smoothZoom, v -> cfg.smoothZoom = v),
                toggleButton("moddyopti.option.dynamic_fov", () -> cfg.dynamicFov, v -> cfg.dynamicFov = v)
        );
        list.addSmall(
                toggleButton("moddyopti.option.connected_textures", () -> cfg.connectedTextures, v -> cfg.connectedTextures = v),
                toggleButton("moddyopti.option.respect_pack_gui", () -> cfg.respectResourcePackGui, v -> cfg.respectResourcePackGui = v)
        );
        list.addSmall(
                toggleButton("moddyopti.option.custom_capes", () -> cfg.customCapesAndSkins, v -> cfg.customCapesAndSkins = v),
                toggleButton("moddyopti.option.custom_branding", () -> cfg.customBranding, v -> cfg.customBranding = v)
        );
    }

    private static Button toggleButton(String labelKey, BooleanSupplier getter, Consumer<Boolean> setter) {
        return Button.builder(toggleText(labelKey, getter.getAsBoolean()), btn -> {
            boolean next = !getter.getAsBoolean();
            setter.accept(next);
            ModdyOptiConfig.save();
            btn.setMessage(toggleText(labelKey, next));
        }).width(150).build();
    }

    private static Component toggleText(String labelKey, boolean state) {
        return Component.translatable("moddyopti.option.toggle",
                Component.translatable(labelKey),
                Component.translatable(state ? "moddyopti.option.on" : "moddyopti.option.off"));
    }

    private static Component dynamicLightsText(ModdyOptiConfig cfg) {
        String key = (!cfg.dynamicLights || cfg.dynamicLightsMode <= 0)
                ? "moddyopti.option.dynamic_lights.off"
                : (cfg.dynamicLightsMode == 1 ? "moddyopti.option.dynamic_lights.fast" : "moddyopti.option.dynamic_lights.fancy");
        return Component.translatable("moddyopti.option.dynamic_lights", Component.translatable(key));
    }

    private static Component chunkLoadText(boolean sodium, int mode) {
        if (sodium) {
            return Component.translatable("moddyopti.option.chunk_loading.sodium");
        }
        String key = switch (mode) {
            case 1 -> "moddyopti.option.chunk_loading.smooth";
            case 2 -> "moddyopti.option.chunk_loading.aggressive";
            default -> "moddyopti.option.chunk_loading.vanilla";
        };
        return Component.translatable("moddyopti.option.chunk_loading", Component.translatable(key));
    }

    private static Component textureFilterText(int mode) {
        String key = switch (mode) {
            case 1 -> "moddyopti.option.texture_filter.subtle";
            case 2 -> "moddyopti.option.texture_filter.vivid";
            default -> "moddyopti.option.texture_filter.off";
        };
        return Component.translatable("moddyopti.option.texture_filter", Component.translatable(key));
    }
}
