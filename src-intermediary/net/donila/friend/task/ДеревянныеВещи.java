/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.Predicate;
import net.donila.friend.box.Box;
import net.donila.friend.drop.Toss;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.МешокБори;
import net.donila.friend.home.BoryaBed;
import net.donila.friend.home.HomeMemory;
import net.donila.friend.item.КиркаХозяйки;
import net.donila.friend.skills.OpenSkills;
import net.donila.friend.task.ЖелезныеВещи;
import net.donila.friend.task.Кирка;
import net.donila.friend.task.Снаряжение;
import net.minecraft.class_1263;
import net.minecraft.class_1268;
import net.minecraft.class_1297;
import net.minecraft.class_1657;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_1829;
import net.minecraft.class_1922;
import net.minecraft.class_1935;
import net.minecraft.class_1937;
import net.minecraft.class_2246;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_2374;
import net.minecraft.class_238;
import net.minecraft.class_2382;
import net.minecraft.class_2586;
import net.minecraft.class_2595;
import net.minecraft.class_2680;
import net.minecraft.class_2818;
import net.minecraft.class_2826;
import net.minecraft.class_3218;
import net.minecraft.class_3419;
import net.minecraft.class_3489;
import net.minecraft.class_3955;
import net.minecraft.class_3956;
import net.minecraft.class_4076;
import net.minecraft.class_5712;
import net.minecraft.class_6880;
import net.minecraft.class_7225;
import net.minecraft.class_9694;
import net.minecraft.class_9695;

public final class ДеревянныеВещи {
    public static final int ВЕРСТАК_ДАЛЬ = 32;
    public static final int ПОЧТИ = 10;
    public static final int ЗАПАС = 8;
    public static final int ДОСОК_В_БРЕВНЕ = 4;
    public static final int ДОСОК_НА_ВЕРСТАК = 4;
    public static boolean добычаНаСтенде;
    public static boolean каменьНаСтенде;
    private static final boolean СТЕНД;
    public static boolean железоНаСтенде;
    public static final int НАБОР_ПАЛОК = 2;
    public static final int НАБОР_ДОСОК = 3;
    public static final double ТЫ_РЯДОМ = 16.0;

    private ДеревянныеВещи() {
    }

    public static List<Заказ> деревянные(List<Вещь> вещи) {
        return вещи.stream().map(Заказ::дерево).toList();
    }

    public static boolean добыча() {
        return добычаНаСтенде || OpenSkills.добыча();
    }

    public static boolean умеет(Вещь в) {
        return ДеревянныеВещи.умеет(в, Ступень.ДЕРЕВО);
    }

    public static boolean умеет(Вещь в, Ступень с) {
        if (с == Ступень.КАМЕНЬ && !ДеревянныеВещи.каменьКакВИгре() || с == Ступень.ЖЕЛЕЗО && !ДеревянныеВещи.железоКакВИгре()) {
            return false;
        }
        class_1799 s = new class_1799((class_1935)в.предмет(с));
        return в == Вещь.МЕЧ ? Снаряжение.умеетМечом(s) : МешокБори.поСилам(s);
    }

    public static boolean каменьКакВИгре() {
        return !СТЕНД || каменьНаСтенде;
    }

    public static boolean железоКакВИгре() {
        return !СТЕНД || железоНаСтенде;
    }

    public static Ступень лучшая(Вещь в) {
        if (ДеревянныеВещи.умеет(в, Ступень.КАМЕНЬ)) {
            return Ступень.КАМЕНЬ;
        }
        return ДеревянныеВещи.умеет(в, Ступень.ДЕРЕВО) ? Ступень.ДЕРЕВО : null;
    }

    public static boolean годна(Вещь в, class_1799 s) {
        if (!в.этоОна(s) || КиркаХозяйки.спрятана(s)) {
            return false;
        }
        return в == Вещь.МЕЧ ? Снаряжение.умеетМечом(s) : МешокБори.поСилам(s);
    }

    public static List<class_1799> мои(BoryaEntity who, Вещь в) {
        ArrayList<class_1799> мои = new ArrayList<class_1799>();
        for (class_1799 s : new class_1799[]{who.method_6047(), who.method_6079()}) {
            if (!ДеревянныеВещи.годна(в, s)) continue;
            мои.add(s);
        }
        class_1263 мешок = who.bag();
        for (int i = 0; i < мешок.method_5439(); ++i) {
            class_1799 s = мешок.method_5438(i);
            if (!ДеревянныеВещи.годна(в, s)) continue;
            мои.add(s);
        }
        return мои;
    }

    static int вес(Вещь в, class_1799 s) {
        return в == Вещь.МЕЧ ? Снаряжение.ступеньМеча(s) : МешокБори.весИнструмента(s);
    }

    public static boolean хужеДеревянной(Вещь в, List<class_1799> мои) {
        return ДеревянныеВещи.хуже(в, мои, Ступень.ДЕРЕВО);
    }

    public static boolean хуже(Вещь в, List<class_1799> мои, Ступень с) {
        class_1799 новая = new class_1799((class_1935)в.предмет(с));
        if (в == Вещь.МЕЧ) {
            int лучший = мои.stream().mapToInt(Снаряжение::ступеньМеча).max().orElse(Integer.MIN_VALUE);
            return лучший < Снаряжение.ступеньМеча(новая);
        }
        int лучшая = мои.stream().mapToInt(s -> ДеревянныеВещи.вес(в, s)).max().orElse(Integer.MIN_VALUE);
        return лучшая < ДеревянныеВещи.вес(в, новая);
    }

    public static boolean почтиСломана(class_1799 s) {
        return s.method_7963() && s.method_7936() - s.method_7919() < 10;
    }

    public static boolean нужна(BoryaEntity who, Вещь в) {
        return ДеревянныеВещи.какаяНужна(who, в) != null;
    }

    public static Ступень какаяНужна(BoryaEntity who, Вещь в) {
        Ступень лучшая = ДеревянныеВещи.лучшая(в);
        if (ЖелезныеВещи.нужнаЖелезная(who, в) && ЖелезныеВещи.цель(who, в)) {
            return Ступень.ЖЕЛЕЗО;
        }
        if (лучшая == null) {
            return null;
        }
        List<class_1799> мои = ДеревянныеВещи.мои(who, в);
        if (мои.isEmpty()) {
            return лучшая;
        }
        return ДеревянныеВещи.хуже(в, мои, лучшая) || мои.stream().allMatch(ДеревянныеВещи::почтиСломана) ? лучшая : null;
    }

    public static List<Заказ> нужны(BoryaEntity who) {
        return ДеревянныеВещи.добыча() ? ДеревянныеВещи.нужныВсегда(who) : new ArrayList<Заказ>();
    }

    public static List<Заказ> нужныВсегда(BoryaEntity who) {
        ArrayList<Заказ> список = new ArrayList<Заказ>();
        for (Вещь в : Вещь.values()) {
            Ступень с = ДеревянныеВещи.какаяНужна(who, в);
            if (с == null) continue;
            список.add(new Заказ(в, с));
        }
        return список;
    }

    public static boolean камень(class_1799 s) {
        return s.method_31573(class_3489.field_23802);
    }

    public static int камняУНего(BoryaEntity who) {
        class_1799 рука = who.method_6047();
        return Box.count(who.bag(), ДеревянныеВещи::камень) + (ДеревянныеВещи.камень(рука) ? рука.method_7947() : 0);
    }

    public static int камняВСундуках(BoryaEntity who, class_3218 мир) {
        int всего = 0;
        for (class_2338 p : ДеревянныеВещи.сундукиДома(who, мир)) {
            class_1263 ящик = Box.at((class_1937)мир, p);
            if (ящик == null) continue;
            всего += Box.count(ящик, ДеревянныеВещи::камень);
        }
        return всего;
    }

    public static int камняНа(List<Заказ> заказы) {
        return заказы.stream().mapToInt(Заказ::камня).sum();
    }

    public static List<Заказ> каменные(List<Заказ> заказы) {
        return заказы.stream().filter(з -> з.ступень() == Ступень.КАМЕНЬ).toList();
    }

    public static boolean добудетСам(BoryaEntity who, class_3218 мир, Ступень с) {
        return с != Ступень.КАМЕНЬ || Кирка.ступеньКирки() >= 1 && !who.запасДерева().камняНет(мир);
    }

    public static Заказ сейчас(BoryaEntity who, class_3218 мир, Заказ цель, int камняЕсть) {
        if (цель.ступень() == Ступень.ЖЕЛЕЗО) {
            return ЖелезныеВещи.сейчас(who, мир, цель.вещь()) ? цель : null;
        }
        if (цель.ступень() == Ступень.ДЕРЕВО || камняЕсть >= цель.камня()) {
            return цель;
        }
        if (!ДеревянныеВещи.мои(who, цель.вещь()).isEmpty() || !ДеревянныеВещи.умеет(цель.вещь(), Ступень.ДЕРЕВО)) {
            return null;
        }
        boolean средство = цель.вещь() == цель.ступень().средство;
        return средство || !ДеревянныеВещи.добудетСам(who, мир, цель.ступень()) ? Заказ.дерево(цель.вещь()) : null;
    }

    public static List<Заказ> сделаетИз(BoryaEntity who, class_3218 мир, List<Заказ> нужны, int камняЕсть) {
        ArrayList<Заказ> сделает = new ArrayList<Заказ>();
        int камня = камняЕсть;
        for (Заказ з : нужны) {
            Заказ с = ДеревянныеВещи.сейчас(who, мир, з, камня);
            if (с == null) continue;
            камня -= с.камня();
            сделает.add(с);
        }
        return сделает;
    }

    public static Заказ топорСейчас(BoryaEntity who, class_3218 мир) {
        Ступень с = ДеревянныеВещи.лучшая(Вещь.ТОПОР);
        return с == null ? null : ДеревянныеВещи.сейчас(who, мир, new Заказ(Вещь.ТОПОР, с), ДеревянныеВещи.камняУНего(who));
    }

    public static List<Заказ> ждутКамня(List<Заказ> нужны, int камняЕсть) {
        ArrayList<Заказ> ждут = new ArrayList<Заказ>();
        int камня = камняЕсть;
        for (Заказ з : нужны) {
            if (з.ступень() != Ступень.КАМЕНЬ) continue;
            if (камня >= з.камня()) {
                камня -= з.камня();
                continue;
            }
            ждут.add(з);
        }
        return ждут;
    }

    public static List<Заказ> наДерево(BoryaEntity who, class_3218 мир) {
        List<Заказ> нужны = ДеревянныеВещи.нужны(who);
        if (ДеревянныеВещи.каменные(нужны).isEmpty()) {
            return нужны;
        }
        int камня = ДеревянныеВещи.камняУНего(who) + (who.дом().дом() == null ? 0 : ДеревянныеВещи.камняВСундуках(who, мир));
        ArrayList<Заказ> всё = new ArrayList<Заказ>(ДеревянныеВещи.сделаетИз(who, мир, нужны, камня));
        for (Заказ з : ДеревянныеВещи.ждутКамня(нужны, камня)) {
            if (всё.contains(з)) continue;
            всё.add(з);
        }
        return всё;
    }

    static boolean вынутьКамень(BoryaEntity who, int сколько) {
        if (ДеревянныеВещи.камняУНего(who) < сколько) {
            return false;
        }
        class_1263 мешок = who.bag();
        int осталось = сколько;
        for (int i = 0; i < мешок.method_5439() && осталось > 0; ++i) {
            class_1799 s = мешок.method_5438(i);
            if (!ДеревянныеВещи.камень(s)) continue;
            int взял = Math.min(осталось, s.method_7947());
            s.method_7934(взял);
            осталось -= взял;
            if (!s.method_7960()) continue;
            мешок.method_5447(i, class_1799.field_8037);
        }
        мешок.method_5431();
        class_1799 рука = who.method_6047();
        if (осталось > 0 && ДеревянныеВещи.камень(рука)) {
            рука.method_7934(Math.min(осталось, рука.method_7947()));
        }
        return true;
    }

    public static boolean наборНужен() {
        return ДеревянныеВещи.добыча() && ДеревянныеВещи.каменьКакВИгре() && Кирка.ступеньКирки() >= 1;
    }

    public static boolean наборСДосками() {
        return ДеревянныеВещи.наборНужен() && Кирка.ступеньКирки() < 2;
    }

    public static boolean наборПолон(BoryaEntity who) {
        return !ДеревянныеВещи.наборНужен() || ДеревянныеВещи.верстакВМешке(who) && Box.count(who.bag(), ДеревянныеВещи::палка) >= 2 && (!ДеревянныеВещи.наборСДосками() || Box.count(who.bag(), ДеревянныеВещи::доска) >= 3);
    }

    public static int досокНаНабор(BoryaEntity who) {
        int досок;
        if (!ДеревянныеВещи.наборНужен()) {
            return 0;
        }
        int n = досок = ДеревянныеВещи.верстакВМешке(who) ? 0 : 4;
        if (Box.count(who.bag(), ДеревянныеВещи::палка) < 2) {
            досок += 2;
        }
        if (ДеревянныеВещи.наборСДосками()) {
            досок += Math.max(0, 3 - Box.count(who.bag(), ДеревянныеВещи::доска));
        }
        return досок;
    }

    public static boolean собратьНабор(BoryaEntity who, class_3218 мир) {
        if (!ДеревянныеВещи.наборНужен()) {
            return true;
        }
        if (!ДеревянныеВещи.верстакВМешке(who) && !ДеревянныеВещи.сделатьВерстак(who, мир)) {
            return false;
        }
        if (!ДеревянныеВещи.вПалки(who, мир, 2, ДеревянныеВещи.наборСДосками() ? 3 : 0)) {
            return false;
        }
        if (ДеревянныеВещи.наборСДосками()) {
            ДеревянныеВещи.вДоски(who, мир, 3);
        }
        return ДеревянныеВещи.наборПолон(who);
    }

    public static boolean бревно(class_1799 s) {
        return s.method_31573(class_3489.field_15539);
    }

    public static boolean доска(class_1799 s) {
        return s.method_31573(class_3489.field_15537);
    }

    public static boolean палка(class_1799 s) {
        return s.method_31574(class_1802.field_8600);
    }

    public static boolean дерево(class_1799 s) {
        return ДеревянныеВещи.бревно(s) || ДеревянныеВещи.доска(s) || ДеревянныеВещи.палка(s);
    }

    public static boolean своёДерево(class_1799 s) {
        return ДеревянныеВещи.дерево(s) || s.method_31574(class_1802.field_8465);
    }

    public static Дерево вЯщике(class_1263 ящик) {
        return new Дерево(Box.count(ящик, ДеревянныеВещи::бревно), Box.count(ящик, ДеревянныеВещи::доска), Box.count(ящик, ДеревянныеВещи::палка));
    }

    public static Дерево вМешке(BoryaEntity who) {
        return ДеревянныеВещи.вЯщике(who.bag());
    }

    public static int досокНа(List<Заказ> вещи, boolean верстак, int палокЕсть) {
        int досок = 0;
        int палок = 0;
        for (Заказ з : вещи) {
            досок += з.досок();
            палок += з.палок();
        }
        int палокДелать = Math.max(0, палок - палокЕсть);
        return (досок += 2 * ((палокДелать + 3) / 4)) + (верстак ? 4 : 0);
    }

    public static boolean хватит(Дерево есть, List<Заказ> вещи, boolean верстак) {
        return есть.вДосках() >= ДеревянныеВещи.досокНа(вещи, верстак, есть.палок());
    }

    public static int брёвенНеХватает(Дерево есть, List<Заказ> вещи, boolean верстак) {
        int нет = ДеревянныеВещи.досокНа(вещи, верстак, есть.палок()) - есть.вДосках();
        return нет <= 0 ? 0 : (нет + 4 - 1) / 4;
    }

    public static Дерево своё(BoryaEntity who, class_3218 мир, int неЕго) {
        Дерево мешок = ДеревянныеВещи.вМешке(who);
        Дерево есть = new Дерево(Math.max(0, мешок.брёвен() - неЕго), мешок.досок(), мешок.палок());
        return who.дом().дом() == null ? есть : есть.плюс(ДеревянныеВещи.вСундуках(who, мир));
    }

    public static boolean верстакЕсть(BoryaEntity who, class_3218 мир) {
        HomeMemory.Дом дом = who.дом().дом();
        class_2338 где = дом == null ? who.method_24515() : class_2338.method_49637((double)дом.x(), (double)дом.низ(), (double)дом.z());
        return ДеревянныеВещи.верстакРядом(мир, где) != null || ДеревянныеВещи.верстакВМешке(who);
    }

    public static int брёвенСебе(BoryaEntity who, class_3218 мир, List<Заказ> нужны, int неЕго) {
        Дерево есть = ДеревянныеВещи.своё(who, мир, неЕго);
        int нет = ДеревянныеВещи.досокНа(нужны, !ДеревянныеВещи.верстакЕсть(who, мир), есть.палок()) + ДеревянныеВещи.досокНаНабор(who) + 32 - есть.вДосках();
        return нет <= 0 ? 0 : (нет + 4 - 1) / 4;
    }

    public static List<class_2338> сундукиДома(BoryaEntity who, class_3218 мир) {
        HomeMemory.Дом дом = who.дом().дом();
        ArrayList<class_2338> сундуки = new ArrayList<class_2338>();
        if (дом == null) {
            return сундуки;
        }
        int cx = (int)Math.floor(дом.x());
        int cz = (int)Math.floor(дом.z());
        for (int кx = class_4076.method_18675((int)(cx - 24)); кx <= class_4076.method_18675((int)(cx + 24)); ++кx) {
            for (int кz = class_4076.method_18675((int)(cz - 24)); кz <= class_4076.method_18675((int)(cz + 24)); ++кz) {
                class_2818 кусок = мир.method_14178().method_21730(кx, кz);
                if (кусок == null) continue;
                for (class_2586 be : кусок.method_12214().values()) {
                    class_2338 p2 = be.method_11016();
                    if (!(be instanceof class_2595) || Math.abs(p2.method_10263() - cx) > 24 || Math.abs(p2.method_10260() - cz) > 24 || p2.method_10264() < дом.низ() - 1 || p2.method_10264() > дом.верх() + 1 || !BoryaBed.вДоме(дом, p2) || Box.trapped((class_1937)мир, p2)) continue;
                    сундуки.add(p2.method_10062());
                }
            }
        }
        сундуки.sort(Comparator.comparingDouble(p -> p.method_19770((class_2374)who.method_19538())));
        return сундуки;
    }

    public static Дерево вСундуках(BoryaEntity who, class_3218 мир) {
        Дерево всего = new Дерево(0, 0, 0);
        for (class_2338 p : ДеревянныеВещи.сундукиДома(who, мир)) {
            class_1263 ящик = Box.at((class_1937)мир, p);
            if (ящик == null) continue;
            всего = всего.плюс(ДеревянныеВещи.вЯщике(ящик));
        }
        return всего;
    }

    public static class_2338 сундукС(BoryaEntity who, class_3218 мир, Predicate<class_1799> что) {
        for (class_2338 p : ДеревянныеВещи.сундукиДома(who, мир)) {
            class_1263 ящик = Box.at((class_1937)мир, p);
            if (ящик == null || !Box.has(ящик, что)) continue;
            return p;
        }
        return null;
    }

    public static class_2338 сундукКуда(BoryaEntity who, class_3218 мир, Predicate<class_1799> что) {
        class_1263 мешок = who.bag();
        for (class_2338 p : ДеревянныеВещи.сундукиДома(who, мир)) {
            class_1263 ящик = Box.at((class_1937)мир, p);
            if (ящик == null) continue;
            for (int i = 0; i < мешок.method_5439(); ++i) {
                class_1799 s = мешок.method_5438(i);
                if (!что.test(s) || !ДеревянныеВещи.влезет(ящик, s)) continue;
                return p;
            }
        }
        return null;
    }

    private static boolean влезет(class_1263 ящик, class_1799 s) {
        for (int i = 0; i < ящик.method_5439(); ++i) {
            class_1799 там = ящик.method_5438(i);
            if ((!там.method_7960() || !ящик.method_5437(i, s)) && (!class_1799.method_31577((class_1799)там, (class_1799)s) || там.method_7947() >= там.method_7914())) continue;
            return true;
        }
        return false;
    }

    public static class_1799 готоваяВ(class_1263 ящик, Вещь в, List<class_1799> мои, Ступень нужна) {
        class_1799 лучшая = ДеревянныеВещи.готоваяВ(ящик, в, мои);
        if (нужна == null || лучшая.method_7960()) {
            return лучшая;
        }
        return ДеревянныеВещи.хуже(в, List.of(лучшая), нужна) ? class_1799.field_8037 : лучшая;
    }

    public static class_1799 готоваяВ(class_1263 ящик, Вещь в, List<class_1799> мои) {
        int лучшаяМоя = мои.stream().filter(s -> !ДеревянныеВещи.почтиСломана(s)).mapToInt(s -> ДеревянныеВещи.вес(в, s)).max().orElse(Integer.MIN_VALUE);
        class_1799 лучшая = class_1799.field_8037;
        for (int i = 0; i < ящик.method_5439(); ++i) {
            class_1799 s2 = ящик.method_5438(i);
            if (!ДеревянныеВещи.годна(в, s2) || ДеревянныеВещи.почтиСломана(s2) || ДеревянныеВещи.вес(в, s2) <= лучшаяМоя || !лучшая.method_7960() && ДеревянныеВещи.вес(в, s2) <= ДеревянныеВещи.вес(в, лучшая)) continue;
            лучшая = s2;
        }
        return лучшая;
    }

    public static class_2338 верстакРядом(class_3218 мир, class_2338 где) {
        class_2338 лучший = null;
        double ближе = 1024.0;
        int даль = 32;
        for (int кx = class_4076.method_18675((int)(где.method_10263() - даль)); кx <= class_4076.method_18675((int)(где.method_10263() + даль)); ++кx) {
            for (int кz = class_4076.method_18675((int)(где.method_10260() - даль)); кz <= class_4076.method_18675((int)(где.method_10260() + даль)); ++кz) {
                class_2818 кусок = мир.method_14178().method_21730(кx, кz);
                if (кусок == null) continue;
                class_2826[] части = кусок.method_12006();
                for (int ч = 0; ч < части.length; ++ч) {
                    class_2826 часть = части[ч];
                    int низЧасти = class_4076.method_18688((int)(кусок.method_32891() + ч));
                    if (часть == null || часть.method_38292() || Math.abs(низЧасти + 8 - где.method_10264()) > 24 || !часть.method_19523(s -> s.method_27852(class_2246.field_9980))) continue;
                    for (int x = 0; x < 16; ++x) {
                        for (int y = 0; y < 16; ++y) {
                            for (int z = 0; z < 16; ++z) {
                                class_2338 p;
                                double д;
                                if (!часть.method_12254(x, y, z).method_27852(class_2246.field_9980) || !((д = (p = new class_2338(class_4076.method_18688((int)кx) + x, низЧасти + y, class_4076.method_18688((int)кz) + z)).method_10262((class_2382)где)) <= ближе)) continue;
                                ближе = д;
                                лучший = p;
                            }
                        }
                    }
                }
            }
        }
        return лучший;
    }

    public static boolean верстакВМешке(BoryaEntity who) {
        return Box.has(who.bag(), s -> s.method_31574(class_1802.field_8465));
    }

    public static class_2338 гдеПоставить(class_3218 мир, BoryaEntity who, class_2338 около) {
        class_2338 лучшее = null;
        double лучше = Double.MAX_VALUE;
        for (int dy = -1; dy <= 1; ++dy) {
            for (int dx = -2; dx <= 2; ++dx) {
                for (int dz = -2; dz <= 2; ++dz) {
                    class_2338 p = около.method_10069(dx, dy, dz);
                    double д = Math.abs(Math.hypot(dx, dz) - 1.5) + (double)Math.abs(dy) * 0.7;
                    if (д >= лучше || !ДеревянныеВещи.можноПоставить(мир, who, p)) continue;
                    лучше = д;
                    лучшее = p.method_10062();
                }
            }
        }
        return лучшее;
    }

    public static boolean можноПоставить(class_3218 мир, BoryaEntity who, class_2338 p) {
        class_2680 там = мир.method_8320(p);
        if (!(там.method_45474() && там.method_26227().method_15769() && мир.method_8320(p.method_10074()).method_26206((class_1922)мир, p.method_10074(), class_2350.field_11036))) {
            return false;
        }
        class_238 клетка = new class_238(p);
        if (who.method_5829().method_994(клетка)) {
            return false;
        }
        for (class_1657 игрок : мир.method_18456()) {
            if (!игрок.method_5829().method_994(клетка)) continue;
            return false;
        }
        return true;
    }

    public static class_2338 гдеВстать(class_3218 мир, BoryaEntity who, class_2338 верстак) {
        class_2338 лучшее = null;
        double лучше = Double.MAX_VALUE;
        for (class_2350 сторона : class_2350.class_2353.field_11062) {
            for (int dy = -1; dy <= 1; ++dy) {
                double д;
                class_2338 p = верстак.method_10093(сторона).method_10086(dy);
                if (!мир.method_8320(p).method_26220((class_1922)мир, p).method_1110() || !мир.method_8320(p.method_10084()).method_26220((class_1922)мир, p.method_10084()).method_1110() || !мир.method_8320(p).method_26227().method_15769() || !мир.method_8320(p.method_10074()).method_26206((class_1922)мир, p.method_10074(), class_2350.field_11036) || !((д = p.method_19770((class_2374)who.method_19538())) < лучше)) continue;
                лучше = д;
                лучшее = p.method_10062();
            }
        }
        return лучшее != null ? лучшее : верстак;
    }

    public static boolean поставитьВерстак(BoryaEntity who, class_3218 мир, class_2338 где) {
        if (!ДеревянныеВещи.можноПоставить(мир, who, где) || Toss.take(who.bag(), new class_1799((class_1935)class_1802.field_8465), 1).method_7960()) {
            return false;
        }
        if (!мир.method_8320(где).method_26215()) {
            мир.method_8651(где, false, (class_1297)who);
        }
        class_2680 s = class_2246.field_9980.method_9564();
        мир.method_8652(где, s, 3);
        мир.method_8396(null, где, s.method_26231().method_10598(), class_3419.field_15245, 1.0f, 0.8f);
        мир.method_43276((class_6880)class_5712.field_28164, где, class_5712.class_7397.method_43286((class_1297)who, (class_2680)s));
        who.method_6104(class_1268.field_5808);
        return true;
    }

    public static boolean забратьВерстак(BoryaEntity who, class_3218 мир, class_2338 где) {
        if (где == null || !мир.method_8320(где).method_27852(class_2246.field_9980)) {
            return false;
        }
        who.method_6104(class_1268.field_5808);
        мир.method_8651(где, false, (class_1297)who);
        class_1799 остаток = who.stow(new class_1799((class_1935)class_1802.field_8465));
        if (!остаток.method_7960()) {
            who.method_5775(остаток);
        }
        return true;
    }

    static class_1799 доскиИз(class_3218 мир, class_1799 бревно) {
        class_9694 вход = class_9694.method_59986((int)1, (int)1, List.of(бревно.method_46651(1)));
        return мир.method_8433().method_8132(class_3956.field_17545, (class_9695)вход, (class_1937)мир).map(р -> ((class_3955)р.comp_1933()).method_8116((class_9695)вход, (class_7225.class_7874)мир.method_30349())).filter(ДеревянныеВещи::доска).orElse(class_1799.field_8037);
    }

    static int вДоски(BoryaEntity who, class_3218 мир, int надо) {
        class_1263 мешок = who.bag();
        int ушло = 0;
        for (int i = 0; i < мешок.method_5439() && Box.count(мешок, ДеревянныеВещи::доска) < надо; ++i) {
            class_1799 доски;
            class_1799 s = мешок.method_5438(i);
            while (ДеревянныеВещи.бревно(s) && Box.count(мешок, ДеревянныеВещи::доска) < надо && !(доски = ДеревянныеВещи.доскиИз(мир, s)).method_7960()) {
                s.method_7934(1);
                if (s.method_7960()) {
                    мешок.method_5447(i, class_1799.field_8037);
                }
                мешок.method_5431();
                class_1799 остаток = who.stow(доски);
                if (!остаток.method_7960()) {
                    who.method_5775(остаток);
                }
                ++ушло;
            }
        }
        return ушло;
    }

    static boolean вынуть(BoryaEntity who, Predicate<class_1799> что, int сколько) {
        class_1263 мешок = who.bag();
        if (Box.count(мешок, что) < сколько) {
            return false;
        }
        int осталось = сколько;
        for (int i = 0; i < мешок.method_5439() && осталось > 0; ++i) {
            class_1799 s = мешок.method_5438(i);
            if (!что.test(s)) continue;
            int взял = Math.min(осталось, s.method_7947());
            s.method_7934(взял);
            осталось -= взял;
            if (!s.method_7960()) continue;
            мешок.method_5447(i, class_1799.field_8037);
        }
        мешок.method_5431();
        return true;
    }

    static boolean вПалки(BoryaEntity who, class_3218 мир, int надо, int досокОставить) {
        while (Box.count(who.bag(), ДеревянныеВещи::палка) < надо) {
            ДеревянныеВещи.вДоски(who, мир, досокОставить + 2);
            if (!ДеревянныеВещи.вынуть(who, ДеревянныеВещи::доска, 2)) {
                return false;
            }
            class_1799 остаток = who.stow(new class_1799((class_1935)class_1802.field_8600, 4));
            if (остаток.method_7960()) continue;
            who.method_5775(остаток);
        }
        return true;
    }

    public static class_1799 сделать(BoryaEntity who, class_3218 мир, Заказ з) {
        Вещь в = з.вещь();
        if (!ДеревянныеВещи.хватит(ДеревянныеВещи.вМешке(who), List.of(з), false) || ДеревянныеВещи.камняУНего(who) < з.камня()) {
            return class_1799.field_8037;
        }
        if (!ДеревянныеВещи.вПалки(who, мир, з.палок(), з.досок())) {
            return class_1799.field_8037;
        }
        if (з.ступень() == Ступень.ЖЕЛЕЗО) {
            if (ЖелезныеВещи.слитковУНего(who) < з.железа() || !ДеревянныеВещи.вынуть(who, ДеревянныеВещи::палка, з.палок())) {
                return class_1799.field_8037;
            }
            if (!ЖелезныеВещи.вынутьСлитки(who, з.железа())) {
                who.stow(new class_1799((class_1935)class_1802.field_8600, з.палок()));
                return class_1799.field_8037;
            }
            return new class_1799((class_1935)в.железная);
        }
        if (з.ступень() == Ступень.КАМЕНЬ) {
            if (!ДеревянныеВещи.вынуть(who, ДеревянныеВещи::палка, з.палок())) {
                return class_1799.field_8037;
            }
            if (!ДеревянныеВещи.вынутьКамень(who, з.камня())) {
                who.stow(new class_1799((class_1935)class_1802.field_8600, з.палок()));
                return class_1799.field_8037;
            }
            return new class_1799((class_1935)в.каменная);
        }
        ДеревянныеВещи.вДоски(who, мир, в.досок);
        if (!ДеревянныеВещи.вынуть(who, ДеревянныеВещи::палка, в.палок)) {
            return class_1799.field_8037;
        }
        if (!ДеревянныеВещи.вынуть(who, ДеревянныеВещи::доска, в.досок)) {
            who.stow(new class_1799((class_1935)class_1802.field_8600, в.палок));
            return class_1799.field_8037;
        }
        return new class_1799((class_1935)в.деревянная);
    }

    public static boolean сделатьВерстак(BoryaEntity who, class_3218 мир) {
        ДеревянныеВещи.вДоски(who, мир, 4);
        if (!ДеревянныеВещи.вынуть(who, ДеревянныеВещи::доска, 4)) {
            return false;
        }
        class_1799 остаток = who.stow(new class_1799((class_1935)class_1802.field_8465));
        if (!остаток.method_7960()) {
            who.method_5775(остаток);
        }
        return true;
    }

    public static int брёвенВМешке(BoryaEntity who) {
        return Box.count(who.bag(), ДеревянныеВещи::бревно);
    }

    public static class_1657 тыРядом(BoryaEntity who) {
        class_1657 ты = who.method_37908().method_18460((class_1297)who, 16.0);
        return ты != null && !ты.method_7325() && ты.method_5805() ? ты : null;
    }

    static {
        СТЕНД = System.getProperty("fabric-api.gametest") != null;
    }

    public static enum Ступень {
        ДЕРЕВО(null),
        КАМЕНЬ(Вещь.КИРКА),
        ЖЕЛЕЗО(Вещь.КИРКА);

        public final Вещь средство;

        private Ступень(Вещь средство) {
            this.средство = средство;
        }
    }

    public static enum Вещь {
        МЕЧ(class_1802.field_8091, class_1802.field_8528, class_1802.field_8371, 31, 2, 1, "деревянный меч", "каменный меч", "железный меч", "делает меч"),
        КИРКА(class_1802.field_8647, class_1802.field_8387, class_1802.field_8403, 27, 3, 2, "деревянная кирка", "каменная кирка", "железная кирка", "делает кирку"),
        ТОПОР(class_1802.field_8406, class_1802.field_8062, class_1802.field_8475, 28, 3, 2, "деревянный топор", "каменный топор", "железный топор", "делает топор"),
        ЛОПАТА(class_1802.field_8876, class_1802.field_8776, class_1802.field_8699, 29, 1, 2, "деревянная лопата", "каменная лопата", "железная лопата", "делает лопату"),
        МОТЫГА(class_1802.field_8167, class_1802.field_8431, class_1802.field_8609, 30, 2, 2, "деревянная мотыга", "каменная мотыга", "железная мотыга", "делает мотыгу");

        public final class_1792 деревянная;
        public final class_1792 каменная;
        public final class_1792 железная;
        public final int ячейка;
        public final int досок;
        public final int палок;
        public final String имя;
        public final String имяКаменной;
        public final String имяЖелезной;
        public final String дело;

        private Вещь(class_1792 деревянная, class_1792 каменная, class_1792 железная, int ячейка, int досок, int палок, String имя, String имяКаменной, String имяЖелезной, String дело) {
            this.деревянная = деревянная;
            this.каменная = каменная;
            this.железная = железная;
            this.имяЖелезной = имяЖелезной;
            this.ячейка = ячейка;
            this.досок = досок;
            this.палок = палок;
            this.имя = имя;
            this.имяКаменной = имяКаменной;
            this.дело = дело;
        }

        public class_1792 предмет(Ступень с) {
            return с == Ступень.ЖЕЛЕЗО ? this.железная : (с == Ступень.КАМЕНЬ ? this.каменная : this.деревянная);
        }

        public String имя(Ступень с) {
            return с == Ступень.ЖЕЛЕЗО ? this.имяЖелезной : (с == Ступень.КАМЕНЬ ? this.имяКаменной : this.имя);
        }

        public int камня() {
            return this.досок;
        }

        public boolean этоОна(class_1799 s) {
            if (s.method_7960()) {
                return false;
            }
            return switch (this.ordinal()) {
                default -> throw new MatchException(null, null);
                case 0 -> s.method_7909() instanceof class_1829;
                case 1 -> s.method_31573(class_3489.field_42614);
                case 2 -> s.method_31573(class_3489.field_42612);
                case 3 -> s.method_31573(class_3489.field_42615);
                case 4 -> s.method_31573(class_3489.field_42613);
            };
        }

        public int бит() {
            return 1 << this.ordinal();
        }

        public static Вещь из(class_1799 s) {
            for (Вещь в : Вещь.values()) {
                if (!s.method_31574(в.деревянная) && !s.method_31574(в.каменная)) continue;
                return в;
            }
            return null;
        }
    }

    public record Заказ(Вещь вещь, Ступень ступень) implements Изделие
    {
        public static Заказ дерево(Вещь в) {
            return new Заказ(в, Ступень.ДЕРЕВО);
        }

        @Override
        public class_1792 предмет() {
            return this.вещь.предмет(this.ступень);
        }

        @Override
        public String имя() {
            return this.вещь.имя(this.ступень);
        }

        @Override
        public String дело() {
            return this.вещь.дело;
        }

        @Override
        public int железа() {
            return this.ступень == Ступень.ЖЕЛЕЗО ? this.вещь.досок : 0;
        }

        @Override
        public int досокСверх() {
            return 0;
        }

        public int досок() {
            return this.ступень == Ступень.ДЕРЕВО ? this.вещь.досок : 0;
        }

        public int палок() {
            return this.вещь.палок;
        }

        public int камня() {
            return this.ступень == Ступень.КАМЕНЬ ? this.вещь.камня() : 0;
        }

        public int бит() {
            return 1 << this.вещь.ordinal() + this.ступень.ordinal() * Вещь.values().length;
        }

        @Override
        public String toString() {
            return this.имя();
        }
    }

    public record Дерево(int брёвен, int досок, int палок) {
        public int вДосках() {
            return this.брёвен * 4 + this.досок;
        }

        Дерево плюс(Дерево д) {
            return new Дерево(this.брёвен + д.брёвен, this.досок + д.досок, this.палок + д.палок);
        }
    }

    public static interface Изделие {
        public class_1792 предмет();

        public String имя();

        public String дело();

        public Ступень ступень();

        public int железа();

        public int досокСверх();
    }
}

