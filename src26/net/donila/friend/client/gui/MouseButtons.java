package net.donila.friend.client.gui;

/**
 * Mouse button numbers as delivered by 26.3's input layer.
 *
 * <p>26.3 sources mouse events from SDL, which numbers buttons {@code 1 = left, 2 = middle,
 * 3 = right}; vanilla itself tests {@code buttonInfo.button() == 1} for a primary click. The
 * 1.21.1 code was written for GLFW's {@code 0 = left, 1 = right, 2 = middle}, so every literal
 * comparison had to be remapped.
 */
public final class MouseButtons {
    public static final int ЛЕВАЯ = 1;
    public static final int СРЕДНЯЯ = 2;
    public static final int ПРАВАЯ = 3;

    private MouseButtons() {}
}