/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import net.donila.friend.entity.BoryaEntity;
import net.minecraft.class_2338;
import net.minecraft.class_243;

public final class Посылка {
    static final int НЕ_ЧАЩЕ = 20;
    static final double ВЕЩЬ = 1.5;
    static final double ТЫ = 2.0;
    private int послалВ = -1073741824;
    private int trip = -1;
    private class_243 где;

    public void сброс() {
        this.послалВ = -1073741824;
        this.trip = -1;
        this.где = null;
    }

    public boolean идёт(BoryaEntity who) {
        return this.trip >= 0 && who.trip() == this.trip && who.цельХода() != null;
    }

    public boolean пора(BoryaEntity who, class_243 цель, double сдвиг) {
        if (who.field_6012 - this.послалВ < 20) {
            return false;
        }
        return !this.идёт(who) || this.где == null || this.где.method_1022(цель) > сдвиг;
    }

    public void отметить(BoryaEntity who) {
        this.послалВ = who.field_6012;
    }

    public void послал(BoryaEntity who, class_243 цель) {
        this.послалВ = who.field_6012;
        this.trip = who.trip();
        this.где = цель;
    }

    public boolean к(BoryaEntity who, class_2338 куда, class_243 цель, double сдвиг) {
        if (!this.пора(who, цель, сдвиг)) {
            return false;
        }
        boolean пошёл = who.sendTo(куда);
        this.послал(who, цель);
        return пошёл;
    }

    public void кТебе(BoryaEntity who, class_2338 куда, class_243 ты, double сдвиг) {
        if (!this.пора(who, ты, сдвиг)) {
            return;
        }
        if (!this.идёт(who) || !who.перецелиться(куда, false)) {
            who.sendTo(куда);
        }
        this.послал(who, ты);
    }
}

