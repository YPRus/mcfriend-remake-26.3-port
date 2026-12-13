/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.item;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.donila.friend.debug.JumpTest;
import net.donila.friend.debug.SpeedTest;
import net.donila.friend.entity.WalkerEntity;
import net.donila.friend.move.Terrain;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;

public class Gauge
extends Item {
    private static final Map<UUID, BlockPos> STARTS = new HashMap<UUID, BlockPos>();
    private static final Map<UUID, BlockPos> FINISHES = new HashMap<UUID, BlockPos>();

    public Gauge(Item.Properties properties) {
        super(properties);
    }

    public InteractionResult useOnBlock(UseOnContext context) {
        if (context.getLevel().isClientSide()) {
            return InteractionResult.SUCCESS;
        }
        Player Player = context.getPlayer();
        if (!(Player instanceof ServerPlayer)) {
            return InteractionResult.PASS;
        }
        ServerPlayer player = (ServerPlayer)Player;
        BlockPos spot = Terrain.footing((BlockGetter)context.getLevel(), context.getClickedPos().relative(context.getClickedFace()), 1.8);
        return player.isShiftKeyDown() ? this.begin(player) : this.mark((Player)player, spot);
    }

    private InteractionResult mark(Player player, BlockPos spot) {
        UUID id = player.getUUID();
        if (STARTS.get(id) == null) {
            STARTS.put(id, spot);
            FINISHES.remove(id);
            Gauge.say(player, "Старт: " + spot.toShortString() + ". Теперь ткни в конец");
            return InteractionResult.CONSUME;
        }
        if (FINISHES.get(id) == null) {
            FINISHES.put(id, spot);
            double length = Math.sqrt(STARTS.get(id).distSqr((Vec3i)spot));
            Gauge.say(player, "Финиш: " + spot.toShortString() + ", длина " + String.format("%.0f", length) + " бл. Шифт — поехали");
            return InteractionResult.CONSUME;
        }
        STARTS.put(id, spot);
        FINISHES.remove(id);
        Gauge.say(player, "Начинаю заново. Старт: " + spot.toShortString());
        return InteractionResult.CONSUME;
    }

    private InteractionResult begin(ServerPlayer player) {
        if (SpeedTest.running()) {
            SpeedTest.stop();
            Gauge.say((Player)player, "Прежний замер оборван");
            return InteractionResult.CONSUME;
        }
        BlockPos start = STARTS.get(player.getUUID());
        BlockPos finish = FINISHES.get(player.getUUID());
        if (start == null || finish == null) {
            Gauge.say((Player)player, "Нужны обе точки: ткни в начало, потом в конец");
            return InteractionResult.FAIL;
        }
        SpeedTest.start(player, start, finish);
        return InteractionResult.CONSUME;
    }

    public InteractionResult use(Level Level, Player user, InteractionHand InteractionHand) {
        ItemStack held = user.getItemInHand(InteractionHand);
        if (Level.isClientSide() || !(user instanceof ServerPlayer)) {
            return InteractionResult.SUCCESS.heldItemTransformedTo(held);
        }
        ServerPlayer server = (ServerPlayer)user;
        if (user.isShiftKeyDown()) {
            WalkerEntity.tracing = !WalkerEntity.tracing;
            Gauge.say(user, WalkerEntity.tracing ? "След включён — теперь каждый тик пишется в лог" : "След выключен");
            return InteractionResult.CONSUME.heldItemTransformedTo(held);
        }
        if (JumpTest.running()) {
            JumpTest.stop();
            Gauge.say(user, "Прежний замер прыжка оборван");
            return InteractionResult.CONSUME.heldItemTransformedTo(held);
        }
        BlockPos start = STARTS.get(user.getUUID());
        BlockPos line = FINISHES.get(user.getUUID());
        if (start == null || line == null) {
            Gauge.say(user, "Нужны обе точки: начало разбега и черта, с которой прыгать");
            return InteractionResult.FAIL;
        }
        JumpTest.start(server, start, line);
        return InteractionResult.CONSUME.heldItemTransformedTo(held);
    }

    private static void say(Player player, String Component) {
        player.sendOverlayMessage((Component)net.minecraft.network.chat.Component.literal((String)("[мерка] " + Component)));
    }
}

