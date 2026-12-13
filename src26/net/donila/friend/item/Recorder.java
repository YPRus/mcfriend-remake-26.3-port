/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.item;

import net.donila.friend.McFriend;
import net.donila.friend.debug.TraceMode;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.level.Level;

public class Recorder
extends Item {
    private static boolean writing;

    public Recorder(Item.Properties properties) {
        super(properties);
    }

    public InteractionResult use(Level Level, Player user, InteractionHand InteractionHand) {
        ItemStack held = user.getItemInHand(InteractionHand);
        if (!Level.isClientSide()) {
            Recorder.toggle(user);
        }
        return InteractionResult.SUCCESS.heldItemTransformedTo(held);
    }

    public InteractionResult useOnBlock(UseOnContext context) {
        Player player = context.getPlayer();
        if (!context.getLevel().isClientSide() && player != null) {
            Recorder.toggle(player);
        }
        return InteractionResult.SUCCESS;
    }

    private static void toggle(Player player) {
        writing = !writing;
        String line = writing ? "самописец: пишу каждый тик — иди и прыгай" : "самописец: остановлен, итог в логе";
        McFriend.LOGGER.info(line);
        player.sendOverlayMessage((Component)Component.literal((String)line));
        if (player instanceof ServerPlayer) {
            ServerPlayer server = (ServerPlayer)player;
            ServerPlayNetworking.send((ServerPlayer)server, (CustomPacketPayload)new TraceMode(writing));
        }
    }
}

