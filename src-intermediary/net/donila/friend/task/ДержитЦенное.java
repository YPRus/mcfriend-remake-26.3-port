/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.talk.Remark;
import net.donila.friend.task.Follow;
import net.donila.friend.task.Gaze;
import net.donila.friend.task.Task;
import net.donila.friend.task.Цветы;
import net.donila.friend.task.Ценности;
import net.minecraft.class_1297;
import net.minecraft.class_1304;
import net.minecraft.class_1657;
import net.minecraft.class_1799;
import net.minecraft.class_243;
import net.minecraft.class_3532;

public final class ДержитЦенное
implements Task {
    static final int RANK = 11;
    private static final float ВЫПАДЕТ = 0.085f;
    private Шаг шаг = Шаг.СМОТРИТ;
    private Ценности.Подарок подарок;
    private class_1657 ты;
    private class_243 рука;
    private class_1799 былоВЛевой = class_1799.field_8037;
    private boolean держит;
    private int взялВ;
    private int смотритС;
    private boolean кончил;

    @Override
    public String name() {
        return "ценное";
    }

    @Override
    public int rank() {
        return 11;
    }

    @Override
    public String doing() {
        return this.шаг == Шаг.СМОТРИТ ? "смотрит, что дали" : "говорит про ценное";
    }

    @Override
    public boolean claims(BoryaEntity who) {
        if (who.tasks().current() instanceof ДержитЦенное) {
            return true;
        }
        return (Цветы.свободен(who) || Follow.самСтоит(who)) && !who.bubble().говорит() && who.ценности().первый(who) != null;
    }

    @Override
    public void begin(BoryaEntity who) {
        this.шаг = Шаг.СМОТРИТ;
        this.кончил = false;
        this.держит = false;
        this.былоВЛевой = class_1799.field_8037;
        this.подарок = who.ценности().первый(who);
        if (this.подарок == null) {
            this.кончил = true;
            return;
        }
        who.stop();
        this.ты = this.подарок.от();
        this.взялВ = who.field_6012;
        this.смотритС = -1;
        this.былоВЛевой = who.method_6079();
        who.method_5673(class_1304.field_6171, this.подарок.вещь().method_46651(1));
        who.method_5946(class_1304.field_6171, 0.0f);
        this.держит = true;
        who.показывать(true);
        this.рука = ДержитЦенное.гдеРука(who);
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
        if (this.кончил) {
            return;
        }
        if (this.шаг == Шаг.ГОВОРИТ) {
            if (this.ты != null) {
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
        if (who.field_6012 - this.смотритС < 10) {
            return;
        }
        if (this.ты != null) {
            who.eyes().смотреть((class_1297)this.ты);
        }
        Ценности ц = who.ценности();
        if (!Remark.сказать(who, Ценности.вид(this.подарок), this, Ценности.метки(this.подарок), Ценности.метки(this.подарок))) {
            ц.забыть(this.подарок);
            this.кончил = true;
            return;
        }
        ц.сказал(this.подарок, who.method_37908().method_8510());
        this.шаг = Шаг.ГОВОРИТ;
    }

    @Override
    public boolean done(BoryaEntity who) {
        return this.кончил || this.шаг == Шаг.ГОВОРИТ && !who.bubble().моя(this);
    }

    @Override
    public void end(BoryaEntity who) {
        if (this.держит) {
            this.держит = false;
            who.показывать(false);
            who.method_5673(class_1304.field_6171, this.былоВЛевой);
            who.method_5946(class_1304.field_6171, 0.085f);
            this.былоВЛевой = class_1799.field_8037;
        }
        Gaze.отпустить(who, this.рука);
        Gaze.отпустить(who, this.ты);
        this.ты = null;
        this.рука = null;
        this.подарок = null;
    }

    private static enum Шаг {
        СМОТРИТ,
        ГОВОРИТ;

    }
}

