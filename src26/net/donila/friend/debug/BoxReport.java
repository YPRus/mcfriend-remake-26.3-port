/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.debug;

import net.donila.friend.McFriend;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.core.BlockPos;

public record BoxReport(boolean hasA, BlockPos a, boolean hasB, BlockPos b) implements CustomPacketPayload
{
    public static final CustomPacketPayload.Type<BoxReport> TYPE = new CustomPacketPayload.Type(McFriend.id("box"));
    public static final StreamCodec<FriendlyByteBuf, BoxReport> CODEC = CustomPacketPayload.codec(BoxReport::write, BoxReport::read);

    public static BoxReport none() {
        return new BoxReport(false, BlockPos.ZERO, false, BlockPos.ZERO);
    }

    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    private void write(FriendlyByteBuf buf) {
        buf.writeBoolean(this.hasA);
        buf.writeBlockPos(this.a);
        buf.writeBoolean(this.hasB);
        buf.writeBlockPos(this.b);
    }

    private static BoxReport read(FriendlyByteBuf buf) {
        return new BoxReport(buf.readBoolean(), buf.readBlockPos(), buf.readBoolean(), buf.readBlockPos());
    }
}

