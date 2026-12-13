/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.donila.friend.box.Box;
import net.donila.friend.box.Сортировка;
import net.donila.friend.box.Сундуки;
import net.donila.friend.drop.Toss;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.МешокБори;
import net.donila.friend.food.Food;
import net.donila.friend.home.BoryaBed;
import net.donila.friend.home.HomeMemory;
import net.donila.friend.task.ДеревянныеВещи;
import net.donila.friend.task.ЖелезныеВещи;
import net.donila.friend.task.ПодЗемлёй;
import net.donila.friend.task.Поесть;
import net.donila.friend.task.Ценности;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.tags.ItemTags;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.Level;

public final class Лишнее {
    public static final int РЯД = 9;
    static final double ЕДЫ_СЕБЕ = 10.0;
    static final int ПРОСТОЕ = 0;
    static final int С_ЗВЕРЯ = 1;
    static final int ЗАПАСНОЕ = 2;
    static final int ПРОЧЕЕ = 3;
    static final int НИКОГДА = -1;

    private Лишнее() {
    }

    public static int[] своё(BoryaEntity who) {
        Container мешок = who.bag();
        int[] своё = new int[27];
        ArrayList<Integer> еда = new ArrayList<Integer>();
        for (int i = 0; i < 27; ++i) {
            ItemStack s = мешок.getItem(i);
            if (s.isEmpty()) continue;
            if (Лишнее.твоёИлиНужное(who, s)) {
                своё[i] = s.getCount();
                continue;
            }
            if (!Поесть.можноСамому(s)) continue;
            еда.add(i);
        }
        еда.sort((a, b) -> Double.compare(Food.restores(мешок.getItem(a.intValue())), Food.restores(мешок.getItem(b.intValue()))));
        double набрано = 0.0;
        Iterator iterator = еда.iterator();
        while (iterator.hasNext()) {
            int надо;
            int i = (Integer)iterator.next();
            if (набрано >= 10.0) break;
            ItemStack s = мешок.getItem(i);
            double даёт = Math.max(0.1, Food.restores(s));
            своё[i] = надо = Math.min(s.getCount(), (int)Math.ceil((10.0 - набрано) / даёт));
            набрано += (double)надо * даёт;
        }
        return своё;
    }

    static boolean твоёИлиНужное(BoryaEntity who, ItemStack s) {
        if (s.typeHolder().is(ItemTags.BEDS)) {
            return true;
        }
        if (who.дрова() != null && s.typeHolder().is(ItemTags.LOGS)) {
            return true;
        }
        if (ДеревянныеВещи.добыча() && (ДеревянныеВещи.своёДерево(s) || ЖелезныеВещи.своё(who, s))) {
            return true;
        }
        return who.подЗемлёй().естьТвоя() && ПодЗемлёй.рудное(s);
    }

    public static int мест(BoryaEntity who) {
        int[] своё = Лишнее.своё(who);
        int n = 0;
        for (int i = 0; i < 27; ++i) {
            if (who.bag().getItem(i).getCount() <= своё[i]) continue;
            ++n;
        }
        return n;
    }

    public static boolean забит(BoryaEntity who) {
        for (int i = 0; i < 27; ++i) {
            if (!who.bag().getItem(i).isEmpty()) continue;
            return false;
        }
        return true;
    }

    static int ступень(ItemStack s) {
        if (s.has(DataComponents.FOOD) || Ценности.метка(s) != null || s.typeHolder().is(ItemTags.BEDS)) {
            return -1;
        }
        if ((s.getItem() == Items.GRAVEL) || (s.getItem() == Items.SAND) || (s.getItem() == Items.RED_SAND) || (s.getItem() == Items.FLINT) || s.is(ItemTags.SAPLINGS) || (s.getItem() == Items.STICK) || s.is(ItemTags.VILLAGER_PLANTABLE_SEEDS) || (s.getItem() == Items.WHEAT_SEEDS) || МешокБори.блок(s) || (s.getItem() == Items.COBBLED_DEEPSLATE) || (s.getItem() == Items.ANDESITE) || (s.getItem() == Items.DIORITE) || (s.getItem() == Items.GRANITE) || (s.getItem() == Items.TUFF) || (s.getItem() == Items.NETHERRACK) || (s.getItem() == Items.DEAD_BUSH) || (s.getItem() == Items.SHORT_GRASS) || (s.getItem() == Items.FERN) || (s.getItem() == Items.CLAY_BALL) || (s.getItem() == Items.STONE)) {
            return 0;
        }
        if ((s.getItem() == Items.LEATHER) || (s.getItem() == Items.FEATHER) || s.typeHolder().is(ItemTags.WOOL)) {
            return 1;
        }
        if (net.donila.friend.item.ItemKinds.humanoidArmor(s) || МешокБори.своя(s) >= 0 || s.typeHolder().is(ItemTags.SHOVELS)) {
            return 2;
        }
        return 3;
    }

    public static ItemStack выкинуть(BoryaEntity who) {
        Container мешок = who.bag();
        int[] своё = Лишнее.своё(who);
        int лучшее = -1;
        int ступеньЛучшего = Integer.MAX_VALUE;
        for (int i = 0; i < 27; ++i) {
            int с;
            ItemStack s = мешок.getItem(i);
            if (s.isEmpty() || своё[i] > 0 || (с = Лишнее.ступень(s)) == -1 || с >= ступеньЛучшего && (с != ступеньЛучшего || s.getCount() >= мешок.getItem(лучшее).getCount())) continue;
            лучшее = i;
            ступеньЛучшего = с;
        }
        if (лучшее < 0) {
            return ItemStack.EMPTY;
        }
        ItemStack что = мешок.getItem(лучшее).copy();
        мешок.setItem(лучшее, ItemStack.EMPTY);
        мешок.setChanged();
        Vec3 взгляд = who.getViewVector(1.0f);
        Vec3 вбок = new Vec3(-взгляд.z, 0.0, взгляд.x);
        Vec3 куда = вбок.lengthSqr() < 1.0E-4 ? who.position().add(1.3, 0.0, 0.0) : who.position().add(вбок.normalize().scale(1.3));
        Toss.подНоги((LivingEntity)who, что, куда);
        return что;
    }

    public static BlockPos сундук(BoryaEntity who, ServerLevel мир, double даль) {
        HomeMemory.Дом дом = who.дом().дом();
        if (дом == null || Math.hypot(who.getX() - дом.x(), who.getZ() - дом.z()) > даль + 24.0) {
            return null;
        }
        List<ItemStack> лишнее = Лишнее.лишнее(who);
        if (лишнее.isEmpty()) {
            return null;
        }
        int cx = Mth.floor((double)дом.x());
        int cz = Mth.floor((double)дом.z());
        int нужная = Сортировка.категория(лишнее.get(0));
        BlockPos лучший = null;
        double ближе = Double.MAX_VALUE;
        int лучшийСчёт = Integer.MAX_VALUE;
        // Раньше перебирались все клетки дома (десятки тысяч), и на каждой
        // читался блок. Теперь — только блок-сущности загруженных кусков.
        for (BlockPos p : Сундуки.вРядом(мир, cx, cz, 24, дом.низ() - 1, дом.верх() + 1)) {
            Container ящик;
            double d;
            if (Box.trapped((Level)мир, p) || !BoryaBed.вДоме(дом, p)
                || (d = who.distanceToSqr(Vec3.atCenterOf(p))) > даль * даль
                || (ящик = Box.at((Level)мир, p)) == null || !Лишнее.местоЕсть(ящик, лишнее)) {
                continue;
            }
            int cat = Сортировка.категорияСундука(ящик);
            int счёт = cat == нужная ? 0 : (cat < 0 ? 1 : 2);
            if (счёт > лучшийСчёт || счёт == лучшийСчёт && d >= ближе) {
                continue;
            }
            лучший = p.immutable();
            ближе = d;
            лучшийСчёт = счёт;
        }
        return лучший;
    }

    static List<ItemStack> лишнее(BoryaEntity who) {
        Container мешок = who.bag();
        int[] своё = Лишнее.своё(who);
        ArrayList<ItemStack> всё = new ArrayList<ItemStack>();
        for (int i = 0; i < 27; ++i) {
            ItemStack s = мешок.getItem(i);
            if (s.getCount() <= своё[i]) continue;
            всё.add(s.copyWithCount(s.getCount() - своё[i]));
        }
        return всё;
    }

    static boolean местоЕсть(Container ящик, List<ItemStack> что) {
        for (int i = 0; i < ящик.getContainerSize(); ++i) {
            ItemStack там = ящик.getItem(i);
            for (ItemStack s : что) {
                if (!(там.isEmpty() ? ящик.canPlaceItem(i, s) : ItemStack.isSameItemSameComponents((ItemStack)там, (ItemStack)s) && там.getCount() < там.getMaxStackSize() && ящик.canPlaceItem(i, s))) continue;
                return true;
            }
        }
        return false;
    }

    public static int положить(BoryaEntity who, Container ящик) {
        Container мешок = who.bag();
        int[] своё = Лишнее.своё(who);
        int положил = 0;
        for (int i = 0; i < 27; ++i) {
            ItemStack часть;
            int легло;
            ItemStack s = мешок.getItem(i);
            int лишнего = s.getCount() - своё[i];
            if (лишнего <= 0 || (легло = лишнего - Лишнее.вЯщик(ящик, часть = s.copyWithCount(лишнего)).getCount()) <= 0) continue;
            s.shrink(легло);
            положил += легло;
            if (!s.isEmpty()) continue;
            мешок.setItem(i, ItemStack.EMPTY);
        }
        мешок.setChanged();
        ящик.setChanged();
        return положил;
    }

    static ItemStack вЯщик(Container ящик, ItemStack s) {
        int i;
        for (i = 0; i < ящик.getContainerSize() && !s.isEmpty(); ++i) {
            ItemStack там = ящик.getItem(i);
            if (там.isEmpty() || !ItemStack.isSameItemSameComponents((ItemStack)там, (ItemStack)s) || там.getCount() >= там.getMaxStackSize() || !ящик.canPlaceItem(i, s)) continue;
            int n = Math.min(там.getMaxStackSize() - там.getCount(), s.getCount());
            там.grow(n);
            s.shrink(n);
        }
        for (i = 0; i < ящик.getContainerSize() && !s.isEmpty(); ++i) {
            if (!ящик.getItem(i).isEmpty() || !ящик.canPlaceItem(i, s)) continue;
            int n = Math.min(s.getCount(), Math.min(s.getMaxStackSize(), ящик.getMaxStackSize()));
            ящик.setItem(i, s.copyWithCount(n));
            s.shrink(n);
        }
        return s;
    }

    static boolean цел(ServerLevel мир, BlockPos p) {
        return p != null && мир.isInWorldBounds(p) && мир.getBlockState(p).getBlock() instanceof ChestBlock;
    }

    static boolean нужнаДелу(BoryaEntity who, ItemEntity e) {
        ItemStack s = e.getItem();
        return s.has(DataComponents.FOOD) || s.typeHolder().is(ItemTags.LOGS) || ПодЗемлёй.рудное(s) || e.getOwner() == who;
    }
}

