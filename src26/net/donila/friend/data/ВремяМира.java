package net.donila.friend.data;

import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.clock.WorldClocks;

/**
 * 26.3 keeps world time in a per-clock registry ({@link net.minecraft.world.clock.ServerClockManager})
 * instead of a single day-time counter on the level, so the old
 * {@code level.setDayTime(t)} call has to go through the overworld clock.
 */
public final class ВремяМира {
    private ВремяМира() {}

    public static void поставить(ServerLevel мир, long тики) {
        мир.clockManager().setTotalTicks(
                мир.registryAccess().lookupOrThrow(Registries.WORLD_CLOCK).getOrThrow(WorldClocks.OVERWORLD),
                тики);
    }

    public static long время(ServerLevel мир) {
        return мир.clockManager()
                .getInstance(мир.registryAccess().lookupOrThrow(Registries.WORLD_CLOCK).getOrThrow(WorldClocks.OVERWORLD))
                .totalTicks();
    }
}
