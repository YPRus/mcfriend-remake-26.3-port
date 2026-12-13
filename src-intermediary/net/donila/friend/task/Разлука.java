/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.donila.friend.task.Sights;
import net.minecraft.class_1297;
import net.minecraft.class_1301;
import net.minecraft.class_1657;
import net.minecraft.class_2487;

public final class Разлука {
    static final double ВРОЗЬ = 60.0;
    static final long ДОЛГО = 12000L;
    static final double ВСТРЕТИЛИСЬ = 8.0;
    static final long ЖДАТЬ_ВСТРЕЧИ = 3600L;
    static final int РАЗ_В = 20;
    private long врозь;
    private long рядомС = -1L;

    public long врозь() {
        return this.врозь;
    }

    public void врозь(long тиков) {
        this.врозь = тиков;
        this.рядомС = -1L;
    }

    public void tick(BoryaEntity who) {
        if (who.method_37908().method_8608() || who.field_6012 % 20 != 0) {
            return;
        }
        class_1657 ты = who.method_37908().method_8604(who.method_23317(), who.method_23318(), who.method_23321(), -1.0, кто -> class_1301.field_6155.test(кто) && кто.method_5805());
        if (ты == null) {
            return;
        }
        double даль = who.method_5739((class_1297)ты);
        long сейчас = who.method_37908().method_8510();
        if (даль > 60.0) {
            this.рядомС = -1L;
            if (!Разлука.ждёт(who)) {
                this.врозь += 20L;
            }
            return;
        }
        if (this.врозь < 12000L) {
            this.врозь = 0L;
            this.рядомС = -1L;
            return;
        }
        if (this.рядомС < 0L) {
            this.рядомС = сейчас;
        }
        if (даль <= 8.0 && !who.method_6113() && !who.вОбмороке() && Sights.видитТебя((class_1297)who, (class_1297)ты)) {
            long минут = this.врозь / 1200L;
            if (Remark.сказать(who, Lines.ДОЛГИЙ_ПУТЬ, null)) {
                McFriend.LOGGER.info("Боря: долго шёл к тебе — {} мин врозь, дошёл: радуюсь", (Object)минут);
                this.врозь = 0L;
                this.рядомС = -1L;
            }
            return;
        }
        if (сейчас - this.рядомС > 3600L) {
            McFriend.LOGGER.info("Боря: долгая разлука — пришёл ближе {} бл, а встречи нет 3 мин: забыл", (Object)60);
            this.врозь = 0L;
            this.рядомС = -1L;
        }
    }

    static boolean ждёт(BoryaEntity who) {
        return who.уДома() || who.шахта().нельзяЗаТобой() || who.method_6113();
    }

    public void save(class_2487 tag) {
        tag.method_10544("РазлукаВрозь", this.врозь);
    }

    public void load(class_2487 tag) {
        this.врозь = tag.method_10537("РазлукаВрозь");
        this.рядомС = -1L;
    }
}

