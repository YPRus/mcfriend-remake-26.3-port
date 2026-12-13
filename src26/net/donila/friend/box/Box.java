/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.box;

import java.util.function.Predicate;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.level.block.TrappedChestBlock;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.Vec3;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;

public final class Box {
    private Box() {
    }

    public static Container at(Level level, BlockPos where) {
        Container box;
        if (Box.trapped(level, where)) {
            return null;
        }
        BlockState state = level.getBlockState(where);
        Block block = state.getBlock();
        if (block instanceof ChestBlock) {
            ChestBlock chest = (ChestBlock)block;
            return ChestBlock.getContainer((ChestBlock)chest, (BlockState)state, (Level)level, (BlockPos)where, (boolean)true);
        }
        BlockEntity entity = level.getBlockEntity(where);
        return entity instanceof Container ? (box = (Container)entity) : null;
    }

    public static boolean trapped(Level level, BlockPos where) {
        return level.getBlockState(where).getBlock() instanceof TrappedChestBlock;
    }

    public static boolean visible(Level level, Vec3 eyes, BlockPos where) {
        BlockHitResult hit = level.clip(new ClipContext(eyes, Vec3.atCenterOf((Vec3i)where), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, CollisionContext.empty()));
        return hit.getType() == HitResult.Type.MISS || hit.getBlockPos().equals(where);
    }

    public static int moveOne(Container from, Container into, Predicate<ItemStack> fits) {
        if (from == null || into == null) {
            return 0;
        }
        for (int slot = 0; slot < from.getContainerSize(); ++slot) {
            int left;
            int was;
            int went;
            ItemStack stack = from.getItem(slot);
            if (stack.isEmpty() || !fits.test(stack) || (went = (was = stack.getCount()) - (left = Box.fit(into, stack.copyWithCount(was)))) == 0) continue;
            stack.shrink(went);
            from.setItem(slot, stack.isEmpty() ? ItemStack.EMPTY : stack);
            from.setChanged();
            into.setChanged();
            return went;
        }
        return 0;
    }

    public static void open(Level level, BlockPos where) {
        Box.lid(level, where, true);
    }

    public static void close(Level level, BlockPos where) {
        Box.lid(level, where, false);
    }

    private static void lid(Level level, BlockPos where, boolean open) {
        BlockState state = level.getBlockState(where);
        if (state.getBlock() instanceof ChestBlock) {
            level.blockEvent(where, state.getBlock(), 1, open ? 1 : 0);
            Direction other = ChestBlock.getConnectedDirection((BlockState)state);
            if (state.getValue((Property)BlockStateProperties.CHEST_TYPE) != ChestType.SINGLE) {
                BlockPos half = where.relative(other);
                level.blockEvent(half, level.getBlockState(half).getBlock(), 1, open ? 1 : 0);
            }
            Box.sound(level, where, open ? SoundEvents.CHEST_OPEN : SoundEvents.CHEST_CLOSE);
            return;
        }
        if (state.getBlock() instanceof BarrelBlock) {
            Box.sound(level, where, open ? SoundEvents.BARREL_OPEN : SoundEvents.BARREL_CLOSE);
        }
    }

    private static void sound(Level level, BlockPos where, SoundEvent what) {
        level.playSound(null, (double)where.getX() + 0.5, (double)where.getY() + 0.5, (double)where.getZ() + 0.5, what, SoundSource.BLOCKS, 0.5f, level.getRandom().nextFloat() * 0.1f + 0.9f);
    }

    public static int count(Container box, Predicate<ItemStack> fits) {
        if (box == null) {
            return 0;
        }
        int total = 0;
        for (int slot = 0; slot < box.getContainerSize(); ++slot) {
            ItemStack stack = box.getItem(slot);
            if (stack.isEmpty() || !fits.test(stack)) continue;
            total += stack.getCount();
        }
        return total;
    }

    public static boolean has(Container box, Predicate<ItemStack> fits) {
        if (box == null) {
            return false;
        }
        for (int slot = 0; slot < box.getContainerSize(); ++slot) {
            ItemStack stack = box.getItem(slot);
            if (stack.isEmpty() || !fits.test(stack)) continue;
            return true;
        }
        return false;
    }

    public static int move(Container from, Container into, Predicate<ItemStack> fits, int howMany) {
        if (from == null || into == null || howMany <= 0) {
            return 0;
        }
        int moved = 0;
        for (int slot = 0; slot < from.getContainerSize() && moved < howMany; ++slot) {
            ItemStack part;
            int left;
            ItemStack stack = from.getItem(slot);
            if (stack.isEmpty() || !fits.test(stack)) continue;
            int want = Math.min(stack.getCount(), howMany - moved);
            int went = want - (left = Box.fit(into, part = stack.copyWithCount(want)));
            if (went == 0) break;
            stack.shrink(went);
            if (stack.isEmpty()) {
                from.setItem(slot, ItemStack.EMPTY);
            } else {
                from.setItem(slot, stack);
            }
            moved += went;
        }
        if (moved > 0) {
            from.setChanged();
            into.setChanged();
        }
        return moved;
    }

    private static int fit(Container into, ItemStack stack) {
        int slot;
        int left = stack.getCount();
        for (slot = 0; slot < into.getContainerSize() && left > 0; ++slot) {
            int room;
            ItemStack there = into.getItem(slot);
            if (there.isEmpty() || !ItemStack.isSameItemSameComponents((ItemStack)there, (ItemStack)stack) || (room = Math.min(there.getMaxStackSize(), into.getMaxStackSize()) - there.getCount()) <= 0) continue;
            int put = Math.min(room, left);
            there.grow(put);
            into.setItem(slot, there);
            left -= put;
        }
        for (slot = 0; slot < into.getContainerSize() && left > 0; ++slot) {
            ItemStack part;
            if (!into.getItem(slot).isEmpty() || !into.canPlaceItem(slot, part = stack.copyWithCount(1))) continue;
            int put = Math.min(Math.min(stack.getMaxStackSize(), into.getMaxStackSize()), left);
            into.setItem(slot, stack.copyWithCount(put));
            left -= put;
        }
        return left;
    }
}

