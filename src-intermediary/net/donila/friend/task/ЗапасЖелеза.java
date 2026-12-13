/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.home.HomeMemory;
import net.donila.friend.talk.Lines;
import net.donila.friend.task.ДелаетВещи;
import net.donila.friend.task.ДеревянныеВещи;
import net.donila.friend.task.ЖелезныеВещи;
import net.donila.friend.task.ЗапасДерева;
import net.donila.friend.task.Печка;
import net.minecraft.class_1297;
import net.minecraft.class_1542;
import net.minecraft.class_1657;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_1935;
import net.minecraft.class_1937;
import net.minecraft.class_2338;
import net.minecraft.class_238;
import net.minecraft.class_2487;
import net.minecraft.class_2561;
import net.minecraft.class_2609;
import net.minecraft.class_2960;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
import net.minecraft.class_7923;

public final class ЗапасЖелеза {
    static final int СЧИТАТЬ = 20;
    static final int ВЕРНИ_ЖДЁТ = 200;
    static final long ДУЕТСЯ = 1200L;
    private ЖелезныеВещи.Расклад расклад = new ЖелезныеВещи.Расклад();
    private long раскладВ = -4611686018427387904L;
    private int вОкне;
    private boolean просил;
    private int просилНужно;
    private boolean просилКамень;
    private class_2338 печка;
    private boolean уличная;
    boolean ставитПечку;
    private class_2338 плавит;
    private int положил;
    private int забрал;
    private int чужого;
    private class_1792 топливо = class_1802.field_8162;
    private int былоРуды = -1;
    private int былоСлитков;
    private int былоТоплива;
    private class_1792 былоТопливо = class_1802.field_8162;
    private boolean сказалУПечки;
    private int долг;
    private Что долгЧто = Что.СЛИТКИ;
    private UUID долгКто;
    private class_1792 долгВещь = class_1802.field_8162;
    private int топливаЗабрали;
    private UUID топливоКто;
    private class_2338 сломана;
    private boolean сломанаСвоя;
    private UUID сломалКто;
    private int сЗемли;
    private int сЗемлиТоплива;
    private int сЗемлиБыло;
    private long виделДо = Long.MIN_VALUE;

    public ЖелезныеВещи.Расклад расклад(BoryaEntity who, class_3218 мир) {
        long сейчас = мир.method_8510();
        if (сейчас - this.раскладВ >= 20L || сейчас < this.раскладВ) {
            this.раскладВ = сейчас;
            this.расклад = ЖелезныеВещи.посчитать(who, мир);
        }
        return this.расклад;
    }

    public void пересчитать() {
        this.раскладВ = -4611686018427387904L;
    }

    public boolean нужноЖелезное() {
        return this.расклад.нужно > 0;
    }

    public int вОкне() {
        return this.вОкне;
    }

    boolean просил() {
        return this.просил && this.расклад.нужно <= this.просилНужно;
    }

    void попросил() {
        this.просил = true;
        this.просилНужно = this.расклад.нужно;
    }

    boolean просилКамень() {
        return this.просилКамень;
    }

    void попросилКамень() {
        this.просилКамень = true;
    }

    boolean каменьНаПечку(BoryaEntity who, class_3218 мир, BoryaEntity.Подобрал п) {
        if (!this.просилКамень || п == null || п.от() == null || !ДеревянныеВещи.камень(п.что()) || Печка.вМешке(who)) {
            return false;
        }
        if (ЗапасДерева.камняНеХватало(who, п, who.запасДерева().нужны())) {
            return false;
        }
        int разом = 0;
        for (BoryaEntity.Подобрал д : who.подобрано()) {
            if (д.когда() != п.когда() || д.от() == null || !ДеревянныеВещи.камень(д.что())) continue;
            разом += д.что().method_7947();
        }
        return Math.max(0, ДеревянныеВещи.камняУНего(who) - разом) < 8 && this.печкуДелать(who, мир);
    }

    private boolean печкуДелать(BoryaEntity who, class_3218 мир) {
        HomeMemory.Дом дом = who.дом().дом();
        if (дом == null) {
            return false;
        }
        return ДелаетВещи.плавить(ЖелезныеВещи.посчитать(who, мир)) > 0 && Печка.выбрать(who, мир, class_2338.method_49637((double)дом.x(), (double)дом.низ(), (double)дом.z())) == null;
    }

    public class_2338 печка() {
        return this.печка;
    }

    void печка(class_2338 где, boolean наУлице) {
        this.печка = где == null ? null : где.method_10062();
        this.уличная = где != null && наУлице;
    }

    boolean уличная() {
        return this.печка != null && this.уличная;
    }

    public class_2338 плавит() {
        return this.плавит;
    }

    public int моёВПечке() {
        return this.плавит == null ? 0 : Math.max(0, this.положил - this.забрал);
    }

    boolean сказалУПечки() {
        return this.сказалУПечки;
    }

    void сказалУПечки(boolean да) {
        this.сказалУПечки = да;
    }

    void начать(class_3218 мир, class_2338 где) {
        this.плавит = где.method_10062();
        this.положил = 0;
        this.забрал = 0;
        this.чужого = 0;
        this.сказалУПечки = false;
        this.топливаЗабрали = 0;
        this.снять(мир);
        McFriend.LOGGER.info("Боря: железо — плавлю в печке {}", (Object)где.method_23854());
    }

    void положилРуды(class_3218 мир, int сколько) {
        this.положил += сколько;
        this.снять(мир);
        this.пересчитать();
    }

    void положилТопливо(class_3218 мир, class_1792 что) {
        this.топливо = что;
        this.снять(мир);
    }

    void забралСлитки(class_3218 мир, int сколько) {
        this.забрал += сколько;
        this.снять(мир);
        this.пересчитать();
        if (this.моёВПечке() <= 0 && this.долг <= 0) {
            this.кончить();
        }
    }

    void кончить() {
        if (this.плавит != null) {
            McFriend.LOGGER.info("Боря: железо — плавка в {} кончена (положил {}, забрал {})", new Object[]{this.плавит.method_23854(), this.положил, this.забрал});
        }
        this.плавит = null;
        this.положил = 0;
        this.забрал = 0;
        this.чужого = 0;
        this.былоРуды = -1;
        this.сказалУПечки = false;
        this.топливаЗабрали = 0;
        this.пересчитать();
    }

    private void снять(class_3218 мир) {
        class_2609 печь;
        class_2609 class_26092 = печь = this.плавит == null ? null : Печка.тут(мир, this.плавит);
        if (печь == null) {
            this.былоРуды = -1;
            return;
        }
        this.былоРуды = Печка.руды(печь);
        this.былоСлитков = Печка.слитков(печь);
        this.былоТоплива = печь.method_5438(1).method_7947();
        this.былоТопливо = печь.method_5438(1).method_7909();
    }

    public int долг() {
        return this.долг;
    }

    Что долгЧто() {
        return this.долгЧто;
    }

    class_1657 должник(class_3218 мир) {
        return this.долгКто == null ? null : мир.method_18470(this.долгКто);
    }

    class_2960 фразаВерни() {
        return switch (this.долгЧто.ordinal()) {
            default -> throw new MatchException(null, null);
            case 0 -> Lines.ПЕЧКА_ВЕРНИ_СЛИТКИ;
            case 1 -> Lines.ПЕЧКА_ВЕРНИ_РУДУ;
            case 2 -> Lines.ПЕЧКА_ВЕРНИ_ТОПЛИВО;
        };
    }

    private boolean подходитДолгу(class_1799 s) {
        if (this.долгЧто == Что.ТОПЛИВО) {
            return s.method_31574(this.долгВещь) || class_2609.method_11195((class_1799)s);
        }
        return ЖелезныеВещи.железо(s);
    }

    int топливаЗабрали() {
        return this.топливаЗабрали;
    }

    void топливоПодложил() {
        this.топливаЗабрали = 0;
    }

    void долгЗаТопливо() {
        if (this.топливаЗабрали <= 0 || this.топливоКто == null) {
            return;
        }
        this.долг = this.топливаЗабрали;
        this.долгЧто = Что.ТОПЛИВО;
        this.долгКто = this.топливоКто;
        this.долгВещь = this.былоТопливо != class_1802.field_8162 ? this.былоТопливо : this.топливо;
        this.топливаЗабрали = 0;
        McFriend.LOGGER.info("Боря: железо — топить нечем, прошу вернуть топливо: {} шт.", (Object)this.долг);
    }

    class_2338 сломана() {
        return this.сломана;
    }

    class_1657 сломалКто(class_3218 мир) {
        return this.сломалКто == null ? null : мир.method_18470(this.сломалКто);
    }

    void сломануЗабыть() {
        this.сломана = null;
        this.сЗемли = 0;
        this.сЗемлиТоплива = 0;
        this.сломалКто = null;
    }

    private void печкуСломали(BoryaEntity who, class_3218 мир) {
        this.сломана = this.плавит;
        this.сЗемлиБыло = ЖелезныеВещи.слитковУНего(who) + ЖелезныеВещи.сырьяУНего(who);
        this.сломанаСвоя = this.плавит.equals((Object)this.печка);
        this.сЗемли = this.моёВПечке();
        this.сЗемлиТоплива = Math.max(0, this.былоТоплива);
        this.сломалКто = Печка.ктоСломал(мир, this.плавит);
        if (this.сломанаСвоя) {
            this.печка = null;
        }
        McFriend.LOGGER.info("Боря: железо — печки {} больше нет ({}), моего было: железа {}, топлива {}; сломал {}", new Object[]{this.плавит.method_23854(), this.сломанаСвоя ? "моя" : "не моя", this.сЗемли, this.сЗемлиТоплива, this.сломалКто == null ? "не игрок" : "игрок"});
        class_1792 чем = this.былоТопливо;
        this.кончить();
        this.былоТопливо = чем;
    }

    void подобратьСЗемли(BoryaEntity who, class_3218 мир) {
        if (this.сломана == null) {
            return;
        }
        List лежит = мир.method_8390(class_1542.class, new class_238(this.сломана).method_1014(5.0), class_1297::method_5805);
        int сам = Math.max(0, ЖелезныеВещи.слитковУНего(who) + ЖелезныеВещи.сырьяУНего(who) - this.сЗемлиБыло);
        int железа = Math.max(0, this.сЗемли - сам);
        int топлива = this.сЗемлиТоплива;
        boolean печка = false;
        for (class_1542 е : лежит) {
            class_1799 s = е.method_6983();
            int беру = 0;
            if (железа > 0 && ЖелезныеВещи.железо(s)) {
                беру = Math.min(железа, s.method_7947());
            } else if (топлива > 0 && this.былоТопливо != class_1802.field_8162 && s.method_31574(this.былоТопливо)) {
                беру = Math.min(топлива, s.method_7947());
            } else if (this.сломанаСвоя && !печка && s.method_31574(class_1802.field_8732)) {
                беру = 1;
            }
            if (беру <= 0) continue;
            class_1799 взял = s.method_7971(беру);
            class_1799 остаток = who.stow(взял.method_7972());
            int легло = беру - остаток.method_7947();
            if (!остаток.method_7960()) {
                s.method_7933(остаток.method_7947());
            }
            if (ЖелезныеВещи.железо(взял)) {
                железа -= легло;
            } else if (взял.method_31574(class_1802.field_8732)) {
                печка = легло > 0;
            } else {
                топлива -= легло;
            }
            if (s.method_7960()) {
                е.method_31472();
                continue;
            }
            е.method_6979(s);
        }
        McFriend.LOGGER.info("Боря: железо — подобрал у сломанной печки: железа {} из {} (сам по дороге {}), топлива {} из {}, печку {}", new Object[]{this.сЗемли - железа, this.сЗемли, сам, this.сЗемлиТоплива - топлива, this.сЗемлиТоплива, печка});
        class_1657 кто = this.сломалКто(мир);
        if (железа > 0 && кто != null && кто.method_5805()) {
            this.долг = железа;
            this.долгЧто = Что.РУДА;
            this.долгКто = кто.method_5667();
            this.долгВещь = class_1802.field_33400;
            McFriend.LOGGER.info("Боря: железо — {} моего железа с земли подобрал ты: прошу вернуть", (Object)железа);
        }
        if (this.сломанаСвоя && Печка.вМешке(who)) {
            class_2338 куда;
            class_2338 class_23382 = куда = ДеревянныеВещи.можноПоставить(мир, who, this.сломана) ? this.сломана : ДеревянныеВещи.гдеПоставить(мир, who, this.сломана);
            if (куда != null && Печка.поставить(who, мир, куда)) {
                this.печка = куда.method_10062();
                McFriend.LOGGER.info("Боря: железо — поставил свою печку снова {}", (Object)куда.method_23854());
            }
        }
        this.сломануЗабыть();
        this.пересчитать();
    }

    void наказать(BoryaEntity who, class_3218 мир, class_3222 кто) {
        int n;
        int отнял = кто == null ? 0 : Печка.отнять(кто, this.долгЧто, this.долгВещь, this.долг);
        int моё = this.моёВПечке();
        int слитков = моё + (this.долгЧто == Что.ТОПЛИВО ? 0 : this.долг);
        if (this.плавит != null && моё > 0) {
            Печка.убратьМоё(мир, this.плавит, моё);
        }
        McFriend.LOGGER.info("Боря: железо — не вернул: долг {} {}, отнял у тебя {}, беру всё сплавленное: {} слитков", new Object[]{this.долг, this.долгЧто, отнял, слитков});
        for (int осталось = слитков; осталось > 0; осталось -= n) {
            n = Math.min(осталось, 64);
            class_1799 остаток = who.stow(new class_1799((class_1935)class_1802.field_8620, n));
            if (остаток.method_7960()) continue;
            who.method_5775(остаток);
        }
        this.долг = 0;
        this.долгКто = null;
        this.кончить();
        if (кто != null) {
            кто.method_7353((class_2561)class_2561.method_43471((String)"mcfriend.furnace.jerk"), false);
            long до = мир.method_8510() + 1200L;
            who.дуться((class_1657)кто, до);
            who.обиделсяЗаПечку(до);
        }
    }

    public boolean просит(BoryaEntity who, class_1799 s) {
        if (this.долг > 0 && this.подходитДолгу(s)) {
            return true;
        }
        return ЖелезныеВещи.делает() && ЖелезныеВещи.железо(s) && this.расклад.нужно > this.расклад.слитков + this.расклад.сырья + this.расклад.вПечке;
    }

    private void подобрал(BoryaEntity who, class_3218 мир, List<BoryaEntity.Подобрал> новое) {
        int дали = 0;
        class_1657 кто = null;
        BoryaEntity.Подобрал камень = null;
        for (BoryaEntity.Подобрал п : новое) {
            class_1799 что = п.что();
            if (п.от() == null) continue;
            if (this.долг > 0 && this.долгКто != null && this.долгКто.equals(п.от().method_5667()) && this.подходитДолгу(что)) {
                int n = Math.min(this.долг, что.method_7947());
                this.долг -= n;
                this.пересчитать();
                McFriend.LOGGER.info("Боря: железо — ты вернул броском {} {}, долг теперь {}", new Object[]{n, что.method_7909(), this.долг});
                continue;
            }
            if (ЖелезныеВещи.делает() && ЖелезныеВещи.железо(что)) {
                дали += что.method_7947();
                кто = п.от();
                continue;
            }
            if (!ДеревянныеВещи.камень(что)) continue;
            камень = п;
        }
        if (камень != null && this.каменьНаПечку(who, мир, камень)) {
            boolean мало = ДеревянныеВещи.камняУНего(who) < 8;
            who.ответить(мало ? Lines.ПЕЧКА_КАМЕНЬ_МАЛО : Lines.ПЕЧКА_КАМЕНЬ_СПАСИБО, камень.от());
            McFriend.LOGGER.info("Боря: железо — ты дал булыжника на печку, у него теперь {} из {}, он просил: {}", new Object[]{ДеревянныеВещи.камняУНего(who), 8, мало ? "спасибо, но мало" : "спасибо"});
        }
        if (дали <= 0) {
            return;
        }
        ЖелезныеВещи.Расклад р = ЖелезныеВещи.посчитать(who, мир);
        int было = Math.max(0, р.всего() - дали);
        if (было < р.нужно) {
            who.ответить(this.просил ? Lines.ЖЕЛЕЗО_СПАСИБО : Lines.ЖЕЛЕЗО_БЕЗ_ПРОСЬБЫ, кто);
        }
        this.пересчитать();
        McFriend.LOGGER.info("Боря: железо — ты дал железа {}, было {}, нужно {}, {}", new Object[]{дали, было, р.нужно, this.просил ? "он просил" : "он не просил"});
    }

    public void тик(BoryaEntity who) {
        class_1937 class_19372 = who.method_37908();
        if (!(class_19372 instanceof class_3218)) {
            return;
        }
        class_3218 мир = (class_3218)class_19372;
        BoryaEntity.Подобрал последнее = who.подобрал();
        if (последнее != null && последнее.когда() > this.виделДо) {
            ArrayList<BoryaEntity.Подобрал> новое = new ArrayList<BoryaEntity.Подобрал>();
            for (BoryaEntity.Подобрал п : who.подобрано()) {
                if (п.когда() <= this.виделДо) continue;
                новое.add(п);
            }
            this.виделДо = последнее.когда();
            this.подобрал(who, мир, новое);
        }
        if (who.field_6012 % 20 == 0) {
            ЖелезныеВещи.Расклад р = this.расклад(who, мир);
            this.вОкне = ЖелезныеВещи.маска(р);
            if (р.неХватает() <= 0) {
                this.просил = false;
            }
            if (ДеревянныеВещи.камняУНего(who) >= 8 || Печка.вМешке(who)) {
                this.просилКамень = false;
            }
        }
        this.следить(who, мир);
    }

    void проверить(BoryaEntity who, class_3218 мир) {
        this.следить(who, мир);
    }

    private void следить(BoryaEntity who, class_3218 мир) {
        int ушло;
        if (this.плавит == null || !мир.method_8477(this.плавит)) {
            return;
        }
        class_2609 печь = Печка.тут(мир, this.плавит);
        if (печь == null) {
            this.печкуСломали(who, мир);
            return;
        }
        if (this.былоРуды < 0) {
            this.снять(мир);
            return;
        }
        int руды = Печка.руды(печь);
        int слитков = Печка.слитков(печь);
        class_1799 вТопке = печь.method_5438(1);
        int дельта = руды + слитков - this.былоРуды - this.былоСлитков;
        if (дельта > 0) {
            int вернул = this.долг > 0 && this.долгЧто != Что.ТОПЛИВО ? Math.min(this.долг, дельта) : 0;
            this.долг -= вернул;
            this.положил += вернул;
            this.чужого += дельта - вернул;
            this.пересчитать();
            McFriend.LOGGER.info("Боря: железо — в мою печку подложили {}: вернул долг {}, твоего теперь {}", new Object[]{дельта, вернул, this.чужого});
        } else if (дельта < 0) {
            ушло = -дельта;
            int твоё = Math.min(this.чужого, ушло);
            this.чужого -= твоё;
            if ((ушло -= твоё) > 0) {
                class_3222 кто = Печка.ктоУПечки(мир, this.плавит);
                ушло = Math.min(ушло, this.моёВПечке());
                this.положил -= ушло;
                if (кто != null && ушло > 0) {
                    boolean слитки = слитков < this.былоСлитков;
                    this.долг = (this.долгЧто == Что.ТОПЛИВО ? 0 : this.долг) + ушло;
                    this.долгЧто = слитки ? Что.СЛИТКИ : Что.РУДА;
                    this.долгКто = кто.method_5667();
                    this.долгВещь = слитки ? class_1802.field_8620 : class_1802.field_33400;
                    McFriend.LOGGER.info("Боря: железо — ты забрал из моей печки {} {}, долг {}", new Object[]{ушло, this.долгЧто, this.долг});
                } else {
                    McFriend.LOGGER.info("Боря: железо — из моей печки пропало {} железа, рядом никого", (Object)ушло);
                }
                this.пересчитать();
            }
        }
        if (вТопке.method_7947() < this.былоТоплива) {
            class_3222 кто;
            ушло = this.былоТоплива - вТопке.method_7947();
            int полный = class_2609.method_11196().getOrDefault(this.былоТопливо, 0);
            int горит = Печка.горит(мир, печь);
            if (полный > 0 && горит >= полный - 2) {
                --ушло;
            }
            class_3222 class_32222 = кто = ушло > 0 ? Печка.ктоУПечки(мир, this.плавит) : null;
            if (кто != null) {
                this.топливаЗабрали += ушло;
                this.топливоКто = кто.method_5667();
                McFriend.LOGGER.info("Боря: железо — ты забрал из моей печки топливо: {} шт.", (Object)ушло);
            }
        } else if (вТопке.method_7947() > this.былоТоплива && this.долг > 0 && this.долгЧто == Что.ТОПЛИВО) {
            this.долг = Math.max(0, this.долг - (вТопке.method_7947() - this.былоТоплива));
            McFriend.LOGGER.info("Боря: железо — топливо вернули в печку, долг {}", (Object)this.долг);
        }
        this.былоРуды = руды;
        this.былоСлитков = слитков;
        this.былоТоплива = вТопке.method_7947();
        if (!вТопке.method_7960()) {
            this.былоТопливо = вТопке.method_7909();
        }
    }

    public void сброс() {
        this.кончить();
        this.печка = null;
        this.уличная = false;
        this.просил = false;
        this.просилНужно = 0;
        this.просилКамень = false;
        this.долг = 0;
        this.долгКто = null;
        this.топливаЗабрали = 0;
        this.топливоКто = null;
        this.сломануЗабыть();
        this.ставитПечку = false;
        this.пересчитать();
    }

    public void назначитьПечку(class_2338 где) {
        this.печка(где, false);
    }

    public void сохранить(class_2487 t) {
        t.method_10556("ЖелезоПросил", this.просил);
        t.method_10569("ЖелезоПросилНужно", this.просилНужно);
        t.method_10556("ЖелезоПросилКамень", this.просилКамень);
        if (this.печка != null) {
            t.method_10544("ЖелезоПечка", this.печка.method_10063());
            t.method_10556("ЖелезоПечкаНаУлице", this.уличная);
        }
        if (this.плавит != null) {
            t.method_10544("ЖелезоПлавит", this.плавит.method_10063());
            t.method_10569("ЖелезоПоложил", this.положил);
            t.method_10569("ЖелезоЗабрал", this.забрал);
            t.method_10569("ЖелезоЧужого", this.чужого);
            t.method_10556("ЖелезоСказалУПечки", this.сказалУПечки);
        }
        if (this.долг > 0 && this.долгКто != null) {
            t.method_10569("ЖелезоДолг", this.долг);
            t.method_10569("ЖелезоДолгЧто", this.долгЧто.ordinal());
            t.method_25927("ЖелезоДолгКто", this.долгКто);
            t.method_10582("ЖелезоДолгВещь", class_7923.field_41178.method_10221((Object)this.долгВещь).toString());
        }
        if (this.сломана != null) {
            t.method_10544("ЖелезоСломана", this.сломана.method_10063());
            t.method_10556("ЖелезоСломанаСвоя", this.сломанаСвоя);
            t.method_10569("ЖелезоСЗемли", this.сЗемли);
            t.method_10569("ЖелезоСЗемлиТоплива", this.сЗемлиТоплива);
            t.method_10582("ЖелезоТопливо", class_7923.field_41178.method_10221((Object)this.былоТопливо).toString());
            if (this.сломалКто != null) {
                t.method_25927("ЖелезоСломалКто", this.сломалКто);
            }
        }
    }

    public void прочитать(class_2487 t) {
        this.просил = t.method_10577("ЖелезоПросил");
        this.просилНужно = t.method_10550("ЖелезоПросилНужно");
        this.просилКамень = t.method_10577("ЖелезоПросилКамень");
        this.печка = t.method_10545("ЖелезоПечка") ? class_2338.method_10092((long)t.method_10537("ЖелезоПечка")) : null;
        this.уличная = t.method_10577("ЖелезоПечкаНаУлице");
        this.плавит = t.method_10545("ЖелезоПлавит") ? class_2338.method_10092((long)t.method_10537("ЖелезоПлавит")) : null;
        this.положил = t.method_10550("ЖелезоПоложил");
        this.забрал = t.method_10550("ЖелезоЗабрал");
        this.чужого = t.method_10550("ЖелезоЧужого");
        this.сказалУПечки = t.method_10577("ЖелезоСказалУПечки");
        this.былоРуды = -1;
        this.долг = t.method_25928("ЖелезоДолгКто") ? t.method_10550("ЖелезоДолг") : 0;
        this.долгЧто = Что.values()[Math.floorMod(t.method_10550("ЖелезоДолгЧто"), Что.values().length)];
        this.долгКто = t.method_25928("ЖелезоДолгКто") ? t.method_25926("ЖелезоДолгКто") : null;
        this.долгВещь = ЗапасЖелеза.вещь(t.method_10558("ЖелезоДолгВещь"));
        this.сломана = t.method_10545("ЖелезоСломана") ? class_2338.method_10092((long)t.method_10537("ЖелезоСломана")) : null;
        this.сломанаСвоя = t.method_10577("ЖелезоСломанаСвоя");
        this.сЗемли = t.method_10550("ЖелезоСЗемли");
        this.сЗемлиТоплива = t.method_10550("ЖелезоСЗемлиТоплива");
        this.былоТопливо = ЗапасЖелеза.вещь(t.method_10558("ЖелезоТопливо"));
        this.сломалКто = t.method_25928("ЖелезоСломалКто") ? t.method_25926("ЖелезоСломалКто") : null;
        this.пересчитать();
    }

    private static class_1792 вещь(String имя) {
        class_2960 id = имя.isEmpty() ? null : class_2960.method_12829((String)имя);
        return id == null ? class_1802.field_8162 : (class_1792)class_7923.field_41178.method_10223(id);
    }

    public static enum Что {
        СЛИТКИ,
        РУДА,
        ТОПЛИВО;

    }
}

