package net.donila.friend.entity;

import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntitySpawnRequest;

/** Direct EntityType construction, equivalent to the old create(Level) factory call. */
public final class EntityCreation {
    // 26.3's default request adds peaceful/feature checks. Existing direct construction
    // called the factory without those checks, including for client previews and tests.
    public static final EntitySpawnRequest DIRECT_REQUEST = new EntitySpawnRequest(EntitySpawnReason.COMMAND, true);

    private EntityCreation() {}
}
