package com.moddycraft.moddyopti.branding;

import com.moddycraft.moddyopti.ui.ModdyTheme;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;

/**
 * Renders the ModdyLauncher splash screen and replaces only the "M" of the Minecraft
 * title logo with a custom 3D blocky orange "M" (#FF7719) matching Minecraft's logo font.
 */
public final class ModdyBrandingRenderer {
    public static final Identifier LOGO_TEXTURE = Identifier.fromNamespaceAndPath("moddyopti", "textures/gui/moddy_logo.png");

    private ModdyBrandingRenderer() {
    }

    /**
     * Renders the full-screen ModdyLauncher splash screen with dark background,
     * centered minimalist orange "M", and orange progress bar.
     */
    public static void renderSplash(GuiGraphicsExtractor graphics, int width, int height, float progress, float alpha) {
        int a = Math.max(0, Math.min(255, Math.round(alpha * 255.0f)));
        int bg = (a << 24) | (ModdyTheme.BG_PURE_BLACK & 0x00FFFFFF);
        int orange = (a << 24) | (ModdyTheme.ACCENT_ORANGE & 0x00FFFFFF);
        int orangeDim = (a << 24) | (ModdyTheme.ACCENT_ORANGE_DIM & 0x00FFFFFF);
        int barBg = (a << 24) | 0x001E1E20;

        graphics.fill(0, 0, width, height, bg);

        int logoSize = Math.max(48, Math.min(96, Math.min(width, height) / 4));
        int centerX = width / 2;
        int centerY = height / 2 - 14;
        drawMinimalistM(graphics, centerX, centerY, logoSize, orange, orangeDim);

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
     * Replaces ONLY the first letter "M" of the vanilla MINECRAFT title logo
     * with a custom 3D blocky/chiseled orange "M" matching the Minecraft logo font style.
     * Standard vanilla logo box: x = screenWidth / 2 - 128, y = yOffset, width = 256, height = 44.
     */
    public static void renderMinecraftLogoOrangeM(GuiGraphicsExtractor graphics, int screenWidth, int yOffset, float alpha) {
        int a = Math.max(0, Math.min(255, Math.round(alpha * 255.0f)));
        if (a <= 0) {
            return;
        }

        int outline = (a << 24) | 0x001A0B00;
        int depth = (a << 24) | (ModdyTheme.ACCENT_ORANGE_DIM & 0x00FFFFFF);
        int face = (a << 24) | (ModdyTheme.ACCENT_ORANGE & 0x00FFFFFF);
        int highlight = (a << 24) | (ModdyTheme.ACCENT_ORANGE_LIGHT & 0x00FFFFFF);

        // Position of the "M" glyph on the left side of the 256px-wide MINECRAFT logo
        int mX = screenWidth / 2 - 128;
        int mY = yOffset + 1;
        int mW = 34;
        int mH = 38;

        // 1. 3D extrusion / drop shadow (matches Minecraft logo blocky depth)
        drawBlockyMGlyph(graphics, mX + 2, mY + 4, mW, mH, outline);
        drawBlockyMGlyph(graphics, mX + 1, mY + 3, mW, mH, depth);

        // 2. Dark pixel outline around the face
        drawBlockyMGlyph(graphics, mX - 1, mY, mW, mH, outline);
        drawBlockyMGlyph(graphics, mX + 1, mY, mW, mH, outline);
        drawBlockyMGlyph(graphics, mX, mY - 1, mW, mH, outline);
        drawBlockyMGlyph(graphics, mX, mY + 1, mW, mH, outline);

        // 3. Main orange chiseled face (#FF7719)
        drawBlockyMGlyph(graphics, mX, mY, mW, mH, face);

        // 4. Top bevel highlight (chiseled stone/blocky look)
        graphics.fill(mX + 1, mY + 1, mX + 10, mY + 3, highlight);
        graphics.fill(mX + mW - 10, mY + 1, mX + mW - 1, mY + 3, highlight);
    }

    /**
     * Draws a blocky, pixel-aligned "M" glyph matching the proportions of the Minecraft title font.
     */
    private static void drawBlockyMGlyph(GuiGraphicsExtractor g, int x, int y, int w, int h, int color) {
        int pillar = 9;
        // Left vertical pillar
        g.fill(x, y, x + pillar, y + h, color);
        // Right vertical pillar
        g.fill(x + w - pillar, y, x + w, y + h, color);
        // Stepped blocky inner V
        g.fill(x + pillar, y + 4, x + pillar + 4, y + 18, color);
        g.fill(x + w - pillar - 4, y + 4, x + w - pillar, y + 18, color);
        // Center apex block
        int mid = x + (w / 2);
        g.fill(mid - 4, y + 12, mid + 4, y + 26, color);
    }

    /**
     * Procedurally draws a crisp, symmetrical minimalist "M" for the loading splash.
     */
    public static void drawMinimalistM(GuiGraphicsExtractor graphics, int centerX, int centerY, int size, int primaryColor, int secondaryColor) {
        int half = size / 2;
        int left = centerX - half;
        int right = centerX + half;
        int top = centerY - half;
        int bottom = centerY + half;
        int stroke = Math.max(4, size / 7);

        graphics.fill(left, top, left + stroke, bottom, primaryColor);
        graphics.fill(right - stroke, top, right, bottom, primaryColor);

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
