/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import java.util.HashSet;
import java.util.Set;
import net.donila.friend.McFriend;
import net.donila.friend.box.Box;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.МешокБори;
import net.donila.friend.home.BoryaBed;
import net.donila.friend.home.HomeMemory;
import net.donila.friend.move.Terrain;
import net.donila.friend.talk.Lines;
import net.donila.friend.task.Burrow;
import net.donila.friend.task.Follow;
import net.donila.friend.task.Gaze;
import net.donila.friend.task.HomeIdle;
import net.donila.friend.task.NothingToDo;
import net.donila.friend.task.Sleep;
import net.donila.friend.task.Task;
import net.donila.friend.task.ЗапасБлоков;
import net.donila.friend.task.УВхода;
import net.minecraft.class_1263;
import net.minecraft.class_1268;
import net.minecraft.class_1297;
import net.minecraft.class_1657;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_1922;
import net.minecraft.class_1935;
import net.minecraft.class_1937;
import net.minecraft.class_2281;
import net.minecraft.class_2338;
import net.minecraft.class_2382;
import net.minecraft.class_239;
import net.minecraft.class_243;
import net.minecraft.class_3218;
import net.minecraft.class_3532;
import net.minecraft.class_3726;
import net.minecraft.class_3959;
import net.minecraft.class_3965;

public final class Блоки
implements Task {
    static final int RANK = 1;
    static final int СМОТРЕТЬ_КАЖДЫЕ = 20;
    static final int ИДТИ_ДОЛЬШЕ = 400;
    static final int ДОЙТИ_ДОЛЬШЕ = 1200;
    static final int МЕСТ = 3;
    static final double РУКА = 4.5;
    static final double ТЫ_УШЁЛ = 8.0;
    static final double ТЫ_ПРОПАЛ = 24.0;
    static final int У_СУНДУКА = 10;
    private Шаг шаг;
    private Шаг решено;
    private long смотрелВ = -20L;
    private boolean кончил;
    private class_1657 ты;
    private ЗапасБлоков.Яма яма;
    private class_2338 цель;
    private class_2338 стать;
    private int мест;
    private final Set<class_2338> неСтать = new HashSet<class_2338>();
    private int trip = -1;
    private class_2338 послан;
    private long идтиДо;
    private long шагС;
    private boolean пришёл;
    private class_2338 сундук;
    private class_2338 открыт;
    private boolean уСундука;
    private boolean переложил;
    private long паузаДо;
    private int выкопал;
    private long выкопалВ;
    static final int БЕЗ_ТОЛКУ = 600;
    private int дойти = 1200;
    private int неВышло;
    private double дальПослал = Double.MAX_VALUE;
    private long идтиНеРаньше;

    @Override
    public String name() {
        if (this.шаг == Шаг.ВЗЯТЬ) {
            return "берёт блоки из сундука";
        }
        return this.шаг == Шаг.ПОЛОЖИТЬ ? "кладёт лишние блоки в сундук" : "копает себе землю";
    }

    @Override
    public int rank() {
        return 1;
    }

    @Override
    public String doing() {
        if (this.шаг == Шаг.КОПАТЬ && !this.пришёл) {
            return "идёт на своё место";
        }
        if (this.шаг == Шаг.ВХОД && !this.пришёл) {
            return "идёт к месту у входа";
        }
        return this.цель == null ? "" : "копает " + this.цель.method_23854() + ", выкопал " + this.выкопал;
    }

    /*
     * Enabled force condition propagation
     * Lifted jumps to return sites
     */
    static boolean копаетРядомСТобой(BoryaEntity who) {
        Task task = who.tasks().current();
        if (!(task instanceof Блоки)) return false;
        Блоки б = (Блоки)task;
        if (б.шаг != Шаг.РЯДОМ) return false;
        if (б.ты == null) return false;
        return true;
    }

    /*
     * Enabled force condition propagation
     * Lifted jumps to return sites
     */
    static boolean копаетТут(BoryaEntity who) {
        Task task = who.tasks().current();
        if (!(task instanceof Блоки)) return false;
        Блоки б = (Блоки)task;
        if (б.шаг != Шаг.РЯДОМ) return false;
        if (б.ты != null) return false;
        return true;
    }

    /*
     * Enabled force condition propagation
     * Lifted jumps to return sites
     */
    static boolean тыУшёл(BoryaEntity who) {
        Task task = who.tasks().current();
        if (!(task instanceof Блоки)) return false;
        Блоки б = (Блоки)task;
        if (б.ты == null) return false;
        if (who.запасБлоков().отпущен()) return false;
        if (!((double)who.method_5739((class_1297)б.ты) > 8.0)) return false;
        return true;
    }

    @Override
    public boolean claims(BoryaEntity who) {
        class_1937 class_19372;
        if (ЗапасБлоков.выключен() || who.ordered() || who.method_6113() || who.method_5799() || who.вОбмороке() || !((class_19372 = who.method_37908()) instanceof class_3218)) {
            return false;
        }
        class_3218 мир = (class_3218)class_19372;
        Task сейчас = who.tasks().current();
        if (!(сейчас == null || сейчас instanceof NothingToDo || сейчас instanceof HomeIdle || сейчас instanceof УВхода)) {
            return false;
        }
        ЗапасБлоков запас = who.запасБлоков();
        if (сейчас instanceof УВхода) {
            this.решено = запас.можноУВхода() ? Шаг.ВХОД : null;
            this.ты = null;
            return this.решено != null;
        }
        if (запас.можноРядом()) {
            this.решено = Шаг.РЯДОМ;
            this.ты = запас.тыБлизко();
            return this.ты != null;
        }
        if (запас.можноТут()) {
            this.решено = Шаг.РЯДОМ;
            this.ты = null;
            return true;
        }
        long t = мир.method_8510();
        if (t - this.смотрелВ < 20L) {
            return this.решено != null && this.решено != Шаг.РЯДОМ;
        }
        this.смотрелВ = t;
        this.решено = this.чтоДома(who, мир, запас);
        this.ты = null;
        return this.решено != null;
    }

    private Шаг чтоДома(BoryaEntity who, class_3218 мир, ЗапасБлоков запас) {
        class_1263 class_12632;
        HomeMemory.Дом дом = who.дом().дом();
        if (дом == null || !запас.уСвоегоДома(who) || !((class_12632 = who.bag()) instanceof МешокБори)) {
            return null;
        }
        МешокБори мешок = (МешокБори)class_12632;
        int всего = ЗапасБлоков.всего(who);
        if (мешок.блоковВМешке() >= 64 && Блоки.сундукДома(who, мир, дом, true) != null) {
            return Шаг.ПОЛОЖИТЬ;
        }
        if (всего < 128 && мешок.method_27070(new class_1799((class_1935)class_1802.field_8831)) && Блоки.сундукДома(who, мир, дом, false) != null) {
            return Шаг.ВЗЯТЬ;
        }
        if (!запас.нужда() || !ЗапасБлоков.днём(мир) || Sleep.тыЛёг(мир, who) || who.meters().value("энергия") < 5.0) {
            return null;
        }
        ЗапасБлоков.Яма место = запас.место(who, мир, дом);
        if (место == null || мир.method_8419() && мир.method_8520(место.центр.method_10086(2))) {
            return null;
        }
        return Шаг.КОПАТЬ;
    }

    @Override
    public void begin(BoryaEntity who) {
        class_2338 куда;
        this.шаг = this.решено == null ? Шаг.КОПАТЬ : this.решено;
        this.решено = null;
        this.смотрелВ = -20L;
        this.кончил = false;
        this.новая();
        this.trip = -1;
        this.послан = null;
        this.пришёл = false;
        this.сундук = null;
        this.открыт = null;
        this.уСундука = false;
        this.переложил = false;
        this.выкопал = 0;
        this.выкопалВ = who.method_37908().method_8510();
        this.яма = null;
        this.неВышло = 0;
        this.идтиНеРаньше = 0L;
        this.дойти = 1200;
        this.дальПослал = Double.MAX_VALUE;
        class_1937 class_19372 = who.method_37908();
        if (!(class_19372 instanceof class_3218)) {
            this.кончил = true;
            return;
        }
        class_3218 мир = (class_3218)class_19372;
        who.строить(who.естьЧемСтроить());
        who.копатьЗаБлоками(true);
        this.шагС = мир.method_8510();
        ЗапасБлоков запас = who.запасБлоков();
        HomeMemory.Дом дом = who.дом().дом();
        switch (this.шаг.ordinal()) {
            case 0: 
            case 1: {
                this.сундук = дом == null ? null : Блоки.сундукДома(who, мир, дом, this.шаг == Шаг.ПОЛОЖИТЬ);
                this.кончил = this.сундук == null;
                McFriend.LOGGER.info("Боря: блоки — {} {}", (Object)(this.шаг == Шаг.ВЗЯТЬ ? "иду взять из сундука" : "несу лишнее в сундук"), (Object)(this.сундук == null ? "—" : this.сундук.method_23854()));
                break;
            }
            case 2: {
                this.яма = дом == null ? null : запас.место(who, мир, дом);
                boolean bl = this.кончил = this.яма == null;
                if (this.яма != null && !запас.сказалУход()) {
                    class_1657 ты = мир.method_18460((class_1297)who, 16.0);
                    if (ты != null && !ты.method_7325() && who.method_6057((class_1297)ты)) {
                        who.ответить(запас.переехало() ? Lines.БЛОКИ_ПЕРЕЕХАЛ : Lines.БЛОКИ_ИДУ, ты);
                    }
                    запас.сказалУход(true);
                }
                McFriend.LOGGER.info("Боря: блоки — иду копать землю на своё место {}, блоков {}", (Object)(this.яма == null ? "—" : this.яма.центр.method_23854()), (Object)ЗапасБлоков.всего(who));
                break;
            }
            case 3: {
                class_2338 где = this.ты != null ? this.ты.method_24515() : (запас.тутГде() != null ? запас.тутГде() : who.method_24515());
                this.яма = ЗапасБлоков.Яма.рядом(мир, где);
                if (this.ты != null && запас.рядомСказать(мир.method_8510())) {
                    who.ответить(Lines.БЛОКИ_РЯДОМ, this.ты);
                }
                McFriend.LOGGER.info("Боря: блоки — копаю рядом {}, блоков {}", (Object)(this.ты != null ? "с тобой" : "с собой: ты отпустил"), (Object)ЗапасБлоков.всего(who));
                break;
            }
            case 4: {
                this.яма = запас.ямаУВхода(мир, who);
                this.кончил = this.яма == null;
                McFriend.LOGGER.info("Боря: блоки — иду копать у входа в шахту {}, блоков {}", (Object)(this.яма == null ? "—" : this.яма.центр.method_23854()), (Object)ЗапасБлоков.всего(who));
            }
        }
        Object object = this.сундук != null ? this.сундук : (куда = this.яма != null ? this.яма.центр : null);
        if (куда != null) {
            this.дойти = Math.max(1200, (int)(Math.sqrt(who.method_5707(class_243.method_24953((class_2382)куда))) * 10.0));
        }
    }

    @Override
    public void tick(BoryaEntity who) {
        class_3218 мир;
        block10: {
            block9: {
                class_1937 class_19372 = who.method_37908();
                if (!(class_19372 instanceof class_3218)) break block9;
                мир = (class_3218)class_19372;
                if (!this.кончил) break block10;
            }
            return;
        }
        long сейчас = мир.method_8510();
        switch (this.шаг.ordinal()) {
            case 0: 
            case 1: {
                this.уСундука(who, мир, сейчас);
                break;
            }
            case 2: 
            case 4: {
                this.копатьНаМесте(who, мир, сейчас);
                break;
            }
            case 3: {
                this.копать(who, мир, сейчас, who.дом().дом());
                if (this.кончил && this.ты != null) {
                    who.запасБлоков().рядомПусто();
                    break;
                }
                if (!this.кончил) break;
                who.запасБлоков().тутПусто(who);
            }
        }
    }

    @Override
    public boolean done(BoryaEntity who) {
        class_1937 class_19372;
        if (this.кончил || !((class_19372 = who.method_37908()) instanceof class_3218)) {
            return true;
        }
        class_3218 мир = (class_3218)class_19372;
        if (this.шаг == Шаг.ВЗЯТЬ || this.шаг == Шаг.ПОЛОЖИТЬ) {
            return false;
        }
        if (ЗапасБлоков.всего(who) >= 128 || ЗапасБлоков.закат(мир) || Sleep.тыЛёг(мир, who) || who.meters().value("энергия") < 3.0) {
            return true;
        }
        if (this.шаг == Шаг.КОПАТЬ) {
            return this.яма != null && мир.method_8419() && мир.method_8520(this.яма.центр.method_10086(2));
        }
        if (this.шаг == Шаг.ВХОД) {
            return !who.шахта().ждётУВхода(who) || this.яма != null && мир.method_8419() && мир.method_8520(this.яма.центр.method_10086(2));
        }
        if (this.ты != null && who.запасБлоков().отпущен()) {
            if (who.запасБлоков().уСвоегоДома(who)) {
                return true;
            }
            this.ты = null;
            McFriend.LOGGER.info("Боря: блоки — ты отпустил, пока копал рядом с тобой: копаю тут же, молча");
        }
        if (this.ты == null) {
            return !who.запасБлоков().отпущен() || мир.method_8419() && мир.method_8520(who.method_24515().method_10084());
        }
        return !this.ты.method_5805() || this.ты.method_7325() || (double)who.method_5739((class_1297)this.ты) > 24.0 || мир.method_8419() && мир.method_8520(this.ты.method_24515().method_10084());
    }

    @Override
    public void end(BoryaEntity who) {
        if (this.trip >= 0 && who.trip() == this.trip) {
            who.stop();
        }
        if (this.цель != null) {
            who.method_37908().method_8517(who.method_5628(), this.цель, -1);
        }
        if (this.открыт != null) {
            Box.close(who.method_37908(), this.открыт);
            this.открыт = null;
        }
        if (this.шаг == Шаг.РЯДОМ && this.ты != null && who.tasks().вытесняет() instanceof Follow) {
            who.ответить(Lines.БЛОКИ_УБЕЖАЛ, this.ты);
        }
        if (this.выкопал > 0) {
            McFriend.LOGGER.info("Боря: блоки — выкопал {}, блоков {}", (Object)this.выкопал, (Object)ЗапасБлоков.всего(who));
        }
        who.hurry(false);
        who.строить(false);
        who.копатьЗаБлоками(false);
        this.новая();
        this.trip = -1;
        this.ты = null;
        this.яма = null;
    }

    static class_2338 сундукДома(BoryaEntity who, class_3218 мир, HomeMemory.Дом дом, boolean положить) {
        int cx = class_3532.method_15357((double)дом.x());
        int cz = class_3532.method_15357((double)дом.z());
        class_2338 лучший = null;
        double ближе = Double.MAX_VALUE;
        for (class_2338 p : class_2338.method_10094((int)(cx - 24), (int)(дом.низ() - 1), (int)(cz - 24), (int)(cx + 24), (int)(дом.верх() + 1), (int)(cz + 24))) {
            class_1263 ящик;
            double d;
            if (!мир.method_8477(p) || !(мир.method_8320(p).method_26204() instanceof class_2281) || Box.trapped((class_1937)мир, p) || !BoryaBed.вДоме(дом, p) || (d = who.method_5707(class_243.method_24953((class_2382)p))) >= ближе || (ящик = Box.at((class_1937)мир, p)) == null || (положить ? !Блоки.местоЕсть(ящик) : !Box.has(ящик, МешокБори::блок))) continue;
            лучший = p.method_10062();
            ближе = d;
        }
        return лучший;
    }

    private static boolean местоЕсть(class_1263 ящик) {
        for (int i = 0; i < ящик.method_5439(); ++i) {
            class_1799 s = ящик.method_5438(i);
            if (!s.method_7960() && (!МешокБори.блок(s) || s.method_7947() >= s.method_7914())) continue;
            return true;
        }
        return false;
    }

    private void уСундука(BoryaEntity who, class_3218 мир, long сейчас) {
        if (this.сундук == null || !(мир.method_8320(this.сундук).method_26204() instanceof class_2281)) {
            this.кончил = true;
            return;
        }
        if (!this.уСундука) {
            if (!this.подойти(who, this.сундук, 1.8)) {
                if (сейчас - this.шагС > (long)this.дойти || this.неВышло >= 3) {
                    McFriend.LOGGER.info("Боря: блоки — до сундука {} не дошёл", (Object)this.сундук.method_23854());
                    this.кончил = true;
                }
                return;
            }
            who.stop();
            this.trip = -1;
            Box.open((class_1937)мир, this.сундук);
            this.открыт = this.сундук;
            Gaze.глазами(who, class_243.method_24953((class_2382)this.сундук));
            this.уСундука = true;
            this.паузаДо = сейчас + 10L;
            return;
        }
        Gaze.глазами(who, class_243.method_24953((class_2382)this.сундук));
        if (сейчас < this.паузаДо) {
            return;
        }
        if (!this.переложил) {
            class_1263 class_12632;
            class_1263 ящик = Box.at((class_1937)мир, this.сундук);
            if (ящик != null && (class_12632 = who.bag()) instanceof МешокБори) {
                МешокБори мешок = (МешокБори)class_12632;
                int сколько = this.шаг == Шаг.ВЗЯТЬ ? Блоки.взять(ящик, мешок, 128 - ЗапасБлоков.всего(who)) : Блоки.положить(мешок, ящик, ЗапасБлоков.всего(who) - 128);
                McFriend.LOGGER.info("Боря: блоки — {} {} шт., блоков {}", new Object[]{this.шаг == Шаг.ВЗЯТЬ ? "взял из сундука" : "положил в сундук", сколько, ЗапасБлоков.всего(who)});
            }
            who.method_6104(class_1268.field_5808);
            this.переложил = true;
            this.паузаДо = сейчас + 10L;
            return;
        }
        Box.close((class_1937)мир, this.сундук);
        this.открыт = null;
        this.кончил = true;
    }

    private static int взять(class_1263 ящик, МешокБори мешок, int надо) {
        int взял = 0;
        for (int i = 0; i < ящик.method_5439() && взял < надо; ++i) {
            class_1799 s = ящик.method_5438(i);
            if (!МешокБори.блок(s)) continue;
            int n = Math.min(s.method_7947(), надо - взял);
            class_1799 часть = s.method_46651(n);
            class_1799 ост = мешок.method_5491(часть);
            int легло = n - ост.method_7947();
            s.method_7934(легло);
            взял += легло;
            if (s.method_7960()) {
                ящик.method_5447(i, class_1799.field_8037);
            }
            if (легло < n) break;
        }
        ящик.method_5431();
        мешок.добратьБлоки();
        return взял;
    }

    private static int положить(МешокБори мешок, class_1263 ящик, int лишнее) {
        int положил = 0;
        for (int i = 0; i < 27 && положил < лишнее; ++i) {
            class_1799 s = мешок.method_5438(i);
            if (!МешокБори.блок(s)) continue;
            int n = Math.min(s.method_7947(), лишнее - положил);
            class_1799 часть = s.method_46651(n);
            int легло = n - Блоки.вЯщик(ящик, часть).method_7947();
            s.method_7934(легло);
            положил += легло;
            if (s.method_7960()) {
                мешок.method_5447(i, class_1799.field_8037);
            }
            if (легло < n) break;
        }
        мешок.method_5431();
        ящик.method_5431();
        return положил;
    }

    private static class_1799 вЯщик(class_1263 ящик, class_1799 s) {
        int i;
        for (i = 0; i < ящик.method_5439() && !s.method_7960(); ++i) {
            class_1799 там = ящик.method_5438(i);
            if (там.method_7960() || !class_1799.method_31577((class_1799)там, (class_1799)s) || там.method_7947() >= там.method_7914() || !ящик.method_5437(i, s)) continue;
            int n = Math.min(там.method_7914() - там.method_7947(), s.method_7947());
            там.method_7933(n);
            s.method_7934(n);
        }
        for (i = 0; i < ящик.method_5439() && !s.method_7960(); ++i) {
            if (!ящик.method_5438(i).method_7960() || !ящик.method_5437(i, s)) continue;
            ящик.method_5447(i, s.method_7972());
            s.method_7939(0);
        }
        return s;
    }

    private void копатьНаМесте(BoryaEntity who, class_3218 мир, long сейчас) {
        if (this.яма == null) {
            this.кончил = true;
            return;
        }
        if (!this.пришёл) {
            double до = Math.hypot(who.method_23317() - ((double)this.яма.центр.method_10263() + 0.5), who.method_23321() - ((double)this.яма.центр.method_10260() + 0.5));
            if (до > (double)this.яма.радиус + 3.0) {
                if (!(this.подойти(who, this.яма.центр.method_10084(), (double)this.яма.радиус + 2.0) || сейчас - this.шагС <= (long)this.дойти && this.неВышло < 3)) {
                    this.плохое(who);
                    this.кончил = true;
                }
                return;
            }
            if (this.trip >= 0 && who.trip() == this.trip) {
                who.stop();
            }
            this.trip = -1;
            this.пришёл = true;
            who.hurry(false);
            this.выкопалВ = сейчас;
        }
        this.копать(who, мир, сейчас, who.дом().дом());
    }

    private void копать(BoryaEntity who, class_3218 мир, long сейчас, HomeMemory.Дом дом) {
        if (this.яма == null) {
            this.кончил = true;
            return;
        }
        if (this.цель != null && !ЗапасБлоков.Яма.можноКопать(мир, this.цель, дом, this.ты)) {
            мир.method_8517(who.method_5628(), this.цель, -1);
            this.новая();
        }
        if (this.цель == null) {
            if (!who.method_24828()) {
                return;
            }
            if (сейчас - this.выкопалВ > 600L) {
                McFriend.LOGGER.info("Боря: блоки — {} с ни одного блока, тут не выходит", (Object)30);
                this.плохое(who);
                this.кончил = true;
                return;
            }
            this.цель = this.яма.следующая(мир, who, дом, this.ты);
            if (this.цель == null) {
                McFriend.LOGGER.info("Боря: блоки — тут копать больше нечего, {}", (Object)this.яма.центр.method_23854());
                this.кончил = true;
                return;
            }
        }
        class_2338 б = this.цель;
        if (who.method_24828() && Блоки.достать(мир, who.method_19538(), who.method_33571(), б)) {
            if (this.trip >= 0 && who.trip() == this.trip) {
                who.stop();
            }
            this.trip = -1;
            who.копаетДелом();
            if (Burrow.выкопать(who, мир, б, this)) {
                ++this.выкопал;
                this.выкопалВ = сейчас;
                this.новая();
            }
            return;
        }
        if (this.trip >= 0 && who.trip() == this.trip && сейчас < this.идтиДо) {
            return;
        }
        if (this.стать != null) {
            if (this.trip >= 0 && who.trip() == this.trip) {
                who.stop();
            }
            this.неСтать.add(this.стать);
            ++this.мест;
        }
        this.trip = -1;
        class_2338 class_23382 = this.стать = this.мест < 3 ? this.место(мир, who, б) : null;
        if (this.стать == null) {
            this.яма.пропущено.add(б.method_10063());
            this.новая();
            return;
        }
        who.строить(false);
        who.вплавь(false);
        who.hurry(false);
        if (who.sendTo(this.стать)) {
            this.trip = who.trip();
        }
        this.идтиДо = сейчас + 400L;
    }

    private void плохое(BoryaEntity who) {
        if (this.шаг == Шаг.КОПАТЬ) {
            who.запасБлоков().плохоеМесто();
        } else if (this.шаг == Шаг.ВХОД) {
            who.запасБлоков().плохоеУВхода();
        }
    }

    private void новая() {
        this.цель = null;
        this.стать = null;
        this.мест = 0;
        this.неСтать.clear();
    }

    private boolean подойти(BoryaEntity who, class_2338 куда, double близко) {
        double dz;
        double dx = who.method_23317() - ((double)куда.method_10263() + 0.5);
        if (Math.hypot(dx, dz = who.method_23321() - ((double)куда.method_10260() + 0.5)) <= близко && Math.abs(who.method_23318() - (double)куда.method_10264()) < 2.5) {
            return true;
        }
        boolean идёт = this.trip >= 0 && who.trip() == this.trip;
        boolean ушла = this.послан == null || this.послан.method_10262((class_2382)куда) > 9.0;
        long сейчас = who.method_37908().method_8510();
        if ((!идёт || ушла) && сейчас >= this.идтиНеРаньше) {
            double даль = Math.hypot(dx, dz);
            if (!идёт && !ушла && this.trip >= 0 && даль > this.дальПослал - 1.0) {
                ++this.неВышло;
            }
            who.вплавь(true);
            who.строить(who.естьЧемСтроить());
            who.копатьЗаБлоками(true);
            who.hurry(даль > 16.0);
            if (who.sendTo(куда)) {
                this.trip = who.trip();
                this.послан = куда.method_10062();
            } else {
                ++this.неВышло;
            }
            this.дальПослал = даль;
            this.идтиНеРаньше = сейчас + 20L;
        }
        return false;
    }

    private class_2338 место(class_3218 мир, BoryaEntity who, class_2338 б) {
        double рост = who.method_17682();
        double глаза = who.method_5751();
        class_2338 лучшее = null;
        double ближе = Double.MAX_VALUE;
        for (int dx = -4; dx <= 4; ++dx) {
            for (int dz = -4; dz <= 4; ++dz) {
                for (int dy = -3; dy <= 2; ++dy) {
                    double д;
                    class_243 ноги;
                    class_2338 м = б.method_10069(dx, dy, dz);
                    if (this.неСтать.contains(м) || !мир.method_22340(м) || Terrain.wet((class_1922)мир, м) || !Terrain.standable((class_1922)мир, м, рост) || !Блоки.достать(мир, ноги = class_243.method_24955((class_2382)м), ноги.method_1031(0.0, глаза, 0.0), б) || !((д = who.method_19538().method_1025(ноги)) < ближе)) continue;
                    ближе = д;
                    лучшее = м;
                }
            }
        }
        return лучшее;
    }

    static boolean достать(class_3218 мир, class_243 ноги, class_243 глаза, class_2338 б) {
        if (глаза.method_1022(class_243.method_24953((class_2382)б)) > 4.5) {
            return false;
        }
        if (class_2338.method_49637((double)ноги.field_1352, (double)(ноги.field_1351 - 0.01), (double)ноги.field_1350).equals((Object)б)) {
            return true;
        }
        return Блоки.видно(мир, глаза, б);
    }

    private static boolean видно(class_3218 мир, class_243 глаза, class_2338 б) {
        double[] к;
        for (double x : к = new double[]{0.05, 0.5, 0.95}) {
            for (double y : к) {
                for (double z : к) {
                    class_243 точка;
                    class_3965 луч;
                    if ((x == 0.5 ? 0 : 1) + (y == 0.5 ? 0 : 1) + (z == 0.5 ? 0 : 1) == 2 || (луч = мир.method_17742(new class_3959(глаза, точка = new class_243((double)б.method_10263() + x, (double)б.method_10264() + y, (double)б.method_10260() + z), class_3959.class_3960.field_17558, class_3959.class_242.field_1348, class_3726.method_16194()))).method_17783() != class_239.class_240.field_1333 && !луч.method_17777().equals((Object)б)) continue;
                    return true;
                }
            }
        }
        return false;
    }

    private static enum Шаг {
        ВЗЯТЬ,
        ПОЛОЖИТЬ,
        КОПАТЬ,
        РЯДОМ,
        ВХОД;

    }
}

