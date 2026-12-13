/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.donila.friend.task.Sights;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.EntitySelector;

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
        if (who.level().isClientSide() || who.tickCount % 20 != 0) {
            return;
        }
        Player ты = who.level().getNearestPlayer(who.getX(), who.getY(), who.getZ(), -1.0, кто -> EntitySelector.NO_SPECTATORS.test(кто) && кто.isAlive());
        if (ты == null) {
            return;
        }
        double даль = who.distanceTo((Entity)ты);
        long сейчас = who.level().getGameTime();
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
        if (даль <= 8.0 && !who.isSleeping() && !who.вОбмороке() && Sights.видитТебя((Entity)who, (Entity)ты)) {
            long минут = this.врозь / 1200L;
            if (Remark.сказать(who, Lines.ДОЛГИЙ_ПУТЬ, null)) {
                McFriend.LOGGER.info("Боря: долго шёл к тебе — {} мин врозь, дошёл: радуюсь", минут);
                this.врозь = 0L;
                this.рядомС = -1L;
            }
            return;
        }
        if (сейчас - this.рядомС > 3600L) {
            McFriend.LOGGER.info("Боря: долгая разлука — пришёл ближе {} бл, а встречи нет 3 мин: забыл", 60);
            this.врозь = 0L;
            this.рядомС = -1L;
        }
    }

    static boolean ждёт(BoryaEntity who) {
        return who.уДома() || who.шахта().нельзяЗаТобой() || who.isSleeping();
    }

    public void save(CompoundTag tag) {
        tag.putLong("РазлукаВрозь", this.врозь);
    }

    public void load(CompoundTag tag) {
        this.врозь = tag.getLongOr("РазлукаВрозь", 0L);
        this.рядомС = -1L;
    }
}

