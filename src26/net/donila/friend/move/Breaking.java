/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.move;

import net.donila.friend.item.Чары;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.Holder;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;

public final class Breaking {
    private static final double WITH_TOOL = 30.0;
    private static final double WITHOUT_TOOL = 100.0;

    private Breaking() {
    }

    public static double ticks(BlockGetter level, BlockPos pos, BlockState state, ItemStack tool) {
        return Breaking.ticks(level, pos, state, tool, 0.0, 1.0, true);
    }

    public static double ticks(BlockGetter level, BlockPos pos, BlockState state, LivingEntity holder) {
        return Breaking.ticks(level, pos, state, holder.getMainHandItem(), Breaking.mining(holder), Breaking.haste(holder), holder.onGround());
    }

    public static double ticksКакНаЗемле(BlockGetter level, BlockPos pos, BlockState state, LivingEntity holder) {
        return Breaking.ticks(level, pos, state, holder.getMainHandItem(), Breaking.mining(holder), Breaking.haste(holder), true);
    }

    public static double mining(LivingEntity holder) {
        return Breaking.value(holder, (Holder<Attribute>)Attributes.MINING_EFFICIENCY, 0.0);
    }

    public static double haste(LivingEntity holder) {
        return Breaking.value(holder, (Holder<Attribute>)Attributes.BLOCK_BREAK_SPEED, 1.0);
    }

    private static double value(LivingEntity holder, Holder<Attribute> what, double fallback) {
        AttributeInstance instance = holder.getAttribute(what);
        return instance == null ? fallback : instance.getValue();
    }

    public static double ticks(BlockGetter level, BlockPos pos, BlockState state, ItemStack tool, double efficiency, double haste, boolean onGround) {
        if (state.isAir()) {
            return 0.0;
        }
        if (state.getBlock() instanceof LiquidBlock) {
            return 1000000.0;
        }
        double hardness = state.getDestroySpeed(level, pos);
        if (hardness < 0.0) {
            return 1000000.0;
        }
        if (hardness == 0.0) {
            return 0.0;
        }
        double per = Breaking.perHardness(state, tool, efficiency, haste, onGround);
        return per >= 1000000.0 ? 1000000.0 : hardness * per;
    }

    public static double perHardness(BlockState state, ItemStack tool, double efficiency, double haste, boolean onGround) {
        double speed;
        double d = speed = tool.isEmpty() ? 1.0 : (double)tool.getDestroySpeed(state);
        if (speed > 1.0) {
            speed += Чары.эффективность(tool);
        }
        speed *= haste;
        if (!onGround) {
            speed /= 5.0;
        }
        if (speed <= 0.0) {
            return 1000000.0;
        }
        return Breaking.divisor(state, tool) / speed;
    }

    private static double divisor(BlockState state, ItemStack tool) {
        if (!state.requiresCorrectToolForDrops()) {
            return 30.0;
        }
        return !tool.isEmpty() && tool.isCorrectToolForDrops(state) ? 30.0 : 100.0;
    }

    public static boolean сДобычей(BlockState state, ItemStack tool) {
        return !state.requiresCorrectToolForDrops() || !tool.isEmpty() && tool.isCorrectToolForDrops(state);
    }

    public static boolean лучшеДляДобычи(boolean сДобычейНовой, double ценаНовой, boolean сДобычейВыбранной, double цена) {
        return сДобычейНовой != сДобычейВыбранной ? сДобычейНовой : ценаНовой < цена;
    }

    public static boolean breakable(BlockGetter level, BlockPos pos, BlockState state) {
        return !state.isAir() && !(state.getBlock() instanceof LiquidBlock) && (double)state.getDestroySpeed(level, pos) >= 0.0;
    }
}

