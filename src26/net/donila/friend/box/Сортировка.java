package net.donila.friend.box;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;

/**
 * Простая сортировка склада: руда отдельно от семян, дерево отдельно, еда отдельно.
 * Категории: 0 — руда/минералы, 1 — семена/еда, 2 — дерево, 3 — инструменты, 4 — прочее.
 */
public final class Сортировка {
    public static final int РУДА = 0;
    public static final int ЕДА = 1;
    public static final int ДЕРЕВО = 2;
    public static final int ИНСТРУМЕНТЫ = 3;
    public static final int ПРОЧЕЕ = 4;

    private Сортировка() {
    }

    private static boolean есть(String путь, String... куски) {
        for (String к : куски) {
            if (путь.contains(к)) {
                return true;
            }
        }
        return false;
    }

    public static int категория(ItemStack s) {
        if (s.isEmpty()) {
            return -1;
        }
        String путь = net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(s.getItem()).getPath();
        if (net.donila.friend.item.ItemKinds.tool(s.getItem()) || net.donila.friend.item.ItemKinds.humanoidArmor(s) || есть(путь, "pickaxe", "axe", "shovel", "hoe", "sword", "helmet", "chestplate", "leggings", "boots")) {
            return ИНСТРУМЕНТЫ;
        }
        if (есть(путь, "log", "plank", "stick", "wood", "bamboo", "chest")) {
            return ДЕРЕВО;
        }
        if (есть(путь, "seed", "wheat", "carrot", "potato", "beetroot", "crop", "apple", "bread", "melon", "pumpkin") || s.has(DataComponents.FOOD)) {
            return ЕДА;
        }
        if (есть(путь, "ore", "ingot", "nugget", "gem", "diamond", "emerald", "iron", "gold", "copper", "lapis", "redstone", "coal", "quartz", "amethyst")) {
            return РУДА;
        }
        return ПРОЧЕЕ;
    }

    /** Преобладающая категория содержимого сундука; -1 — пустой. */
    public static int категорияСундука(Container ящик) {
        int[] счёт = new int[5];
        int всего = 0;
        for (int i = 0; i < ящик.getContainerSize(); ++i) {
            int к = категория(ящик.getItem(i));
            if (к < 0) {
                continue;
            }
            ++счёт[к];
            ++всего;
        }
        if (всего == 0) {
            return -1;
        }
        int лучший = 0;
        for (int i = 1; i < счёт.length; ++i) {
            if (счёт[i] > счёт[лучший]) {
                лучший = i;
            }
        }
        return счёт[лучший] * 2 >= всего ? лучший : ПРОЧЕЕ;
    }
}
