package net.fabricmc.fabric.api.networking.v1;

import net.donila.friend.neoforge.Bridge;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public interface PayloadTypeRegistry {
    static PayloadTypeRegistry playS2C() { return new Impl(true); }
    static PayloadTypeRegistry playC2S() { return new Impl(false); }

    <T extends CustomPacketPayload> CustomPacketPayload.TypeAndCodec<RegistryFriendlyByteBuf, T> register(
            CustomPacketPayload.Type<T> type, StreamCodec<RegistryFriendlyByteBuf, T> codec);

    final class Impl implements PayloadTypeRegistry {
        private final boolean toClient;
        Impl(boolean toClient) { this.toClient = toClient; }
        @Override
        public <T extends CustomPacketPayload> CustomPacketPayload.TypeAndCodec<RegistryFriendlyByteBuf, T> register(
                CustomPacketPayload.Type<T> type, StreamCodec<RegistryFriendlyByteBuf, T> codec) {
            Bridge.registerPayload(type, codec, toClient);
            return new CustomPacketPayload.TypeAndCodec<>(type, codec);
        }
    }
}
