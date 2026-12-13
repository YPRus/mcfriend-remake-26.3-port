package net.fabricmc.fabric.api.event.lifecycle.v1;

import net.donila.friend.forge.Bridge;
import net.fabricmc.fabric.api.event.Event;
import net.minecraft.server.MinecraftServer;
import java.util.List;
import java.util.function.Consumer;

public final class ServerLifecycleEvents {
    @SuppressWarnings({"unchecked", "rawtypes"})
    public static final Event<ServerStarted> SERVER_STARTED = Event.of((List) Bridge.SERVER_STARTED);
    @SuppressWarnings({"unchecked", "rawtypes"})
    public static final Event<ServerStopping> SERVER_STOPPING = Event.of((List) Bridge.SERVER_STOPPING);
    @SuppressWarnings({"unchecked", "rawtypes"})
    public static final Event<ServerStopped> SERVER_STOPPED = Event.of((List) Bridge.SERVER_STOPPED);

    public interface ServerStarted extends Consumer<MinecraftServer> {}
    public interface ServerStopping extends Consumer<MinecraftServer> {}
    public interface ServerStopped extends Consumer<MinecraftServer> {}
}
