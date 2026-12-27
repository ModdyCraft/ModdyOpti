package com.moddycraft.moddyopti.utilities;

import com.moddycraft.moddyopti.engine.DynamicResolutionController;
import com.moddycraft.moddyopti.engine.FrameMetricsTracker;
import com.moddycraft.moddyopti.profile.ModdyProfile;
import com.moddycraft.moddyopti.profile.ProfileManager;
import com.moddycraft.moddyopti.ui.ModdyPalette;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/**
 * Clean minimalist HUD overlay displaying FPS, 1% Low FPS, RAM usage, and coordinates.
 */
public final class HudOverlayRenderer {
    private HudOverlayRenderer() {
    }

    public static void render(Minecraft mc, GuiGraphicsExtractor graphics) {
        if (mc == null || mc.options.hideGui || mc.getDebugOverlay().showDebugScreen()) {
            return;
        }
        ModdyProfile.UtilitySettings util = ProfileManager.get().utilities;
        if (!util.minimalistHud) {
            return;
        }

        int x = 6;
        int y = 6;

        if (util.hudShowFps) {
            int fps = FrameMetricsTracker.getFps();
            if (fps <= 0) fps = mc.getFps();
            String line = util.hudShowOnePercentLow
                    ? fps + " FPS  |  1% Low: " + FrameMetricsTracker.getOnePercentLowFps()
                    : fps + " FPS";
            if (DynamicResolutionController.isScaled()) {
                line += "  |  Res " + Math.round(DynamicResolutionController.getCurrentScale() * 100f) + "%";
            }
            drawPill(mc, graphics, x, y, line, ModdyPalette.ACCENT_ORANGE);
            y += 14;
        }

        if (util.hudShowRam) {
            String ram = "RAM: " + FrameMetricsTracker.getUsedRamMb() + "/" + FrameMetricsTracker.getMaxRamMb()
                    + " MB (" + FrameMetricsTracker.getRamPercent() + "%)";
            drawPill(mc, graphics, x, y, ram, ModdyPalette.TEXT_SECONDARY);
            y += 14;
        }

        if (util.hudShowCoords && mc.player != null) {
            String coords = "XYZ: " + mc.player.getBlockX() + ", " + mc.player.getBlockY() + ", " + mc.player.getBlockZ();
            drawPill(mc, graphics, x, y, coords, ModdyPalette.TEXT_PRIMARY);
        }
    }

    private static void drawPill(Minecraft mc, GuiGraphicsExtractor g, int x, int y, String text, int textColor) {
        int w = mc.font.width(text) + 10;
        g.fill(x, y, x + w, y + 12, 0xCC000000);
        g.fill(x, y, x + 2, y + 12, ModdyPalette.ACCENT_ORANGE);
        g.text(mc.font, text, x + 5, y + 2, textColor, false);
    }
}
