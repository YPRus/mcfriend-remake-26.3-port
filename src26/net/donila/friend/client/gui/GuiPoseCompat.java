package net.donila.friend.client.gui;

import net.minecraft.client.gui.GuiGraphicsExtractor;

/** 2D pose operations shared by the migrated GUI extractors. */
public final class GuiPoseCompat {
    private GuiPoseCompat() {}

    public static void push(GuiGraphicsExtractor graphics) {
        graphics.pose().pushMatrix();
    }

    public static void pop(GuiGraphicsExtractor graphics) {
        graphics.pose().popMatrix();
    }

    public static void translate(GuiGraphicsExtractor graphics, float x, float y) {
        graphics.pose().translate(x, y);
    }

    public static void scale(GuiGraphicsExtractor graphics, float x, float y) {
        graphics.pose().scale(x, y);
    }
}
