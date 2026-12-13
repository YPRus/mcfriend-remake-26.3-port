/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.debug;

import net.donila.friend.McFriend;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record HoldKeys(boolean forward, boolean sprint, boolean jump) implements CustomPacketPayload
{
    public static final CustomPacketPayload.Type<HoldKeys> TYPE = new CustomPacketPayload.Type(McFriend.id("hold_keys"));
    public static final StreamCodec<FriendlyByteBuf, HoldKeys> CODEC = CustomPacketPayload.codec(HoldKeys::write, HoldKeys::read);

    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    private void write(FriendlyByteBuf buf) {
        buf.writeBoolean(this.forward);
        buf.writeBoolean(this.sprint);
        buf.writeBoolean(this.jump);
    }

    private static HoldKeys read(FriendlyByteBuf buf) {
        return new HoldKeys(buf.readBoolean(), buf.readBoolean(), buf.readBoolean());
    }
}

