package com.moddycraft.moddyopti.branding;

import com.moddycraft.moddyopti.ui.ModdyTheme;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;

/**
 * Renders the minimalist ModdyLauncher orange "M" (#FF7719) on pure black (#000000)
 * using crisp resolution-independent geometry, plus an orange loading progress bar.
 */
public final class ModdyBrandingRenderer {
    public static final Identifier LOGO_TEXTURE = Identifier.fromNamespaceAndPath("moddyopti", "textures/gui/moddy_logo.png");

    private ModdyBrandingRenderer() {
    }

    /**
     * Renders the full-screen ModdyLauncher splash screen with pure black background,
     * centered minimalist orange "M", and orange progress bar.
     */
    public static void renderSplash(GuiGraphicsExtractor graphics, int width, int height, float progress, float alpha) {
        int a = Math.max(0, Math.min(255, Math.round(alpha * 255.0f)));
        int bg = (a << 24) | (ModdyTheme.BG_PURE_BLACK & 0x00FFFFFF);
        int orange = (a << 24) | (ModdyTheme.ACCENT_ORANGE & 0x00FFFFFF);
        int orangeDim = (a << 24) | (ModdyTheme.ACCENT_ORANGE_DIM & 0x00FFFFFF);
        int barBg = (a << 24) | 0x001A1A1A;

        // Pure black background
        graphics.fill(0, 0, width, height, bg);

        // Centered minimalist geometric "M"
        int logoSize = Math.max(48, Math.min(96, Math.min(width, height) / 4));
        int centerX = width / 2;
        int centerY = height / 2 - 14;
        drawMinimalistM(graphics, centerX, centerY, logoSize, orange, orangeDim);

        // Clean orange progress bar
        int barWidth = Math.min(260, (int) (width * 0.55f));
        int barHeight = 4;
        int barX = (width - barWidth) / 2;
        int barY = centerY + (logoSize / 2) + 28;

        graphics.fill(barX, barY, barX + barWidth, barY + barHeight, barBg);
        int filled = Math.max(0, Math.min(barWidth, Math.round(barWidth * Math.max(0.0f, Math.min(1.0f, progress)))));
        if (filled > 0) {
            graphics.fill(barX, barY, barX + filled, barY + barHeight, orange);
        }
    }

    /**
     * Renders a compact minimalist orange "M" emblem for the title screen logo area.
     */
    public static void renderTitleEmblem(GuiGraphicsExtractor graphics, int screenWidth, int yOffset, float alpha) {
        int a = Math.max(0, Math.min(255, Math.round(alpha * 255.0f)));
        int orange = (a << 24) | (ModdyTheme.ACCENT_ORANGE & 0x00FFFFFF);
        int orangeDim = (a << 24) | (ModdyTheme.ACCENT_ORANGE_DIM & 0x00FFFFFF);
        drawMinimalistM(graphics, screenWidth / 2, yOffset + 26, 48, orange, orangeDim);
    }

    /**
     * Procedurally draws a crisp, symmetrical minimalist "M" at any resolution.
     */
    public static void drawMinimalistM(GuiGraphicsExtractor graphics, int centerX, int centerY, int size, int primaryColor, int secondaryColor) {
        int half = size / 2;
        int left = centerX - half;
        int right = centerX + half;
        int top = centerY - half;
        int bottom = centerY + half;
        int stroke = Math.max(4, size / 7);

        // Left vertical pillar
        graphics.fill(left, top, left + stroke, bottom, primaryColor);

        // Right vertical pillar
        graphics.fill(right - stroke, top, right, bottom, primaryColor);

        // Left and right diagonals meeting at the center V-apex
        int steps = Math.max(8, half - stroke);
        int apexY = centerY + (size / 8);
        for (int i = 0; i <= steps; i++) {
            float t = (float) i / (float) steps;
            int y = Math.round(top + t * (apexY - top));
            int lx = Math.round((left + stroke / 2.0f) + t * (centerX - (left + stroke / 2.0f)));
            int rx = Math.round((right - stroke / 2.0f) - t * ((right - stroke / 2.0f) - centerX));

            int halfStroke = Math.max(2, stroke / 2);
            int color = (i > steps * 0.72f) ? secondaryColor : primaryColor;
            graphics.fill(lx - halfStroke, y, lx + halfStroke, y + stroke, color);
            graphics.fill(rx - halfStroke, y, rx + halfStroke, y + stroke, color);
        }
    }
}
