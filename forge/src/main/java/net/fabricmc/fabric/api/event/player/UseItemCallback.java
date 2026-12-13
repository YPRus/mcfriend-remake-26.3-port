package net.fabricmc.fabric.api.event.player;

import net.donila.friend.forge.Bridge;
import net.fabricmc.fabric.api.event.Event;

public final class UseItemCallback {
    public static final Event<Bridge.UseItem> EVENT = Event.of(Bridge.USE_ITEM);
}
