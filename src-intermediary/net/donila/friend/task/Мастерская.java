/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.МешокБори;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.donila.friend.task.Gaze;
import net.donila.friend.task.ДеревянныеВещи;
import net.donila.friend.task.ЖелезныеВещи;
import net.donila.friend.task.Снаряжение;
import net.donila.friend.task.УчитсяКопать;
import net.minecraft.class_1263;
import net.minecraft.class_1268;
import net.minecraft.class_1304;
import net.minecraft.class_1308;
import net.minecraft.class_1799;
import net.minecraft.class_1935;
import net.minecraft.class_2246;
import net.minecraft.class_2338;
import net.minecraft.class_2382;
import net.minecraft.class_243;
import net.minecraft.class_2960;
import net.minecraft.class_3218;
import net.minecraft.class_3417;
import net.minecraft.class_3419;

final class Мастерская {
    static final int СТУКОВ = 3;
    static final int МЕЖДУ = 7;
    static final int ПОКАЗ = 20;
    static final int ФРАЗА_ЖДЁТ = 200;
    static final double ВПЛОТНУЮ = 2.0;
    static final int ДОЙТИ = 1200;
    private final class_2338 верстак;
    private final ArrayDeque<ДеревянныеВещи.Изделие> очередь;
    final List<ДеревянныеВещи.Изделие> сделал = new ArrayList<ДеревянныеВещи.Изделие>();
    private Шаг шаг = Шаг.ИДТИ;
    private int тиков;
    private int стуков;
    private boolean показывает;
    private class_1799 былоВЛевой = class_1799.field_8037;
    private class_1799 сделанная = class_1799.field_8037;
    private int trip = -1;
    private class_2338 послан;
    private long идтиНеРаньше;
    private long дойтиДо = -1L;
    private int неВышло;
    String почему = "";
    private Object фраза;
    private int фразуЖдёт;
    private class_243 рука;
    boolean безФразы;

    Мастерская(class_2338 верстак, List<? extends ДеревянныеВещи.Изделие> что) {
        this.верстак = верстак.method_10062();
        this.очередь = new ArrayDeque<ДеревянныеВещи.Изделие>(что);
    }

    class_2338 верстак() {
        return this.верстак;
    }

    ДеревянныеВещи.Изделие сейчас() {
        return this.очередь.peek();
    }

    class_1799 мастерит() {
        ДеревянныеВещи.Изделие з = this.очередь.peek();
        return з == null ? class_1799.field_8037 : new class_1799((class_1935)з.предмет());
    }

    Шаг шаг() {
        return this.шаг;
    }

    boolean тик(BoryaEntity who, class_3218 мир, Object чья) {
        if (this.шаг == Шаг.ГОТОВО || this.шаг == Шаг.НЕ_ВЫШЛО) {
            return true;
        }
        if (!мир.method_8320(this.верстак).method_27852(class_2246.field_9980)) {
            return this.неВышло(who, "верстака нет");
        }
        if (who.отвечает()) {
            return false;
        }
        class_243 центр = class_243.method_24953((class_2382)this.верстак);
        switch (this.шаг.ordinal()) {
            case 0: {
                if (this.дойтиДо < 0L) {
                    this.дойтиДо = мир.method_8510() + 1200L;
                }
                if (this.подойти(who, мир)) {
                    if (this.trip >= 0 && who.trip() == this.trip) {
                        who.stop();
                    }
                    this.trip = -1;
                    this.шаг = Шаг.ПОВЕРНУТЬСЯ;
                    this.тиков = 0;
                    break;
                }
                if (this.неВышло < 3 && мир.method_8510() <= this.дойтиДо) break;
                return this.неВышло(who, "не дошёл до верстака");
            }
            case 1: {
                Gaze.глазами(who, центр);
                if (++this.тиков < 6 || !(Gaze.вбокДо((class_1308)who, центр) <= 15.0) && this.тиков < 30) break;
                this.шаг = Шаг.СТУЧАТЬ;
                this.тиков = 0;
                this.стуков = 0;
                break;
            }
            case 2: {
                class_1799 вещь;
                Gaze.глазами(who, центр);
                if (this.тиков % 7 == 0 && this.стуков < 3) {
                    who.method_6104(class_1268.field_5808);
                    мир.method_8396(null, this.верстак, class_3417.field_14808, class_3419.field_15245, 0.7f, 0.85f + who.method_59922().method_43057() * 0.2f);
                    ++this.стуков;
                }
                ++this.тиков;
                if (this.стуков < 3 || this.тиков < 21) break;
                ДеревянныеВещи.Изделие в = this.очередь.peek();
                if (в instanceof ДеревянныеВещи.Заказ) {
                    ДеревянныеВещи.Заказ заказ = (ДеревянныеВещи.Заказ)в;
                    v0 = ДеревянныеВещи.сделать(who, мир, заказ);
                } else {
                    v0 = вещь = ЖелезныеВещи.сделать(who, мир, (ЖелезныеВещи.Доспех)в);
                }
                if (вещь.method_7960()) {
                    return this.неВышло(who, (в.ступень() == ДеревянныеВещи.Ступень.ЖЕЛЕЗО ? "не хватило слитков, палок или досок на " : (в.ступень() == ДеревянныеВещи.Ступень.КАМЕНЬ ? "не хватило камня или палок на " : "не хватило дерева на ")) + в.имя());
                }
                who.запасЖелеза().пересчитать();
                this.показать(who, вещь);
                this.сделанная = вещь.method_7972();
                class_1799 остаток = who.stow(вещь);
                if (!остаток.method_7960()) {
                    who.method_5775(остаток);
                }
                мир.method_8396(null, who.method_24515(), class_3417.field_15197, class_3419.field_15254, 0.3f, 1.5f);
                McFriend.LOGGER.info("Боря: добыча — сделал {} у верстака {}", (Object)в.имя(), (Object)this.верстак.method_23854());
                this.фраза = null;
                this.фразуЖдёт = 0;
                if (!this.безФразы && ДеревянныеВещи.тыРядом(who) != null) {
                    Object знак = new Object();
                    List<class_2960> все = List.of(Lines.ИНСТР_СДЕЛАЛ, Lines.КАМЕНЬ_СДЕЛАЛ, Lines.ЖЕЛЕЗО_СДЕЛАЛ);
                    class_2960 вид = в.ступень() == ДеревянныеВещи.Ступень.ЖЕЛЕЗО ? Lines.ЖЕЛЕЗО_СДЕЛАЛ : (в.ступень() == ДеревянныеВещи.Ступень.КАМЕНЬ ? Lines.КАМЕНЬ_СДЕЛАЛ : Lines.ИНСТР_СДЕЛАЛ);
                    long t = мир.method_8510();
                    boolean можно = все.stream().allMatch(д -> д.equals((Object)вид) || who.said().можно((class_2960)д, t));
                    if (можно && Remark.сказать(who, вид, знак, Set.of(), Set.of(), Map.of("вещь", в.имя()))) {
                        this.фраза = знак;
                        for (class_2960 д2 : все) {
                            if (д2.equals((Object)вид)) continue;
                            who.said().было(д2, t);
                        }
                    }
                }
                this.рука = УчитсяКопать.гдеРука(who);
                this.шаг = Шаг.ПОКАЗАТЬ;
                this.тиков = 0;
                break;
            }
            case 3: {
                boolean говорит;
                who.eyes().смотреть(this.рука, false);
                ++this.тиков;
                boolean bl = говорит = this.фраза != null && who.bubble().моя(this.фраза);
                if (говорит && who.bubble().чья() != this.фраза && ++this.фразуЖдёт >= 200) {
                    McFriend.LOGGER.info("Боря: добыча — фраза про {} не дождалась очереди за {} с: не говорю", (Object)this.очередь.peek().имя(), (Object)10);
                    this.фразуПрочь(who);
                    говорит = false;
                }
                if (this.тиков < 20 || говорит) break;
                this.фраза = null;
                this.убратьПоказ(who);
                Мастерская.вЛапуЛучшую(who, this.сделанная);
                if (this.очередь.peek() instanceof ЖелезныеВещи.Доспех) {
                    Снаряжение.надеть(who);
                }
                this.сделанная = class_1799.field_8037;
                this.сделал.add(this.очередь.poll());
                if (this.очередь.isEmpty()) {
                    this.отпуститьВзгляд(who);
                    this.шаг = Шаг.ГОТОВО;
                    return true;
                }
                this.шаг = Шаг.СТУЧАТЬ;
                this.тиков = 0;
                this.стуков = 0;
                break;
            }
        }
        return false;
    }

    private boolean неВышло(BoryaEntity who, String почему) {
        this.почему = почему;
        this.шаг = Шаг.НЕ_ВЫШЛО;
        this.фразуПрочь(who);
        this.убратьПоказ(who);
        this.отпуститьВзгляд(who);
        McFriend.LOGGER.info("Боря: добыча — за верстаком не вышло: {}", (Object)почему);
        return true;
    }

    private static void вЛапуЛучшую(BoryaEntity who, class_1799 сделал) {
        class_1799 вЛапе = who.method_6047();
        int ячейка = МешокБори.своя(сделал);
        if (сделал.method_7960() || вЛапе.method_7960() || ячейка < 0 || МешокБори.своя(вЛапе) != ячейка || МешокБори.весИнструмента(сделал) <= МешокБори.весИнструмента(вЛапе)) {
            return;
        }
        class_1263 мешок = who.bag();
        for (int i = 0; i < мешок.method_5439(); ++i) {
            class_1799 s = мешок.method_5438(i);
            if (!class_1799.method_31577((class_1799)s, (class_1799)сделал)) continue;
            мешок.method_5447(i, вЛапе);
            who.method_6122(class_1268.field_5808, s);
            who.method_5946(class_1304.field_6173, 2.0f);
            McFriend.LOGGER.info("Боря: добыча — {} в лапу вместо {}", (Object)s.method_7964().getString(), (Object)вЛапе.method_7964().getString());
            return;
        }
    }

    private void показать(BoryaEntity who, class_1799 вещь) {
        if (!this.показывает) {
            this.былоВЛевой = who.method_6079().method_7972();
        }
        who.method_5673(class_1304.field_6171, вещь.method_46651(1));
        who.method_5946(class_1304.field_6171, 0.0f);
        who.показывать(true);
        this.показывает = true;
    }

    void убратьПоказ(BoryaEntity who) {
        if (!this.показывает) {
            return;
        }
        this.показывает = false;
        who.показывать(false);
        who.method_5673(class_1304.field_6171, this.былоВЛевой);
        who.method_5946(class_1304.field_6171, 0.085f);
        this.былоВЛевой = class_1799.field_8037;
    }

    private void фразуПрочь(BoryaEntity who) {
        if (this.фраза != null && who.bubble().моя(this.фраза) && who.bubble().чья() != this.фраза) {
            who.bubble().оборвать(this.фраза);
        }
        this.фраза = null;
    }

    private void отпуститьВзгляд(BoryaEntity who) {
        Gaze.отпустить(who, this.рука);
        Gaze.отпустить(who, class_243.method_24953((class_2382)this.верстак));
        this.рука = null;
    }

    void бросить(BoryaEntity who) {
        this.фразуПрочь(who);
        this.убратьПоказ(who);
        this.отпуститьВзгляд(who);
        if (this.trip >= 0 && who.trip() == this.trip) {
            who.stop();
        }
        this.trip = -1;
    }

    private boolean подойти(BoryaEntity who, class_3218 мир) {
        boolean идёт;
        double dz;
        double dx = who.method_23317() - ((double)this.верстак.method_10263() + 0.5);
        if (Math.hypot(dx, dz = who.method_23321() - ((double)this.верстак.method_10260() + 0.5)) <= 2.0 && Math.abs(who.method_23318() - (double)this.верстак.method_10264()) < 2.5) {
            return true;
        }
        long сейчас = мир.method_8510();
        boolean bl = идёт = this.trip >= 0 && who.trip() == this.trip;
        if (!идёт && сейчас >= this.идтиНеРаньше) {
            class_2338 куда = ДеревянныеВещи.гдеВстать(мир, who, this.верстак);
            if (куда != null && who.sendTo(куда)) {
                this.trip = who.trip();
                this.послан = куда;
            } else {
                ++this.неВышло;
            }
            this.идтиНеРаньше = сейчас + 20L;
        }
        return false;
    }

    static enum Шаг {
        ИДТИ,
        ПОВЕРНУТЬСЯ,
        СТУЧАТЬ,
        ПОКАЗАТЬ,
        ГОТОВО,
        НЕ_ВЫШЛО;

    }
}

