package net.fabricmc.fabric.api.networking.v1;

import net.donila.friend.forge.Bridge;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

public final class ServerPlayNetworking {
    private ServerPlayNetworking() {}

    public interface PlayPayloadHandler<T extends CustomPacketPayload> {
        void receive(T payload, Context context);
    }

    public static final class Context {
        private final net.minecraftforge.event.network.CustomPayloadEvent.Context delegate;
        public Context(net.minecraftforge.event.network.CustomPayloadEvent.Context delegate) { this.delegate = delegate; }
        public MinecraftServer server() { return player().server; }
        public ServerPlayer player() { return (ServerPlayer) delegate.getSender(); }
        public net.minecraftforge.event.network.CustomPayloadEvent.Context delegate() { return delegate; }
    }

    public static <T extends CustomPacketPayload> void registerGlobalReceiver(CustomPacketPayload.Type<T> type, PlayPayloadHandler<T> handler) {
        Bridge.registerHandler(type, h -> handler.receive(h.payload, new Context(h.context)), false);
    }

    public static void send(ServerPlayer player, CustomPacketPayload payload) {
        Bridge.sendToPlayer(player, payload);
    }

    public static boolean canSend(ServerPlayer player, CustomPacketPayload.Type<?> type) {
        return Bridge.PAYLOADS.containsKey(type.id());
    }
}
