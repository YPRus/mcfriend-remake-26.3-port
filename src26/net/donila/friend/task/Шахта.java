/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import java.util.Locale;
import net.donila.friend.McFriend;
import net.donila.friend.diary.Where;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.home.HomeMemory;
import net.donila.friend.meter.Tiredness;
import net.donila.friend.skills.OpenSkills;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.donila.friend.task.Follow;
import net.donila.friend.task.HomeIdle;
import net.donila.friend.task.NothingToDo;
import net.donila.friend.task.Task;
import net.donila.friend.task.Wood;
import net.donila.friend.task.СамПросится;
import net.donila.friend.task.Теснота;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.network.chat.Component;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

public final class Шахта {
    private static final int КАЖДЫЕ = 10;
    private static final int СПУСТИЛСЯ_ЧЕРЕЗ = 2;
    private static final int ВЫШЕЛ_ЧЕРЕЗ = 6;
    private static final long ПОДОЖДАТЬ = 600L;
    public static final int ГЛУБЖЕ = 15;
    public static final int ГЛУБЖЕ_ПРОСИТСЯ = 10;
    public static final int ГЛУБОКО = 20;
    private static final int ЗЕМЛЯ_НЕ_НИЖЕ = 3;
    private static final int ЗЕМЛЯ_НЕ_ВЫШЕ = 2;
    private static final double ОПОВЕСТИТЬ_БЛИЖЕ = 64.0;
    private static final double СКАЗАТЬ_БЛИЖЕ = 32.0;
    private static final long ОПОВЕЩАТЬ_НЕ_ЧАЩЕ = 1200L;
    private static final long ДОЛГО = 600L;
    private static final long ВСТРЕТИТЬ_ПОМНИТ = 24000L;
    private boolean внизу;
    private boolean онПодЗемлёй;
    private boolean онГлубоко;
    private int подряд;
    private BlockPos вход;
    private long спустилсяВ;
    private long ждатьДо = -1L;
    private boolean рядомПриСпуске;
    private boolean занятПриСпуске;
    private long прыгнутьДо = -1L;
    private long оповестилВ = -4611686018427387904L;
    private long встретитьДо = -1L;
    private boolean вместе;
    private boolean просится;
    private boolean ждётОтвета;
    private long непроситьДо = -1L;
    public static final long НЕ_ПРОСИТЬ = 6000L;
    private final СамПросится сам = new СамПросится();
    private long ждётОтветаС = -1L;
    static final long НЕ_ОТВЕТИЛ_ЗА = 400L;

    public СамПросится сам() {
        return this.сам;
    }

    public boolean заперта() {
        return this.вместе;
    }

    public boolean нельзяЗаТобой() {
        return this.внизу;
    }

    public boolean просится() {
        return this.просится && this.внизу && OpenSkills.шахта();
    }

    public boolean ждётОтвета() {
        return this.просится() && this.ждётОтвета || this.сам.ждётОтветаВШахту();
    }

    public void попросился() {
        this.ждётОтвета = true;
        this.ждётОтветаС = -1L;
    }

    public boolean ждётДолго(long сейчас) {
        if (!this.ждётОтвета) {
            return false;
        }
        if (this.ждётОтветаС < 0L) {
            this.ждётОтветаС = сейчас;
        }
        return сейчас - this.ждётОтветаС >= 400L;
    }

    public void проситьСнова() {
        this.ждётОтвета = false;
    }

    public boolean непросит(BoryaEntity who) {
        return who.level().getGameTime() < this.непроситьДо;
    }

    public void недавноОтказал(BoryaEntity who) {
        this.непроситьДо = who.level().getGameTime() + 6000L;
    }

    public void ответ(BoryaEntity who, boolean пошли) {
        if (this.сам.ждётОтветаВШахту()) {
            this.сам.ответ(who, пошли);
            return;
        }
        if (!this.ждётОтвета()) {
            return;
        }
        long сейчас = who.level().getGameTime();
        this.просится = false;
        this.ждётОтвета = false;
        if (пошли) {
            this.позвал(who);
            who.flip("ходить за мной", true);
            Remark.сказать(who, Lines.ШАХТА_ПОШЛИ, null);
            McFriend.LOGGER.info("Боря: колесо — «Пошли»: иду с тобой в шахту, кнопка заперта, пока оба не выйдем");
            return;
        }
        this.непроситьДо = сейчас + 6000L;
        this.ждатьДо = сейчас + 600L;
        Remark.сказать(who, Lines.ШАХТА_НЕ_ВЗЯЛ, null);
        McFriend.LOGGER.info("Боря: колесо — «Нет»: поднимаюсь, жду у входа; 5 минут не прошусь");
    }

    public void промолчал(BoryaEntity who) {
        if (!this.просится) {
            return;
        }
        boolean сказал = Remark.сказать(who, Lines.ШАХТА_НЕ_ВЗЯЛ, null);
        this.отказ(who, "не ответил за 20 секунд", сказал ? "фраза, как на «Нет»" : "фразу сказать не вышло");
    }

    public void неОтветил(BoryaEntity who, String почему) {
        this.отказ(who, почему, "молча");
    }

    private void отказ(BoryaEntity who, String почему, String как) {
        if (!this.просится) {
            return;
        }
        long сейчас = who.level().getGameTime();
        this.просится = false;
        this.ждётОтвета = false;
        this.непроситьДо = сейчас + 6000L;
        this.ждатьДо = сейчас + 600L;
        McFriend.LOGGER.info("Боря: просился — {}: как «Нет», {}; поднимаюсь, жду у входа; 5 минут не прошусь", почему, как);
    }

    public void позвал(BoryaEntity who) {
        if (!this.внизу || !OpenSkills.шахта()) {
            return;
        }
        this.внизу = false;
        this.вместе = true;
        this.просится = false;
        this.ждётОтвета = false;
        this.подряд = 0;
        this.ждатьДо = -1L;
        this.встретитьДо = -1L;
        this.прыгнутьДо = -1L;
        if (Lines.ШАХТА_ВЫШЕЛ.equals(who.скажуКогдаПодойдёшь())) {
            who.скажуКогдаПодойдёшь(null, null, 0L);
        }
        McFriend.LOGGER.info("Боря: ты позвал «Иди за мной», а ты уже под землёй — иду к тебе, кнопка заперта, пока оба не выйдем");
    }

    public boolean тыНедоступен() {
        return this.нельзяЗаТобой() && !this.онГлубоко;
    }

    public boolean можноТуда(BoryaEntity who, BlockPos куда) {
        ServerLevel мир;
        Level Level;
        if (Теснота.подЗемлёй(who.level(), who.blockPosition()) && Теснота.подСталактитом(who.level(), куда)) {
            return false;
        }
        if (this.онГлубоко || !((Level = who.level()) instanceof ServerLevel) || !Where.вШахте(мир = (ServerLevel)Level, куда)) {
            return true;
        }
        if (this.вместе || this.просится) {
            return true;
        }
        return this.онПодЗемлёй && !this.ниже(куда);
    }

    public boolean глубоко(BoryaEntity who) {
        Level Level = who.level();
        if (!(Level instanceof ServerLevel)) {
            return false;
        }
        ServerLevel мир = (ServerLevel)Level;
        BlockPos я = who.blockPosition();
        if (!Where.вШахте(мир, я)) {
            return false;
        }
        return this.вход != null ? this.ниже(я, 20) : Where.нижеРельефа(мир, я) >= 20;
    }

    private boolean ниже(BlockPos где) {
        return this.ниже(где, 15);
    }

    private boolean ниже(BlockPos где, int порог) {
        return this.вход != null && this.вход.getY() - где.getY() >= порог;
    }

    private static boolean наЗемле(ServerLevel мир, Player ты, BlockPos ноги) {
        int ниже = Where.нижеРельефа(мир, ноги);
        return ты.onGround() && ниже <= 3 && ниже >= -2 && !Where.подКрышей(мир, ноги);
    }

    public BlockPos вход() {
        return this.вход;
    }

    public boolean можноПрыгнуть(BoryaEntity who) {
        return this.прыгнутьДо >= 0L && !this.внизу && who.level().getGameTime() <= this.прыгнутьДо;
    }

    public boolean онГлубоко() {
        return this.онГлубоко;
    }

    public boolean пораДомой(BoryaEntity who) {
        return this.нельзяЗаТобой() && who.level().getGameTime() >= this.ждатьДо;
    }

    public boolean ждётУВхода(BoryaEntity who) {
        return this.нельзяЗаТобой() && this.вход != null && !who.уДома() && (who.дом().дом() == null || !this.пораДомой(who));
    }

    public boolean встретить(BoryaEntity who) {
        return this.встретитьДо >= 0L && !this.внизу && who.level().getGameTime() <= this.встретитьДо;
    }

    public void tick(BoryaEntity who) {
        boolean другое;
        boolean глубоко;
        Player ты;
        Level Level;
        if (who.tickCount % 10 != 0 || !((Level = who.level()) instanceof ServerLevel)) {
            return;
        }
        ServerLevel мир = (ServerLevel)Level;
        this.сам.tick(who, this.вместе);
        if (!OpenSkills.шахта() && (this.вместе || this.просится)) {
            this.вместе = false;
            this.просится = false;
            this.ждётОтвета = false;
        }
        if ((ты = мир.getNearestPlayer(who.getX(), who.getY(), who.getZ(), -1.0, кто -> EntitySelector.NO_SPECTATORS.test(кто) && кто.isAlive())) == null) {
            return;
        }
        BlockPos ноги = ты.blockPosition();
        boolean подЗемлёй = Where.вШахте(мир, ноги) && !Шахта.вДоме(who, ноги);
        BlockPos я = who.blockPosition();
        this.онПодЗемлёй = Where.вШахте(мир, я);
        boolean bl = this.онГлубоко = this.онПодЗемлёй && this.ниже(я);
        if (!подЗемлёй && Шахта.наЗемле(мир, ты, ноги)) {
            this.вход = ноги;
        }
        if (this.вместе) {
            boolean оба;
            boolean bl2 = оба = !подЗемлёй && (!this.онПодЗемлёй || Шахта.вДоме(who, я));
            if (!оба) {
                this.подряд = 0;
            } else if (++this.подряд >= 6) {
                this.подряд = 0;
                this.вместе = false;
                who.заМнойОтсюда(ты.blockPosition(), мир.getGameTime());
                McFriend.LOGGER.info("Боря: мы оба вышли из-под земли — «Иди за мной» снова можно выключить");
            }
            return;
        }
        boolean кнопка = Шахта.кнопка(who);
        int порог = OpenSkills.шахта() && !кнопка ? 10 : 15;
        boolean bl3 = глубоко = this.ниже(ноги, порог) || this.вход == null && Where.нижеРельефа(мир, ноги) >= 15 && (OpenSkills.шахта() && кнопка || !this.онПодЗемлёй);
        другое = this.внизу ? !подЗемлёй : подЗемлёй && глубоко;
        if (!другое) {
            this.подряд = 0;
        } else if (++this.подряд >= (this.внизу ? 6 : 2)) {
            this.подряд = 0;
            if (this.внизу) {
                this.вышел(who, мир, ты);
            } else if (OpenSkills.шахта() && кнопка) {
                this.спустилсяВместе(ты);
            } else {
                this.спустился(who, мир, ты);
            }
        }
        if (this.внизу && who.switched("ходить за мной")) {
            who.flip("ходить за мной", false);
        }
        if (this.встретитьДо >= 0L && (мир.getGameTime() > this.встретитьДо || (double)ты.distanceTo((Entity)who) <= 5.0)) {
            this.встретитьДо = -1L;
        }
        if (this.прыгнутьДо >= 0L && (мир.getGameTime() > this.прыгнутьДо || (double)ты.distanceTo((Entity)who) <= 60.0)) {
            this.прыгнутьДо = -1L;
        }
    }

    static boolean кнопка(BoryaEntity who) {
        return who.switched("ходить за мной") || who.дрова() != null && who.дрова().заМной || who.найдиЕды() != null && who.найдиЕдыЗаМной();
    }

    private static boolean вДоме(BoryaEntity who, BlockPos ноги) {
        HomeMemory.Дом дом = who.дом().дом();
        if (дом == null || ноги.getY() < дом.низ() - 2 || ноги.getY() > дом.верх() + 2) {
            return false;
        }
        float[] х = дом.углыX();
        float[] з = дом.углыZ();
        if (х == null || з == null || х.length == 0 || з.length == 0) {
            return Math.hypot((double)ноги.getX() - дом.x(), (double)ноги.getZ() - дом.z()) <= 8.0;
        }
        float лево = Float.MAX_VALUE;
        float право = -3.4028235E38f;
        float низ = Float.MAX_VALUE;
        float верх = -3.4028235E38f;
        for (float к : х) {
            лево = Math.min(лево, к);
            право = Math.max(право, к);
        }
        for (float к : з) {
            низ = Math.min(низ, к);
            верх = Math.max(верх, к);
        }
        return (float)ноги.getX() >= лево - 2.0f && (float)ноги.getX() <= право + 2.0f && (float)ноги.getZ() >= низ - 2.0f && (float)ноги.getZ() <= верх + 2.0f;
    }

    private void спустилсяВместе(Player ты) {
        this.вместе = true;
        this.встретитьДо = -1L;
        this.прыгнутьДо = -1L;
        McFriend.LOGGER.info("Боря: ты спустился под землю с «Иди за мной», {} — иду с тобой, кнопка заперта, пока оба не выйдем", ты.blockPosition().toShortString());
    }

    private void спустился(BoryaEntity who, ServerLevel мир, Player ты) {
        long сейчас = мир.getGameTime();
        double даль = ты.distanceTo((Entity)who);
        this.внизу = true;
        this.спустилсяВ = сейчас;
        this.встретитьДо = -1L;
        this.ждатьДо = даль <= 32.0 ? сейчас + 600L : -1L;
        this.рядомПриСпуске = даль <= 64.0;
        this.прыгнутьДо = -1L;
        if (Lines.ШАХТА_ВЫШЕЛ.equals(who.скажуКогдаПодойдёшь())) {
            who.скажуКогдаПодойдёшь(null, null, 0L);
        }
        boolean домЕсть = who.дом().дом() != null;
        Task дело = who.tasks().current();
        boolean свободен = дело == null || дело instanceof NothingToDo || дело instanceof Follow || дело instanceof HomeIdle;
        boolean bl = this.занятПриСпуске = !свободен;
        if (OpenSkills.шахта()) {
            who.flip("ходить за мной", false);
            if (свободен && даль <= 32.0 && !who.isSleeping() && !who.вОбмороке() && !Tiredness.безСил(who) && !who.злится() && сейчас >= this.непроситьДо) {
                this.просится = true;
                this.ждётОтвета = false;
                McFriend.LOGGER.info("Боря: ты спустился под землю, {}, ты в {} бл — навык шахты есть, кнопки нет: спускаюсь к тебе, попрошусь с тобой", ты.blockPosition().toShortString(), String.format(Locale.ROOT, "%.0f", даль));
                return;
            }
            McFriend.LOGGER.info("Боря: ты спустился под землю, {}, ты в {} бл — навык шахты есть, кнопки нет: без тебя не иду, жду у входа {}", new Object[]{ты.blockPosition().toShortString(), String.format(Locale.ROOT, "%.0f", даль), this.вход == null ? "?" : this.вход.toShortString()});
            return;
        }
        McFriend.LOGGER.info("Боря: ты спустился под землю, {}, ты в {} бл — навыка шахты нет, не лезу: {}", new Object[]{ты.blockPosition().toShortString(), String.format(Locale.ROOT, "%.0f", даль), домЕсть ? "домой" : "жду у входа " + (this.вход == null ? "?" : this.вход.toShortString())});
        if (даль <= 64.0 && сейчас - this.оповестилВ >= 1200L) {
            this.оповестилВ = сейчас;
            ты.sendSystemMessage((Component)Component.translatable((String)(Wood.отдастКогдаВылезешь(who) ? "mcfriend.follow.mine.wood" : "mcfriend.follow.mine")));
        }
        who.flip("ходить за мной", false);
        if (свободен && даль <= 32.0 && !who.isSleeping()) {
            Remark.сказать(who, домЕсть ? Lines.ШАХТА_ДОМОЙ : Lines.ШАХТА_НЕ_ПОЛЕЗУ, null);
        }
    }

    private void вышел(BoryaEntity who, ServerLevel мир, Player ты) {
        long сейчас = мир.getGameTime();
        long пробыл = сейчас - this.спустилсяВ;
        this.внизу = false;
        long l = this.прыгнутьДо = this.рядомПриСпуске || this.занятПриСпуске ? сейчас + 24000L : -1L;
        if (this.просится) {
            this.просится = false;
            this.ждётОтвета = false;
            this.непроситьДо = сейчас + 6000L;
            McFriend.LOGGER.info("Боря: просился, а ты вышел, не ответив — как «Нет»; 5 минут не прошусь");
        }
        McFriend.LOGGER.info("Боря: ты вышел из-под земли, {}, был внизу {} с, ты в {} бл", new Object[]{ты.blockPosition().toShortString(), пробыл / 20L, String.format(Locale.ROOT, "%.0f", Float.valueOf(ты.distanceTo((Entity)who)))});
        if (пробыл >= 600L) {
            this.встретитьДо = сейчас + 24000L;
            if (who.дрова() == null && !who.голод().ждалБы(who, сейчас)) {
                who.скажуКогдаПодойдёшь(Lines.ШАХТА_ВЫШЕЛ, ты, 24000L);
            }
        }
    }

    public void save(CompoundTag tag) {
        tag.putBoolean("ШахтаВнизу", this.внизу);
        tag.putLong("ШахтаСпустилсяВ", this.спустилсяВ);
        tag.putLong("ШахтаЖдатьДо", this.ждатьДо);
        tag.putBoolean("ШахтаРядомПриСпуске", this.рядомПриСпуске);
        tag.putBoolean("ШахтаЗанятПриСпуске", this.занятПриСпуске);
        tag.putLong("ШахтаПрыгнутьДо", this.прыгнутьДо);
        tag.putLong("ШахтаВстретитьДо", this.встретитьДо);
        tag.putBoolean("ШахтаВместе", this.вместе);
        tag.putBoolean("ШахтаПросится", this.просится);
        tag.putBoolean("ШахтаЖдётОтвета", this.ждётОтвета);
        tag.putLong("ШахтаНеПроситьДо", this.непроситьДо);
        this.сам.save(tag);
        if (this.вход != null) {
            tag.putLong("ШахтаВход", this.вход.asLong());
        }
    }

    public void load(CompoundTag tag) {
        this.внизу = tag.getBooleanOr("ШахтаВнизу", false);
        this.спустилсяВ = tag.getLongOr("ШахтаСпустилсяВ", 0L);
        this.ждатьДо = tag.contains("ШахтаЖдатьДо") ? tag.getLongOr("ШахтаЖдатьДо", 0L) : -1L;
        this.рядомПриСпуске = tag.getBooleanOr("ШахтаРядомПриСпуске", false);
        this.занятПриСпуске = tag.getBooleanOr("ШахтаЗанятПриСпуске", false);
        this.прыгнутьДо = tag.contains("ШахтаПрыгнутьДо") ? tag.getLongOr("ШахтаПрыгнутьДо", 0L) : -1L;
        this.встретитьДо = tag.contains("ШахтаВстретитьДо") ? tag.getLongOr("ШахтаВстретитьДо", 0L) : -1L;
        this.вместе = tag.getBooleanOr("ШахтаВместе", false);
        this.просится = tag.getBooleanOr("ШахтаПросится", false);
        this.ждётОтвета = tag.getBooleanOr("ШахтаЖдётОтвета", false);
        this.непроситьДо = tag.contains("ШахтаНеПроситьДо") ? tag.getLongOr("ШахтаНеПроситьДо", 0L) : -1L;
        this.сам.load(tag);
        this.вход = tag.contains("ШахтаВход") ? BlockPos.of((long)tag.getLongOr("ШахтаВход", 0L)) : null;
    }
}

