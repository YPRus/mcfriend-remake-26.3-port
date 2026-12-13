/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.item;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.donila.friend.McFriend;
import net.donila.friend.debug.BoxReport;
import net.donila.friend.debug.Cut;
import net.donila.friend.item.ModItems;
import net.donila.friend.move.Moves;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

public class Frame
extends Item {
    private static final Map<UUID, BlockPos[]> BOXES = new HashMap<UUID, BlockPos[]>();

    public Frame(Item.Properties properties) {
        super(properties);
    }

    public InteractionResult useOnBlock(UseOnContext context) {
        Player player = context.getPlayer();
        if (context.getLevel().isClientSide() || !(player instanceof ServerPlayer)) {
            return InteractionResult.SUCCESS;
        }
        ServerPlayer server = (ServerPlayer)player;
        if (player.isShiftKeyDown()) {
            BOXES.remove(player.getUUID());
            Frame.show(server);
            Frame.say(server, "выделение сброшено");
            return InteractionResult.CONSUME;
        }
        BlockPos[] box = BOXES.computeIfAbsent(player.getUUID(), key -> new BlockPos[2]);
        BlockPos at = context.getClickedPos();
        if (box[0] == null || box[1] != null) {
            box[0] = at;
            box[1] = null;
            Frame.say(server, "угол A: " + at.toShortString());
        } else {
            box[1] = at;
            Frame.say(server, String.format("угол B: %s · коробка %s", at.toShortString(), Frame.size(box[0], box[1])));
        }
        Frame.show(server);
        return InteractionResult.CONSUME;
    }

    public InteractionResult use(Level Level, Player user, InteractionHand InteractionHand) {
        ItemStack held = user.getItemInHand(InteractionHand);
        if (Level.isClientSide() || !(user instanceof ServerPlayer)) {
            return InteractionResult.SUCCESS.heldItemTransformedTo(held);
        }
        ServerPlayer server = (ServerPlayer)user;
        this.save(server);
        return InteractionResult.CONSUME.heldItemTransformedTo(held);
    }

    private void save(ServerPlayer player) {
        BlockPos[] box = BOXES.get(player.getUUID());
        if (box == null || box[0] == null || box[1] == null) {
            Frame.say(player, "сперва обведи область: два тычка по блокам");
            return;
        }
        BlockPos[] pair = ModItems.Wand.lastPair((Player)player);
        if (pair == null) {
            Frame.say(player, "сперва проложи маршрут Указкой: шифт-тычок начало, шифт-тычок конец");
            return;
        }
        long cells = Cut.cells(box[0], box[1]);
        if (cells > 2000000L) {
            Frame.say(player, String.format("коробка великовата: %d клеток, больше %d нельзя", cells, 2000000L));
            return;
        }
        if (!Frame.inside(box, pair[0]) || !Frame.inside(box, pair[1])) {
            Frame.say(player, "начало или цель вне рамки — расширь её");
            return;
        }
        Moves.Body body = ModItems.Wand.bodyFor((Player)player, true);
        String tool = player.getOffhandItem().isEmpty() ? "" : BuiltInRegistries.ITEM.getKey(player.getOffhandItem().getItem()).toString();
        String name = "срез-" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("MM-dd-HH-mm-ss"));
        try {
            Cut.Done done = Cut.write(player.level(), box[0], box[1], pair[0], pair[1], body, tool, name);
            Frame.say(player, String.format("записано: %s · %d блоков из %d клеток", done.name(), done.blocks(), done.cells()));
            McFriend.LOGGER.info("Рамка: записан срез {} — {} блоков, коробка {} клеток, начало {}, цель {}", new Object[]{done.name(), done.blocks(), done.cells(), pair[0].toShortString(), pair[1].toShortString()});
        }
        catch (IOException problem) {
            Frame.say(player, "не записалось: " + problem.getMessage());
            McFriend.LOGGER.warn("Рамка: не записалось", (Throwable)problem);
        }
    }

    private static boolean inside(BlockPos[] box, BlockPos at) {
        return at.getX() >= Math.min(box[0].getX(), box[1].getX()) && at.getX() <= Math.max(box[0].getX(), box[1].getX()) && at.getY() >= Math.min(box[0].getY(), box[1].getY()) && at.getY() <= Math.max(box[0].getY(), box[1].getY()) && at.getZ() >= Math.min(box[0].getZ(), box[1].getZ()) && at.getZ() <= Math.max(box[0].getZ(), box[1].getZ());
    }

    private static String size(BlockPos a, BlockPos b) {
        return String.format("%d×%d×%d = %d клеток", Math.abs(a.getX() - b.getX()) + 1, Math.abs(a.getY() - b.getY()) + 1, Math.abs(a.getZ() - b.getZ()) + 1, Cut.cells(a, b));
    }

    private static void show(ServerPlayer player) {
        BlockPos[] box = BOXES.get(player.getUUID());
        BoxReport report = box == null ? BoxReport.none() : new BoxReport(box[0] != null, box[0] == null ? BlockPos.ZERO : box[0], box[1] != null, box[1] == null ? BlockPos.ZERO : box[1]);
        ServerPlayNetworking.send((ServerPlayer)player, (CustomPacketPayload)report);
    }

    private static void say(ServerPlayer player, String Component) {
        player.sendOverlayMessage((Component)net.minecraft.network.chat.Component.literal((String)("[рамка] " + Component)));
    }
}

