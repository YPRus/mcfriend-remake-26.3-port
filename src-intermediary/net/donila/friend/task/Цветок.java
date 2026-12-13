/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.talk.Remark;
import net.donila.friend.task.Follow;
import net.donila.friend.task.Gaze;
import net.donila.friend.task.Pickup;
import net.donila.friend.task.Task;
import net.donila.friend.task.Посылка;
import net.donila.friend.task.Цветы;
import net.minecraft.class_1297;
import net.minecraft.class_1304;
import net.minecraft.class_1542;
import net.minecraft.class_1657;
import net.minecraft.class_1799;
import net.minecraft.class_243;
import net.minecraft.class_2960;
import net.minecraft.class_3489;
import net.minecraft.class_3532;

public final class Цветок
implements Task {
    static final int RANK = 11;
    static final int СМОТРЕТЬ = 10;
    static final int ДОВЕРНУТЬСЯ = 12;
    static final int ДОЛЬШЕ = 200;
    static final int ТЫ_КАЖДЫЕ = 10;
    static final int НЕ_ВОЗВРАЩАТЬСЯ = 40;
    private static final float ВЫПАДЕТ = 0.085f;
    private Шаг шаг = Шаг.СМОТРИТ;
    private class_1542 цветок;
    private class_1657 ты;
    private class_243 рука;
    private class_243 тыБыл;
    private int с;
    private final Посылка посылка = new Посылка();
    private int взялВ;
    private int смотритС;
    private int неИдтиДо;
    private boolean кончил;

    @Override
    public String name() {
        return "цветок";
    }

    @Override
    public int rank() {
        return 11;
    }

    @Override
    public String doing() {
        return switch (this.шаг.ordinal()) {
            default -> throw new MatchException(null, null);
            case 0 -> "идёт к цветку";
            case 1 -> "смотрит на цветок";
            case 2 -> "говорит про цветок";
        };
    }

    @Override
    public boolean claims(BoryaEntity who) {
        if (who.цветы().ждёт(who.method_37908().method_8510())) {
            return Цветы.свободен(who) && !who.bubble().говорит();
        }
        return who.field_6012 >= this.неИдтиДо && Follow.стоитСТобой(who) && Цветок.лежит(who) != null;
    }

    private static class_1542 лежит(BoryaEntity who) {
        class_1542 e = who.брошеноМне(s -> Цветы.вид(s) != null);
        return e != null && Цветы.вид(e.method_6983()) != null && !who.цветокМусор(e) && Pickup.лежит(e) && !Pickup.достаёт(who, e) && (double)e.method_5739((class_1297)who) <= 8.0 ? e : null;
    }

    @Override
    public void begin(BoryaEntity who) {
        this.с = who.field_6012;
        this.кончил = false;
        this.ты = null;
        this.рука = null;
        this.тыБыл = null;
        if (who.цветы().ждёт(who.method_37908().method_8510())) {
            this.смотреть(who);
            return;
        }
        this.шаг = Шаг.ИДЁТ;
        this.цветок = Цветок.лежит(who);
        this.посылка.сброс();
    }

    @Override
    public void tick(BoryaEntity who) {
        switch (this.шаг.ordinal()) {
            case 0: {
                this.идёт(who);
                break;
            }
            case 1: {
                this.смотрит(who);
                break;
            }
            case 2: {
                if (this.ты == null) break;
                Gaze.глазами(who, (class_1297)this.ты);
            }
        }
    }

    private void идёт(BoryaEntity who) {
        if (who.цветы().ждёт(who.method_37908().method_8510())) {
            this.смотреть(who);
            return;
        }
        if (this.цветок == null || !this.цветок.method_5805()) {
            return;
        }
        if (this.тыПошёл(who)) {
            this.неИдтиДо = who.field_6012 + 40;
            this.кончил = true;
            return;
        }
        Gaze.глазами(who, (class_1297)this.цветок);
        if (Pickup.достаёт(who, this.цветок)) {
            who.stop();
            return;
        }
        this.посылка.к(who, this.цветок.method_24515(), this.цветок.method_19538(), 1.5);
    }

    private boolean тыПошёл(BoryaEntity who) {
        class_1657 бросил;
        block3: {
            block2: {
                class_1297 class_12972 = this.цветок.method_24921();
                if (!(class_12972 instanceof class_1657)) break block2;
                бросил = (class_1657)class_12972;
                if ((who.field_6012 - this.с) % 10 == 0) break block3;
            }
            return false;
        }
        class_243 где = бросил.method_19538();
        boolean пошёл = this.тыБыл != null && где.method_1022(this.тыБыл) > 0.5;
        this.тыБыл = где;
        return пошёл;
    }

    private void смотреть(BoryaEntity who) {
        who.stop();
        Цветы.Подарок первый = who.цветы().первый();
        this.шаг = Шаг.СМОТРИТ;
        this.ты = первый.от();
        this.взялВ = who.field_6012;
        this.смотритС = -1;
        this.вРуку(who, первый.что());
        this.рука = Цветок.гдеРука(who);
        who.eyes().смотреть(this.рука, false);
    }

    private void вРуку(BoryaEntity who, class_1799 что) {
        who.method_5673(class_1304.field_6171, что.method_46651(1));
        who.method_5946(class_1304.field_6171, 0.0f);
    }

    private static class_243 гдеРука(BoryaEntity who) {
        float угол = who.field_6283 * ((float)Math.PI / 180);
        double вперёд = 0.55;
        double влево = 0.3;
        return new class_243(who.method_23317() - (double)class_3532.method_15374((float)угол) * вперёд + (double)class_3532.method_15362((float)угол) * влево, who.method_23318() + (double)who.method_17682() * 0.58, who.method_23321() + (double)class_3532.method_15362((float)угол) * вперёд + (double)class_3532.method_15374((float)угол) * влево);
    }

    private void смотрит(BoryaEntity who) {
        if (this.смотритС < 0) {
            if (!who.eyes().наЦели() && who.field_6012 - this.взялВ < 12) {
                return;
            }
            this.смотритС = who.field_6012;
        }
        if (who.field_6012 - this.смотритС >= 10) {
            this.сказать(who);
        }
    }

    private void сказать(BoryaEntity who) {
        Цветы цветы = who.цветы();
        if (!цветы.ждёт(who.method_37908().method_8510())) {
            this.кончил = true;
            return;
        }
        class_2960 запасное = цветы.первый().вид();
        Цветы.Выбор выбор = цветы.выбрать(who);
        if (выбор == null) {
            this.лицо(who, запасное);
            return;
        }
        this.вРуку(who, выбор.вРуке());
        if (this.ты != null) {
            who.eyes().смотреть((class_1297)this.ты);
        }
        if (!Remark.сказать(who, выбор.вид(), this, выбор.есть())) {
            McFriend.LOGGER.info("Боря: цветок, сказать не вышло: {}", (Object)выбор.вид().method_12832());
            this.лицо(who, запасное);
            return;
        }
        цветы.сказал(who, выбор);
        this.шаг = Шаг.ГОВОРИТ;
    }

    private void лицо(BoryaEntity who, class_2960 вид) {
        who.цветы().забыть();
        who.eyes().выходка(Цветы.лицо(вид), 1.5f);
        this.кончил = true;
    }

    @Override
    public boolean done(BoryaEntity who) {
        if (this.кончил) {
            return true;
        }
        return switch (this.шаг.ordinal()) {
            default -> throw new MatchException(null, null);
            case 0 -> {
                if (!(who.цветы().ждёт(who.method_37908().method_8510()) || this.цветок != null && this.цветок.method_5805() && who.field_6012 - this.с <= 200 && !((double)this.цветок.method_5739((class_1297)who) > 12.0))) {
                    yield true;
                }
                yield false;
            }
            case 1 -> false;
            case 2 -> !who.bubble().моя(this);
        };
    }

    @Override
    public void end(BoryaEntity who) {
        if (this.шаг == Шаг.ИДЁТ) {
            who.stop();
            Gaze.отпустить(who, this.цветок);
        }
        who.цветы().забыть();
        Цветок.убратьИзРуки(who);
        Gaze.отпустить(who, this.рука);
        Gaze.отпустить(who, this.ты);
        this.цветок = null;
        this.ты = null;
        this.рука = null;
    }

    public static void убратьИзРуки(BoryaEntity who) {
        if (who.method_6079().method_31573(class_3489.field_20344)) {
            who.method_5673(class_1304.field_6171, class_1799.field_8037);
            who.method_5946(class_1304.field_6171, 0.085f);
        }
    }

    private static enum Шаг {
        ИДЁТ,
        СМОТРИТ,
        ГОВОРИТ;

    }
}

