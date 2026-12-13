package net.donila.friend.skills;

import net.donila.friend.McFriend;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;

public final class SkillPackets {
    private SkillPackets() {}

    public record Buy(int request, String branch, String node) implements CustomPacketPayload {
        public static final Type<Buy> TYPE = new Type<>(McFriend.id("skill_buy"));
        public static final StreamCodec<FriendlyByteBuf, Buy> CODEC = CustomPacketPayload.codec(
                (packet, buf) -> {
                    buf.writeVarInt(packet.request);
                    buf.writeUtf(packet.branch, 16);
                    buf.writeUtf(packet.node, 48);
                },
                buf -> new Buy(buf.readVarInt(), buf.readUtf(16), buf.readUtf(48)));

        @Override public Type<Buy> type() { return TYPE; }
    }

    /** Reply zero is a periodic snapshot. The sign of a nonzero reply is the purchase result. */
    public record Progress(int reply, CompoundTag profile) implements CustomPacketPayload {
        public static final Type<Progress> TYPE = new Type<>(McFriend.id("skill_progress"));
        public static final StreamCodec<FriendlyByteBuf, Progress> CODEC = CustomPacketPayload.codec(
                (packet, buf) -> {
                    buf.writeVarInt(packet.reply);
                    buf.writeNbt(packet.profile);
                },
                buf -> new Progress(buf.readVarInt(), buf.readNbt()));

        @Override public Type<Progress> type() { return TYPE; }
    }

    public static void register() {
        PayloadTypeRegistry.serverboundPlay().register(Buy.TYPE, Buy.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(Progress.TYPE, Progress.CODEC);
        ServerPlayConnectionEvents.JOIN.register((connection, sender, server) -> send(connection.getPlayer()));
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            if (server.getTickCount() % 20 == 0) {
                server.getPlayerList().getPlayers().forEach(SkillPackets::send);
            }
        });
        ServerPlayNetworking.registerGlobalReceiver(Buy.TYPE, (request, context) -> context.server().execute(() -> {
            ServerPlayer player = context.player();
            if (request.request() <= 0 || !ServerPlayNetworking.canSend(player, Progress.TYPE)) {
                return;
            }
            WorldSkills.под(player.getUUID());
            try {
                boolean accepted = !player.isSpectator() && SkillPurchase.take(request.branch(), request.node());
                McFriend.LOGGER.info("Skill purchase player={} branch={} node={} accepted={}",
                        player.getUUID(), request.branch(), request.node(), accepted);
                ServerPlayNetworking.send(player, new Progress(accepted ? request.request() : -request.request(),
                        WorldSkills.get().снимок()));
            } finally {
                WorldSkills.назад();
            }
        }));
    }

    private static void send(ServerPlayer player) {
        if (!ServerPlayNetworking.canSend(player, Progress.TYPE)) {
            return;
        }
        WorldSkills.под(player.getUUID());
        try {
            ServerPlayNetworking.send(player, new Progress(0, WorldSkills.get().снимок()));
        } finally {
            WorldSkills.назад();
        }
    }
}
