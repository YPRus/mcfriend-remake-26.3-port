package net.fabricmc.fabric.api.client.screen.v1;

import net.fabricmc.fabric.api.event.Event;
import net.minecraft.client.gui.screens.Screen;

public final class ScreenKeyboardEvents {
    public static Event<AfterKeyPress> afterKeyPress(Screen screen) {
        return Event.of(new java.util.ArrayList<>());
    }

    public interface AfterKeyPress {
        void afterKeyPress(Screen screen, int keyCode, int scanCode, int modifiers);
    }
}
