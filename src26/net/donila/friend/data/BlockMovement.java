package net.donila.friend.data;

import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** The 1.21.1 block-state movement predicate, retained for task and shelter checks. */
public final class BlockMovement {
    private BlockMovement() {}

    public static boolean blocksMovement(BlockState state) {
        return !state.is(Blocks.COBWEB) && !state.is(Blocks.BAMBOO_SAPLING) && state.isSolid();
    }
}
