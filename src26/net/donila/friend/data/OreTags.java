package net.donila.friend.data;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;

/** Vanilla ore tags still provided by 26.3 data, including datapack additions. */
public final class OreTags {
    public static final TagKey<Block> COAL = tag("coal_ores");
    public static final TagKey<Block> REDSTONE = tag("redstone_ores");
    public static final TagKey<Block> LAPIS = tag("lapis_ores");
    public static final TagKey<Block> DIAMOND = tag("diamond_ores");
    public static final TagKey<Block> EMERALD = tag("emerald_ores");

    private OreTags() {}

    private static TagKey<Block> tag(String name) {
        return TagKey.create(Registries.BLOCK, Identifier.withDefaultNamespace(name));
    }
}
