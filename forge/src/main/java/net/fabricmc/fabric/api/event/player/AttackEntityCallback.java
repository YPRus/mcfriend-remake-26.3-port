package net.fabricmc.fabric.api.event.player;

import net.donila.friend.forge.Bridge;
import net.fabricmc.fabric.api.event.Event;

public final class AttackEntityCallback {
    public static final Event<Bridge.AttackEntity> EVENT = Event.of(Bridge.ATTACK_ENTITY);
}
