package net.donila.friend.client.gui;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

/**
 * Text submission that survives 26.3's alpha rule.
 *
 * <p>{@code GuiGraphicsExtractor#text} returns immediately when the colour's alpha is zero, so the
 * 1.21.1 idiom of passing a bare RGB value such as {@code 0xFFFFFF} now draws nothing at all
 * (1.21.1's font renderer forced the alpha byte). All of the mod's text colours are RGB literals,
 * so every call is normalised here instead of being changed at several hundred call sites.
 */
public final class GuiText {
    private GuiText() {}

    /** Makes a colour opaque when it carries no alpha, leaving ARGB values untouched. */
    public static int цвет(int argb) {
        return (argb >>> 24) == 0 ? argb | 0xFF000000 : argb;
    }

    public static void text(GuiGraphicsExtractor graphics, Font font, String text, int x, int y, int color, boolean shadow) {
        graphics.text(font, text, x, y, цвет(color), shadow);
    }

    public static void text(GuiGraphicsExtractor graphics, Font font, FormattedCharSequence text, int x, int y, int color, boolean shadow) {
        graphics.text(font, text, x, y, цвет(color), shadow);
    }

    public static void text(GuiGraphicsExtractor graphics, Font font, Component text, int x, int y, int color, boolean shadow) {
        graphics.text(font, text, x, y, цвет(color), shadow);
    }

    public static void text(GuiGraphicsExtractor graphics, Font font, Component text, int x, int y, int color) {
        graphics.text(font, text, x, y, цвет(color));
    }

    public static void text(GuiGraphicsExtractor graphics, Font font, FormattedCharSequence text, int x, int y, int color) {
        graphics.text(font, text, x, y, цвет(color));
    }

    public static void centered(GuiGraphicsExtractor graphics, Font font, String text, int centerX, int y, int color) {
        graphics.centeredText(font, text, centerX, y, цвет(color));
    }

    public static void centered(GuiGraphicsExtractor graphics, Font font, Component text, int centerX, int y, int color) {
        graphics.centeredText(font, text, centerX, y, цвет(color));
    }

    public static void centered(GuiGraphicsExtractor graphics, Font font, FormattedCharSequence text, int centerX, int y, int color) {
        graphics.centeredText(font, text, centerX, y, цвет(color));
    }

    public static int wrapped(GuiGraphicsExtractor graphics, Font font, net.minecraft.network.chat.FormattedText text, int x, int y, int width, int color) {
        return graphics.textWithWordWrap(font, text, x, y, width, цвет(color));
    }
}