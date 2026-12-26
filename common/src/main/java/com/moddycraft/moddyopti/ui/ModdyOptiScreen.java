package com.moddycraft.moddyopti.ui;

import com.moddycraft.moddyopti.config.ModdyOptiConfig;
import com.moddycraft.moddyopti.shader.ShaderPackInfo;
import com.moddycraft.moddyopti.shader.ShaderPackManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Util;

import java.util.List;

/**
 * ModdyOpti configuration screen styled with ModdyLauncher's dark minimalist aesthetic:
 * Pure black (#000000 / #0D0D0D), crisp borders, orange accent (#FF7719), instant transitions.
 */
public class ModdyOptiScreen extends Screen {
    private enum Tab {
        PERFORMANCE("Rendimiento"),
        SHADERS("Shaders"),
        UTILITIES("Utilidades");

        final String label;

        Tab(String label) {
            this.label = label;
        }
    }

    private final Screen parent;
    private Tab activeTab = Tab.PERFORMANCE;

    public ModdyOptiScreen(Screen parent) {
        super(Component.literal("ModdyOpti"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        this.clearWidgets();

        int centerX = this.width / 2;
        int tabWidth = 100;
        int tabGap = 6;
        int totalTabWidth = (tabWidth * 3) + (tabGap * 2);
        int tabStartX = centerX - (totalTabWidth / 2);
        int tabY = 36;

        // Instant tab switcher buttons
        for (int i = 0; i < Tab.values().length; i++) {
            Tab tab = Tab.values()[i];
            String label = (tab == activeTab ? "> " : "") + tab.label;
            this.addRenderableWidget(Button.builder(Component.literal(label), btn -> {
                this.activeTab = tab;
                this.init();
            }).bounds(tabStartX + i * (tabWidth + tabGap), tabY, tabWidth, 20).build());
        }

        int contentX = centerX - 155;
        int contentY = 68;
        int btnW = 150;
        int btnH = 20;
        int gapX = 10;
        int gapY = 26;

        ModdyOptiConfig cfg = ModdyOptiConfig.get();

        if (activeTab == Tab.PERFORMANCE) {
            addToggle(contentX, contentY, btnW, btnH, "Entity Culling", cfg.entityCulling, val -> {
                cfg.entityCulling = val;
                ModdyOptiConfig.save();
            });
            addToggle(contentX + btnW + gapX, contentY, btnW, btnH, "Block Entity Culling", cfg.blockEntityCulling, val -> {
                cfg.blockEntityCulling = val;
                ModdyOptiConfig.save();
            });
            addToggle(contentX, contentY + gapY, btnW, btnH, "Opt. Partículas", cfg.particleOptimization, val -> {
                cfg.particleOptimization = val;
                ModdyOptiConfig.save();
            });
            addToggle(contentX + btnW + gapX, contentY + gapY, btnW, btnH, "Opt. Chunks OpenGL", cfg.optimizeChunkStateChanges, val -> {
                cfg.optimizeChunkStateChanges = val;
                ModdyOptiConfig.save();
            });
            this.addRenderableWidget(Button.builder(
                    Component.literal("Límite Partículas: " + cfg.maxParticles),
                    btn -> {
                        cfg.maxParticles = switch (cfg.maxParticles) {
                            case 500 -> 1000;
                            case 1000 -> 1500;
                            case 1500 -> 3000;
                            default -> 500;
                        };
                        ModdyOptiConfig.save();
                        this.init();
                    }).bounds(contentX, contentY + gapY * 2, btnW * 2 + gapX, btnH).build());
        } else if (activeTab == Tab.SHADERS) {
            ShaderPackManager mgr = ShaderPackManager.getInstance();
            mgr.scanShaderPacks();

            addToggle(contentX, contentY, btnW, btnH, "Shaders", cfg.shadersEnabled, val -> {
                cfg.shadersEnabled = val;
                ModdyOptiConfig.save();
                mgr.reloadActiveShader(Minecraft.getInstance());
            });
            this.addRenderableWidget(Button.builder(Component.literal("Recargar Shaders (R)"), btn -> {
                mgr.reloadActiveShader(Minecraft.getInstance());
                this.init();
            }).bounds(contentX + btnW + gapX, contentY, btnW, btnH).build());

            // List discovered shaderpacks (up to 4 visible slots in base UI)
            List<ShaderPackInfo> packs = mgr.getAvailablePacks();
            int listY = contentY + gapY + 4;
            if (packs.isEmpty()) {
                this.addRenderableWidget(Button.builder(
                        Component.literal("Sin shaderpacks en shaderpacks/ (Usar Built-in)"),
                        btn -> {
                            cfg.shadersEnabled = true;
                            cfg.activeShaderPack = ShaderPackManager.BUILTIN_PACK_NAME;
                            ModdyOptiConfig.save();
                            mgr.reloadActiveShader(Minecraft.getInstance());
                            this.init();
                        }).bounds(contentX, listY, btnW * 2 + gapX, btnH).build());
            } else {
                int maxShow = Math.min(4, packs.size());
                for (int i = 0; i < maxShow; i++) {
                    ShaderPackInfo pack = packs.get(i);
                    boolean selected = pack.name().equals(cfg.activeShaderPack) && cfg.shadersEnabled;
                    String prefix = selected ? "[ACTIVO] " : "";
                    this.addRenderableWidget(Button.builder(
                            Component.literal(prefix + pack.name() + (pack.isZip() ? " (.zip)" : " (dir)")),
                            btn -> {
                                cfg.shadersEnabled = true;
                                cfg.activeShaderPack = pack.name();
                                ModdyOptiConfig.save();
                                mgr.reloadActiveShader(Minecraft.getInstance());
                                this.init();
                            }).bounds(contentX, listY + i * 24, btnW * 2 + gapX, 20).build());
                }
            }

            // Open shaderpacks folder button
            this.addRenderableWidget(Button.builder(Component.literal("Abrir carpeta shaderpacks/"), btn -> {
                Util.getPlatform().openPath(mgr.getShaderPacksDir());
            }).bounds(contentX, this.height - 56, btnW * 2 + gapX, btnH).build());
        } else if (activeTab == Tab.UTILITIES) {
            addToggle(contentX, contentY, btnW, btnH, "Zoom Suave", cfg.smoothZoom, val -> {
                cfg.smoothZoom = val;
                ModdyOptiConfig.save();
            });
            addToggle(contentX + btnW + gapX, contentY, btnW, btnH, "Dynamic Lights", cfg.dynamicLights, val -> {
                cfg.dynamicLights = val;
                ModdyOptiConfig.save();
            });
            addToggle(contentX, contentY + gapY, btnW, btnH, "Texturas Conectadas", cfg.connectedTextures, val -> {
                cfg.connectedTextures = val;
                ModdyOptiConfig.save();
            });
            addToggle(contentX + btnW + gapX, contentY + gapY, btnW, btnH, "Capas ModdyLauncher", cfg.customCapesAndSkins, val -> {
                cfg.customCapesAndSkins = val;
                ModdyOptiConfig.save();
            });
            addToggle(contentX, contentY + gapY * 2, btnW * 2 + gapX, btnH, "Logo ModdyLauncher (Branding)", cfg.customBranding, val -> {
                cfg.customBranding = val;
                ModdyOptiConfig.save();
            });
        }

        // Done button
        this.addRenderableWidget(Button.builder(Component.literal("Hecho"), btn -> this.onClose())
                .bounds(centerX - 75, this.height - 30, 150, 20).build());
    }

    private void addToggle(int x, int y, int w, int h, String label, boolean current, java.util.function.Consumer<Boolean> setter) {
        String state = current ? "ON" : "OFF";
        this.addRenderableWidget(Button.builder(Component.literal(label + ": " + state), btn -> {
            setter.accept(!current);
            this.init();
        }).bounds(x, y, w, h).build());
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        // Pure black background
        graphics.fill(0, 0, this.width, this.height, ModdyTheme.BG_PURE_BLACK);

        // Top orange accent bar
        graphics.fill(0, 0, this.width, 2, ModdyTheme.ACCENT_ORANGE);

        // Main panel frame
        int panelW = 340;
        int panelX = (this.width - panelW) / 2;
        int panelTop = 28;
        int panelBottom = this.height - 62;
        graphics.fill(panelX, panelTop, panelX + panelW, panelBottom, ModdyTheme.BG_PANEL);
        graphics.outline(panelX, panelTop, panelW, panelBottom - panelTop, ModdyTheme.BORDER_SUBTLE);

        // Title header
        graphics.centeredText(this.font, "MODDYOPTI", this.width / 2, 12, ModdyTheme.ACCENT_ORANGE);

        // Shader status footer when on Shaders tab
        if (activeTab == Tab.SHADERS) {
            String status = ShaderPackManager.getInstance().getLastStatusMessage();
            int color = ShaderPackManager.getInstance().hasError() ? ModdyTheme.TEXT_ERROR : ModdyTheme.TEXT_SECONDARY;
            graphics.centeredText(this.font, status, this.width / 2, panelBottom - 16, color);
        }

        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public void onClose() {
        ModdyOptiConfig.save();
        if (this.minecraft != null) {
            this.minecraft.setScreen(this.parent);
        }
    }
}
