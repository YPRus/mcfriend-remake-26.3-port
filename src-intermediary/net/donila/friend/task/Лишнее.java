/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.donila.friend.box.Box;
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
import net.minecraft.class_1263;
import net.minecraft.class_1309;
import net.minecraft.class_1542;
import net.minecraft.class_1738;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_1937;
import net.minecraft.class_2281;
import net.minecraft.class_2338;
import net.minecraft.class_2382;
import net.minecraft.class_243;
import net.minecraft.class_3218;
import net.minecraft.class_3489;
import net.minecraft.class_3532;
import net.minecraft.class_9334;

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
        class_1263 мешок = who.bag();
        int[] своё = new int[27];
        ArrayList<Integer> еда = new ArrayList<Integer>();
        for (int i = 0; i < 27; ++i) {
            class_1799 s = мешок.method_5438(i);
            if (s.method_7960()) continue;
            if (Лишнее.твоёИлиНужное(who, s)) {
                своё[i] = s.method_7947();
                continue;
            }
            if (!Поесть.можноСамому(s)) continue;
            еда.add(i);
        }
        еда.sort((a, b) -> Double.compare(Food.restores(мешок.method_5438(a.intValue())), Food.restores(мешок.method_5438(b.intValue()))));
        double набрано = 0.0;
        Iterator iterator = еда.iterator();
        while (iterator.hasNext()) {
            int надо;
            int i = (Integer)iterator.next();
            if (набрано >= 10.0) break;
            class_1799 s = мешок.method_5438(i);
            double даёт = Math.max(0.1, Food.restores(s));
            своё[i] = надо = Math.min(s.method_7947(), (int)Math.ceil((10.0 - набрано) / даёт));
            набрано += (double)надо * даёт;
        }
        return своё;
    }

    static boolean твоёИлиНужное(BoryaEntity who, class_1799 s) {
        if (s.method_31573(class_3489.field_16444)) {
            return true;
        }
        if (who.дрова() != null && s.method_31573(class_3489.field_15539)) {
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
            if (who.bag().method_5438(i).method_7947() <= своё[i]) continue;
            ++n;
        }
        return n;
    }

    public static boolean забит(BoryaEntity who) {
        for (int i = 0; i < 27; ++i) {
            if (!who.bag().method_5438(i).method_7960()) continue;
            return false;
        }
        return true;
    }

    static int ступень(class_1799 s) {
        if (s.method_57826(class_9334.field_50075) || Ценности.метка(s) != null || s.method_31573(class_3489.field_16444)) {
            return -1;
        }
        if (s.method_31574(class_1802.field_8110) || s.method_31574(class_1802.field_8858) || s.method_31574(class_1802.field_8200) || s.method_31574(class_1802.field_8145) || s.method_31573(class_3489.field_15528) || s.method_31574(class_1802.field_8600) || s.method_31573(class_3489.field_44591) || s.method_31574(class_1802.field_8317) || МешокБори.блок(s) || s.method_31574(class_1802.field_29025) || s.method_31574(class_1802.field_20407) || s.method_31574(class_1802.field_20401) || s.method_31574(class_1802.field_20394) || s.method_31574(class_1802.field_27021) || s.method_31574(class_1802.field_8328) || s.method_31574(class_1802.field_8689) || s.method_31574(class_1802.field_8602) || s.method_31574(class_1802.field_8471) || s.method_31574(class_1802.field_8696) || s.method_31574(class_1802.field_20391)) {
            return 0;
        }
        if (s.method_31574(class_1802.field_8745) || s.method_31574(class_1802.field_8153) || s.method_31573(class_3489.field_15544)) {
            return 1;
        }
        if (s.method_7909() instanceof class_1738 || МешокБори.своя(s) >= 0 || s.method_31573(class_3489.field_42615)) {
            return 2;
        }
        return 3;
    }

    public static class_1799 выкинуть(BoryaEntity who) {
        class_1263 мешок = who.bag();
        int[] своё = Лишнее.своё(who);
        int лучшее = -1;
        int ступеньЛучшего = Integer.MAX_VALUE;
        for (int i = 0; i < 27; ++i) {
            int с;
            class_1799 s = мешок.method_5438(i);
            if (s.method_7960() || своё[i] > 0 || (с = Лишнее.ступень(s)) == -1 || с >= ступеньЛучшего && (с != ступеньЛучшего || s.method_7947() >= мешок.method_5438(лучшее).method_7947())) continue;
            лучшее = i;
            ступеньЛучшего = с;
        }
        if (лучшее < 0) {
            return class_1799.field_8037;
        }
        class_1799 что = мешок.method_5438(лучшее).method_7972();
        мешок.method_5447(лучшее, class_1799.field_8037);
        мешок.method_5431();
        class_243 взгляд = who.method_5720();
        class_243 вбок = new class_243(-взгляд.field_1350, 0.0, взгляд.field_1352);
        class_243 куда = вбок.method_1027() < 1.0E-4 ? who.method_19538().method_1031(1.3, 0.0, 0.0) : who.method_19538().method_1019(вбок.method_1029().method_1021(1.3));
        Toss.подНоги((class_1309)who, что, куда);
        return что;
    }

    public static class_2338 сундук(BoryaEntity who, class_3218 мир, double даль) {
        HomeMemory.Дом дом = who.дом().дом();
        if (дом == null || Math.hypot(who.method_23317() - дом.x(), who.method_23321() - дом.z()) > даль + 24.0) {
            return null;
        }
        List<class_1799> лишнее = Лишнее.лишнее(who);
        if (лишнее.isEmpty()) {
            return null;
        }
        int cx = class_3532.method_15357((double)дом.x());
        int cz = class_3532.method_15357((double)дом.z());
        class_2338 лучший = null;
        double ближе = даль * даль;
        for (class_2338 p : class_2338.method_10094((int)(cx - 24), (int)(дом.низ() - 1), (int)(cz - 24), (int)(cx + 24), (int)(дом.верх() + 1), (int)(cz + 24))) {
            class_1263 ящик;
            double d;
            if (!мир.method_8477(p) || !(мир.method_8320(p).method_26204() instanceof class_2281) || Box.trapped((class_1937)мир, p) || !BoryaBed.вДоме(дом, p) || (d = who.method_5707(class_243.method_24953((class_2382)p))) > ближе || (ящик = Box.at((class_1937)мир, p)) == null || !Лишнее.местоЕсть(ящик, лишнее)) continue;
            лучший = p.method_10062();
            ближе = d;
        }
        return лучший;
    }

    static List<class_1799> лишнее(BoryaEntity who) {
        class_1263 мешок = who.bag();
        int[] своё = Лишнее.своё(who);
        ArrayList<class_1799> всё = new ArrayList<class_1799>();
        for (int i = 0; i < 27; ++i) {
            class_1799 s = мешок.method_5438(i);
            if (s.method_7947() <= своё[i]) continue;
            всё.add(s.method_46651(s.method_7947() - своё[i]));
        }
        return всё;
    }

    static boolean местоЕсть(class_1263 ящик, List<class_1799> что) {
        for (int i = 0; i < ящик.method_5439(); ++i) {
            class_1799 там = ящик.method_5438(i);
            for (class_1799 s : что) {
                if (!(там.method_7960() ? ящик.method_5437(i, s) : class_1799.method_31577((class_1799)там, (class_1799)s) && там.method_7947() < там.method_7914() && ящик.method_5437(i, s))) continue;
                return true;
            }
        }
        return false;
    }

    public static int положить(BoryaEntity who, class_1263 ящик) {
        class_1263 мешок = who.bag();
        int[] своё = Лишнее.своё(who);
        int положил = 0;
        for (int i = 0; i < 27; ++i) {
            class_1799 часть;
            int легло;
            class_1799 s = мешок.method_5438(i);
            int лишнего = s.method_7947() - своё[i];
            if (лишнего <= 0 || (легло = лишнего - Лишнее.вЯщик(ящик, часть = s.method_46651(лишнего)).method_7947()) <= 0) continue;
            s.method_7934(легло);
            положил += легло;
            if (!s.method_7960()) continue;
            мешок.method_5447(i, class_1799.field_8037);
        }
        мешок.method_5431();
        ящик.method_5431();
        return положил;
    }

    static class_1799 вЯщик(class_1263 ящик, class_1799 s) {
        int i;
        for (i = 0; i < ящик.method_5439() && !s.method_7960(); ++i) {
            class_1799 там = ящик.method_5438(i);
            if (там.method_7960() || !class_1799.method_31577((class_1799)там, (class_1799)s) || там.method_7947() >= там.method_7914() || !ящик.method_5437(i, s)) continue;
            int n = Math.min(там.method_7914() - там.method_7947(), s.method_7947());
            там.method_7933(n);
            s.method_7934(n);
        }
        for (i = 0; i < ящик.method_5439() && !s.method_7960(); ++i) {
            if (!ящик.method_5438(i).method_7960() || !ящик.method_5437(i, s)) continue;
            int n = Math.min(s.method_7947(), Math.min(s.method_7914(), ящик.method_5444()));
            ящик.method_5447(i, s.method_46651(n));
            s.method_7934(n);
        }
        return s;
    }

    static boolean цел(class_3218 мир, class_2338 p) {
        return p != null && мир.method_8477(p) && мир.method_8320(p).method_26204() instanceof class_2281;
    }

    static boolean нужнаДелу(BoryaEntity who, class_1542 e) {
        class_1799 s = e.method_6983();
        return s.method_57826(class_9334.field_50075) || s.method_31573(class_3489.field_15539) || ПодЗемлёй.рудное(s) || e.method_24921() == who;
    }
}

