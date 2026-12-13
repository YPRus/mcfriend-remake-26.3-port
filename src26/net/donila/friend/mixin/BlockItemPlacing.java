/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.mixin;

import net.donila.friend.home.Placed;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.InteractionResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={BlockItem.class})
public abstract class BlockItemPlacing {
    @Inject(method={"place(Lnet/minecraft/world/item/context/BlockPlaceContext;)Lnet/minecraft/world/InteractionResult;"}, at={@At(value="HEAD")})
    private void mcfriend$начал(BlockPlaceContext context, CallbackInfoReturnable<InteractionResult> cir) {
        if (context.getPlayer() != null && !context.getLevel().isClientSide()) {
            Placed.ставитНачал();
        }
    }

    @Inject(method={"place(Lnet/minecraft/world/item/context/BlockPlaceContext;)Lnet/minecraft/world/InteractionResult;"}, at={@At(value="RETURN")})
    private void mcfriend$кончил(BlockPlaceContext context, CallbackInfoReturnable<InteractionResult> cir) {
        if (context.getPlayer() != null && !context.getLevel().isClientSide()) {
            Placed.ставитКончил();
        }
    }
}

