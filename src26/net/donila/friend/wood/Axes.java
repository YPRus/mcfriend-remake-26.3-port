/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.wood;

import net.donila.friend.entity.WalkerEntity;
import net.donila.friend.item.Чары;
import net.donila.friend.skills.OpenSkills;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.item.ItemStack;

public final class Axes {
    private Axes() {
    }

    public static int ступень(ItemStack чем) {
        if (чем.isEmpty() || !net.donila.friend.item.ItemKinds.axe(чем.getItem())) {
            return 0;
        }
        return net.donila.friend.item.ItemKinds.toolTier(чем);
    }

    public static int умеет() {
        return OpenSkills.инструменты();
    }

    public static boolean годится(ItemStack чем) {
        int с = Axes.ступень(чем);
        return с > 0 && с <= Axes.умеет();
    }

    public static double скорость(ItemStack топор) {
        double с = топор.getDestroySpeed(Blocks.OAK_LOG.defaultBlockState());
        return с > 1.0 ? с + Чары.эффективность(топор) : с;
    }

    public static int ранг(ItemStack топор) {
        if (Axes.ступень(топор) == 0) {
            return 0;
        }
        int быстрота = (int)Math.min(499L, Math.round(Axes.скорость(топор) * 10.0));
        return (Axes.золотой(топор) ? 1 : 500) + быстрота;
    }

    private static boolean золотой(ItemStack топор) {
        return net.donila.friend.item.ItemKinds.golden(топор.getItem());
    }

    public static ItemStack лучший(WalkerEntity who) {
        ItemStack лучший = Axes.годится(who.getMainHandItem()) ? who.getMainHandItem() : ItemStack.EMPTY;
        for (int i = 0; i < who.bag().getContainerSize(); ++i) {
            ItemStack s = who.bag().getItem(i);
            if (!Axes.годится(s) || Axes.ранг(s) <= Axes.ранг(лучший)) continue;
            лучший = s;
        }
        return лучший;
    }

    public static int ступеньУ(WalkerEntity who) {
        int с = Axes.годится(who.getMainHandItem()) ? Axes.ступень(who.getMainHandItem()) : 0;
        for (int i = 0; i < who.bag().getContainerSize(); ++i) {
            ItemStack s = who.bag().getItem(i);
            if (!Axes.годится(s)) continue;
            с = Math.max(с, Axes.ступень(s));
        }
        return с;
    }

    public static int сколько(int ступень, int выбрано) {
        if (ступень >= 4) {
            boolean можно = выбрано == 16 || выбрано == 32 || выбрано == 64 || ступень >= 5 && выбрано == 128;
            return можно ? выбрано : 32;
        }
        return ступень >= 2 ? 32 : 16;
    }
}

