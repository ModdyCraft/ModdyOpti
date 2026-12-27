package com.moddycraft.moddyopti.ui;

import com.moddycraft.moddyopti.compat.CompatDetector;
import com.moddycraft.moddyopti.profile.ModdyProfile;
import com.moddycraft.moddyopti.profile.ProfileManager;
import com.moddycraft.moddyopti.profile.ProfilePreset;
import com.moddycraft.moddyopti.shaders.ShaderBridge;
import com.moddycraft.moddyopti.shaders.ShaderPackEntry;
import com.moddycraft.moddyopti.utilities.ModdyKeybinds;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Util;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Minimalist pure-black (#000000) + vibrant orange (#FF7719) ModdyOpti configuration screen.
 * Features a floating Search bar across all settings, 4 clean tabs, instant transitions,
 * performance impact badges, and immediate sync to config/moddyopti-profile.json.
 */
public class ModdySettingsScreen extends Screen {

    public enum Tab {
        GENERAL("General"),
        QUALITY("Quality & Graphics"),
        UTILITIES("Utilities"),
        SHADERS("Shaders & Advanced");

        final String label;

        Tab(String label) {
            this.label = label;
        }
    }

    private enum RebindTarget {
        NONE, ZOOM, MENU, RELOAD_SHADERS
    }

    private record Entry(Tab tab, String searchKeywords, AbstractWidget widget) {
    }

    private final Screen parent;
    private Tab activeTab = Tab.GENERAL;
    private String searchQuery = "";
    private int scrollOffset = 0;
    private int maxScroll = 0;
    private RebindTarget rebindTarget = RebindTarget.NONE;

    private EditBox searchBox;
    private final List<Entry> allEntries = new ArrayList<>();
    private final List<AbstractWidget> visibleEntries = new ArrayList<>();

    private int panelX, panelY, panelW, panelH;
    private int listTop, listBottom;

    public ModdySettingsScreen(Screen parent) {
        super(Component.literal("ModdyOpti"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        this.clearWidgets();
        allEntries.clear();
        visibleEntries.clear();

        panelW = Math.min(480, this.width - 28);
        panelX = (this.width - panelW) / 2;
        panelY = 12;
        panelH = this.height - 24;

        // Floating Search bar at top-right of header
        int searchW = Math.min(180, panelW / 2 - 12);
        searchBox = new EditBox(this.font, panelX + panelW - searchW - 10, panelY + 8, searchW, 18, Component.literal("Search"));
        searchBox.setHint(Component.literal("Search... (zoom, fog, shadows)"));
        searchBox.setValue(searchQuery);
        searchBox.setResponder(q -> {
            if (!q.equals(this.searchQuery)) {
                this.searchQuery = q;
                this.scrollOffset = 0;
                rebuildVisibleList();
            }
        });
        this.addRenderableWidget(searchBox);

        // 4 Clean Tabs (instant switching, zero animation)
        int tabY = panelY + 34;
        int tabCount = Tab.values().length;
        int tabW = (panelW - 20) / tabCount;
        for (int i = 0; i < tabCount; i++) {
            Tab tab = Tab.values()[i];
            int tx = panelX + 10 + (i * tabW);
            int tw = (i == tabCount - 1) ? (panelX + panelW - 10 - tx) : tabW;
            this.addRenderableWidget(new ModdyWidgets.TabButton(tx, tabY, tw, 22, tab.label, tab == activeTab && searchQuery.isBlank(), () -> {
                this.activeTab = tab;
                this.searchQuery = "";
                if (this.searchBox != null) this.searchBox.setValue("");
                this.scrollOffset = 0;
                this.rebindTarget = RebindTarget.NONE;
                this.init();
            }));
        }

        listTop = tabY + 30;
        listBottom = panelY + panelH - 34;

        buildAllOptionEntries();
        rebuildVisibleList();

        // Footer Done button
        this.addRenderableWidget(new ModdyWidgets.ActionButton(
                panelX + panelW - 92, panelY + panelH - 26, 82, 20, "Done", true, this::onClose));
    }

    private void buildAllOptionEntries() {
        Minecraft mc = Minecraft.getInstance();
        ModdyProfile p = ProfileManager.get();
        int rowW = panelW - 28;

        // ================= TAB 1: GENERAL =================
        ProfilePreset[] presets = ProfilePreset.values();
        double presetNorm = (double) p.preset.ordinal() / (double) (presets.length - 1);
        addEntry(Tab.GENERAL, "profile preset max fps balanced quality pvp survival shaders custom",
                new ModdyWidgets.Slider(0, 0, rowW, 22, presetNorm,
                        v -> "Performance Profile: " + presets[(int) Math.round(v * (presets.length - 1))].displayName(),
                        v -> {
                            ProfilePreset chosen = presets[(int) Math.round(v * (presets.length - 1))];
                            if (chosen != p.preset) {
                                ProfileManager.applyPreset(chosen);
                                this.init();
                            }
                        }));

        addEntry(Tab.GENERAL, "display fullscreen window mode",
                toggleEntry("Display Mode", p.general.fullscreen ? "Fullscreen" : "Windowed", p.general.fullscreen, ModdyWidgets.Impact.NONE, btn -> {
                    p.general.fullscreen = !p.general.fullscreen;
                    ProfileManager.syncToMinecraftOptions();
                    ProfileManager.markCustomAndSave();
                    btn.setState(p.general.fullscreen ? "Fullscreen" : "Windowed", p.general.fullscreen);
                }));

        addEntry(Tab.GENERAL, "fps limit framerate cap max",
                new ModdyWidgets.Slider(0, 0, rowW, 22, (p.general.fpsLimit - 10) / 250.0,
                        v -> {
                            int fps = 10 + (int) Math.round(v * 25.0) * 10;
                            return "FPS Limit: " + (fps >= 260 ? "Unlimited" : fps + " FPS");
                        },
                        v -> {
                            p.general.fpsLimit = 10 + (int) Math.round(v * 25.0) * 10;
                            ProfileManager.syncToMinecraftOptions();
                            ProfileManager.markCustomAndSave();
                        }));

        addEntry(Tab.GENERAL, "vsync vertical sync screen tearing",
                toggleEntry("V-Sync", p.general.vsync ? "ON" : "OFF", p.general.vsync, ModdyWidgets.Impact.LOW, btn -> {
                    p.general.vsync = !p.general.vsync;
                    ProfileManager.syncToMinecraftOptions();
                    ProfileManager.markCustomAndSave();
                    btn.setState(p.general.vsync ? "ON" : "OFF", p.general.vsync);
                }));

        addEntry(Tab.GENERAL, "render distance chunks view",
                new ModdyWidgets.Slider(0, 0, rowW, 22, (p.general.renderDistance - 2) / 30.0,
                        v -> "Render Distance: " + (2 + (int) Math.round(v * 30.0)) + " chunks",
                        v -> {
                            p.general.renderDistance = 2 + (int) Math.round(v * 30.0);
                            ProfileManager.syncToMinecraftOptions();
                            ProfileManager.markCustomAndSave();
                        }));

        addEntry(Tab.GENERAL, "simulation distance chunks tick",
                new ModdyWidgets.Slider(0, 0, rowW, 22, (p.general.simulationDistance - 5) / 27.0,
                        v -> "Simulation Distance: " + (5 + (int) Math.round(v * 27.0)) + " chunks",
                        v -> {
                            p.general.simulationDistance = 5 + (int) Math.round(v * 27.0);
                            ProfileManager.syncToMinecraftOptions();
                            ProfileManager.markCustomAndSave();
                        }));

        // ================= TAB 2: QUALITY & GRAPHICS =================
        addEntry(Tab.QUALITY, "clouds sky fast fancy off",
                toggleEntry("Clouds", cloudsLabel(p.quality.clouds), p.quality.clouds > 0, ModdyWidgets.Impact.LOW, btn -> {
                    p.quality.clouds = (p.quality.clouds + 1) % 3;
                    ProfileManager.syncToMinecraftOptions();
                    ProfileManager.markCustomAndSave();
                    btn.setState(cloudsLabel(p.quality.clouds), p.quality.clouds > 0);
                }));

        addEntry(Tab.QUALITY, "particles minimal decreased all effects",
                toggleEntry("Particles", particlesLabel(p.quality.particles), p.quality.particles > 0, ModdyWidgets.Impact.MEDIUM, btn -> {
                    p.quality.particles = (p.quality.particles + 1) % 3;
                    ProfileManager.syncToMinecraftOptions();
                    ProfileManager.markCustomAndSave();
                    btn.setState(particlesLabel(p.quality.particles), p.quality.particles > 0);
                }));

        addEntry(Tab.QUALITY, "entity shadows mob ground",
                toggleEntry("Entity Shadows", p.quality.entityShadows ? "ON" : "OFF", p.quality.entityShadows, ModdyWidgets.Impact.MEDIUM, btn -> {
                    p.quality.entityShadows = !p.quality.entityShadows;
                    ProfileManager.syncToMinecraftOptions();
                    ProfileManager.markCustomAndSave();
                    btn.setState(p.quality.entityShadows ? "ON" : "OFF", p.quality.entityShadows);
                }));

        addEntry(Tab.QUALITY, "water lava animations fluid textures",
                toggleEntry("Water / Lava Animations", p.quality.waterLavaAnimations ? "ON" : "OFF", p.quality.waterLavaAnimations, ModdyWidgets.Impact.MEDIUM, btn -> {
                    p.quality.waterLavaAnimations = !p.quality.waterLavaAnimations;
                    ProfileManager.markCustomAndSave();
                    btn.setState(p.quality.waterLavaAnimations ? "ON" : "OFF", p.quality.waterLavaAnimations);
                }));

        addEntry(Tab.QUALITY, "smooth lighting ambient occlusion ao",
                toggleEntry("Smooth Lighting", p.quality.smoothLighting ? "ON" : "OFF", p.quality.smoothLighting, ModdyWidgets.Impact.HIGH, btn -> {
                    p.quality.smoothLighting = !p.quality.smoothLighting;
                    ProfileManager.syncToMinecraftOptions();
                    ProfileManager.markCustomAndSave();
                    btn.setState(p.quality.smoothLighting ? "ON" : "OFF", p.quality.smoothLighting);
                }));

        addEntry(Tab.QUALITY, "fog disable mist distance",
                toggleEntry("Fog", p.quality.fogEnabled ? "ON" : "OFF", p.quality.fogEnabled, ModdyWidgets.Impact.LOW, btn -> {
                    p.quality.fogEnabled = !p.quality.fogEnabled;
                    ProfileManager.markCustomAndSave();
                    btn.setState(p.quality.fogEnabled ? "ON" : "OFF", p.quality.fogEnabled);
                }));

        addEntry(Tab.QUALITY, "custom skies skybox stars sun moon",
                toggleEntry("Custom Skies", p.quality.customSkies ? "ON" : "OFF", p.quality.customSkies, ModdyWidgets.Impact.LOW, btn -> {
                    p.quality.customSkies = !p.quality.customSkies;
                    ProfileManager.markCustomAndSave();
                    btn.setState(p.quality.customSkies ? "ON" : "OFF", p.quality.customSkies);
                }));

        addEntry(Tab.QUALITY, "loading screen splash logo orange m branding",
                toggleEntry("Moddy Loading Screen", p.quality.customLoadingScreen ? "ON" : "OFF", p.quality.customLoadingScreen, ModdyWidgets.Impact.LOW, btn -> {
                    p.quality.customLoadingScreen = !p.quality.customLoadingScreen;
                    ProfileManager.markCustomAndSave();
                    btn.setState(p.quality.customLoadingScreen ? "ON" : "OFF", p.quality.customLoadingScreen);
                }));

        // ================= TAB 3: UTILITIES =================
        addEntry(Tab.UTILITIES, "zoom smooth progressive",
                toggleEntry("Smooth Zoom", p.utilities.smoothZoom ? "ON" : "OFF", p.utilities.smoothZoom, ModdyWidgets.Impact.NONE, btn -> {
                    p.utilities.smoothZoom = !p.utilities.smoothZoom;
                    ProfileManager.save();
                    btn.setState(p.utilities.smoothZoom ? "ON" : "OFF", p.utilities.smoothZoom);
                }));

        addEntry(Tab.UTILITIES, "zoom smooth camera sensitivity",
                toggleEntry("Zoom Smooth Camera", p.utilities.zoomSmoothCamera ? "ON" : "OFF", p.utilities.zoomSmoothCamera, ModdyWidgets.Impact.NONE, btn -> {
                    p.utilities.zoomSmoothCamera = !p.utilities.zoomSmoothCamera;
                    ProfileManager.save();
                    btn.setState(p.utilities.zoomSmoothCamera ? "ON" : "OFF", p.utilities.zoomSmoothCamera);
                }));

        addEntry(Tab.UTILITIES, "zoom level magnification fov",
                new ModdyWidgets.Slider(0, 0, rowW, 22, (p.utilities.zoomDivisor - 2.0) / 8.0,
                        v -> String.format("Default Zoom Level: %.1fx", 2.0 + v * 8.0),
                        v -> {
                            p.utilities.zoomDivisor = (float) (2.0 + v * 8.0);
                            ProfileManager.save();
                        }));

        addEntry(Tab.UTILITIES, "dynamic lights torch lantern lava cave",
                toggleEntry("Dynamic Lights", dynamicLightsLabel(p.utilities.dynamicLights), p.utilities.dynamicLights > 0, ModdyWidgets.Impact.MEDIUM, btn -> {
                    p.utilities.dynamicLights = (p.utilities.dynamicLights + 1) % 3;
                    ProfileManager.markCustomAndSave();
                    btn.setState(dynamicLightsLabel(p.utilities.dynamicLights), p.utilities.dynamicLights > 0);
                }));

        addEntry(Tab.UTILITIES, "connected textures ctm glass bookshelf",
                toggleEntry("Connected Textures (CTM)", p.utilities.connectedTextures ? "ON" : "OFF", p.utilities.connectedTextures, ModdyWidgets.Impact.LOW, btn -> {
                    p.utilities.connectedTextures = !p.utilities.connectedTextures;
                    ProfileManager.save();
                    btn.setState(p.utilities.connectedTextures ? "ON" : "OFF", p.utilities.connectedTextures);
                }));

        addEntry(Tab.UTILITIES, "emissive textures glow",
                toggleEntry("Emissive Textures", p.utilities.emissiveTextures ? "ON" : "OFF", p.utilities.emissiveTextures, ModdyWidgets.Impact.LOW, btn -> {
                    p.utilities.emissiveTextures = !p.utilities.emissiveTextures;
                    ProfileManager.save();
                    btn.setState(p.utilities.emissiveTextures ? "ON" : "OFF", p.utilities.emissiveTextures);
                }));

        addEntry(Tab.UTILITIES, "hud overlay fps 1% low ram coords",
                toggleEntry("Minimalist HUD (FPS / 1% Low / RAM / XYZ)", p.utilities.minimalistHud ? "ON" : "OFF", p.utilities.minimalistHud, ModdyWidgets.Impact.LOW, btn -> {
                    p.utilities.minimalistHud = !p.utilities.minimalistHud;
                    ProfileManager.save();
                    btn.setState(p.utilities.minimalistHud ? "ON" : "OFF", p.utilities.minimalistHud);
                }));

        // Quick-Rebind Keybinds
        addEntry(Tab.UTILITIES, "keybind zoom key rebind",
                toggleEntry("Keybind: Zoom", rebindTarget == RebindTarget.ZOOM ? "Press key..." : ModdyKeybinds.keyName(p.keybinds.zoomKey),
                        rebindTarget == RebindTarget.ZOOM, ModdyWidgets.Impact.NONE, btn -> {
                            rebindTarget = RebindTarget.ZOOM;
                            this.init();
                        }));

        addEntry(Tab.UTILITIES, "keybind menu settings key rebind",
                toggleEntry("Keybind: ModdyOpti Menu", rebindTarget == RebindTarget.MENU ? "Press key..." : ModdyKeybinds.keyName(p.keybinds.menuKey),
                        rebindTarget == RebindTarget.MENU, ModdyWidgets.Impact.NONE, btn -> {
                            rebindTarget = RebindTarget.MENU;
                            this.init();
                        }));

        addEntry(Tab.UTILITIES, "keybind reload shaders key rebind",
                toggleEntry("Keybind: Reload Shaders", rebindTarget == RebindTarget.RELOAD_SHADERS ? "Press key..." : ModdyKeybinds.keyName(p.keybinds.reloadShadersKey),
                        rebindTarget == RebindTarget.RELOAD_SHADERS, ModdyWidgets.Impact.NONE, btn -> {
                            rebindTarget = RebindTarget.RELOAD_SHADERS;
                            this.init();
                        }));

        // ================= TAB 4: SHADERS & ADVANCED =================
        ShaderBridge sb = ShaderBridge.getInstance();
        sb.scan();

        addEntry(Tab.SHADERS, "shaders enable toggle iris",
                toggleEntry("Shaders (" + sb.getStatusText() + ")", p.shaders.enabled ? "ON" : "OFF", p.shaders.enabled, ModdyWidgets.Impact.HIGH, btn -> {
                    p.shaders.enabled = !p.shaders.enabled;
                    ProfileManager.markCustomAndSave();
                    sb.reload(mc);
                    btn.setState(p.shaders.enabled ? "ON" : "OFF", p.shaders.enabled);
                }));

        addEntry(Tab.SHADERS, "shaders reload hot reload",
                new ModdyWidgets.ActionButton(0, 0, rowW, 22, "Reload Shaders & Scan shaderpacks/", false, () -> {
                    sb.reload(mc);
                    this.init();
                }));

        addEntry(Tab.SHADERS, "shaders folder open directory",
                new ModdyWidgets.ActionButton(0, 0, rowW, 22, "Open shaderpacks/ Folder", false, () -> {
                    Util.getPlatform().openPath(sb.getShaderPacksDir());
                }));

        // Shaderpack entries (Built-in + discovered)
        boolean builtinSel = ShaderBridge.BUILTIN_PACK.equals(p.shaders.activePack) && p.shaders.enabled;
        addEntry(Tab.SHADERS, "shaderpack builtin default",
                toggleEntry("Pack: " + ShaderBridge.BUILTIN_PACK, builtinSel ? "ACTIVE" : "Select", builtinSel, ModdyWidgets.Impact.NONE, btn -> {
                    p.shaders.enabled = true;
                    p.shaders.activePack = ShaderBridge.BUILTIN_PACK;
                    ProfileManager.markCustomAndSave();
                    sb.reload(mc);
                    this.init();
                }));

        for (ShaderPackEntry pack : sb.getPacks()) {
            boolean sel = pack.name().equals(p.shaders.activePack) && p.shaders.enabled;
            addEntry(Tab.SHADERS, "shaderpack " + pack.name().toLowerCase(Locale.ROOT),
                    toggleEntry("Pack: " + pack.name(), sel ? "ACTIVE" : "Select", sel, ModdyWidgets.Impact.NONE, btn -> {
                        p.shaders.enabled = true;
                        p.shaders.activePack = pack.name();
                        ProfileManager.markCustomAndSave();
                        sb.reload(mc);
                        this.init();
                    }));
        }

        int maxThreads = Math.max(2, Runtime.getRuntime().availableProcessors());
        addEntry(Tab.SHADERS, "cpu threads chunk rebuild async",
                new ModdyWidgets.Slider(0, 0, rowW, 22, (double) (p.performance.chunkBuildThreads - 1) / (double) Math.max(1, maxThreads - 1),
                        v -> "CPU Chunk Threads: " + (1 + (int) Math.round(v * (maxThreads - 1))),
                        v -> {
                            p.performance.chunkBuildThreads = 1 + (int) Math.round(v * (maxThreads - 1));
                            ProfileManager.markCustomAndSave();
                        }));

        addEntry(Tab.SHADERS, "dynamic resolution scaling world scale",
                toggleEntry("Dynamic Resolution Scaling", p.performance.dynamicResolution ? "ON" : "OFF", p.performance.dynamicResolution, ModdyWidgets.Impact.HIGH, btn -> {
                    p.performance.dynamicResolution = !p.performance.dynamicResolution;
                    ProfileManager.markCustomAndSave();
                    btn.setState(p.performance.dynamicResolution ? "ON" : "OFF", p.performance.dynamicResolution);
                }));

        addEntry(Tab.SHADERS, "dynamic resolution target fps",
                new ModdyWidgets.Slider(0, 0, rowW, 22, (p.performance.dynamicResolutionTargetFps - 30) / 114.0,
                        v -> "Dynamic Res Target FPS: " + (30 + (int) Math.round(v * 114.0)) + " FPS",
                        v -> {
                            p.performance.dynamicResolutionTargetFps = 30 + (int) Math.round(v * 114.0);
                            ProfileManager.markCustomAndSave();
                        }));

        addEntry(Tab.SHADERS, "auto render distance elytra flight speed",
                toggleEntry("Auto Render Distance (Elytra/Fast Move)", p.performance.autoRenderDistance ? "ON" : "OFF", p.performance.autoRenderDistance, ModdyWidgets.Impact.MEDIUM, btn -> {
                    p.performance.autoRenderDistance = !p.performance.autoRenderDistance;
                    ProfileManager.markCustomAndSave();
                    btn.setState(p.performance.autoRenderDistance ? "ON" : "OFF", p.performance.autoRenderDistance);
                }));

        addEntry(Tab.SHADERS, "entity culling mobs occlusion",
                toggleEntry("Entity Culling", p.performance.entityCulling ? "ON" : "OFF", p.performance.entityCulling, ModdyWidgets.Impact.HIGH, btn -> {
                    p.performance.entityCulling = !p.performance.entityCulling;
                    ProfileManager.markCustomAndSave();
                    btn.setState(p.performance.entityCulling ? "ON" : "OFF", p.performance.entityCulling);
                }));

        addEntry(Tab.SHADERS, "block entity culling chests signs",
                toggleEntry("Block Entity Culling", p.performance.blockEntityCulling ? "ON" : "OFF", p.performance.blockEntityCulling, ModdyWidgets.Impact.MEDIUM, btn -> {
                    p.performance.blockEntityCulling = !p.performance.blockEntityCulling;
                    ProfileManager.markCustomAndSave();
                    btn.setState(p.performance.blockEntityCulling ? "ON" : "OFF", p.performance.blockEntityCulling);
                }));

        addEntry(Tab.SHADERS, "cave occlusion culling walls",
                toggleEntry("Cave / Wall Occlusion Culling", p.performance.caveOcclusionCulling ? "ON" : "OFF", p.performance.caveOcclusionCulling, ModdyWidgets.Impact.HIGH, btn -> {
                    p.performance.caveOcclusionCulling = !p.performance.caveOcclusionCulling;
                    ProfileManager.markCustomAndSave();
                    btn.setState(p.performance.caveOcclusionCulling ? "ON" : "OFF", p.performance.caveOcclusionCulling);
                }));
    }

    private void rebuildVisibleList() {
        for (AbstractWidget w : visibleEntries) {
            this.removeWidget(w);
        }
        visibleEntries.clear();

        String q = searchQuery.trim().toLowerCase(Locale.ROOT);
        boolean searching = !q.isEmpty();

        List<AbstractWidget> matched = new ArrayList<>();
        for (Entry e : allEntries) {
            if (searching) {
                if (e.searchKeywords.contains(q) || e.widget.getMessage().getString().toLowerCase(Locale.ROOT).contains(q)) {
                    matched.add(e.widget);
                }
            } else if (e.tab == activeTab) {
                matched.add(e.widget);
            }
        }

        int rowHeight = 26;
        int totalHeight = matched.size() * rowHeight;
        int viewHeight = Math.max(40, listBottom - listTop);
        maxScroll = Math.max(0, totalHeight - viewHeight);
        scrollOffset = Math.max(0, Math.min(maxScroll, scrollOffset));

        int startX = panelX + 14;
        for (int i = 0; i < matched.size(); i++) {
            AbstractWidget w = matched.get(i);
            int y = listTop + (i * rowHeight) - scrollOffset;
            w.setPosition(startX, y);
            if (y >= listTop - 4 && y + w.getHeight() <= listBottom + 4) {
                visibleEntries.add(w);
                this.addRenderableWidget(w);
            }
        }
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (maxScroll > 0) {
            scrollOffset = Math.max(0, Math.min(maxScroll, scrollOffset - (int) (scrollY * 22)));
            rebuildVisibleList();
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (rebindTarget != RebindTarget.NONE) {
            int key = event.key();
            if (key != GLFW.GLFW_KEY_ESCAPE) {
                switch (rebindTarget) {
                    case ZOOM -> ModdyKeybinds.rebindZoom(key);
                    case MENU -> ModdyKeybinds.rebindMenu(key);
                    case RELOAD_SHADERS -> ModdyKeybinds.rebindReloadShaders(key);
                    default -> {
                    }
                }
            }
            rebindTarget = RebindTarget.NONE;
            this.init();
            return true;
        }
        return super.keyPressed(event);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        // Pure black background
        g.fill(0, 0, this.width, this.height, ModdyPalette.BG_PURE_BLACK);

        // Main dark surface panel
        g.fill(panelX, panelY, panelX + panelW, panelY + panelH, ModdyPalette.SURFACE_1);
        ModdyWidgets.drawBorder(g, panelX, panelY, panelW, panelH, ModdyPalette.BORDER_DEFAULT);

        // Top orange accent strip
        g.fill(panelX, panelY, panelX + panelW, panelY + 2, ModdyPalette.ACCENT_ORANGE);

        // Title + active preset badge
        ModdyProfile p = ProfileManager.get();
        g.text(this.font, "MODDY", panelX + 12, panelY + 13, ModdyPalette.ACCENT_ORANGE, false);
        g.text(this.font, "OPTI  |  " + p.preset.displayName(), panelX + 12 + this.font.width("MODDY"), panelY + 13, ModdyPalette.TEXT_PRIMARY, false);

        // Subtle scrollbar indicator when scrollable
        if (maxScroll > 0) {
            int trackH = listBottom - listTop;
            int thumbH = Math.max(18, trackH * trackH / (trackH + maxScroll));
            int thumbY = listTop + (int) ((double) scrollOffset / maxScroll * (trackH - thumbH));
            int sbX = panelX + panelW - 7;
            g.fill(sbX, listTop, sbX + 3, listBottom, ModdyPalette.SURFACE_2);
            g.fill(sbX, thumbY, sbX + 3, thumbY + thumbH, ModdyPalette.ACCENT_ORANGE);
        }

        // Footer hardware & compatibility status
        String hwSummary = p.hardware.detectedTier + " | " + p.hardware.cpuThreads + "T | " + p.hardware.maxRamMb + "MB"
                + (CompatDetector.isSodiumLoaded() ? " | Sodium" : "");
        g.text(this.font, hwSummary, panelX + 12, panelY + panelH - 20, ModdyPalette.TEXT_MUTED, false);

        super.extractRenderState(g, mouseX, mouseY, partialTick);
    }

    @Override
    public void onClose() {
        ProfileManager.save();
        if (this.minecraft != null) {
            this.minecraft.setScreen(this.parent);
        }
    }

    private void addEntry(Tab tab, String keywords, AbstractWidget widget) {
        allEntries.add(new Entry(tab, keywords, widget));
    }

    private ModdyWidgets.OptionButton toggleEntry(String title, String value, boolean on,
                                                  ModdyWidgets.Impact impact,
                                                  java.util.function.Consumer<ModdyWidgets.OptionButton> onClick) {
        int rowW = panelW - 28;
        final ModdyWidgets.OptionButton[] holder = new ModdyWidgets.OptionButton[1];
        holder[0] = new ModdyWidgets.OptionButton(0, 0, rowW, 22, title, value, on, impact, () -> onClick.accept(holder[0]));
        return holder[0];
    }

    private static String cloudsLabel(int v) {
        return switch (v) {
            case 0 -> "OFF";
            case 1 -> "Fast";
            default -> "Fancy";
        };
    }

    private static String particlesLabel(int v) {
        return switch (v) {
            case 0 -> "Minimal";
            case 1 -> "Decreased";
            default -> "All";
        };
    }

    private static String dynamicLightsLabel(int v) {
        return switch (v) {
            case 0 -> "OFF";
            case 1 -> "Fast";
            default -> "Fancy";
        };
    }
}
