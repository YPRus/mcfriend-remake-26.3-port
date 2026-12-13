package net.fabricmc.fabric.api.networking.v1;

import net.donila.friend.forge.Bridge;
import net.fabricmc.fabric.api.event.Event;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import java.util.List;
import java.util.function.BiConsumer;

public final class ServerPlayConnectionEvents {
    @SuppressWarnings({"unchecked", "rawtypes"})
    public static final Event<Join> JOIN = Event.of((List) Bridge.PLAYER_JOIN3);
    @SuppressWarnings({"unchecked", "rawtypes"})
    public static final Event<Disconnect> DISCONNECT = Event.of((List) Bridge.PLAYER_QUIT);

    public interface Join extends Bridge.PlayerJoin3 {}
    public interface Disconnect extends BiConsumer<ServerGamePacketListenerImpl, MinecraftServer> {}
}
