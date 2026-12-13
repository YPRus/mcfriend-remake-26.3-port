/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.drop;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
import java.util.function.UnaryOperator;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.phys.AABB;

public final class Drops {
    public static final Predicate<ItemEntity> ЛЮБОЕ = dropped -> true;
    public static final Predicate<ItemEntity> ОТЛЕЖАВШЕЕСЯ = dropped -> !dropped.hasPickUpDelay();

    private Drops() {
    }

    public static List<Taken> gather(LivingEntity who, AABB where, UnaryOperator<ItemStack> into, Predicate<ItemEntity> wanted) {
        ArrayList<Taken> took = new ArrayList<Taken>();
        for (ItemEntity dropped : who.level().getEntitiesOfClass(ItemEntity.class, where, entity -> !entity.isSpectator())) {
            Player thrower;
            ItemStack left;
            ItemStack lying;
            int had;
            int taken;
            if (!dropped.isAlive() || !wanted.test(dropped) || (taken = (had = (lying = dropped.getItem()).getCount()) - (left = (ItemStack)into.apply(lying)).getCount()) <= 0) continue;
            who.take((Entity)dropped, taken);
            if (left.isEmpty()) {
                dropped.discard();
            } else {
                dropped.setItem(left);
            }
            Drops.pop(who);
            Entity entity = dropped.getOwner();
            took.add(new Taken(lying.copyWithCount(taken), entity instanceof Player ? (thrower = (Player)entity) : null, dropped.getAge()));
        }
        return took;
    }

    private static void pop(LivingEntity who) {
        float pitch = ((who.getRandom().nextFloat() - who.getRandom().nextFloat()) * 0.7f + 1.0f) * 2.0f;
        who.level().playSound(null, who.getX(), who.getY(), who.getZ(), SoundEvents.ITEM_PICKUP, SoundSource.NEUTRAL, 0.2f, pitch);
    }

    public static Predicate<ItemEntity> notFrom(Entity who) {
        return dropped -> dropped.getOwner() != who;
    }

    public record Taken(ItemStack what, Player from, int возраст) {
    }
}

