/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.entity;

import net.donila.friend.McFriend;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record МирЗагружен() implements CustomPacketPayload
{
    public static final CustomPacketPayload.Type<МирЗагружен> TYPE = new CustomPacketPayload.Type(McFriend.id("world_loaded"));
    public static final StreamCodec<FriendlyByteBuf, МирЗагружен> CODEC = CustomPacketPayload.codec(МирЗагружен::write, МирЗагружен::read);

    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    private void write(FriendlyByteBuf buf) {
    }

    private static МирЗагружен read(FriendlyByteBuf buf) {
        return new МирЗагружен();
    }
}

