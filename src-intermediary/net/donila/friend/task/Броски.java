/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.function.Predicate;
import net.donila.friend.McFriend;
import net.donila.friend.debug.ПробаПодарка;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.task.Pickup;
import net.donila.friend.task.Task;
import net.donila.friend.task.Инструменты;
import net.donila.friend.task.Поесть;
import net.donila.friend.task.Рыба;
import net.minecraft.class_1297;
import net.minecraft.class_1542;
import net.minecraft.class_1657;
import net.minecraft.class_1738;
import net.minecraft.class_1799;
import net.minecraft.class_1937;
import net.minecraft.class_243;
import net.minecraft.class_3218;
import net.minecraft.class_3489;
import net.minecraft.class_3532;
import net.minecraft.class_9334;

public final class Броски {
    public static final double ПОРОГ = 0.65;
    static final double ОСНОВА = -3.0;
    static final double ВЗГЛЯД = 2.5;
    static final double БЛИЗКО = 1.5;
    static final double УПАЛА = 1.5;
    static final double СТОЯЛ = 1.0;
    static final double УГОЛ_ДА = 15.0;
    static final double УГОЛ_НЕТ = 60.0;
    static final double ДАЛЬ_ДА = 3.0;
    static final double ДАЛЬ_НЕТ = 8.0;
    static final double УПАЛА_ДА = 1.5;
    static final double УПАЛА_НЕТ = 3.5;
    static final double СКОРОСТЬ_ДА = 1.0;
    static final double СКОРОСТЬ_НЕТ = 5.0;
    static final double ЗАМЕЧАЕТ = 16.0;
    static final int ЛЕЧЬ_ДОЛЬШЕ = 30;
    static final int ГЛЯНУТЬ = 20;
    static final double ЗАБЫТЬ_ДАЛЬ = 24.0;
    static final int ЗАБЫТЬ_ПОСЛЕ = 6000;
    static final int СЛЕД = 6;
    private final Map<UUID, Бросок> все = new LinkedHashMap<UUID, Бросок>();
    private final Map<UUID, ArrayDeque<class_243>> следы = new HashMap<UUID, ArrayDeque<class_243>>();

    public void тик(BoryaEntity who) {
        class_1937 class_19372 = who.method_37908();
        if (!(class_19372 instanceof class_3218)) {
            return;
        }
        class_3218 мир = (class_3218)class_19372;
        long сейчас = мир.method_8510();
        for (class_1657 ты : мир.method_18456()) {
            ArrayDeque след = this.следы.computeIfAbsent(ты.method_5667(), u -> new ArrayDeque());
            if ((double)ты.method_5739((class_1297)who) > 32.0) {
                след.clear();
                continue;
            }
            след.addLast(ты.method_19538());
            while (след.size() > 6) {
                след.removeFirst();
            }
        }
        for (class_1542 e : мир.method_8390(class_1542.class, who.method_5829().method_1014(16.0), в -> в.method_5805() && в.method_6985() <= 2 && в.method_24921() instanceof class_1657)) {
            Поесть поесть;
            class_1657 ты;
            class_1297 class_12972;
            if (this.все.containsKey(e.method_5667()) || !((class_12972 = e.method_24921()) instanceof class_1657) || (ты = (class_1657)class_12972).method_7325()) continue;
            Суд суд = Броски.просьба(who, e.method_6983(), сейчас) ? Суд.ПРОСЬБА : Суд.ЛЕТИТ;
            this.все.put(e.method_5667(), new Бросок(e, ты, Броски.угол(ты, (class_1297)who), ты.method_5739((class_1297)who), this.скорость(ты), суд, сейчас));
            if (суд != Суд.ПРОСЬБА) continue;
            Task task = who.tasks().current();
            boolean ищет = task instanceof Поесть && !(поесть = (Поесть)task).просит() && поесть.ищетСебе(who);
            McFriend.LOGGER.info("Боря: {} от тебя — {}, беру без суда", (Object)e.method_6983().method_7964().getString(), (Object)(ищет ? "голоден, ищу еду" : "это я сам просил"));
        }
        Iterator<Map.Entry<UUID, Бросок>> it = this.все.entrySet().iterator();
        while (it.hasNext()) {
            boolean легла;
            Бросок б = it.next().getValue();
            class_1542 e = б.вещь;
            if (!e.method_5805() || e.method_37908() != мир || (double)e.method_5739((class_1297)who) > 24.0 || e.method_6985() > 6000) {
                it.remove();
                continue;
            }
            if (б.суд != Суд.ЛЕТИТ || !(легла = e.method_24828() || e.method_5799() || e.method_6985() > 5 && e.method_18798().method_1027() < 4.0E-4 || e.method_6985() >= 30 || !e.method_6977())) continue;
            this.судить(who, б, сейчас);
        }
    }

    private void судить(BoryaEntity who, Бросок б, long сейчас) {
        double dx = б.вещь.method_23317() - who.method_23317();
        double dz = б.вещь.method_23321() - who.method_23321();
        б.упала = Math.sqrt(dx * dx + dz * dz);
        double взгляд = 2.5 * Броски.доля(б.угол, 15.0, 60.0);
        double близко = 1.5 * Броски.доля(б.даль, 3.0, 8.0);
        double рядом = 1.5 * Броски.доля(б.упала, 1.5, 3.5);
        double стоял = 1.0 * Броски.доля(б.скорость, 1.0, 5.0);
        б.процент = 1.0 / (1.0 + Math.exp(-(-3.0 + взгляд + близко + рядом + стоял)));
        б.суд = б.процент >= 0.65 ? Суд.ПОДАРОК : Суд.МУСОР;
        б.судилВ = сейчас;
        String что = б.вещь.method_6983().method_7964().getString();
        McFriend.LOGGER.info("Боря: {} — {} {}% (повёрнут {}°, ты в {} бл, легла в {} бл, шёл {} бл/с)", new Object[]{что, б.суд == Суд.ПОДАРОК ? "подарок" : "мусор, не беру", Math.round(б.процент * 100.0), String.format(Locale.ROOT, "%.0f", б.угол), String.format(Locale.ROOT, "%.1f", б.даль), String.format(Locale.ROOT, "%.1f", б.упала), String.format(Locale.ROOT, "%.1f", б.скорость)});
        if (who.method_5752().contains("mcfriend.proba_podarka")) {
            ПробаПодарка.сказать(б.кто, что, б.процент, б.суд == Суд.ПОДАРОК, б.угол, взгляд, б.даль, близко, б.упала, рядом, б.скорость, стоял);
        }
    }

    static boolean просьба(BoryaEntity who, class_1799 s, long сейчас) {
        Поесть поесть;
        Task task;
        if (s.method_57826(class_9334.field_50075) && ((task = who.tasks().current()) instanceof Поесть && ((поесть = (Поесть)task).просит() || поесть.ищетСебе(who) && Поесть.можноИзРук(s)) || who.голод().кусочекЖдёт(сейчас))) {
            return true;
        }
        if (s.method_31573(class_3489.field_42612) && Инструменты.ждётТопор(who)) {
            return true;
        }
        if (who.запасДерева().просит(who, s) || who.запасЖелеза().просит(who, s)) {
            return true;
        }
        if (who.снаряжение().ждёт() && (who.снаряжение().ждётБроню() ? s.method_7909() instanceof class_1738 : s.method_31573(class_3489.field_42611))) {
            return true;
        }
        return Рыба.рыба(s) && who.рыба().ждёт(сейчас);
    }

    static double угол(class_1657 ты, class_1297 к) {
        double dz;
        double dx = к.method_23317() - ты.method_23317();
        if (dx * dx + (dz = к.method_23321() - ты.method_23321()) * dz < 1.0E-4) {
            return 0.0;
        }
        double надо = Math.toDegrees(Math.atan2(-dx, dz));
        return Math.abs(class_3532.method_15338((double)((double)ты.method_36454() - надо)));
    }

    double скорость(class_1657 ты) {
        ArrayDeque<class_243> след = this.следы.get(ты.method_5667());
        if (след == null || след.size() < 2) {
            return 0.0;
        }
        class_243 было = след.peekFirst();
        class_243 стало = след.peekLast();
        double dx = стало.field_1352 - было.field_1352;
        double dz = стало.field_1350 - было.field_1350;
        return Math.sqrt(dx * dx + dz * dz) * 20.0 / (double)(след.size() - 1);
    }

    static double доля(double x, double да, double нет) {
        return class_3532.method_15350((double)((нет - x) / (нет - да)), (double)0.0, (double)1.0);
    }

    public boolean мусор(class_1542 e) {
        Бросок б = this.все.get(e.method_5667());
        return б != null && б.суд == Суд.МУСОР;
    }

    public boolean ждётСуда(class_1542 e) {
        Бросок б = this.все.get(e.method_5667());
        return б != null && б.суд == Суд.ЛЕТИТ;
    }

    public Boolean судил(class_1542 e) {
        Бросок б = this.все.get(e.method_5667());
        if (б == null || б.суд == Суд.ЛЕТИТ) {
            return null;
        }
        return б.взять();
    }

    public class_1542 ближнийПодарок(BoryaEntity who, Predicate<class_1799> какой) {
        class_1542 ближний = null;
        for (Бросок б : this.все.values()) {
            class_1542 e = б.вещь;
            if (!б.взять() || б.недойти || !e.method_5805() || !какой.test(e.method_6983()) || !Pickup.лежит(e) || Pickup.достаёт(who, e) || (double)e.method_5739((class_1297)who) > 8.0 || ближний != null && !(e.method_5858((class_1297)who) < ближний.method_5858((class_1297)who))) continue;
            ближний = e;
        }
        return ближний;
    }

    public void недойти(class_1542 e) {
        Бросок б = this.все.get(e.method_5667());
        if (б != null) {
            б.недойти = true;
        }
    }

    public class_1542 глядеть(long сейчас) {
        Бросок последний = null;
        for (Бросок б : this.все.values()) {
            boolean глядит = б.суд == Суд.ЛЕТИТ || б.суд == Суд.ПРОСЬБА && сейчас - б.бросилВ <= 50L || б.судилВ >= 0L && сейчас - б.судилВ <= 20L;
            if (!глядит || !б.вещь.method_5805() || последний != null && б.бросилВ < последний.бросилВ) continue;
            последний = б;
        }
        return последний != null ? последний.вещь : null;
    }

    public boolean мусорРядом(class_1657 ты, BoryaEntity who) {
        for (Бросок б : this.все.values()) {
            if (б.суд != Суд.МУСОР || б.кто != ты || !б.вещь.method_5805() || !((double)б.вещь.method_5739((class_1297)who) <= 8.0)) continue;
            return true;
        }
        return false;
    }

    public int этоТебе(class_1657 ты, BoryaEntity who) {
        int стало = 0;
        for (Бросок б : this.все.values()) {
            if (б.суд != Суд.МУСОР || б.кто != ты || !б.вещь.method_5805() || !((double)б.вещь.method_5739((class_1297)who) <= 8.0)) continue;
            б.суд = Суд.ПОДАРОК;
            б.недойти = false;
            ++стало;
        }
        McFriend.LOGGER.info("Боря: «Это тебе» — {} мусорных стали подарками", (Object)стало);
        return стало;
    }

    public static enum Суд {
        ЛЕТИТ,
        ПОДАРОК,
        МУСОР,
        ПРОСЬБА;

    }

    public static final class Бросок {
        final class_1542 вещь;
        final class_1657 кто;
        final double угол;
        final double даль;
        final double скорость;
        Суд суд;
        double процент = -1.0;
        double упала = -1.0;
        long судилВ = -1L;
        long бросилВ;
        boolean недойти;

        Бросок(class_1542 вещь, class_1657 кто, double угол, double даль, double скорость, Суд суд, long бросилВ) {
            this.вещь = вещь;
            this.кто = кто;
            this.угол = угол;
            this.даль = даль;
            this.скорость = скорость;
            this.суд = суд;
            this.бросилВ = бросилВ;
        }

        boolean взять() {
            return this.суд == Суд.ПОДАРОК || this.суд == Суд.ПРОСЬБА;
        }
    }
}

