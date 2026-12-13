/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Pattern;
import net.donila.friend.McFriend;
import net.donila.friend.box.Box;
import net.donila.friend.drop.Toss;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.WalkerEntity;
import net.donila.friend.food.Food;
import net.donila.friend.home.BoryaBed;
import net.donila.friend.home.HomeMemory;
import net.donila.friend.meter.Meter;
import net.donila.friend.meter.Tiredness;
import net.donila.friend.mind.Settings;
import net.donila.friend.move.Terrain;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.donila.friend.task.Follow;
import net.donila.friend.task.Gaze;
import net.donila.friend.task.Hide;
import net.donila.friend.task.HomeIdle;
import net.donila.friend.task.NothingToDo;
import net.donila.friend.task.Pickup;
import net.donila.friend.task.Sights;
import net.donila.friend.task.Sleep;
import net.donila.friend.task.Task;
import net.donila.friend.task.Teleport;
import net.donila.friend.task.Блоки;
import net.donila.friend.task.ДомЖителя;
import net.donila.friend.task.Снаряжение;
import net.donila.friend.task.Теснота;
import net.donila.friend.task.УВхода;
import net.donila.friend.task.Ягоды;
import net.donila.friend.wood.Axes;
import net.minecraft.class_1263;
import net.minecraft.class_1268;
import net.minecraft.class_1291;
import net.minecraft.class_1297;
import net.minecraft.class_1299;
import net.minecraft.class_1304;
import net.minecraft.class_1309;
import net.minecraft.class_1428;
import net.minecraft.class_1429;
import net.minecraft.class_1430;
import net.minecraft.class_1452;
import net.minecraft.class_1472;
import net.minecraft.class_1542;
import net.minecraft.class_1657;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_1922;
import net.minecraft.class_1937;
import net.minecraft.class_2281;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_2374;
import net.minecraft.class_238;
import net.minecraft.class_2382;
import net.minecraft.class_243;
import net.minecraft.class_2680;
import net.minecraft.class_2902;
import net.minecraft.class_2960;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
import net.minecraft.class_3417;
import net.minecraft.class_3419;
import net.minecraft.class_3481;
import net.minecraft.class_3489;
import net.minecraft.class_3532;
import net.minecraft.class_4174;
import net.minecraft.class_9334;

public final class Поесть
implements Task {
    static final int RANK = 11;
    public static final double ЕСТ_НИЖЕ = 7.0;
    public static final double ДОБЫВАЕТ_НИЖЕ = 5.0;
    static final double ЗАПАС = 10.0;
    static final int ДОМ_ДАЛЬ = 64;
    static final int ДОМ_ДАЛЬ_С_КНОПКОЙ = 32;
    static final int ЗВЕРЬ_ДАЛЬ = 64;
    static final int ЗВЕРЬ_ДАЛЬ_С_КНОПКОЙ = 16;
    static final double ТЫ_ДАЛЬ = 64.0;
    static final double КРИКНУТЬ_БЛИЖЕ = 10.0;
    static final int ЖДЁТ_ОТВЕТА = 30;
    static final double ЖДЁТ_ИДЯ = 3.0;
    static final int ЖДЁТ_ПЕРВЫЙ = 10;
    static final int МЯСО_БРОСИТЬ = 100;
    static final double ИЗ_ВОДЫ = 4.0;
    static final int ПЛАН_КАЖДЫЕ = 20;
    static final int ИДТИ_ДОЛЬШЕ = 1200;
    static final int ГНАТЬСЯ_ДОЛЬШЕ = 600;
    static final long НЕ_ДОСТАТЬ = 1200L;
    static final int ПОДБИРАТЬ = 400;
    static final double ДОБЫЧА_ДАЛЬ = 8.0;
    static final double ДОСТАТЬ = 2.6;
    static final int УДАР_КАЖДЫЕ = 12;
    static final int ЗАГОН_ДАЛЬ = 16;
    static final int ЗАГОН_КЛЕТОК = 400;
    static final int У_СУНДУКА = 10;
    static final String ХОЧУ = "голод: охота";
    private ДомЖителя.Сундук чужой;
    private long чужойС;
    private boolean сказалЧужой;
    private final Map<Long, Long> чужиеНедостать = new HashMap<Long, Long>();
    static final long НАВЕРХ_СНОВА = 1200L;
    private long наверхНеДо;
    static final double ОБХОД_БЕЗ_ТЕБЯ = 64.0;
    static final double ОБХОД_С_ТОБОЙ = 48.0;
    static final int ОБХОД_ТОЧЕК = 8;
    static final int ОБХОД_ДО_ТОЧКИ = 600;
    public static final double ДОМОЙ_НИЖЕ = 3.0;
    static final int ДАЛЕКО_ДОЛЬШЕ = 6000;
    static final double ПРИШЁЛ = 48.0;
    private План план = План.НИЧЕГО;
    private long планДо;
    private Шаг шаг = Шаг.ЕСТ;
    private boolean кончил;
    private long шагС;
    private class_2338 сундук;
    private class_2338 открыт;
    private boolean взял;
    private long паузаДо;
    private class_1429 зверь;
    private class_243 гдеУбил;
    private boolean охотился;
    private boolean убратьТопор;
    private long готовВ;
    private int неДошёл;
    private long уБерегаС = -1L;
    static final int У_БЕРЕГА = 40;
    private class_2338 куда;
    private long послалВ;
    private class_3222 ты;
    private boolean спросил;
    private boolean рядомПросить;
    private double ближеВсего;
    private long ближеС = -1L;
    static final long НЕ_БЛИЖЕ_ТИКОВ = 300L;
    private long спросилВ;
    private long ждатьДо;
    private long взятоДо;
    private final List<BoryaEntity.Подобрал> разом = new ArrayList<BoryaEntity.Подобрал>();
    private long разомС;
    static final long ЖДЁТ_РАЗОМ = 80L;
    private boolean напомнил;
    private boolean благодарить;
    private boolean своё;
    private final Object охотаЧья = new Object();
    private final Map<UUID, class_1542> добыча = new HashMap<UUID, class_1542>();
    private final Map<UUID, Map<class_1792, Integer>> былоУТебя = new HashMap<UUID, Map<class_1792, Integer>>();
    static final double ПОДОБРАЛ_ТЫ = 3.0;
    static final long ДУЕТСЯ = 1200L;
    private class_243 обходС;
    private class_3222 обходТы;
    private double обходУгол;
    private int обходТочка;
    private long точкаС;
    private class_2338 точкаКуда;
    private double точкаБыло;
    private long точкаПровер;
    private class_3222 кТебе;
    private Object взгляд;
    private int trip = -1;
    private class_2338 послан;
    private final Map<UUID, Long> недостать = new HashMap<UUID, Long>();
    private final Set<UUID> вВоде = new HashSet<UUID>();
    private final Map<UUID, Загон> загоны = new HashMap<UUID, Загон>();
    private class_1799 еда = class_1799.field_8037;
    private class_1799 костюм = class_1799.field_8037;
    private boolean вРуке;
    private int пауза;
    private int ждал;
    private int жевал;
    private int жевать;
    private boolean кБрошеннойШёл;
    private long кБрошеннойПослал;
    private boolean уходилСКнопки;
    private long золотоВ;
    private long отдалСвоюВ;
    private long бурчитВ;
    static final int ЗАКАЗ_ДОЛЬШЕ = 12000;
    private long заказС = -1L;
    private int заказЦель;
    private int заказКругов;
    private boolean обходШире;
    private int отложено;
    private class_3222 отложеноКому;
    private long отложеноС;
    private static final Pattern СЛОВО_ОТДАТЬ = Pattern.compile("(^|[^а-яё])(держи|на|вот|бери|возьми|угощайся|забери)([^а-яё]|$)");
    private boolean елСам;
    private long отдатьС;
    private long кинутьВ;
    private boolean далеко;
    private boolean приВстрече;
    private long приВстречеДля;
    static final double ПРИ_ВСТРЕЧЕ_ДАЛЬ = 60.0;
    private class_243 заказГдеТы;
    private double ближеК = Double.MAX_VALUE;
    private long ближеВ;
    private class_2960 просьба;
    private long просьбаДо;
    private static final Set<class_1792> СЫРОЕ = Set.of(class_1802.field_8046, class_1802.field_8389, class_1802.field_8748, class_1802.field_8726, class_1802.field_8504, class_1802.field_8429, class_1802.field_8209);
    private class_1799 назад = class_1799.field_8037;
    private class_3222 кому;
    private long назадС;

    public boolean просит() {
        return this.шаг == Шаг.ПРОСИТ;
    }

    private boolean неБлиже(BoryaEntity who, class_3222 ты, long сейчас) {
        double d = who.method_5739((class_1297)ты);
        if (this.ближеС < 0L || d < this.ближеВсего - 1.0) {
            this.ближеВсего = d;
            this.ближеС = сейчас;
            return false;
        }
        if (сейчас - this.ближеС < 300L || d <= 3.0 && Sights.видитТебя((class_1297)who, (class_1297)ты)) {
            return false;
        }
        if (!Теснота.подЗемлёй(who.method_37908(), who.method_24515()) && !Теснота.подЗемлёй(who.method_37908(), ты.method_24515())) {
            return false;
        }
        this.ближеС = сейчас;
        McFriend.LOGGER.info("Боря: голоден — {} с не ближе к тебе ({} бл), под землёй: переношусь к тебе", (Object)15L, (Object)String.format(Locale.ROOT, "%.0f", d));
        return true;
    }

    @Override
    public String name() {
        return "Поесть";
    }

    @Override
    public int rank() {
        return 11;
    }

    @Override
    public String doing() {
        return switch (this.шаг.ordinal()) {
            default -> throw new MatchException(null, null);
            case 0 -> "ест";
            case 1, 2 -> {
                if (this.чужой != null) {
                    yield "ворует еду в доме жителя";
                }
                yield "за едой в сундук";
            }
            case 3 -> "охотится";
            case 4 -> "подбирает добычу";
            case 9 -> "несёт тебе еду";
            case 5 -> "просит еду";
            case 6 -> "обходит округу, ищет зверя";
            case 7 -> "идёт домой за едой";
            case 8 -> "идёт к тебе за едой";
            case 10 -> "выбирается наверх за едой";
        };
    }

    @Override
    public boolean claims(BoryaEntity who) {
        class_3218 мир;
        block11: {
            block10: {
                class_1937 class_19372 = who.method_37908();
                if (!(class_19372 instanceof class_3218)) break block10;
                мир = (class_3218)class_19372;
                if (!who.погиб() && !who.вОбмороке() && !who.method_6113()) break block11;
            }
            return false;
        }
        double сыт = Поесть.сытость(who);
        this.отложенное(who);
        this.попутно(who, мир, сыт);
        if (who.голод().кусочекДали() != null) {
            return true;
        }
        if (who.найдиЕды() != null && (сыт >= 7.0 || сыт >= 5.0 && Поесть.выбрать(who, сыт).method_7960())) {
            return this.заказ(who, мир);
        }
        if (сыт >= 7.0) {
            return false;
        }
        if (!Поесть.выбрать(who, сыт).method_7960()) {
            return true;
        }
        if (сыт >= 5.0) {
            return false;
        }
        if (Ягоды.голодКЯгодам(who, мир)) {
            return false;
        }
        long сейчас = мир.method_8510();
        if (сейчас >= this.планДо) {
            this.планДо = сейчас + 20L;
            this.план = this.спланировать(who, мир, сыт);
            who.голод().некуда(this.план == План.НИЧЕГО && !who.вПутиДомой());
        }
        return this.план != План.НИЧЕГО;
    }

    @Override
    public void begin(BoryaEntity who) {
        class_3218 мир = (class_3218)who.method_37908();
        this.кончил = false;
        this.шагС = мир.method_8510();
        this.рядомПросить = false;
        this.ближеС = -1L;
        this.открыт = null;
        this.взял = false;
        this.гдеУбил = null;
        this.охотился = false;
        this.убратьТопор = false;
        this.куда = null;
        this.неДошёл = 0;
        this.уБерегаС = -1L;
        this.послалВ = -4611686018427387904L;
        this.спросил = false;
        this.взятоДо = who.подобрал() != null ? who.подобрал().когда() : Long.MIN_VALUE;
        this.разом.clear();
        this.напомнил = false;
        this.благодарить = false;
        this.своё = false;
        this.добыча.clear();
        this.былоУТебя.clear();
        this.trip = -1;
        this.послан = null;
        this.уходилСКнопки = false;
        double сыт = Поесть.сытость(who);
        BoryaEntity.Подобрал кусочек = who.голод().взятьКусочек();
        if (кусочек != null) {
            class_1799 вМешке = Поесть.вМешке(who, кусочек.что());
            if (!вМешке.method_7960()) {
                this.благодарить = true;
                this.начатьЕсть(who, вМешке);
                McFriend.LOGGER.info("Боря: ем, что ты дал на «дашь откусить?» — {}", (Object)вМешке.method_7964().getString());
                return;
            }
            Remark.сказать(who, Lines.ЕДА_СПАСИБО, null);
            this.кончил = true;
            return;
        }
        class_1799 своё = Поесть.выбрать(who, сыт);
        if (!своё.method_7960() && (who.найдиЕды() == null || сыт < 7.0)) {
            this.начатьЕсть(who, своё);
            return;
        }
        this.отдатьС = 0L;
        this.кинутьВ = 0L;
        switch (this.план.ordinal()) {
            case 1: {
                this.шаг = Шаг.К_СУНДУКУ;
                this.ухожу(who);
                break;
            }
            case 8: {
                this.сундук = this.чужой.где();
                this.шаг = Шаг.К_СУНДУКУ;
                this.чужойС = мир.method_8510();
                this.сказалЧужой = false;
                this.ухожу(who);
                McFriend.LOGGER.info("Боря: голоден, еды нигде нет — иду в дом жителя к сундуку {}{}", (Object)this.сундук.method_23854(), (Object)(this.чужой.твой() ? " (сундук поставил игрок)" : ""));
                break;
            }
            case 2: {
                this.шаг = Шаг.ОХОТА;
                this.ухожу(who);
                this.взятьОружие(who);
                if (who.switched("ходить за мной")) break;
                Remark.сказать(who, Lines.ЕДА_ОХОТА, this.охотаЧья, Set.of("охота"));
                break;
            }
            case 3: {
                this.шаг = Шаг.ПРОСИТ;
                break;
            }
            case 4: {
                this.шаг = Шаг.ОБХОДИТ;
                this.начатьОбход(who, мир);
                break;
            }
            case 5: {
                this.шаг = Шаг.ДОМОЙ;
                Remark.сказать(who, Lines.ЕДА_ДОМОЙ, null);
                break;
            }
            case 7: {
                this.шаг = Шаг.ОТДАЁТ;
                break;
            }
            case 6: {
                this.шаг = Шаг.К_ТЕБЕ;
                this.просить(Lines.ЕДА_ПРИШЁЛ, мир.method_8510() + 6000L);
                break;
            }
            case 9: {
                this.шаг = Шаг.НАВЕРХ;
                break;
            }
            default: {
                this.кончил = true;
            }
        }
        McFriend.LOGGER.info("Боря: голоден, сытость {} — {}", (Object)String.format(Locale.ROOT, "%.1f", сыт), (Object)this.doing());
    }

    @Override
    public void tick(BoryaEntity who) {
        class_1937 class_19372;
        if (this.кончил || !((class_19372 = who.method_37908()) instanceof class_3218)) {
            return;
        }
        class_3218 мир = (class_3218)class_19372;
        long сейчас = мир.method_8510();
        this.показ(who, сейчас);
        this.отложенное(who);
        if (this.шаг != Шаг.ПРОСИТ && who.подобрал() != null) {
            this.взятоДо = Math.max(this.взятоДо, who.подобрал().когда());
        }
        if (this.ищетСебе(who) && this.кБрошенному(who, мир, сейчас)) {
            return;
        }
        if (this.чужой != null && this.изДеревни(who, мир, сейчас)) {
            return;
        }
        if (who.найдиЕды() != null && who.найдиЕдыПозвал() && this.шаг != Шаг.ОТДАЁТ && this.шаг != Шаг.ЕСТ) {
            McFriend.LOGGER.info("Боря: «Найди еды» — ты позвал, бросаю «{}», несу тебе, что добыл", (Object)this.doing());
            if (this.trip >= 0 && who.trip() == this.trip) {
                who.stop();
            }
            this.trip = -1;
            this.шаг = Шаг.ОТДАЁТ;
            this.отдатьС = 0L;
            this.кинутьВ = 0L;
        }
        switch (this.шаг.ordinal()) {
            case 0: {
                this.есть(who);
                break;
            }
            case 1: 
            case 2: {
                this.кСундуку(who, мир, сейчас);
                break;
            }
            case 3: {
                this.охота(who, мир, сейчас);
                break;
            }
            case 4: {
                this.подбирать(who, мир, сейчас);
                break;
            }
            case 5: {
                this.просить(who, мир, сейчас);
                break;
            }
            case 6: {
                this.обходить(who, мир, сейчас);
                break;
            }
            case 7: {
                this.домой(who, мир, сейчас);
                break;
            }
            case 8: {
                this.кТебе(who, мир, сейчас);
                break;
            }
            case 9: {
                this.отдать(who, мир, сейчас);
                break;
            }
            case 10: {
                this.наверх(who, мир, сейчас);
            }
        }
    }

    boolean ищетСебе(BoryaEntity who) {
        return !(this.шаг != Шаг.ОХОТА && this.шаг != Шаг.ОБХОДИТ && this.шаг != Шаг.К_СУНДУКУ && this.шаг != Шаг.СУНДУК && this.шаг != Шаг.ДОМОЙ && this.шаг != Шаг.К_ТЕБЕ && this.шаг != Шаг.НАВЕРХ || who.найдиЕды() != null && !(Поесть.сытость(who) < 7.0));
    }

    private boolean кБрошенному(BoryaEntity who, class_3218 мир, long сейчас) {
        class_1799 своё;
        if (this.кБрошеннойШёл && !(своё = Поесть.выбрать(who, Поесть.сытость(who))).method_7960()) {
            this.кБрошеннойШёл = false;
            McFriend.LOGGER.info("Боря: голоден, искал еду — поднял, что ты кинул: ем {}", (Object)своё.method_7964().getString());
            this.начатьЕсть(who, своё);
            return true;
        }
        class_1542 вещь = null;
        for (class_1542 e2 : мир.method_8390(class_1542.class, who.method_5829().method_1014(8.0), e -> e.method_5805() && e.method_24921() instanceof class_3222 && Pickup.лежит(e) && !who.цветокМусор((class_1542)e) && Поесть.можноИзРук(e.method_6983()))) {
            if (вещь != null && !(e2.method_5858((class_1297)who) < вещь.method_5858((class_1297)who))) continue;
            вещь = e2;
        }
        if (вещь == null) {
            if (this.кБрошеннойШёл) {
                this.кБрошеннойШёл = false;
                if (this.trip >= 0 && who.trip() == this.trip) {
                    who.stop();
                    this.trip = -1;
                }
            }
            return false;
        }
        if (!this.кБрошеннойШёл) {
            McFriend.LOGGER.info("Боря: голоден, ищу еду — ты кинул {}, беру", (Object)вещь.method_6983().method_7964().getString());
        }
        this.кБрошеннойШёл = true;
        this.смотреть(who, вещь);
        if (Pickup.достаёт(who, вещь)) {
            if (this.trip >= 0 && who.trip() == this.trip) {
                who.stop();
                this.trip = -1;
            }
            if (вещь.method_6977()) {
                вещь.method_6975();
            }
            who.притянуть(вещь);
            return true;
        }
        if (сейчас - this.кБрошеннойПослал >= 20L || who.цельХода() == null) {
            this.кБрошеннойПослал = сейчас;
            if (who.sendTo(вещь.method_24515())) {
                this.trip = who.trip();
            }
        }
        return true;
    }

    private boolean изДеревни(BoryaEntity who, class_3218 мир, long сейчас) {
        if (!who.switched("ходить за мной")) {
            return false;
        }
        if (сейчас - this.чужойС > 600L) {
            McFriend.LOGGER.info("Боря: в доме жителя уже 30 с — бросаю, к тебе");
            this.кончил = true;
            return true;
        }
        if (ДомЖителя.злыеРядом(мир, who.method_19538())) {
            McFriend.LOGGER.info("Боря: в деревне злой — бросаю поход за едой, к тебе");
            ДомЖителя.кТебе(who);
            this.кончил = true;
            return true;
        }
        return false;
    }

    @Override
    public boolean done(BoryaEntity who) {
        return this.кончил;
    }

    @Override
    public void end(BoryaEntity who) {
        class_1937 class_19372;
        if (this.вРуке) {
            who.method_6021();
        }
        if (this.уходилСКнопки && who.switched("ходить за мной")) {
            who.заМнойОтсюда(null, 0L);
            McFriend.LOGGER.info("Боря: с «Иди за мной» ходил есть — полминуты стоянки считаю заново");
        }
        this.уходилСКнопки = false;
        this.чужой = null;
        this.снять(who);
        this.отдатьНазад(who);
        this.обходШире = false;
        who.голод().неЖдать();
        this.спросил = false;
        if (this.открыт != null && (class_19372 = who.method_37908()) instanceof class_3218) {
            class_3218 мир = (class_3218)class_19372;
            Box.close((class_1937)мир, this.открыт);
        }
        this.открыт = null;
        if (this.trip >= 0 && who.trip() == this.trip) {
            who.stop();
        }
        this.trip = -1;
        who.hurry(false);
        who.догоняет(false);
        who.вплавь(false);
        who.строить(false);
        who.неХочу(ХОЧУ);
        this.смотреть(who, null);
        if (this.убратьТопор) {
            class_1799 рука = who.method_6047();
            if (Axes.ступень(рука) > 0) {
                who.method_6122(class_1268.field_5808, who.stow(рука));
            }
            this.убратьТопор = false;
        }
        this.планДо = 0L;
        this.зверь = null;
        this.ты = null;
    }

    private План спланировать(BoryaEntity who, class_3218 мир, double сыт) {
        План п = this.выбратьПлан(who, мир, сыт);
        return this.сперваНаверх(who, мир, п) ? План.НАВЕРХ : п;
    }

    private boolean сперваНаверх(BoryaEntity who, class_3218 мир, План п) {
        return (п == План.СУНДУК || п == План.ДЕРЕВНЯ || п == План.ОХОТА || п == План.ОБХОД || п == План.ДОМОЙ) && мир.method_8510() >= this.наверхНеДо && !WalkerEntity.выбрался((class_1937)мир, who.method_24515()) && !who.шахта().глубоко(who);
    }

    private План выбратьПлан(BoryaEntity who, class_3218 мир, double сыт) {
        this.сундук = null;
        this.зверь = null;
        this.ты = null;
        this.чужой = null;
        if (!Поесть.свободен(who, сыт)) {
            return План.НИЧЕГО;
        }
        if (who.шахта().глубоко(who)) {
            this.ты = Поесть.кого(who, мир, мир.method_8510());
            return this.ты != null ? План.ПРОСИТЬ : План.НИЧЕГО;
        }
        if (who.вПутиДомой()) {
            if (Поесть.можноОхотиться(who, мир, сыт)) {
                this.зверь = this.найтиЗверя(who, мир, 16, мир.method_8510());
                if (this.зверь != null) {
                    return План.ОХОТА;
                }
            }
            return План.НИЧЕГО;
        }
        boolean кнопка = who.switched("ходить за мной");
        long сейчас = мир.method_8510();
        this.сундук = Поесть.сундукСЕдой(who, мир, кнопка ? 32 : 64);
        if (this.сундук != null) {
            return План.СУНДУК;
        }
        class_3222 ты = Поесть.кого(who, мир, сейчас);
        if (ты != null && who.погода().снаружиДождь() && (!who.погода().вУкрытии() || (double)ты.method_5739((class_1297)who) > 6.0)) {
            ты = null;
        }
        if (ты != null && who.голод().сразуПросит()) {
            this.ты = ты;
            this.просить(Lines.ЕДА_ЛЕНЬ, сейчас + 600L);
            return План.ПРОСИТЬ;
        }
        boolean охота = Поесть.можноОхотиться(who, мир, сыт);
        if (охота) {
            this.зверь = this.найтиЗверя(who, мир, кнопка ? 16 : 64, сейчас);
            if (this.зверь != null) {
                return План.ОХОТА;
            }
        }
        if (кнопка) {
            if (this.вДеревню(who, мир, true, сейчас)) {
                return План.ДЕРЕВНЯ;
            }
            this.ты = ты;
            return ты != null ? План.ПРОСИТЬ : План.НИЧЕГО;
        }
        class_3222 рядом = Поесть.рядом(who, мир);
        HomeMemory.Дом дом = who.дом().дом();
        if (рядом == null && сыт < 3.0) {
            if (this.вДеревню(who, мир, false, сейчас)) {
                return План.ДЕРЕВНЯ;
            }
            if (дом != null && Поесть.вдалиОтДома(who)) {
                return План.ДОМОЙ;
            }
            if (дом == null) {
                this.кТебе = Поесть.ктоНибудь(who, мир);
                if (this.кТебе != null) {
                    return План.К_ТЕБЕ;
                }
            }
        }
        if (охота && !who.голод().обошёлНедавно(сейчас) && !who.method_5752().contains("голод_без_обхода")) {
            return План.ОБХОД;
        }
        if (this.вДеревню(who, мир, false, сейчас)) {
            return План.ДЕРЕВНЯ;
        }
        if (ты != null) {
            this.ты = ты;
            return План.ПРОСИТЬ;
        }
        if (рядом == null && охота) {
            this.кТебе = Поесть.ктоНибудь(who, мир);
            if (this.кТебе != null) {
                return План.К_ТЕБЕ;
            }
        }
        return План.НИЧЕГО;
    }

    private boolean вДеревню(BoryaEntity who, class_3218 мир, boolean кнопка, long сейчас) {
        this.чужой = ДомЖителя.найти(who, мир, кнопка, this.чужиеНедостать, сейчас);
        return this.чужой != null;
    }

    private static boolean вдалиОтДома(BoryaEntity who) {
        HomeMemory.Дом дом = who.дом().дом();
        return дом == null || Math.hypot(who.method_23317() - дом.x(), who.method_23321() - дом.z()) > 64.0;
    }

    static class_3222 рядом(BoryaEntity who, class_3218 мир) {
        if (who.шахта().тыНедоступен()) {
            return null;
        }
        class_3222 ближний = null;
        double ближе = 4096.0;
        for (class_3222 п : мир.method_18456()) {
            double d = п.method_5858((class_1297)who);
            if (!п.method_5805() || п.method_7325() || !(d <= ближе)) continue;
            ближний = п;
            ближе = d;
        }
        return ближний;
    }

    private static class_3222 ктоНибудь(BoryaEntity who, class_3218 мир) {
        if (who.шахта().тыНедоступен()) {
            return null;
        }
        class_3222 ближний = null;
        double ближе = Double.MAX_VALUE;
        for (class_3222 п : мир.method_18456()) {
            double d = п.method_5858((class_1297)who);
            if (!п.method_5805() || п.method_7325() || !(d < ближе)) continue;
            ближний = п;
            ближе = d;
        }
        return ближний;
    }

    private static boolean можноОхотиться(BoryaEntity who, class_3218 мир, double сыт) {
        return сыт < 2.0 || !who.погода().снаружиДождь() && !Sleep.ночь(мир) && !Tiredness.устал(who);
    }

    private static boolean свободен(BoryaEntity who, double сыт) {
        Task дело = who.tasks().current();
        if (дело instanceof Поесть) {
            return true;
        }
        if (Sleep.пораСпать(who)) {
            return false;
        }
        if (дело == null || дело instanceof NothingToDo || дело instanceof HomeIdle || дело instanceof УВхода || дело instanceof Follow || дело instanceof Hide || дело instanceof Блоки) {
            return true;
        }
        return сыт < (Поесть.вдалиОтДома(who) ? 3.0 : 2.0);
    }

    private static class_3222 кого(BoryaEntity who, class_3218 мир, long сейчас) {
        if (who.злится() || !who.голод().можноПросить(who, сейчас) || who.шахта().тыНедоступен()) {
            return null;
        }
        class_3222 ближний = null;
        double ближе = 4096.0;
        for (class_3222 п : мир.method_18456()) {
            double d;
            if (!п.method_5805() || п.method_7325() || !((d = п.method_5858((class_1297)who)) <= ближе)) continue;
            ближний = п;
            ближе = d;
        }
        return ближний;
    }

    private void ухожу(BoryaEntity who) {
        if (!who.switched("ходить за мной")) {
            return;
        }
        this.уходилСКнопки = true;
        if (!who.голод().ушёлСКнопки()) {
            who.голод().ушёлСКнопки(true);
            Remark.сказать(who, Lines.ЕДА_СХОЖУ, null);
        }
    }

    static double сытость(BoryaEntity who) {
        return who.meters().value("сытость");
    }

    static boolean плохая(class_1799 s) {
        class_4174 еда = (class_4174)s.method_57824(class_9334.field_50075);
        if (еда == null || s.method_31574(class_1802.field_8726)) {
            return false;
        }
        for (class_4174.class_9423 что : еда.comp_2495()) {
            if (((class_1291)что.comp_2496().method_5579().comp_349()).method_5573()) continue;
            return true;
        }
        return false;
    }

    static boolean особая(class_1799 s) {
        return s.method_31574(class_1802.field_8463) || s.method_31574(class_1802.field_8367) || s.method_31574(class_1802.field_8071) || s.method_31574(class_1802.field_8233) || s.method_31574(class_1802.field_8766);
    }

    public static boolean можноСамому(class_1799 s) {
        return Food.edible(s) && !Поесть.плохая(s) && !Поесть.особая(s);
    }

    static boolean можноИзРук(class_1799 s) {
        return Поесть.можноСамому(s) || s.method_31574(class_1802.field_8071);
    }

    public static class_1799 выбрать(BoryaEntity who, double сыт) {
        Meter сытость = who.meters().get("сытость");
        double место = (сытость == null ? 10.0 : сытость.max()) - сыт;
        class_1799 лучшая = class_1799.field_8037;
        double меньше = Double.MAX_VALUE;
        class_1263 мешок = who.bag();
        for (int i = 0; i < мешок.method_5439(); ++i) {
            double даёт;
            class_1799 s = мешок.method_5438(i);
            if (!Поесть.можноСамому(s) || !((даёт = Food.restores(s)) <= место) || !(даёт < меньше)) continue;
            лучшая = s;
            меньше = даёт;
        }
        return лучшая;
    }

    static double запас(BoryaEntity who) {
        double всего = 0.0;
        class_1263 мешок = who.bag();
        for (int i = 0; i < мешок.method_5439(); ++i) {
            class_1799 s = мешок.method_5438(i);
            if (!Поесть.можноСамому(s)) continue;
            всего += Food.restores(s) * (double)s.method_7947();
        }
        return всего;
    }

    private void начатьЕсть(BoryaEntity who, class_1799 что) {
        class_1799 держал;
        class_1799 неВлезло;
        this.шаг = Шаг.ЕСТ;
        this.еда = что;
        this.просьба = null;
        if (who.найдиЕды() != null) {
            this.елСам = true;
            Remark.сказать(who, Lines.НАЙДИ_СЪЕЛ, null, Set.of("охота"));
        } else if (СЫРОЕ.contains(что.method_7909()) && who.method_59922().method_43057() < 0.3f) {
            Remark.сказать(who, Lines.ЕДА_СЫРОЕ, null);
        }
        this.вРуке = false;
        this.костюм = class_1799.field_8037;
        if (this.trip >= 0 && who.trip() == this.trip) {
            who.stop();
            this.trip = -1;
        }
        class_1799 class_17992 = неВлезло = (держал = who.method_6047()).method_7960() ? class_1799.field_8037 : who.stow(держал);
        if (неВлезло.method_7960()) {
            this.костюм = что.method_46651(1);
            who.method_6122(class_1268.field_5808, this.костюм);
            who.method_5946(class_1304.field_6173, 0.0f);
            this.вРуке = true;
        } else {
            who.method_6122(class_1268.field_5808, неВлезло);
        }
        this.пауза = Settings.get().eatPause();
        this.ждал = 0;
        this.жевал = 0;
        this.жевать = Math.max(1, Food.chewTicks(что) - 1);
    }

    private void есть(BoryaEntity who) {
        if (this.еда.method_7960()) {
            this.снять(who);
            this.поел(who);
            return;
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
            this.снять(who);
            this.поел(who);
            return;
        }
        if (this.вРуке) {
            who.method_6021();
        }
        String имя = this.еда.method_7964().getString();
        double даёт = Food.eat(who.bag(), this.еда);
        Meter сытость = who.meters().get("сытость");
        if (сытость != null) {
            сытость.add(даёт);
        }
        who.усталость().поел(who);
        who.method_37908().method_43128(null, who.method_23317(), who.method_23318(), who.method_23321(), class_3417.field_19149, class_3419.field_15254, 0.4f, 1.0f);
        McFriend.LOGGER.info("Боря: съел {} — сытости прибыло {}, теперь {}", new Object[]{имя, String.format(Locale.ROOT, "%.1f", даёт), String.format(Locale.ROOT, "%.1f", Поесть.сытость(who))});
        this.снять(who);
        this.поел(who);
    }

    private void поел(BoryaEntity who) {
        class_3218 мир;
        class_1937 class_19372;
        class_1799 ещё;
        double сыт = Поесть.сытость(who);
        if (this.благодарить) {
            this.благодарить = false;
            Remark.сказать(who, this.своё ? Lines.ЕДА_МОЁ_СПАСИБО : Lines.ЕДА_СПАСИБО, null);
        }
        if (сыт >= 5.0 && who.голод().ушёлСКнопки()) {
            who.голод().ушёлСКнопки(false);
            who.голод().поелСКнопки(who.switched("ходить за мной"));
        }
        class_1799 class_17992 = ещё = сыт < 7.0 ? Поесть.выбрать(who, сыт) : class_1799.field_8037;
        if (!ещё.method_7960()) {
            this.начатьЕсть(who, ещё);
            return;
        }
        if (this.охотился && (class_19372 = who.method_37908()) instanceof class_3218 && this.охотаДальше(who, мир = (class_3218)class_19372, мир.method_8510())) {
            return;
        }
        this.кончил = true;
    }

    private void снять(BoryaEntity who) {
        this.еда = class_1799.field_8037;
        if (!this.вРуке) {
            return;
        }
        this.вРуке = false;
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

    static class_2338 сундукСЕдой(BoryaEntity who, class_3218 мир, int даль) {
        HomeMemory.Дом дом = who.дом().дом();
        if (дом == null || Math.hypot(who.method_23317() - дом.x(), who.method_23321() - дом.z()) > (double)(даль + 24)) {
            return null;
        }
        int cx = class_3532.method_15357((double)дом.x());
        int cz = class_3532.method_15357((double)дом.z());
        class_2338 лучший = null;
        double ближе = (double)даль * (double)даль;
        for (class_2338 p : class_2338.method_10094((int)(cx - 24), (int)(дом.низ() - 1), (int)(cz - 24), (int)(cx + 24), (int)(дом.верх() + 1), (int)(cz + 24))) {
            class_1263 ящик;
            double d;
            if (!мир.method_8477(p) || !(мир.method_8320(p).method_26204() instanceof class_2281) || Box.trapped((class_1937)мир, p) || !BoryaBed.вДоме(дом, p) || (d = who.method_5707(class_243.method_24953((class_2382)p))) > ближе || (ящик = Box.at((class_1937)мир, p)) == null || !Box.has(ящик, Поесть::можноСамому)) continue;
            лучший = p.method_10062();
            ближе = d;
        }
        return лучший;
    }

    private void кСундуку(BoryaEntity who, class_3218 мир, long сейчас) {
        if (this.сундук == null) {
            this.кончил = true;
            return;
        }
        if (this.шаг == Шаг.К_СУНДУКУ) {
            if (!this.подойти(who, this.сундук, 1.8)) {
                if (this.чужой != null && сейчас - this.шагС > 300L) {
                    McFriend.LOGGER.info("Боря: голоден — до сундука в доме жителя {} не дошёл за 15 с, 5 минут к нему не иду", (Object)this.сундук.method_23854());
                    this.чужиеНедостать.put(this.сундук.method_10063(), сейчас + 6000L);
                    this.кончил = true;
                } else if (сейчас - this.шагС > 1200L) {
                    McFriend.LOGGER.info("Боря: голоден — до сундука {} не дошёл", (Object)this.сундук.method_23854());
                    this.кончил = true;
                }
                return;
            }
            if (this.чужой != null && !this.чужой.твой() && !this.сказалЧужой) {
                this.сказалЧужой = true;
                Remark.сказать(who, Lines.ЕДА_ЖИТЕЛЬ, null);
            }
            who.stop();
            this.trip = -1;
            Box.open((class_1937)мир, this.сундук);
            this.открыт = this.сундук;
            this.смотреть(who, class_243.method_24953((class_2382)this.сундук));
            this.шаг = Шаг.СУНДУК;
            this.паузаДо = сейчас + 10L;
            return;
        }
        this.смотреть(who, class_243.method_24953((class_2382)this.сундук));
        if (сейчас < this.паузаДо) {
            return;
        }
        if (!this.взял) {
            this.взятьЕду(who, мир);
            who.method_6104(class_1268.field_5808);
            this.взял = true;
            this.паузаДо = сейчас + 10L;
            return;
        }
        Box.close((class_1937)мир, this.сундук);
        this.открыт = null;
        this.смотреть(who, null);
        this.поел(who);
    }

    private void взятьЕду(BoryaEntity who, class_3218 мир) {
        class_1263 ящик = Box.at((class_1937)мир, this.сундук);
        if (ящик == null) {
            return;
        }
        double есть = Поесть.запас(who);
        ArrayList<Integer> места = new ArrayList<Integer>();
        for (int i2 = 0; i2 < ящик.method_5439(); ++i2) {
            if (!Поесть.можноСамому(ящик.method_5438(i2))) continue;
            места.add(i2);
        }
        места.sort(Comparator.comparingDouble(i -> Food.restores(ящик.method_5438(i.intValue()))));
        int взял = 0;
        Iterator iterator = места.iterator();
        while (iterator.hasNext()) {
            int i3 = (Integer)iterator.next();
            class_1799 стопка = ящик.method_5438(i3);
            while (есть < 10.0 && !стопка.method_7960()) {
                class_1799 один = стопка.method_7971(1);
                if (!who.stow(один).method_7960()) {
                    стопка.method_7933(1);
                    есть = 10.0;
                    break;
                }
                есть += Food.restores(один);
                ++взял;
            }
            ящик.method_5447(i3, стопка.method_7960() ? class_1799.field_8037 : стопка);
            if (!(есть >= 10.0)) continue;
            break;
        }
        ящик.method_5431();
        McFriend.LOGGER.info("Боря: голоден — взял из сундука {} шт. еды, в кармане на {} сытости", (Object)взял, (Object)String.format(Locale.ROOT, "%.1f", Поесть.запас(who)));
    }

    static boolean годится(class_1429 a) {
        class_1299 т = a.method_5864();
        return (т == class_1299.field_6085 || т == class_1299.field_6093 || т == class_1299.field_6132 || т == class_1299.field_6115) && a.method_5805() && !a.method_6109() && !a.method_16914() && !a.method_60953();
    }

    private class_1429 найтиЗверя(BoryaEntity who, class_3218 мир, int даль, long сейчас) {
        this.недостать.values().removeIf(до -> до < сейчас);
        this.загоны.values().removeIf(з -> з.до() < сейчас);
        class_1429 лучший = null;
        double ближе = (double)даль * (double)даль;
        for (class_1429 a : мир.method_8390(class_1429.class, who.method_5829().method_1009((double)даль, 8.0, (double)даль), Поесть::годится)) {
            double d = who.method_5858((class_1297)a);
            if (this.вВоде.contains(a.method_5667())) {
                if (a.method_5799()) continue;
                this.вВоде.remove(a.method_5667());
            }
            if (d > ближе || this.недостать.containsKey(a.method_5667()) || this.вЗагоне(мир, a, сейчас)) continue;
            лучший = a;
            ближе = d;
        }
        return лучший;
    }

    private boolean вЗагоне(class_3218 мир, class_1429 a, long сейчас) {
        Загон было = this.загоны.get(a.method_5667());
        if (было != null && было.где().method_19455((class_2382)a.method_24515()) <= 2) {
            return было.да();
        }
        boolean да = Поесть.загон(мир, a.method_24515());
        this.загоны.put(a.method_5667(), new Загон(да, a.method_24515(), сейчас + 600L));
        McFriend.LOGGER.info("Боря: голоден — {} {}: {}", new Object[]{a.method_5477().getString(), a.method_24515().method_23854(), да ? "в загоне, не трогаю" : "не в загоне"});
        return да;
    }

    static boolean загон(class_3218 мир, class_2338 старт) {
        ArrayDeque<class_2338> очередь = new ArrayDeque<class_2338>();
        HashSet<Long> были = new HashSet<Long>();
        очередь.add(старт);
        были.add(старт.method_10063());
        boolean забор = false;
        int клеток = 0;
        while (!очередь.isEmpty()) {
            class_2338 p = (class_2338)очередь.poll();
            if (Math.abs(p.method_10263() - старт.method_10263()) > 16 || Math.abs(p.method_10260() - старт.method_10260()) > 16 || ++клеток > 400) {
                return false;
            }
            for (class_2350 сторона : class_2350.class_2353.field_11062) {
                class_2338 q = p.method_10093(сторона);
                if (!были.add(q.method_10063())) continue;
                if (!мир.method_8477(q)) {
                    return true;
                }
                class_2680 ноги = мир.method_8320(q);
                if (Поесть.заборный(ноги) || Поесть.заборный(мир.method_8320(q.method_10084()))) {
                    забор = true;
                    continue;
                }
                if (!ноги.method_26220((class_1922)мир, q).method_1110()) continue;
                очередь.add(q);
            }
        }
        return забор;
    }

    private static boolean заборный(class_2680 s) {
        return s.method_26164(class_3481.field_16584) || s.method_26164(class_3481.field_15504) || s.method_26164(class_3481.field_25147);
    }

    private void взятьОружие(BoryaEntity who) {
        if (!Снаряжение.лучшийМеч(who).method_7960()) {
            who.снаряжение().достатьМеч(who, null);
            return;
        }
        class_1799 топор = Axes.лучший(who);
        if (топор.method_7960() || топор == who.method_6047()) {
            return;
        }
        class_1263 мешок = who.bag();
        for (int i = 0; i < мешок.method_5439(); ++i) {
            if (мешок.method_5438(i) != топор) continue;
            мешок.method_5447(i, who.method_6047());
            who.method_6122(class_1268.field_5808, топор);
            this.убратьТопор = true;
            return;
        }
    }

    private void охота(BoryaEntity who, class_3218 мир, long сейчас) {
        class_1429 з = this.зверь;
        if (з == null) {
            this.кончил = true;
            return;
        }
        if (!з.method_5805()) {
            if (з.method_6065() == who) {
                McFriend.LOGGER.info("Боря: голоден — добыл {}", (Object)з.method_5477().getString());
                Remark.сказать(who, Lines.ЕДА_ДОБЫЛ, this.охотаЧья);
                this.ближеК = Double.MAX_VALUE;
                this.ближеВ = сейчас;
                this.гдеУбил = з.method_19538();
                this.шаг = Шаг.ПОДБИРАЕТ;
                this.шагС = сейчас;
                class_243 там = this.гдеУбил;
                who.хочу(ХОЧУ, e -> e.method_19538().method_1025(там) < 64.0 && Поесть.сОхоты(e.method_6983()), сейчас + 400L + 40L);
                return;
            }
            this.зверь = null;
            if (!this.охотаДальше(who, мир, сейчас)) {
                this.кончил = true;
            }
            return;
        }
        if (сейчас - this.шагС > 600L) {
            McFriend.LOGGER.info("Боря: голоден — {} не догнать, бросаю", (Object)з.method_5477().getString());
            Remark.сказать(who, Lines.ЕДА_УБЕЖАЛ, null);
            this.просить(Lines.ЕДА_ОХОТА_НЕ_ВЫШЛА, сейчас + 600L);
            this.недостать.put(з.method_5667(), сейчас + 1200L);
            this.кончил = true;
            return;
        }
        who.снаряжение().дерётся(who);
        this.смотреть(who, з);
        if ((double)who.method_5739((class_1297)з) > 2.6 || !who.method_6057((class_1297)з)) {
            this.догнать(who, мир, з, сейчас);
            return;
        }
        this.неДошёл = 0;
        this.уБерегаС = -1L;
        if (this.trip >= 0 && who.trip() == this.trip) {
            who.stop();
            this.trip = -1;
        }
        if (сейчас >= this.готовВ) {
            this.ударить(who, з, сейчас);
        }
    }

    private void догнать(BoryaEntity who, class_3218 мир, class_1429 з, long сейчас) {
        boolean стоит;
        class_2338 там = з.method_24515();
        boolean ушёл = this.куда == null || там.method_10262((class_2382)this.куда) > 2.25;
        boolean bl = стоит = this.trip < 0 || who.trip() != this.trip;
        if (з.method_5799() && стоит && this.куда != null && !who.method_5799()) {
            this.trip = -1;
            if (this.уБерегаС < 0L) {
                this.уБерегаС = сейчас;
                McFriend.LOGGER.info("Боря: голоден — {} {} в воде, с берега не достаю, смотрю пару секунд", (Object)з.method_5477().getString(), (Object)з.method_24515().method_23854());
            }
            if (сейчас - this.уБерегаС < 40L) {
                return;
            }
            this.уБерегаС = -1L;
            McFriend.LOGGER.info("Боря: голоден — {} {} в воде, с берега не достать, бросаю, пока не выйдет на сушу", (Object)з.method_5477().getString(), (Object)з.method_24515().method_23854());
            this.вВоде.add(з.method_5667());
            Remark.сказать(who, Lines.ЕДА_ЗВЕРЬ_В_ВОДЕ, null);
            if (!this.охотаДальше(who, мир, сейчас)) {
                this.кончил = true;
            }
            return;
        }
        this.уБерегаС = -1L;
        if (this.trip >= 0 && who.trip() != this.trip) {
            this.trip = -1;
            if (з.method_5799()) {
                McFriend.LOGGER.info("Боря: голоден — {} {} в воде, с берега не достать, бросаю, пока не выйдет на сушу", (Object)з.method_5477().getString(), (Object)з.method_24515().method_23854());
                this.вВоде.add(з.method_5667());
                Remark.сказать(who, Lines.ЕДА_ЗВЕРЬ_В_ВОДЕ, null);
                if (!this.охотаДальше(who, мир, сейчас)) {
                    this.кончил = true;
                }
                return;
            }
            if (!ушёл && ++this.неДошёл >= 2) {
                McFriend.LOGGER.info("Боря: голоден — до {} {} не дойти, бросаю", (Object)з.method_5477().getString(), (Object)там.method_23854());
                this.неДостать(who, з, сейчас);
                this.недостать.put(з.method_5667(), сейчас + 1200L);
                if (!this.охотаДальше(who, мир, сейчас)) {
                    this.кончил = true;
                }
                return;
            }
            ушёл = true;
        }
        if (ушёл && сейчас - this.послалВ >= 10L) {
            this.послалВ = сейчас;
            this.куда = там;
            who.hurry(true);
            who.вплавь(false);
            who.строить(з.method_23318() - who.method_23318() >= 1.0);
            who.догоняет((double)who.method_5739((class_1297)з) > 6.0);
            if (who.sendTo(там)) {
                this.trip = who.trip();
            }
        }
    }

    private class_3222 ктоЗабрал(class_3218 мир, List<class_1542> лежит) {
        class_3222 забрал = null;
        HashSet<UUID> есть = new HashSet<UUID>();
        for (class_1542 e : лежит) {
            есть.add(e.method_5667());
        }
        Iterator<Map.Entry<UUID, class_1542>> it = this.добыча.entrySet().iterator();
        block1: while (it.hasNext()) {
            Map.Entry<UUID, class_1542> было = it.next();
            if (есть.contains(было.getKey())) continue;
            it.remove();
            class_1542 e = было.getValue();
            if (забрал != null) continue;
            class_1792 что = e.method_6983().method_7909();
            for (class_3222 ты : мир.method_18456()) {
                Map<class_1792, Integer> было2 = this.былоУТебя.get(ты.method_5667());
                if (ты.method_7325() || !(ты.method_19538().method_1022(e.method_19538()) <= 3.0) || было2 == null || ты.method_31548().method_18861(что) <= было2.getOrDefault(что, 0)) continue;
                забрал = ты;
                continue block1;
            }
        }
        for (class_1542 e : лежит) {
            if (this.добыча.putIfAbsent(e.method_5667(), e) != null) continue;
            class_1792 что = e.method_6983().method_7909();
            for (class_3222 ты : мир.method_18456()) {
                if (!((double)ты.method_5739((class_1297)e) <= 32.0)) continue;
                this.былоУТебя.computeIfAbsent(ты.method_5667(), к -> new HashMap()).putIfAbsent(что, ты.method_31548().method_18861(что));
            }
        }
        return забрал;
    }

    private void ударить(BoryaEntity who, class_1429 з, long сейчас) {
        float сила;
        this.готовВ = сейчас + 12L;
        who.method_6104(class_1268.field_5808);
        class_1799 рука = who.method_6047();
        boolean оружием = Снаряжение.ступеньМеча(рука) > 0 || Axes.ступень(рука) > 0;
        float f = сила = оружием ? Снаряжение.урон(рука, (class_1297)з) : 2.0f;
        if (з.method_5643(who.method_48923().method_48812((class_1309)who), сила)) {
            who.method_6114((class_1297)з);
            who.method_5783(оружием ? class_3417.field_14840 : class_3417.field_14625, 1.0f, 1.0f);
            if (оружием) {
                рука.method_7970(1, (class_1309)who, class_1304.field_6173);
            }
        }
    }

    static boolean сОхоты(class_1799 s) {
        return s.method_57826(class_9334.field_50075) || s.method_31574(class_1802.field_8745) || s.method_31574(class_1802.field_8153) || s.method_31573(class_3489.field_15544);
    }

    private void подбирать(BoryaEntity who, class_3218 мир, long сейчас) {
        class_1542 ближайшее;
        List<Object> лежит = мир.method_8390(class_1542.class, new class_238(class_2338.method_49638((class_2374)this.гдеУбил)).method_1014(8.0), e -> e.method_5805() && Поесть.сОхоты(e.method_6983()));
        class_3222 забрал = this.ктоЗабрал(мир, лежит);
        if (забрал != null) {
            McFriend.LOGGER.info("Боря: голоден — ты подобрал мою добычу, прошу назад");
            who.bubble().оборвать(this.охотаЧья);
            who.неХочу(ХОЧУ);
            this.смотреть(who, null);
            this.ты = забрал;
            this.своё = true;
            this.спросил = false;
            this.напомнил = false;
            this.шаг = Шаг.ПРОСИТ;
            this.шагС = сейчас;
            this.добыча.clear();
            this.былоУТебя.clear();
            return;
        }
        boolean притянул = false;
        for (class_1542 e2 : лежит) {
            if (!e2.method_5805() || !e2.method_5799() || Pickup.достаёт(who, e2) || !((double)e2.method_5739((class_1297)who) <= 4.0) || !who.method_6057((class_1297)e2) || !who.притянуть(e2)) continue;
            McFriend.LOGGER.info("Боря: голоден — добыча {} на воде в {} бл: притянул к себе", (Object)e2.method_6983().method_7964().getString(), (Object)String.format(Locale.ROOT, "%.1f", Float.valueOf(e2.method_5739((class_1297)who))));
            притянул = true;
        }
        if (притянул) {
            лежит = лежит.stream().filter(class_1297::method_5805).toList();
        }
        if ((ближайшее = (class_1542)лежит.stream().min(Comparator.comparingDouble(e -> e.method_5858((class_1297)who))).orElse(null)) != null && !Pickup.достаёт(who, ближайшее)) {
            double д = ближайшее.method_5739((class_1297)who);
            if (д < this.ближеК - 0.5) {
                this.ближеК = д;
                this.ближеВ = сейчас;
            } else if (сейчас - this.ближеВ > 100L) {
                McFriend.LOGGER.info("Боря: голоден — к добыче {} не подойти 5 с, бросаю{}", (Object)ближайшее.method_24515().method_23854(), (Object)(ближайшее.method_5799() ? " (в воде)" : ""));
                if (ближайшее.method_5799()) {
                    Remark.сказать(who, Lines.ЕДА_МЯСО_В_ВОДЕ, null);
                }
                лежит = List.of();
            }
        }
        if (лежит.isEmpty() || сейчас - this.шагС > 400L) {
            who.неХочу(ХОЧУ);
            this.смотреть(who, null);
            this.охотился = true;
            this.поел(who);
            return;
        }
        class_1542 ближнее = лежит.get(0);
        for (class_1542 e3 : лежит) {
            if (!(e3.method_5858((class_1297)who) < ближнее.method_5858((class_1297)who))) continue;
            ближнее = e3;
        }
        this.смотреть(who, ближнее);
        if (Pickup.достаёт(who, ближнее)) {
            if (this.trip >= 0 && who.trip() == this.trip) {
                who.stop();
                this.trip = -1;
            }
            return;
        }
        if (сейчас - this.послалВ >= 20L && (who.цельХода() == null || this.куда == null || ближнее.method_24515().method_10262((class_2382)this.куда) > 2.25)) {
            this.послалВ = сейчас;
            this.куда = ближнее.method_24515();
            if (who.sendTo(ближнее.method_24515())) {
                this.trip = who.trip();
            }
        }
    }

    private boolean охотаДальше(BoryaEntity who, class_3218 мир, long сейчас) {
        if (Поесть.запас(who) >= 10.0 || !Поесть.можноОхотиться(who, мир, Поесть.сытость(who))) {
            return false;
        }
        class_1429 ещё = this.найтиЗверя(who, мир, who.switched("ходить за мной") ? 16 : 64, сейчас);
        if (ещё == null) {
            return false;
        }
        this.зверь = ещё;
        this.шаг = Шаг.ОХОТА;
        this.шагС = сейчас;
        this.куда = null;
        this.неДошёл = 0;
        this.уБерегаС = -1L;
        this.trip = -1;
        this.взятьОружие(who);
        return true;
    }

    private void начатьОбход(BoryaEntity who, class_3218 мир) {
        this.обходТы = Поесть.рядом(who, мир);
        this.обходС = this.обходТы != null ? this.обходТы.method_19538() : who.method_19538();
        class_243 к = who.method_19538().method_1020(this.обходС);
        this.обходУгол = к.method_37268() < 1.0 ? who.method_59922().method_43058() * Math.PI * 2.0 : Math.atan2(к.field_1350, к.field_1352);
        this.обходТочка = 0;
        this.trip = -1;
        McFriend.LOGGER.info("Боря: голоден — зверей в {} бл нет, обхожу округу {}", (Object)64, (Object)(this.обходТы != null ? "вокруг тебя" : "вокруг себя"));
    }

    /*
     * Unable to fully structure code
     */
    private void обходить(BoryaEntity who, class_3218 мир, long сейчас) {
        block12: {
            if (this.зверьПоПути(who, мир, сейчас, false)) {
                return;
            }
            if (this.обходТочка >= 8) {
                who.голод().обошёл(сейчас);
                McFriend.LOGGER.info("Боря: голоден — обошёл округу, зверей нет");
                this.просить(Lines.ЕДА_ОБОШЁЛ, сейчас + 600L);
                this.кончил = true;
                return;
            }
            if (this.trip < 0) break block12;
            v0 = идёт = who.trip() == this.trip;
            if (this.обходТы == null || !this.обходТы.method_5805() || this.обходТы.method_37908() != мир) ** GOTO lbl-1000
            v1 = who.method_5739((class_1297)this.обходТы);
            v2 = this.обходШире != false ? 2.0 : 1.0;
            if (v1 > 64.0 * v2) {
                v3 = true;
            } else lbl-1000:
            // 2 sources

            {
                v3 = false;
            }
            далеко = v3;
            стоит = false;
            if (идёт && сейчас - this.точкаПровер >= 60L) {
                д = who.method_19538().method_1022(class_243.method_24955((class_2382)this.точкаКуда));
                стоит = д > this.точкаБыло - 2.0;
                this.точкаБыло = д;
                this.точкаПровер = сейчас;
            }
            if (идёт && !далеко && !стоит && сейчас - this.точкаС < 600L) {
                return;
            }
            if (идёт) {
                who.stop();
            }
            if (далеко || стоит) {
                McFriend.LOGGER.info("Боря: голоден — обход: к точке {} {}, дальше", (Object)(this.обходТочка + 1), (Object)(далеко != false ? "ушёл бы от тебя дальше 64" : "не подойти"));
            }
            this.trip = -1;
            ++this.обходТочка;
            return;
        }
        вокругТебя = this.обходТы != null && this.обходТы.method_5805() != false && this.обходТы.method_37908() == мир;
        центр = вокругТебя != false ? this.обходТы.method_19538() : this.обходС;
        радиус = (this.обходТы != null ? 48.0 : 64.0) * (this.обходШире != false ? 2.0 : 1.0);
        угол = this.обходУгол + (double)this.обходТочка * 0.7853981633974483;
        куда = null;
        for (double r : new double[]{радиус, радиус - 12.0, радиус - 24.0, радиус + 12.0}) {
            куда = Поесть.наЗемле(мир, class_3532.method_15357((double)(центр.field_1352 + Math.cos(угол) * r)), class_3532.method_15357((double)(центр.field_1350 + Math.sin(угол) * r)));
            if (куда != null) break;
        }
        if (куда == null) {
            McFriend.LOGGER.info("Боря: голоден — обход: точка {} из {} в воде, в лаве или не загружена, дальше", (Object)(this.обходТочка + 1), (Object)8);
            ++this.обходТочка;
            return;
        }
        McFriend.LOGGER.info("Боря: голоден — обход: точка {} из {}, {}", new Object[]{this.обходТочка + 1, 8, куда.method_23854()});
        who.hurry(false);
        who.вплавь(false);
        who.строить(false);
        if (who.sendTo(куда)) {
            this.trip = who.trip();
            this.точкаС = сейчас;
            this.точкаКуда = куда;
            this.точкаБыло = who.method_19538().method_1022(class_243.method_24955((class_2382)куда));
            this.точкаПровер = сейчас;
        } else {
            ++this.обходТочка;
        }
    }

    private void домой(BoryaEntity who, class_3218 мир, long сейчас) {
        HomeMemory.Дом дом = who.дом().дом();
        if (дом == null || сейчас - this.шагС > 6000L || Math.hypot(who.method_23317() - дом.x(), who.method_23321() - дом.z()) <= 48.0) {
            this.кончил = true;
            return;
        }
        if (this.зверьПоПути(who, мир, сейчас, true)) {
            return;
        }
        this.идтиДалеко(who, class_2338.method_49637((double)дом.x(), (double)(дом.низ() + 1), (double)дом.z()), сейчас);
    }

    private void кТебе(BoryaEntity who, class_3218 мир, long сейчас) {
        class_3222 ты = this.кТебе;
        if (ты == null || !ты.method_5805() || ты.method_37908() != мир || ты.method_7325() || сейчас - this.шагС > 6000L || (double)who.method_5739((class_1297)ты) <= 48.0 || who.шахта().тыНедоступен()) {
            this.кончил = true;
            return;
        }
        if (this.зверьПоПути(who, мир, сейчас, true)) {
            return;
        }
        this.идтиДалеко(who, ты.method_24515(), сейчас);
    }

    private void идтиДалеко(BoryaEntity who, class_2338 куда, long сейчас) {
        boolean идёт;
        boolean bl = идёт = this.trip >= 0 && who.trip() == this.trip;
        if (идёт && (this.куда == null || this.куда.method_10262((class_2382)куда) < 64.0) || сейчас - this.послалВ < 40L) {
            return;
        }
        this.послалВ = сейчас;
        this.куда = куда;
        who.hurry(true);
        who.вплавь(true);
        who.строить(false);
        if (who.sendTo(куда)) {
            this.trip = who.trip();
        }
    }

    private boolean зверьПоПути(BoryaEntity who, class_3218 мир, long сейчас, boolean спешит) {
        if (!((сейчас - this.шагС) % 20L == 0L && (Поесть.можноОхотиться(who, мир, Поесть.сытость(who)) || спешит && Поесть.сытость(who) < 3.0))) {
            return false;
        }
        class_1429 з = this.найтиЗверя(who, мир, 64, сейчас);
        if (з == null) {
            return false;
        }
        McFriend.LOGGER.info("Боря: голоден — по пути нашёл {} {}, охочусь", (Object)з.method_5477().getString(), (Object)з.method_24515().method_23854());
        if (who.method_6057((class_1297)з)) {
            Remark.сказать(who, Lines.ЕДА_ЗАМЕТИЛ, null);
        }
        if (this.trip >= 0 && who.trip() == this.trip) {
            who.stop();
        }
        this.зверь = з;
        this.шаг = Шаг.ОХОТА;
        this.шагС = сейчас;
        this.куда = null;
        this.неДошёл = 0;
        this.trip = -1;
        this.ухожу(who);
        this.взятьОружие(who);
        return true;
    }

    private static class_2338 наЗемле(class_3218 мир, int x, int z) {
        class_2338 низ = new class_2338(x, мир.method_31607(), z);
        if (!мир.method_22340(низ)) {
            return null;
        }
        class_2338 ноги = new class_2338(x, мир.method_8624(class_2902.class_2903.field_13203, x, z), z);
        if (!мир.method_8316(ноги).method_15769() || !мир.method_8316(ноги.method_10074()).method_15769() || Terrain.burning((class_1922)мир, ноги.method_10074())) {
            return null;
        }
        return ноги;
    }

    private void просить(BoryaEntity who, class_3218 мир, long сейчас) {
        class_3222 ты = this.ты;
        if (ты == null || !ты.method_5805() || ты.method_37908() != мир || ты.method_7325()) {
            this.кончил = true;
            return;
        }
        if (who.шахта().тыНедоступен()) {
            McFriend.LOGGER.info("Боря: голоден — ты в шахте, вниз просить не иду");
            who.голод().неЖдать();
            if (this.спросил) {
                who.голод().непросил();
            }
            this.кончил = true;
            return;
        }
        long до = this.взятоДо;
        for (BoryaEntity.Подобрал п : who.подобрано()) {
            if (п.когда() <= this.взятоДо) continue;
            до = Math.max(до, п.когда());
            if (п.от() != ты) continue;
            if (this.разом.isEmpty()) {
                this.разомС = сейчас;
            }
            this.разом.add(п);
        }
        this.взятоДо = до;
        if (!this.разом.isEmpty()) {
            BoryaEntity.Подобрал ответ = Поесть.ответ(this.разом);
            if (!Поесть.можноИзРук(ответ.что()) && сейчас - this.разомС < 80L && Поесть.едаВместе(who, мир, ты, this.разом, сейчас)) {
                this.ждать(who, мир, ты, сейчас);
                return;
            }
            if (this.разом.size() > 1) {
                McFriend.LOGGER.info("Боря: голоден — ты кинул разом {} вещей: отвечаю на {}, прочее молча себе", (Object)this.разом.size(), (Object)ответ.что().method_7964().getString());
            }
            this.разом.clear();
            if (this.спросил || this.напомнил || Поесть.можноИзРук(ответ.что()) || ответ.что().method_31574(class_1802.field_8463) || ответ.что().method_31574(class_1802.field_8367)) {
                this.спросил = false;
                who.голод().неЖдать();
                this.дали(who, ты, ответ.что(), сейчас);
                return;
            }
        }
        if (!this.спросил) {
            class_2960 вид;
            double d = who.method_5739((class_1297)ты);
            if (d > 80.0 || сейчас - this.шагС > 1200L) {
                this.кончил = true;
                return;
            }
            if (d <= 10.0) {
                this.рядомПросить = true;
            } else if (d > 16.0) {
                this.рядомПросить = false;
            }
            if (this.неБлиже(who, ты, сейчас) && Teleport.кТебеНетДороги(who, (class_1657)ты, "голоден, иду просить еду")) {
                this.ближеС = -1L;
                return;
            }
            if (!this.рядомПросить) {
                this.подойти(who, ты.method_24515(), 3.0);
                return;
            }
            if (!Sights.видитТебя((class_1297)who, (class_1297)ты)) {
                class_2338 откуда = Sights.откудаВидно(who, (class_1297)ты);
                this.подойти(who, откуда != null ? откуда : ты.method_24515(), откуда != null ? 1.0 : 3.0);
                return;
            }
            if (this.trip >= 0 && who.trip() == this.trip) {
                who.stop();
                this.trip = -1;
            }
            this.смотреть(who, ты);
            if (who.bubble().говорит() && сейчас - this.шагС < 100L) {
                return;
            }
            class_2960 class_29602 = this.своё ? Lines.ЕДА_МОЁ : (вид = this.напомнил ? Lines.ЕДА_НАПОМНИТЬ : this.просьба(who, сейчас));
            if (!Remark.сказать(who, вид, this)) {
                who.bubble().сказать(Поесть.фраза(who, вид), "спокойно", this);
            }
            this.спросил = true;
            this.спросилВ = сейчас;
            this.ждатьДо = сейчас + (long)(this.напомнил ? 30 : 10) * 20L;
            who.голод().ждать(ты.method_5667());
            who.голод().попросил(сейчас);
            McFriend.LOGGER.info("Боря: голоден — прошу у тебя еду ({}), жду ответа колесом", (Object)вид.method_12832());
            return;
        }
        if (who.погода().снаружиДождь() && !who.погода().вУкрытии()) {
            McFriend.LOGGER.info("Боря: голоден — пошёл дождь, ждать ответа не стал, прячусь");
            who.голод().неЖдать();
            who.голод().непросил();
            this.кончил = true;
            return;
        }
        boolean нет = who.голод().ответилНет();
        if (нет || сейчас > this.ждатьДо) {
            if (!(нет || this.напомнил || this.своё)) {
                McFriend.LOGGER.info("Боря: голоден — ты промолчал, напоминаю");
                this.напомнил = true;
                this.спросил = false;
                this.шагС = сейчас - 100L;
                return;
            }
            McFriend.LOGGER.info("Боря: голоден — ты {}", (Object)(нет ? "ответил «Нет»" : "промолчал"));
            who.голод().неЖдать();
            if (this.своё) {
                Remark.сказать(who, Lines.ЕДА_МОЁ_НЕТ, null);
                who.дуться((class_1657)ты, сейчас + 1200L);
                who.обиделсяЗаДобычу(сейчас + 1200L);
            } else {
                Remark.сказать(who, Lines.ЕДА_НУ_ЛАДНО, null);
            }
            this.кончил = true;
            return;
        }
        this.ждать(who, мир, ты, сейчас);
    }

    static String фраза(BoryaEntity who, class_2960 вид) {
        Lines.Фраза ф = Lines.про(вид, (class_1297)who, who.met(), who.method_59922());
        if (!ф.пусто()) {
            return ф.текст();
        }
        return Lines.ЕДА_НАПОМНИТЬ.equals((Object)вид) ? "дай пожалуйста еды чувак" : "есть что поесть?";
    }

    private void ждать(BoryaEntity who, class_3218 мир, class_3222 ты, long сейчас) {
        class_1542 вещь = Поесть.брошено(who, мир, ты);
        if (вещь == null) {
            this.смотреть(who, ты);
            if (who.switched("ходить за мной")) {
                if (this.подойти(who, ты.method_24515(), 3.0) && this.trip >= 0 && who.trip() == this.trip) {
                    who.stop();
                    this.trip = -1;
                }
                return;
            }
            if (this.trip >= 0 && who.trip() == this.trip) {
                who.stop();
                this.trip = -1;
            }
            return;
        }
        ++this.ждатьДо;
        this.смотреть(who, вещь);
        if (Pickup.достаёт(who, вещь)) {
            if (this.trip >= 0 && who.trip() == this.trip) {
                who.stop();
                this.trip = -1;
            }
            return;
        }
        if (сейчас - this.послалВ >= 20L && (who.цельХода() == null || this.куда == null || вещь.method_24515().method_10262((class_2382)this.куда) > 2.25)) {
            this.послалВ = сейчас;
            this.куда = вещь.method_24515();
            if (who.sendTo(вещь.method_24515())) {
                this.trip = who.trip();
            }
        }
    }

    private static class_1542 брошено(BoryaEntity who, class_3218 мир, class_3222 ты) {
        class_1542 ближнее = null;
        for (class_1542 e2 : мир.method_8390(class_1542.class, who.method_5829().method_1014(8.0), e -> e.method_5805() && e.method_24921() == ты && Pickup.лежит(e) && !who.цветокМусор((class_1542)e))) {
            if (ближнее != null && !(e2.method_5858((class_1297)who) < ближнее.method_5858((class_1297)who))) continue;
            ближнее = e2;
        }
        return ближнее;
    }

    private static BoryaEntity.Подобрал ответ(List<BoryaEntity.Подобрал> разом) {
        for (BoryaEntity.Подобрал п : разом) {
            if (!Поесть.можноИзРук(п.что())) continue;
            return п;
        }
        for (BoryaEntity.Подобрал п : разом) {
            if (!п.что().method_31574(class_1802.field_8463) && !п.что().method_31574(class_1802.field_8367)) continue;
            return п;
        }
        return разом.get(0);
    }

    private static boolean едаВместе(BoryaEntity who, class_3218 мир, class_3222 ты, List<BoryaEntity.Подобрал> разом, long сейчас) {
        long с = Long.MAX_VALUE;
        long по = Long.MIN_VALUE;
        for (BoryaEntity.Подобрал п : разом) {
            с = Math.min(с, п.брошено());
            по = Math.max(по, п.брошено());
        }
        for (class_1542 e2 : мир.method_8390(class_1542.class, who.method_5829().method_1014(8.0), e -> e.method_5805() && e.method_24921() == ты && Поесть.можноИзРук(e.method_6983()))) {
            long брошен = сейчас - (long)e2.method_6985();
            if (брошен < с - 30L || брошен > по + 30L) continue;
            return true;
        }
        return false;
    }

    private void дали(BoryaEntity who, class_3222 ты, class_1799 дали, long сейчас) {
        McFriend.LOGGER.info("Боря: голоден — ты дал {}", (Object)дали.method_7964().getString());
        if (Поесть.можноИзРук(дали)) {
            class_1799 вМешке = Поесть.вМешке(who, дали);
            if (!вМешке.method_7960()) {
                this.благодарить = true;
                this.начатьЕсть(who, вМешке);
                return;
            }
            Remark.сказать(who, this.своё ? Lines.ЕДА_МОЁ_СПАСИБО : Lines.ЕДА_СПАСИБО, null);
            this.кончил = true;
            return;
        }
        if (дали.method_31574(class_1802.field_8463) || дали.method_31574(class_1802.field_8367)) {
            if (!Remark.сказать(who, Lines.ЕДА_ЗОЛОТО_ВМЕСТО, this)) {
                who.bubble().сказать(Поесть.фраза(who, Lines.ЕДА_НАПОМНИТЬ), "спокойно", this);
            }
            this.напомнил = true;
            this.спросил = true;
            this.спросилВ = сейчас;
            this.ждатьДо = сейчас + 600L;
            who.голод().ждать(ты.method_5667());
            McFriend.LOGGER.info("Боря: голоден — ты дал яблоко вместо еды: сберегу, жду обычную еду");
            return;
        }
        this.показать(who, Toss.take(who.bag(), дали, дали.method_7947()), ты, сейчас);
        Remark.сказать(who, Lines.ЕДА_НЕ_ЕДА, null);
        if (!this.напомнил) {
            this.напомнил = true;
            this.шагС = сейчас;
            return;
        }
        this.кончил = true;
    }

    private static class_1799 вМешке(BoryaEntity who, class_1799 как) {
        class_1263 мешок = who.bag();
        for (int i = 0; i < мешок.method_5439(); ++i) {
            class_1799 s = мешок.method_5438(i);
            if (s.method_7960() || !class_1799.method_31577((class_1799)s, (class_1799)как)) continue;
            return s;
        }
        return class_1799.field_8037;
    }

    private boolean подойти(BoryaEntity who, class_2338 куда, double близко) {
        boolean ушла;
        double dz;
        double dx = who.method_23317() - ((double)куда.method_10263() + 0.5);
        if (Math.hypot(dx, dz = who.method_23321() - ((double)куда.method_10260() + 0.5)) <= близко && Math.abs(who.method_23318() - (double)куда.method_10264()) < 2.5) {
            return true;
        }
        boolean идёт = this.trip >= 0 && who.trip() == this.trip;
        boolean bl = ушла = this.послан == null || this.послан.method_10262((class_2382)куда) > 9.0;
        if (!идёт || ушла) {
            who.вплавь(true);
            who.строить(false);
            who.hurry(true);
            if (who.sendTo(куда)) {
                this.trip = who.trip();
                this.послан = куда.method_10062();
            }
        }
        return false;
    }

    private void попутно(BoryaEntity who, class_3218 мир, double сыт) {
        class_3222 ты;
        class_1657 s;
        if (who.field_6012 % 20 != 0) {
            return;
        }
        long сейчас = мир.method_8510();
        if (who.method_6032() < who.method_6063() * 0.35f && сейчас >= this.золотоВ) {
            for (int i = 0; i < who.bag().method_5439(); ++i) {
                s = who.bag().method_5438(i);
                if (!s.method_31574(class_1802.field_8463) && !s.method_31574(class_1802.field_8367)) continue;
                who.method_18866((class_1937)мир, s.method_46651(1), (class_4174)s.method_57824(class_9334.field_50075));
                s.method_7934(1);
                this.золотоВ = сейчас + 600L;
                Remark.сказать(who, Lines.ЕДА_ЗОЛОТО_СЪЕЛ, null);
                McFriend.LOGGER.info("Боря: съел золотое яблоко от беды, здоровье {}", (Object)Float.valueOf(who.method_6032()));
                return;
            }
        }
        if (who.switched("ходить за мной") && сыт >= 5.0 && сыт < 7.0 && сейчас >= this.бурчитВ) {
            if (this.бурчитВ != 0L) {
                Remark.сказать(who, Lines.ЕДА_БУРЧИТ, null);
            }
            this.бурчитВ = сейчас + (long)(this.бурчитВ == 0L ? 600 + who.method_59922().method_43048(600) : 2400 + who.method_59922().method_43048(1200));
        }
        if (!((s = мир.method_18460((class_1297)who, 8.0)) instanceof class_3222) || (ты = (class_3222)s).method_7325() || !who.method_6057((class_1297)ты)) {
            return;
        }
        if (ты.method_7344().method_7586() <= 6 && сейчас >= this.отдалСвоюВ && !who.злится()) {
            for (int i = 0; i < who.bag().method_5439(); ++i) {
                class_1799 s2 = who.bag().method_5438(i);
                if (!s2.method_57826(class_9334.field_50075) || s2.method_31574(class_1802.field_8463) || s2.method_31574(class_1802.field_8367)) continue;
                this.отдалСвоюВ = сейчас + 6000L;
                Remark.сказать(who, Lines.ЕДА_ОТДАЁТ_СВОЮ, null);
                this.отложить(1, ты, сейчас);
                McFriend.LOGGER.info("Боря: у тебя полоска еды почти пустая — отдал своё");
                return;
            }
        }
        if (Поесть.тыЕшь((class_1657)ты) && Поесть.просилБыКусочек(who, сыт) && who.голод().можноКусочек(сейчас) && Remark.сказать(who, Lines.ЕДА_ТЫ_ЕШЬ, null)) {
            who.голод().кусочек(ты.method_5667(), сейчас);
        }
    }

    static boolean тыЕшь(class_1657 ты) {
        return ты.method_6115() && ты.method_6030().method_57826(class_9334.field_50075);
    }

    /*
     * Enabled force condition propagation
     * Lifted jumps to return sites
     */
    static boolean просилБыКусочек(BoryaEntity who, double сыт) {
        if (!(сыт < 7.0)) return false;
        if (!(Поесть.запас(who) <= 0.0)) return false;
        Task task = who.tasks().current();
        if (!(task instanceof Поесть)) return true;
        Поесть п = (Поесть)task;
        if (п.шаг == Шаг.ЕСТ) return false;
        return true;
    }

    private void отложить(int сколько, class_3222 кому, long сейчас) {
        this.отложено = сколько;
        this.отложеноКому = кому;
        this.отложеноС = сейчас;
    }

    private void отложенное(BoryaEntity who) {
        boolean слово;
        if (this.отложено == 0 || this.отложеноКому == null) {
            return;
        }
        long сейчас = who.method_37908().method_8510();
        String текст = who.bubble().текст();
        boolean bl = слово = текст != null && СЛОВО_ОТДАТЬ.matcher(текст.toLowerCase(Locale.ROOT)).find();
        if (сейчас - this.отложеноС < 5L || !слово && who.bubble().говорит() && сейчас - this.отложеноС < 100L) {
            return;
        }
        for (int i = 0; i < who.bag().method_5439() && this.отложено != 0; ++i) {
            class_1799 s = who.bag().method_5438(i);
            if (!s.method_57826(class_9334.field_50075) || s.method_31574(class_1802.field_8463) || s.method_31574(class_1802.field_8367)) continue;
            int сколько = this.отложено < 0 ? s.method_7947() : Math.min(this.отложено, s.method_7947());
            Toss.подНоги((class_1309)who, s.method_7971(сколько), this.отложеноКому.method_19538());
            if (this.отложено <= 0) continue;
            this.отложено -= сколько;
        }
        this.отложено = 0;
        this.отложеноКому = null;
    }

    private boolean заказ(BoryaEntity who, class_3218 мир) {
        План п;
        long сейчас = мир.method_8510();
        class_3222 ты = мир.method_8503().method_3760().method_14602(who.найдиЕды());
        if (this.приВстрече && this.приВстречеДля != who.найдиЕдыС()) {
            this.приВстрече = false;
        }
        if (ты == null || сейчас - who.найдиЕдыС() > 12000L && !this.приВстрече) {
            McFriend.LOGGER.info("Боря: «Найди еды» — тебя нет или ищу дольше 10 минут, бросаю");
            who.найдиЕды(null, 0L, false);
            this.приВстрече = false;
            return false;
        }
        if (this.приВстрече) {
            if (ты.method_37908() != мир || (double)who.method_5739((class_1297)ты) > 60.0) {
                return false;
            }
            this.приВстрече = false;
            this.ты = ты;
            this.план = План.ОТДАТЬ;
            McFriend.LOGGER.info("Боря: «Найди еды» — ты ближе {} блоков, несу и отдаю", (Object)60);
            return true;
        }
        if (who.найдиЕдыПозвал()) {
            this.ты = ты;
            this.план = План.ОТДАТЬ;
            return true;
        }
        if (who.погода().снаружиДождь()) {
            return false;
        }
        if (сейчас < this.планДо) {
            return this.план != План.НИЧЕГО;
        }
        this.планДо = сейчас + 20L;
        if (this.заказС != who.найдиЕдыС()) {
            this.заказС = who.найдиЕдыС();
            this.заказГдеТы = ты.method_19538();
            this.заказЦель = 4 + who.method_59922().method_43048(4);
            this.заказКругов = 0;
            this.елСам = false;
        }
        this.ты = ты;
        if (Поесть.еды(who) >= this.заказЦель) {
            this.план = План.ОТДАТЬ;
            return true;
        }
        if (who.шахта().глубоко(who)) {
            this.план = План.ОТДАТЬ;
            return true;
        }
        this.зверь = this.найтиЗверя(who, мир, 64, сейчас);
        План план = this.зверь != null ? План.ОХОТА : (п = this.заказКругов < 2 ? План.ОБХОД : План.ОТДАТЬ);
        if (this.сперваНаверх(who, мир, п)) {
            this.план = План.НАВЕРХ;
            return true;
        }
        if (п == План.ОБХОД) {
            this.обходШире = this.заказКругов == 1;
            ++this.заказКругов;
        }
        this.план = п;
        return true;
    }

    private void наверх(BoryaEntity who, class_3218 мир, long сейчас) {
        if (this.trip >= 0 && who.trip() == this.trip) {
            return;
        }
        if (WalkerEntity.выбрался((class_1937)мир, who.method_24515())) {
            McFriend.LOGGER.info("Боря: голоден — выбрался наверх в {}, ищу еду отсюда", (Object)who.method_24515().method_23854());
            this.кончил = true;
            return;
        }
        if (this.trip < 0) {
            who.hurry(false);
            who.вплавь(true);
            who.строить(true);
            if (who.выбратьсяНаверх()) {
                this.trip = who.trip();
                McFriend.LOGGER.info("Боря: голоден — под землёй ({}), за едой сперва наверх", (Object)who.method_24515().method_23854());
                return;
            }
        }
        this.наверхНеДо = сейчас + 1200L;
        this.кончил = true;
        McFriend.LOGGER.info("Боря: голоден — наверх не выбрался ({}), решаю, как было", (Object)who.method_24515().method_23854());
    }

    private static int еды(BoryaEntity who) {
        int всего = 0;
        for (int i = 0; i < who.bag().method_5439(); ++i) {
            class_1799 s = who.bag().method_5438(i);
            if (!s.method_57826(class_9334.field_50075) || s.method_31574(class_1802.field_8463) || s.method_31574(class_1802.field_8367)) continue;
            всего += s.method_7947();
        }
        return всего;
    }

    private void отдать(BoryaEntity who, class_3218 мир, long сейчас) {
        class_3222 ты = this.ты;
        if (ты == null || !ты.method_5805() || ты.method_37908() != мир) {
            who.найдиЕды(null, 0L, false);
            this.кончил = true;
            return;
        }
        if (this.отдатьС == 0L) {
            this.отдатьС = сейчас;
            boolean bl = this.далеко = this.заказГдеТы != null && ты.method_19538().method_1022(this.заказГдеТы) > 24.0;
        }
        if (this.кинутьВ == 0L && ((double)who.method_5739((class_1297)ты) > 3.5 || !who.method_6057((class_1297)ты))) {
            if ((double)who.method_5739((class_1297)ты) > 60.0) {
                this.приВстрече = true;
                this.приВстречеДля = who.найдиЕдыС();
                this.кончил = true;
                McFriend.LOGGER.info("Боря: «Найди еды» — ты дальше {} блоков, ношу с собой, отдам при встрече", (Object)60);
                return;
            }
            if (this.неБлиже(who, ты, сейчас) && Teleport.кТебеНетДороги(who, (class_1657)ты, "«Найди еды», несу тебе")) {
                this.ближеС = -1L;
                return;
            }
            if (сейчас - this.отдатьС > 6000L) {
                McFriend.LOGGER.info("Боря: «Найди еды» — до тебя не дойти, бросаю");
                who.найдиЕды(null, 0L, false);
                this.кончил = true;
                return;
            }
            if (сейчас % 10L == 0L || this.взгляд instanceof class_1429) {
                this.смотреть(who, Sights.видитТебя((class_1297)who, (class_1297)ты) ? ты : null);
            }
            this.идтиДалеко(who, ты.method_24515(), сейчас);
            return;
        }
        this.смотреть(who, ты);
        if (this.кинутьВ == 0L) {
            if (this.trip >= 0 && who.trip() == this.trip) {
                who.stop();
                this.trip = -1;
            }
            int есть = Поесть.еды(who);
            class_2960 вид = who.найдиЕдыПозвал() ? (есть == 0 ? Lines.НАЙДИ_ЗА_МНОЙ_ПУСТО : Lines.НАЙДИ_ЗА_МНОЙ_ДЕРЖИ) : (есть == 0 ? Lines.НАЙДИ_НИЧЕГО : (this.далеко ? Lines.НАЙДИ_НАШЁЛ_ТЕБЯ : (ты.method_31548().method_7376() < 0 ? Lines.НАЙДИ_ПОЛНЫЙ : Lines.НАЙДИ_ДЕРЖИ)));
            HashSet<String> метки = new HashSet<String>();
            метки.add("охота");
            for (int i = 0; i < who.bag().method_5439(); ++i) {
                if (!СЫРОЕ.contains(who.bag().method_5438(i).method_7909())) continue;
                метки.add("сырое");
            }
            if (this.елСам) {
                метки.add("ел сам");
            }
            Remark.сказать(who, вид, null, метки);
            McFriend.LOGGER.info("Боря: «Найди еды» — принёс тебе {} ({})", (Object)есть, (Object)вид.method_12832());
            if (есть > 0) {
                this.отложить(-1, ты, сейчас);
            }
            this.кинутьВ = сейчас;
        }
        if (who.найдиЕдыЗаМной()) {
            who.flip("ходить за мной", true);
        }
        who.найдиЕды(null, 0L, false);
        this.кончил = true;
    }

    private void просить(class_2960 вид, long до) {
        this.просьба = вид;
        this.просьбаДо = до;
    }

    private class_2960 просьба(BoryaEntity who, long сейчас) {
        class_2960 своя = this.просьба != null && сейчас <= this.просьбаДо ? this.просьба : null;
        this.просьба = null;
        if (Lines.ЕДА_ПРИШЁЛ.equals((Object)своя)) {
            who.голод().дождался(who);
            return своя;
        }
        if (who.голод().ждалТебя() || who.голод().ждалБы(who, сейчас)) {
            who.голод().дождался(who);
            return Lines.ЕДА_ЖДАЛ;
        }
        return своя != null ? своя : Lines.ЕДА_ПРОСИТ;
    }

    private void неДостать(BoryaEntity who, class_1429 з, long сейчас) {
        String где;
        class_2960 вид = з instanceof class_1430 ? Lines.ЕДА_НЕ_ДОСТАТЬ_КОРОВУ : (з instanceof class_1452 ? Lines.ЕДА_НЕ_ДОСТАТЬ_СВИНЬЮ : (з instanceof class_1472 ? Lines.ЕДА_НЕ_ДОСТАТЬ_ОВЦУ : (з instanceof class_1428 ? Lines.ЕДА_НЕ_ДОСТАТЬ_КУРИЦУ : null)));
        double выше = з.method_23318() - who.method_23318();
        String string = выше > 1.5 ? "выше" : (где = выше < -1.5 ? "ниже" : "за преградой");
        if (вид != null) {
            Remark.сказать(who, вид, null, Set.of(где));
        }
        this.просить(Lines.ЕДА_ОХОТА_НЕ_ВЫШЛА, сейчас + 600L);
    }

    private void показать(BoryaEntity who, class_1799 что, class_3222 ты, long сейчас) {
        this.отдатьНазад(who);
        if (что.method_7960()) {
            return;
        }
        if (!who.method_6079().method_7960()) {
            Toss.toss((class_1309)who, что, ты.method_33571());
            return;
        }
        this.назад = что;
        this.кому = ты;
        this.назадС = сейчас;
        who.method_6122(class_1268.field_5810, что);
        who.показывать(true);
    }

    private void показ(BoryaEntity who, long сейчас) {
        if (this.назад.method_7960()) {
            return;
        }
        class_243 рука = who.method_19538().method_1031(0.0, 1.0, 0.0).method_1019(class_243.method_1030((float)0.0f, (float)who.field_6283).method_1021(0.6));
        Gaze.глазами(who, рука);
        if (сейчас - this.назадС > 20L && !who.bubble().говорит() || сейчас - this.назадС > 80L) {
            this.отдатьНазад(who);
        }
    }

    private void отдатьНазад(BoryaEntity who) {
        if (this.назад.method_7960()) {
            return;
        }
        class_1799 что = who.method_6079();
        who.method_6122(class_1268.field_5810, class_1799.field_8037);
        who.показывать(false);
        Gaze.отпустить(who, null);
        if (!что.method_7960()) {
            Toss.toss((class_1309)who, что, this.кому != null ? this.кому.method_33571() : who.method_33571());
        }
        this.назад = class_1799.field_8037;
        this.кому = null;
    }

    private void смотреть(BoryaEntity who, Object на) {
        if (this.взгляд != null && this.взгляд != на) {
            Gaze.отпустить(who, this.взгляд);
        }
        this.взгляд = на;
        if (на instanceof class_1297) {
            class_1297 кто = (class_1297)на;
            Gaze.глазами(who, кто);
        } else if (на instanceof class_243) {
            class_243 точка = (class_243)на;
            Gaze.глазами(who, точка);
        }
    }

    private static enum План {
        НИЧЕГО,
        СУНДУК,
        ОХОТА,
        ПРОСИТЬ,
        ОБХОД,
        ДОМОЙ,
        К_ТЕБЕ,
        ОТДАТЬ,
        ДЕРЕВНЯ,
        НАВЕРХ;

    }

    private static enum Шаг {
        ЕСТ,
        К_СУНДУКУ,
        СУНДУК,
        ОХОТА,
        ПОДБИРАЕТ,
        ПРОСИТ,
        ОБХОДИТ,
        ДОМОЙ,
        К_ТЕБЕ,
        ОТДАЁТ,
        НАВЕРХ;

    }

    private record Загон(boolean да, class_2338 где, long до) {
    }
}

