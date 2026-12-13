package net.fabricmc.fabric.api.client.networking.v1;

import net.donila.friend.forge.Bridge;
import net.minecraft.client.Minecraft;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public final class ClientPlayNetworking {
    private ClientPlayNetworking() {}

    public interface PlayPayloadHandler<T extends CustomPacketPayload> {
        void receive(T payload, Context context);
    }

    public static final class Context {
        private final net.minecraftforge.event.network.CustomPayloadEvent.Context delegate;
        public Context(net.minecraftforge.event.network.CustomPayloadEvent.Context delegate) { this.delegate = delegate; }
        public Minecraft client() { return Minecraft.getInstance(); }
        public net.minecraftforge.event.network.CustomPayloadEvent.Context delegate() { return delegate; }
    }

    public static <T extends CustomPacketPayload> void registerGlobalReceiver(CustomPacketPayload.Type<T> type, PlayPayloadHandler<T> handler) {
        Bridge.registerHandler(type, h -> handler.receive(h.payload, new Context(h.context)), true);
    }

    public static void send(CustomPacketPayload payload) {
        Bridge.sendToServer(payload);
    }

    public static boolean canSend(CustomPacketPayload.Type<?> type) {
        return Bridge.PAYLOADS.containsKey(type.id());
    }
}
