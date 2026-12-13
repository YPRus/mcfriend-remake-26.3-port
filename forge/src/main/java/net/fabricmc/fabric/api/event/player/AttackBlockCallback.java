package net.fabricmc.fabric.api.event.player;

import net.donila.friend.forge.Bridge;
import net.fabricmc.fabric.api.event.Event;

public final class AttackBlockCallback {
    public static final Event<Bridge.AttackBlock> EVENT = Event.of(Bridge.ATTACK_BLOCK);
}
