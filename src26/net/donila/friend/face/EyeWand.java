/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.face;

import net.donila.friend.face.Aim;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.ChatFormatting;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.Level;

public class EyeWand
extends Item {
    private static volatile Vec3 target;
    private static volatile ResourceKey<Level> where;
    private static volatile Entity живое;

    public EyeWand(Item.Properties properties) {
        super(properties);
    }

    public static Vec3 target(Level level) {
        ResourceKey<Level> мир = where;
        if (мир == null || !мир.equals(level.dimension())) {
            return null;
        }
        Entity кто = живое;
        if (кто != null) {
            if (кто.isRemoved() || кто.level() != level) {
                живое = null;
            } else {
                return кто.getEyePosition();
            }
        }
        return target;
    }

    public static boolean alive() {
        Entity кто = живое;
        return кто != null && !кто.isRemoved();
    }

    public static void forget() {
        target = null;
        where = null;
        живое = null;
    }

    public InteractionResult useOnBlock(UseOnContext context) {
        Level level = context.getLevel();
        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        }
        target = context.getClickLocation();
        where = level.dimension();
        живое = null;
        EyeWand.сказать(context.getPlayer(), String.format("[глаза] смотрит сюда: %.1f %.1f %.1f", EyeWand.target.x, EyeWand.target.y, EyeWand.target.z));
        return InteractionResult.CONSUME;
    }

    public InteractionResult useOnEntity(ItemStack stack, Player user, LivingEntity entity, InteractionHand InteractionHand) {
        Level level = user.level();
        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        }
        живое = entity;
        target = entity.getEyePosition();
        where = level.dimension();
        EyeWand.сказать(user, "[глаза] смотрит на " + entity.getName().getString() + " — цель живая, плавание слабее");
        return InteractionResult.CONSUME;
    }

    public InteractionResult use(Level Level, Player user, InteractionHand InteractionHand) {
        if (!Level.isClientSide()) {
            EyeWand.forget();
            EyeWand.сказать(user, "[глаза] отпустил, взгляд снова по ползункам");
        }
        return (Level.isClientSide() ? InteractionResult.SUCCESS : InteractionResult.CONSUME).heldItemTransformedTo(user.getItemInHand(InteractionHand));
    }

    private static void сказать(Player кому, String что) {
        if (кому != null) {
            кому.sendOverlayMessage((Component)Component.literal((String)что).withStyle(ChatFormatting.GRAY));
        }
    }

    public static float[] aim(Vec3 eye, Vec3 at, float headYaw, float headPitch, float sweep) {
        return Aim.pupil(eye.x, eye.y, eye.z, at.x, at.y, at.z, headYaw, headPitch, sweep);
    }
}

