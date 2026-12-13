/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.entity;

import java.util.Set;
import net.donila.friend.McFriend;
import net.donila.friend.item.КиркаХозяйки;
import net.donila.friend.item.Чары;
import net.donila.friend.skills.OpenSkills;
import net.donila.friend.task.Кирка;
import net.donila.friend.task.Снаряжение;
import net.donila.friend.wood.Axes;
import net.minecraft.class_1277;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_1831;
import net.minecraft.class_1834;
import net.minecraft.class_1887;
import net.minecraft.class_1893;
import net.minecraft.class_2246;
import net.minecraft.class_2680;
import net.minecraft.class_2960;
import net.minecraft.class_3489;
import net.minecraft.class_5321;

public final class МешокБори
extends class_1277 {
    public static final int ОБЫЧНЫХ = 27;
    public static final int КИРКА = 27;
    public static final int ТОПОР = 28;
    public static final int ЛОПАТА = 29;
    public static final int МОТЫГА = 30;
    public static final int МЕЧ = 31;
    public static final int ЛУК = 32;
    public static final int СТРЕЛЫ = 33;
    public static final int ЩИТ = 34;
    public static final int БЛОКИ_1 = 35;
    public static final int БЛОКИ_2 = 36;
    public static final int ЗАПАС_КИРКА = 37;
    public static final int ЗАПАС_ТОПОР = 38;
    public static final int ЗАПАС_ЛОПАТА = 39;
    public static final int ЗАПАС_МОТЫГА = 40;
    public static final int ЗАПАС_МЕЧ = 41;
    public static final int ЗАПАС_ЛУК = 42;
    public static final int ЗАПАС_ЩИТ = 43;
    public static final int ВСЕГО = 44;
    public static final int[] В_ОКНЕ = new int[]{27, 28, 29, 30, 31, 32, 33, 34};
    public static final int[] БЛОКИ = new int[]{35, 36};
    private static final int[] ОДНОЙ_ВЕЩИ = new int[]{27, 28, 29, 30, 31, 32, 34};
    public static final int[] ЗАПАСНЫЕ = new int[]{37, 38, 39, 40, 41, 42, 43};
    private static final int[] ОБЫЧНЫЕ = new int[27];

    public static int запасная(int ячейка) {
        for (int к = 0; к < ОДНОЙ_ВЕЩИ.length; ++к) {
            if (ОДНОЙ_ВЕЩИ[к] != ячейка) continue;
            return ЗАПАСНЫЕ[к];
        }
        return -1;
    }

    public static int главная(int место) {
        for (int к = 0; к < ЗАПАСНЫЕ.length; ++к) {
            if (ЗАПАСНЫЕ[к] != место) continue;
            return ОДНОЙ_ВЕЩИ[к];
        }
        return -1;
    }

    public МешокБори() {
        super(44);
    }

    public static class_2960 контур(int место) {
        if (МешокБори.главная(место) >= 0) {
            return МешокБори.контур(МешокБори.главная(место));
        }
        return switch (место) {
            case 27 -> class_2960.method_60656((String)"item/empty_slot_pickaxe");
            case 28 -> class_2960.method_60656((String)"item/empty_slot_axe");
            case 29 -> class_2960.method_60656((String)"item/empty_slot_shovel");
            case 30 -> class_2960.method_60656((String)"item/empty_slot_hoe");
            case 31 -> class_2960.method_60656((String)"item/empty_slot_sword");
            case 32 -> McFriend.id("item/empty_slot_bow");
            case 33 -> McFriend.id("item/empty_slot_arrows");
            case 34 -> class_2960.method_60656((String)"item/empty_armor_slot_shield");
            case 35, 36 -> McFriend.id("item/empty_slot_blocks");
            default -> null;
        };
    }

    public static int своя(class_1799 s) {
        if (s.method_7960()) {
            return -1;
        }
        if (s.method_31573(class_3489.field_42614)) {
            return 27;
        }
        if (s.method_31573(class_3489.field_42612)) {
            return 28;
        }
        if (s.method_31573(class_3489.field_42615)) {
            return МешокБори.лопатаНеПоСилам(s) ? -1 : 29;
        }
        if (s.method_31573(class_3489.field_42613)) {
            return 30;
        }
        if (s.method_31573(class_3489.field_42611)) {
            return 31;
        }
        if (s.method_31574(class_1802.field_8102)) {
            return 32;
        }
        if (s.method_31573(class_3489.field_18317)) {
            return 33;
        }
        if (s.method_31574(class_1802.field_8255)) {
            return 34;
        }
        return МешокБори.блок(s) ? 35 : -1;
    }

    public static boolean блок(class_1799 s) {
        return s.method_31574(class_1802.field_20412) || s.method_31574(class_1802.field_8831);
    }

    public static boolean лопатаНеПоСилам(class_1799 s) {
        return s.method_31573(class_3489.field_42615) && !МешокБори.поСилам(s);
    }

    public static boolean поСилам(class_1799 s) {
        if (s.method_31573(class_3489.field_42612) || s.method_31573(class_3489.field_42615) || s.method_31573(class_3489.field_42613)) {
            return МешокБори.ступень(s) <= OpenSkills.инструменты();
        }
        if (s.method_31573(class_3489.field_42614)) {
            return МешокБори.ступень(s) <= Кирка.ступеньКирки();
        }
        return true;
    }

    public static int весИнструмента(class_1799 s) {
        if (s.method_31573(class_3489.field_42615)) {
            int с = МешокБори.ступень(s);
            return (с > 0 && с <= OpenSkills.инструменты() ? 10000 : 1000) + МешокБори.ранг(s, 29);
        }
        int ячейка = МешокБори.своя(s);
        return ячейка == 27 || ячейка == 28 || ячейка == 30 ? МешокБори.вес(ячейка, s) : 0;
    }

    private static int[] места(int своя) {
        int[] nArray;
        if (своя == 35) {
            return БЛОКИ;
        }
        int запас = МешокБори.запасная(своя);
        if (запас >= 0) {
            int[] nArray2 = new int[2];
            nArray2[0] = своя;
            nArray = nArray2;
            nArray2[1] = запас;
        } else {
            int[] nArray3 = new int[1];
            nArray = nArray3;
            nArray3[0] = своя;
        }
        return nArray;
    }

    public static boolean годится(int место, class_1799 s) {
        if (место < 27 || s.method_7960()) {
            return true;
        }
        int чья = МешокБори.своя(s);
        if (место == 35 || место == 36) {
            return чья == 35;
        }
        int род = МешокБори.главная(место);
        return чья == (род >= 0 ? род : место);
    }

    public boolean method_5437(int место, class_1799 s) {
        return МешокБори.годится(место, s);
    }

    public void method_5447(int место, class_1799 s) {
        if (место < 0 || место >= 44 || МешокБори.годится(место, s)) {
            super.method_5447(место, s);
            return;
        }
        this.method_54454().set(место, (Object)class_1799.field_8037);
        class_1799 некуда = this.разложить(s);
        if (!некуда.method_7960()) {
            this.method_54454().set(место, (Object)некуда);
        }
        this.method_5431();
    }

    public class_1799 method_5491(class_1799 stack) {
        if (stack.method_7960()) {
            return class_1799.field_8037;
        }
        class_1799 остаток = this.разложить(stack.method_7972());
        this.method_5431();
        return остаток;
    }

    public boolean method_27070(class_1799 s) {
        for (int i = 0; i < 44; ++i) {
            class_1799 там = this.method_5438(i);
            if (!(там.method_7960() ? МешокБори.годится(i, s) : class_1799.method_31577((class_1799)там, (class_1799)s) && там.method_7947() < там.method_7914())) continue;
            return true;
        }
        return false;
    }

    private class_1799 разложить(class_1799 s) {
        int чья = МешокБори.своя(s);
        if (чья >= 0) {
            s = this.в(МешокБори.места(чья), s);
        }
        return s.method_7960() ? class_1799.field_8037 : this.в(ОБЫЧНЫЕ, s);
    }

    private class_1799 в(int[] места, class_1799 s) {
        for (int i : места) {
            int влезет;
            if (s.method_7960()) {
                return class_1799.field_8037;
            }
            class_1799 там = (class_1799)this.method_54454().get(i);
            if (там.method_7960() || !class_1799.method_31577((class_1799)там, (class_1799)s) || (влезет = Math.min(там.method_7914(), this.method_5444()) - там.method_7947()) <= 0) continue;
            int n = Math.min(влезет, s.method_7947());
            там.method_7933(n);
            s.method_7934(n);
        }
        for (int i : места) {
            if (s.method_7960()) {
                return class_1799.field_8037;
            }
            if (!((class_1799)this.method_54454().get(i)).method_7960()) continue;
            int max = Math.min(s.method_7914(), this.method_5444());
            if (s.method_7947() <= max) {
                this.method_54454().set(i, (Object)s);
                return class_1799.field_8037;
            }
            this.method_54454().set(i, (Object)s.method_7971(max));
        }
        return s.method_7960() ? class_1799.field_8037 : s;
    }

    public boolean прибрать() {
        return this.прибрать(Set.of());
    }

    public boolean прибрать(Set<Integer> вРуках) {
        int i;
        boolean было = false;
        for (i = 27; i < 44; ++i) {
            class_1799 s = (class_1799)this.method_54454().get(i);
            if (s.method_7960() || МешокБори.годится(i, s)) continue;
            this.method_54454().set(i, (Object)class_1799.field_8037);
            class_1799 некуда = this.в(ОБЫЧНЫЕ, s);
            if (!некуда.method_7960()) {
                this.method_54454().set(i, (Object)некуда);
            }
            было = true;
        }
        for (int к = 0; к < ОДНОЙ_ВЕЩИ.length; ++к) {
            int ячейка = ОДНОЙ_ВЕЩИ[к];
            int запас = ЗАПАСНЫЕ[к];
            if (вРуках.contains(ячейка)) {
                class_1799 там = (class_1799)this.method_54454().get(ячейка);
                if (!там.method_7960()) {
                    class_1799 некуда;
                    this.method_54454().set(ячейка, (Object)class_1799.field_8037);
                    class_1799 class_17992 = некуда = ((class_1799)this.method_54454().get(запас)).method_7960() ? this.в(new int[]{запас}, там) : там;
                    if (!некуда.method_7960()) {
                        некуда = this.в(ОБЫЧНЫЕ, некуда);
                    }
                    if (некуда.method_7960()) {
                        было = true;
                    } else {
                        this.method_54454().set(ячейка, (Object)некуда);
                    }
                }
                было |= this.лучшееВ(запас, ячейка, ОБЫЧНЫЕ);
                continue;
            }
            было |= this.лучшееВ(ячейка, ячейка, new int[]{запас});
            было |= this.лучшееВ(ячейка, ячейка, ОБЫЧНЫЕ);
            было |= this.лучшееВ(запас, ячейка, ОБЫЧНЫЕ);
        }
        for (i = 0; i < 27; ++i) {
            class_1799 s = (class_1799)this.method_54454().get(i);
            if (МешокБори.своя(s) != 33) continue;
            int было_ = s.method_7947();
            class_1799 ост = this.в(new int[]{33}, s);
            this.method_54454().set(i, (Object)ост);
            было |= ост.method_7947() != было_ || ост.method_7960();
        }
        if (было |= this.добратьБлоки()) {
            this.method_5431();
        }
        return было;
    }

    private boolean лучшееВ(int куда, int род, int[] откуда) {
        int лучшее = -1;
        int лучшийВес = МешокБори.вес(род, (class_1799)this.method_54454().get(куда));
        for (int i : откуда) {
            int в;
            class_1799 s;
            if (i == куда || МешокБори.своя(s = (class_1799)this.method_54454().get(i)) != род || (в = МешокБори.вес(род, s)) <= лучшийВес) continue;
            лучшее = i;
            лучшийВес = в;
        }
        if (лучшее < 0) {
            return false;
        }
        class_1799 было = (class_1799)this.method_54454().get(куда);
        this.method_54454().set(куда, (Object)((class_1799)this.method_54454().get(лучшее)));
        this.method_54454().set(лучшее, (Object)было);
        return true;
    }

    public boolean дополнитьБлоки() {
        if (!((class_1799)this.method_54454().get(35)).method_7960() || !((class_1799)this.method_54454().get(36)).method_7960()) {
            return false;
        }
        boolean переложил = false;
        for (int i = 0; i < 27; ++i) {
            class_1799 s = (class_1799)this.method_54454().get(i);
            if (!МешокБори.блок(s)) continue;
            int было = s.method_7947();
            class_1799 ост = this.в(БЛОКИ, s);
            this.method_54454().set(i, (Object)ост);
            переложил |= ост.method_7960() || ост.method_7947() != было;
        }
        if (переложил) {
            this.method_5431();
        }
        return переложил;
    }

    public boolean добратьБлоки() {
        boolean переложил = false;
        for (class_1792 что : new class_1792[]{class_1802.field_8831, class_1802.field_20412}) {
            block1: for (int я : БЛОКИ) {
                if (!((class_1799)this.method_54454().get(я)).method_7960()) continue;
                for (int i = 0; i < 27; ++i) {
                    class_1799 s = (class_1799)this.method_54454().get(i);
                    if (!s.method_31574(что)) continue;
                    this.method_54454().set(я, (Object)s);
                    this.method_54454().set(i, (Object)class_1799.field_8037);
                    переложил = true;
                    continue block1;
                }
            }
        }
        for (int я : БЛОКИ) {
            class_1799 там = (class_1799)this.method_54454().get(я);
            if (!МешокБори.блок(там)) continue;
            for (int i = 0; i < 27 && там.method_7947() < там.method_7914(); ++i) {
                class_1799 s = (class_1799)this.method_54454().get(i);
                if (s.method_7960() || !class_1799.method_31577((class_1799)там, (class_1799)s)) continue;
                int n = Math.min(там.method_7914() - там.method_7947(), s.method_7947());
                там.method_7933(n);
                s.method_7934(n);
                if (s.method_7960()) {
                    this.method_54454().set(i, (Object)class_1799.field_8037);
                }
                переложил = true;
            }
        }
        if (переложил) {
            this.method_5431();
        }
        return переложил;
    }

    public int блоковВЯчейке() {
        int n = 0;
        for (int я : БЛОКИ) {
            class_1799 s = (class_1799)this.method_54454().get(я);
            if (!МешокБори.блок(s)) continue;
            n += s.method_7947();
        }
        return n;
    }

    public int блоковВМешке() {
        int n = 0;
        for (int i = 0; i < 27; ++i) {
            class_1799 s = (class_1799)this.method_54454().get(i);
            if (!МешокБори.блок(s)) continue;
            n += s.method_7947();
        }
        return n;
    }

    static int вес(int ячейка, class_1799 s) {
        boolean умеет;
        if (s.method_7960() || МешокБори.своя(s) != ячейка) {
            return 0;
        }
        if (ячейка == 31) {
            int с = Снаряжение.ступеньМеча(s);
            boolean умеет2 = с > 0 && (Снаряжение.умеетНаСтенде >= с || OpenSkills.открыт("fight", "м" + с));
            return (умеет2 ? 1000 : 100) + Math.round(Снаряжение.силаМеча(s) * 10.0f);
        }
        if (ячейка == 32) {
            return 100 + Чары.уровень(s, (class_5321<class_1887>)class_1893.field_9103);
        }
        if (ячейка == 34) {
            return 100 + Math.max(0, s.method_7936() - s.method_7919()) / 1000;
        }
        int с = МешокБори.ступень(s);
        if (ячейка == 27) {
            if (Кирка.какВИгре()) {
                if (!МешокБори.поСилам(s)) {
                    return 10 + с;
                }
                if (КиркаХозяйки.она(s)) {
                    return 100000;
                }
            }
            return с < 3 ? 100 + с : 1000 + МешокБори.быстрота(s, class_2246.field_10340.method_9564());
        }
        boolean bl = умеет = с > 0 && с <= OpenSkills.инструменты();
        if (ячейка == 28) {
            return (умеет ? 10000 : 1000) + Axes.ранг(s);
        }
        if (ячейка == 29 || ячейка == 30) {
            return (умеет ? 10000 : 1000) + МешокБори.ранг(s, ячейка);
        }
        return (умеет ? 100 : 10) + с;
    }

    static int ранг(class_1799 s, int ячейка) {
        class_1831 t;
        class_2680 по = (ячейка == 29 ? class_2246.field_10566 : class_2246.field_10359).method_9564();
        class_1792 class_17922 = s.method_7909();
        boolean золотая = class_17922 instanceof class_1831 && (t = (class_1831)class_17922).method_8022() == class_1834.field_8929;
        return (золотая ? 1 : 500) + МешокБори.быстрота(s, по);
    }

    static int быстрота(class_1799 s, class_2680 по) {
        double скорость = s.method_7924(по);
        if (скорость > 1.0) {
            скорость += Чары.эффективность(s);
        }
        return (int)Math.min(499L, Math.round(скорость * 10.0));
    }

    static int ступень(class_1799 s) {
        class_1792 class_17922 = s.method_7909();
        if (!(class_17922 instanceof class_1831)) {
            return 0;
        }
        class_1831 t = (class_1831)class_17922;
        if (t.method_8022() == class_1834.field_8922) {
            return 1;
        }
        if (t.method_8022() == class_1834.field_8927 || t.method_8022() == class_1834.field_8929) {
            return 2;
        }
        if (t.method_8022() == class_1834.field_8923) {
            return 3;
        }
        return t.method_8022() == class_1834.field_8930 ? 4 : 5;
    }

    static {
        for (int i = 0; i < 27; ++i) {
            МешокБори.ОБЫЧНЫЕ[i] = i;
        }
    }
}

