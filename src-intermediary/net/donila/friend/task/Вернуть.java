/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import java.util.Locale;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.talk.Remark;
import net.donila.friend.task.Gaze;
import net.donila.friend.task.Task;
import net.donila.friend.task.Получил;
import net.donila.friend.task.Снаряжение;
import net.minecraft.class_1268;
import net.minecraft.class_1297;
import net.minecraft.class_1304;
import net.minecraft.class_1657;
import net.minecraft.class_1799;
import net.minecraft.class_243;
import net.minecraft.class_3532;

public final class Вернуть
implements Task {
    static final int RANK = 11;
    static final int ЖДЁТ = 60;
    private Шаг шаг = Шаг.СМОТРИТ;
    private class_1657 ты;
    private class_243 рука;
    private class_1799 былоВЛевой = class_1799.field_8037;
    private int взялВ;
    private int смотритС;
    private boolean кинул;
    private boolean кончил;

    static boolean можно(BoryaEntity who) {
        return Получил.можно(who) || who.tasks().current() instanceof Вернуть;
    }

    @Override
    public String name() {
        return "отдаёт обратно";
    }

    @Override
    public int rank() {
        return 11;
    }

    @Override
    public String doing() {
        return this.шаг == Шаг.СМОТРИТ ? "смотрит, что дали" : (this.кинул ? "отдал" : "говорит, что не умеет");
    }

    @Override
    public boolean claims(BoryaEntity who) {
        Снаряжение.Обратно о = who.снаряжение().обратно();
        if (о == null) {
            return false;
        }
        if (who.method_37908().method_8510() - о.когда() > 60L) {
            who.снаряжение().вернутьПоСтарому(who);
            return false;
        }
        return Вернуть.можно(who) && !who.bubble().говорит();
    }

    @Override
    public void begin(BoryaEntity who) {
        Снаряжение.Обратно о = who.снаряжение().обратно();
        this.шаг = Шаг.СМОТРИТ;
        this.кончил = о == null;
        this.кинул = false;
        this.ты = null;
        this.рука = null;
        this.былоВЛевой = class_1799.field_8037;
        if (о == null) {
            return;
        }
        who.stop();
        this.ты = о.от();
        this.взялВ = who.field_6012;
        this.смотритС = -1;
        this.былоВЛевой = who.method_6079();
        who.method_5673(class_1304.field_6171, о.что().method_46651(1));
        who.method_5946(class_1304.field_6171, 0.0f);
        who.показывать(true);
        this.рука = Вернуть.гдеРука(who);
        who.eyes().смотреть(this.рука, false);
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
            if (!this.кинул && (who.bubble().чья() == this && Вернуть.кусокСДержи(who) || !who.bubble().моя(this))) {
                this.кинуть(who);
            }
            if (this.кинул && this.ты != null) {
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
        Снаряжение.Обратно о = who.снаряжение().обратно();
        if (о == null) {
            this.кончил = true;
            return;
        }
        who.смотретьПокаГоворит(this.рука, this);
        if (!Remark.сказать(who, Снаряжение.неУмею(о.что()), this, о.метки())) {
            this.кинуть(who);
            this.кончил = true;
            return;
        }
        this.шаг = Шаг.ГОВОРИТ;
    }

    private void кинуть(BoryaEntity who) {
        this.кинул = true;
        this.убратьИзРуки(who);
        who.method_6104(class_1268.field_5810);
        who.снаряжение().вернутьСейчас(who);
    }

    private void убратьИзРуки(BoryaEntity who) {
        who.показывать(false);
        who.method_5673(class_1304.field_6171, this.былоВЛевой);
        who.method_5946(class_1304.field_6171, 0.085f);
        this.былоВЛевой = class_1799.field_8037;
    }

    @Override
    public boolean done(BoryaEntity who) {
        return this.кончил || this.шаг == Шаг.ГОВОРИТ && this.кинул && !who.bubble().моя(this);
    }

    @Override
    public void end(BoryaEntity who) {
        if (!this.кинул && who.снаряжение().обратно() != null) {
            this.кинуть(who);
        }
        Gaze.отпустить(who, this.рука);
        Gaze.отпустить(who, this.ты);
        this.ты = null;
        this.рука = null;
    }

    private static enum Шаг {
        СМОТРИТ,
        ГОВОРИТ;

    }
}

