package net.fabricmc.fabric.api.event.player;

import net.donila.friend.forge.Bridge;
import net.fabricmc.fabric.api.event.Event;
import java.util.List;

public final class PlayerBlockBreakEvents {
    @SuppressWarnings({"unchecked", "rawtypes"})
    public static final Event<After> AFTER = Event.of((List) Bridge.BREAK_BLOCK);

    public interface After extends Bridge.BreakBlock {}
}
