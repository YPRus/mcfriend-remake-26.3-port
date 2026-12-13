/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.home;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.donila.friend.entity.ModEntities;
import net.donila.friend.home.BoryaBed;
import net.donila.friend.home.BoryaBeds;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.BlockPos;

public final class BoryaBedSync {
    private static final int КАЖДЫЕ = 20;
    private static final Map<UUID, long[]> ПОСЛАНО = new HashMap<UUID, long[]>();

    private BoryaBedSync() {
    }

    public static void тик(MinecraftServer server) {
        if (server.getTickCount() % 20 != 0) {
            return;
        }
        for (ServerLevel мир : server.getAllLevels()) {
            List<ServerPlayer> игроки = мир.players();
            if (игроки.isEmpty()) continue;
            long[] кровати = BoryaBedSync.кровати(мир);
            for (ServerPlayer игрок : игроки) {
                if (Arrays.equals(ПОСЛАНО.get(игрок.getUUID()), кровати) || !ServerPlayNetworking.canSend((ServerPlayer)игрок, BoryaBeds.TYPE)) continue;
                ServerPlayNetworking.send((ServerPlayer)игрок, (CustomPacketPayload)new BoryaBeds(кровати));
                ПОСЛАНО.put(игрок.getUUID(), кровати);
            }
        }
    }

    public static void забыть(ServerPlayer игрок) {
        ПОСЛАНО.remove(игрок.getUUID());
    }

    public static long[] кровати(ServerLevel мир) {
        return мир.getEntities(ModEntities.BORYA, LivingEntity::isAlive).stream().map(боря -> боря.кровать().где()).filter(где -> где != null && мир.isInWorldBounds(где) && BoryaBed.изголовье(мир, где)).mapToLong(BlockPos::asLong).sorted().distinct().toArray();
    }
}

