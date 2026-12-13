/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import java.util.HashSet;
import java.util.Set;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.home.HomeMemory;
import net.donila.friend.skills.OpenSkills;
import net.donila.friend.task.Enemies;
import net.donila.friend.task.Fight;
import net.donila.friend.task.Threat;
import net.donila.friend.task.Снаряжение;
import net.minecraft.class_1297;
import net.minecraft.class_1299;
import net.minecraft.class_1308;
import net.minecraft.class_1548;
import net.minecraft.class_1551;
import net.minecraft.class_1589;
import net.minecraft.class_1621;
import net.minecraft.class_1642;
import net.minecraft.class_1657;
import net.minecraft.class_1802;
import net.minecraft.class_1937;
import net.minecraft.class_3218;

final class Уверенность {
    static final double ЗАПАС = 10.0;
    static final double СЧИТАЕТ = 16.0;
    static final double НА_ТЕБЕ = 5.0;
    static final double НА_ТЕБЕ_НЕ_ИЗ_ТАБЛИЦЫ = 2.0;
    static final double НЕ_ИЗ_ТАБЛИЦЫ = 50.0;
    static final double НИКОГДА = 1000.0;
    private static final float ВЕСЬ_ЗАПАС_ОТ = 0.75f;
    private static final double СЛЕДУЮЩИЙ_ПРИ_РАЗМАХЕ = 0.6666666666666666;
    private static final double КРИПЕР_У_ДОМА = 12.0;
    static final double НЕЙТРАЛЬНЫЙ_ОТ = 5.0;
    static final double УВЕРЕННЫЙ_ОТ = 10.0;

    static double вес(class_1308 м, boolean незеритВесь) {
        class_1299 т = м.method_5864();
        if (т == class_1299.field_20346 || т == class_1299.field_38095 || т == class_1299.field_6119 || т == class_1299.field_6116 || т == class_1299.field_6086 || т == class_1299.field_6078) {
            return 1000.0;
        }
        if (м instanceof class_1621) {
            class_1621 слизень = (class_1621)м;
            if (!(м instanceof class_1589)) {
                return слизень.method_7152() >= 4 ? 8.0 : 2.0;
            }
        }
        if (т == class_1299.field_6125 || т == class_1299.field_6128 || т == class_1299.field_30052) {
            return 2.0;
        }
        if (т == class_1299.field_6079 || т == class_1299.field_6055) {
            return 4.0;
        }
        if (т == class_1299.field_6137 || т == class_1299.field_6098 || т == class_1299.field_49148 || т == class_1299.field_6105) {
            return Снаряжение.навыкСкелетов() ? 15.0 : 1000.0;
        }
        if (т == class_1299.field_6123 && м.method_6047().method_31574(class_1802.field_8547)) {
            return незеритВесь ? 15.0 : 1000.0;
        }
        if (т == class_1299.field_6046) {
            return Снаряжение.навыкКрипера() ? 12.0 : 1000.0;
        }
        if (т == class_1299.field_6051 || т == class_1299.field_6071 || т == class_1299.field_6054 || т == class_1299.field_6123) {
            class_1642 зомби;
            return м instanceof class_1642 && (зомби = (class_1642)м).method_6109() ? 8.0 : 6.0;
        }
        if (т == class_1299.field_6084) {
            return 8.0;
        }
        if (т == class_1299.field_6145 || т == class_1299.field_6042 || т == class_1299.field_6118 || т == class_1299.field_6050 || т == class_1299.field_6059) {
            return 16.0;
        }
        if (т == class_1299.field_6117 || т == class_1299.field_6091 || т == class_1299.field_6090) {
            return 30.0;
        }
        return 50.0;
    }

    static boolean вплотную(class_1308 м) {
        class_1299 т = м.method_5864();
        return !Enemies.стрелок(м) && т != class_1299.field_6145 && т != class_1299.field_6046 && т != class_1299.field_6118 && т != class_1299.field_6090 && (т != class_1299.field_6123 || !м.method_6047().method_31574(class_1802.field_8547));
    }

    static double запас(BoryaEntity who) {
        return Уверенность.запас(who, false, null);
    }

    static double запас(BoryaEntity who, boolean стрелки, class_1308 цель) {
        float доля = who.method_6032() / who.method_6063();
        return (10.0 + Снаряжение.бонус(who, стрелки, (class_1297)цель)) * (double)(доля > 0.75f ? 1.0f : доля);
    }

    static boolean стрелкиВСчёте(BoryaEntity who, class_1308 цель) {
        if (цель != null && Enemies.стрелок(цель)) {
            return true;
        }
        Enemies враги = who.враги();
        for (class_1308 м : враги.злые()) {
            if (!м.method_5805() || !((double)м.method_5739((class_1297)who) <= 16.0) || !враги.знает(м) || !Enemies.стрелок(м)) continue;
            return true;
        }
        return false;
    }

    static double сумма(BoryaEntity who, class_1308 цель) {
        double сумма = 0.0;
        double самый = цель == null ? 0.0 : Уверенность.сколько(who, цель);
        Enemies враги = who.враги();
        for (class_1308 м : враги.злые()) {
            if (!м.method_5805() || м == цель || (double)м.method_5739((class_1297)who) > 16.0 || !враги.знает(м)) continue;
            сумма += Уверенность.сколько(who, м);
            самый = Math.max(самый, Уверенность.сколько(who, м));
        }
        сумма = цель == null ? сумма : сумма + Уверенность.сколько(who, цель);
        return Снаряжение.умеетРазмах(who) ? самый + (сумма - самый) * 0.6666666666666666 : сумма;
    }

    private static double сколько(BoryaEntity who, class_1308 м) {
        double вес = Уверенность.вес(м, Снаряжение.незеритВесь(who));
        return Threat.наКого(м) instanceof class_1657 && Уверенность.вплотную(м) ? вес / (вес == 50.0 ? 2.0 : 5.0) : вес;
    }

    static boolean осилит(BoryaEntity who, class_1308 цель) {
        return Уверенность.сумма(who, цель) <= Уверенность.запас(who, Уверенность.стрелкиВСчёте(who, цель), цель);
    }

    static Set<String> метки(BoryaEntity who, class_1308 цель) {
        class_3218 мир;
        class_1937 class_19372;
        HashSet<String> метки = new HashSet<String>(Enemies.про(цель));
        Enemies враги = who.враги();
        int ещё = 0;
        boolean разные = false;
        for (class_1308 м : враги.злые()) {
            if (!м.method_5805() || м == цель || !((double)м.method_5739((class_1297)who) <= 16.0) || !враги.знает(м)) continue;
            ++ещё;
            разные |= м.method_5864() != цель.method_5864();
        }
        if (ещё > 0) {
            метки.add("много");
        }
        if (разные) {
            метки.add("разные");
        }
        if (цель instanceof class_1551) {
            метки.add(цель.method_5799() ? "в воде" : "на суше");
        }
        if ((class_19372 = who.method_37908()) instanceof class_3218 && (мир = (class_3218)class_19372).method_19500(who.method_24515())) {
            метки.add("в деревне");
        }
        HomeMemory.Дом дом = who.дом().дом();
        if (цель instanceof class_1548 && дом != null && Math.hypot(цель.method_23317() - дом.x(), цель.method_23321() - дом.z()) <= 12.0) {
            метки.add("у дома");
        }
        метки.add(Уверенность.тон(Уверенность.сильнее(who, цель)));
        if (who.method_6047().method_7960()) {
            метки.add("кулаки");
        }
        return метки;
    }

    static double сильнее(BoryaEntity who, class_1308 цель) {
        return Уверенность.запас(who, Уверенность.стрелкиВСчёте(who, цель), цель) - Уверенность.сумма(who, цель);
    }

    static String тон(double сильнее) {
        return сильнее >= 10.0 ? "уверенный" : (сильнее >= 5.0 ? "нейтральный" : "неуверенный");
    }

    static String тонДоДраки(BoryaEntity who, class_1308 цель) {
        boolean дерётся = (Fight.всегда || OpenSkills.бой()) && !who.method_5752().contains("mcfriend.без_драки");
        return дерётся ? Уверенность.тон(Уверенность.сильнее(who, цель)) : "неуверенный";
    }

    private Уверенность() {
    }
}

