package net.fabricmc.fabric.api.client.rendering.v1;

import net.donila.friend.neoforge.ClientBridge;
import net.fabricmc.fabric.api.event.Event;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphics;
import java.util.List;

@FunctionalInterface
public interface HudRenderCallback {
    @SuppressWarnings({"unchecked", "rawtypes"})
    Event<HudRenderCallback> EVENT = Event.of((List) ClientBridge.HUD_RENDER);

    void onHudRender(GuiGraphics graphics, DeltaTracker tickDelta);
}
