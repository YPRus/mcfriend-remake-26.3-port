/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.food.Food;
import net.donila.friend.meter.Meter;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.donila.friend.task.Foe;
import net.donila.friend.task.Task;
import net.donila.friend.task.Поесть;
import net.minecraft.class_124;
import net.minecraft.class_1297;
import net.minecraft.class_1657;
import net.minecraft.class_1937;
import net.minecraft.class_2487;
import net.minecraft.class_2561;
import net.minecraft.class_3218;
import net.minecraft.class_3222;

public final class Голод {
    static final long ПРОСИТ_НЕ_ЧАЩЕ = 6000L;
    static final long ЖДАЛ_ДОЛЬШЕ = 2400L;
    public static final String ЖДАЛ_БЫСТРО = "голод_ждал_быстро";
    static final long ЖДАЛ_БЫСТРО_ТИКОВ = 400L;
    public static final String ПРОСИТ_БЫСТРО = "голод_просит_быстро";
    static final long ПРОСИТ_БЫСТРО_ТИКОВ = 500L;
    private long безТебяС = -1L;
    private boolean ждалТебя;
    public static final double СОВСЕМ = 2.0;
    static final int ТЕРЯЕТ_КАЖДЫЕ = 80;
    public static final String БЕЗ_ОБХОДА = "голод_без_обхода";
    public static final String БЕЗ_ЖРЕБИЯ = "голод_без_жребия";
    private long просилВ = -1L;
    private boolean сообщил;
    private boolean голоден;
    private boolean сразуПросит;
    private boolean ушёлСКнопки;
    private boolean поелСКнопки;
    private long обошёлВ = -1L;
    static final long ОБХОД_НЕ_ЧАЩЕ = 6000L;
    static final double ПОЕЛ_РЯДОМ = 8.0;
    private boolean некуда;
    private UUID ждётОт;
    private boolean ответилНет;
    private UUID кусочекОт;
    private long кусочекВ = -4611686018427387904L;
    private BoryaEntity.Подобрал кусочекДали;
    static final long КУСОЧЕК_ЖДЁТ = 600L;
    static final long КУСОЧЕК_НЕ_ЧАЩЕ = 1200L;
    private long виделДо = Long.MIN_VALUE;
    static final double ПОЛОСКА = 10.0;

    public void tick(BoryaEntity who) {
        class_1937 class_19372 = who.method_37908();
        if (!(class_19372 instanceof class_3218)) {
            return;
        }
        class_3218 мир = (class_3218)class_19372;
        BoryaEntity.Подобрал подобрал = who.подобрал();
        if (подобрал != null && подобрал.когда() > this.виделДо) {
            ArrayList<BoryaEntity.Подобрал> новое = new ArrayList<BoryaEntity.Подобрал>();
            for (BoryaEntity.Подобрал п : who.подобрано()) {
                if (п.когда() <= this.виделДо) continue;
                новое.add(п);
            }
            this.виделДо = подобрал.когда();
            this.дали(who, новое, мир.method_8510());
        }
        double сыт = who.meters().value("сытость");
        Meter сытость = who.meters().get("сытость");
        if (сытость != null) {
            сытость.speed(who.method_6113() ? 0.5 : 1.0);
        }
        if (сыт < 5.0) {
            if (!this.голоден) {
                this.голоден = true;
                this.сразуПросит = !who.method_5752().contains(БЕЗ_ЖРЕБИЯ) && who.method_59922().method_43048(10) == 0;
                this.поелСКнопки = false;
            }
            if (who.field_6012 % 20 == 0) {
                this.безТебя(who, мир);
            }
        } else {
            this.голоден = false;
            this.сразуПросит = false;
            this.обошёлВ = -1L;
            this.некуда = false;
            this.безТебяС = -1L;
            this.ждалТебя = false;
        }
        if (сыт >= 2.0) {
            this.сообщил = false;
        } else if (!this.сообщил && this.некуда && !who.погиб() && Поесть.выбрать(who, сыт).method_7960() && !(who.tasks().current() instanceof Поесть)) {
            this.сообщил = true;
            McFriend.LOGGER.info("Боря: голоден, сытость {}, еды не достать — в чат", (Object)String.format(Locale.ROOT, "%.1f", сыт));
            for (class_3222 ты : мир.method_8503().method_3760().method_14571()) {
                ты.method_7353((class_2561)class_2561.method_43471((String)"mcfriend.hungry").method_27692(class_124.field_1061), false);
            }
        }
        if (сыт <= 0.0 && who.method_5805() && !who.погиб() && !who.method_6113() && who.method_6032() > 1.0f && who.field_6012 % 80 == 0) {
            who.method_5643(who.method_48923().method_48825(), Math.min(1.0f, who.method_6032() - 1.0f));
        }
        if (this.поелСКнопки && !(who.tasks().current() instanceof Поесть)) {
            if (!who.switched("ходить за мной")) {
                this.поелСКнопки = false;
            } else {
                class_1657 ты = мир.method_8604(who.method_23317(), who.method_23318(), who.method_23321(), 8.0, кто -> !кто.method_7325() && кто.method_5805());
                if (ты != null && who.method_6057((class_1297)ты)) {
                    this.поелСКнопки = false;
                    Remark.сказать(who, Lines.ЕДА_ПОЕЛ, null);
                }
            }
        }
    }

    private void дали(BoryaEntity who, List<BoryaEntity.Подобрал> новое, long сейчас) {
        Поесть поесть;
        Task task;
        class_1657 от = null;
        ArrayList<BoryaEntity.Подобрал> еда = new ArrayList<BoryaEntity.Подобрал>();
        for (BoryaEntity.Подобрал подобрал : новое) {
            if (подобрал.от() == null || подобрал.от().method_7325() || !Поесть.можноИзРук(подобрал.что()) || от != null && подобрал.от() != от) continue;
            if (who.рыба().дело(подобрал)) {
                McFriend.LOGGER.info("Боря: {} — рыба в минуту после «сколько дашь рыбы», про еду молчу", (Object)подобрал.что().method_7964().getString());
                continue;
            }
            от = подобрал.от();
            еда.add(подобрал);
        }
        if (еда.isEmpty() || this.ждётОт != null || (task = who.tasks().current()) instanceof Поесть && (поесть = (Поесть)task).просит()) {
            return;
        }
        BoryaEntity.Подобрал первая = (BoryaEntity.Подобрал)еда.get(0);
        if (this.кусочекОт != null && this.кусочекОт.equals(от.method_5667()) && первая.когда() - this.кусочекВ <= 600L) {
            this.кусочекОт = null;
            this.кусочекДали = первая;
            McFriend.LOGGER.info("Боря: ты дал {} на «дашь откусить?» — съем сразу и спасибо", (Object)первая.что().method_7964().getString());
            return;
        }
        StringBuilder stringBuilder = new StringBuilder();
        double прибыло = 0.0;
        for (BoryaEntity.Подобрал подобрал : еда) {
            stringBuilder.append(stringBuilder.isEmpty() ? "" : ", ").append(подобрал.что().method_7947()).append(' ').append(подобрал.что().method_7964().getString());
            if (!Поесть.можноСамому(подобрал.что())) continue;
            прибыло += Food.restores(подобрал.что()) * (double)подобрал.что().method_7947();
        }
        if (who.злится() || who.method_6113() || who.вОбмороке() || Foe.рядомОпасно(who)) {
            McFriend.LOGGER.info("Боря: ты дал {} без просьбы — не до того, молча", (Object)stringBuilder);
            return;
        }
        double было = Поесть.запас(who) - прибыло;
        if (было < 10.0) {
            who.ответить(Lines.ЕДА_БЕЗ_ПРОСЬБЫ, от);
        } else if (было >= 30.0) {
            who.ответить(Lines.ЕДА_БЕЗ_ПРОСЬБЫ_МНОГО, от);
        }
        McFriend.LOGGER.info("Боря: ты дал {} без просьбы, еды у меня было на {} — {}", new Object[]{stringBuilder, String.format(Locale.ROOT, "%.1f", было), было < 10.0 ? "спасибо" : (было >= 30.0 ? "и так много" : "молча")});
    }

    boolean кусочекЖдёт(long сейчас) {
        return this.кусочекОт != null && сейчас - this.кусочекВ <= 600L;
    }

    boolean можноКусочек(long сейчас) {
        return сейчас - this.кусочекВ >= 1200L;
    }

    void кусочек(UUID кому, long сейчас) {
        this.кусочекОт = кому;
        this.кусочекВ = сейчас;
    }

    BoryaEntity.Подобрал кусочекДали() {
        return this.кусочекДали;
    }

    BoryaEntity.Подобрал взятьКусочек() {
        BoryaEntity.Подобрал п = this.кусочекДали;
        this.кусочекДали = null;
        return п;
    }

    boolean можноПросить(BoryaEntity who, long сейчас) {
        return this.просилВ < 0L || сейчас - this.просилВ >= (who.method_5752().contains(ПРОСИТ_БЫСТРО) ? 500L : 6000L);
    }

    private void безТебя(BoryaEntity who, class_3218 мир) {
        long сейчас = мир.method_8510();
        if (Поесть.рядом(who, мир) == null) {
            if (this.безТебяС < 0L) {
                this.безТебяС = сейчас;
            }
            return;
        }
        if (this.ждалБы(who, сейчас)) {
            this.ждалТебя = true;
            McFriend.LOGGER.info("Боря: голоден, тебя не было {} с, ты вернулся — попрошу «наконец-то!»", (Object)((сейчас - this.безТебяС) / 20L));
            Голод.безВышел(who);
        }
        this.безТебяС = -1L;
    }

    private static void безВышел(BoryaEntity who) {
        if (Lines.ШАХТА_ВЫШЕЛ.equals((Object)who.скажуКогдаПодойдёшь())) {
            who.скажуКогдаПодойдёшь(null, null, 0L);
        }
    }

    boolean ждалБы(BoryaEntity who, long сейчас) {
        return this.голоден && this.безТебяС >= 0L && сейчас - this.безТебяС >= (who.method_5752().contains(ЖДАЛ_БЫСТРО) ? 400L : 2400L);
    }

    boolean ждалТебя() {
        return this.ждалТебя;
    }

    void дождался(BoryaEntity who) {
        this.ждалТебя = false;
        this.безТебяС = -1L;
        Голод.безВышел(who);
    }

    void непросил() {
        this.просилВ = -1L;
    }

    void попросил(long сейчас) {
        this.просилВ = сейчас;
    }

    boolean сразуПросит() {
        return this.сразуПросит;
    }

    void некуда(boolean некуда) {
        this.некуда = некуда;
    }

    public boolean ждётОтвета() {
        return this.ждётОт != null;
    }

    public void ответНет(class_1657 ты) {
        if (this.ждётОт != null && this.ждётОт.equals(ты.method_5667())) {
            this.ответилНет = true;
        }
    }

    void ждать(UUID кого) {
        this.ждётОт = кого;
        this.ответилНет = false;
    }

    void неЖдать() {
        this.ждётОт = null;
        this.ответилНет = false;
    }

    boolean ответилНет() {
        return this.ответилНет;
    }

    boolean ушёлСКнопки() {
        return this.ушёлСКнопки;
    }

    void ушёлСКнопки(boolean ушёл) {
        this.ушёлСКнопки = ушёл;
    }

    void поелСКнопки(boolean поел) {
        this.поелСКнопки = поел;
    }

    boolean обошёлНедавно(long сейчас) {
        return this.обошёлВ >= 0L && сейчас - this.обошёлВ < 6000L;
    }

    void обошёл(long сейчас) {
        this.обошёлВ = сейчас;
    }

    public void save(class_2487 tag) {
        tag.method_10544("ГолодПросилВ", this.просилВ);
        tag.method_10556("ГолодСообщил", this.сообщил);
        tag.method_10544("ГолодБезТебяС", this.безТебяС);
        tag.method_10556("ГолодЖдалТебя", this.ждалТебя);
    }

    public void load(class_2487 tag, long сейчас) {
        this.просилВ = tag.method_10545("ГолодПросилВ") ? Math.min(tag.method_10537("ГолодПросилВ"), сейчас) : -1L;
        this.сообщил = tag.method_10577("ГолодСообщил");
        this.безТебяС = tag.method_10545("ГолодБезТебяС") && tag.method_10537("ГолодБезТебяС") >= 0L ? Math.min(tag.method_10537("ГолодБезТебяС"), сейчас) : -1L;
        this.ждалТебя = tag.method_10577("ГолодЖдалТебя");
    }
}

