/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import it.unimi.dsi.fastutil.longs.LongArrayList;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.perception.Ears;
import net.minecraft.class_1297;
import net.minecraft.class_1657;
import net.minecraft.class_243;
import net.minecraft.class_5712;
import net.minecraft.class_6880;

final class Следит {
    static final double БЛИЖЕ = 10.0;
    static final int ВЕРХ_ОТ = 160;
    static final int ВЕРХ_ДО = 300;
    static final int ТЫ_ВСТАЛ = 40;
    static final int НА_БЛОК = 30;
    static final int ПЕРЕВОДИТ_ЧЕРЕЗ = 10;
    static final int БЛОКОВ = 3;
    static final int БЛОКОВ_ЗА = 200;
    static final int ВСТАЁТ = 80;
    static final double ДВИЖЕШЬСЯ = 0.03;
    static final int ВИДНО_КАЖДЫЕ = 10;
    private int копилка;
    private int верх;
    private boolean надоело;
    private long былТик = -1L;
    private class_243 тыБыл;
    private long двигалсяВ = -4611686018427387904L;
    private class_243 блок;
    private long блокВ = -4611686018427387904L;
    private long перевёлВ = -4611686018427387904L;
    private final LongArrayList блоки = new LongArrayList();
    private boolean видно;
    private boolean смотрит;
    private boolean присел;
    private boolean сел;

    Следит() {
    }

    boolean занят() {
        return this.смотрит;
    }

    boolean присел() {
        return this.присел;
    }

    boolean сел() {
        boolean был = this.сел;
        this.сел = false;
        return был;
    }

    void tick(BoryaEntity who, class_1657 ты, boolean можно, boolean глазаМои) {
        boolean наТебя;
        boolean рядом;
        Ears.Звук звук;
        long сейчас = who.method_37908().method_8510();
        if (this.былТик >= 0L && сейчас - this.былТик > 1L) {
            this.убыло((int)Math.min(сейчас - this.былТик - 1L, Integer.MAX_VALUE));
        }
        this.былТик = сейчас;
        while ((звук = who.уши().взять(сейчас, з -> Следит.твойБлок(who, з))) != null) {
            this.блокВ = сейчас;
            this.блоки.add(сейчас);
            if (сейчас - this.перевёлВ < 10L) continue;
            this.блок = звук.где();
            this.перевёлВ = сейчас;
        }
        while (!this.блоки.isEmpty() && сейчас - this.блоки.getLong(0) > 200L) {
            this.блоки.removeLong(0);
        }
        if (ты != null) {
            if (this.тыБыл != null && ты.method_19538().method_1025(this.тыБыл) > 9.0E-4) {
                this.двигалсяВ = сейчас;
            }
            this.тыБыл = ты.method_19538();
        }
        boolean bl = рядом = ты != null && !ты.method_7325() && (double)ты.method_5739((class_1297)who) <= 10.0;
        if (!рядом) {
            this.видно = false;
        } else if (who.field_6012 % 10 == 0) {
            this.видно = who.method_6057((class_1297)ты);
        }
        boolean наБлок = сейчас - this.блокВ < 30L;
        boolean работаешь = сейчас - this.блокВ < 80L && (this.присел || this.блоки.size() >= 3);
        boolean bl2 = наТебя = рядом && this.видно && сейчас - this.двигалсяВ < 40L;
        if (!можно || this.надоело || !наБлок && !работаешь && !наТебя) {
            this.перестать(who, глазаМои);
            this.убыло(1);
            return;
        }
        if (this.верх == 0) {
            this.верх = 160 + who.method_59922().method_43048(141);
        }
        if (++this.копилка >= this.верх) {
            this.надоело = true;
            this.блоки.clear();
            this.перестать(who, глазаМои);
            McFriend.LOGGER.info("Боря: насмотрелся на тебя за {} с, занимаюсь своим", (Object)(this.копилка / 20));
            return;
        }
        if (!this.смотрит) {
            McFriend.LOGGER.info("Боря: слежу за тобой — {}", (Object)(наБлок ? "твой блок" : (работаешь ? "ты строишь" : "ты бегаешь рядом")));
        }
        this.смотрит = true;
        if (работаешь != this.присел) {
            this.присел = работаешь;
            this.сел = работаешь;
            who.присесть(работаешь);
            McFriend.LOGGER.info("Боря: {}", (Object)(работаешь ? "присел смотреть, как ты строишь" : "встал: ты больше не строишь"));
        }
        if (наБлок || ты == null) {
            who.eyes().смотреть(this.блок, false);
        } else {
            who.eyes().смотреть((class_1297)ты);
        }
    }

    private void убыло(int сколько) {
        this.копилка = Math.max(0, this.копилка - сколько);
        if (this.копилка == 0) {
            this.надоело = false;
            this.верх = 0;
        }
    }

    private void перестать(BoryaEntity who, boolean глазаМои) {
        if (this.смотрит && глазаМои) {
            who.eyes().отпустить();
        }
        if (this.присел) {
            who.присесть(false);
        }
        this.смотрит = false;
        this.присел = false;
    }

    void кончил() {
        this.смотрит = false;
        this.присел = false;
    }

    private static boolean твойБлок(BoryaEntity who, Ears.Звук з) {
        return з.кто() instanceof class_1657 && (з.это((class_6880.class_6883<class_5712>)class_5712.field_28164) || з.это((class_6880.class_6883<class_5712>)class_5712.field_28165)) && з.где().method_1022(who.method_33571()) <= 10.0;
    }
}

