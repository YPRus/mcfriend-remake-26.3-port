package net.fabricmc.fabric.api.event.player;

import net.donila.friend.forge.Bridge;
import net.fabricmc.fabric.api.event.Event;

public final class UseEntityCallback {
    public static final Event<Bridge.UseEntity> EVENT = Event.of(Bridge.USE_ENTITY);
}
