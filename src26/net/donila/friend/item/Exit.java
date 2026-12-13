/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.item;

import java.util.Comparator;
import java.util.List;
import java.util.concurrent.Executor;
import net.donila.friend.entity.WalkerEntity;
import net.donila.friend.move.Surface;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

public class Exit
extends Item {
    private static final double SEARCH = 256.0;

    public Exit(Item.Properties properties) {
        super(properties);
    }

    public InteractionResult use(Level Level, Player user, InteractionHand InteractionHand) {
        ItemStack held = user.getItemInHand(InteractionHand);
        if (Level.isClientSide()) {
            return InteractionResult.SUCCESS.heldItemTransformedTo(held);
        }
        List<WalkerEntity> walkers = Level.getEntitiesOfClass(WalkerEntity.class, user.getBoundingBox().inflate(256.0), entity -> !entity.isSpectator());
        if (walkers.isEmpty()) {
            Exit.say(user, "Ходока рядом нет");
            return InteractionResult.FAIL;
        }
        walkers.sort(Comparator.comparingDouble(arg_0 -> ((Player)user).distanceToSqr(arg_0)));
        WalkerEntity walker = (WalkerEntity)(walkers.get(0));
        BlockPos where = walker.blockPosition();
        if (Surface.outside((ServerLevel)Level, where)) {
            Exit.say(user, "Он и так под открытым небом");
            return InteractionResult.FAIL;
        }
        Surface.Exit exit = Surface.near((ServerLevel)Level, where);
        if (exit != null) {
            Exit.go(walker, user, where, exit);
            return InteractionResult.SUCCESS.heldItemTransformedTo(held);
        }
        Exit.say(user, "Рядом выхода нет — ищу сушу по карте мира…");
        Surface.farLater((ServerLevel)Level, where).thenAcceptAsync(far -> {
            if (!walker.isAlive() || user.isRemoved()) {
                return;
            }
            if (far == null) {
                Exit.say(user, "Выхода наверх не нашёл даже по карте мира — вокруг вода");
                return;
            }
            Exit.go(walker, user, where, far);
        }, (Executor)((ServerLevel)Level).getServer());
        return InteractionResult.SUCCESS.heldItemTransformedTo(held);
    }

    private static void go(WalkerEntity walker, Player player, BlockPos where, Surface.Exit exit) {
        BlockPos top = exit.feet();
        walker.WalkTo(top, player);
        Exit.say(player, "Наверх, до " + top.toShortString() + " (" + (top.getY() - where.getY()) + " блоков вверх, " + exit.how() + ")");
    }

    private static void say(Player player, String Component) {
        player.sendOverlayMessage((Component)net.minecraft.network.chat.Component.literal((String)("[выход] " + Component)));
    }
}

