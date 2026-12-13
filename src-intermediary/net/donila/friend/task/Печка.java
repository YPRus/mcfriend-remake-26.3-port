/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.function.Predicate;
import net.donila.friend.McFriend;
import net.donila.friend.box.Box;
import net.donila.friend.drop.Toss;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.task.ДеревянныеВещи;
import net.donila.friend.task.ЖелезныеВещи;
import net.donila.friend.task.ЗапасЖелеза;
import net.minecraft.class_1263;
import net.minecraft.class_1268;
import net.minecraft.class_1297;
import net.minecraft.class_1657;
import net.minecraft.class_1661;
import net.minecraft.class_1720;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_1935;
import net.minecraft.class_1937;
import net.minecraft.class_2246;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_2363;
import net.minecraft.class_2382;
import net.minecraft.class_243;
import net.minecraft.class_2586;
import net.minecraft.class_2609;
import net.minecraft.class_2680;
import net.minecraft.class_2769;
import net.minecraft.class_2818;
import net.minecraft.class_2826;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
import net.minecraft.class_3419;
import net.minecraft.class_4076;
import net.minecraft.class_5712;
import net.minecraft.class_6880;
import net.minecraft.class_7225;

public final class Печка {
    public static final int ДАЛЬ = 32;
    public static final int БУЛЫЖНИКА = 8;
    static final int ВХОД = 0;
    static final int ТОПЛИВО = 1;
    static final int ВЫХОД = 2;
    static final int УГОЛЬ_ГОРИТ = 1600;
    static final int ДОСКА_ГОРИТ = 300;
    private static final Map<class_2338, Сломал> СЛОМАЛ = new HashMap<class_2338, Сломал>();

    private Печка() {
    }

    static class_2609 тут(class_3218 мир, class_2338 p) {
        class_2609 печь;
        if (p == null || !мир.method_8320(p).method_27852(class_2246.field_10181)) {
            return null;
        }
        class_2586 be = мир.method_8321(p);
        return be instanceof class_2609 ? (печь = (class_2609)be) : null;
    }

    static int руды(class_2609 печь) {
        class_1799 s = печь.method_5438(0);
        return ЖелезныеВещи.сырьё(s) ? s.method_7947() : 0;
    }

    static int слитков(class_2609 печь) {
        class_1799 s = печь.method_5438(2);
        return ЖелезныеВещи.слиток(s) ? s.method_7947() : 0;
    }

    static int горит(class_3218 мир, class_2609 печь) {
        return печь.method_38244((class_7225.class_7874)мир.method_30349()).method_10568("BurnTime");
    }

    static int огня(class_3218 мир, class_2609 печь) {
        class_1799 s = печь.method_5438(1);
        return Печка.горит(мир, печь) + s.method_7947() * class_2609.method_11196().getOrDefault(s.method_7909(), 0);
    }

    static boolean свободна(class_3218 мир, class_2338 p) {
        class_2609 печь = Печка.тут(мир, p);
        if (печь == null || !печь.method_5438(0).method_7960() || !печь.method_5438(2).method_7960()) {
            return false;
        }
        for (class_2350 d : class_2350.values()) {
            if (!мир.method_8320(p.method_10093(d)).method_27852(class_2246.field_10312)) continue;
            return false;
        }
        return true;
    }

    static class_2338 свободнаяРядом(class_3218 мир, class_2338 где, class_2338 кроме) {
        class_2338 лучшая = null;
        double ближе = 1024.0;
        for (int кx = class_4076.method_18675((int)(где.method_10263() - 32)); кx <= class_4076.method_18675((int)(где.method_10263() + 32)); ++кx) {
            for (int кz = class_4076.method_18675((int)(где.method_10260() - 32)); кz <= class_4076.method_18675((int)(где.method_10260() + 32)); ++кz) {
                class_2818 кусок = мир.method_14178().method_21730(кx, кz);
                if (кусок == null) continue;
                class_2826[] части = кусок.method_12006();
                for (int ч = 0; ч < части.length; ++ч) {
                    class_2826 часть = части[ч];
                    int низЧасти = class_4076.method_18688((int)(кусок.method_32891() + ч));
                    if (часть == null || часть.method_38292() || Math.abs(низЧасти + 8 - где.method_10264()) > 24 || !часть.method_19523(s -> s.method_27852(class_2246.field_10181))) continue;
                    for (int x = 0; x < 16; ++x) {
                        for (int y = 0; y < 16; ++y) {
                            for (int z = 0; z < 16; ++z) {
                                class_2338 p;
                                double д;
                                if (!часть.method_12254(x, y, z).method_27852(class_2246.field_10181) || !((д = (p = new class_2338(class_4076.method_18688((int)кx) + x, низЧасти + y, class_4076.method_18688((int)кz) + z)).method_10262((class_2382)где)) <= ближе) || p.equals((Object)кроме) || !Печка.свободна(мир, p)) continue;
                                ближе = д;
                                лучшая = p;
                            }
                        }
                    }
                }
            }
        }
        return лучшая;
    }

    static class_2338 выбрать(BoryaEntity who, class_3218 мир, class_2338 уДома) {
        ЗапасЖелеза ж = who.запасЖелеза();
        if (ж.плавит() != null) {
            return Печка.тут(мир, ж.плавит()) != null ? ж.плавит() : null;
        }
        class_2338 своя = ж.печка();
        if (своя != null && мир.method_8477(своя)) {
            if (Печка.тут(мир, своя) == null) {
                ж.печка(null, false);
            } else if (Печка.свободна(мир, своя)) {
                return своя;
            }
        }
        return Печка.свободнаяРядом(мир, уДома, null);
    }

    static boolean вМешке(BoryaEntity who) {
        return Box.has(who.bag(), s -> s.method_31574(class_1802.field_8732));
    }

    static boolean сделать(BoryaEntity who, class_3218 мир) {
        if (!ДеревянныеВещи.вынутьКамень(who, 8)) {
            return false;
        }
        class_1799 остаток = who.stow(new class_1799((class_1935)class_1802.field_8732));
        if (!остаток.method_7960()) {
            who.method_5775(остаток);
        }
        McFriend.LOGGER.info("Боря: железо — сделал печку из {} булыжника", (Object)8);
        return true;
    }

    static boolean поставить(BoryaEntity who, class_3218 мир, class_2338 где) {
        if (!ДеревянныеВещи.можноПоставить(мир, who, где) || Toss.take(who.bag(), new class_1799((class_1935)class_1802.field_8732), 1).method_7960()) {
            return false;
        }
        if (!мир.method_8320(где).method_26215()) {
            мир.method_8651(где, false, (class_1297)who);
        }
        class_2350 к = class_2350.method_10142((double)(who.method_23317() - ((double)где.method_10263() + 0.5)), (double)0.0, (double)(who.method_23321() - ((double)где.method_10260() + 0.5)));
        class_2680 s = (class_2680)class_2246.field_10181.method_9564().method_11657((class_2769)class_2363.field_11104, (Comparable)(к.method_10166().method_10179() ? к : class_2350.field_11043));
        мир.method_8652(где, s, 3);
        мир.method_8396(null, где, s.method_26231().method_10598(), class_3419.field_15245, 1.0f, 0.8f);
        мир.method_43276((class_6880)class_5712.field_28164, где, class_5712.class_7397.method_43286((class_1297)who, (class_2680)s));
        who.method_6104(class_1268.field_5808);
        return true;
    }

    static boolean забрать(BoryaEntity who, class_3218 мир, class_2338 где) {
        class_2609 печь = Печка.тут(мир, где);
        if (печь == null || !печь.method_5442()) {
            return false;
        }
        who.method_6104(class_1268.field_5808);
        мир.method_8651(где, false, (class_1297)who);
        class_1799 остаток = who.stow(new class_1799((class_1935)class_1802.field_8732));
        if (!остаток.method_7960()) {
            who.method_5775(остаток);
        }
        return true;
    }

    static int положитьРуду(BoryaEntity who, class_2609 печь, int сколько) {
        class_1792 вид;
        class_1799 вход = печь.method_5438(0);
        if (!вход.method_7960() && !ЖелезныеВещи.сырьё(вход)) {
            return 0;
        }
        class_1263 мешок = who.bag();
        class_1792 class_17922 = вид = вход.method_7960() ? Печка.чегоБольше(мешок, ЖелезныеВещи::сырьё) : вход.method_7909();
        if (вид == null) {
            return 0;
        }
        int место = вход.method_7960() ? new class_1799((class_1935)вид).method_7914() : вход.method_7914() - вход.method_7947();
        class_1799 взял = Toss.take(мешок, new class_1799((class_1935)вид), Math.min(сколько, место));
        if (взял.method_7960()) {
            return 0;
        }
        if (вход.method_7960()) {
            печь.method_5447(0, взял);
        } else {
            вход.method_7933(взял.method_7947());
            печь.method_5431();
        }
        return взял.method_7947();
    }

    private static class_1792 чегоБольше(class_1263 мешок, Predicate<class_1799> что) {
        HashMap<class_1792, Integer> счёт = new HashMap<class_1792, Integer>();
        for (int i = 0; i < мешок.method_5439(); ++i) {
            class_1799 s = мешок.method_5438(i);
            if (s.method_7960() || !что.test(s)) continue;
            счёт.merge(s.method_7909(), s.method_7947(), Integer::sum);
        }
        return счёт.entrySet().stream().max(Map.Entry.comparingByValue()).map(Map.Entry::getKey).orElse(null);
    }

    static boolean топить(BoryaEntity who, class_3218 мир, class_2609 печь, int руды) {
        class_1792 уголь;
        int надо = руды * 200 - Печка.огня(мир, печь);
        if (надо <= 0) {
            return true;
        }
        class_1263 мешок = who.bag();
        class_1799 топка = печь.method_5438(1);
        Object object = топка.method_7960() ? Печка.чегоБольше(мешок, ЖелезныеВещи::уголь) : (уголь = ЖелезныеВещи.уголь(топка) ? топка.method_7909() : null);
        if (уголь != null) {
            надо -= Печка.доложить(who, мир, печь, уголь, (надо + 1600 - 1) / 1600) * 1600;
            топка = печь.method_5438(1);
        }
        if (надо <= 0) {
            return true;
        }
        if (топка.method_7960() || ДеревянныеВещи.доска(топка)) {
            class_1792 доска;
            int досок = (надо + 300 - 1) / 300;
            ДеревянныеВещи.вДоски(who, мир, досок);
            class_1792 class_17922 = доска = топка.method_7960() ? Печка.чегоБольше(мешок, ДеревянныеВещи::доска) : топка.method_7909();
            if (доска != null) {
                надо -= Печка.доложить(who, мир, печь, доска, досок) * 300;
            }
        }
        return надо <= 0;
    }

    private static int доложить(BoryaEntity who, class_3218 мир, class_2609 печь, class_1792 что, int сколько) {
        class_1799 топка = печь.method_5438(1);
        if (!топка.method_7960() && !топка.method_31574(что)) {
            return 0;
        }
        int место = топка.method_7960() ? new class_1799((class_1935)что).method_7914() : топка.method_7914() - топка.method_7947();
        class_1799 взял = Toss.take(who.bag(), new class_1799((class_1935)что), Math.min(сколько, место));
        if (взял.method_7960()) {
            return 0;
        }
        if (топка.method_7960()) {
            печь.method_5447(1, взял);
        } else {
            топка.method_7933(взял.method_7947());
            печь.method_5431();
        }
        who.запасЖелеза().положилТопливо(мир, что);
        McFriend.LOGGER.info("Боря: железо — положил в печку топливо: {} × {}", (Object)взял.method_7947(), (Object)что);
        return взял.method_7947();
    }

    static boolean естьЧемТопить(BoryaEntity who) {
        return ЖелезныеВещи.угляУНего(who) > 0 || ДеревянныеВещи.вМешке(who).вДосках() > 0;
    }

    static int взятьСлитки(BoryaEntity who, class_2609 печь, int сколько) {
        class_1799 выход = печь.method_5438(2);
        if (!ЖелезныеВещи.слиток(выход) || сколько <= 0) {
            return 0;
        }
        int n = Math.min(сколько, выход.method_7947());
        class_1799 остаток = who.stow(выход.method_7971(n));
        if (!остаток.method_7960()) {
            выход.method_7933(остаток.method_7947());
        }
        печь.method_5431();
        return n - остаток.method_7947();
    }

    static void убратьМоё(class_3218 мир, class_2338 где, int сколько) {
        class_2609 печь = Печка.тут(мир, где);
        if (печь == null) {
            return;
        }
        int осталось = сколько;
        class_1799 выход = печь.method_5438(2);
        if (ЖелезныеВещи.слиток(выход)) {
            int n = Math.min(осталось, выход.method_7947());
            выход.method_7934(n);
            осталось -= n;
        }
        class_1799 вход = печь.method_5438(0);
        if (осталось > 0 && ЖелезныеВещи.сырьё(вход)) {
            вход.method_7934(Math.min(осталось, вход.method_7947()));
        }
        печь.method_5431();
    }

    static class_3222 ктоУПечки(class_3218 мир, class_2338 p) {
        class_243 центр = class_243.method_24953((class_2382)p);
        class_3222 сМеню = null;
        class_3222 ближний = null;
        double ближеМеню = 64.0;
        double ближе = 36.0;
        for (class_3222 игрок : мир.method_18456()) {
            if (игрок.method_7325() || !игрок.method_5805()) continue;
            double д = игрок.method_5707(центр);
            if (игрок.field_7512 instanceof class_1720 && д <= ближеМеню) {
                ближеМеню = д;
                сМеню = игрок;
            }
            if (!(д <= ближе)) continue;
            ближе = д;
            ближний = игрок;
        }
        return сМеню != null ? сМеню : ближний;
    }

    static int отнять(class_3222 игрок, ЗапасЖелеза.Что что, class_1792 вещь, int сколько) {
        int осталось = сколько;
        class_1799 вРуке = игрок.field_7512.method_34255();
        if (Печка.подходит(вРуке, что, вещь)) {
            int n = Math.min(осталось, вРуке.method_7947());
            вРуке.method_7934(n);
            осталось -= n;
        }
        class_1661 инвентарь = игрок.method_31548();
        for (int круг = 0; круг < 2 && осталось > 0; ++круг) {
            for (int i = 0; i < инвентарь.method_5439() && осталось > 0; ++i) {
                boolean годится;
                class_1799 s = инвентарь.method_5438(i);
                boolean bl = круг == 0 ? Печка.подходит(s, что, вещь) : (годится = что != ЗапасЖелеза.Что.ТОПЛИВО && ЖелезныеВещи.железо(s));
                if (s.method_7960() || !годится) continue;
                int n = Math.min(осталось, s.method_7947());
                s.method_7934(n);
                осталось -= n;
            }
        }
        инвентарь.method_5431();
        игрок.field_7512.method_7623();
        игрок.field_7498.method_7623();
        return сколько - осталось;
    }

    private static boolean подходит(class_1799 s, ЗапасЖелеза.Что что, class_1792 вещь) {
        if (s.method_7960()) {
            return false;
        }
        return switch (что) {
            default -> throw new MatchException(null, null);
            case ЗапасЖелеза.Что.СЛИТКИ -> ЖелезныеВещи.слиток(s);
            case ЗапасЖелеза.Что.РУДА -> ЖелезныеВещи.сырьё(s);
            case ЗапасЖелеза.Что.ТОПЛИВО -> s.method_31574(вещь);
        };
    }

    public static void сломал(class_1937 level, class_1657 игрок, class_2338 где, class_2680 что) {
        class_3218 мир;
        block3: {
            block2: {
                if (!(level instanceof class_3218)) break block2;
                мир = (class_3218)level;
                if (что.method_27852(class_2246.field_10181)) break block3;
            }
            return;
        }
        long сейчас = мир.method_8510();
        СЛОМАЛ.values().removeIf(с -> сейчас - с.когда() > 200L || сейчас < с.когда());
        СЛОМАЛ.put(где.method_10062(), new Сломал(игрок.method_5667(), сейчас));
    }

    static UUID ктоСломал(class_3218 мир, class_2338 где) {
        Сломал с = СЛОМАЛ.remove(где);
        return с != null && мир.method_8510() - с.когда() <= 200L && мир.method_8510() >= с.когда() ? с.кто() : null;
    }

    private record Сломал(UUID кто, long когда) {
    }
}

