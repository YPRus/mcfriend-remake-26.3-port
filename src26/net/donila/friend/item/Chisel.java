/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.item;

import net.donila.friend.debug.ChiselTest;
import net.donila.friend.debug.Slice;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.level.Level;

public class Chisel
extends Item {
    public Chisel(Item.Properties properties) {
        super(properties);
    }

    public InteractionResult use(Level Level, Player user, InteractionHand InteractionHand) {
        ItemStack held = user.getItemInHand(InteractionHand);
        if (!Level.isClientSide()) {
            ChiselTest.toggle(user);
        }
        return InteractionResult.SUCCESS.heldItemTransformedTo(held);
    }

    public InteractionResult useOnBlock(UseOnContext context) {
        Player player = context.getPlayer();
        if (context.getLevel().isClientSide() || player == null) {
            return InteractionResult.SUCCESS;
        }
        if (player.isShiftKeyDown()) {
            Slice.dump(player, context.getClickedPos());
        } else {
            ChiselTest.toggle(player);
        }
        return InteractionResult.SUCCESS;
    }
}

