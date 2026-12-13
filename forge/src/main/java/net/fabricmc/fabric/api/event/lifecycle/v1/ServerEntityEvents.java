package net.fabricmc.fabric.api.event.lifecycle.v1;

import net.donila.friend.forge.Bridge;
import net.fabricmc.fabric.api.event.Event;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import java.util.List;
import java.util.function.BiConsumer;

public final class ServerEntityEvents {
    @SuppressWarnings({"unchecked", "rawtypes"})
    public static final Event<Load> ENTITY_LOAD = Event.of((List) Bridge.ENTITY_LOAD);
    @SuppressWarnings({"unchecked", "rawtypes"})
    public static final Event<Unload> ENTITY_UNLOAD = Event.of((List) Bridge.ENTITY_UNLOAD);

    public interface Load extends BiConsumer<Entity, Level> {}
    public interface Unload extends BiConsumer<Entity, Level> {}
}
