package net.fabricmc.fabric.api.event.player;

import net.donila.friend.forge.Bridge;
import net.fabricmc.fabric.api.event.Event;

public final class UseBlockCallback {
    public static final Event<Bridge.UseBlock> EVENT = Event.of(Bridge.USE_BLOCK);
}
