package net.fabricmc.fabric.api.client.networking.v1;

import net.donila.friend.forge.ClientBridge;
import net.fabricmc.fabric.api.event.Event;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import java.util.List;
import java.util.function.BiConsumer;

public final class ClientPlayConnectionEvents {
    @SuppressWarnings({"unchecked", "rawtypes"})
    public static final Event<Disconnect> DISCONNECT = Event.of((List) ClientBridge.CLIENT_DISCONNECT);

    public interface Disconnect extends BiConsumer<ClientPacketListener, Minecraft> {}
}
