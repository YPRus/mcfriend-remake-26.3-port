/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.donila.friend.task.Gaze;
import net.donila.friend.task.ДеревянныеВещи;
import net.donila.friend.task.ЖелезныеВещи;
import net.donila.friend.task.ЗапасЖелеза;
import net.donila.friend.task.Печка;
import net.minecraft.class_1268;
import net.minecraft.class_1308;
import net.minecraft.class_2338;
import net.minecraft.class_2382;
import net.minecraft.class_243;
import net.minecraft.class_2609;
import net.minecraft.class_3218;
import net.minecraft.class_3417;
import net.minecraft.class_3419;

final class Плавильня {
    static final double ВПЛОТНУЮ = 2.0;
    static final int ДОЙТИ = 1200;
    static final int СМОТРЕТЬ = 10;
    private final class_2338 печка;
    private Шаг шаг = Шаг.ИДТИ;
    private int тиков;
    private int trip = -1;
    private long идтиНеРаньше;
    private long дойтиДо = -1L;
    private int неВышло;
    String почему = "";

    Плавильня(class_2338 печка) {
        this.печка = печка.method_10062();
    }

    Шаг шаг() {
        return this.шаг;
    }

    boolean тик(BoryaEntity who, class_3218 мир, Object чья) {
        if (this.шаг == Шаг.ГОТОВО || this.шаг == Шаг.НЕ_ВЫШЛО) {
            return true;
        }
        ЗапасЖелеза ж = who.запасЖелеза();
        class_2609 печь = Печка.тут(мир, this.печка);
        if (печь == null) {
            return this.кончить(who, Шаг.НЕ_ВЫШЛО, "печки нет");
        }
        if (ж.долг() > 0) {
            return this.кончить(who, Шаг.ГОТОВО, "ты забрал из печки");
        }
        if (who.отвечает()) {
            return false;
        }
        class_243 центр = class_243.method_24953((class_2382)this.печка);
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
                return this.кончить(who, Шаг.НЕ_ВЫШЛО, "не дошёл до печки");
            }
            case 1: {
                Gaze.глазами(who, центр);
                if (++this.тиков < 6 || !(Gaze.вбокДо((class_1308)who, центр) <= 15.0) && this.тиков < 30) break;
                this.шаг = Шаг.ПОЛОЖИТЬ;
                this.тиков = 0;
                break;
            }
            case 2: {
                Gaze.глазами(who, центр);
                ж.пересчитать();
                ЖелезныеВещи.Расклад р = ж.расклад(who, мир);
                int кладу = Math.min(Math.max(0, р.наЦель - р.слитков - р.вПечке), р.сырья);
                if (кладу > 0) {
                    boolean хватит;
                    if (ж.плавит() == null) {
                        if (!Печка.свободна(мир, this.печка)) {
                            return this.кончить(who, Шаг.НЕ_ВЫШЛО, "печка занята");
                        }
                        ж.начать(мир, this.печка);
                    }
                    if (!(хватит = Печка.топить(who, мир, печь, Печка.руды(печь) + кладу)) && Печка.огня(мир, печь) <= 0) {
                        if (ж.моёВПечке() <= 0) {
                            ж.кончить();
                        }
                        return this.кончить(who, Шаг.НЕ_ВЫШЛО, "топить нечем");
                    }
                    int легло = Печка.положитьРуду(who, печь, кладу);
                    ж.положилРуды(мир, легло);
                    who.method_6104(class_1268.field_5808);
                    мир.method_8396(null, this.печка, class_3417.field_14574, class_3419.field_15245, 0.5f, 1.3f);
                    McFriend.LOGGER.info("Боря: железо — положил в печку {} сырья {} (хотел {}), огня хватает: {}", new Object[]{this.печка.method_23854(), легло, кладу, хватит});
                }
                if (ж.плавит() == null) {
                    return this.кончить(who, Шаг.ГОТОВО, "плавить нечего");
                }
                this.шаг = Шаг.СТОЯТЬ;
                this.тиков = 0;
                break;
            }
            case 3: {
                boolean всё;
                Gaze.глазами(who, центр);
                ++this.тиков;
                if (this.тиков == 30 && !ж.сказалУПечки()) {
                    ж.сказалУПечки(true);
                    Remark.сказать(who, Lines.ПЕЧКА_ЖДЁТ, чья);
                }
                if (this.тиков % 10 != 0) {
                    return false;
                }
                if (ж.топливаЗабрали() > 0) {
                    boolean подложил;
                    int было = Печка.огня(мир, печь);
                    boolean хватит = Печка.топить(who, мир, печь, Печка.руды(печь));
                    boolean bl = подложил = Печка.огня(мир, печь) > было;
                    if (подложил) {
                        Remark.сказать(who, Lines.ПЕЧКА_ТОПЛИВО, чья);
                        who.method_6104(class_1268.field_5808);
                        if (хватит) {
                            ж.топливоПодложил();
                        }
                    } else if (хватит) {
                        ж.топливоПодложил();
                    } else if (Печка.огня(мир, печь) <= 0) {
                        ж.долгЗаТопливо();
                        return this.кончить(who, Шаг.ГОТОВО, "топливо забрали, топить нечем");
                    }
                }
                int руды = Печка.руды(печь);
                int готово = Math.min(Печка.слитков(печь), ж.моёВПечке());
                if (руды > 0 && Печка.огня(мир, печь) <= 0 && !Печка.топить(who, мир, печь, руды) && Печка.огня(мир, печь) <= 0 && готово <= 0) {
                    return this.кончить(who, Шаг.НЕ_ВЫШЛО, "огонь погас, топить нечем");
                }
                ЖелезныеВещи.Расклад р = ж.расклад(who, мир);
                boolean хватает = р.первойЖдёт > 0 && готово + р.слитковПодНеё >= р.первойЖдёт;
                boolean bl = всё = руды <= 0 || ж.моёВПечке() <= готово;
                if (готово > 0 && (хватает || всё)) {
                    int взял = Печка.взятьСлитки(who, печь, готово);
                    ж.забралСлитки(мир, взял);
                    who.method_6104(class_1268.field_5808);
                    мир.method_8396(null, who.method_24515(), class_3417.field_15197, class_3419.field_15254, 0.3f, 1.2f);
                    McFriend.LOGGER.info("Боря: железо — взял из печки {} слитков, в печке моего ещё {}", (Object)взял, (Object)ж.моёВПечке());
                    return this.кончить(who, Шаг.ГОТОВО, "");
                }
                if (готово <= 0 && всё) {
                    ж.кончить();
                    return this.кончить(who, Шаг.ГОТОВО, "в печке моего нет");
                }
                if (!р.естьСейчас()) break;
                return this.кончить(who, Шаг.ГОТОВО, "");
            }
        }
        return false;
    }

    private boolean кончить(BoryaEntity who, Шаг чем, String почему) {
        this.почему = почему;
        this.шаг = чем;
        this.бросить(who);
        if (!почему.isEmpty()) {
            McFriend.LOGGER.info("Боря: железо — у печки {}: {}", (Object)this.печка.method_23854(), (Object)почему);
        }
        return true;
    }

    void бросить(BoryaEntity who) {
        Gaze.отпустить(who, class_243.method_24953((class_2382)this.печка));
        if (this.trip >= 0 && who.trip() == this.trip) {
            who.stop();
        }
        this.trip = -1;
    }

    private boolean подойти(BoryaEntity who, class_3218 мир) {
        boolean идёт;
        double dz;
        double dx = who.method_23317() - ((double)this.печка.method_10263() + 0.5);
        if (Math.hypot(dx, dz = who.method_23321() - ((double)this.печка.method_10260() + 0.5)) <= 2.0 && Math.abs(who.method_23318() - (double)this.печка.method_10264()) < 2.5) {
            return true;
        }
        long сейчас = мир.method_8510();
        boolean bl = идёт = this.trip >= 0 && who.trip() == this.trip;
        if (!идёт && сейчас >= this.идтиНеРаньше) {
            class_2338 куда = ДеревянныеВещи.гдеВстать(мир, who, this.печка);
            if (куда != null && who.sendTo(куда)) {
                this.trip = who.trip();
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
        ПОЛОЖИТЬ,
        СТОЯТЬ,
        ГОТОВО,
        НЕ_ВЫШЛО;

    }
}

