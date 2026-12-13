package net.donila.friend.data;

import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.MapLike;
import com.mojang.serialization.RecordBuilder;
import java.util.stream.Stream;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/** Bridges legacy root-level NBT fields to the 26.3 entity value storage API. */
public final class LegacyEntityData {
    private static final MapCodec<CompoundTag> ROOT = new MapCodec<>() {
        @Override
        public <T> Stream<T> keys(DynamicOps<T> ops) {
            return Stream.empty();
        }

        @Override
        public <T> DataResult<CompoundTag> decode(DynamicOps<T> ops, MapLike<T> input) {
            return CompoundTag.CODEC.parse(ops, ops.createMap(input.entries()));
        }

        @Override
        public <T> RecordBuilder<T> encode(CompoundTag value, DynamicOps<T> ops, RecordBuilder<T> prefix) {
            DataResult<T> encoded = CompoundTag.CODEC.encodeStart(ops, value);
            DataResult<MapLike<T>> map = encoded.flatMap(ops::getMap);
            prefix.withErrorsFrom(map);
            map.result().ifPresent(entries -> entries.entries().forEach(entry -> prefix.add(entry.getFirst(), entry.getSecond())));
            return prefix;
        }
    };

    private LegacyEntityData() {}

    public static CompoundTag read(ValueInput input) {
        return input.read(ROOT).orElseThrow(() -> new IllegalStateException("Cannot decode legacy entity data"));
    }

    public static void write(ValueOutput output, CompoundTag data) {
        output.store(ROOT, data);
    }
}
