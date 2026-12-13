package net.donila.friend.entity;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityDataRegistry;

/** Compound tags used by Borya's face and speech synchronization. */
public final class NbtTrackedData {
    public static final EntityDataSerializer<CompoundTag> COMPOUND = new EntityDataSerializer<>() {
        @Override
        public StreamCodec<? super RegistryFriendlyByteBuf, CompoundTag> codec() {
            return ByteBufCodecs.COMPOUND_TAG;
        }

        @Override
        public CompoundTag copy(CompoundTag value) {
            return value.copy();
        }
    };

    static {
        // 26.3 Fabric API owns entity-data serializer ids; registering straight into the vanilla
        // list throws in a development environment and can desynchronise clients in production.
        FabricEntityDataRegistry.register(net.donila.friend.McFriend.id("nbt_compound"), COMPOUND);
    }

    private NbtTrackedData() {}
}
