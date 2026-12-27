package com.moddycraft.moddyopti.utilities;

import com.moddycraft.moddyopti.ui.ModdyPalette;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/**
 * Custom loading screen replacing the default Mojang splash with a crisp minimalist
 * orange "M" (#FF7719) on pure black (#000000) and a clean orange progress bar.
 */
public final class BrandingSplashRenderer {
    private BrandingSplashRenderer() {
    }

    public static void renderSplash(GuiGraphicsExtractor graphics, int width, int height, float progress) {
        graphics.fill(0, 0, width, height, ModdyPalette.BG_PURE_BLACK);

        int logoSize = Math.max(52, Math.min(96, Math.min(width, height) / 4));
        int cx = width / 2;
        int cy = height / 2 - 14;
        drawMinimalistM(graphics, cx, cy, logoSize, ModdyPalette.ACCENT_ORANGE, ModdyPalette.ACCENT_ORANGE_DIM);

        int barW = Math.min(260, (int) (width * 0.55f));
        int barH = 4;
        int barX = (width - barW) / 2;
        int barY = cy + (logoSize / 2) + 28;

        graphics.fill(barX, barY, barX + barW, barY + barH, ModdyPalette.SURFACE_2);
        int filled = Math.max(0, Math.min(barW, Math.round(barW * Math.max(0.0f, Math.min(1.0f, progress)))));
        if (filled > 0) {
            graphics.fill(barX, barY, barX + filled, barY + barH, ModdyPalette.ACCENT_ORANGE);
        }
    }

    private static void drawMinimalistM(GuiGraphicsExtractor g, int cx, int cy, int size, int primary, int secondary) {
        int half = size / 2;
        int left = cx - half;
        int right = cx + half;
        int top = cy - half;
        int bottom = cy + half;
        int stroke = Math.max(4, size / 7);

        g.fill(left, top, left + stroke, bottom, primary);
        g.fill(right - stroke, top, right, bottom, primary);

        int steps = Math.max(8, half - stroke);
        int apexY = cy + (size / 8);
        for (int i = 0; i <= steps; i++) {
            float t = (float) i / (float) steps;
            int y = Math.round(top + t * (apexY - top));
            int lx = Math.round((left + stroke / 2.0f) + t * (cx - (left + stroke / 2.0f)));
            int rx = Math.round((right - stroke / 2.0f) - t * ((right - stroke / 2.0f) - cx));
            int hs = Math.max(2, stroke / 2);
            int color = (i > steps * 0.72f) ? secondary : primary;
            g.fill(lx - hs, y, lx + hs, y + stroke, color);
            g.fill(rx - hs, y, rx + hs, y + stroke, color);
        }
    }
}
