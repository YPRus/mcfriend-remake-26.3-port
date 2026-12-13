/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.food.Food;
import net.donila.friend.meter.Meter;
import net.donila.friend.mind.Settings;
import net.donila.friend.move.Terrain;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.donila.friend.task.Gaze;
import net.donila.friend.task.Pillar;
import net.donila.friend.task.Task;
import net.donila.friend.task.ПодЗемлёй;
import net.donila.friend.task.Поесть;
import net.donila.friend.task.Посылка;
import net.donila.friend.task.Теснота;
import net.minecraft.class_1263;
import net.minecraft.class_1268;
import net.minecraft.class_1297;
import net.minecraft.class_1304;
import net.minecraft.class_1542;
import net.minecraft.class_1657;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_1922;
import net.minecraft.class_1937;
import net.minecraft.class_2338;
import net.minecraft.class_238;
import net.minecraft.class_2382;
import net.minecraft.class_239;
import net.minecraft.class_243;
import net.minecraft.class_2680;
import net.minecraft.class_3218;
import net.minecraft.class_3417;
import net.minecraft.class_3419;
import net.minecraft.class_3532;
import net.minecraft.class_3959;
import net.minecraft.class_5803;

public final class Ягоды
implements Task {
    static final int RANK = 11;
    static final int ЛОЗА_ДАЛЬ = 8;
    static final double ДОТЯНЕТСЯ = 2.6;
    static final int ДОЛЬШЕ = 800;
    static final int ПОТОМ_РАЗ_ИЗ = 3;
    static final int СТОЛБ_ДО = 6;
    static final long НЕ_ДОСТАТЬ_ТИКОВ = 1200L;
    private static final Map<class_2338, Long> НЕ_ДОСТАТЬ = new HashMap<class_2338, Long>();
    private Шаг шаг = Шаг.ИДЁТ;
    private class_2338 лоза;
    private class_1657 ты;
    private int с;
    private final Посылка посылка = new Посылка();
    private int trip = -1;
    private boolean впервые;
    private boolean спросил;
    private boolean засвечусь;
    private boolean съел;
    private boolean кончил;
    private Pillar столб;
    private class_2338 низ;
    private int съедено;
    private boolean ест;
    private int наВерху;
    static final int НА_ВЕРХУ = 15;
    static final int ПОДНЯТЬ_ТИКОВ = 160;
    static final double ПОДНЯТЬ_ДАЛЬ = 6.0;
    static final String ХОЧУ = "ягоды";
    private long сбилВ = -1L;
    private long поднимаетС = -1L;
    private boolean ягодаВнизу;
    private class_1799 вМешке = class_1799.field_8037;
    private class_1799 костюм = class_1799.field_8037;
    private boolean вРуке;
    private int ждал;
    private int пауза;
    private int жевал;
    private int жевать;
    private static final Map<BoryaEntity, long[]> РЯДОМ = new WeakHashMap<BoryaEntity, long[]>();
    private int искалВ = -1073741824;
    private boolean нашёл;

    @Override
    public String name() {
        return "рвёт ягоды";
    }

    @Override
    public String doing() {
        return switch (this.шаг.ordinal()) {
            default -> throw new MatchException(null, null);
            case 0 -> "идёт к ягодам";
            case 1 -> "строит столб к ягодам";
            case 2 -> {
                if (this.съел) {
                    yield "съел ягоду";
                }
                yield "рвёт";
            }
            case 3 -> "поднимает ягоду";
            case 4 -> "жуёт ягоду";
            case 5 -> "разбирает столб";
        };
    }

    @Override
    public int rank() {
        return 11;
    }

    static boolean впервые(BoryaEntity who) {
        return who.met().встреч(Lines.ШАХТА_ЯГОДЫ_ЧТО) == 0;
    }

    static boolean голоден(BoryaEntity who) {
        double сыт = Поесть.сытость(who);
        return сыт < 5.0 && Поесть.выбрать(who, сыт).method_7960();
    }

    static boolean голодКЯгодам(BoryaEntity who, class_3218 мир) {
        if (!Ягоды.голоден(who) || !Теснота.подЗемлёй((class_1937)мир, who.method_24515())) {
            return false;
        }
        long[] было = РЯДОМ.get(who);
        if (было != null && (long)who.field_6012 - было[0] < 10L && (long)who.field_6012 >= было[0]) {
            return было[1] != 0L;
        }
        boolean есть = Ягоды.лоза(мир, who) != null;
        РЯДОМ.put(who, new long[]{who.field_6012, есть ? 1L : 0L});
        return есть;
    }

    @Override
    public boolean claims(BoryaEntity who) {
        boolean попробовать;
        class_3218 мир;
        if (who.tasks().current() == this) {
            return !this.кончил;
        }
        class_1937 class_19372 = who.method_37908();
        if (!(class_19372 instanceof class_3218 && Теснота.подЗемлёй((class_1937)(мир = (class_3218)class_19372), who.method_24515()) && ПодЗемлёй.свободен(who))) {
            return false;
        }
        if (Lines.ШАХТА_ПЫШНАЯ.equals((Object)ПодЗемлёй.пещера((class_1937)мир, who.method_24515())) && who.met().встреч(Lines.ШАХТА_ПЫШНАЯ) == 0) {
            return false;
        }
        class_1657 ты = ПодЗемлёй.ты(who);
        boolean bl = попробовать = Ягоды.впервые(who) && ты != null && (double)who.method_5739((class_1297)ты) <= 8.0;
        if (!попробовать && !Ягоды.голоден(who)) {
            return false;
        }
        if (who.field_6012 - this.искалВ >= 10 || who.field_6012 < this.искалВ) {
            this.искалВ = who.field_6012;
            this.нашёл = Ягоды.лоза(мир, who) != null;
        }
        return this.нашёл;
    }

    static class_2338 лоза(class_3218 мир, BoryaEntity who) {
        long сейчас = мир.method_8510();
        НЕ_ДОСТАТЬ.values().removeIf(до -> до <= сейчас);
        class_2338 я = who.method_24515();
        class_243 глаза = who.method_33571();
        class_2338 лучшая = null;
        double ближе = Double.MAX_VALUE;
        for (class_2338 к : class_2338.method_10097((class_2338)я.method_10069(-8, -2, -8), (class_2338)я.method_10069(8, 9, 8))) {
            class_243 ягода;
            double даль;
            class_2680 что = мир.method_8320(к);
            if (!(что.method_26204() instanceof class_5803) || !class_5803.method_33618((class_2680)что) || НЕ_ДОСТАТЬ.containsKey(к) || (даль = (ягода = class_243.method_24953((class_2382)к)).method_1025(глаза)) >= ближе || мир.method_17742(new class_3959(глаза, ягода, class_3959.class_3960.field_17558, class_3959.class_242.field_1348, (class_1297)who)).method_17783() != class_239.class_240.field_1333) continue;
            ближе = даль;
            лучшая = к.method_10062();
        }
        return лучшая;
    }

    @Override
    public void begin(BoryaEntity who) {
        class_2338 class_23382;
        class_1937 class_19372 = who.method_37908();
        if (class_19372 instanceof class_3218) {
            class_3218 мир = (class_3218)class_19372;
            class_23382 = Ягоды.лоза(мир, who);
        } else {
            class_23382 = null;
        }
        this.лоза = class_23382;
        this.ты = ПодЗемлёй.ты(who);
        this.с = who.field_6012;
        this.впервые = Ягоды.впервые(who);
        this.ест = Ягоды.голоден(who);
        this.съедено = 0;
        this.кончил = this.лоза == null;
        this.кЛозе();
        if (this.кончил) {
            this.нашёл = false;
            this.искалВ = who.field_6012;
        }
        if (!this.кончил) {
            who.строить(true);
            who.копатьЗаБлоками(true);
            McFriend.LOGGER.info("Боря: под землёй {} — рву светящиеся ягоды, {}", (Object)(this.впервые ? "впервые вижу" : "голоден"), (Object)this.лоза.method_23854());
        }
    }

    private void кЛозе() {
        this.шаг = Шаг.ИДЁТ;
        this.посылка.сброс();
        this.trip = -1;
        this.спросил = false;
        this.засвечусь = false;
        this.съел = false;
        this.низ = null;
        this.наВерху = 0;
        this.сбилВ = -1L;
        this.поднимаетС = -1L;
        this.ягодаВнизу = false;
    }

    @Override
    public void tick(BoryaEntity who) {
        class_2338 к;
        class_1937 class_19372;
        if (this.кончил || !((class_19372 = who.method_37908()) instanceof class_3218)) {
            return;
        }
        class_3218 мир = (class_3218)class_19372;
        if (who.field_6012 - this.с > 800 && this.шаг != Шаг.РАЗБИРАЕТ) {
            this.ест = false;
            if (this.столб != null) {
                this.шаг = Шаг.РАЗБИРАЕТ;
            } else {
                this.кончил = true;
            }
            return;
        }
        if (this.шаг == Шаг.РАЗБИРАЕТ) {
            if (this.столб == null || this.столб.разобрать(who, мир)) {
                this.столб = null;
                if (this.ягодаВнизу) {
                    this.ягодаВнизу = false;
                    this.шаг = Шаг.ПОДБИРАЕТ;
                    this.поднимаетС = мир.method_8510();
                    return;
                }
                this.дальше(who, мир);
            }
            return;
        }
        if (this.съел) {
            if (!who.bubble().моя(this)) {
                this.слезтьИли(who, мир);
            }
            return;
        }
        if (this.шаг == Шаг.ПОДБИРАЕТ) {
            this.подбирать(who, мир);
            return;
        }
        if (this.шаг == Шаг.ЖУЁТ) {
            this.жевать(who, мир);
            return;
        }
        if (this.впервые && this.ты != null && (double)who.method_5739((class_1297)this.ты) > 8.0 && !who.bubble().моя(this)) {
            McFriend.LOGGER.info("Боря: ягоды впервые — ты в {} бл, бросаю, иду к тебе", (Object)String.format(Locale.ROOT, "%.0f", Float.valueOf(who.method_5739((class_1297)this.ты))));
            this.бросить(who, мир);
            return;
        }
        class_2680 что = мир.method_8320(this.лоза);
        if (!(что.method_26204() instanceof class_5803) || !class_5803.method_33618((class_2680)что)) {
            this.слезтьИли(who, мир);
            return;
        }
        class_243 ягода = class_243.method_24953((class_2382)this.лоза);
        Gaze.глазами(who, ягода);
        if (who.method_33571().method_1022(ягода) <= 2.6 && (this.шаг != Шаг.СТРОИТ || who.method_24828())) {
            this.рвать(who, мир, что);
            return;
        }
        if (this.шаг == Шаг.СТРОИТ) {
            if (this.столб.готов()) {
                this.столб.держать(who);
                if (++this.наВерху > 15) {
                    this.недостать(who, мир, "достроил столб, а не дотянуться");
                }
            } else if (!this.столб.строить(who, мир)) {
                this.недостать(who, мир, "столб не строится");
            }
            return;
        }
        if (!this.посылка.пора(who, ягода, 1.5)) {
            return;
        }
        this.посылка.отметить(who);
        class_2338 class_23382 = к = this.низ == null ? this.гдеВстать(мир, who) : null;
        if (к != null && who.sendTo(к)) {
            this.trip = who.trip();
            this.посылка.послал(who, ягода);
            return;
        }
        if (this.низ == null) {
            this.низ = this.подЛозой(мир, who);
            if (this.низ == null) {
                this.недостать(who, мир, "под лозой встать негде");
                return;
            }
        }
        if (who.method_24515().equals((Object)this.низ) && who.method_24828()) {
            int высота = class_3532.method_15384((double)((double)this.лоза.method_10264() + 0.5 - 2.3000000000000003 - (double)((float)this.низ.method_10264() + who.method_5751())));
            Pillar pillar = this.столб = высота > 6 ? null : Pillar.вверх(who, мир, Math.max(1, высота));
            if (this.столб == null) {
                this.недостать(who, мир, (String)(высота > 6 ? "высоко, столб в " + высота : "столб не поставить"));
                return;
            }
            who.stop();
            this.шаг = Шаг.СТРОИТ;
            McFriend.LOGGER.info("Боря: ягоды высоко — строю столб в {} под лозой, {}", (Object)высота, (Object)this.низ.method_23854());
            return;
        }
        if (!who.sendTo(this.низ)) {
            this.недостать(who, мир, "под лозу не дойти");
            return;
        }
        this.trip = who.trip();
        this.посылка.послал(who, ягода);
    }

    private void рвать(BoryaEntity who, class_3218 мир, class_2680 что) {
        if (this.шаг != Шаг.СТРОИТ || this.столб == null) {
            who.stop();
        } else {
            this.столб.держать(who);
        }
        if (!this.спросил) {
            this.спросил = true;
            if (Ягоды.впервые(who)) {
                Set<String> метки;
                this.засвечусь = who.method_59922().method_43048(6) == 0;
                Set<String> set = метки = this.засвечусь ? Set.of("засвечусь") : Set.of();
                if (Remark.сказать(who, Lines.ШАХТА_ЯГОДЫ_ЧТО, this, метки, метки)) {
                    return;
                }
                this.засвечусь = false;
            }
        }
        if (who.bubble().моя(this)) {
            return;
        }
        this.сбить(мир, who, что);
    }

    private void слезтьИли(BoryaEntity who, class_3218 мир) {
        if (this.столб != null) {
            this.шаг = Шаг.РАЗБИРАЕТ;
            return;
        }
        this.дальше(who, мир);
    }

    private void дальше(BoryaEntity who, class_3218 мир) {
        class_2338 следующая;
        double сыт = Поесть.сытость(who);
        boolean ещё = this.ест && сыт < 7.0 && Поесть.выбрать(who, сыт).method_7960() && who.field_6012 - this.с < 800;
        class_2338 class_23382 = следующая = ещё ? Ягоды.лоза(мир, who) : null;
        if (следующая == null) {
            this.кончил = true;
            return;
        }
        this.лоза = следующая;
        this.впервые = false;
        this.кЛозе();
    }

    private void бросить(BoryaEntity who, class_3218 мир) {
        this.впервые = false;
        this.ест = false;
        if (this.столб != null) {
            this.шаг = Шаг.РАЗБИРАЕТ;
            return;
        }
        this.кончил = true;
    }

    private void недостать(BoryaEntity who, class_3218 мир, String почему) {
        НЕ_ДОСТАТЬ.put(this.лоза, мир.method_8510() + 1200L);
        McFriend.LOGGER.info("Боря: до ягод в {} не достать — {}", (Object)this.лоза.method_23854(), (Object)почему);
        if (this.столб != null && !this.столб.блоки.isEmpty()) {
            this.шаг = Шаг.РАЗБИРАЕТ;
            return;
        }
        this.столб = null;
        this.дальше(who, мир);
    }

    private class_2338 гдеВстать(class_3218 мир, BoryaEntity who) {
        class_2338 лучшая = null;
        for (class_2338 к : class_2338.method_10097((class_2338)this.лоза.method_10069(-2, -4, -2), (class_2338)this.лоза.method_10069(2, 0, 2))) {
            if (!Terrain.standable((class_1922)мир, к, who.method_17682()) || class_243.method_24955((class_2382)к).method_1031(0.0, (double)who.method_5751(), 0.0).method_1022(class_243.method_24953((class_2382)this.лоза)) > 2.4 || лучшая != null && !(к.method_10262((class_2382)who.method_24515()) < лучшая.method_10262((class_2382)who.method_24515()))) continue;
            лучшая = к.method_10062();
        }
        return лучшая;
    }

    private class_2338 подЛозой(class_3218 мир, BoryaEntity who) {
        for (int dy = 1; dy <= 12; ++dy) {
            class_2338 к = this.лоза.method_10087(dy);
            if (Terrain.standable((class_1922)мир, к, who.method_17682())) {
                return к.method_10062();
            }
            if (мир.method_8320(к).method_26220((class_1922)мир, к).method_1110()) continue;
            return null;
        }
        return null;
    }

    private void сбить(class_3218 мир, BoryaEntity who, class_2680 что) {
        who.method_6104(class_1268.field_5808);
        class_5803.method_33619((class_1297)who, (class_2680)что, (class_1937)мир, (class_2338)this.лоза);
        this.поднимаетС = this.сбилВ = мир.method_8510();
        this.ягодаВнизу = false;
        this.шаг = Шаг.ПОДБИРАЕТ;
        class_243 откуда = class_243.method_24953((class_2382)this.лоза);
        who.хочу(ХОЧУ, лежит -> лежит.method_6983().method_31574(class_1802.field_28659) && лежит.method_19538().method_1022(откуда) <= 6.0, this.сбилВ + 800L);
        McFriend.LOGGER.info("Боря: сбил светящуюся ягоду с лозы {} — подниму и съем", (Object)this.лоза.method_23854());
    }

    private class_1542 упавшая(class_3218 мир, BoryaEntity who) {
        class_243 откуда = class_243.method_24953((class_2382)this.лоза);
        class_1542 лучшая = null;
        for (class_1542 лежит : мир.method_8390(class_1542.class, new class_238(this.лоза).method_1014(6.0), л -> л.method_5805() && л.method_6983().method_31574(class_1802.field_28659) && л.method_19538().method_1022(откуда) <= 6.0)) {
            if (лучшая != null && !(лежит.method_5858((class_1297)who) < лучшая.method_5858((class_1297)who))) continue;
            лучшая = лежит;
        }
        return лучшая;
    }

    private void подбирать(BoryaEntity who, class_3218 мир) {
        BoryaEntity.Подобрал п;
        if (this.столб != null) {
            this.столб.держать(who);
        }
        if ((п = who.подобрал()) != null && п.что().method_31574(class_1802.field_28659) && п.когда() >= this.сбилВ) {
            who.неХочу(ХОЧУ);
            this.начатьЖевать(who, мир);
            return;
        }
        class_1542 лежит = this.упавшая(мир, who);
        long ждёт = мир.method_8510() - this.поднимаетС;
        if (лежит == null && ждёт > 20L || ждёт > 160L) {
            who.неХочу(ХОЧУ);
            McFriend.LOGGER.info("Боря: сбитую ягоду не поднял — {}", лежит == null ? "её нет" : "не достать, в " + лежит.method_24515().method_23854());
            this.слезтьИли(who, мир);
            return;
        }
        if (лежит == null) {
            return;
        }
        Gaze.глазами(who, (class_1297)лежит);
        if (!лежит.method_24828()) {
            return;
        }
        if (this.столб != null) {
            if (лежит.method_23318() < who.method_23318() - 0.6) {
                McFriend.LOGGER.info("Боря: ягода упала мимо столба — слезаю за ней");
                this.ягодаВнизу = true;
                this.шаг = Шаг.РАЗБИРАЕТ;
            }
            return;
        }
        if ((double)who.method_5739((class_1297)лежит) > 1.2 && this.посылка.пора(who, лежит.method_19538(), 1.5)) {
            this.посылка.отметить(who);
            if (who.sendTo(лежит.method_24515())) {
                this.trip = who.trip();
                this.посылка.послал(who, лежит.method_19538());
            }
        }
    }

    private void начатьЖевать(BoryaEntity who, class_3218 мир) {
        class_1799 неВлезло;
        this.вМешке = class_1799.field_8037;
        class_1263 мешок = who.bag();
        for (int i = 0; i < мешок.method_5439(); ++i) {
            if (!мешок.method_5438(i).method_31574(class_1802.field_28659)) continue;
            this.вМешке = мешок.method_5438(i);
            break;
        }
        if (this.вМешке.method_7960()) {
            McFriend.LOGGER.info("Боря: поднятой ягоды в мешке нет — без неё");
            this.слезтьИли(who, мир);
            return;
        }
        if (this.trip >= 0 && who.trip() == this.trip) {
            who.stop();
            this.trip = -1;
        }
        this.шаг = Шаг.ЖУЁТ;
        this.вРуке = false;
        this.костюм = class_1799.field_8037;
        class_1799 держал = who.method_6047();
        class_1799 class_17992 = неВлезло = держал.method_7960() ? class_1799.field_8037 : who.stow(держал);
        if (неВлезло.method_7960()) {
            this.костюм = this.вМешке.method_46651(1);
            who.method_6122(class_1268.field_5808, this.костюм);
            who.method_5946(class_1304.field_6173, 0.0f);
            this.вРуке = true;
        } else {
            who.method_6122(class_1268.field_5808, неВлезло);
        }
        this.пауза = Settings.get().eatPause();
        this.ждал = 0;
        this.жевал = 0;
        this.жевать = Math.max(1, Food.chewTicks(this.вМешке) - 1);
        McFriend.LOGGER.info("Боря: поднял светящуюся ягоду — жую");
    }

    private void жевать(BoryaEntity who, class_3218 мир) {
        boolean послеВопроса;
        if (this.столб != null) {
            this.столб.держать(who);
        }
        if (this.ждал < this.пауза) {
            ++this.ждал;
            if (this.ждал == this.пауза && this.вРуке) {
                who.method_6019(class_1268.field_5808);
            }
            return;
        }
        if (++this.жевал < this.жевать) {
            return;
        }
        if (this.вРуке && !who.method_6115()) {
            this.снятьКостюм(who);
            this.съел = true;
            this.шаг = Шаг.РВЁТ;
            return;
        }
        if (this.вРуке) {
            who.method_6021();
        }
        double даёт = Food.eat(who.bag(), this.вМешке);
        Meter сытость = who.meters().get("сытость");
        if (сытость != null) {
            сытость.add(даёт);
        }
        who.усталость().поел(who);
        мир.method_43128(null, who.method_23317(), who.method_23318(), who.method_23321(), class_3417.field_19149, class_3419.field_15254, 0.4f, 1.0f);
        this.снятьКостюм(who);
        this.съел = true;
        ++this.съедено;
        this.шаг = Шаг.РВЁТ;
        McFriend.LOGGER.info("Боря: съел светящуюся ягоду — сытости прибыло {}, стало {}", (Object)String.format(Locale.ROOT, "%.1f", даёт), (Object)String.format(Locale.ROOT, "%.1f", Поесть.сытость(who)));
        boolean bl = послеВопроса = who.met().встреч(Lines.ШАХТА_ЯГОДЫ_СЪЕЛ) == 0 || this.засвечусь;
        if (послеВопроса || who.method_59922().method_43048(3) == 0) {
            Set<String> метки = this.засвечусь ? Set.of("засвечусь") : Set.of();
            Remark.сказать(who, Lines.ШАХТА_ЯГОДЫ_СЪЕЛ, this, метки, метки);
        }
    }

    @Override
    public boolean done(BoryaEntity who) {
        return this.кончил || who.field_6012 - this.с > 800 && this.столб == null;
    }

    private void снятьКостюм(BoryaEntity who) {
        this.вМешке = class_1799.field_8037;
        if (!this.вРуке) {
            return;
        }
        this.вРуке = false;
        if (who.method_6115()) {
            who.method_6021();
        }
        if (who.method_6047() == this.костюм) {
            who.method_6122(class_1268.field_5808, class_1799.field_8037);
            who.method_5946(class_1304.field_6173, 2.0f);
        } else {
            class_1263 мешок = who.bag();
            for (int i = 0; i < мешок.method_5439(); ++i) {
                if (мешок.method_5438(i) != this.костюм) continue;
                мешок.method_5447(i, class_1799.field_8037);
                break;
            }
        }
        this.костюм = class_1799.field_8037;
    }

    @Override
    public void end(BoryaEntity who) {
        if (this.trip >= 0 && who.trip() == this.trip) {
            who.stop();
        }
        who.неХочу(ХОЧУ);
        this.снятьКостюм(who);
        who.строить(false);
        who.копатьЗаБлоками(false);
        if (this.лоза != null) {
            Gaze.отпустить(who, class_243.method_24953((class_2382)this.лоза));
        }
        this.лоза = null;
        this.ты = null;
        this.trip = -1;
        this.столб = null;
        this.низ = null;
    }

    private static enum Шаг {
        ИДЁТ,
        СТРОИТ,
        РВЁТ,
        ПОДБИРАЕТ,
        ЖУЁТ,
        РАЗБИРАЕТ;

    }
}

