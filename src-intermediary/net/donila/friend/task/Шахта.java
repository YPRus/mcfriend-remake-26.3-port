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
import net.minecraft.class_1297;
import net.minecraft.class_1301;
import net.minecraft.class_1657;
import net.minecraft.class_1937;
import net.minecraft.class_2338;
import net.minecraft.class_2487;
import net.minecraft.class_2561;
import net.minecraft.class_3218;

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
    private class_2338 вход;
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
        return who.method_37908().method_8510() < this.непроситьДо;
    }

    public void недавноОтказал(BoryaEntity who) {
        this.непроситьДо = who.method_37908().method_8510() + 6000L;
    }

    public void ответ(BoryaEntity who, boolean пошли) {
        if (this.сам.ждётОтветаВШахту()) {
            this.сам.ответ(who, пошли);
            return;
        }
        if (!this.ждётОтвета()) {
            return;
        }
        long сейчас = who.method_37908().method_8510();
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
        long сейчас = who.method_37908().method_8510();
        this.просится = false;
        this.ждётОтвета = false;
        this.непроситьДо = сейчас + 6000L;
        this.ждатьДо = сейчас + 600L;
        McFriend.LOGGER.info("Боря: просился — {}: как «Нет», {}; поднимаюсь, жду у входа; 5 минут не прошусь", (Object)почему, (Object)как);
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
        if (Lines.ШАХТА_ВЫШЕЛ.equals((Object)who.скажуКогдаПодойдёшь())) {
            who.скажуКогдаПодойдёшь(null, null, 0L);
        }
        McFriend.LOGGER.info("Боря: ты позвал «Иди за мной», а ты уже под землёй — иду к тебе, кнопка заперта, пока оба не выйдем");
    }

    public boolean тыНедоступен() {
        return this.нельзяЗаТобой() && !this.онГлубоко;
    }

    public boolean можноТуда(BoryaEntity who, class_2338 куда) {
        class_3218 мир;
        class_1937 class_19372;
        if (Теснота.подЗемлёй(who.method_37908(), who.method_24515()) && Теснота.подСталактитом(who.method_37908(), куда)) {
            return false;
        }
        if (this.онГлубоко || !((class_19372 = who.method_37908()) instanceof class_3218) || !Where.вШахте(мир = (class_3218)class_19372, куда)) {
            return true;
        }
        if (this.вместе || this.просится) {
            return true;
        }
        return this.онПодЗемлёй && !this.ниже(куда);
    }

    public boolean глубоко(BoryaEntity who) {
        class_1937 class_19372 = who.method_37908();
        if (!(class_19372 instanceof class_3218)) {
            return false;
        }
        class_3218 мир = (class_3218)class_19372;
        class_2338 я = who.method_24515();
        if (!Where.вШахте(мир, я)) {
            return false;
        }
        return this.вход != null ? this.ниже(я, 20) : Where.нижеРельефа(мир, я) >= 20;
    }

    private boolean ниже(class_2338 где) {
        return this.ниже(где, 15);
    }

    private boolean ниже(class_2338 где, int порог) {
        return this.вход != null && this.вход.method_10264() - где.method_10264() >= порог;
    }

    private static boolean наЗемле(class_3218 мир, class_1657 ты, class_2338 ноги) {
        int ниже = Where.нижеРельефа(мир, ноги);
        return ты.method_24828() && ниже <= 3 && ниже >= -2 && !Where.подКрышей(мир, ноги);
    }

    public class_2338 вход() {
        return this.вход;
    }

    public boolean можноПрыгнуть(BoryaEntity who) {
        return this.прыгнутьДо >= 0L && !this.внизу && who.method_37908().method_8510() <= this.прыгнутьДо;
    }

    public boolean онГлубоко() {
        return this.онГлубоко;
    }

    public boolean пораДомой(BoryaEntity who) {
        return this.нельзяЗаТобой() && who.method_37908().method_8510() >= this.ждатьДо;
    }

    public boolean ждётУВхода(BoryaEntity who) {
        return this.нельзяЗаТобой() && this.вход != null && !who.уДома() && (who.дом().дом() == null || !this.пораДомой(who));
    }

    public boolean встретить(BoryaEntity who) {
        return this.встретитьДо >= 0L && !this.внизу && who.method_37908().method_8510() <= this.встретитьДо;
    }

    public void tick(BoryaEntity who) {
        boolean другое;
        boolean глубоко;
        class_1657 ты;
        class_1937 class_19372;
        if (who.field_6012 % 10 != 0 || !((class_19372 = who.method_37908()) instanceof class_3218)) {
            return;
        }
        class_3218 мир = (class_3218)class_19372;
        this.сам.tick(who, this.вместе);
        if (!OpenSkills.шахта() && (this.вместе || this.просится)) {
            this.вместе = false;
            this.просится = false;
            this.ждётОтвета = false;
        }
        if ((ты = мир.method_8604(who.method_23317(), who.method_23318(), who.method_23321(), -1.0, кто -> class_1301.field_6155.test(кто) && кто.method_5805())) == null) {
            return;
        }
        class_2338 ноги = ты.method_24515();
        boolean подЗемлёй = Where.вШахте(мир, ноги) && !Шахта.вДоме(who, ноги);
        class_2338 я = who.method_24515();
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
                who.заМнойОтсюда(ты.method_24515(), мир.method_8510());
                McFriend.LOGGER.info("Боря: мы оба вышли из-под земли — «Иди за мной» снова можно выключить");
            }
            return;
        }
        boolean кнопка = Шахта.кнопка(who);
        int порог = OpenSkills.шахта() && !кнопка ? 10 : 15;
        boolean bl3 = глубоко = this.ниже(ноги, порог) || this.вход == null && Where.нижеРельефа(мир, ноги) >= 15 && (OpenSkills.шахта() && кнопка || !this.онПодЗемлёй);
        boolean bl4 = this.внизу ? !подЗемлёй : (другое = подЗемлёй && глубоко);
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
        if (this.встретитьДо >= 0L && (мир.method_8510() > this.встретитьДо || (double)ты.method_5739((class_1297)who) <= 5.0)) {
            this.встретитьДо = -1L;
        }
        if (this.прыгнутьДо >= 0L && (мир.method_8510() > this.прыгнутьДо || (double)ты.method_5739((class_1297)who) <= 60.0)) {
            this.прыгнутьДо = -1L;
        }
    }

    static boolean кнопка(BoryaEntity who) {
        return who.switched("ходить за мной") || who.дрова() != null && who.дрова().заМной || who.найдиЕды() != null && who.найдиЕдыЗаМной();
    }

    private static boolean вДоме(BoryaEntity who, class_2338 ноги) {
        HomeMemory.Дом дом = who.дом().дом();
        if (дом == null || ноги.method_10264() < дом.низ() - 2 || ноги.method_10264() > дом.верх() + 2) {
            return false;
        }
        float[] х = дом.углыX();
        float[] з = дом.углыZ();
        if (х == null || з == null || х.length == 0 || з.length == 0) {
            return Math.hypot((double)ноги.method_10263() - дом.x(), (double)ноги.method_10260() - дом.z()) <= 8.0;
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
        return (float)ноги.method_10263() >= лево - 2.0f && (float)ноги.method_10263() <= право + 2.0f && (float)ноги.method_10260() >= низ - 2.0f && (float)ноги.method_10260() <= верх + 2.0f;
    }

    private void спустилсяВместе(class_1657 ты) {
        this.вместе = true;
        this.встретитьДо = -1L;
        this.прыгнутьДо = -1L;
        McFriend.LOGGER.info("Боря: ты спустился под землю с «Иди за мной», {} — иду с тобой, кнопка заперта, пока оба не выйдем", (Object)ты.method_24515().method_23854());
    }

    private void спустился(BoryaEntity who, class_3218 мир, class_1657 ты) {
        long сейчас = мир.method_8510();
        double даль = ты.method_5739((class_1297)who);
        this.внизу = true;
        this.спустилсяВ = сейчас;
        this.встретитьДо = -1L;
        this.ждатьДо = даль <= 32.0 ? сейчас + 600L : -1L;
        this.рядомПриСпуске = даль <= 64.0;
        this.прыгнутьДо = -1L;
        if (Lines.ШАХТА_ВЫШЕЛ.equals((Object)who.скажуКогдаПодойдёшь())) {
            who.скажуКогдаПодойдёшь(null, null, 0L);
        }
        boolean домЕсть = who.дом().дом() != null;
        Task дело = who.tasks().current();
        boolean свободен = дело == null || дело instanceof NothingToDo || дело instanceof Follow || дело instanceof HomeIdle;
        boolean bl = this.занятПриСпуске = !свободен;
        if (OpenSkills.шахта()) {
            who.flip("ходить за мной", false);
            if (свободен && даль <= 32.0 && !who.method_6113() && !who.вОбмороке() && !Tiredness.безСил(who) && !who.злится() && сейчас >= this.непроситьДо) {
                this.просится = true;
                this.ждётОтвета = false;
                McFriend.LOGGER.info("Боря: ты спустился под землю, {}, ты в {} бл — навык шахты есть, кнопки нет: спускаюсь к тебе, попрошусь с тобой", (Object)ты.method_24515().method_23854(), (Object)String.format(Locale.ROOT, "%.0f", даль));
                return;
            }
            McFriend.LOGGER.info("Боря: ты спустился под землю, {}, ты в {} бл — навык шахты есть, кнопки нет: без тебя не иду, жду у входа {}", new Object[]{ты.method_24515().method_23854(), String.format(Locale.ROOT, "%.0f", даль), this.вход == null ? "?" : this.вход.method_23854()});
            return;
        }
        McFriend.LOGGER.info("Боря: ты спустился под землю, {}, ты в {} бл — навыка шахты нет, не лезу: {}", new Object[]{ты.method_24515().method_23854(), String.format(Locale.ROOT, "%.0f", даль), домЕсть ? "домой" : "жду у входа " + (this.вход == null ? "?" : this.вход.method_23854())});
        if (даль <= 64.0 && сейчас - this.оповестилВ >= 1200L) {
            this.оповестилВ = сейчас;
            ты.method_7353((class_2561)class_2561.method_43471((String)(Wood.отдастКогдаВылезешь(who) ? "mcfriend.follow.mine.wood" : "mcfriend.follow.mine")), false);
        }
        who.flip("ходить за мной", false);
        if (свободен && даль <= 32.0 && !who.method_6113()) {
            Remark.сказать(who, домЕсть ? Lines.ШАХТА_ДОМОЙ : Lines.ШАХТА_НЕ_ПОЛЕЗУ, null);
        }
    }

    private void вышел(BoryaEntity who, class_3218 мир, class_1657 ты) {
        long сейчас = мир.method_8510();
        long пробыл = сейчас - this.спустилсяВ;
        this.внизу = false;
        long l = this.прыгнутьДо = this.рядомПриСпуске || this.занятПриСпуске ? сейчас + 24000L : -1L;
        if (this.просится) {
            this.просится = false;
            this.ждётОтвета = false;
            this.непроситьДо = сейчас + 6000L;
            McFriend.LOGGER.info("Боря: просился, а ты вышел, не ответив — как «Нет»; 5 минут не прошусь");
        }
        McFriend.LOGGER.info("Боря: ты вышел из-под земли, {}, был внизу {} с, ты в {} бл", new Object[]{ты.method_24515().method_23854(), пробыл / 20L, String.format(Locale.ROOT, "%.0f", Float.valueOf(ты.method_5739((class_1297)who)))});
        if (пробыл >= 600L) {
            this.встретитьДо = сейчас + 24000L;
            if (who.дрова() == null && !who.голод().ждалБы(who, сейчас)) {
                who.скажуКогдаПодойдёшь(Lines.ШАХТА_ВЫШЕЛ, ты, 24000L);
            }
        }
    }

    public void save(class_2487 tag) {
        tag.method_10556("ШахтаВнизу", this.внизу);
        tag.method_10544("ШахтаСпустилсяВ", this.спустилсяВ);
        tag.method_10544("ШахтаЖдатьДо", this.ждатьДо);
        tag.method_10556("ШахтаРядомПриСпуске", this.рядомПриСпуске);
        tag.method_10556("ШахтаЗанятПриСпуске", this.занятПриСпуске);
        tag.method_10544("ШахтаПрыгнутьДо", this.прыгнутьДо);
        tag.method_10544("ШахтаВстретитьДо", this.встретитьДо);
        tag.method_10556("ШахтаВместе", this.вместе);
        tag.method_10556("ШахтаПросится", this.просится);
        tag.method_10556("ШахтаЖдётОтвета", this.ждётОтвета);
        tag.method_10544("ШахтаНеПроситьДо", this.непроситьДо);
        this.сам.save(tag);
        if (this.вход != null) {
            tag.method_10544("ШахтаВход", this.вход.method_10063());
        }
    }

    public void load(class_2487 tag) {
        this.внизу = tag.method_10577("ШахтаВнизу");
        this.спустилсяВ = tag.method_10537("ШахтаСпустилсяВ");
        this.ждатьДо = tag.method_10545("ШахтаЖдатьДо") ? tag.method_10537("ШахтаЖдатьДо") : -1L;
        this.рядомПриСпуске = tag.method_10577("ШахтаРядомПриСпуске");
        this.занятПриСпуске = tag.method_10577("ШахтаЗанятПриСпуске");
        this.прыгнутьДо = tag.method_10545("ШахтаПрыгнутьДо") ? tag.method_10537("ШахтаПрыгнутьДо") : -1L;
        this.встретитьДо = tag.method_10545("ШахтаВстретитьДо") ? tag.method_10537("ШахтаВстретитьДо") : -1L;
        this.вместе = tag.method_10577("ШахтаВместе");
        this.просится = tag.method_10577("ШахтаПросится");
        this.ждётОтвета = tag.method_10577("ШахтаЖдётОтвета");
        this.непроситьДо = tag.method_10545("ШахтаНеПроситьДо") ? tag.method_10537("ШахтаНеПроситьДо") : -1L;
        this.сам.load(tag);
        this.вход = tag.method_10545("ШахтаВход") ? class_2338.method_10092((long)tag.method_10537("ШахтаВход")) : null;
    }
}

