package net.donila.friend.data;

import java.util.Optional;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;

/** Reads and writes the same item compounds used by the pre-26.3 inventories. */
public final class LegacyItemData {
    private LegacyItemData() {}

    public static Tag encode(ItemStack stack, HolderLookup.Provider registries) {
        return ItemStack.CODEC.encodeStart(registries.createSerializationContext(NbtOps.INSTANCE), stack)
            .getOrThrow(message -> new IllegalStateException("Cannot save inventory item: " + message));
    }

    public static Optional<ItemStack> read(Tag tag, HolderLookup.Provider registries) {
        return ItemStack.CODEC.parse(registries.createSerializationContext(NbtOps.INSTANCE), tag).result();
    }
}
