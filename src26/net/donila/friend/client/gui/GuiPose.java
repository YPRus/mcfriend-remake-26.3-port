package net.donila.friend.client.gui;

import org.joml.Matrix3x2fStack;

/**
 * Double-preserving 2D pose operations.
 *
 * <p>{@link Matrix3x2fStack} only accepts {@code float}, while the decompiled GUI code works in
 * {@code double} throughout (layout maths, animation easing, sprite offsets). Routing those calls
 * through here keeps the original precision and avoids a cast at every call site.
 */
public final class GuiPose {
    private GuiPose() {}

    public static void translate(Matrix3x2fStack pose, double x, double y) {
        pose.translate((float)x, (float)y);
    }

    public static void scale(Matrix3x2fStack pose, double x, double y) {
        pose.scale((float)x, (float)y);
    }

    public static void rotate(Matrix3x2fStack pose, double radians) {
        pose.rotate((float)radians);
    }

    public static void rotateDegrees(Matrix3x2fStack pose, double degrees) {
        pose.rotate((float)Math.toRadians(degrees));
    }
}