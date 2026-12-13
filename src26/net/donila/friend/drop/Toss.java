/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.drop;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.ClipContext;

public final class Toss {
    public static final float SPEED = 0.3f;
    public static final float LIFT = 0.1f;
    public static final int DELAY = 40;
    static final double ДАЛЬ_НА_СКОРОСТЬ = 11.1;
    static final int ПОД_НОГИ_ЖДАТЬ = 10;
    static final float ПОД_НОГИ_ДАЛЬШЕ = 0.5f;
    static final double ВВЕРХ_ВПЛОТНУЮ = 1.2;
    static final double ВВЕРХ_НЕ_РЕЗЧЕ = 1.0;
    static final double ВВЕРХ_ВБОК_НЕ_РЕЗЧЕ = 0.6;

    private Toss() {
    }

    public static ItemEntity toss(LivingEntity who, ItemStack what, Vec3 where) {
        return Toss.бросить(who, what, where, 0.3f, 40);
    }

    public static ItemEntity подНоги(LivingEntity who, ItemStack what, Vec3 where) {
        double даль = Math.hypot(where.x - who.getX(), where.z - who.getZ());
        return Toss.бросить(who, what, where, (float)Math.min(0.5, даль / 11.1), 10);
    }

    public static ItemEntity вверх(LivingEntity who, ItemStack what, Vec3 where) {
        if (what == null || what.isEmpty()) {
            return null;
        }
        Vec3 рука = new Vec3(who.getX(), who.getEyeY() - 0.3, who.getZ());
        Vec3 дуга = Toss.дугаВверх(who, рука, where);
        if (дуга == null) {
            return null;
        }
        ItemEntity thrown = new ItemEntity(who.level(), рука.x, рука.y, рука.z, what.copy());
        thrown.setDeltaMovement(дуга);
        thrown.setThrower((Entity)who);
        thrown.setPickUpDelay(0);
        who.level().addFreshEntity((Entity)thrown);
        who.swing(InteractionHand.MAIN_HAND, net.minecraft.world.item.component.SwingAnimation.DEFAULT, false);
        return thrown;
    }

    public static boolean можноВверх(LivingEntity who, Vec3 where) {
        return Toss.дугаВверх(who, new Vec3(who.getX(), who.getEyeY() - 0.3, who.getZ()), where) != null;
    }

    private static Vec3 дугаВверх(LivingEntity who, Vec3 рука, Vec3 where) {
        boolean вплотную = Math.hypot(where.x - рука.x, where.z - рука.z) <= 1.2;
        Vec3 куда = вплотную ? new Vec3(рука.x, where.y + 0.3, рука.z) : where.add(0.0, 0.3, 0.0);
        double вбокX = куда.x - рука.x;
        double вбокZ = куда.z - рука.z;
        double вбок = Math.hypot(вбокX, вбокZ);
        double вверх = куда.y - рука.y;
        double g = 0.04;
        double d = 0.98;
        double предел = -g / (1.0 - d);
        for (int тиков = 6; тиков <= 40; ++тиков) {
            double wz;
            double сумма = (1.0 - Math.pow(d, тиков)) / (1.0 - d);
            double v0 = g + предел + (вверх - (double)тиков * предел) / сумма;
            double w0 = вбок / сумма;
            double подлёт = предел + (v0 - g - предел) * Math.pow(d, тиков - 1);
            if (подлёт > -0.05 || v0 > 1.0 || w0 > 0.6) continue;
            double wx = вбок < 1.0E-4 ? 0.0 : вбокX / вбок * w0;
            double d2 = wz = вбок < 1.0E-4 ? 0.0 : вбокZ / вбок * w0;
            if (!Toss.чисто(who, рука, wx, v0, wz, тиков)) continue;
            return new Vec3(wx, v0, wz);
        }
        return null;
    }

    private static boolean чисто(LivingEntity who, Vec3 от, double wx, double vy, double wz, int тиков) {
        Vec3 было = от;
        double x = wx;
        double y = vy;
        double z = wz;
        if (!who.level().noCollision(AABB.ofSize((Vec3)от, (double)0.25, (double)0.25, (double)0.25))) {
            return false;
        }
        for (int т = 0; т < тиков; ++т) {
            Vec3 стало = было.add(x, y -= 0.04, z);
            if (who.level().clip(new ClipContext(было, стало, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, (Entity)who)).getType() != HitResult.Type.MISS || !who.level().noCollision(AABB.ofSize((Vec3)стало, (double)0.25, (double)0.25, (double)0.25))) {
                return false;
            }
            было = стало;
            x *= 0.98;
            y *= 0.98;
            z *= 0.98;
        }
        return true;
    }

    private static ItemEntity бросить(LivingEntity who, ItemStack what, Vec3 where, float скорость, int ждать) {
        if (what == null || what.isEmpty()) {
            return null;
        }
        ItemEntity thrown = new ItemEntity(who.level(), who.getX(), who.getEyeY() - 0.3, who.getZ(), what.copy());
        Vec3 aim = where == null ? who.getViewVector(1.0f) : where.subtract(who.getX(), who.getEyeY() - 0.3, who.getZ());
        Vec3 flat = new Vec3(aim.x, 0.0, aim.z);
        Vec3 push = flat.lengthSqr() < 1.0E-4 ? new Vec3(0.0, (double)0.1f, 0.0) : flat.normalize().scale((double)скорость).add(0.0, (double)0.1f, 0.0);
        thrown.setDeltaMovement(push);
        thrown.setThrower((Entity)who);
        thrown.setPickUpDelay(ждать);
        who.level().addFreshEntity((Entity)thrown);
        who.swing(InteractionHand.MAIN_HAND, net.minecraft.world.item.component.SwingAnimation.DEFAULT, false);
        return thrown;
    }

    public static ItemStack take(Container bag, ItemStack like, int howMany) {
        if (bag == null || like == null || like.isEmpty() || howMany <= 0) {
            return ItemStack.EMPTY;
        }
        ItemStack out = ItemStack.EMPTY;
        int left = howMany;
        for (int slot = 0; slot < bag.getContainerSize() && left > 0; ++slot) {
            ItemStack there = bag.getItem(slot);
            if (there.isEmpty() || !ItemStack.isSameItemSameComponents((ItemStack)there, (ItemStack)like)) continue;
            int taken = Math.min(left, there.getCount());
            if (out.isEmpty()) {
                out = there.copyWithCount(taken);
            } else {
                out.grow(taken);
            }
            there.shrink(taken);
            left -= taken;
            if (!there.isEmpty()) continue;
            bag.setItem(slot, ItemStack.EMPTY);
        }
        if (!out.isEmpty()) {
            bag.setChanged();
        }
        return out;
    }

    public static String name(ItemStack what) {
        if (what == null || what.isEmpty()) {
            return "ничего";
        }
        String label = what.getHoverName().getString();
        return what.getCount() > 1 ? label + " ×" + what.getCount() : label;
    }
}

