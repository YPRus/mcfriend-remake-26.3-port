/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import java.lang.invoke.LambdaMetafactory;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.МешокБори;
import net.donila.friend.home.BoryaBed;
import net.donila.friend.home.HomeMemory;
import net.donila.friend.home.Placed;
import net.donila.friend.move.Terrain;
import net.donila.friend.talk.Lines;
import net.donila.friend.task.Follow;
import net.donila.friend.task.HomeIdle;
import net.donila.friend.task.NothingToDo;
import net.donila.friend.task.Sleep;
import net.donila.friend.task.Task;
import net.donila.friend.task.Блоки;
import net.donila.friend.task.ЗапасДерева;
import net.donila.friend.task.УВхода;
import net.minecraft.class_1263;
import net.minecraft.class_1297;
import net.minecraft.class_1657;
import net.minecraft.class_1799;
import net.minecraft.class_1922;
import net.minecraft.class_1937;
import net.minecraft.class_2246;
import net.minecraft.class_2323;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_2382;
import net.minecraft.class_243;
import net.minecraft.class_2487;
import net.minecraft.class_2680;
import net.minecraft.class_2756;
import net.minecraft.class_2769;
import net.minecraft.class_2902;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
import net.minecraft.class_3486;
import net.minecraft.class_3532;

public final class ЗапасБлоков {
    public static final int ПОЛНО = 128;
    public static final int МАЛО = 16;
    public static final int СТАК = 64;
    public static boolean наСтенде = Boolean.getBoolean("mcfriend.blocks.stand");
    private static final boolean СТЕНД = System.getProperty("fabric-api.gametest") != null;
    static final double ДОМ = 32.0;
    static final double ИСКАТЬ_ДО = 64.0;
    static final int ПРЕДЕЛ_ДОМА = 8;
    static final int РАДИУС_С = 2;
    static final int ПРЕДЕЛ_РЯДОМ = 5;
    static final int ТЫ_СТОИШЬ = 60;
    static final double ТЫ_РЯДОМ = 6.0;
    static final double ТЫ_СДВИНУЛСЯ = 1.0;
    static final long ДНЁМ_ДО = 11000L;
    static final long ЗАКАТ = 11500L;
    static final int ИСКАТЬ_СНОВА = 1200;
    static final int ГОДНЫХ_У_МЕСТА = 15;
    static final int ГОДНЫХ_РЯДОМ = 4;
    static final int РЯДОМ_СКАЗАТЬ_СНОВА = 600;
    private boolean нужда;
    private Яма место;
    private boolean переехало;
    private boolean сказалУход;
    private boolean негде;
    private boolean неясно;
    private long искалВ = -1200L;
    private final List<class_2338> плохие = new ArrayList<class_2338>();
    private boolean просил;
    private BoryaEntity.Подобрал виделПодарок;
    private class_1657 тыБлизко;
    private class_243 тыГде;
    private long тыСтоишьС;
    private boolean рядом;
    private boolean уВхода;
    private boolean тут;
    private class_243 тутПустоГде;
    private long тутВ = -1L;
    private class_2338 тутГде;
    private long тутИскалВ;
    private class_243 рядомПустоГде;
    private long рядомСказалВ = -600L;
    private long отпустилВ;
    private boolean отпущен;
    private Яма ямаУВхода;
    private class_2338 входЯмы;
    private long искалУВходаВ = -1200L;
    static final long ТУТ_МЕЖДУ = 400L;
    private static final int[][] СОСЕДИ_ТУТ = new int[][]{{5, 0}, {-5, 0}, {0, 5}, {0, -5}, {4, 4}, {4, -4}, {-4, 4}, {-4, -4}};
    static final int ОБХОД = 60000;

    static boolean выключен() {
        return СТЕНД && !наСтенде;
    }

    public static int всего(BoryaEntity who) {
        class_1263 class_12632 = who.bag();
        if (!(class_12632 instanceof МешокБори)) {
            return 0;
        }
        МешокБори мешок = (МешокБори)class_12632;
        class_1799 рука = who.method_6047();
        return мешок.блоковВЯчейке() + мешок.блоковВМешке() + (МешокБори.блок(рука) ? рука.method_7947() : 0);
    }

    public boolean нужда() {
        return this.нужда;
    }

    public float доляВОкне(BoryaEntity who) {
        return this.нужда ? Math.min(1.0f, (float)ЗапасБлоков.всего(who) / 128.0f) : -1.0f;
    }

    boolean можноРядом() {
        return this.рядом;
    }

    boolean можноУВхода() {
        return this.уВхода;
    }

    boolean отпущен() {
        return this.отпущен;
    }

    boolean можноТут() {
        return this.тут;
    }

    boolean держитТут(long сейчас) {
        return this.отпущен && this.нужда && this.тутВ >= 0L && сейчас - this.тутВ <= 400L;
    }

    void тутПусто(BoryaEntity who) {
        this.тутПустоГде = who.method_19538();
        this.тут = false;
    }

    public void отпустил() {
        this.отпущен = true;
        this.отпустилВ = 0L;
        this.тутВ = -1L;
        McFriend.LOGGER.info("Боря: блоки — ты отпустил: не в походе, рядом с тобой не копаю");
    }

    class_1657 тыБлизко() {
        return this.тыБлизко;
    }

    Яма место() {
        return this.место;
    }

    boolean переехало() {
        return this.переехало;
    }

    boolean сказалУход() {
        return this.сказалУход;
    }

    void сказалУход(boolean было) {
        this.сказалУход = было;
        this.переехало = false;
    }

    void рядомПусто() {
        this.рядомПустоГде = this.тыГде;
        this.рядом = false;
    }

    boolean рядомСказать(long сейчас) {
        if (сейчас - this.рядомСказалВ < 600L) {
            return false;
        }
        this.рядомСказалВ = сейчас;
        return true;
    }

    void плохоеМесто() {
        if (this.место != null) {
            this.плохие.add(this.место.центр);
            McFriend.LOGGER.info("Боря: блоки — до места {} не дойти, ищу другое", (Object)this.место.центр.method_23854());
            this.место = null;
            this.искалВ = -1200L;
        }
    }

    void плохоеУВхода() {
        if (this.ямаУВхода != null) {
            this.плохие.add(this.ямаУВхода.центр);
            McFriend.LOGGER.info("Боря: блоки — у входа место {} не выходит, ищу другое", (Object)this.ямаУВхода.центр.method_23854());
            this.ямаУВхода = null;
            this.искалУВходаВ = -1200L;
        }
    }

    public void тик(BoryaEntity who) {
        int всего;
        class_1937 class_19372 = who.method_37908();
        if (!(class_19372 instanceof class_3218)) {
            return;
        }
        class_3218 мир = (class_3218)class_19372;
        if (ЗапасБлоков.выключен()) {
            class_1263 class_12632;
            if (who.field_6012 % 10 == 0 && (class_12632 = who.bag()) instanceof МешокБори) {
                МешокБори мешок = (МешокБори)class_12632;
                мешок.добратьБлоки();
            }
            this.нужда = false;
            this.рядом = false;
            this.уВхода = false;
            this.тут = false;
            return;
        }
        BoryaEntity.Подобрал п = who.подобрал();
        if (п != null && п != this.виделПодарок) {
            this.виделПодарок = п;
            this.подарок(who, п);
        }
        if (who.field_6012 % 10 != 0) {
            return;
        }
        class_1263 class_12633 = who.bag();
        if (class_12633 instanceof МешокБори) {
            МешокБори мешок = (МешокБори)class_12633;
            мешок.добратьБлоки();
        }
        if ((всего = ЗапасБлоков.всего(who)) < 16 && !this.нужда) {
            this.нужда = true;
            McFriend.LOGGER.info("Боря: блоки — осталось {}, нужны", (Object)всего);
        }
        if (всего >= 128 && this.нужда) {
            this.нужда = false;
            this.сказалУход = false;
            McFriend.LOGGER.info("Боря: блоки — полно, {}", (Object)всего);
        }
        if (всего >= 16) {
            this.просил = false;
        }
        if (this.отпущен && this.отпустилВ == 0L) {
            this.отпустилВ = мир.method_8510();
        }
        if (this.отпущен && (who.switched("ходить за мной") || who.tasks().current() instanceof Follow) && мир.method_8510() - this.отпустилВ > 40L) {
            this.отпущен = false;
            McFriend.LOGGER.info("Боря: блоки — снова за тобой: поход");
        }
        if (!who.шахта().ждётУВхода(who)) {
            this.ямаУВхода = null;
            this.входЯмы = null;
        }
        long сейчас = мир.method_8510();
        this.тыСтоишь(мир, who, сейчас);
        this.рядом = this.считатьРядом(мир, who, сейчас);
        this.уВхода = this.считатьУВхода(мир, who);
        this.тут = this.считатьТут(мир, who);
        if (this.тут || Блоки.копаетТут(who)) {
            this.тутВ = сейчас;
        }
        this.попросить(мир, who);
    }

    private boolean считатьТут(class_3218 мир, BoryaEntity who) {
        if (!this.нужда || !this.отпущен || this.уСвоегоДома(who) || who.ordered() || who.method_6113() || who.method_5799() || who.вОбмороке()) {
            return false;
        }
        if (!ЗапасБлоков.днём(мир) || Sleep.тыЛёг(мир, who) || who.meters().value("энергия") < 5.0 || мир.method_8419() && мир.method_8520(who.method_24515().method_10084())) {
            return false;
        }
        Task дело = who.tasks().current();
        if (дело != null && !(дело instanceof NothingToDo) && !(дело instanceof Блоки)) {
            return false;
        }
        class_2338 ноги = who.method_24515();
        if (this.можноТутГде(мир, who, ноги)) {
            this.тутГде = ноги;
            return true;
        }
        long сейчас = мир.method_8510();
        if (сейчас - this.тутИскалВ < 20L) {
            return false;
        }
        this.тутИскалВ = сейчас;
        for (int[] с : СОСЕДИ_ТУТ) {
            int z;
            int x = ноги.method_10263() + с[0];
            class_2338 где = new class_2338(x, мир.method_8624(class_2902.class_2903.field_13203, x, z = ноги.method_10260() + с[1]), z);
            if (Math.abs(где.method_10264() - ноги.method_10264()) > 3 || !this.можноТутГде(мир, who, где)) continue;
            this.тутГде = где;
            return true;
        }
        return false;
    }

    private boolean можноТутГде(class_3218 мир, BoryaEntity who, class_2338 где) {
        if (this.тутПустоГде != null && class_243.method_24955((class_2382)где).method_1022(this.тутПустоГде) < 3.0) {
            return false;
        }
        return Яма.рядом(мир, где).годных(мир, who.дом().дом(), null, 4) >= 4;
    }

    class_2338 тутГде() {
        return this.тутГде;
    }

    private void тыСтоишь(class_3218 мир, BoryaEntity who, long сейчас) {
        class_1657 ты = мир.method_18460((class_1297)who, 8.0);
        if (ты == null || ты.method_7325()) {
            this.тыБлизко = null;
            this.тыГде = null;
            return;
        }
        if (ты != this.тыБлизко || this.тыГде == null || ты.method_19538().method_1022(this.тыГде) > 1.0) {
            this.тыБлизко = ты;
            this.тыГде = ты.method_19538();
            this.тыСтоишьС = сейчас;
        }
    }

    private boolean считатьРядом(class_3218 мир, BoryaEntity who, long сейчас) {
        Follow за;
        if (!this.нужда || this.отпущен || this.тыБлизко == null || сейчас - this.тыСтоишьС < 60L || this.тыГде == this.рядомПустоГде) {
            return false;
        }
        if (who.ordered() || who.method_6113() || who.method_5799() || who.вОбмороке() || this.уСвоегоДома(who) || (double)who.method_5739((class_1297)this.тыБлизко) > 6.0) {
            return false;
        }
        if (!ЗапасБлоков.днём(мир) || Sleep.тыЛёг(мир, who) || who.meters().value("энергия") < 5.0 || мир.method_8419() && мир.method_8520(this.тыБлизко.method_24515().method_10084())) {
            return false;
        }
        Task дело = who.tasks().current();
        if (!(дело == null || дело instanceof NothingToDo || дело instanceof Блоки || дело instanceof Follow && (за = (Follow)дело).стоитРядом(who))) {
            return false;
        }
        return Яма.рядом(мир, this.тыБлизко.method_24515()).годных(мир, who.дом().дом(), this.тыБлизко, 4) >= 4;
    }

    private boolean считатьУВхода(class_3218 мир, BoryaEntity who) {
        Task дело = who.tasks().current();
        if (!this.нужда || !(дело instanceof УВхода) && !(дело instanceof Блоки) || !who.шахта().ждётУВхода(who) || who.method_5799()) {
            return false;
        }
        if (!ЗапасБлоков.днём(мир) || who.meters().value("энергия") < 5.0 || мир.method_8419() && мир.method_8520(who.method_24515().method_10084())) {
            return false;
        }
        return this.ямаУВхода(мир, who) != null;
    }

    Яма ямаУВхода(class_3218 мир, BoryaEntity who) {
        Яма тут;
        class_2338 вход = who.шахта().вход();
        if (вход == null) {
            return null;
        }
        if (this.ямаУВхода != null && вход.equals((Object)this.входЯмы) && !this.ямаУВхода.кончилось) {
            return this.ямаУВхода;
        }
        long сейчас = мир.method_8510();
        if (сейчас - this.искалУВходаВ < 1200L) {
            return null;
        }
        this.искалУВходаВ = сейчас;
        this.ямаУВхода = null;
        class_2338 ц = this.найтиМесто(мир, who, who.дом().дом(), вход);
        if (ц == null && (тут = Яма.уНог(мир, who.method_24515(), 8, 2, 2)).годных(мир, who.дом().дом(), null, 4) >= 4) {
            this.ямаУВхода = тут;
            this.входЯмы = вход.method_10062();
            McFriend.LOGGER.info("Боря: блоки — у входа {} места нет, копаю ямой вокруг себя", (Object)вход.method_23854());
            return this.ямаУВхода;
        }
        if (ц == null) {
            if (this.неясно) {
                this.искалУВходаВ = сейчас - 1200L + 200L;
                McFriend.LOGGER.info("Боря: блоки — у входа {} не понял, куда дойду, жду", (Object)вход.method_23854());
            } else {
                McFriend.LOGGER.info("Боря: блоки — у входа {} земли до {} блоков нет", (Object)вход.method_23854(), (Object)64);
            }
            return null;
        }
        this.ямаУВхода = Яма.снять(мир, ц, 8, 2, 2);
        this.входЯмы = вход.method_10062();
        McFriend.LOGGER.info("Боря: блоки — место у входа в шахту {}, от входа {} бл", (Object)ц.method_23854(), (Object)String.format("%.0f", Math.hypot(ц.method_10263() - вход.method_10263(), ц.method_10260() - вход.method_10260())));
        return this.ямаУВхода;
    }

    private void попросить(class_3218 мир, BoryaEntity who) {
        if (this.просил || !this.негде || ЗапасБлоков.всего(who) >= 16 || who.злится() || who.field_6012 % 40 != 0) {
            return;
        }
        Task дело = who.tasks().current();
        if (!(дело == null || дело instanceof NothingToDo || дело instanceof HomeIdle || дело instanceof Follow)) {
            return;
        }
        class_1657 ты = мир.method_18460((class_1297)who, 8.0);
        if (!(ты instanceof class_3222) || ты.method_7325() || !who.method_6057((class_1297)ты)) {
            return;
        }
        if (who.ответить(Lines.БЛОКИ_ДАЙ, ты)) {
            this.просил = true;
            McFriend.LOGGER.info("Боря: блоки — земли рядом нет, попросил у тебя");
        }
    }

    private void подарок(BoryaEntity who, BoryaEntity.Подобрал п) {
        if (п.от() == null || !МешокБори.блок(п.что())) {
            return;
        }
        int до = ЗапасБлоков.всего(who) - п.что().method_7947();
        if (ЗапасДерева.камняНеХватало(who, п, who.запасДерева().нужны())) {
            McFriend.LOGGER.info("Боря: блоки — ты дал {} {}, было {}: спасибо — за камень на вещи", new Object[]{п.что().method_7947(), п.что().method_7909(), до});
            return;
        }
        class_1937 class_19372 = who.method_37908();
        if (class_19372 instanceof class_3218) {
            class_3218 мир = (class_3218)class_19372;
            if (who.запасЖелеза().каменьНаПечку(who, мир, п)) {
                McFriend.LOGGER.info("Боря: блоки — ты дал {} {}, было {}: спасибо — за булыжник на печку", new Object[]{п.что().method_7947(), п.что().method_7909(), до});
                return;
            }
        }
        if (до < 128) {
            who.ответить(Lines.БЛОКИ_СПАСИБО, п.от());
        } else if (до >= 192) {
            who.ответить(Lines.БЛОКИ_МНОГО, п.от());
        }
        McFriend.LOGGER.info("Боря: блоки — ты дал {} {}, было {}", new Object[]{п.что().method_7947(), п.что().method_7909(), до});
    }

    static boolean днём(class_3218 мир) {
        long t = мир.method_8532() % 24000L;
        return t < 11000L || t >= 23460L;
    }

    static boolean закат(class_3218 мир) {
        long t = мир.method_8532() % 24000L;
        return t >= 11500L && t < 23460L;
    }

    boolean уСвоегоДома(BoryaEntity who) {
        HomeMemory.Дом дом = who.дом().дом();
        if (дом == null) {
            return false;
        }
        if (ЗапасБлоков.отКраяДома(дом, who.method_23317(), who.method_23321()) <= 32.0) {
            return true;
        }
        return this.место != null && Math.hypot(who.method_23317() - ((double)this.место.центр.method_10263() + 0.5), who.method_23321() - ((double)this.место.центр.method_10260() + 0.5)) <= (double)(this.место.радиус + 8);
    }

    public static double отКраяДома(HomeMemory.Дом дом, double x, double z) {
        float[] xs = дом.углыX();
        float[] zs = дом.углыZ();
        int n = xs.length;
        if (n < 3) {
            return Math.hypot(x - дом.x(), z - дом.z());
        }
        boolean внутри = true;
        for (int i = 0; i < n; ++i) {
            int j = (i + 1) % n;
            if (!((double)(xs[j] - xs[i]) * (z - (double)zs[i]) - (double)(zs[j] - zs[i]) * (x - (double)xs[i]) < -1.0E-9)) continue;
            внутри = false;
            break;
        }
        if (внутри) {
            return 0.0;
        }
        double ближе = Double.MAX_VALUE;
        for (int i = 0; i < n; ++i) {
            int j = (i + 1) % n;
            double bx = xs[j];
            double ax = xs[i];
            double dx = bx - ax;
            double bz = zs[j];
            double az = zs[i];
            double dz = bz - az;
            double длина = dx * dx + dz * dz;
            double t = длина <= 1.0E-9 ? 0.0 : class_3532.method_15350((double)(((x - ax) * dx + (z - az) * dz) / длина), (double)0.0, (double)1.0);
            ближе = Math.min(ближе, Math.hypot(x - (ax + t * dx), z - (az + t * dz)));
        }
        return ближе;
    }

    Яма место(BoryaEntity who, class_3218 мир, HomeMemory.Дом дом) {
        long сейчас;
        if (this.место != null) {
            if (ЗапасБлоков.отКраяДома(дом, (double)this.место.центр.method_10263() + 0.5, (double)this.место.центр.method_10260() + 0.5) <= 32.0) {
                McFriend.LOGGER.info("Боря: блоки — дом подрос, моё место {} теперь у дома, ищу новое", (Object)this.место.центр.method_23854());
                this.место = null;
                this.переехало = true;
                this.искалВ = -1200L;
            } else if (this.место.кончилось) {
                McFriend.LOGGER.info("Боря: блоки — место {} выкопано, ищу новое", (Object)this.место.центр.method_23854());
                this.место = null;
                this.искалВ = -1200L;
            } else {
                return this.место;
            }
        }
        if ((сейчас = мир.method_8510()) - this.искалВ < 1200L) {
            return null;
        }
        this.искалВ = сейчас;
        class_2338 ц = this.найтиМесто(мир, who, дом, null);
        if (ц == null && this.неясно) {
            this.искалВ = сейчас - 1200L + 200L;
            return null;
        }
        if (ц == null) {
            if (!this.негде) {
                McFriend.LOGGER.info("Боря: блоки — земли до {} блоков от дома нет", (Object)64);
            }
            this.негде = true;
            return null;
        }
        this.негде = false;
        this.место = Яма.снять(мир, ц, 8, 2, 2);
        McFriend.LOGGER.info("Боря: блоки — место копать {}, от дома {} бл", (Object)ц.method_23854(), (Object)String.format("%.0f", ЗапасБлоков.отКраяДома(дом, (double)ц.method_10263() + 0.5, (double)ц.method_10260() + 0.5)));
        return this.место;
    }

    /*
     * Unable to fully structure code
     */
    private class_2338 найтиМесто(class_3218 мир, BoryaEntity who, HomeMemory.Дом дом, class_2338 откуда) {
        this.неясно = false;
        старт = null;
        if (дом != null && (BoryaBed.вДоме(дом, who.method_24515()) || ЗапасБлоков.отКраяДома(дом, who.method_23317(), who.method_23321()) <= 0.0) && (старт = ЗапасБлоков.заДверью(мир, who, дом)) == null) {
            this.неясно = true;
            return null;
        }
        if (откуда != null) {
            x0 = x1 = (double)откуда.method_10263();
            z0 = z1 = (double)откуда.method_10260();
        } else {
            xs = дом.углыX();
            zs = дом.углыZ();
            x0 = дом.x() - 8.0;
            x1 = дом.x() + 8.0;
            z0 = дом.z() - 8.0;
            z1 = дом.z() + 8.0;
            for (i = 0; i < xs.length; ++i) {
                x0 = Math.min(x0, (double)xs[i]);
                x1 = Math.max(x1, (double)xs[i]);
                z0 = Math.min(z0, (double)zs[i]);
                z1 = Math.max(z1, (double)zs[i]);
            }
        }
        ox0 = class_3532.method_15357((double)(x0 - 64.0 - 8.0));
        ox1 = class_3532.method_15384((double)(x1 + 64.0 + 8.0));
        oz0 = class_3532.method_15357((double)(z0 - 64.0 - 8.0));
        oz1 = class_3532.method_15384((double)(z1 + 64.0 + 8.0));
        v0 = дойдёт = откуда != null ? null : ЗапасБлоков.обход(мир, who, дом, ox0, ox1, oz0, oz1, старт);
        if (дойдёт != null && дойдёт.size() < 100) {
            this.неясно = true;
            return null;
        }
        кандидаты = new ArrayList<double[]>();
        for (x = class_3532.method_15357((double)(x0 - 64.0)); x <= class_3532.method_15384((double)(x1 + 64.0)); x += 4) {
            for (z = class_3532.method_15357((double)(z0 - 64.0)); z <= class_3532.method_15384((double)(z1 + 64.0)); z += 4) {
                v1 = д = откуда != null ? Math.hypot(x - откуда.method_10263(), z - откуда.method_10260()) : ЗапасБлоков.отКраяДома(дом, (double)x + 0.5, (double)z + 0.5);
                if (дом == null) ** GOTO lbl-1000
                v2 = откуда == null ? д : ЗапасБлоков.отКраяДома(дом, (double)x + 0.5, (double)z + 0.5);
                if (v2 <= 35.0) {
                    v3 = true;
                } else lbl-1000:
                // 2 sources

                {
                    v3 = уДома = false;
                }
                if (уДома || д > 64.0 || дойдёт != null && !дойдёт.contains(ЗапасБлоков.столб(x, z))) continue;
                плохое = false;
                for (class_2338 п : this.плохие) {
                    if (Math.abs(п.method_10263() - x) > 8 || Math.abs(п.method_10260() - z) > 8) continue;
                    плохое = true;
                    break;
                }
                if (плохое) continue;
                кандидаты.add(new double[]{x, z, д});
            }
        }
        кандидаты.sort((Comparator)LambdaMetafactory.metafactory(null, null, null, (Ljava/lang/Object;Ljava/lang/Object;)I, lambda$найтиМесто$0(double[] double[] ), ([D[D)I)());
        поставил = Placed.of(мир);
        лучшее = null;
        первоеД = 0.0;
        лучшийСклон = -1;
        проверено = 0;
        for (double[] к : кандидаты) {
            if (лучшее != null && к[2] > первоеД + 8.0 || ++проверено > 120) break;
            x = (int)к[0];
            z = (int)к[1];
            верх = new class_2338(x, Яма.верхСтолба(мир, x, z), z);
            if (!Яма.земля(мир.method_8320(верх))) continue;
            годных = 0;
            низ = 0x7FFFFFFF;
            выс = -2147483648;
            for (dx = -2; dx <= 2; ++dx) {
                for (dz = -2; dz <= 2; ++dz) {
                    клетка = new class_2338(x + dx, Яма.верхСтолба(мир, x + dx, z + dz), z + dz);
                    if (!Яма.можноКопать(мир, клетка, дом, null)) continue;
                    ++годных;
                    низ = Math.min(низ, клетка.method_10264());
                    выс = Math.max(выс, клетка.method_10264());
                }
            }
            if (годных < 15 || поставил.естьРядом(верх, 8)) continue;
            склон = выс - низ;
            if (лучшее == null) {
                первоеД = к[2];
            }
            if (лучшее != null && склон <= лучшийСклон) continue;
            лучшее = верх;
            лучшийСклон = склон;
        }
        return лучшее;
    }

    static class_2338 заДверью(class_3218 мир, BoryaEntity who, HomeMemory.Дом дом) {
        class_2338 где;
        float[] xs = дом.углыX();
        float[] zs = дом.углыZ();
        if (xs.length < 3) {
            return null;
        }
        int x0 = Integer.MAX_VALUE;
        int x1 = Integer.MIN_VALUE;
        int z0 = Integer.MAX_VALUE;
        int z1 = Integer.MIN_VALUE;
        for (int i = 0; i < xs.length; ++i) {
            x0 = Math.min(x0, class_3532.method_15375((float)xs[i]));
            x1 = Math.max(x1, class_3532.method_15386((float)xs[i]));
            z0 = Math.min(z0, class_3532.method_15375((float)zs[i]));
            z1 = Math.max(z1, class_3532.method_15386((float)zs[i]));
        }
        class_2338 дверь = null;
        class_2338 проём = null;
        double дверьБлиже = Double.MAX_VALUE;
        double проёмБлиже = Double.MAX_VALUE;
        for (int y = дом.низ() - 1; y <= дом.низ() + 2; ++y) {
            for (int x = x0 - 1; x <= x1 + 1; ++x) {
                for (int z = z0 - 1; z <= z1 + 1; ++z) {
                    class_2338 п = new class_2338(x, y, z);
                    class_2680 s = мир.method_8320(п);
                    if (s.method_26204() instanceof class_2323 && s.method_11654((class_2769)class_2323.field_10946) == class_2756.field_12607) {
                        class_2350 к = (class_2350)s.method_11654((class_2769)class_2323.field_10938);
                        for (class_2338 у : new class_2338[]{п.method_10093(к), п.method_10093(к.method_10153())}) {
                            double д;
                            class_2338 ноги = ЗапасБлоков.снаружиВстать(мир, дом, у);
                            double d = д = ноги == null ? Double.MAX_VALUE : who.method_5707(class_243.method_24955((class_2382)ноги));
                            if (!(д < дверьБлиже)) continue;
                            дверьБлиже = д;
                            дверь = ноги;
                        }
                        continue;
                    }
                    if (дверь != null || !BoryaBed.вДоме(дом, п) || !ЗапасБлоков.встать(мир, п)) continue;
                    for (class_2350 к : class_2350.class_2353.field_11062) {
                        class_2338 ноги = ЗапасБлоков.снаружиВстать(мир, дом, п.method_10093(к));
                        double d = ноги == null ? Double.MAX_VALUE : who.method_5707(class_243.method_24955((class_2382)ноги));
                        double д = d;
                        if (!(д < проёмБлиже)) continue;
                        проёмБлиже = д;
                        проём = ноги;
                    }
                }
            }
        }
        class_2338 class_23382 = где = дверь != null ? дверь : проём;
        if (где != null) {
            McFriend.LOGGER.info("Боря: блоки — я в доме, место ищу от {} {}", (Object)(дверь != null ? "двери" : "проёма"), (Object)где.method_23854());
        }
        return где;
    }

    private static class_2338 снаружиВстать(class_3218 мир, HomeMemory.Дом дом, class_2338 у) {
        if (BoryaBed.вДоме(дом, у) || ЗапасБлоков.отКраяДома(дом, (double)у.method_10263() + 0.5, (double)у.method_10260() + 0.5) <= 0.0) {
            return null;
        }
        for (int вниз = 0; вниз <= 2; ++вниз) {
            class_2338 ноги = у.method_10087(вниз);
            if (ЗапасБлоков.встать(мир, ноги)) {
                return ноги;
            }
            if (мир.method_8320(ноги).method_26220((class_1922)мир, ноги).method_1110()) continue;
            return null;
        }
        return null;
    }

    private static boolean встать(class_3218 мир, class_2338 ноги) {
        return мир.method_8320(ноги).method_26220((class_1922)мир, ноги).method_1110() && мир.method_8316(ноги).method_15769() && мир.method_8320(ноги.method_10084()).method_26220((class_1922)мир, ноги.method_10084()).method_1110() && !мир.method_8320(ноги.method_10074()).method_26220((class_1922)мир, ноги.method_10074()).method_1110();
    }

    private static long столб(int x, int z) {
        return (long)x << 32 | (long)z & 0xFFFFFFFFL;
    }

    private static LongOpenHashSet обход(class_3218 мир, BoryaEntity who, HomeMemory.Дом дом, int x0, int x1, int z0, int z1, class_2338 старт) {
        LongOpenHashSet был = new LongOpenHashSet();
        ArrayDeque<int[]> очередь = new ArrayDeque<int[]>();
        int sx = старт != null ? старт.method_10263() : who.method_31477();
        int sz = старт != null ? старт.method_10260() : who.method_31479();
        int sy = старт != null ? старт.method_10264() - 1 : class_3532.method_15357((double)(who.method_23318() + 0.01)) - 1;
        был.add(ЗапасБлоков.столб(sx, sz));
        очередь.add(new int[]{sx, sz, sy});
        if (мир.method_8624(class_2902.class_2903.field_13203, sx, sz) - 1 > sy + 1) {
            for (int dx = -6; dx <= 6; ++dx) {
                for (int dz = -6; dz <= 6; ++dz) {
                    int y;
                    int x = sx + dx;
                    int z = sz + dz;
                    if (x < x0 || x > x1 || z < z0 || z > z1 || !мир.method_22340(new class_2338(x, 0, z)) || Math.abs((y = мир.method_8624(class_2902.class_2903.field_13203, x, z) - 1) - sy) > 1 || !был.add(ЗапасБлоков.столб(x, z))) continue;
                    очередь.add(new int[]{x, z, y});
                }
            }
        }
        int[][] стороны = new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
        Placed поставил = Placed.of(мир);
        while (!очередь.isEmpty() && был.size() < 60000) {
            int[] к = (int[])очередь.poll();
            for (int[] с : стороны) {
                int ny;
                class_2338 верх;
                int nx = к[0] + с[0];
                int nz = к[1] + с[1];
                if (nx < x0 || nx > x1 || nz < z0 || nz > z1 || был.contains(ЗапасБлоков.столб(nx, nz)) || !мир.method_22340(new class_2338(nx, 0, nz)) || мир.method_8316(верх = new class_2338(nx, ny = мир.method_8624(class_2902.class_2903.field_13203, nx, nz) - 1, nz)).method_15767(class_3486.field_15518) || дом != null && BoryaBed.вДоме(дом, new class_2338(nx, дом.низ(), nz)) || (ny - к[2] > 1 || к[2] - ny > 3) && (!Terrain.natural(мир.method_8320(верх)) || поставил.есть(верх))) continue;
                был.add(ЗапасБлоков.столб(nx, nz));
                очередь.add(new int[]{nx, nz, ny});
            }
        }
        return был;
    }

    public void сохранить(class_2487 tag) {
        tag.method_10556("БлокиНужда", this.нужда);
        tag.method_10556("БлокиСказалУход", this.сказалУход);
        tag.method_10556("БлокиПереехало", this.переехало);
        tag.method_10556("БлокиОтпущен", this.отпущен);
        if (this.место != null) {
            tag.method_10544("БлокиМесто", this.место.центр.method_10063());
            tag.method_10539("БлокиВерх", this.место.верх);
            tag.method_10569("БлокиРадиус", this.место.радиус);
        }
    }

    public void прочитать(class_2487 tag) {
        int n;
        int[] верх;
        this.нужда = tag.method_10577("БлокиНужда");
        this.сказалУход = tag.method_10577("БлокиСказалУход");
        this.переехало = tag.method_10577("БлокиПереехало");
        this.отпущен = tag.method_10577("БлокиОтпущен");
        this.отпустилВ = 0L;
        this.место = null;
        if (tag.method_10545("БлокиМесто") && tag.method_10545("БлокиВерх") && (верх = tag.method_10561("БлокиВерх")).length == (n = 17) * n) {
            this.место = new Яма(class_2338.method_10092((long)tag.method_10537("БлокиМесто")), 8, 2, верх, Math.max(2, tag.method_10550("БлокиРадиус")));
        }
    }

    private static /* synthetic */ int lambda$найтиМесто$0(double[] а, double[] б) {
        return Double.compare(а[2], б[2]);
    }

    static final class Яма {
        final class_2338 центр;
        final int предел;
        final int слоёв;
        final int[] верх;
        int радиус;
        boolean кончилось;
        final Set<Long> пропущено = new HashSet<Long>();
        static final int РЯДОМ_ПО_ВЫСОТЕ = 2;

        Яма(class_2338 центр, int предел, int слоёв, int[] верх, int радиус) {
            this.центр = центр.method_10062();
            this.предел = предел;
            this.слоёв = слоёв;
            this.верх = верх;
            this.радиус = Math.min(радиус, предел);
        }

        static Яма снять(class_3218 мир, class_2338 центр, int предел, int слоёв, int радиус) {
            int n = 2 * предел + 1;
            int[] верх = new int[n * n];
            for (int dx = -предел; dx <= предел; ++dx) {
                for (int dz = -предел; dz <= предел; ++dz) {
                    int z;
                    int x = центр.method_10263() + dx;
                    верх[(dx + предел) * n + dz + предел] = мир.method_22340(new class_2338(x, 0, z = центр.method_10260() + dz)) ? Яма.верхСтолба(мир, x, z) : Integer.MIN_VALUE;
                }
            }
            return new Яма(центр, предел, слоёв, верх, радиус);
        }

        static Яма рядом(class_3218 мир, class_2338 где) {
            return Яма.уНог(мир, где, 5, 1, 5);
        }

        static Яма уНог(class_3218 мир, class_2338 где, int предел, int слоёв, int радиус) {
            Яма я = Яма.снять(мир, где, предел, слоёв, радиус);
            for (int i = 0; i < я.верх.length; ++i) {
                if (я.верх[i] == Integer.MIN_VALUE || Math.abs(я.верх[i] - (где.method_10264() - 1)) <= 2) continue;
                я.верх[i] = Integer.MIN_VALUE;
            }
            return я;
        }

        static int верхСтолба(class_3218 мир, int x, int z) {
            int y = мир.method_8624(class_2902.class_2903.field_13203, x, z) - 1;
            if (мир.method_8320(new class_2338(x, y, z)).method_27852(class_2246.field_10477)) {
                --y;
            }
            return y;
        }

        static boolean земля(class_2680 s) {
            return s.method_27852(class_2246.field_10219) || s.method_27852(class_2246.field_10566) || s.method_27852(class_2246.field_10520) || s.method_27852(class_2246.field_10402);
        }

        static boolean сверхуМожно(class_2680 s) {
            return s.method_26215() || s.method_27852(class_2246.field_10477) || s.method_27852(class_2246.field_10479) || s.method_27852(class_2246.field_10214) || s.method_27852(class_2246.field_10112) || s.method_27852(class_2246.field_10313) || s.method_27852(class_2246.field_10428);
        }

        static boolean можноКопать(class_3218 мир, class_2338 к, HomeMemory.Дом дом, class_1657 ты) {
            if (!(мир.method_8477(к) && Яма.земля(мир.method_8320(к)) && Яма.сверхуМожно(мир.method_8320(к.method_10084())))) {
                return false;
            }
            int небо = мир.method_8624(class_2902.class_2903.field_13197, к.method_10263(), к.method_10260());
            for (int y = к.method_10264() + 2; y < небо && y < к.method_10264() + 24; ++y) {
                if (Яма.сверхуМожно(мир.method_8320(new class_2338(к.method_10263(), y, к.method_10260())))) continue;
                return false;
            }
            class_2338 под = к.method_10074();
            if (мир.method_8320(под).method_26220((class_1922)мир, под).method_1110()) {
                return false;
            }
            for (int dx = -1; dx <= 1; ++dx) {
                for (int dy = -1; dy <= 1; ++dy) {
                    for (int dz = -1; dz <= 1; ++dz) {
                        if (мир.method_8316(к.method_10069(dx, dy, dz)).method_15769()) continue;
                        return false;
                    }
                }
            }
            Placed поставил = Placed.of(мир);
            if (поставил.естьРядом(к, 1)) {
                return false;
            }
            if (дом != null && (BoryaBed.вДоме(дом, к) || ЗапасБлоков.отКраяДома(дом, (double)к.method_10263() + 0.5, (double)к.method_10260() + 0.5) <= 32.0)) {
                return false;
            }
            return ты == null || Math.abs((double)к.method_10263() + 0.5 - ты.method_23317()) >= 1.3 || Math.abs((double)к.method_10260() + 0.5 - ты.method_23321()) >= 1.3 || (double)к.method_10264() >= ты.method_23318() || (double)к.method_10264() < ты.method_23318() - 3.0;
        }

        private int верх(int dx, int dz) {
            int n = 2 * this.предел + 1;
            return this.верх[(dx + this.предел) * n + dz + this.предел];
        }

        class_2338 следующая(class_3218 мир, BoryaEntity who, HomeMemory.Дом дом, class_1657 ты) {
            while (true) {
                class_2338 лучшая = null;
                double ближе = Double.MAX_VALUE;
                for (int слой = 0; слой < this.слоёв; ++слой) {
                    int r = this.радиус - слой;
                    for (int dx = -r; dx <= r; ++dx) {
                        for (int dz = -r; dz <= r; ++dz) {
                            double д;
                            class_2338 к;
                            int в = this.верх(dx, dz);
                            if (в == Integer.MIN_VALUE || this.пропущено.contains((к = new class_2338(this.центр.method_10263() + dx, в - слой, this.центр.method_10260() + dz)).method_10063()) || !Яма.можноКопать(мир, к, дом, ты) || !((д = who.method_5707(class_243.method_24953((class_2382)к))) < ближе)) continue;
                            ближе = д;
                            лучшая = к;
                        }
                    }
                }
                if (лучшая != null) {
                    return лучшая;
                }
                if (this.радиус >= this.предел) {
                    this.кончилось = true;
                    return null;
                }
                ++this.радиус;
            }
        }

        int годных(class_3218 мир, HomeMemory.Дом дом, class_1657 ты, int хватит) {
            int годных = 0;
            for (int слой = 0; слой < this.слоёв; ++слой) {
                int r = this.радиус - слой;
                for (int dx = -r; dx <= r; ++dx) {
                    for (int dz = -r; dz <= r; ++dz) {
                        int в = this.верх(dx, dz);
                        if (в == Integer.MIN_VALUE || !Яма.можноКопать(мир, new class_2338(this.центр.method_10263() + dx, в - слой, this.центр.method_10260() + dz), дом, ты) || ++годных < хватит) continue;
                        return годных;
                    }
                }
            }
            return годных;
        }
    }
}

