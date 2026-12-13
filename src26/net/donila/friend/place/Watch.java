/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.place;

import java.util.ArrayList;
import java.util.List;
import net.donila.friend.McFriend;
import net.donila.friend.place.Book;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.Container;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.core.BlockPos;

public final class Watch {
    private static final List<Pending> waiting = new ArrayList<Pending>();

    private Watch() {
    }

    public static void register() {
        UseBlockCallback.EVENT.register((player, level, hand, hit) -> {
            BlockItem item;
            if (level.isClientSide() || !(level instanceof ServerLevel)) {
                return InteractionResult.PASS;
            }
            ServerLevel server = (ServerLevel)level;
            ItemStack held = player.getItemInHand(hand);
            Item patt0$temp = held.getItem();
            if (!(patt0$temp instanceof BlockItem) || !((item = (BlockItem)patt0$temp).getBlock() instanceof EntityBlock)) {
                return InteractionResult.PASS;
            }
            Watch.watch(server, hit.getBlockPos(), player);
            Watch.watch(server, hit.getBlockPos().relative(hit.getDirection()), player);
            return InteractionResult.PASS;
        });
        ServerTickEvents.END_SERVER_TICK.register(server -> Watch.look());
    }

    private static void watch(ServerLevel level, BlockPos where, Player who) {
        if (Watch.box(level, where) != null) {
            return;
        }
        waiting.add(new Pending(level, where.immutable(), who));
    }

    private static void look() {
        if (waiting.isEmpty()) {
            return;
        }
        for (Pending one : waiting) {
            if (Watch.box(one.level(), one.where()) == null) continue;
            Book.of(one.level()).own(one.where(), Book.Whose.OWN);
            McFriend.LOGGER.info("Места: {} поставил ящик в {} — теперь он хозяйский", one.who().getName().getString(), one.where().toShortString());
        }
        waiting.clear();
    }

    private static Container box(ServerLevel level, BlockPos where) {
        Container container;
        BlockEntity blockEntity = level.getBlockEntity(where);
        return blockEntity instanceof Container ? (container = (Container)blockEntity) : null;
    }

    private record Pending(ServerLevel level, BlockPos where, Player who) {
    }
}

