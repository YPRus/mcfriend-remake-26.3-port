package net.donila.friend.net;

import net.donila.friend.McFriend;
import net.minecraft.world.entity.player.Player;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;

/** Игрок → сервер: «добыть N блоков», «отменить» или «закрыть окно» без заказа. */
public record ЗаказДобычиПакет(String блок, int надо, boolean отмена) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<ЗаказДобычиПакет> TYPE = new CustomPacketPayload.Type(McFriend.id("mine_order"));
    public static final StreamCodec<FriendlyByteBuf, ЗаказДобычиПакет> CODEC = CustomPacketPayload.codec(ЗаказДобычиПакет::write, ЗаказДобычиПакет::read);

    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    private void write(FriendlyByteBuf buf) {
        buf.writeUtf(this.блок);
        buf.writeVarInt(this.надо);
        buf.writeBoolean(this.отмена);
    }

    private static ЗаказДобычиПакет read(FriendlyByteBuf buf) {
        return new ЗаказДобычиПакет(buf.readUtf(), buf.readVarInt(), buf.readBoolean());
    }

    public static void принять(ЗаказДобычиПакет пакет, ServerPlayer игрок) {
        if (!(игрок.level() instanceof ServerLevel мир)) {
            return;
        }
        for (net.donila.friend.entity.BoryaEntity боря : мир.getEntities(net.donila.friend.entity.ModEntities.BORYA,
                б -> б.isAlive() && б.хозяин() != null && б.хозяин().equals(игрок.getUUID()))) {
            if (пакет.отмена()) {
                боря.заказДобычи().сбросить();
            } else {
                боря.заказДобычи().начать(игрок.getUUID(), пакет.блок(), пакет.надо());
            }
            return;
        }
    }
}
