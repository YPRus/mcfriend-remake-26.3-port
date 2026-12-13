/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.item;

import java.util.Comparator;
import java.util.List;
import net.donila.friend.entity.WalkerEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

public class Call
extends Item {
    private static final double SEARCH = 1024.0;
    private static final double ASIDE = 1.0;

    public Call(Item.Properties properties) {
        super(properties);
    }

    public InteractionResult use(Level Level, Player user, InteractionHand InteractionHand) {
        ItemStack held = user.getItemInHand(InteractionHand);
        if (Level.isClientSide()) {
            return InteractionResult.SUCCESS.heldItemTransformedTo(held);
        }
        List<WalkerEntity> walkers = Level.getEntitiesOfClass(WalkerEntity.class, user.getBoundingBox().inflate(1024.0), entity -> !entity.isSpectator());
        if (walkers.isEmpty()) {
            Call.say(user, "Ходока поблизости нет — может, кусок мира не загружен");
            return InteractionResult.FAIL;
        }
        walkers.sort(Comparator.comparingDouble(arg_0 -> ((Player)user).distanceToSqr(arg_0)));
        WalkerEntity walker = (WalkerEntity)(walkers.get(0));
        int away = (int)Math.round(Math.sqrt(user.distanceToSqr((Entity)walker)));
        if (user.isShiftKeyDown()) {
            this.bring(Level, user, walker, away);
        } else {
            this.go(Level, user, walker, away);
        }
        return InteractionResult.SUCCESS.heldItemTransformedTo(held);
    }

    private void go(Level level, Player player, WalkerEntity walker, int away) {
        ServerPlayer server;
        block3: {
            block2: {
                if (!(player instanceof ServerPlayer)) break block2;
                server = (ServerPlayer)player;
                if (level instanceof ServerLevel) break block3;
            }
            return;
        }
        ServerLevel Level = (ServerLevel)level;
        double x = walker.getX() + 1.0;
        double z = walker.getZ();
        net.donila.friend.entity.PlayerTeleport.to(server, Level, x, walker.getY(), z, server.getYRot(), server.getXRot());
        this.puff(level, walker.blockPosition());
        this.puff(level, BlockPos.containing((double)x, (double)walker.getY(), (double)z));
        Call.say(player, "Ты у Ходока (было " + away + " бл)");
    }

    private void bring(Level level, Player player, WalkerEntity walker, int away) {
        BlockPos where = player.blockPosition();
        walker.stop();
        walker.teleportTo((double)where.getX() + 0.5, where.getY(), (double)where.getZ() + 0.5);
        this.puff(level, where);
        Call.say(player, "Ходок здесь (был в " + away + " бл), приказ снят");
    }

    private void puff(Level level, BlockPos where) {
        level.playSound(null, where, SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 0.6f, 1.4f);
    }

    private static void say(Player player, String Component) {
        player.sendOverlayMessage((Component)net.minecraft.network.chat.Component.literal((String)("[зов] " + Component)));
    }
}

