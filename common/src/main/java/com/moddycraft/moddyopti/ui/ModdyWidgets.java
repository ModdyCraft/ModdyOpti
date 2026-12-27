package com.moddycraft.moddyopti.ui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.network.chat.Component;

import java.util.function.DoubleConsumer;
import java.util.function.DoubleFunction;

/**
 * Minimalist pure-black (#000000 / #0D0D0D / #141414) + orange (#FF7719) UI widgets
 * with instant visual state changes and optional performance impact badges.
 */
public final class ModdyWidgets {

    public enum Impact {
        NONE("", 0),
        LOW("Low", ModdyPalette.IMPACT_LOW),
        MEDIUM("Medium", ModdyPalette.IMPACT_MEDIUM),
        HIGH("High", ModdyPalette.IMPACT_HIGH);

        public final String tag;
        public final int color;

        Impact(String tag, int color) {
            this.tag = tag;
            this.color = color;
        }
    }

    private ModdyWidgets() {
    }

    /**
     * Top navigation tab with vibrant orange bottom accent bar when active.
     */
    public static final class TabButton extends AbstractButton {
        private final boolean selected;
        private final Runnable onPress;

        public TabButton(int x, int y, int w, int h, String label, boolean selected, Runnable onPress) {
            super(x, y, w, h, Component.literal(label));
            this.selected = selected;
            this.onPress = onPress;
        }

        @Override
        public void onPress(InputWithModifiers input) {
            onPress.run();
        }

        @Override
        protected void extractContents(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
            int x = getX(), y = getY(), w = getWidth(), h = getHeight();
            int bg = selected ? ModdyPalette.SURFACE_2 : (isHoveredOrFocused() ? ModdyPalette.SURFACE_HOVER : ModdyPalette.SURFACE_1);
            g.fill(x, y, x + w, y + h, bg);
            if (selected) {
                g.fill(x, y + h - 2, x + w, y + h, ModdyPalette.ACCENT_ORANGE);
            } else {
                g.fill(x, y + h - 1, x + w, y + h, ModdyPalette.BORDER_DEFAULT);
            }
            Font font = Minecraft.getInstance().font;
            int textColor = selected ? ModdyPalette.ACCENT_ORANGE : (isHoveredOrFocused() ? ModdyPalette.TEXT_PRIMARY : ModdyPalette.TEXT_SECONDARY);
            g.centeredText(font, getMessage(), x + w / 2, y + (h - 8) / 2, textColor);
        }

        @Override
        protected void updateWidgetNarration(NarrationElementOutput narration) {
            defaultButtonNarrationText(narration);
        }
    }

    /**
     * Clean dark card option button with value pill (orange when active) and optional Impact tag.
     */
    public static final class OptionButton extends AbstractButton {
        private final String title;
        private String valueText;
        private boolean highlighted;
        private final Impact impact;
        private final Runnable onPress;

        public OptionButton(int x, int y, int w, int h, String title, String valueText,
                            boolean highlighted, Impact impact, Runnable onPress) {
            super(x, y, w, h, Component.literal(title));
            this.title = title;
            this.valueText = valueText;
            this.highlighted = highlighted;
            this.impact = impact;
            this.onPress = onPress;
        }

        public void setState(String valueText, boolean highlighted) {
            this.valueText = valueText;
            this.highlighted = highlighted;
        }

        @Override
        public void onPress(InputWithModifiers input) {
            onPress.run();
        }

        @Override
        protected void extractContents(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
            int x = getX(), y = getY(), w = getWidth(), h = getHeight();
            boolean hover = active && isHoveredOrFocused();
            int bg = !active ? ModdyPalette.SURFACE_1 : (hover ? ModdyPalette.SURFACE_HOVER : ModdyPalette.SURFACE_2);
            int border = hover ? ModdyPalette.BORDER_FOCUS : ModdyPalette.BORDER_DEFAULT;

            g.fill(x, y, x + w, y + h, bg);
            drawBorder(g, x, y, w, h, border);

            Font font = Minecraft.getInstance().font;
            int textY = y + (h - 8) / 2;
            int titleColor = active ? ModdyPalette.TEXT_PRIMARY : ModdyPalette.TEXT_MUTED;
            g.text(font, title, x + 8, textY, titleColor, false);

            // Optional subtle impact badge next to title
            if (impact != Impact.NONE) {
                int badgeX = x + 12 + font.width(title);
                int badgeW = font.width(impact.tag) + 6;
                if (badgeX + badgeW < x + w - 70) {
                    g.fill(badgeX, y + 4, badgeX + badgeW, y + h - 4, 0xFF0A0A0A);
                    g.text(font, impact.tag, badgeX + 3, textY, impact.color, false);
                }
            }

            // Right-aligned value pill
            int valW = Math.max(36, font.width(valueText) + 12);
            int pillX = x + w - valW - 6;
            int pillBg = highlighted ? ModdyPalette.ACCENT_ORANGE : ModdyPalette.SURFACE_1;
            int pillText = highlighted ? ModdyPalette.BG_PURE_BLACK : ModdyPalette.TEXT_SECONDARY;
            g.fill(pillX, y + 3, pillX + valW, y + h - 3, pillBg);
            if (!highlighted) {
                drawBorder(g, pillX, y + 3, valW, h - 6, ModdyPalette.BORDER_DEFAULT);
            }
            g.centeredText(font, valueText, pillX + valW / 2, textY, pillText);
        }

        @Override
        protected void updateWidgetNarration(NarrationElementOutput narration) {
            defaultButtonNarrationText(narration);
        }
    }

    /**
     * Clean dark slider with vibrant orange (#FF7719) filled track and instant response.
     */
    public static final class Slider extends AbstractSliderButton {
        private final DoubleFunction<String> formatter;
        private final DoubleConsumer onApply;

        public Slider(int x, int y, int w, int h, double initialNorm,
                      DoubleFunction<String> formatter, DoubleConsumer onApply) {
            super(x, y, w, h, Component.literal(formatter.apply(initialNorm)), initialNorm);
            this.formatter = formatter;
            this.onApply = onApply;
        }

        @Override
        protected void updateMessage() {
            this.setMessage(Component.literal(formatter.apply(this.value)));
        }

        @Override
        protected void applyValue() {
            onApply.accept(this.value);
        }

        @Override
        public void extractWidgetRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
            int x = getX(), y = getY(), w = getWidth(), h = getHeight();
            boolean hover = active && isHoveredOrFocused();
            g.fill(x, y, x + w, y + h, ModdyPalette.SURFACE_2);

            int fillW = (int) Math.round((w - 2) * Math.max(0.0, Math.min(1.0, this.value)));
            if (fillW > 0) {
                g.fill(x + 1, y + 1, x + 1 + fillW, y + h - 1, 0x44FF7719);
                g.fill(x + 1, y + h - 3, x + 1 + fillW, y + h - 1, ModdyPalette.ACCENT_ORANGE);
            }

            // Crisp orange handle
            int handleX = x + 1 + Math.max(0, Math.min(w - 6, fillW - 2));
            g.fill(handleX, y + 2, handleX + 4, y + h - 2, ModdyPalette.ACCENT_ORANGE);

            drawBorder(g, x, y, w, h, hover ? ModdyPalette.BORDER_FOCUS : ModdyPalette.BORDER_DEFAULT);

            Font font = Minecraft.getInstance().font;
            g.centeredText(font, getMessage(), x + w / 2, y + (h - 8) / 2, ModdyPalette.TEXT_PRIMARY);
        }
    }

    /**
     * Compact action button (primary orange or secondary dark).
     */
    public static final class ActionButton extends AbstractButton {
        private final boolean primary;
        private final Runnable onPress;

        public ActionButton(int x, int y, int w, int h, String label, boolean primary, Runnable onPress) {
            super(x, y, w, h, Component.literal(label));
            this.primary = primary;
            this.onPress = onPress;
        }

        @Override
        public void onPress(InputWithModifiers input) {
            onPress.run();
        }

        @Override
        protected void extractContents(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
            int x = getX(), y = getY(), w = getWidth(), h = getHeight();
            boolean hover = active && isHoveredOrFocused();
            int bg = primary
                    ? (hover ? ModdyPalette.ACCENT_ORANGE_DIM : ModdyPalette.ACCENT_ORANGE)
                    : (hover ? ModdyPalette.SURFACE_HOVER : ModdyPalette.SURFACE_2);
            int textColor = primary ? ModdyPalette.BG_PURE_BLACK : ModdyPalette.TEXT_PRIMARY;
            g.fill(x, y, x + w, y + h, bg);
            if (!primary) {
                drawBorder(g, x, y, w, h, hover ? ModdyPalette.BORDER_FOCUS : ModdyPalette.BORDER_DEFAULT);
            }
            g.centeredText(Minecraft.getInstance().font, getMessage(), x + w / 2, y + (h - 8) / 2, textColor);
        }

        @Override
        protected void updateWidgetNarration(NarrationElementOutput narration) {
            defaultButtonNarrationText(narration);
        }
    }

    public static void drawBorder(GuiGraphicsExtractor g, int x, int y, int w, int h, int color) {
        g.fill(x, y, x + w, y + 1, color);
        g.fill(x, y + h - 1, x + w, y + h, color);
        g.fill(x, y, x + 1, y + h, color);
        g.fill(x + w - 1, y, x + w, y + h, color);
    }
}
