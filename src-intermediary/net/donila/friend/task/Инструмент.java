/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import java.util.Locale;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.talk.Remark;
import net.donila.friend.task.Gaze;
import net.donila.friend.task.Task;
import net.donila.friend.task.Инструменты;
import net.minecraft.class_1268;
import net.minecraft.class_1297;
import net.minecraft.class_1304;
import net.minecraft.class_1657;
import net.minecraft.class_1799;
import net.minecraft.class_243;
import net.minecraft.class_3532;

public final class Инструмент
implements Task {
    static final int RANK = 11;
    private static final float ВЫПАДЕТ = 0.085f;
    private Шаг шаг = Шаг.СМОТРИТ;
    private class_1657 ты;
    private class_243 рука;
    private class_1799 былоВЛевой = class_1799.field_8037;
    private boolean держит;
    private int взялВ;
    private int смотритС;
    private boolean кинул;
    private boolean кончил;
    private Инструменты.Выбор выбор;

    @Override
    public String name() {
        return "инструмент";
    }

    @Override
    public int rank() {
        return 11;
    }

    @Override
    public String doing() {
        if (this.шаг == Шаг.СМОТРИТ) {
            return "смотрит, что дали";
        }
        return this.выбор != null && this.выбор.держи() ? (this.кинул ? "отдал" : "говорит и отдаёт") : "говорит про инструмент";
    }

    @Override
    public boolean claims(BoryaEntity who) {
        Инструменты м = who.снаряжение().инструменты();
        return м.ждётРуку(who) && (м.свободен(who) || who.tasks().current() instanceof Инструмент) && !who.bubble().говорит();
    }

    @Override
    public void begin(BoryaEntity who) {
        Инструменты м = who.снаряжение().инструменты();
        this.шаг = Шаг.СМОТРИТ;
        this.кончил = false;
        this.кинул = false;
        this.выбор = null;
        this.ты = null;
        this.рука = null;
        this.держит = false;
        this.былоВЛевой = class_1799.field_8037;
        Инструменты.Выбор пока = м.выбрать(who, Инструменты.Режим.РУКА);
        if (пока == null || пока.вид() == null || пока.вРуке().method_7960()) {
            м.безРуки(who, Инструменты.Режим.БЕЗ_РУКИ);
            this.кончил = true;
            return;
        }
        who.stop();
        this.ты = пока.от();
        this.взялВ = who.field_6012;
        this.смотритС = -1;
        this.былоВЛевой = who.method_6079();
        this.вРуку(who, пока.вРуке());
        who.показывать(true);
        this.рука = Инструмент.гдеРука(who);
        who.eyes().смотреть(this.рука, false);
    }

    private void вРуку(BoryaEntity who, class_1799 что) {
        who.method_5673(class_1304.field_6171, что.method_46651(1));
        who.method_5946(class_1304.field_6171, 0.0f);
        this.держит = true;
    }

    private static class_243 гдеРука(BoryaEntity who) {
        float угол = who.field_6283 * ((float)Math.PI / 180);
        double вперёд = 0.55;
        double влево = 0.3;
        return new class_243(who.method_23317() - (double)class_3532.method_15374((float)угол) * вперёд + (double)class_3532.method_15362((float)угол) * влево, who.method_23318() + (double)who.method_17682() * 0.58, who.method_23321() + (double)class_3532.method_15362((float)угол) * вперёд + (double)class_3532.method_15374((float)угол) * влево);
    }

    @Override
    public void tick(BoryaEntity who) {
        if (this.шаг == Шаг.ГОВОРИТ) {
            if (this.выбор.держи() && !this.кинул && (who.bubble().чья() == this && Инструмент.кусокСДержи(who) || !who.bubble().моя(this))) {
                this.кинуть(who);
            }
            if (this.ты != null && (!this.выбор.смотретьНаВещь() || this.кинул)) {
                Gaze.глазами(who, (class_1297)this.ты);
            }
            return;
        }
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

    private static boolean кусокСДержи(BoryaEntity who) {
        String текст = who.bubble().текст();
        return текст != null && текст.toLowerCase(Locale.ROOT).contains("держи");
    }

    private void сказать(BoryaEntity who) {
        Инструменты м = who.снаряжение().инструменты();
        this.выбор = м.выбрать(who, Инструменты.Режим.РУКА);
        if (this.выбор == null) {
            this.кончил = true;
            return;
        }
        м.принять(who, this.выбор, Инструменты.Режим.РУКА);
        if (this.выбор.вид() == null) {
            this.кинуть(who);
            this.кончил = true;
            return;
        }
        if (!this.выбор.вРуке().method_7960() && !class_1799.method_31577((class_1799)who.method_6079(), (class_1799)this.выбор.вРуке())) {
            this.вРуку(who, this.выбор.вРуке());
        }
        who.показывать(true);
        if (this.выбор.смотретьНаВещь()) {
            who.смотретьПокаГоворит(this.рука, this);
        } else if (this.ты != null) {
            who.eyes().смотреть((class_1297)this.ты);
        }
        if (!Remark.сказать(who, this.выбор.вид(), this, this.выбор.метки())) {
            this.кинуть(who);
            this.кончил = true;
            return;
        }
        this.шаг = Шаг.ГОВОРИТ;
    }

    private void кинуть(BoryaEntity who) {
        this.кинул = true;
        this.убратьИзРуки(who);
        if (this.выбор != null && !this.выбор.обратно().isEmpty()) {
            who.method_6104(class_1268.field_5810);
            who.снаряжение().инструменты().кинуть(who, this.выбор);
        }
    }

    private void убратьИзРуки(BoryaEntity who) {
        if (!this.держит) {
            return;
        }
        this.держит = false;
        who.показывать(false);
        who.method_5673(class_1304.field_6171, this.былоВЛевой);
        who.method_5946(class_1304.field_6171, 0.085f);
        this.былоВЛевой = class_1799.field_8037;
    }

    @Override
    public boolean done(BoryaEntity who) {
        return this.кончил || this.шаг == Шаг.ГОВОРИТ && !who.bubble().моя(this);
    }

    @Override
    public void end(BoryaEntity who) {
        if (!this.кинул && this.выбор != null) {
            this.кинуть(who);
        }
        this.убратьИзРуки(who);
        Gaze.отпустить(who, this.рука);
        Gaze.отпустить(who, this.ты);
        this.ты = null;
        this.рука = null;
        this.выбор = null;
    }

    private static enum Шаг {
        СМОТРИТ,
        ГОВОРИТ;

    }
}

