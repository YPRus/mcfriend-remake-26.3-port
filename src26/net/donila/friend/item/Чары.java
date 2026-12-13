/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.item;

import it.unimi.dsi.fastutil.objects.Object2IntMap;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.ItemStack;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.Holder;

public final class Чары {
    private Чары() {
    }

    public static int уровень(ItemStack вещь, ResourceKey<Enchantment> чары) {
        for (Object2IntMap.Entry ч : вещь.getEnchantments().entrySet()) {
            if (!((Holder)ч.getKey()).is(чары)) continue;
            return ч.getIntValue();
        }
        return 0;
    }

    public static double эффективность(ItemStack вещь) {
        int у = Чары.уровень(вещь, (ResourceKey<Enchantment>)Enchantments.EFFICIENCY);
        return у > 0 ? (double)(у * у) + 1.0 : 0.0;
    }
}

