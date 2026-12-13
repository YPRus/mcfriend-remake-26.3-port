/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.move;

import java.util.Set;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.tags.FluidTags;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;

public final class Carved
implements BlockGetter {
    private final BlockGetter under;
    private final Set<BlockPos> gone;
    private final Set<BlockPos> laid;
    private final BlockState brick;
    private final Set<BlockPos> drained;

    public Carved(BlockGetter under, Set<BlockPos> gone) {
        this(under, gone, Set.of(), null);
    }

    Carved(BlockGetter under, Set<BlockPos> gone, Set<BlockPos> laid, BlockState brick) {
        this(under, gone, laid, brick, Set.of());
    }

    Carved(BlockGetter under, Set<BlockPos> gone, Set<BlockPos> laid, BlockState brick, Set<BlockPos> drained) {
        this.under = under;
        this.gone = gone;
        this.laid = laid;
        this.brick = brick;
        this.drained = drained;
    }

    public BlockState getBlockState(BlockPos pos) {
        if (!this.laid.isEmpty() && this.laid.contains(pos)) {
            return this.brick;
        }
        if (!this.drained.isEmpty() && this.drained.contains(pos)) {
            return Blocks.AIR.defaultBlockState();
        }
        if (this.gone.contains(pos)) {
            return this.soaked(pos) ? Blocks.WATER.defaultBlockState() : Blocks.AIR.defaultBlockState();
        }
        return this.under.getBlockState(pos);
    }

    private boolean soaked(BlockPos pos) {
        return this.under.getFluidState(pos).is(FluidTags.WATER);
    }

    public FluidState getFluidState(BlockPos pos) {
        if (!this.laid.isEmpty() && this.laid.contains(pos)) {
            return this.brick.getFluidState();
        }
        if (!this.drained.isEmpty() && this.drained.contains(pos)) {
            return Fluids.EMPTY.defaultFluidState();
        }
        if (this.gone.contains(pos)) {
            return this.soaked(pos) ? Fluids.WATER.getSource(false) : Fluids.EMPTY.defaultFluidState();
        }
        return this.under.getFluidState(pos);
    }

    public BlockEntity getBlockEntity(BlockPos pos) {
        if (!this.laid.isEmpty() && this.laid.contains(pos)) {
            return null;
        }
        return this.gone.contains(pos) ? null : this.under.getBlockEntity(pos);
    }

    public int getHeight() {
        return this.under.getHeight();
    }

    public int getMinY() {
        return this.under.getMinY();
    }
}

