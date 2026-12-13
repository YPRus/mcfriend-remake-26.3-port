package net.donila.friend.entity;

import java.util.Set;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

public final class PlayerTeleport {
    private PlayerTeleport() {}

    public static boolean to(ServerPlayer player, ServerLevel level, double x, double y, double z, float yaw, float pitch) {
        return player.teleportTo(level, x, y, z, Set.of(), yaw, pitch, false);
    }
}
