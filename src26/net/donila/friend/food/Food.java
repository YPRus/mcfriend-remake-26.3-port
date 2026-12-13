/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.food;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;

public final class Food {
    public static final double SCALE = 2.0;

    private Food() {
    }

    public static boolean edible(ItemStack stack) {
        return !stack.isEmpty() && stack.has(DataComponents.FOOD);
    }

    public static double restores(ItemStack stack) {
        FoodProperties food = (FoodProperties)stack.get(DataComponents.FOOD);
        return food == null ? 0.0 : (double)food.nutrition() / 2.0;
    }

    public static ItemStack best(Container bag, double room) {
        ItemStack best = ItemStack.EMPTY;
        double most = 0.0;
        if (bag == null || room <= 0.0) {
            return best;
        }
        for (int slot = 0; slot < bag.getContainerSize(); ++slot) {
            double gives;
            ItemStack stack = bag.getItem(slot);
            if (!Food.edible(stack) || !((gives = Food.restores(stack)) <= room) || !(gives > most)) continue;
            most = gives;
            best = stack;
        }
        return best;
    }

    public static ItemStack modest(Container bag, double room) {
        ItemStack best = ItemStack.EMPTY;
        double least = Double.MAX_VALUE;
        if (bag == null || room <= 0.0) {
            return best;
        }
        for (int slot = 0; slot < bag.getContainerSize(); ++slot) {
            double gives;
            ItemStack stack = bag.getItem(slot);
            if (!Food.edible(stack) || !((gives = Food.restores(stack)) <= room) || !(gives < least)) continue;
            least = gives;
            best = stack;
        }
        return best;
    }

    public static ItemStack smallest(Container bag) {
        ItemStack best = ItemStack.EMPTY;
        double least = Double.MAX_VALUE;
        if (bag == null) {
            return best;
        }
        for (int slot = 0; slot < bag.getContainerSize(); ++slot) {
            double gives;
            ItemStack stack = bag.getItem(slot);
            if (!Food.edible(stack) || !((gives = Food.restores(stack)) < least)) continue;
            least = gives;
            best = stack;
        }
        return best;
    }

    public static int chewTicks(ItemStack stack) {
        FoodProperties food = (FoodProperties)stack.get(DataComponents.FOOD);
        if (food == null) {
            return 0;
        }
        net.minecraft.world.item.component.Consumable съедание = (net.minecraft.world.item.component.Consumable)stack.get(DataComponents.CONSUMABLE);
        float секунд = съедание != null ? съедание.consumeSeconds() : net.minecraft.world.item.component.Consumable.DEFAULT_CONSUME_SECONDS;
        return Math.max(1, Math.round(секунд * 20.0f));
    }

    public static double eat(Container bag, ItemStack stack) {
        if (bag == null || !Food.edible(stack)) {
            return 0.0;
        }
        double gives = Food.restores(stack);
        stack.shrink(1);
        for (int slot = 0; slot < bag.getContainerSize(); ++slot) {
            if (bag.getItem(slot) != stack || !stack.isEmpty()) continue;
            bag.setItem(slot, ItemStack.EMPTY);
            break;
        }
        bag.setChanged();
        return gives;
    }
}

